package com.sujay.fitness.data

import kotlinx.serialization.Serializable

@Serializable
data class WeightEntry(
    val date: Long,
    val weight: Double
)
