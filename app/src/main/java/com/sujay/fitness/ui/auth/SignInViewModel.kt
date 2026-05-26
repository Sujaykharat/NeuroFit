package com.sujay.fitness.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujay.fitness.auth.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignInUiState(
  val email: String = "",
  val password: String = "",
  val isLoading: Boolean = false,
  val error: String? = null,
)

@HiltViewModel
class SignInViewModel @Inject constructor(
  private val authRepository: AuthRepository,
) : ViewModel() {
  private val _state = MutableStateFlow(SignInUiState())
  val state: StateFlow<SignInUiState> = _state

  fun onEmailChange(v: String) = _state.update { it.copy(email = v, error = null) }
  fun onPasswordChange(v: String) = _state.update { it.copy(password = v, error = null) }

  fun signIn() {
    val (email, password) = _state.value.let { it.email.trim() to it.password }
    if (email.isBlank() || password.length < 6) {
      _state.update { it.copy(error = "Enter a valid email and password (6+ chars).") }
      return
    }
    viewModelScope.launch {
      _state.update { it.copy(isLoading = true, error = null) }
      val res = authRepository.signInWithEmail(email, password)
      _state.update { it.copy(isLoading = false, error = res.exceptionOrNull()?.message) }
    }
  }

  fun signUp() {
    val (email, password) = _state.value.let { it.email.trim() to it.password }
    if (email.isBlank() || password.length < 6) {
      _state.update { it.copy(error = "Enter a valid email and password (6+ chars).") }
      return
    }
    viewModelScope.launch {
      _state.update { it.copy(isLoading = true, error = null) }
      val res = authRepository.signUpWithEmail(email, password)
      _state.update { it.copy(isLoading = false, error = res.exceptionOrNull()?.message) }
    }
  }

  fun signInWithGoogleIdToken(idToken: String) {
    viewModelScope.launch {
      _state.update { it.copy(isLoading = true, error = null) }
      val res = authRepository.signInWithGoogleIdToken(idToken)
      _state.update { it.copy(isLoading = false, error = res.exceptionOrNull()?.message) }
    }
  }
}

