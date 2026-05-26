package com.sujay.fitness.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.sujay.fitness.utils.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlanRepository @Inject constructor(
    private val userPrefs: UserPreferences,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val tag = "PLAN_REPOSITORY"
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; isLenient = true }

    // ── WORKOUT PLAN ──────────────────────────────────────────────────────────

    suspend fun getWorkoutPlan(forceRegenerate: Boolean = false): List<WorkoutDay> {
        val profile = userPrefs.userProfile.first()
        val cachedPlan = profile["workout_plan"] ?: ""

        // 1. Return Local Cache if valid
        if (!forceRegenerate && cachedPlan.isNotEmpty()) {
            try {
                return json.decodeFromString<List<WorkoutDay>>(cachedPlan)
            } catch (e: Exception) {
                Log.e(tag, "Failed to decode cached workout plan", e)
            }
        }

        // 2. Check Firestore before generating
        if (!forceRegenerate) {
            val cloudPlan = fetchPlanFromFirestore("workout_plan")
            if (cloudPlan != null) {
                try {
                    val plan = json.decodeFromString<List<WorkoutDay>>(cloudPlan)
                    userPrefs.saveWorkoutPlan(cloudPlan, "Firestore", System.currentTimeMillis())
                    return plan
                } catch (e: Exception) {
                    Log.e(tag, "Failed to decode firestore workout plan", e)
                }
            }
        }

        // 3. Generate Locally
        return generateWorkoutPlan(profile)
    }

    private suspend fun generateWorkoutPlan(profile: Map<String, String>): List<WorkoutDay> {
        Log.d(tag, "Generating workout plan locally...")
        
        val plan = WorkoutEngine.generatePlan(
            goal = profile["goal"] ?: "Maintain",
            level = profile["activity"] ?: "Intermediate",
            days = profile["days"]?.toIntOrNull() ?: 3,
            minutes = profile["minutes"]?.toIntOrNull() ?: 30,
            equipment = profile["equipment"] ?: "Full Gym"
        )

        userPrefs.saveWorkoutPlan(json.encodeToString(plan), "Local Engine", System.currentTimeMillis())
        return plan
    }

    // ── NUTRITION PLAN ─────────────────────────────────────────────────────────

    suspend fun getNutritionPlan(forceRegenerate: Boolean = false): List<Meal> {
        val profile = userPrefs.userProfile.first()
        val cachedPlan = profile["meal_plan"] ?: ""
        val cachedDate = profile["meal_plan_date"] ?: ""
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        if (!forceRegenerate && cachedPlan.isNotEmpty() && cachedDate == today) {
            try {
                return json.decodeFromString<List<Meal>>(cachedPlan)
            } catch (e: Exception) {
                Log.e(tag, "Failed to decode cached meal plan", e)
            }
        }

        if (!forceRegenerate) {
            val cloudPlan = fetchPlanFromFirestore("meal_plan")
            if (cloudPlan != null) {
                try {
                    val meals = json.decodeFromString<List<Meal>>(cloudPlan)
                    userPrefs.saveMealPlan(cloudPlan, today)
                    return meals
                } catch (e: Exception) {
                    Log.e(tag, "Failed to decode firestore meal plan", e)
                }
            }
        }

        return generateNutritionPlan(profile, today)
    }

    private suspend fun generateNutritionPlan(profile: Map<String, String>, today: String): List<Meal> {
        Log.d(tag, "Generating nutrition plan locally...")
        
        val weight = profile["weight"]?.toDoubleOrNull() ?: 70.0
        val height = profile["height"]?.toIntOrNull() ?: 170
        val goal = profile["goal"] ?: "maintain"
        val activity = profile["activity"] ?: "medium"
        val dietType = profile["diet_type"] ?: "Non-Veg"
        val mealCount = profile["meal_count"]?.toIntOrNull() ?: 4

        // Calculate targets
        val targets = calculateTargets(weight, height, 25, "male", goal, activity)
        userPrefs.saveNutritionTargets(targets.calories, targets.protein, targets.carbs, targets.fat)

        val plan = NutritionEngine.generateMealPlan(
            goal = goal,
            dietType = dietType,
            mealCount = mealCount,
            targets = targets
        )

        userPrefs.saveMealPlan(json.encodeToString(plan), today)
        return plan
    }

    // ── REGENERATE ALL ───────────────────────────────────────────────────────

    suspend fun refreshMyPlans() {
        val profile = userPrefs.userProfile.first()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        Log.d(tag, "Refreshing all plans locally...")
        generateWorkoutPlan(profile)
        generateNutritionPlan(profile, today)
        userPrefs.markUpdated()
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private suspend fun fetchPlanFromFirestore(key: String): String? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            val doc = firestore.collection("users").document(uid).get().await()
            doc.getString(key)
        } catch (e: Exception) {
            Log.e(tag, "Firestore fetch failed for $key", e)
            null
        }
    }

    private fun calculateTargets(
        weight: Double,
        height: Int,
        age: Int,
        gender: String,
        goal: String,
        activityLevel: String
    ): NutritionTargets {
        val bmr = if (gender.lowercase() == "male") {
            (10 * weight) + (6.25 * height) - (5 * age) + 5
        } else {
            (10 * weight) + (6.25 * height) - (5 * age) - 161
        }

        val activityMultiplier = when (activityLevel.lowercase()) {
            "low" -> 1.2
            "medium" -> 1.55
            "high" -> 1.725
            else -> 1.375
        }

        val maintenance = (bmr * activityMultiplier).toInt()

        val calories = when (goal.lowercase()) {
            "lose_weight", "lose fat" -> maintenance - 500
            "gain_muscle", "build muscle" -> maintenance + 300
            else -> maintenance
        }

        val protein = (weight * 2.0).toInt()
        val proteinCals = protein * 4
        val fat = (calories * 0.25 / 9).toInt()
        val fatCals = fat * 9
        val carbs = (calories - proteinCals - fatCals) / 4

        return NutritionTargets(calories, protein, carbs, maxOf(0, fat))
    }
}
