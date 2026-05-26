package com.sujay.fitness.data

import android.util.Log
import com.sujay.fitness.utils.Meal
import com.sujay.fitness.utils.WorkoutDay
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserSetupManager @Inject constructor(
    private val userPrefs: UserPreferences,
    private val planRepository: PlanRepository,
    private val syncManager: FirebaseSyncManager
) {
    private val tag = "USER_SETUP_MANAGER"

    sealed class SetupState {
        object Idle : SetupState()
        object SavingProfile : SetupState()
        object GeneratingWorkout : SetupState()
        object GeneratingNutrition : SetupState()
        object Finalizing : SetupState()
        object Success : SetupState()
        data class Error(val message: String) : SetupState()
    }

    private val _setupState = MutableStateFlow<SetupState>(SetupState.Idle)
    val setupState: StateFlow<SetupState> = _setupState

    suspend fun startSetup(
        height: String,
        weight: String,
        goal: String,
        activity: String,
        days: String,
        minutes: String,
        dietType: String,
        equipment: String
    ) {
        try {
            if (height.isBlank() || weight.isBlank() || goal.isBlank() || 
                activity.isBlank() || days.isBlank() || minutes.isBlank() || dietType.isBlank()) {
                _setupState.value = SetupState.Error("Please complete all profile fields.")
                return
            }

            _setupState.value = SetupState.SavingProfile
            userPrefs.saveProfile(height, weight, goal, activity, days, minutes)
            userPrefs.saveNutritionPrefs(dietType, "4", "Medium")
            userPrefs.saveCustomization(goal, days, minutes, "Gym", equipment)
            userPrefs.saveFitnessProgress(day = 1, date = 0L, week = 1, completedDayNum = 0, workoutDone = false, nutritionDone = false)
            userPrefs.clearWeeklyWorkoutStats()
            userPrefs.clearWeeklyNutritionStats()
            
            syncManager.pushLocalToCloud()
            delay(500)

            _setupState.value = SetupState.GeneratingWorkout
            val workoutPlan = planRepository.getWorkoutPlan(forceRegenerate = true)
            if (workoutPlan.isEmpty()) {
                throw Exception("Workout generation failed.")
            }

            _setupState.value = SetupState.GeneratingNutrition
            val nutritionPlan = planRepository.getNutritionPlan(forceRegenerate = true)
            if (nutritionPlan.isEmpty()) {
                throw Exception("Nutrition generation failed.")
            }

            _setupState.value = SetupState.Finalizing
            userPrefs.markUpdated()
            syncManager.pushLocalToCloud()
            
            _setupState.value = SetupState.Success
            
        } catch (e: Exception) {
            Log.e(tag, "Setup Failed: ${e.message}")
            _setupState.value = SetupState.Error(e.message ?: "An unexpected error occurred")
        }
    }
}
