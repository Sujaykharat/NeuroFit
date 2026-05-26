package com.sujay.fitness.data

import kotlinx.serialization.Serializable

@Serializable
data class WorkoutHistory(
    val date: Long,
    val workoutTitle: String,
    val duration: Int,
    val caloriesBurned: Int
)
