package phantom.app.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import phantom.app.data.repository.AuthRepository
import javax.inject.Inject

data class SettingsUiState(
    val email: String? = null,
    val signedOut: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState(email = authRepository.currentUser?.email))
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    fun signOut() {
        authRepository.signOut()
        _state.value = _state.value.copy(signedOut = true)
    }
}
