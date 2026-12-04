package phantom.app.feature.onboarding.walkthrough

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import phantom.app.data.model.OnboardingStep
import phantom.app.data.repository.AuthRepository
import phantom.app.data.repository.ProfileRepository
import javax.inject.Inject

@HiltViewModel
class WalkthroughViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    fun markWalkthroughSeen() = viewModelScope.launch {
        val uid = authRepository.currentUser?.uid ?: return@launch
        runCatching { profileRepository.setOnboardingStep(uid, OnboardingStep.PERMISSIONS) }
    }
}
