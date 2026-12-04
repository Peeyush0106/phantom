package phantom.app.data.model

/**
 * Mirrors the Firestore `users/{uid}` document.
 *
 * Deliberately excludes the user's password. Firebase Authentication is the
 * only credential store for this app — duplicating a plaintext password into
 * Firestore would turn a routine rules misconfiguration or leaked
 * service-account key into a full credential-stuffing incident, and nothing
 * in the app ever reads a password back out of Firestore. If a future
 * requirement needs to recognise "this is the same credential used
 * elsewhere," that should be solved with a one-way hash compared
 * server-side, not with the raw secret sitting in a document.
 */
data class Profile(
    val uid: String = "",
    val email: String = "",
    val username: String = "",
    val phone: String = "",
    val bio: String = "",
    val onboardingStep: OnboardingStep = OnboardingStep.PROFILE_DETAILS,
    val onboardingComplete: Boolean = false,
    val originalPhotoPath: String? = null,
    val originalPhotoURL: String? = null,
    val profilePhotoPath: String? = null,
    val profilePhotoURL: String? = null
)

enum class OnboardingStep(val wireValue: String) {
    PROFILE_DETAILS("profile"),
    WALKTHROUGH("walkthrough"),
    PERMISSIONS("permissions"),
    PICTURE("picture"),
    DONE("done");

    companion object {
        fun fromWire(value: String?): OnboardingStep =
            entries.firstOrNull { it.wireValue == value } ?: PROFILE_DETAILS
    }
}
