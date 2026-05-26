package com.sujay.fitness.ui.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujay.fitness.data.AiRequestManager
import com.sujay.fitness.data.PlanRepository
import com.sujay.fitness.data.UserPreferences
import com.sujay.fitness.data.WorkoutHistory
import com.sujay.fitness.data.WorkoutHistoryManager
import com.sujay.fitness.data.WorkoutProgressManager
import com.sujay.fitness.data.FitnessProgressManager
import com.sujay.fitness.utils.WorkoutDay
import com.sujay.fitness.utils.Exercise
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

data class WorkoutUiState(
    val aiPlan: List<WorkoutDay>? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRateLimited: Boolean = false,
    val fitnessProgress: FitnessProgressManager.FitnessProgress? = null,
    val userProfile: Map<String, String> = emptyMap(),
    val workoutHistory: List<WorkoutHistory> = emptyList(),
    val currentStreak: Int = 0,
    val totalWorkouts: Int = 0
)

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val planRepository: PlanRepository,
    private val aiRequestManager: AiRequestManager,
    private val fitnessProgressManager: FitnessProgressManager,
    private val progressManager: WorkoutProgressManager,
    private val historyManager: WorkoutHistoryManager,
    private val userPrefs: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutUiState())
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        combine(
            fitnessProgressManager.progress,
            userPrefs.userProfile,
            historyManager.history,
            aiRequestManager.isRateLimited
        ) { progress, profile, history, rateLimited ->
            _uiState.update { it.copy(
                fitnessProgress = progress,
                userProfile = profile,
                workoutHistory = history,
                isRateLimited = rateLimited,
                currentStreak = profile["current_streak"]?.toIntOrNull() ?: 0,
                totalWorkouts = profile["total_workouts_completed"]?.toIntOrNull() ?: 0
            ) }
            
            // Auto-load plan if it's not loaded yet and profile is available
            if (_uiState.value.aiPlan == null && profile.isNotEmpty()) {
                loadPlan()
            }
        }.launchIn(viewModelScope)

        viewModelScope.launch {
            fitnessProgressManager.checkAndAdvanceDay()
        }
    }

    fun loadPlan(force: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val plan = planRepository.getWorkoutPlan(force)
                _uiState.update { it.copy(aiPlan = plan, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun completeWorkout(day: WorkoutDay, dayNum: Int, minutes: Int) {
        viewModelScope.launch {
            fitnessProgressManager.setWorkoutDone(dayNum)
            historyManager.addHistory(
                WorkoutHistory(
                    date = System.currentTimeMillis(),
                    workoutTitle = day.title,
                    duration = minutes,
                    caloriesBurned = 250
                )
            )
        }
    }

    fun startNextWeek() {
        viewModelScope.launch {
            fitnessProgressManager.startNextWeek()
        }
    }

    fun replaceExercise(dayIdx: Int, exerciseIdx: Int, newName: String) {
        val currentPlan = _uiState.value.aiPlan ?: return
        val newPlan = currentPlan.mapIndexed { di: Int, day: WorkoutDay ->
            if (di == dayIdx) {
                val newExs = day.exercises.mapIndexed { ei: Int, ex: Exercise ->
                    if (ei == exerciseIdx) ex.copy(name = newName) else ex
                }
                day.copy(exercises = newExs)
            } else day
        }
        _uiState.update { it.copy(aiPlan = newPlan) }
        viewModelScope.launch {
            progressManager.savePlan(Json.encodeToString(newPlan))
        }
    }
}
