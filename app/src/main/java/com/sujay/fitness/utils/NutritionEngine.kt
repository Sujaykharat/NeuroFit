package com.sujay.fitness.utils

import kotlin.math.roundToInt

object NutritionEngine {

    fun generateMealPlan(
        goal: String,
        dietType: String,
        mealCount: Int,
        targets: NutritionTargets
    ): List<Meal> {
        val plan = mutableListOf<Meal>()
        
        // Filter foods by diet compatibility
        val availableFoods = FoodDatabase.allFoods.filter {
            when (dietType) {
                "Vegan" -> it.isVegan
                "Vegetarian" -> it.isVeg
                "Jain" -> it.isJain
                else -> true // Non-Veg
            }
        }

        val targetCaloriesPerMeal = targets.calories / mealCount
        val targetProteinPerMeal = targets.protein / mealCount
        
        val mealNames = when (mealCount) {
            3 -> listOf("Breakfast", "Lunch", "Dinner")
            4 -> listOf("Breakfast", "Lunch", "Dinner", "Snack")
            5 -> listOf("Breakfast", "Snack 1", "Lunch", "Snack 2", "Dinner")
            else -> List(mealCount) { "Meal ${it + 1}" }
        }

        for (i in 0 until mealCount) {
            val mealName = mealNames[i]
            val mealFoods = mutableListOf<FoodItem>()
            var currentCalories = 0
            var currentProtein = 0
            var currentCarbs = 0
            var currentFat = 0

            // 1. Pick a Protein Source
            val proteins = availableFoods.filter { it.category.contains("Protein") }.shuffled()
            val mainProtein = proteins.firstOrNull()
            
            mainProtein?.let { food ->
                // Calculate amount to get ~targetProteinPerMeal
                val amount = ((targetProteinPerMeal.toDouble() / food.protein) * 100).roundToInt().coerceIn(50, 250)
                val factor = amount / 100.0
                
                mealFoods.add(FoodItem(food.name, "${amount}g"))
                currentCalories += (food.calories * factor).toInt()
                currentProtein += (food.protein * factor).toInt()
                currentCarbs += (food.carbs * factor).toInt()
                currentFat += (food.fat * factor).toInt()
            }

            // 2. Pick a Carb Source (Grain/Fruit)
            val carbs = availableFoods.filter { it.category == "Grain" || it.category == "Carb" || it.category == "Fruit" }.shuffled()
            val mainCarb = carbs.firstOrNull()
            
            mainCarb?.let { food ->
                val remainingCals = targetCaloriesPerMeal - currentCalories
                val amount = ((remainingCals.toDouble() / food.calories.coerceAtLeast(1)) * 100).roundToInt().coerceIn(50, 200)
                val factor = amount / 100.0
                
                mealFoods.add(FoodItem(food.name, "${amount}g"))
                currentCalories += (food.calories * factor).toInt()
                currentProtein += (food.protein * factor).toInt()
                currentCarbs += (food.carbs * factor).toInt()
                currentFat += (food.fat * factor).toInt()
            }

            // 3. Add Veggie (Free)
            if (mealName in listOf("Lunch", "Dinner")) {
                val veggie = availableFoods.filter { it.category == "Veggie" }.randomOrNull()
                veggie?.let { food ->
                    mealFoods.add(FoodItem(food.name, "150g"))
                    currentCalories += (food.calories * 1.5).toInt()
                    currentProtein += (food.protein * 1.5).toInt()
                }
            }

            plan.add(Meal(
                mealName = mealName,
                foods = mealFoods,
                calories = currentCalories,
                protein = currentProtein,
                carbs = currentCarbs,
                fat = currentFat,
                completed = false
            ))
        }

        return plan
    }
}
