package com.sujay.fitness.profile

import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

@Singleton
class FirestoreUserProfileRepository @Inject constructor(
  private val firestore: FirebaseFirestore,
) : UserProfileRepository {

  override suspend fun ensureProfile(
    uid: String,
    email: String?,
    displayName: String?,
  ): Result<Unit> = runCatching {
    val ref = firestore.collection("users").document(uid)
    val snap = ref.get().await()
    val now = System.currentTimeMillis()

    if (!snap.exists()) {
      val profile = UserProfile(
        uid = uid,
        email = email,
        displayName = displayName,
        createdAtMs = now,
        updatedAtMs = now,
      )
      ref.set(profile).await()
    } else {
      // minimal non-destructive update
      val updates = mutableMapOf<String, Any?>(
        "updatedAtMs" to now,
      )
      if (snap.getString("email").isNullOrBlank() && !email.isNullOrBlank()) updates["email"] = email
      if (snap.getString("displayName").isNullOrBlank() && !displayName.isNullOrBlank()) updates["displayName"] = displayName
      ref.update(updates.filterValues { it != null }).await()
    }
  }
}

