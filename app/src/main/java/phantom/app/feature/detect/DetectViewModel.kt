package phantom.app.feature.detect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import phantom.app.data.model.DetectorReport
import phantom.app.data.model.MediaItem
import phantom.app.data.repository.MediaRepository
import javax.inject.Inject

data class DetectUiState(
    val media: List<MediaItem> = emptyList(),
    val selected: MediaItem? = null,
    val isLoadingGallery: Boolean = false,
    val isInspecting: Boolean = false,
    val report: DetectorReport? = null,
    val error: String? = null
)

/**
 * Wires the existing marker/EXIF scan behind dedicated selection, analysis
 * and report screens. The detector architecture is intentionally modular
 * (see [phantom.app.data.repository.MediaRepository.inspect]) so a real
 * visual AI classifier and a genuine C2PA signature verifier can be added
 * later — scoped to Half 2 — without touching this ViewModel or the UI.
 */
@HiltViewModel
class DetectViewModel @Inject constructor(
    private val mediaRepository: MediaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DetectUiState())
    val state: StateFlow<DetectUiState> = _state.asStateFlow()

    fun loadGallery() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoadingGallery = true, error = null)
        runCatching { mediaRepository.loadRecentImages() }
            .onSuccess { items -> _state.value = _state.value.copy(media = items, isLoadingGallery = false) }
            .onFailure { e -> _state.value = _state.value.copy(isLoadingGallery = false, error = e.message) }
    }

    fun select(item: MediaItem) {
        _state.value = _state.value.copy(selected = item, error = null)
    }

    fun inspect() = viewModelScope.launch {
        val item = _state.value.selected ?: return@launch
        _state.value = _state.value.copy(isInspecting = true, error = null)
        runCatching { mediaRepository.inspect(item.uri) }
            .onSuccess { report -> _state.value = _state.value.copy(isInspecting = false, report = report) }
            .onFailure { e -> _state.value = _state.value.copy(isInspecting = false, error = e.message) }
    }

    fun reset() { _state.value = DetectUiState() }
}
