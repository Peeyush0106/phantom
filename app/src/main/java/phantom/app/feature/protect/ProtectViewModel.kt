package phantom.app.feature.protect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import phantom.app.data.model.MediaItem
import phantom.app.data.repository.MediaRepository
import javax.inject.Inject

data class ProtectUiState(
    val media: List<MediaItem> = emptyList(),
    val selected: MediaItem? = null,
    val isLoadingGallery: Boolean = false,
    val isProcessing: Boolean = false,
    val protectedBytes: ByteArray? = null,
    val savedToGallery: Boolean = false,
    val error: String? = null
)

/**
 * Basic working flow for Half 1 (dedicated gallery → preview → result
 * screens, wired to the preserved perturbation algorithm). Large-image
 * chunked processing, a richer preview/processing UI and clearer limitation
 * messaging are the Half 2 scope for this feature.
 */
@HiltViewModel
class ProtectViewModel @Inject constructor(
    private val mediaRepository: MediaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProtectUiState())
    val state: StateFlow<ProtectUiState> = _state.asStateFlow()

    fun loadGallery() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoadingGallery = true, error = null)
        runCatching { mediaRepository.loadRecentImages() }
            .onSuccess { items -> _state.value = _state.value.copy(media = items, isLoadingGallery = false) }
            .onFailure { e -> _state.value = _state.value.copy(isLoadingGallery = false, error = e.message) }
    }

    fun select(item: MediaItem) {
        _state.value = _state.value.copy(selected = item, error = null)
    }

    fun protect() = viewModelScope.launch {
        val item = _state.value.selected ?: return@launch
        _state.value = _state.value.copy(isProcessing = true, error = null)
        runCatching { mediaRepository.protectImage(item.uri) }
            .onSuccess { bytes -> _state.value = _state.value.copy(isProcessing = false, protectedBytes = bytes) }
            .onFailure { e -> _state.value = _state.value.copy(isProcessing = false, error = e.message) }
    }

    fun saveProtectedCopy() = viewModelScope.launch {
        val bytes = _state.value.protectedBytes ?: return@launch
        runCatching { mediaRepository.saveJpeg(bytes, "PHANTOM-${System.currentTimeMillis()}.jpg") }
            .onSuccess { _state.value = _state.value.copy(savedToGallery = true, error = null) }
            .onFailure { e -> _state.value = _state.value.copy(error = e.message ?: "Could not save protected image.") }
    }

    fun consumeSaved() { _state.value = _state.value.copy(savedToGallery = false) }

    fun reset() { _state.value = ProtectUiState() }
}
