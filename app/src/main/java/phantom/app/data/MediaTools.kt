package phantom.app.data

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import java.io.InputStream
import kotlin.math.max
import kotlin.math.min

data class MediaItem(val uri: Uri, val name: String, val mime: String, val dateAdded: Long)
data class Marker(val name: String, val status: String, val detail: String)
data class Metadata(val key: String, val value: String)
data class DetectorReport(
    val verdict: String,
    val summary: String,
    val markers: List<Marker>,
    val metadata: List<Metadata>
)

object MediaTools {
    fun loadRecentImages(context: Context): List<MediaItem> {
        val result = mutableListOf<MediaItem>()
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.DATE_ADDED
        )
        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection, null, null, "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            while (cursor.moveToNext() && result.size < 300) {
                val uri = Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cursor.getLong(idCol).toString())
                result += MediaItem(uri, cursor.getString(nameCol) ?: "image", cursor.getString(mimeCol) ?: "image/*", cursor.getLong(dateCol))
            }
        }
        return result
    }

    fun readBytes(resolver: ContentResolver, uri: Uri): ByteArray =
        resolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Unable to read selected image.")

    fun protectImage(resolver: ContentResolver, uri: Uri): ByteArray {
        val source = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            ?: error("Unable to decode selected image.")
        val bitmap = source.copy(Bitmap.Config.ARGB_8888, true)
        var seed = (bitmap.width * 73856093) xor (bitmap.height * 19349663)
        fun noise(): Int {
            seed = seed xor (seed shl 13)
            seed = seed xor (seed ushr 17)
            seed = seed xor (seed shl 5)
            return (seed.toUInt() % 3u).toInt() - 1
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
        return ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
            bitmap.recycle()
            out.toByteArray()
        }
    }

    fun inspect(resolver: ContentResolver, uri: Uri): DetectorReport {
        val bytes = readBytes(resolver, uri)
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
            keys.forEach { key -> exif.getAttribute(key)?.takeIf(String::isNotBlank)?.let { metadata += Metadata(key, it.take(160)) } }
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
        return DetectorReport(
            verdict, summary,
            listOf(
                Marker("C2PA / Content Credentials", if (c2pa) "Marker found" else "Not detected", "Prototype scans marker strings only. It does not parse or cryptographically verify a C2PA manifest."),
                Marker("AI-related metadata strings", if (hints) "Possible indicator found" else "Not detected", "Strings may be missing, removed, copied or spoofed; they are not a definitive classification."),
                Marker("EXIF metadata", if (metadata.isNotEmpty()) "Readable metadata found" else "No readable EXIF", "Camera/software fields provide context, not proof of image origin.")
            ), metadata
        )
    }

    fun saveJpeg(context: Context, bytes: ByteArray, displayName: String): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= 29) put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PHANTOM")
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Could not create image in gallery.")
        context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
            ?: error("Could not save image.")
        return uri
    }
}
