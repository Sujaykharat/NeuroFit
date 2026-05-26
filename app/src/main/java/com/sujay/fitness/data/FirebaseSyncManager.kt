package com.sujay.fitness.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await

class FirebaseSyncManager(
    private val userPrefs: UserPreferences,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private val tag = "FIREBASE_SYNC"

    suspend fun syncNow(): Result<String> = runCatching {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
        val profile = userPrefs.userProfile.first()
        val lastUpdatedLocal = profile["last_updated_ms"]?.toLongOrNull() ?: 0L

        val docRef = firestore.collection("users").document(uid)
        val snapshot = docRef.get().await()

        if (snapshot.exists()) {
            val cloudData = snapshot.data ?: emptyMap()
            val lastUpdatedCloud = cloudData["last_updated_ms"] as? Long ?: 0L

            if (lastUpdatedCloud > lastUpdatedLocal) {
                // Cloud is newer, pull it
                Log.d(tag, "Cloud data is newer. Pulling...")
                userPrefs.updateFromSync(cloudData)
                return Result.success("Data restored from cloud")
            } else if (lastUpdatedLocal > lastUpdatedCloud) {
                // Local is newer, push it
                Log.d(tag, "Local data is newer. Pushing...")
                val uploadData = profile.toMutableMap<String, Any>()
                // Ensure proper types for Firestore
                uploadData["onboarded"] = profile["onboarded"]?.toBoolean() ?: false
                uploadData["last_updated_ms"] = lastUpdatedLocal
                uploadData["current_fitness_day"] = profile["current_fitness_day"]?.toIntOrNull() ?: 1
                uploadData["last_completed_day_num"] = profile["last_completed_day_num"]?.toIntOrNull() ?: 0
                uploadData["last_completed_date"] = profile["last_completed_date"]?.toLongOrNull() ?: 0L
                uploadData["week_number"] = profile["week_number"]?.toIntOrNull() ?: 1
                
                docRef.set(uploadData).await()
                return Result.success("Data backed up to cloud")
            } else {
                return Result.success("Already in sync")
            }
        } else {
            // First time sync, push local
            Log.d(tag, "First time sync. Pushing local data...")
            val uploadData = profile.toMutableMap<String, Any>()
            uploadData["onboarded"] = profile["onboarded"]?.toBoolean() ?: false
            uploadData["last_updated_ms"] = lastUpdatedLocal
            uploadData["current_fitness_day"] = profile["current_fitness_day"]?.toIntOrNull() ?: 1
            uploadData["last_completed_day_num"] = profile["last_completed_day_num"]?.toIntOrNull() ?: 0
            uploadData["last_completed_date"] = profile["last_completed_date"]?.toLongOrNull() ?: 0L
            uploadData["week_number"] = profile["week_number"]?.toIntOrNull() ?: 1

            docRef.set(uploadData).await()
            return Result.success("Initial cloud backup created")
        }
    }

    suspend fun pushLocalToCloud() {
        val uid = auth.currentUser?.uid ?: return
        val profile = userPrefs.userProfile.first()
        val uploadData = profile.toMutableMap<String, Any>()
        uploadData["onboarded"] = profile["onboarded"]?.toBoolean() ?: false
        uploadData["last_updated_ms"] = profile["last_updated_ms"]?.toLongOrNull() ?: System.currentTimeMillis()
        uploadData["current_fitness_day"] = profile["current_fitness_day"]?.toIntOrNull() ?: 1
        uploadData["last_completed_day_num"] = profile["last_completed_day_num"]?.toIntOrNull() ?: 0
        uploadData["last_completed_date"] = profile["last_completed_date"]?.toLongOrNull() ?: 0L
        uploadData["week_number"] = profile["week_number"]?.toIntOrNull() ?: 1

        firestore.collection("users").document(uid).set(uploadData).await()
    }

    suspend fun deleteUserData(): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw Exception("Not logged in")
        firestore.collection("users").document(uid).delete().await()
    }

    suspend fun resetCloudData(): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw Exception("Not logged in")
        // Instead of deleting the whole document, we overwrite it with defaults
        val uploadData = mapOf(
            "onboarded" to true, // keep them onboarded but clear progress
            "last_updated_ms" to System.currentTimeMillis(),
            "current_fitness_day" to 1,
            "last_completed_day_num" to 0,
            "last_completed_date" to 0L,
            "week_number" to 1,
            "workout_plan" to "",
            "meal_plan" to "",
            "nutrition_history" to "[]",
            "weight_history" to "[]",
            "achievements" to "[]"
        )
        firestore.collection("users").document(uid).update(uploadData).await()
    }
}
