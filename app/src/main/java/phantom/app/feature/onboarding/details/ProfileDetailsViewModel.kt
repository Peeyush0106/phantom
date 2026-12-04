package phantom.app.feature.onboarding.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import phantom.app.data.model.OnboardingStep
import phantom.app.data.repository.AuthRepository
import phantom.app.data.repository.ProfileRepository
import javax.inject.Inject

data class ProfileDetailsUiState(
    val username: String = "",
    val phone: String = "",
    val bio: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

@HiltViewModel
class ProfileDetailsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileDetailsUiState())
    val state: StateFlow<ProfileDetailsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val uid = authRepository.currentUser?.uid ?: return@launch
            profileRepository.profile(uid)?.let { profile ->
                _state.value = _state.value.copy(
                    username = profile.username,
                    phone = profile.phone,
                    bio = profile.bio
                )
            }
        }
    }

    fun onUsernameChange(value: String) { _state.value = _state.value.copy(username = value, error = null) }
    fun onPhoneChange(value: String) { _state.value = _state.value.copy(phone = value, error = null) }
    fun onBioChange(value: String) { _state.value = _state.value.copy(bio = value, error = null) }
    fun consumeSaved() { _state.value = _state.value.copy(saved = false) }

    fun save() = viewModelScope.launch {
        val uid = authRepository.currentUser?.uid ?: return@launch
        val current = _state.value
        _state.value = current.copy(isLoading = true, error = null)

        runCatching {
            profileRepository.saveProfileDetails(uid, current.username, current.phone, current.bio)
            profileRepository.setOnboardingStep(uid, OnboardingStep.WALKTHROUGH)
        }.onSuccess {
            _state.value = _state.value.copy(isLoading = false, saved = true)
        }.onFailure { exception ->
            _state.value = _state.value.copy(isLoading = false, error = exception.message)
        }
    }
}
