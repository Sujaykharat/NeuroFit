package com.sujay.fitness.data

import kotlinx.serialization.Serializable

@Serializable
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val category: String, // WORKOUT, NUTRITION, WEIGHT
    val unlockedAt: Long? = null
)
