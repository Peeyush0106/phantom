package phantom.app.data.repository

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import phantom.app.data.model.DetectorReport
import phantom.app.data.model.Marker
import phantom.app.data.model.MediaItem
import phantom.app.data.model.Metadata
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

interface MediaRepository {
    suspend fun loadRecentImages(): List<MediaItem>
    suspend fun readBytes(uri: Uri): ByteArray
    suspend fun protectImage(uri: Uri): ByteArray
    suspend fun inspect(uri: Uri): DetectorReport
    suspend fun saveJpeg(bytes: ByteArray, displayName: String): Uri
}

/**
 * Wraps MediaStore / EXIF / bitmap work behind the repository interface so
 * ViewModels never touch ContentResolver or Bitmap directly. The actual
 * pixel-perturbation and metadata-scanning algorithms are preserved as-is
 * from the original prototype; hardening them (chunked processing for very
 * large images, a real C2PA verifier, a visual classifier) is scoped to
 * Half 2 of this rebuild.
 */
@Singleton
class MediaRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : MediaRepository {

    private val resolver: ContentResolver get() = context.contentResolver

    override suspend fun loadRecentImages(): List<MediaItem> = withContext(Dispatchers.IO) {
        val result = mutableListOf<MediaItem>()
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.DATE_ADDED
        )
        resolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection, null, null, "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            while (cursor.moveToNext() && result.size < 300) {
                val uri = Uri.withAppendedPath(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    cursor.getLong(idCol).toString()
                )
                result += MediaItem(
                    uri,
                    cursor.getString(nameCol) ?: "image",
                    cursor.getString(mimeCol) ?: "image/*",
                    cursor.getLong(dateCol)
                )
            }
        }
        result
    }

    override suspend fun readBytes(uri: Uri): ByteArray = withContext(Dispatchers.IO) {
        resolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Unable to read selected image.")
    }

    /**
     * Applies a per-pixel perturbation to the image.
     *
     * Be clear-eyed about what this is: a uniform random perturbation like
     * this is a toy, not a defense. Reliably stopping a modern generative
     * model from editing a photo is an open research problem — even
     * purpose-built academic tools (Glaze, PhotoGuard, Fawkes) that run
     * gradient-based optimization against a *specific target model* are
     * regularly defeated by a resize, a recompression pass, or simply a
     * different model than the one they were tuned against. A fixed-amplitude
     * noise pattern with no knowledge of any target model offers materially
     * less than that.
     *
     * The previous amplitude (±1 per channel) was low enough to be
     * essentially a no-op once JPEG-recompressed, which is why it had no
     * visible effect at all. This version uses a larger, still-bounded
     * amplitude so the perturbation actually survives a save/reload cycle —
     * but it remains an experimental deterrent, not a guarantee. The UI
     * copy on the result screen says this plainly and should not be
     * softened.
     */
    override suspend fun protectImage(uri: Uri): ByteArray = withContext(Dispatchers.Default) {
        val source = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            ?: error("Unable to decode selected image.")
        val bitmap = source.copy(Bitmap.Config.ARGB_8888, true)
        val amplitude = 10 // +/- per channel; still bounded to avoid visibly degrading the photo
        var seed = (bitmap.width * 73856093) xor (bitmap.height * 19349663)
        fun noise(): Int {
            seed = seed xor (seed shl 13)
            seed = seed xor (seed ushr 17)
            seed = seed xor (seed shl 5)
            return (seed.toUInt() % (2u * amplitude.toUInt() + 1u)).toInt() - amplitude
        }
        for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                val c = bitmap.getPixel(x, y)
                val r = (android.graphics.Color.red(c) + noise()).coerceIn(0, 255)
                val g = (android.graphics.Color.green(c) + noise()).coerceIn(0, 255)
                val b = (android.graphics.Color.blue(c) + noise()).coerceIn(0, 255)
                bitmap.setPixel(x, y, android.graphics.Color.argb(android.graphics.Color.alpha(c), r, g, b))
            }
        }
        ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
            bitmap.recycle()
            out.toByteArray()
        }
    }

    override suspend fun inspect(uri: Uri): DetectorReport = withContext(Dispatchers.IO) {
        val bytes = readBytes(uri)
        val raw = bytes.toString(Charsets.ISO_8859_1).lowercase()
        val c2pa = listOf("c2pa", "jumbf", "contentcredentials").any(raw::contains)
        val hints = listOf("adobe:claim", "trainedalgorithmicmedia").any(raw::contains)
        val metadata = mutableListOf<Metadata>()
        resolver.openInputStream(uri)?.use { input ->
            val exif = ExifInterface(input)
            val keys = listOf(
                ExifInterface.TAG_MAKE, ExifInterface.TAG_MODEL, ExifInterface.TAG_DATETIME,
                ExifInterface.TAG_SOFTWARE, ExifInterface.TAG_ARTIST, ExifInterface.TAG_IMAGE_DESCRIPTION,
                ExifInterface.TAG_FOCAL_LENGTH, ExifInterface.TAG_EXPOSURE_TIME, ExifInterface.TAG_ISO_SPEED_RATINGS
            )
            keys.forEach { key ->
                exif.getAttribute(key)?.takeIf(String::isNotBlank)?.let { metadata += Metadata(key, it.take(160)) }
            }
        }
        val verdict = when {
            c2pa -> "Provenance marker detected"
            hints || metadata.isNotEmpty() -> "Indicators require review"
            else -> "No AI evidence found"
        }
        val summary = when {
            c2pa -> "A C2PA-related marker appears embedded. Its signature and claims have NOT been validated."
            hints || metadata.isNotEmpty() -> "Metadata or marker information is present, but does not establish AI generation."
            else -> "No known marker was detected. This does not prove the image is camera-original."
        }
        DetectorReport(
            verdict, summary,
            listOf(
                Marker(
                    "C2PA / Content Credentials",
                    if (c2pa) "Marker found" else "Not detected",
                    "Prototype scans marker strings only. It does not parse or cryptographically verify a C2PA manifest."
                ),
                Marker(
                    "AI-related metadata strings",
                    if (hints) "Possible indicator found" else "Not detected",
                    "Strings may be missing, removed, copied or spoofed; they are not a definitive classification."
                ),
                Marker(
                    "EXIF metadata",
                    if (metadata.isNotEmpty()) "Readable metadata found" else "No readable EXIF",
                    "Camera/software fields provide context, not proof of image origin."
                )
            ),
            metadata
        )
    }

    override suspend fun saveJpeg(bytes: ByteArray, displayName: String): Uri = withContext(Dispatchers.IO) {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= 29) put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PHANTOM")
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Could not create image in gallery.")
        resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("Could not save image.")
        uri
    }
}
