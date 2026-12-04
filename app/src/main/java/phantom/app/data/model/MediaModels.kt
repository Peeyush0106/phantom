package phantom.app.data.model

import android.net.Uri

data class MediaItem(val uri: Uri, val name: String, val mime: String, val dateAdded: Long)

data class Marker(val name: String, val status: String, val detail: String)

data class Metadata(val key: String, val value: String)

data class DetectorReport(
    val verdict: String,
    val summary: String,
    val markers: List<Marker>,
    val metadata: List<Metadata>
)
