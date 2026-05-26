package com.sujay.fitness.profile

interface UserProfileRepository {
  /**
   * Ensures `users/{uid}` exists after authentication.
   * Safe to call repeatedly.
   */
  suspend fun ensureProfile(
    uid: String,
    email: String?,
    displayName: String?,
  ): Result<Unit>
}

