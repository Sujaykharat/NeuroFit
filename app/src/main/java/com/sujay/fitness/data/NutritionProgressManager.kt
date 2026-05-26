package com.sujay.fitness.data

import com.sujay.fitness.utils.*
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.*

class NutritionProgressManager(private val userPrefs: UserPreferences) {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    suspend fun completeToday(meals: List<Meal>, currentDay: Int): Boolean {
        val now = System.currentTimeMillis()
        val profile = userPrefs.userProfile.first()
        val lastDateMs = profile["last_nutrition_date"]?.toLongOrNull() ?: 0L
        
        // Prevent double completion on same day
        if (isAlreadyCompletedToday(lastDateMs)) return false

        val historyJson = profile["nutrition_history"] ?: "[]"
        val history = try {
            json.decodeFromString<List<NutritionHistory>>(historyJson).toMutableList()
        } catch (e: Exception) {
            mutableListOf()
        }

        val completedMeals = meals.filter { it.completed }
        
        // Calculate score for history
        val targetCalories = profile["daily_calories"]?.toIntOrNull() ?: 2400
        val targetProtein = profile["daily_protein"]?.toIntOrNull() ?: 150
        
        val consumedCalories = completedMeals.sumOf { it.calories }
        val consumedProtein = completedMeals.sumOf { it.protein }
        
        val calorieScore = if (consumedCalories > 0) {
            val diff = Math.abs(consumedCalories - targetCalories).toFloat() / targetCalories
            if (diff <= 0.1) 40 else (40 * (1 - diff)).toInt().coerceIn(0, 40)
        } else 0

        val proteinScore = if (targetProtein > 0) {
            ((consumedProtein.toFloat() / targetProtein) * 40).toInt().coerceIn(0, 40)
        } else 0

        val completionScore = if (meals.isNotEmpty()) {
            ((completedMeals.size.toFloat() / meals.size) * 20).toInt()
        } else 0

        val todayScore = (calorieScore + proteinScore + completionScore).coerceIn(0, 100)

        val todayStats = NutritionHistory(
            date = now,
            calories = consumedCalories,
            protein = consumedProtein,
            carbs = completedMeals.sumOf { it.carbs },
            fat = completedMeals.sumOf { it.fat },
            score = todayScore,
            dayNumber = currentDay
        )

        history.add(todayStats)
        
        val nextDay = if (currentDay >= 7) 1 else currentDay + 1
        
        userPrefs.saveNutritionProgress(
            day = nextDay,
            date = now,
            historyJson = json.encodeToString(history)
        )
        
        // Clear meal plan so next day generates fresh when requested
        userPrefs.saveMealPlan("", "")
        userPrefs.markUpdated()
        
        return true
    }

    suspend fun checkAndRecordMissedDays() {
        val profile = userPrefs.userProfile.first()
        val lastDateMs = profile["last_nutrition_date"]?.toLongOrNull() ?: 0L
        if (lastDateMs == 0L) return

        val now = Calendar.getInstance()
        val last = Calendar.getInstance().apply { timeInMillis = lastDateMs }
        
        // Move last to the start of the next day
        last.add(Calendar.DAY_OF_YEAR, 1)
        last.set(Calendar.HOUR_OF_DAY, 0)
        last.set(Calendar.MINUTE, 0)
        last.set(Calendar.SECOND, 0)
        last.set(Calendar.MILLISECOND, 0)

        val historyJson = profile["nutrition_history"] ?: "[]"
        val history = try {
            json.decodeFromString<List<NutritionHistory>>(historyJson).toMutableList()
        } catch (e: Exception) {
            mutableListOf()
        }

        var currentDay = profile["nutrition_day"]?.toIntOrNull() ?: 1
        var updated = false

        while (last.before(now) && !isSameDay(last.timeInMillis, now.timeInMillis)) {
            // Record a skipped day
            val skippedDay = NutritionHistory(
                date = last.timeInMillis,
                calories = 0,
                protein = 0,
                carbs = 0,
                fat = 0,
                score = 0,
                dayNumber = currentDay
            )
            history.add(skippedDay)
            
            currentDay = if (currentDay >= 7) 1 else currentDay + 1
            last.add(Calendar.DAY_OF_YEAR, 1)
            updated = true
        }

        if (updated) {
            userPrefs.saveNutritionProgress(
                day = currentDay,
                date = System.currentTimeMillis() - 86400000L, // Set to yesterday so they can complete today
                historyJson = json.encodeToString(history)
            )
            userPrefs.saveMealPlan("", "") // Trigger regeneration for the new current day
            userPrefs.markUpdated()
        }
    }

    private fun isSameDay(t1: Long, t2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    fun isAlreadyCompletedToday(lastDateMs: Long): Boolean {
        if (lastDateMs == 0L) return false
        val cal1 = Calendar.getInstance().apply { timeInMillis = lastDateMs }
        val cal2 = Calendar.getInstance()
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    suspend fun replaceIngredient(mealName: String, foodName: String, replacement: FoodItem): List<Meal> {
        val profile = userPrefs.userProfile.first()
        val mealPlanJson = profile["meal_plan"] ?: ""
        if (mealPlanJson.isEmpty()) return emptyList()

        val meals = try {
            json.decodeFromString<List<Meal>>(mealPlanJson).map { meal ->
                if (meal.mealName == mealName) {
                    val updatedFoods = meal.foods.map { food ->
                        if (food.name == foodName) replacement else food
                    }
                    meal.copy(foods = updatedFoods)
                } else meal
            }
        } catch (e: Exception) {
            emptyList()
        }

        if (meals.isNotEmpty()) {
            val date = profile["meal_plan_date"] ?: ""
            userPrefs.saveMealPlan(json.encodeToString(meals), date)
        }
        return meals
    }
}
