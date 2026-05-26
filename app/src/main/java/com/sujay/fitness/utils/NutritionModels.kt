package com.sujay.fitness.utils

import kotlinx.serialization.Serializable

@Serializable
data class FoodItem(
    val name: String,
    val quantity: String
)

@Serializable
data class Meal(
    val mealName: String,
    val foods: List<FoodItem>,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    var completed: Boolean = false
)

@Serializable
data class NutritionPlan(
    val meals: List<Meal> = emptyList()
)

@Serializable
data class NutritionHistory(
    val date: Long,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val score: Int,
    val dayNumber: Int
)

data class NutritionTargets(
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

data class NutritionProgress(
    val consumedCalories: Int,
    val consumedProtein: Int,
    val consumedCarbs: Int,
    val consumedFat: Int,
    val nutritionScore: Int,
    val completedCount: Int,
    val totalCount: Int
)
