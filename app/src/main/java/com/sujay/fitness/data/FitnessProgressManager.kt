package com.sujay.fitness.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FitnessProgressManager @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context,
    private val userPrefs: UserPreferences
) {
    private val tag = "FITNESS_PROGRESS"

    data class FitnessProgress(
        val currentDay: Int,
        val lastCompletedDayNum: Int,
        val lastCompletedDate: Long,
        val weekNumber: Int,
        val isWorkoutDone: Boolean,
        val isNutritionDone: Boolean
    )

    val progress: Flow<FitnessProgress> = context.dataStore.data.map { prefs ->
        FitnessProgress(
            currentDay = prefs[UserPreferences.CURRENT_FITNESS_DAY] ?: 1,
            lastCompletedDayNum = prefs[UserPreferences.LAST_COMPLETED_DAY_NUM] ?: 0,
            lastCompletedDate = prefs[UserPreferences.LAST_COMPLETED_DATE] ?: 0L,
            weekNumber = prefs[UserPreferences.WEEK_NUMBER] ?: 1,
            isWorkoutDone = prefs[UserPreferences.IS_WORKOUT_DONE] ?: false,
            isNutritionDone = prefs[UserPreferences.IS_NUTRITION_DONE] ?: false
        )
    }

    suspend fun checkAndAdvanceDay() {
        val current = progress.first()
        val now = System.currentTimeMillis()
        
        if (current.lastCompletedDate == 0L) return

        // If today is a new day relative to when we last completed a FULL day
        if (isNewDay(current.lastCompletedDate, now)) {
            // We only advance IF we are still on the day that was finished
            if (current.currentDay == current.lastCompletedDayNum) {
                Log.d(tag, "Advancing day from ${current.currentDay} to ${current.currentDay + 1}")
                userPrefs.saveFitnessProgress(
                    day = current.currentDay + 1,
                    date = current.lastCompletedDate, // Keep same date until THIS day is finished
                    week = current.weekNumber,
                    workoutDone = false,
                    nutritionDone = false
                )
            }
        }
    }

    suspend fun setWorkoutDone(day: Int) {
        val current = progress.first()
        val now = System.currentTimeMillis()
        
        if (current.isWorkoutDone) return

        val nutritionAlreadyDone = current.isNutritionDone && current.currentDay == day
        
        userPrefs.saveFitnessProgress(
            day = current.currentDay,
            date = if (nutritionAlreadyDone) now else current.lastCompletedDate,
            week = current.weekNumber,
            completedDayNum = if (nutritionAlreadyDone) day else current.lastCompletedDayNum,
            workoutDone = true,
            updateStreak = true
        )
        userPrefs.incrementWorkoutStats()
        userPrefs.markUpdated()
    }

    suspend fun setNutritionDone(day: Int) {
        val current = progress.first()
        val now = System.currentTimeMillis()
        
        if (current.isNutritionDone) return

        val workoutAlreadyDone = current.isWorkoutDone && current.currentDay == day
        
        userPrefs.saveFitnessProgress(
            day = current.currentDay,
            date = if (workoutAlreadyDone) now else current.lastCompletedDate,
            week = current.weekNumber,
            completedDayNum = if (workoutAlreadyDone) day else current.lastCompletedDayNum,
            nutritionDone = true
        )
        userPrefs.incrementNutritionStats()
        userPrefs.markUpdated()
    }

    suspend fun startNextWeek() {
        val current = progress.first()
        userPrefs.saveFitnessProgress(
            day = 1,
            date = 0L, 
            week = current.weekNumber + 1,
            completedDayNum = 0,
            workoutDone = false,
            nutritionDone = false
        )
        userPrefs.clearWeeklyWorkoutStats()
        userPrefs.clearWeeklyNutritionStats()
        userPrefs.markUpdated()
    }

    private fun isNewDay(lastDate: Long, now: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = lastDate }
        val cal2 = Calendar.getInstance().apply { timeInMillis = now }
        return cal1.get(Calendar.YEAR) != cal2.get(Calendar.YEAR) ||
               cal1.get(Calendar.DAY_OF_YEAR) != cal2.get(Calendar.DAY_OF_YEAR)
    }
}
