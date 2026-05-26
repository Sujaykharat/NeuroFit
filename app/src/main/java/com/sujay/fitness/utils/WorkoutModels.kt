package com.sujay.fitness.utils

import kotlinx.serialization.Serializable

@Serializable
data class Exercise(
    val name: String,
    val reps: String
)

@Serializable
data class WorkoutDay(
    val title: String,
    val exercises: List<Exercise>
)
