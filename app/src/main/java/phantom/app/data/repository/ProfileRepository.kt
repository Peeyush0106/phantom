package phantom.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import phantom.app.data.model.OnboardingStep
import phantom.app.data.model.Profile
import javax.inject.Inject

interface ProfileRepository {
    suspend fun ensureUserDocument(uid: String, email: String)
    suspend fun profile(uid: String): Profile?
    suspend fun saveProfileDetails(uid: String, username: String, phone: String, bio: String)
    suspend fun updateProfileFields(uid: String, username: String, phone: String, bio: String)
    suspend fun setOnboardingStep(uid: String, step: OnboardingStep)
    suspend fun uploadProfilePictures(uid: String, original: ByteArray, cropped: ByteArray)
}

private const val USERS = "users"

class ProfileRepositoryImpl @Inject constructor(
    private val db: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val auth: FirebaseAuth
) : ProfileRepository {

    /**
     * Called right after sign-up (and defensively on sign-in, for accounts
     * created before this migration) to make sure a Firestore profile
     * document exists. Stores only what the app actually reads back —
     * never the credential itself.
     */
    override suspend fun ensureUserDocument(uid: String, email: String) {
        db.collection(USERS).document(uid).set(
            mapOf(
                "uid" to uid,
                "email" to email.trim(),
                "onboardingStep" to OnboardingStep.PROFILE_DETAILS.wireValue,
                "onboardingComplete" to false,
                "createdAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
    }

    override suspend fun profile(uid: String): Profile? {
        val snap = db.collection(USERS).document(uid).get().await()
        if (!snap.exists()) return null
        return Profile(
            uid = snap.getString("uid") ?: uid,
            email = snap.getString("email").orEmpty(),
            username = snap.getString("username").orEmpty(),
            phone = snap.getString("phone").orEmpty(),
            bio = snap.getString("bio").orEmpty(),
            onboardingStep = OnboardingStep.fromWire(snap.getString("onboardingStep")),
            onboardingComplete = snap.getBoolean("onboardingComplete") ?: false,
            originalPhotoPath = snap.getString("originalPhotoPath"),
            originalPhotoURL = snap.getString("originalPhotoURL"),
            profilePhotoPath = snap.getString("profilePhotoPath"),
            profilePhotoURL = snap.getString("profilePhotoURL")
        )
    }

    override suspend fun saveProfileDetails(uid: String, username: String, phone: String, bio: String) {
        db.collection(USERS).document(uid).set(
            mapOf(
                "username" to username.trim(),
                "phone" to phone.trim(),
                "bio" to bio.trim(),
                "onboardingStep" to OnboardingStep.WALKTHROUGH.wireValue
            ),
            SetOptions.merge()
        ).await()
        auth.currentUser?.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(username.trim()).build()
        )?.await()
    }

    /**
     * Used by the post-onboarding Edit Profile screen. Deliberately does NOT
     * touch `onboardingStep` — unlike [saveProfileDetails], which is only
     * for the onboarding flow and intentionally advances the step. Reusing
     * that method here would silently regress an already-onboarded user
     * back into onboarding on their next app launch.
     */
    override suspend fun updateProfileFields(uid: String, username: String, phone: String, bio: String) {
        db.collection(USERS).document(uid).set(
            mapOf(
                "username" to username.trim(),
                "phone" to phone.trim(),
                "bio" to bio.trim()
            ),
            SetOptions.merge()
        ).await()
        auth.currentUser?.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(username.trim()).build()
        )?.await()
    }

    override suspend fun setOnboardingStep(uid: String, step: OnboardingStep) {
        db.collection(USERS).document(uid)
            .set(mapOf("onboardingStep" to step.wireValue), SetOptions.merge())
            .await()
    }

    override suspend fun uploadProfilePictures(uid: String, original: ByteArray, cropped: ByteArray) {
        val stamp = System.currentTimeMillis()
        val originalPath = "users/$uid/profile/original-$stamp.jpg"
        val avatarPath = "users/$uid/profile/avatar-$stamp.jpg"
        val originalRef = storage.reference.child(originalPath)
        val avatarRef = storage.reference.child(avatarPath)

        originalRef.putBytes(original).await()
        avatarRef.putBytes(cropped).await()

        val originalUrl = originalRef.downloadUrl.await().toString()
        val avatarUrl = avatarRef.downloadUrl.await().toString()

        db.collection(USERS).document(uid).set(
            mapOf(
                "onboardingStep" to OnboardingStep.DONE.wireValue,
                "onboardingComplete" to true,
                "originalPhotoPath" to originalPath,
                "originalPhotoURL" to originalUrl,
                "profilePhotoPath" to avatarPath,
                "profilePhotoURL" to avatarUrl
            ),
            SetOptions.merge()
        ).await()

        auth.currentUser?.updateProfile(
            UserProfileChangeRequest.Builder()
                .setPhotoUri(android.net.Uri.parse(avatarUrl)).build()
        )?.await()
    }
}
