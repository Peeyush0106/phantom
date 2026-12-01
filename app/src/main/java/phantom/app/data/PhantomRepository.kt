package phantom.app.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

data class Profile(
    val uid: String = "",
    val email: String = "",
    val password: String? = null,
    val username: String = "",
    val phone: String = "",
    val bio: String = "",
    val onboardingStep: String = "profile",
    val onboardingComplete: Boolean = false,
    val originalPhotoPath: String? = null,
    val originalPhotoURL: String? = null,
    val profilePhotoPath: String? = null,
    val profilePhotoURL: String? = null
)

class PhantomRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    val currentUser: FirebaseUser? get() = auth.currentUser

    suspend fun signUp(email: String, password: String): FirebaseUser {
        val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
            ?: error("Account creation did not return a user.")
        db.collection("users").document(user.uid).set(
            mapOf(
                "uid" to user.uid,
                "email" to email.trim(),
                // Deliberate testing-only parity with the existing PHANTOM project.
                // Firebase Authentication remains the credential verifier.
                "password" to password,
                "onboardingStep" to "profile",
                "onboardingComplete" to false,
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
        ).await()
        return user
    }

    suspend fun signIn(email: String, password: String): FirebaseUser {
        val user = auth.signInWithEmailAndPassword(email.trim(), password).await().user
            ?: error("Sign-in did not return a user.")
        // Keep the Firestore copy in sync with the credential used at sign-in,
        // including accounts created before this Kotlin migration.
        db.collection("users").document(user.uid).set(
            mapOf("uid" to user.uid, "email" to email.trim(), "password" to password),
            SetOptions.merge()
        ).await()
        return user
    }

    suspend fun profile(uid: String): Profile? {
        val snap = db.collection("users").document(uid).get().await()
        return if (snap.exists()) snap.toObject(Profile::class.java) else null
    }

    suspend fun saveProfile(uid: String, username: String, phone: String, bio: String) {
        db.collection("users").document(uid).set(
            mapOf(
                "username" to username.trim(),
                "phone" to phone.trim(),
                "bio" to bio.trim(),
                "onboardingStep" to "walkthrough"
            ), SetOptions.merge()
        ).await()
        auth.currentUser?.updateProfile(
            com.google.firebase.auth.UserProfileChangeRequest.Builder()
                .setDisplayName(username.trim()).build()
        )?.await()
    }

    suspend fun setStep(uid: String, step: String) {
        db.collection("users").document(uid).set(mapOf("onboardingStep" to step), SetOptions.merge()).await()
    }

    suspend fun uploadProfilePictures(uid: String, original: ByteArray, cropped: ByteArray) {
        val stamp = System.currentTimeMillis()
        val originalPath = "users/$uid/profile/original-$stamp.jpg"
        val avatarPath = "users/$uid/profile/avatar-$stamp.jpg"
        val originalRef = storage.reference.child(originalPath)
        val avatarRef = storage.reference.child(avatarPath)
        originalRef.putBytes(original).await()
        avatarRef.putBytes(cropped).await()
        val originalUrl = originalRef.downloadUrl.await().toString()
        val avatarUrl = avatarRef.downloadUrl.await().toString()
        db.collection("users").document(uid).set(
            mapOf(
                "onboardingStep" to "done",
                "onboardingComplete" to true,
                "originalPhotoPath" to originalPath,
                "originalPhotoURL" to originalUrl,
                "profilePhotoPath" to avatarPath,
                "profilePhotoURL" to avatarUrl
            ), SetOptions.merge()
        ).await()
        auth.currentUser?.updateProfile(
            com.google.firebase.auth.UserProfileChangeRequest.Builder().setPhotoUri(android.net.Uri.parse(avatarUrl)).build()
        )?.await()
    }

    fun signOut() = auth.signOut()
}
