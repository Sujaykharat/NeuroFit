package com.sujay.fitness.data

import kotlinx.serialization.Serializable

@Serializable
data class ProgressInsight(
    val score: Int,
    val summary: String,
    val wins: List<String>,
    val improvement: String,
    val focus: String,
    val date: Long = System.currentTimeMillis()
)
