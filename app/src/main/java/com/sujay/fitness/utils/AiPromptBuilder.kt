package com.sujay.fitness.utils

object AiPromptBuilder {

    fun buildWorkoutPrompt(
        goal: String,
        days: Int,
        minutes: Int,
        weight: String,
        height: String,
        activity: String,
        workoutType: String,
        equipment: String
    ): String {

        return """
        User Profile:
        - Goal: $goal
        - Workout Frequency: $days days/week
        - Available Time: $minutes min/session
        - Stats: $weight kg, $height cm
        - Level: $activity
        - Context: $workoutType environment
        - Equipment Available: $equipment

        Task: Generate a personalized weekly workout plan in JSON.
        
        Constraints:
        - Use ONLY the equipment listed ($equipment). 
        - If 'Bodyweight Only' is selected, provide zero equipment exercises (pushups, squats, etc).
        - Format the response as a clean JSON array of WorkoutDay objects.
        
        JSON Structure:
        [
          {
            "title": "Day 1: [Muscle Group]",
            "exercises": [
              { "name": "Exercise Name", "reps": "Sets x Reps" }
            ]
          }
        ]
        """.trimIndent()
    }
}