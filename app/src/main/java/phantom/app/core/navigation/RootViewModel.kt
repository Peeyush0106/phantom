package phantom.app.core.navigation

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

sealed interface RootUiState {
    data object Resolving : RootUiState
    data class Resolved(val start: Destination) : RootUiState
}

/**
 * Decides, once at process start, whether the user should land on sign-in,
 * resume onboarding partway through, or go straight to Home. This replaces
 * the old single god-ViewModel's string-based screen field.
 */
@HiltViewModel
class RootViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _state = MutableStateFlow<RootUiState>(RootUiState.Resolving)
    val state: StateFlow<RootUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val user = authRepository.currentUser
            val start = if (user == null) {
                Destination.SignIn
            } else {
                val profile = runCatching { profileRepository.profile(user.uid) }.getOrNull()
                when {
                    profile?.onboardingComplete == true -> Destination.Home
                    profile == null -> Destination.ProfileDetails
                    else -> when (profile.onboardingStep) {
                        OnboardingStep.PROFILE_DETAILS -> Destination.ProfileDetails
                        OnboardingStep.WALKTHROUGH -> Destination.Walkthrough
                        OnboardingStep.PERMISSIONS -> Destination.Permissions
                        OnboardingStep.PICTURE -> Destination.ProfilePicture
                        OnboardingStep.DONE -> Destination.Home
                    }
                }
            }
            _state.value = RootUiState.Resolved(start)
        }
    }
}
