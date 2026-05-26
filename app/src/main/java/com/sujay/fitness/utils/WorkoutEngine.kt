package com.sujay.fitness.utils

import android.util.Log

object WorkoutEngine {

    fun generatePlan(
        goal: String,
        level: String,
        days: Int,
        minutes: Int,
        equipment: String
    ): List<WorkoutDay> {
        val plan = mutableListOf<WorkoutDay>()
        
        // Filter exercises based on equipment
        val availableExercises = ExerciseDatabase.allExercises.filter {
            it.equipment == "Bodyweight" || it.equipment == equipment || equipment == "Full Gym"
        }

        // Determine Split
        val split = when {
            days <= 3 -> listOf("Full Body", "Full Body", "Full Body")
            days == 4 -> listOf("Upper Body", "Lower Body", "Upper Body", "Lower Body")
            else -> listOf("Push", "Pull", "Legs", "Push", "Pull", "Legs").take(days)
        }

        for (i in 0 until days) {
            val focus = split[i % split.size]
            val dayExercises = mutableListOf<Exercise>()
            
            val targetExercises = when (focus) {
                "Push" -> availableExercises.filter { it.muscleGroup in listOf("Chest", "Shoulders", "Triceps") }
                "Pull" -> availableExercises.filter { it.muscleGroup in listOf("Back", "Biceps") }
                "Legs" -> availableExercises.filter { it.muscleGroup == "Legs" }
                "Upper Body" -> availableExercises.filter { it.muscleGroup in listOf("Chest", "Back", "Shoulders", "Arms") }
                "Lower Body" -> availableExercises.filter { it.muscleGroup == "Legs" }
                else -> availableExercises // Full Body
            }

            // Select 4-6 exercises based on duration
            val count = if (minutes < 30) 4 else if (minutes < 45) 5 else 6
            val shuffled = targetExercises.shuffled()
            
            // Try to pick a variety of muscle groups for full body
            val selected = if (focus == "Full Body") {
                val chest = shuffled.find { it.muscleGroup == "Chest" }
                val back = shuffled.find { it.muscleGroup == "Back" }
                val legs = shuffled.find { it.muscleGroup == "Legs" }
                val core = shuffled.find { it.muscleGroup == "Core" }
                listOfNotNull(chest, back, legs, core) + shuffled.take(count - 4).filter { it !in listOfNotNull(chest, back, legs, core) }
            } else {
                shuffled.take(count)
            }

            selected.take(count).forEach { dbEx ->
                dayExercises.add(Exercise(dbEx.name, dbEx.baseReps))
            }

            // Always add a core exercise or cardio if goal is Lose Fat
            if (goal == "Lose Fat") {
                val cardio = availableExercises.filter { it.muscleGroup == "Cardio" }.randomOrNull()
                cardio?.let { dayExercises.add(Exercise(it.name, it.baseReps)) }
            } else {
                val core = availableExercises.filter { it.muscleGroup == "Core" }.randomOrNull()
                core?.let { dayExercises.add(Exercise(it.name, it.baseReps)) }
            }

            plan.add(WorkoutDay(title = "Day ${i + 1}: $focus", exercises = dayExercises))
        }

        return plan
    }
}
