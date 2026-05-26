package com.sujay.fitness.data

import com.sujay.fitness.utils.*
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.*

class NutritionManager(private val userPrefs: UserPreferences) {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
        encodeDefaults = true
    }

    fun calculateTargets(
        weight: Double,
        height: Int,
        age: Int,
        gender: String = "male",
        goal: String,
        activityLevel: String
    ): NutritionTargets {
        
        val bmr = if (gender.lowercase() == "male") {
            (10 * weight) + (6.25 * height) - (5 * age) + 5
        } else {
            (10 * weight) + (6.25 * height) - (5 * age) - 161
        }

        val activityMultiplier = when (activityLevel.lowercase()) {
            "low" -> 1.2
            "medium" -> 1.55
            "high" -> 1.725
            else -> 1.375
        }

        val maintenance = (bmr * activityMultiplier).toInt()

        val calories = when (goal.lowercase()) {
            "lose_weight", "lose fat" -> maintenance - 500
            "gain_muscle", "build muscle" -> maintenance + 300
            else -> maintenance
        }

        val protein = (weight * 2.0).toInt()
        val proteinCals = protein * 4
        val fat = (calories * 0.25 / 9).toInt()
        val fatCals = fat * 9
        val carbs = (calories - proteinCals - fatCals) / 4

        return NutritionTargets(calories, protein, carbs, maxOf(0, fat))
    }

    suspend fun toggleMealCompletion(mealName: String, completed: Boolean): List<Meal> {
        val profile = userPrefs.userProfile.first()
        val cachedJson = profile["meal_plan"] ?: ""
        if (cachedJson.isEmpty()) return emptyList()

        val meals = try { 
            json.decodeFromString<List<Meal>>(cachedJson).map { meal ->
                if (meal.mealName == mealName) meal.copy(completed = completed) else meal
            }
        } catch(e: Exception) { emptyList() }

        val updatedJson = json.encodeToString(meals)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        userPrefs.saveMealPlan(updatedJson, today)
        userPrefs.markUpdated()
        return meals
    }

    fun calculateProgress(meals: List<Meal>, targets: NutritionTargets): NutritionProgress {
        val completedMeals = meals.filter { it.completed }
        
        val consumedCalories = completedMeals.sumOf { it.calories }
        val consumedProtein = completedMeals.sumOf { it.protein }
        val consumedCarbs = completedMeals.sumOf { it.carbs }
        val consumedFat = completedMeals.sumOf { it.fat }

        val calorieScore = if (targets.calories > 0) {
            val diff = Math.abs(consumedCalories - targets.calories).toFloat() / targets.calories
            if (diff <= 0.1) 40 else (40 * (1 - diff)).toInt().coerceIn(0, 40)
        } else 0

        val proteinScore = if (targets.protein > 0) {
            ((consumedProtein.toFloat() / targets.protein) * 40).toInt().coerceIn(0, 40)
        } else 0

        val completionScore = if (meals.isNotEmpty()) {
            ((completedMeals.size.toFloat() / meals.size) * 20).toInt()
        } else 0

        val totalScore = (calorieScore + proteinScore + completionScore).coerceIn(0, 100)

        return NutritionProgress(
            consumedCalories = consumedCalories,
            consumedProtein = consumedProtein,
            consumedCarbs = consumedCarbs,
            consumedFat = consumedFat,
            nutritionScore = totalScore,
            completedCount = completedMeals.size,
            totalCount = meals.size
        )
    }

    suspend fun getOrGenerateMealPlan(force: Boolean = false): List<Meal> {
        val profile = userPrefs.userProfile.first()
        val cachedJson = profile["meal_plan"] ?: ""
        val cachedDate = profile["meal_plan_date"] ?: ""
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        if (!force && cachedJson.isNotEmpty() && cachedDate == today) {
            return try {
                json.decodeFromString<List<Meal>>(cachedJson)
            } catch (e: Exception) {
                emptyList()
            }
        }

        val weight = profile["weight"]?.toDoubleOrNull()
        val height = profile["height"]?.toIntOrNull()
        
        if (weight == null || height == null) {
            return listOf(Meal("Profile Incomplete", listOf(FoodItem("Please set weight/height", "")), 0, 0, 0, 0))
        }

        val goal = profile["goal"] ?: "maintain"
        val activity = profile["activity"] ?: "medium"
        val dietType = profile["diet_type"] ?: "Non-Veg"
        val mealCount = profile["meal_count"]?.toIntOrNull() ?: 4

        val targets = calculateTargets(weight, height, 25, "male", goal, activity)
        userPrefs.saveNutritionTargets(targets.calories, targets.protein, targets.carbs, targets.fat)

        val meals = NutritionEngine.generateMealPlan(goal, dietType, mealCount, targets)
        
        val updatedJson = json.encodeToString(meals)
        userPrefs.saveMealPlan(updatedJson, today)
        
        return meals
    }
}
