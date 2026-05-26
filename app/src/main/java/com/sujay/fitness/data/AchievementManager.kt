package com.sujay.fitness.data

import com.sujay.fitness.utils.NutritionHistory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AchievementManager(private val userPrefs: UserPreferences) {

    private val json = Json { ignoreUnknownKeys = true }

    private val initialAchievements = listOf(
        // Workout
        Achievement("w_first", "First Workout", "Completed your first workout", "🏋", "WORKOUT"),
        Achievement("w_streak_7", "7 Day Streak", "Workout 7 days in a row", "🔥", "WORKOUT"),
        Achievement("w_streak_30", "30 Day Streak", "Workout 30 days in a row", "⚡", "WORKOUT"),
        Achievement("w_10", "10 Workouts Completed", "Completed 10 workouts", "💪", "WORKOUT"),
        Achievement("w_50", "50 Workouts Completed", "Completed 50 workouts", "🏆", "WORKOUT"),
        
        // Nutrition
        Achievement("n_first", "First Meal Plan", "Completed your first daily meal plan", "🥗", "NUTRITION"),
        Achievement("n_master", "Nutrition Master", "Completed 7 daily nutrition plans", "🍽", "NUTRITION"),
        Achievement("n_protein", "Protein Champion", "Protein target reached 10 times", "🥩", "NUTRITION"),
        
        // Weight
        Achievement("wt_first", "First Weight Entry", "Logged your weight for the first time", "⚖", "WEIGHT"),
        Achievement("wt_lost_5", "Lost 5kg", "Reduced your body weight by 5kg", "📉", "WEIGHT"),
        Achievement("wt_gained_5", "Gained 5kg", "Increased your muscle mass by 5kg", "📈", "WEIGHT")
    )

    val achievements: Flow<List<Achievement>> = userPrefs.userProfile.map { profile ->
        val savedJson = profile["achievements"] ?: "[]"
        val savedList = try {
            json.decodeFromString<List<Achievement>>(savedJson)
        } catch (e: Exception) {
            emptyList()
        }
        
        // Merge initial with saved status
        initialAchievements.map { initial ->
            savedList.find { it.id == initial.id } ?: initial
        }
    }

    suspend fun checkAndUnlock(
        workoutHistory: List<WorkoutHistory>,
        nutritionHistory: List<NutritionHistory>,
        weightHistory: List<WeightEntry>,
        currentStreak: Int
    ) {
        val currentList = achievements.first().toMutableList()
        var updated = false
        val now = System.currentTimeMillis()

        fun unlock(id: String) {
            val index = currentList.indexOfFirst { it.id == id }
            if (index != -1 && currentList[index].unlockedAt == null) {
                currentList[index] = currentList[index].copy(unlockedAt = now)
                updated = true
            }
        }

        // Workout Logic
        if (workoutHistory.isNotEmpty()) unlock("w_first")
        if (currentStreak >= 7) unlock("w_streak_7")
        if (currentStreak >= 30) unlock("w_streak_30")
        if (workoutHistory.size >= 10) unlock("w_10")
        if (workoutHistory.size >= 50) unlock("w_50")

        // Nutrition Logic
        if (nutritionHistory.isNotEmpty()) unlock("n_first")
        if (nutritionHistory.size >= 7) unlock("n_master")
        val proteinTargetReachedCount = nutritionHistory.count { it.protein >= 100 } // Assumption: 100g is a "reached" placeholder if actual target isn't easily accessible here
        if (proteinTargetReachedCount >= 10) unlock("n_protein")

        // Weight Logic
        if (weightHistory.isNotEmpty()) unlock("wt_first")
        if (weightHistory.size >= 2) {
            val firstWeight = weightHistory.first().weight
            val lastWeight = weightHistory.last().weight
            val diff = lastWeight - firstWeight
            if (diff <= -5.0) unlock("wt_lost_5")
            if (diff >= 5.0) unlock("wt_gained_5")
        }

        if (updated) {
            userPrefs.saveAchievements(json.encodeToString(currentList))
        }
    }
}
