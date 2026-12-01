
package phantom.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import phantom.app.data.DetectorReport
import phantom.app.data.MediaItem
import phantom.app.data.MediaTools
import phantom.app.data.PhantomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class PhantomState(
    val user: FirebaseUser? = null,
    val profile: phantom.app.data.Profile? = null,
    val screen: String = "auth",
    val authMode: String = "signin",
    val loading: Boolean = false,
    val error: String? = null,
    val media: List<MediaItem> = emptyList(),
    val selected: MediaItem? = null,
    val protectedBytes: ByteArray? = null,
    val report: DetectorReport? = null
)

class PhantomViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = PhantomRepository()

    private val _state = MutableStateFlow(
        PhantomState(user = repo.currentUser)
    )

    val state: StateFlow<PhantomState> = _state

    init {
        repo.currentUser?.let { user ->
            loadRoute(user)
        }
    }

    private fun update(
        block: (PhantomState) -> PhantomState
    ) {
        _state.value = block(_state.value)
    }

    fun setMode(mode: String) {
        update {
            it.copy(
                authMode = mode,
                error = null
            )
        }
    }

    // ---------------------------------------------------------
    // AUTHENTICATION
    // ---------------------------------------------------------

    fun authenticate(email: String, password: String) =
        viewModelScope.launch {

            update {
                it.copy(
                    loading = true,
                    error = null
                )
            }

            runCatching {
                if (_state.value.authMode == "signup") {
                    repo.signUp(email, password)
                } else {
                    repo.signIn(email, password)
                }
            }.onSuccess { user ->
                update {
                    it.copy(user = user)
                }

                loadRoute(user)

            }.onFailure { exception ->
                update {
                    it.copy(
                        error = exception.message
                            ?: "Authentication failed.",
                        loading = false
                    )
                }
            }
        }

    // ---------------------------------------------------------
    // ONBOARDING ROUTING
    // ---------------------------------------------------------

    private fun loadRoute(user: FirebaseUser) =
        viewModelScope.launch {

            runCatching {
                repo.profile(user.uid)
            }.onSuccess { profile ->

                val nextScreen = when {
                    profile?.onboardingComplete == true ->
                        "home"

                    profile?.onboardingStep == "walkthrough" ->
                        "walkthrough"

                    profile?.onboardingStep == "permissions" ->
                        "permissions"

                    profile?.onboardingStep == "picture" ->
                        "profile-picture"

                    else ->
                        "profile-details"
                }

                update {
                    it.copy(
                        profile = profile,
                        screen = nextScreen,
                        loading = false,
                        error = null
                    )
                }

            }.onFailure { exception ->

                update {
                    it.copy(
                        screen = "profile-details",
                        loading = false,
                        error = exception.message
                    )
                }
            }
        }

    // ---------------------------------------------------------
    // PROFILE DETAILS
    // ---------------------------------------------------------

    fun saveDetails(
        username: String,
        phone: String,
        bio: String
    ) = viewModelScope.launch {

        val uid = _state.value.user?.uid
            ?: return@launch

        update {
            it.copy(
                loading = true,
                error = null
            )
        }

        runCatching {
            repo.saveProfile(
                uid,
                username,
                phone,
                bio
            )
        }.onSuccess {

            repo.setStep(uid, "walkthrough")

            update {
                it.copy(
                    screen = "walkthrough",
                    loading = false,
                    error = null
                )
            }

        }.onFailure { exception ->

            update {
                it.copy(
                    loading = false,
                    error = exception.message
                )
            }
        }
    }

    // ---------------------------------------------------------
    // ONBOARDING PROGRESS
    // ---------------------------------------------------------

    fun advance(
        step: String,
        screen: String
    ) = viewModelScope.launch {

        val uid = _state.value.user?.uid

        if (uid != null) {
            runCatching {
                repo.setStep(uid, step)
            }.onFailure { exception ->
                update {
                    it.copy(error = exception.message)
                }
                return@launch
            }
        }

        update {
            it.copy(
                screen = screen,
                error = null
            )
        }
    }

    // ---------------------------------------------------------
    // GALLERY
    // ---------------------------------------------------------

    fun loadGallery(
        targetScreen: String = "profile-picture"
    ) {

        update {
            it.copy(
                loading = true,
                error = null
            )
        }

        val result = runCatching {
            MediaTools.loadRecentImages(getApplication())
        }

        result.onSuccess { items ->

            update {
                it.copy(
                    media = items,
                    selected = null,
                    screen = targetScreen,
                    loading = false,
                    error = null
                )
            }

        }.onFailure { exception ->

            update {
                it.copy(
                    loading = false,
                    error = exception.message
                        ?: "Unable to load gallery."
                )
            }
        }
    }

    fun select(item: MediaItem) {
        update {
            it.copy(
                selected = item,
                error = null
            )
        }
    }

    // ---------------------------------------------------------
    // IMAGE PROTECTION
    // ---------------------------------------------------------

    fun protect() = viewModelScope.launch {

        val item = _state.value.selected
            ?: return@launch

        update {
            it.copy(
                loading = true,
                error = null
            )
        }

        runCatching {
            MediaTools.protectImage(
                getApplication<Application>().contentResolver,
                item.uri
            )
        }.onSuccess { bytes ->

            update {
                it.copy(
                    protectedBytes = bytes,
                    loading = false,
                    screen = "protected-result",
                    error = null
                )
            }

        }.onFailure { exception ->

            update {
                it.copy(
                    loading = false,
                    error = exception.message
                )
            }
        }
    }

    // ---------------------------------------------------------
    // AI IMAGE DETECTOR
    // ---------------------------------------------------------

    fun inspect() = viewModelScope.launch {

        val item = _state.value.selected
            ?: return@launch

        update {
            it.copy(
                loading = true,
                error = null
            )
        }

        runCatching {
            MediaTools.inspect(
                getApplication<Application>().contentResolver,
                item.uri
            )
        }.onSuccess { report ->

            update {
                it.copy(
                    report = report,
                    loading = false,
                    screen = "report",
                    error = null
                )
            }

        }.onFailure { exception ->

            update {
                it.copy(
                    loading = false,
                    error = exception.message
                )
            }
        }
    }

    // ---------------------------------------------------------
    // PROFILE PICTURE
    // ---------------------------------------------------------

    fun finishProfilePicture() = viewModelScope.launch {

        val uid = _state.value.user?.uid
            ?: return@launch

        val user = _state.value.user
            ?: return@launch

        val item = _state.value.selected

        if (item == null) {
            update {
                it.copy(
                    error = "Choose a profile picture first."
                )
            }
            return@launch
        }

        update {
            it.copy(
                loading = true,
                error = null
            )
        }

        runCatching {

            val resolver =
                getApplication<Application>().contentResolver

            val original = MediaTools.readBytes(
                resolver,
                item.uri
            )

            val bitmap =
                android.graphics.BitmapFactory.decodeByteArray(
                    original,
                    0,
                    original.size
                ) ?: error("Unable to decode profile picture.")

            try {
                val side = minOf(
                    bitmap.width,
                    bitmap.height
                )

                val left = (bitmap.width - side) / 2
                val top = (bitmap.height - side) / 2

                val square =
                    android.graphics.Bitmap.createBitmap(
                        bitmap,
                        left,
                        top,
                        side,
                        side
                    )

                try {
                    val output =
                        java.io.ByteArrayOutputStream()

                    square.compress(
                        android.graphics.Bitmap.CompressFormat.JPEG,
                        92,
                        output
                    )

                    repo.uploadProfilePictures(
                        uid,
                        original,
                        output.toByteArray()
                    )

                } finally {
                    square.recycle()
                }

            } finally {
                bitmap.recycle()
            }

        }.onSuccess {

            loadRoute(user)

        }.onFailure { exception ->

            update {
                it.copy(
                    loading = false,
                    error = exception.message
                        ?: "Unable to save profile picture."
                )
            }
        }
    }

    // ---------------------------------------------------------
    // GENERAL UI ACTIONS
    // ---------------------------------------------------------

    fun setError(message: String) {
        update {
            it.copy(error = message)
        }
    }

    fun updateScreen(screen: String) {
        update {
            it.copy(
                screen = screen,
                error = null
            )
        }
    }

    fun saveProtectedCopy() = viewModelScope.launch {

        val bytes = _state.value.protectedBytes
            ?: return@launch

        runCatching {
            MediaTools.saveJpeg(
                getApplication(),
                bytes,
                "PHANTOM-${System.currentTimeMillis()}.jpg"
            )
        }.onSuccess {

            update {
                it.copy(error = null)
            }

        }.onFailure { exception ->

            update {
                it.copy(
                    error = exception.message
                        ?: "Could not save protected image."
                )
            }
        }
    }

    fun backHome() {
        update {
            it.copy(
                screen = "home",
                selected = null,
                error = null
            )
        }
    }

    fun signOut() {
        repo.signOut()

        _state.value = PhantomState()
    }
}
