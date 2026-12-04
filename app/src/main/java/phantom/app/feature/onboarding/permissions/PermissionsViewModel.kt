package phantom.app.feature.onboarding.permissions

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

data class PermissionsUiState(
    val error: String? = null,
    val granted: Boolean = false,
    val signedOut: Boolean = false
)

@HiltViewModel
class PermissionsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PermissionsUiState())
    val state: StateFlow<PermissionsUiState> = _state.asStateFlow()

    fun signOut() {
        authRepository.signOut()
        _state.value = _state.value.copy(signedOut = true)
    }

    fun onPermissionResult(fullAccessGranted: Boolean) {
        if (fullAccessGranted) {
            _state.value = _state.value.copy(error = null, granted = true)
            viewModelScope.launch {
                val uid = authRepository.currentUser?.uid ?: return@launch
                runCatching { profileRepository.setOnboardingStep(uid, OnboardingStep.PICTURE) }
            }
        } else {
            _state.value = _state.value.copy(
                error = "Full photo and video access is required. Enable it in Settings, then try again."
            )
        }
    }

    fun consumeGranted() { _state.value = _state.value.copy(granted = false) }
}
