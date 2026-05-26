package com.sujay.fitness.ui.nutrition

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sujay.fitness.data.NutritionManager
import com.sujay.fitness.data.NutritionProgressManager
import com.sujay.fitness.data.UserPreferences
import com.sujay.fitness.data.FitnessProgressManager
import com.sujay.fitness.ui.components.*
import com.sujay.fitness.ui.theme.*
import com.sujay.fitness.utils.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@Composable
fun NutritionScreen(
    viewModel: NutritionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()

    val profile = uiState.userProfile
    val fitnessProgress = uiState.fitnessProgress ?: FitnessProgressManager.FitnessProgress(1, 0, 0L, 1, false, false)
    
    val targetCalories = profile["daily_calories"]?.toIntOrNull() ?: 2400
    val targetProtein = profile["daily_protein"]?.toIntOrNull() ?: 150
    val targetCarbs = profile["daily_carbs"]?.toIntOrNull() ?: 250
    val targetFat = profile["daily_fat"]?.toIntOrNull() ?: 70
    val targets = NutritionTargets(targetCalories, targetProtein, targetCarbs, targetFat)

    val currentDay = fitnessProgress.currentDay
    
    // We still need these managers for some logic, or move it to ViewModel
    val nutritionManager = remember { NutritionManager(UserPreferences(context)) }
    val isAlreadyCompleted = fitnessProgress.isNutritionDone

    val nutritionHistoryJson = profile["nutrition_history"] ?: "[]"
    val nutritionHistory = remember(nutritionHistoryJson) {
        try {
            Json { ignoreUnknownKeys = true }.decodeFromString<List<NutritionHistory>>(nutritionHistoryJson)
        } catch (e: Exception) {
            emptyList()
        }
    }

    val mealPlan = uiState.mealPlan
    val isLoading = uiState.isLoading
    val isRateLimited = uiState.isRateLimited
    var isCustomizing by remember { mutableStateOf(false) }
    
    var foodToReplace by remember { mutableStateOf<Pair<String, FoodItem>?>(null) } // MealName, FoodItem

    val progress = remember(mealPlan, targets, isAlreadyCompleted, nutritionHistory) {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        val todayStartMs = cal.timeInMillis

        val todayStats = nutritionHistory.find { it.date >= todayStartMs }

        if (isAlreadyCompleted && todayStats != null) {
            NutritionProgress(
                consumedCalories = todayStats.calories,
                consumedProtein = todayStats.protein,
                consumedCarbs = todayStats.carbs,
                consumedFat = todayStats.fat,
                nutritionScore = todayStats.score,
                completedCount = 1,
                totalCount = 1
            )
        } else {
            nutritionManager.calculateProgress(mealPlan, targets)
        }
    }

    if (isCustomizing) {
        NutritionCustomizationScreen(onBack = {
            isCustomizing = false
            viewModel.loadPlan(force = true)
        })
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // 🔹 HEADER
        Row(
            modifier = Modifier.fillMaxWidth().padding(Spacing.lg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Nutrition", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val diet = profile["diet_type"] ?: "Non-Veg"
                    val emoji = when(diet) {
                        "Vegetarian" -> "🥗"
                        "Vegan" -> "🌿"
                        "Jain" -> "🕉️"
                        else -> "🥩"
                    }
                    Surface(color = NeonLime.copy(alpha = 0.1f), shape = CircleShape) {
                        Text(
                            text = "$emoji $diet",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            color = NeonLime
                        )
                    }
                }
            }
            
            Row {
                IconButton(onClick = { isCustomizing = true }, enabled = !isLoading) {
                    Icon(Icons.Default.Settings, contentDescription = "Customize")
                }
            }
        }

        if (isRateLimited) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                color = MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                Text(text = "⏳ Too many AI requests. Please wait a few minutes before generating a new plan.", 
                     modifier = Modifier.padding(Spacing.md), 
                     style = MaterialTheme.typography.bodySmall, 
                     color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }

        // 🟢 Nutrition Progress Week Card
        NutritionWeekCard(currentDay = if (isAlreadyCompleted) currentDay - 1 else currentDay)

        // 🔥 CALORIE CARD
        CalorieCard(current = progress.consumedCalories, target = targetCalories)

        Spacer(Modifier.height(Spacing.lg))

        // 🔥 MACROS
        MacroDashboard(
            protein = progress.consumedProtein to targetProtein,
            carbs = progress.consumedCarbs to targetCarbs,
            fat = progress.consumedFat to targetFat
        )

        Spacer(Modifier.height(Spacing.xl))

        // 🔥 NUTRITION SCORE
        NutritionScoreCard(score = progress.nutritionScore)

        Spacer(Modifier.height(Spacing.xl))

        // 🔥 TODAY'S MEALS SUMMARY
        MealSummaryCard(progress)

        Spacer(Modifier.height(Spacing.xl))

        // 🔥 MEAL PLAN
        if (!isAlreadyCompleted) {
            SectionHeader(
                "Day $currentDay Meal Plan",
                modifier = Modifier.padding(horizontal = Spacing.lg)
            )
        }

        Box(modifier = Modifier.padding(horizontal = Spacing.lg)) {
            when {
                isLoading -> LoadingState()
                else -> {
                    Column {
                        if (isAlreadyCompleted) {
                            CompletedTodayCard()
                            Spacer(Modifier.height(Spacing.lg))
                            SectionHeader("Preview: Day $currentDay Plan")
                        }

                        if (mealPlan.isEmpty()) {
                            if (!isAlreadyCompleted) {
                                EmptyState(
                                    isError = uiState.errorMessage != null,
                                    errorMsg = uiState.errorMessage
                                ) {
                                    viewModel.loadPlan(force = true)
                                }
                            }
                        } else {
                            mealPlan.forEach { meal ->
                                MealCard(
                                    meal = meal,
                                    isReadOnly = isAlreadyCompleted,
                                    onToggleCompletion = { completed ->
                                        if (!isAlreadyCompleted) {
                                            viewModel.toggleMealCompletion(meal.mealName, completed)
                                        }
                                    },
                                    onReplaceFood = { food -> 
                                        if (!isAlreadyCompleted) {
                                            foodToReplace = meal.mealName to food 
                                        }
                                    }
                                )
                            }
                            
                            if (!isAlreadyCompleted) {
                                Spacer(Modifier.height(Spacing.lg))
                                
                                // 🏁 COMPLETE TODAY BUTTON
                                val allCompleted = progress.completedCount == progress.totalCount && progress.totalCount > 0
                                Button(
                                    onClick = {
                                        viewModel.completeToday(currentDay)
                                        // Sync
                                        scope.launch {
                                            val prefs = UserPreferences(context)
                                            val syncManager = com.sujay.fitness.data.FirebaseSyncManager(prefs)
                                            syncManager.pushLocalToCloud()
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(56.dp),
                                    shape = ShapeButton,
                                    enabled = allCompleted,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (allCompleted) NeonLime else Color.Gray,
                                        contentColor = DeepCharcoal
                                    )
                                ) {
                                    Icon(Icons.Default.CheckCircle, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("COMPLETE TODAY'S NUTRITION", fontWeight = FontWeight.ExtraBold)
                                }
                                
                                if (!allCompleted) {
                                    Text(
                                        "Complete all meals to finish the day.",
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                Spacer(Modifier.height(Spacing.md))
                                Text(
                                    "Come back tomorrow to track these meals.",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonLime
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.xxxl))
    }

    // Replace Food Dialog
    if (foodToReplace != null) {
        val (mealName, food) = foodToReplace!!
        IngredientReplacementDialog(
            foodName = food.name,
            onDismiss = { foodToReplace = null },
            onReplace = { newFood ->
                viewModel.replaceIngredient(mealName, food.name, newFood)
                foodToReplace = null
            }
        )
    }
}

@Composable
fun NutritionWeekCard(currentDay: Int) {
    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Weekly Progression", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("Day $currentDay / 7", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${((currentDay - 1).toFloat() / 7 * 100).toInt()}%", fontWeight = FontWeight.Bold, color = NeonLime)
        }
        Spacer(Modifier.height(Spacing.md))
        LinearProgressIndicator(
            progress = { (currentDay - 1).toFloat() / 7 },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = NeonLime,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun CompletedTodayCard() {
    FitCard(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(Spacing.lg)) {
            Text("🎉", fontSize = 48.sp)
            Text("Day Complete!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(Spacing.md))
            Text(
                "You have already completed today's nutrition plan. Come back tomorrow for your next customized menu!",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MealSummaryCard(progress: NutritionProgress) {
    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Today's Meals", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${progress.completedCount} / ${progress.totalCount} Completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Surface(
                color = NeonLime.copy(alpha = 0.1f),
                shape = CircleShape
            ) {
                Text(
                    text = "${(progress.completedCount.toFloat() / progress.totalCount.coerceAtLeast(1) * 100).toInt()}%",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonLime,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun CalorieCard(current: Int, target: Int) {
    val progressValue = (current.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1.2f)
    
    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Calories", style = MaterialTheme.typography.labelLarge, color = NeonLime, fontWeight = FontWeight.Bold)
                Text(
                    "$current / $target kcal",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { if (progressValue > 1f) 1f else progressValue },
                    modifier = Modifier.size(60.dp),
                    color = if (progressValue > 1f) Color.Red else NeonLime,
                    strokeWidth = 6.dp,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    "${(progressValue * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(Modifier.height(Spacing.md))
        
        LinearProgressIndicator(
            progress = { if (progressValue > 1f) 1f else progressValue },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = if (progressValue > 1f) Color.Red else NeonLime,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun MacroDashboard(protein: Pair<Int, Int>, carbs: Pair<Int, Int>, fat: Pair<Int, Int>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        MacroCard("Protein", "${protein.first}/${protein.second}g", protein.first.toFloat() / protein.second.coerceAtLeast(1), ProteinColor, Modifier.weight(1f))
        MacroCard("Carbs", "${carbs.first}/${carbs.second}g", carbs.first.toFloat() / carbs.second.coerceAtLeast(1), CarboColor, Modifier.weight(1f))
        MacroCard("Fat", "${fat.first}/${fat.second}g", fat.first.toFloat() / fat.second.coerceAtLeast(1), FatColor, Modifier.weight(1f))
    }
}

@Composable
fun MacroCard(label: String, value: String, progress: Float, color: Color, modifier: Modifier = Modifier) {
    FitCard(modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = color,
                trackColor = color.copy(alpha = 0.1f)
            )
        }
    }
}

@Composable
fun NutritionScoreCard(score: Int) {
    GradientCard(modifier = Modifier.padding(horizontal = Spacing.lg).fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text("$score", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = DeepCharcoal)
            }
            Spacer(Modifier.width(Spacing.md))
            Column {
                Text("Nutrition Score", color = DeepCharcoal, fontWeight = FontWeight.Bold)
                val msg = when {
                    score >= 90 -> "Excellent adherence!"
                    score >= 70 -> "Good progress today."
                    else -> "Keep focusing on your targets."
                }
                Text(msg, color = DeepCharcoal.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun MealCard(meal: Meal, isReadOnly: Boolean = false, onToggleCompletion: (Boolean) -> Unit, onReplaceFood: (FoodItem) -> Unit) {
    FitCard(
        modifier = Modifier.padding(vertical = Spacing.xs),
        containerColor = if (meal.completed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(meal.mealName, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${meal.calories} kcal", style = MaterialTheme.typography.labelSmall, color = NeonLime)
                        Text("${meal.protein}g P", style = MaterialTheme.typography.labelSmall, color = ProteinColor)
                        Text("${meal.carbs}g C", style = MaterialTheme.typography.labelSmall, color = CarboColor)
                        Text("${meal.fat}g F", style = MaterialTheme.typography.labelSmall, color = FatColor)
                    }
                }
                
                Checkbox(
                    checked = meal.completed,
                    onCheckedChange = if (isReadOnly) null else onToggleCompletion,
                    colors = CheckboxDefaults.colors(checkedColor = NeonLime),
                    enabled = !isReadOnly
                )
            }
            
            Spacer(Modifier.height(Spacing.sm))
            
            Text("Foods:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            meal.foods.forEach { food ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    Icon(
                        if (meal.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null, 
                        modifier = Modifier.size(14.dp), 
                        tint = if (meal.completed) NeonLime else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("${food.name} (${food.quantity})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    
                    if (!meal.completed && !isReadOnly) {
                        Text(
                            "Swap",
                            modifier = Modifier.clickable { onReplaceFood(food) },
                            color = NeonLime,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IngredientReplacementDialog(foodName: String, onDismiss: () -> Unit, onReplace: (FoodItem) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Swap $foodName", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Select a healthy alternative:", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(Spacing.md))
                
                val alternatives = when {
                    foodName.contains("Chicken", true) -> listOf(FoodItem("Paneer", "150g"), FoodItem("Tofu", "150g"), FoodItem("Eggs", "3 Large"))
                    foodName.contains("Egg", true) -> listOf(FoodItem("Tofu", "100g"), FoodItem("Moong Dal", "50g (Dry)"), FoodItem("Greek Yogurt", "200g"))
                    foodName.contains("Oats", true) -> listOf(FoodItem("Dalia", "60g"), FoodItem("Quinoa", "60g"), FoodItem("Brown Rice", "50g"))
                    foodName.contains("Milk", true) -> listOf(FoodItem("Soy Milk", "250ml"), FoodItem("Almond Milk", "250ml"), FoodItem("Curd", "150g"))
                    else -> listOf(FoodItem("Almonds", "20g"), FoodItem("Walnuts", "20g"), FoodItem("Peanut Butter", "1 tbsp"))
                }
                
                alternatives.forEach { alt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onReplace(alt) }
                            .padding(vertical = Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.SwapHoriz, null, tint = NeonLime, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(Spacing.md))
                        Column {
                            Text(alt.name, fontWeight = FontWeight.Bold)
                            Text(alt.quantity, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun LoadingState() {
    FitCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            CircularProgressIndicator(color = NeonLime)
            Text("Generating personalized nutrition plan...", textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun EmptyState(isError: Boolean, errorMsg: String?, onGenerate: () -> Unit) {
    FitCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Icon(
                if (isError) Icons.Default.ErrorOutline else Icons.Default.RestaurantMenu, 
                null, 
                modifier = Modifier.size(48.dp), 
                tint = if (isError) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
            )
            Text(if (isError) "Generation Failed" else "No meal plan yet", fontWeight = FontWeight.Bold)
            if (isError && errorMsg != null) {
                Text(errorMsg, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
            }
            Button(onClick = onGenerate, shape = ShapeButton) {
                Text(if (isError) "Try Again" else "Generate My Meal Plan")
            }
        }
    }
}
