package com.sujay.fitness.data

data class User(
    val name: String,
    val weightKg: Int,
    val currentStreak: Int
)

data class WorkoutCategory(
    val name: String,
    val iconEmoji: String,
    val durationMin: Int,
    val exerciseCount: Int
)

data class BlogPost(
    val title: String,
    val category: String,
    val readMinutes: Int,
    val imageEmoji: String
)

object MockData {

    val currentUser = User(
        name = "Sujay Sharma",
        weightKg = 72,
        currentStreak = 7
    )

    val workoutCategories = listOf(
        WorkoutCategory("Full Body Burn", "🔥", 45, 12),
        WorkoutCategory("Push Day", "💪", 40, 10)
    )

    val blogPosts = listOf(
        BlogPost("Build Muscle Faster", "Workout", 5, "🏋️"),
        BlogPost("Best Fat Loss Foods", "Nutrition", 4, "🥗"),
        BlogPost("Recovery Tips", "Health", 3, "🛌")
    )
}