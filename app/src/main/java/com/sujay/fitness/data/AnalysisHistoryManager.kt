package com.sujay.fitness.data

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalysisHistoryManager @Inject constructor(
    private val userPrefs: UserPreferences,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val tag = "ANALYSIS_HISTORY"
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    val history: Flow<List<ProgressInsight>> = userPrefs.userProfile.map { profile ->
        val jsonStr = profile["analysis_history"] ?: "[]"
        try {
            json.decodeFromString<List<ProgressInsight>>(jsonStr)
        } catch (e: Exception) {
            Log.e(tag, "Failed to decode history: ${e.message}")
            emptyList()
        }
    }

    suspend fun addInsight(insight: ProgressInsight) {
        val currentHistory = history.first().toMutableList()
        currentHistory.add(0, insight) // Newest first
        val limitedHistory = currentHistory.take(10) // Display last 10 reports
        
        val jsonStr = json.encodeToString(limitedHistory)
        userPrefs.saveAnalysisHistory(jsonStr)
        userPrefs.markUpdated()
        
        // Sync to Firestore immediately
        pushToCloud(jsonStr)
    }

    private suspend fun pushToCloud(jsonStr: String) {
        val uid = auth.currentUser?.uid ?: return
        try {
            firestore.collection("users").document(uid)
                .update("analysis_history", jsonStr)
                .await()
        } catch (e: Exception) {
            Log.e(tag, "Cloud sync failed: ${e.message}")
        }
    }
}
