package phantom.app.feature.auth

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

enum class AuthMode { SIGN_IN, SIGN_UP }

/** Where the nav host should land once authentication succeeds. */
sealed interface AuthOutcome {
    data object Onboarding : AuthOutcome
    data object Home : AuthOutcome
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val outcome: AuthOutcome? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun setMode(mode: AuthMode) {
        _state.value = _state.value.copy(mode = mode, error = null)
    }

    fun onEmailChange(value: String) {
        _state.value = _state.value.copy(email = value, error = null)
    }

    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(password = value, error = null)
    }

    fun consumeOutcome() {
        _state.value = _state.value.copy(outcome = null)
    }

    fun submit() = viewModelScope.launch {
        val current = _state.value
        _state.value = current.copy(isLoading = true, error = null)

        runCatching {
            val user = if (current.mode == AuthMode.SIGN_UP) {
                val created = authRepository.signUp(current.email, current.password)
                profileRepository.ensureUserDocument(created.uid, current.email)
                created
            } else {
                authRepository.signIn(current.email, current.password)
            }
            profileRepository.profile(user.uid)
        }.onSuccess { profile ->
            val outcome = if (profile?.onboardingComplete == true) AuthOutcome.Home else AuthOutcome.Onboarding
            _state.value = _state.value.copy(isLoading = false, outcome = outcome)
        }.onFailure { exception ->
            _state.value = _state.value.copy(
                isLoading = false,
                error = exception.message ?: "Authentication failed."
            )
        }
    }
}

/** Maps a profile's persisted onboarding step to the destination that should resume it. */
fun OnboardingStep.toResumeScreenOrNull(): String? = when (this) {
    OnboardingStep.PROFILE_DETAILS -> "profile-details"
    OnboardingStep.WALKTHROUGH -> "walkthrough"
    OnboardingStep.PERMISSIONS -> "permissions"
    OnboardingStep.PICTURE -> "picture"
    OnboardingStep.DONE -> null
}
