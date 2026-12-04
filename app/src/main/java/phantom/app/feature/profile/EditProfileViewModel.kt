package phantom.app.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import phantom.app.data.repository.AuthRepository
import phantom.app.data.repository.ProfileRepository
import javax.inject.Inject

data class EditProfileUiState(
    val username: String = "",
    val phone: String = "",
    val bio: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _state = MutableStateFlow(EditProfileUiState())
    val state: StateFlow<EditProfileUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val uid = authRepository.currentUser?.uid
            val profile = uid?.let { runCatching { profileRepository.profile(it) }.getOrNull() }
            _state.value = _state.value.copy(
                username = profile?.username.orEmpty(),
                phone = profile?.phone.orEmpty(),
                bio = profile?.bio.orEmpty(),
                isLoading = false
            )
        }
    }

    fun onUsernameChange(value: String) { _state.value = _state.value.copy(username = value, error = null) }
    fun onPhoneChange(value: String) { _state.value = _state.value.copy(phone = value, error = null) }
    fun onBioChange(value: String) { _state.value = _state.value.copy(bio = value, error = null) }
    fun consumeSaved() { _state.value = _state.value.copy(saved = false) }

    fun save() = viewModelScope.launch {
        val uid = authRepository.currentUser?.uid ?: return@launch
        val current = _state.value
        _state.value = current.copy(isSaving = true, error = null)

        runCatching {
            profileRepository.updateProfileFields(uid, current.username, current.phone, current.bio)
        }.onSuccess {
            _state.value = _state.value.copy(isSaving = false, saved = true)
        }.onFailure { e ->
            _state.value = _state.value.copy(isSaving = false, error = e.message ?: "Unable to save changes.")
        }
    }
}
