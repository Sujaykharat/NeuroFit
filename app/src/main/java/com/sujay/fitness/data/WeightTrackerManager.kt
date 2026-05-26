package com.sujay.fitness.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WeightTrackerManager(private val context: Context, private val userPrefs: UserPreferences) {

    val weightHistory: Flow<List<WeightEntry>> = userPrefs.userProfile.map { profile ->
        val json = profile["weight_history"] ?: "[]"
        try {
            Json.decodeFromString<List<WeightEntry>>(json)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addWeightEntry(weight: Double) {
        val currentProfile = userPrefs.userProfile.first()
        val currentJson = currentProfile["weight_history"] ?: "[]"
        val currentList = try {
            Json.decodeFromString<List<WeightEntry>>(currentJson).toMutableList()
        } catch (e: Exception) {
            mutableListOf()
        }
        
        currentList.add(WeightEntry(System.currentTimeMillis(), weight))
        userPrefs.saveWeightHistory(Json.encodeToString(currentList))
        userPrefs.markUpdated()
    }
}
