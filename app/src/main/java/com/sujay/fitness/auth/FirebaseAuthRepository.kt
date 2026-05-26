package com.sujay.fitness.auth

import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

@Singleton
class FirebaseAuthRepository @Inject constructor(
  private val auth: FirebaseAuth,
  @ApplicationContext private val context: Context,
) : AuthRepository {

  override val authState: Flow<AuthState> = callbackFlow {
    trySend(auth.currentUser.toAuthState())
    val listener = FirebaseAuth.AuthStateListener {
      trySend(it.currentUser.toAuthState())
    }
    auth.addAuthStateListener(listener)
    awaitClose { auth.removeAuthStateListener(listener) }
  }

  override suspend fun signInWithEmail(email: String, password: String): Result<Unit> =
    runCatching {
      auth.signInWithEmailAndPassword(email, password).await()
    }.map { }

  override suspend fun signUpWithEmail(email: String, password: String): Result<Unit> =
    runCatching {
      auth.createUserWithEmailAndPassword(email, password).await()
    }.map { }

  override suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit> =
    runCatching {
      val credential = GoogleAuthProvider.getCredential(idToken, null)
      auth.signInWithCredential(credential).await()
    }.map { }

  override suspend fun signOut(): Result<Unit> = runCatching {
    auth.signOut()
    
    // ✅ Properly sign out from Google to allow account picker next time
    try {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
        val googleSignInClient = GoogleSignIn.getClient(context, gso)
        googleSignInClient.signOut().await()
    } catch (e: Exception) {
        // Silently fail if Google Sign-In wasn't used or client creation fails
    }
  }
}

private fun com.google.firebase.auth.FirebaseUser?.toAuthState(): AuthState =
  if (this == null) {
    AuthState.SignedOut
  } else {
    AuthState.SignedIn(
      AuthUser(uid = uid, email = email, displayName = displayName),
    )
  }

