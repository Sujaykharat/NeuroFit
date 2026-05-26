package com.sujay.fitness.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        val ONBOARDED = booleanPreferencesKey("onboarded")

        val HEIGHT   = stringPreferencesKey("height")
        val WEIGHT   = stringPreferencesKey("weight")
        val GOAL     = stringPreferencesKey("goal")
        val ACTIVITY = stringPreferencesKey("activity")
        val DAYS     = stringPreferencesKey("days")
        val MINUTES  = stringPreferencesKey("minutes")
        
        val WORKOUT_TYPE = stringPreferencesKey("workout_type")
        val EQUIPMENT    = stringPreferencesKey("equipment")

        // ── Unified Progress Keys ───────────────────────────────────────────
        val CURRENT_FITNESS_DAY    = intPreferencesKey("current_fitness_day")
        val LAST_COMPLETED_DAY_NUM = intPreferencesKey("last_completed_day_num")
        val IS_WORKOUT_DONE        = booleanPreferencesKey("is_workout_done")
        val IS_NUTRITION_DONE      = booleanPreferencesKey("is_nutrition_done")

        // ── Workout Progress Keys ────────────────────────────────────────────
        val WORKOUT_PLAN           = stringPreferencesKey("workout_plan")
        val WORKOUT_PLAN_SOURCE    = stringPreferencesKey("workout_plan_source")
        val WORKOUT_PLAN_TIMESTAMP = stringPreferencesKey("workout_plan_timestamp")
        val CURRENT_WORKOUT_DAY_IDX = intPreferencesKey("current_workout_day_idx")
        val COMPLETED_WORKOUTS_COUNT = intPreferencesKey("completed_workouts_count")
        val TOTAL_WORKOUTS_COMPLETED = intPreferencesKey("total_workouts_completed")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val LAST_COMPLETED_DATE = longPreferencesKey("last_completed_date")
        val WEEK_NUMBER = intPreferencesKey("week_number")
        val WORKOUT_HISTORY_LIST = stringPreferencesKey("workout_history_list")

        // ── Nutrition keys ────────────────────────────────────────────────────
        val DAILY_CALORIES    = intPreferencesKey("daily_calories")
        val DAILY_PROTEIN     = intPreferencesKey("daily_protein")
        val DAILY_CARBS       = intPreferencesKey("daily_carbs")
        val DAILY_FAT         = intPreferencesKey("daily_fat")
        val MEAL_PLAN         = stringPreferencesKey("meal_plan")
        val MEAL_PLAN_DATE    = stringPreferencesKey("meal_plan_date")
        val DIET_TYPE             = stringPreferencesKey("diet_type")
        val MEAL_COUNT            = stringPreferencesKey("meal_count")
        val BUDGET                = stringPreferencesKey("budget")
        val NUTRITION_DAY         = intPreferencesKey("nutrition_day")
        val LAST_NUTRITION_DATE   = longPreferencesKey("last_nutrition_date")
        val NUTRITION_HISTORY     = stringPreferencesKey("nutrition_history")

        // ── Plan Versioning Keys ─────────────────────────────────────────────
        val WORKOUT_PLAN_VERSION    = intPreferencesKey("workout_plan_version")
        val NUTRITION_PLAN_VERSION  = intPreferencesKey("nutrition_plan_version")
        val WORKOUT_LAST_GENERATED  = longPreferencesKey("workout_last_generated")
        val NUTRITION_LAST_GENERATED = longPreferencesKey("nutrition_last_generated")

        // ── Progress Keys ────────────────────────────────────────────────────
        val LONGEST_STREAK        = intPreferencesKey("longest_streak")
        val WEIGHT_HISTORY        = stringPreferencesKey("weight_history")
        val ACHIEVEMENTS          = stringPreferencesKey("achievements")
        val ANALYSIS_HISTORY      = stringPreferencesKey("analysis_history")
        val LAST_UPDATED_MS       = longPreferencesKey("last_updated_ms")

        val DISPLAY_NAME          = stringPreferencesKey("displayName")
        val EMAIL                 = stringPreferencesKey("email")
    }

    val isOnboarded: Flow<Boolean> = context.dataStore.data
        .map { it[ONBOARDED] ?: false }

    val userProfile: Flow<Map<String, String>> = context.dataStore.data
        .map {
            mapOf(
                "onboarded"              to (it[ONBOARDED]?.toString()    ?: "false"),
                "height"                 to (it[HEIGHT]                   ?: ""),
                "weight"                 to (it[WEIGHT]                   ?: ""),
                "goal"                   to (it[GOAL]                     ?: ""),
                "activity"               to (it[ACTIVITY]                 ?: ""),
                "days"                   to (it[DAYS]                     ?: ""),
                "minutes"                to (it[MINUTES]                  ?: ""),
                "workout_type"           to (it[WORKOUT_TYPE]             ?: "Gym"),
                "equipment"              to (it[EQUIPMENT]                ?: "Full Gym"),
                "current_fitness_day"    to (it[CURRENT_FITNESS_DAY]?.toString() ?: "1"),
                "last_completed_day_num" to (it[LAST_COMPLETED_DAY_NUM]?.toString() ?: "0"),
                "is_workout_done"        to (it[IS_WORKOUT_DONE]?.toString() ?: "false"),
                "is_nutrition_done"      to (it[IS_NUTRITION_DONE]?.toString() ?: "false"),
                "last_completed_date"    to (it[LAST_COMPLETED_DATE]?.toString() ?: "0"),
                "week_number"            to (it[WEEK_NUMBER]?.toString() ?: "1"),
                
                "workout_plan"           to (it[WORKOUT_PLAN]             ?: ""),
                "workout_plan_source"    to (it[WORKOUT_PLAN_SOURCE]      ?: ""),
                "workout_plan_timestamp" to (it[WORKOUT_PLAN_TIMESTAMP]   ?: "0"),
                "current_workout_day_idx" to (it[CURRENT_WORKOUT_DAY_IDX]?.toString() ?: "0"),
                "completed_workouts_count" to (it[COMPLETED_WORKOUTS_COUNT]?.toString() ?: "0"),
                "total_workouts_completed" to (it[TOTAL_WORKOUTS_COMPLETED]?.toString() ?: "0"),
                "current_streak"         to (it[CURRENT_STREAK]?.toString() ?: "0"),
                "last_completed_date"    to (it[LAST_COMPLETED_DATE]?.toString() ?: "0"),
                "week_number"            to (it[WEEK_NUMBER]?.toString() ?: "1"),
                "workout_history_list"   to (it[WORKOUT_HISTORY_LIST]     ?: "[]"),

                "daily_calories"         to (it[DAILY_CALORIES]?.toString() ?: "0"),
                "daily_protein"          to (it[DAILY_PROTEIN]?.toString()  ?: "0"),
                "daily_carbs"            to (it[DAILY_CARBS]?.toString()    ?: "0"),
                "daily_fat"              to (it[DAILY_FAT]?.toString()      ?: "0"),
                "meal_plan"              to (it[MEAL_PLAN]                ?: ""),
                "meal_plan_date"         to (it[MEAL_PLAN_DATE]           ?: ""),
                "diet_type"              to (it[DIET_TYPE]                ?: "Non-Veg"),
                "meal_count"             to (it[MEAL_COUNT]               ?: "4"),
                "budget"                 to (it[BUDGET]                   ?: "Medium"),
                "nutrition_day"          to (it[NUTRITION_DAY]?.toString() ?: "1"),
                "last_nutrition_date"    to (it[LAST_NUTRITION_DATE]?.toString() ?: "0"),
                "nutrition_history"      to (it[NUTRITION_HISTORY]        ?: "[]"),
                "workout_plan_version"   to (it[WORKOUT_PLAN_VERSION]?.toString() ?: "0"),
                "nutrition_plan_version" to (it[NUTRITION_PLAN_VERSION]?.toString() ?: "0"),
                "workout_last_generated" to (it[WORKOUT_LAST_GENERATED]?.toString() ?: "0"),
                "nutrition_last_generated" to (it[NUTRITION_LAST_GENERATED]?.toString() ?: "0"),
                "longest_streak"         to (it[LONGEST_STREAK]?.toString() ?: "0"),
                "weight_history"         to (it[WEIGHT_HISTORY]           ?: "[]"),
                "achievements"           to (it[ACHIEVEMENTS]             ?: "[]"),
                "analysis_history"       to (it[ANALYSIS_HISTORY]         ?: "[]"),
                "last_updated_ms"        to (it[LAST_UPDATED_MS]?.toString() ?: "0"),
                "displayName"            to (it[DISPLAY_NAME]             ?: "Athlete"),
                "email"                  to (it[EMAIL]                    ?: ""),
            )
        }

    suspend fun markUpdated() {
        context.dataStore.edit {
            it[LAST_UPDATED_MS] = System.currentTimeMillis()
        }
    }

    suspend fun updateFromSync(data: Map<String, Any>) {
        context.dataStore.edit { prefs ->
            data["onboarded"]?.let { prefs[ONBOARDED] = it.toString().toBoolean() }
            data["height"]?.let { prefs[HEIGHT] = it.toString() }
            data["weight"]?.let { prefs[WEIGHT] = it.toString() }
            data["goal"]?.let { prefs[GOAL] = it.toString() }
            data["activity"]?.let { prefs[ACTIVITY] = it.toString() }
            data["days"]?.let { prefs[DAYS] = it.toString() }
            data["minutes"]?.let { prefs[MINUTES] = it.toString() }
            data["workout_type"]?.let { prefs[WORKOUT_TYPE] = it.toString() }
            data["equipment"]?.let { prefs[EQUIPMENT] = it.toString() }
            data["current_fitness_day"]?.let { prefs[CURRENT_FITNESS_DAY] = it.toString().toIntOrNull() ?: 1 }
            data["last_completed_day_num"]?.let { prefs[LAST_COMPLETED_DAY_NUM] = it.toString().toIntOrNull() ?: 0 }
            data["is_workout_done"]?.let { prefs[IS_WORKOUT_DONE] = it.toString().toBoolean() }
            data["is_nutrition_done"]?.let { prefs[IS_NUTRITION_DONE] = it.toString().toBoolean() }
            data["last_completed_date"]?.let { prefs[LAST_COMPLETED_DATE] = it.toString().toLongOrNull() ?: 0L }
            data["week_number"]?.let { prefs[WEEK_NUMBER] = it.toString().toIntOrNull() ?: 1 }
            
            data["workout_plan"]?.let { prefs[WORKOUT_PLAN] = it.toString() }
            data["workout_plan_source"]?.let { prefs[WORKOUT_PLAN_SOURCE] = it.toString() }
            data["workout_plan_timestamp"]?.let { prefs[WORKOUT_PLAN_TIMESTAMP] = it.toString() }
            data["current_workout_day_idx"]?.let { prefs[CURRENT_WORKOUT_DAY_IDX] = it.toString().toIntOrNull() ?: 0 }
            data["completed_workouts_count"]?.let { prefs[COMPLETED_WORKOUTS_COUNT] = it.toString().toIntOrNull() ?: 0 }
            data["total_workouts_completed"]?.let { prefs[TOTAL_WORKOUTS_COMPLETED] = it.toString().toIntOrNull() ?: 0 }
            data["current_streak"]?.let { prefs[CURRENT_STREAK] = it.toString().toIntOrNull() ?: 0 }
            data["last_completed_date"]?.let { prefs[LAST_COMPLETED_DATE] = it.toString().toLongOrNull() ?: 0L }
            data["week_number"]?.let { prefs[WEEK_NUMBER] = it.toString().toIntOrNull() ?: 1 }
            data["workout_history_list"]?.let { prefs[WORKOUT_HISTORY_LIST] = it.toString() }

            data["daily_calories"]?.let { prefs[DAILY_CALORIES] = it.toString().toIntOrNull() ?: 0 }
            data["daily_protein"]?.let { prefs[DAILY_PROTEIN] = it.toString().toIntOrNull() ?: 0 }
            data["daily_carbs"]?.let { prefs[DAILY_CARBS] = it.toString().toIntOrNull() ?: 0 }
            data["daily_fat"]?.let { prefs[DAILY_FAT] = it.toString().toIntOrNull() ?: 0 }
            data["meal_plan"]?.let { prefs[MEAL_PLAN] = it.toString() }
            data["meal_plan_date"]?.let { prefs[MEAL_PLAN_DATE] = it.toString() }
            data["diet_type"]?.let { prefs[DIET_TYPE] = it.toString() }
            data["meal_count"]?.let { prefs[MEAL_COUNT] = it.toString() }
            data["budget"]?.let { prefs[BUDGET] = it.toString() }
            data["nutrition_day"]?.let { prefs[NUTRITION_DAY] = it.toString().toIntOrNull() ?: 1 }
            data["last_nutrition_date"]?.let { prefs[LAST_NUTRITION_DATE] = it.toString().toLongOrNull() ?: 0L }
            data["nutrition_history"]?.let { prefs[NUTRITION_HISTORY] = it.toString() }
            data["workout_plan_version"]?.let { prefs[WORKOUT_PLAN_VERSION] = it.toString().toIntOrNull() ?: 0 }
            data["nutrition_plan_version"]?.let { prefs[NUTRITION_PLAN_VERSION] = it.toString().toIntOrNull() ?: 0 }
            data["workout_last_generated"]?.let { prefs[WORKOUT_LAST_GENERATED] = it.toString().toLongOrNull() ?: 0L }
            data["nutrition_last_generated"]?.let { prefs[NUTRITION_LAST_GENERATED] = it.toString().toLongOrNull() ?: 0L }
            data["longest_streak"]?.let { prefs[LONGEST_STREAK] = it.toString().toIntOrNull() ?: 0 }
            data["weight_history"]?.let { prefs[WEIGHT_HISTORY] = it.toString() }
            data["achievements"]?.let { prefs[ACHIEVEMENTS] = it.toString() }
            data["analysis_history"]?.let { prefs[ANALYSIS_HISTORY] = it.toString() }
            data["last_updated_ms"]?.let { prefs[LAST_UPDATED_MS] = it.toString().toLongOrNull() ?: 0L }
            data["displayName"]?.let { prefs[DISPLAY_NAME] = it.toString() }
            data["email"]?.let { prefs[EMAIL] = it.toString() }
        }
    }

    suspend fun saveAchievements(json: String) {
        context.dataStore.edit {
            it[ACHIEVEMENTS] = json
        }
    }

    suspend fun saveAnalysisHistory(json: String) {
        context.dataStore.edit {
            it[ANALYSIS_HISTORY] = json
        }
    }

    suspend fun saveLongestStreak(streak: Int) {
        context.dataStore.edit {
            it[LONGEST_STREAK] = streak
        }
    }

    suspend fun saveWeightHistory(json: String) {
        context.dataStore.edit {
            it[WEIGHT_HISTORY] = json
        }
    }

    suspend fun saveNutritionPrefs(dietType: String, mealCount: String, budget: String) {
        context.dataStore.edit {
            it[DIET_TYPE] = dietType
            it[MEAL_COUNT] = mealCount
            it[BUDGET] = budget
        }
    }

    suspend fun saveNutritionProgress(day: Int, date: Long, historyJson: String) {
        context.dataStore.edit {
            it[NUTRITION_DAY] = day
            it[LAST_NUTRITION_DATE] = date
            it[NUTRITION_HISTORY] = historyJson
        }
    }

    suspend fun saveNutritionTargets(calories: Int, protein: Int, carbs: Int, fat: Int) {
        context.dataStore.edit {
            it[DAILY_CALORIES] = calories
            it[DAILY_PROTEIN] = protein
            it[DAILY_CARBS] = carbs
            it[DAILY_FAT] = fat
        }
    }

    suspend fun saveMealPlan(json: String, date: String) {
        context.dataStore.edit {
            it[MEAL_PLAN] = json
            it[MEAL_PLAN_DATE] = date
            it[NUTRITION_LAST_GENERATED] = System.currentTimeMillis()
            val currentVersion = it[NUTRITION_PLAN_VERSION] ?: 0
            it[NUTRITION_PLAN_VERSION] = currentVersion + 1
        }
    }

    suspend fun saveCustomization(goal: String, days: String, minutes: String, type: String, equipment: String) {
        context.dataStore.edit {
            it[GOAL] = goal
            it[DAYS] = days
            it[MINUTES] = minutes
            it[WORKOUT_TYPE] = type
            it[EQUIPMENT] = equipment
        }
    }

    suspend fun saveWorkoutPlan(json: String, source: String, timestamp: Long) {
        context.dataStore.edit {
            it[WORKOUT_PLAN]           = json
            it[WORKOUT_PLAN_SOURCE]    = source
            it[WORKOUT_PLAN_TIMESTAMP] = timestamp.toString()
            it[WORKOUT_LAST_GENERATED] = timestamp
            val currentVersion = it[WORKOUT_PLAN_VERSION] ?: 0
            it[WORKOUT_PLAN_VERSION]   = currentVersion + 1
        }
    }

    suspend fun clearWorkoutPlan() {
        context.dataStore.edit {
            it.remove(WORKOUT_PLAN)
            it.remove(WORKOUT_PLAN_SOURCE)
            it.remove(WORKOUT_PLAN_TIMESTAMP)
        }
    }

    suspend fun saveBasicInfo(name: String, email: String) {
        context.dataStore.edit {
            it[DISPLAY_NAME] = name
            it[EMAIL] = email
        }
    }

    suspend fun saveProfile(
        height: String,
        weight: String,
        goal: String,
        activity: String,
        days: String,
        minutes: String
    ) {
        context.dataStore.edit {
            it[ONBOARDED] = true
            it[HEIGHT]    = height
            it[WEIGHT]    = weight
            it[GOAL]      = goal
            it[ACTIVITY]  = activity
            it[DAYS]      = days
            it[MINUTES]   = minutes
        }
    }

    suspend fun saveFitnessProgress(
        day: Int, 
        date: Long, 
        week: Int, 
        completedDayNum: Int = 0,
        workoutDone: Boolean? = null,
        nutritionDone: Boolean? = null,
        updateStreak: Boolean = false
    ) {
        context.dataStore.edit {
            if (updateStreak && date > 0) {
                val lastDate = it[LAST_COMPLETED_DATE] ?: 0L
                val currentStreak = it[CURRENT_STREAK] ?: 0
                val longestStreak = it[LONGEST_STREAK] ?: 0

                val newStreak = when {
                    lastDate == 0L -> 1
                    isConsecutiveDay(lastDate, date) -> currentStreak + 1
                    isSameDay(lastDate, date) -> currentStreak
                    else -> 1
                }

                it[CURRENT_STREAK] = newStreak
                if (newStreak > longestStreak) {
                    it[LONGEST_STREAK] = newStreak
                }
            }

            it[CURRENT_FITNESS_DAY] = day
            it[LAST_COMPLETED_DATE] = date
            it[WEEK_NUMBER] = week
            if (completedDayNum > 0) it[LAST_COMPLETED_DAY_NUM] = completedDayNum
            workoutDone?.let { done -> it[IS_WORKOUT_DONE] = done }
            nutritionDone?.let { done -> it[IS_NUTRITION_DONE] = done }
        }
    }

    suspend fun resetAppData() {
        context.dataStore.edit {
            it.remove(CURRENT_FITNESS_DAY)
            it.remove(LAST_COMPLETED_DATE)
            it.remove(WEEK_NUMBER)
            it.remove(WORKOUT_PLAN)
            it.remove(WORKOUT_PLAN_SOURCE)
            it.remove(WORKOUT_PLAN_TIMESTAMP)
            it.remove(CURRENT_WORKOUT_DAY_IDX)
            it.remove(COMPLETED_WORKOUTS_COUNT)
            it.remove(TOTAL_WORKOUTS_COMPLETED)
            it.remove(CURRENT_STREAK)
            it.remove(WORKOUT_HISTORY_LIST)
            it.remove(DAILY_CALORIES)
            it.remove(DAILY_PROTEIN)
            it.remove(DAILY_CARBS)
            it.remove(DAILY_FAT)
            it.remove(MEAL_PLAN)
            it.remove(MEAL_PLAN_DATE)
            it.remove(NUTRITION_DAY)
            it.remove(LAST_NUTRITION_DATE)
            it.remove(NUTRITION_HISTORY)
            it.remove(WORKOUT_PLAN_VERSION)
            it.remove(NUTRITION_PLAN_VERSION)
            it.remove(WORKOUT_LAST_GENERATED)
            it.remove(NUTRITION_LAST_GENERATED)
            it.remove(LONGEST_STREAK)
            it.remove(WEIGHT_HISTORY)
            it.remove(ACHIEVEMENTS)
            it.remove(ANALYSIS_HISTORY)
        }
    }

    suspend fun incrementWorkoutStats() {
        context.dataStore.edit {
            val current = it[COMPLETED_WORKOUTS_COUNT] ?: 0
            val total = it[TOTAL_WORKOUTS_COMPLETED] ?: 0
            it[COMPLETED_WORKOUTS_COUNT] = current + 1
            it[TOTAL_WORKOUTS_COMPLETED] = total + 1
        }
    }

    suspend fun clearWeeklyWorkoutStats() {
        context.dataStore.edit {
            it[COMPLETED_WORKOUTS_COUNT] = 0
        }
    }

    suspend fun incrementNutritionStats() {
        context.dataStore.edit {
            val current = it[NUTRITION_DAY] ?: 0
            it[NUTRITION_DAY] = current + 1
        }
    }

    suspend fun clearWeeklyNutritionStats() {
        context.dataStore.edit {
            it[NUTRITION_DAY] = 0
        }
    }

    private fun isConsecutiveDay(lastDate: Long, now: Long): Boolean {
        val lastCal = java.util.Calendar.getInstance().apply { timeInMillis = lastDate }
        val nowCal = java.util.Calendar.getInstance().apply { timeInMillis = now }
        lastCal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        return lastCal.get(java.util.Calendar.YEAR) == nowCal.get(java.util.Calendar.YEAR) &&
               lastCal.get(java.util.Calendar.DAY_OF_YEAR) == nowCal.get(java.util.Calendar.DAY_OF_YEAR)
    }

    private fun isSameDay(lastDate: Long, now: Long): Boolean {
        val lastCal = java.util.Calendar.getInstance().apply { timeInMillis = lastDate }
        val nowCal = java.util.Calendar.getInstance().apply { timeInMillis = now }
        return lastCal.get(java.util.Calendar.YEAR) == nowCal.get(java.util.Calendar.YEAR) &&
               lastCal.get(java.util.Calendar.DAY_OF_YEAR) == nowCal.get(java.util.Calendar.DAY_OF_YEAR)
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
