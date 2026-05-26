package com.sujay.fitness.utils

data class DbFood(
    val name: String,
    val calories: Int, // per 100g
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val category: String,
    val isVeg: Boolean,
    val isVegan: Boolean,
    val isJain: Boolean,
    val defaultServing: Int = 100 // in grams
)

object FoodDatabase {
    val allFoods = listOf(
        // Proteins
        DbFood("Chicken Breast", 165, 31, 0, 4, "Protein", false, false, false),
        DbFood("Eggs", 155, 13, 1, 11, "Protein", true, false, false, 150), // ~3 eggs
        DbFood("Paneer", 265, 18, 1, 20, "Protein", true, false, true),
        DbFood("Tofu", 76, 8, 2, 5, "Protein", true, true, true),
        DbFood("Fish (Salmon)", 208, 20, 0, 13, "Protein", false, false, false),
        DbFood("Greek Yogurt", 59, 10, 4, 0, "Protein", true, false, true, 200),
        DbFood("Whey Protein", 380, 80, 5, 5, "Protein", true, false, true, 30),

        // Carbs / Grains
        DbFood("Oats", 389, 17, 66, 7, "Grain", true, true, true, 50),
        DbFood("Brown Rice", 110, 3, 23, 1, "Grain", true, true, true, 150),
        DbFood("White Rice", 130, 3, 28, 0, "Grain", true, true, true, 150),
        DbFood("Sweet Potato", 86, 2, 20, 0, "Carb", true, true, false, 200),
        DbFood("Banana", 89, 1, 23, 0, "Fruit", true, true, true, 120),
        DbFood("Apple", 52, 0, 14, 0, "Fruit", true, true, true, 150),
        DbFood("Bread (Whole Wheat)", 247, 13, 41, 3, "Grain", true, true, true, 60),

        // Healthy Fats
        DbFood("Almonds", 579, 21, 22, 50, "Fat", true, true, true, 20),
        DbFood("Walnuts", 654, 15, 14, 65, "Fat", true, true, true, 20),
        DbFood("Peanut Butter", 588, 25, 20, 50, "Fat", true, true, true, 30),
        DbFood("Avocado", 160, 2, 9, 15, "Fat", true, true, true, 100),

        // Lentils / Pulses
        DbFood("Dal (Lentils)", 116, 9, 20, 0, "Protein/Carb", true, true, true, 200),
        DbFood("Chickpeas", 164, 9, 27, 3, "Protein/Carb", true, true, true, 150),
        DbFood("Moong Dal", 105, 7, 19, 0, "Protein/Carb", true, true, true, 150),

        // Vegetables
        DbFood("Broccoli", 34, 3, 7, 0, "Veggie", true, true, true, 150),
        DbFood("Spinach", 23, 3, 4, 0, "Veggie", true, true, true, 100),
        DbFood("Cucumber", 15, 1, 4, 0, "Veggie", true, true, true, 200),
        DbFood("Carrot", 41, 1, 10, 0, "Veggie", true, true, false, 100)
    )
}
