package com.sujay.fitness.data

import android.content.Context
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.*

class WorkoutProgressManager(private val context: Context) {

    private val userPrefs = UserPreferences(context)

    data class Progress(
        val currentDayIdx: Int,
        val completedCount: Int,
        val totalCompleted: Int,
        val currentStreak: Int,
        val lastCompletedDate: Long,
        val weekNumber: Int,
        val savedPlanJson: String
    )

    val progress: Flow<Progress> = context.dataStore.data.map { prefs ->
        Progress(
            currentDayIdx = prefs[UserPreferences.CURRENT_WORKOUT_DAY_IDX] ?: 0,
            completedCount = prefs[UserPreferences.COMPLETED_WORKOUTS_COUNT] ?: 0,
            totalCompleted = prefs[UserPreferences.TOTAL_WORKOUTS_COMPLETED] ?: 0,
            currentStreak = prefs[UserPreferences.CURRENT_STREAK] ?: 0,
            lastCompletedDate = prefs[UserPreferences.LAST_COMPLETED_DATE] ?: 0L,
            weekNumber = prefs[UserPreferences.WEEK_NUMBER] ?: 1,
            savedPlanJson = prefs[UserPreferences.WORKOUT_PLAN] ?: ""
        )
    }

    suspend fun savePlan(json: String) {
        userPrefs.saveWorkoutPlan(json, "Gemini AI", System.currentTimeMillis())
        userPrefs.markUpdated()
    }

    fun canWorkoutToday(lastDate: Long): Boolean {
        if (lastDate == 0L) return true
        return !isSameDay(lastDate, System.currentTimeMillis())
    }

    suspend fun completeWorkout() {
        context.dataStore.edit { prefs ->
            val now = System.currentTimeMillis()
            val lastDate = prefs[UserPreferences.LAST_COMPLETED_DATE] ?: 0L
            
            if (isSameDay(lastDate, now)) return@edit 

            val currentStreak = prefs[UserPreferences.CURRENT_STREAK] ?: 0
            val longestStreak = prefs[UserPreferences.LONGEST_STREAK] ?: 0
            
            val newStreak = when {
                lastDate == 0L -> 1
                isConsecutiveDay(lastDate, now) -> currentStreak + 1
                else -> 1
            }
            
            prefs[UserPreferences.CURRENT_STREAK] = newStreak
            if (newStreak > longestStreak) {
                prefs[UserPreferences.LONGEST_STREAK] = newStreak
            }
            prefs[UserPreferences.LAST_COMPLETED_DATE] = now
            
            val currentIdx = prefs[UserPreferences.CURRENT_WORKOUT_DAY_IDX] ?: 0
            val completedCount = prefs[UserPreferences.COMPLETED_WORKOUTS_COUNT] ?: 0
            val totalCompleted = prefs[UserPreferences.TOTAL_WORKOUTS_COMPLETED] ?: 0
            
            prefs[UserPreferences.CURRENT_WORKOUT_DAY_IDX] = currentIdx + 1
            prefs[UserPreferences.COMPLETED_WORKOUTS_COUNT] = completedCount + 1
            prefs[UserPreferences.TOTAL_WORKOUTS_COMPLETED] = totalCompleted + 1
            
            prefs[UserPreferences.LAST_UPDATED_MS] = System.currentTimeMillis()
        }
    }

    suspend fun checkAndRecordMissedWorkouts(historyManager: WorkoutHistoryManager) {
        context.dataStore.edit { prefs ->
            val lastDate = prefs[UserPreferences.LAST_COMPLETED_DATE] ?: 0L
            if (lastDate == 0L) return@edit

            val now = Calendar.getInstance()
            val last = Calendar.getInstance().apply { timeInMillis = lastDate }
            
            // Start checking from the day after the last completion
            last.add(Calendar.DAY_OF_YEAR, 1)
            last.set(Calendar.HOUR_OF_DAY, 0)
            last.set(Calendar.MINUTE, 0)
            last.set(Calendar.SECOND, 0)
            last.set(Calendar.MILLISECOND, 0)

            var updated = false
            while (last.before(now) && !isSameDay(last.timeInMillis, now.timeInMillis)) {
                // Record a skipped workout in history
                historyManager.addHistory(
                    WorkoutHistory(
                        date = last.timeInMillis,
                        workoutTitle = "Skipped Day",
                        duration = 0,
                        caloriesBurned = 0
                    )
                )
                last.add(Calendar.DAY_OF_YEAR, 1)
                updated = true
            }

            if (updated) {
                // If we missed days, streak is broken
                prefs[UserPreferences.CURRENT_STREAK] = 0
                prefs[UserPreferences.LAST_UPDATED_MS] = System.currentTimeMillis()
            }
        }
    }

    suspend fun startNextWeek() {
        context.dataStore.edit { prefs ->
            prefs[UserPreferences.CURRENT_WORKOUT_DAY_IDX] = 0
            prefs[UserPreferences.COMPLETED_WORKOUTS_COUNT] = 0
            val currentWeek = prefs[UserPreferences.WEEK_NUMBER] ?: 1
            prefs[UserPreferences.WEEK_NUMBER] = currentWeek + 1
            prefs[UserPreferences.LAST_UPDATED_MS] = System.currentTimeMillis()
        }
    }

    suspend fun resetWeeklyProgress() {
        context.dataStore.edit { prefs ->
            prefs[UserPreferences.CURRENT_WORKOUT_DAY_IDX] = 0
            prefs[UserPreferences.COMPLETED_WORKOUTS_COUNT] = 0
            prefs[UserPreferences.LAST_UPDATED_MS] = System.currentTimeMillis()
        }
    }

    private fun isConsecutiveDay(lastDate: Long, now: Long): Boolean {
        val lastCal = Calendar.getInstance().apply { timeInMillis = lastDate }
        val nowCal = Calendar.getInstance().apply { timeInMillis = now }
        
        lastCal.add(Calendar.DAY_OF_YEAR, 1)
        return lastCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
               lastCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)
    }

    private fun isSameDay(lastDate: Long, now: Long): Boolean {
        val lastCal = Calendar.getInstance().apply { timeInMillis = lastDate }
        val nowCal = Calendar.getInstance().apply { timeInMillis = now }
        return lastCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
               lastCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)
    }
}
