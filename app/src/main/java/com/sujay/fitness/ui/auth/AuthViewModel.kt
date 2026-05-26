package com.sujay.fitness.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujay.fitness.auth.AuthRepository
import com.sujay.fitness.auth.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
  private val authRepository: AuthRepository,
) : ViewModel() {
  val authState: StateFlow<AuthState> = authRepository.authState
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthState.Unknown)

  fun signOut() {
    viewModelScope.launch {
      authRepository.signOut()
    }
  }
}

