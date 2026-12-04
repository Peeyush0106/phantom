package phantom.app.feature.onboarding.picture

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import phantom.app.data.model.MediaItem
import phantom.app.data.model.OnboardingStep
import phantom.app.data.repository.AuthRepository
import phantom.app.data.repository.MediaRepository
import phantom.app.data.repository.ProfileRepository
import javax.inject.Inject

data class ProfilePictureUiState(
    val media: List<MediaItem> = emptyList(),
    val selected: MediaItem? = null,
    val selectedBitmap: Bitmap? = null,
    val isLoadingGallery: Boolean = false,
    val isUploading: Boolean = false,
    val error: String? = null,
    val completed: Boolean = false
)

/**
 * Shared by [phantom.app.feature.onboarding.picture.ProfilePictureScreen] (gallery grid) and
 * the crop editor screen so the selected photo survives the navigation hop
 * between the two without re-reading the gallery or re-decoding the image.
 */
@HiltViewModel
class ProfilePictureViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val mediaRepository: MediaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfilePictureUiState())
    val state: StateFlow<ProfilePictureUiState> = _state.asStateFlow()

    fun loadGallery() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoadingGallery = true, error = null)
        runCatching { mediaRepository.loadRecentImages() }
            .onSuccess { items -> _state.value = _state.value.copy(media = items, isLoadingGallery = false) }
            .onFailure { e ->
                _state.value = _state.value.copy(isLoadingGallery = false, error = e.message ?: "Unable to load gallery.")
            }
    }

    /** Selects a photo and decodes it in memory so the crop editor can open immediately. */
    fun select(item: MediaItem, onReady: () -> Unit) = viewModelScope.launch {
        _state.value = _state.value.copy(selected = item, error = null, isUploading = true)
        runCatching {
            val bytes = mediaRepository.readBytes(item.uri)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: error("Unable to decode selected image.")
        }.onSuccess { bitmap ->
            _state.value = _state.value.copy(selectedBitmap = bitmap, isUploading = false)
            onReady()
        }.onFailure { e ->
            _state.value = _state.value.copy(isUploading = false, error = e.message ?: "Unable to open image.")
        }
    }

    fun confirmCrop(croppedJpeg: ByteArray) = viewModelScope.launch {
        val uid = authRepository.currentUser?.uid ?: return@launch
        val item = _state.value.selected ?: return@launch
        _state.value = _state.value.copy(isUploading = true, error = null)

        runCatching {
            val original = mediaRepository.readBytes(item.uri)
            profileRepository.uploadProfilePictures(uid, original, croppedJpeg)
            profileRepository.setOnboardingStep(uid, OnboardingStep.DONE)
        }.onSuccess {
            _state.value = _state.value.copy(isUploading = false, completed = true)
        }.onFailure { e ->
            _state.value = _state.value.copy(isUploading = false, error = e.message ?: "Unable to save profile picture.")
        }
    }

    fun consumeCompleted() { _state.value = _state.value.copy(completed = false) }
}
