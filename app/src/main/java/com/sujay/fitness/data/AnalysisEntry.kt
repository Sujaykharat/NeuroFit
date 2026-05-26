package com.sujay.fitness.data

import kotlinx.serialization.Serializable

@Serializable
data class AnalysisEntry(
    val date: Long,
    val result: String
)
