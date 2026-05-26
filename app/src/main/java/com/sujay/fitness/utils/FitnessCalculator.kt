package com.sujay.fitness.utils

object FitnessCalculator {

    fun calculateCalories(
        weight: Float,
        height: Float,
        goal: String,
        activity: String
    ): Int {

        // 🔹 Basic BMR (simplified)
        val bmr = (10 * weight) + (6.25 * height) - (5 * 25) + 5

        // 🔹 Activity multiplier
        val activityMultiplier = when (activity) {
            "Beginner" -> 1.2
            "Intermediate" -> 1.5
            "Advanced" -> 1.75
            else -> 1.2
        }

        var calories = bmr * activityMultiplier

        // 🔹 Goal adjustment
        calories = when (goal) {
            "Lose Fat" -> calories - 400
            "Build Muscle" -> calories + 300
            else -> calories
        }

        return calories.toInt()
    }
}