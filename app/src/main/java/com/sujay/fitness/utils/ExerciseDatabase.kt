package com.sujay.fitness.utils

data class DbExercise(
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val difficulty: String,
    val baseReps: String = "3 x 12"
)

object ExerciseDatabase {
    val allExercises = listOf(
        // Chest
        DbExercise("Push-ups", "Chest", "Bodyweight", "Beginner", "3 x 15"),
        DbExercise("Incline Push-ups", "Chest", "Bodyweight", "Beginner", "3 x 12"),
        DbExercise("Bench Press", "Chest", "Barbell", "Intermediate", "3 x 10"),
        DbExercise("Dumbbell Press", "Chest", "Dumbbells", "Beginner", "3 x 12"),
        DbExercise("Dumbbell Flyes", "Chest", "Dumbbells", "Beginner", "3 x 12"),
        DbExercise("Chest Press Machine", "Chest", "Full Gym", "Beginner", "3 x 12"),
        DbExercise("Incline Bench Press", "Chest", "Barbell", "Intermediate", "3 x 10"),

        // Back
        DbExercise("Pull-ups", "Back", "Bodyweight", "Advanced", "3 x 8"),
        DbExercise("Chin-ups", "Back", "Bodyweight", "Intermediate", "3 x 8"),
        DbExercise("Bent Over Row", "Back", "Barbell", "Intermediate", "3 x 10"),
        DbExercise("Dumbbell Row", "Back", "Dumbbells", "Beginner", "3 x 12"),
        DbExercise("Lat Pulldown", "Back", "Full Gym", "Beginner", "3 x 12"),
        DbExercise("Seated Cable Row", "Back", "Full Gym", "Beginner", "3 x 12"),
        DbExercise("Superman", "Back", "Bodyweight", "Beginner", "3 x 15"),

        // Shoulders
        DbExercise("Shoulder Press", "Shoulders", "Dumbbells", "Beginner", "3 x 12"),
        DbExercise("Military Press", "Shoulders", "Barbell", "Intermediate", "3 x 10"),
        DbExercise("Lateral Raises", "Shoulders", "Dumbbells", "Beginner", "3 x 15"),
        DbExercise("Front Raises", "Shoulders", "Dumbbells", "Beginner", "3 x 12"),
        DbExercise("Face Pulls", "Shoulders", "Resistance Bands", "Beginner", "3 x 15"),
        DbExercise("Arnold Press", "Shoulders", "Dumbbells", "Intermediate", "3 x 10"),

        // Legs
        DbExercise("Squats", "Legs", "Bodyweight", "Beginner", "3 x 20"),
        DbExercise("Goblet Squats", "Legs", "Dumbbells", "Beginner", "3 x 12"),
        DbExercise("Barbell Squats", "Legs", "Barbell", "Intermediate", "3 x 10"),
        DbExercise("Lunges", "Legs", "Bodyweight", "Beginner", "3 x 12 each"),
        DbExercise("Leg Press", "Legs", "Full Gym", "Beginner", "3 x 12"),
        DbExercise("Leg Extensions", "Legs", "Full Gym", "Beginner", "3 x 15"),
        DbExercise("Leg Curls", "Legs", "Full Gym", "Beginner", "3 x 15"),
        DbExercise("Deadlifts", "Legs", "Barbell", "Advanced", "3 x 8"),

        // Arms - Biceps
        DbExercise("Bicep Curls", "Biceps", "Dumbbells", "Beginner", "3 x 12"),
        DbExercise("Hammer Curls", "Biceps", "Dumbbells", "Beginner", "3 x 12"),
        DbExercise("Barbell Curls", "Biceps", "Barbell", "Beginner", "3 x 10"),
        DbExercise("Concentration Curls", "Biceps", "Dumbbells", "Beginner", "3 x 12"),

        // Arms - Triceps
        DbExercise("Tricep Dips", "Triceps", "Bodyweight", "Beginner", "3 x 12"),
        DbExercise("Tricep Pushdowns", "Triceps", "Full Gym", "Beginner", "3 x 12"),
        DbExercise("Skull Crushers", "Triceps", "Barbell", "Intermediate", "3 x 10"),
        DbExercise("Overhead Extension", "Triceps", "Dumbbells", "Beginner", "3 x 12"),

        // Core
        DbExercise("Plank", "Core", "Bodyweight", "Beginner", "3 x 45 sec"),
        DbExercise("Crunches", "Core", "Bodyweight", "Beginner", "3 x 20"),
        DbExercise("Leg Raises", "Core", "Bodyweight", "Beginner", "3 x 15"),
        DbExercise("Russian Twists", "Core", "Bodyweight", "Beginner", "3 x 20"),
        DbExercise("Bicycle Crunches", "Core", "Bodyweight", "Beginner", "3 x 20"),

        // Cardio
        DbExercise("Jumping Jacks", "Cardio", "Bodyweight", "Beginner", "3 x 50"),
        DbExercise("Burpees", "Cardio", "Bodyweight", "Intermediate", "3 x 12"),
        DbExercise("Mountain Climbers", "Cardio", "Bodyweight", "Beginner", "3 x 30"),
        DbExercise("High Knees", "Cardio", "Bodyweight", "Beginner", "3 x 45 sec")
    )
}
