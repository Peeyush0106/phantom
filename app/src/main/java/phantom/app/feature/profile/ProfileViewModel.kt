package phantom.app.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import phantom.app.data.model.Profile
import phantom.app.data.repository.AuthRepository
import phantom.app.data.repository.ProfileRepository
import javax.inject.Inject

data class ProfileUiState(
    val profile: Profile? = null,
    val isLoading: Boolean = true,
    val signedOut: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init { refresh() }

    /** Re-reads the profile — called on first load and again after returning from Edit Profile. */
    fun refresh() = viewModelScope.launch {
        val uid = authRepository.currentUser?.uid
        val profile = uid?.let { runCatching { profileRepository.profile(it) }.getOrNull() }
        _state.value = _state.value.copy(profile = profile, isLoading = false)
    }

    fun signOut() {
        authRepository.signOut()
        _state.value = _state.value.copy(signedOut = true)
    }
}
