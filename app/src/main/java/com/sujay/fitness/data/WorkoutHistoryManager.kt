package com.sujay.fitness.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WorkoutHistoryManager(private val context: Context) {

    val history: Flow<List<WorkoutHistory>> = context.dataStore.data.map { prefs ->
        val json = prefs[UserPreferences.WORKOUT_HISTORY_LIST] ?: ""
        if (json.isEmpty()) emptyList()
        else {
            try {
                Json.decodeFromString<List<WorkoutHistory>>(json)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun addHistory(entry: WorkoutHistory) {
        context.dataStore.edit { prefs ->
            val currentJson = prefs[UserPreferences.WORKOUT_HISTORY_LIST] ?: ""
            val currentList = if (currentJson.isEmpty()) emptyList<WorkoutHistory>()
            else {
                try {
                    Json.decodeFromString<List<WorkoutHistory>>(currentJson)
                } catch (e: Exception) {
                    emptyList()
                }
            }
            
            val newList = (listOf(entry) + currentList).take(50)
            prefs[UserPreferences.WORKOUT_HISTORY_LIST] = Json.encodeToString(newList)
            prefs[UserPreferences.LAST_UPDATED_MS] = System.currentTimeMillis()
        }
    }
}
