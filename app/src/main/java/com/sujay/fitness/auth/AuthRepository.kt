package com.sujay.fitness.auth

import kotlinx.coroutines.flow.Flow

data class AuthUser(
  val uid: String,
  val email: String?,
  val displayName: String?,
)

sealed interface AuthState {
  data object Unknown : AuthState
  data object SignedOut : AuthState
  data class SignedIn(val user: AuthUser) : AuthState
}

interface AuthRepository {
  val authState: Flow<AuthState>

  suspend fun signInWithEmail(email: String, password: String): Result<Unit>
  suspend fun signUpWithEmail(email: String, password: String): Result<Unit>
  suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit>
  suspend fun signOut(): Result<Unit>
}

