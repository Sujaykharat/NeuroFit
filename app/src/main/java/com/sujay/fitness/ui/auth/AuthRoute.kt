package com.sujay.fitness.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.sujay.fitness.R

@Composable
fun AuthRoute(vm: SignInViewModel) {
  val state by vm.state.collectAsState()
  AuthScreen(
    state = state,
    onEmailChange = vm::onEmailChange,
    onPasswordChange = vm::onPasswordChange,
    onSignIn = vm::signIn,
    onSignUp = vm::signUp,
    onGoogleIdToken = vm::signInWithGoogleIdToken,
  )
}

@Composable
private fun AuthScreen(
  state: SignInUiState,
  onEmailChange: (String) -> Unit,
  onPasswordChange: (String) -> Unit,
  onSignIn: () -> Unit,
  onSignUp: () -> Unit,
  onGoogleIdToken: (String) -> Unit,
) {
  val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val context = LocalContext.current

  val googleClient = remember {
    runCatching {
      val webClientId = context.getString(R.string.default_web_client_id)
      val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken(webClientId)
        .requestEmail()
        .build()
      GoogleSignIn.getClient(context, gso)
    }.getOrNull()
  }

  val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
    val data = result.data ?: return@rememberLauncherForActivityResult
    val task = GoogleSignIn.getSignedInAccountFromIntent(data)
    try {
      val account = task.getResult(ApiException::class.java)
      val token = account.idToken
      if (!token.isNullOrBlank()) onGoogleIdToken(token)
    } catch (_: Exception) {
      // Error is surfaced via Firebase sign-in or can be added to state later.
    }
  }

  Column(
    modifier = Modifier
      .padding(top = topPadding + 24.dp, start = 16.dp, end = 16.dp, bottom = 24.dp)
      .imePadding(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text("Welcome back", style = MaterialTheme.typography.titleLarge)
    Text(
      "Sign in to sync workouts, diet logs, and AI coaching across devices.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Surface(
      shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
      tonalElevation = 2.dp,
      shadowElevation = 10.dp,
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = state.email,
          onValueChange = onEmailChange,
          modifier = Modifier.fillMaxWidth(),
          label = { Text("Email") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          singleLine = true,
        )
        OutlinedTextField(
          value = state.password,
          onValueChange = onPasswordChange,
          modifier = Modifier.fillMaxWidth(),
          label = { Text("Password") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
        )

        if (state.error != null) {
          Text(state.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(4.dp))

        Button(
          onClick = onSignIn,
          enabled = !state.isLoading,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(if (state.isLoading) "Signing in..." else "Sign in")
        }
        Button(
          onClick = onSignUp,
          enabled = !state.isLoading,
          modifier = Modifier.fillMaxWidth(),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
          Text("Create account", color = MaterialTheme.colorScheme.onSurface)
        }

        OutlinedButton(
          onClick = {
            if (googleClient != null) launcher.launch(googleClient.signInIntent)
          },
          enabled = !state.isLoading && googleClient != null,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Continue with Google")
        }

        if (googleClient == null) {
          Text(
            "Add Firebase config (google-services.json) to enable Google Sign-In.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

