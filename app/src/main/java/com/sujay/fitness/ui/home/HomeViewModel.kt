package com.sujay.fitness.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
  val isLoading: Boolean = true,
  val greetingName: String = "Sujay",
  val dailyWorkout: String = "AI: Upper-body strength (35 min)",
  val caloriesConsumed: Int = 1420,
  val caloriesBurned: Int = 380,
  val weightKg: Double = 74.2,
  val steps: Int = 6230,
  val streakDays: Int = 6,
  val quote: String = "Consistency beats intensity.",
)

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {
  private val _state = MutableStateFlow(HomeUiState())
  val state: StateFlow<HomeUiState> = _state

  init {
    viewModelScope.launch {
      delay(900) // demo skeleton
      _state.update { it.copy(isLoading = false) }
    }
  }
}

