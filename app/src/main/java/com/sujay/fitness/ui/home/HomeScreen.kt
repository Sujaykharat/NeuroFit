package com.sujay.fitness.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sujay.fitness.data.*
import com.sujay.fitness.ui.components.*
import com.sujay.fitness.ui.theme.*
import com.sujay.fitness.utils.*
import com.sujay.fitness.utils.WorkoutDay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.util.*

@Composable
fun HomeScreen(
    onStartWorkout: () -> Unit,
    onViewMealPlan: () -> Unit,
    onViewProgress: () -> Unit,
    onProfileClick: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { UserPreferences(context) }
    val workoutManager = remember { WorkoutProgressManager(context) }
    val fitnessManager = remember { FitnessProgressManager(context, prefs) }
    val nutritionManager = remember { NutritionManager(prefs) }
    val weightManager = remember { WeightTrackerManager(context, prefs) }
    val achievementManager = remember { AchievementManager(prefs) }
    
    val profile by prefs.userProfile.collectAsState(initial = emptyMap())
    val fitnessProgress by fitnessManager.progress.collectAsState(initial = null)
    val workoutProgress by workoutManager.progress.collectAsState(initial = null)
    val weightHistory by weightManager.weightHistory.collectAsState(initial = emptyList())
    val achievements by achievementManager.achievements.collectAsState(initial = emptyList())
    
    val mealPlanJson = profile["meal_plan"] ?: ""
    val mealPlan = remember(mealPlanJson) {
        if (mealPlanJson.isEmpty()) emptyList<Meal>()
        else try { Json { ignoreUnknownKeys = true }.decodeFromString<List<Meal>>(mealPlanJson) } catch(e: Exception) { emptyList() }
    }

    val targetCalories = profile["daily_calories"]?.toIntOrNull() ?: 2400
    val targetProtein = profile["daily_protein"]?.toIntOrNull() ?: 150
    val targetCarbs = profile["daily_carbs"]?.toIntOrNull() ?: 250
    val targetFat = profile["daily_fat"]?.toIntOrNull() ?: 70
    val targets = NutritionTargets(targetCalories, targetProtein, targetCarbs, targetFat)

    val currentFitnessDay = fitnessProgress?.currentDay ?: 1
    val isWorkoutCompletedToday = fitnessProgress?.isWorkoutDone ?: false
    val isNutritionCompletedToday = fitnessProgress?.isNutritionDone ?: false

    val nutritionProgress = remember(mealPlan, targets) {
        nutritionManager.calculateProgress(mealPlan, targets)
    }

    val workoutScore = if (isWorkoutCompletedToday) 0.5f else 0f
    
    // Improved real-time nutrition score calculation
    val nutritionScore = when {
        isNutritionCompletedToday -> 0.5f
        mealPlan.isEmpty() -> 0f
        else -> {
            val completionRatio = nutritionProgress.completedCount.toFloat() / mealPlan.size.coerceAtLeast(1)
            completionRatio * 0.5f
        }
    }
    val dailyProgress = workoutScore + nutritionScore

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
    ) {
        // 🔹 HERO SECTION
        DailyHeroCard(
            name = profile["displayName"] ?: "Athlete",
            goal = profile["goal"] ?: "Stay Fit",
            streak = workoutProgress?.currentStreak ?: 0,
            weight = weightHistory.lastOrNull()?.weight?.toDouble() ?: 0.0,
            onProfileClick = onProfileClick
        )

        Spacer(Modifier.height(Spacing.lg))

        // 🔹 PROGRESS RING
        DailyProgressRingSection(progress = dailyProgress)

        Spacer(Modifier.height(Spacing.xl))

        // 🔹 QUICK STATS
        QuickStatsRow(
            streak = workoutProgress?.currentStreak ?: 0,
            weight = weightHistory.lastOrNull()?.weight?.toDouble() ?: 0.0,
            workouts = workoutProgress?.totalCompleted ?: 0,
            achievements = achievements.count { it.unlockedAt != null }
        )

        Spacer(Modifier.height(Spacing.xl))

        // 🔹 TODAY'S WORKOUT
        TodayWorkoutCard(
            currentDay = currentFitnessDay,
            savedPlanJson = workoutProgress?.savedPlanJson ?: "",
            isCompleted = isWorkoutCompletedToday,
            onStart = onStartWorkout
        )

        Spacer(Modifier.height(Spacing.lg))

        // 🔹 TODAY'S NUTRITION
        TodayNutritionCard(
            currentDay = currentFitnessDay,
            mealPlan = mealPlan,
            consumedCalories = nutritionProgress.consumedCalories,
            targetCalories = targetCalories,
            isCompleted = isNutritionCompletedToday,
            onView = onViewMealPlan
        )

        Spacer(Modifier.height(Spacing.xl))

        // 🔹 WEEKLY GOALS
        WeeklyGoalsSection(
            workoutCompleted = profile["completed_workouts_count"]?.toIntOrNull() ?: 0,
            workoutGoal = profile["days"]?.toIntOrNull() ?: 4,
            nutritionCompleted = fitnessProgress?.currentDay ?: 1
        )

        Spacer(Modifier.height(Spacing.lg))

        // 🔹 LATEST ACHIEVEMENT
        LatestAchievementCard(
            achievement = achievements.filter { it.unlockedAt != null }.maxByOrNull { it.unlockedAt!! },
            onViewAll = onViewProgress
        )

        Spacer(Modifier.height(Spacing.lg))

        // 🔹 WEIGHT TREND PREVIEW
        WeightTrendPreview(
            weightHistory = weightHistory,
            onClick = onViewProgress
        )

        Spacer(Modifier.height(Spacing.xxxl))
    }
}

@Composable
fun DailyHeroCard(name: String, goal: String, streak: Int, weight: Double, onProfileClick: () -> Unit) {
    GradientCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.lg)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepCharcoal,
                    fontWeight = FontWeight.ExtraBold
                )
                IconButton(onClick = onProfileClick) {
                    Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = DeepCharcoal, modifier = Modifier.size(32.dp))
                }
            }
            
            Spacer(Modifier.height(Spacing.md))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                HeroStat("Goal", goal)
                HeroStat("Streak", "$streak Days")
                HeroStat("Weight", if (weight > 0) "${String.format("%.1f", weight)} kg" else "--")
            }
        }
    }
}

@Composable
fun HeroStat(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = DeepCharcoal.copy(alpha = 0.7f))
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = DeepCharcoal)
    }
}

@Composable
fun DailyProgressRingSection(progress: Float) {
    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Daily Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "You're doing great today!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = NeonLime,
                    strokeWidth = 8.dp,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun QuickStatsRow(streak: Int, weight: Double, workouts: Int, achievements: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        MiniStatCard("🔥", "$streak", "Streak", Modifier.weight(1f))
        MiniStatCard("⚖", if (weight > 0) String.format("%.1f", weight) else "--", "kg", Modifier.weight(1f))
        MiniStatCard("🏋", "$workouts", "Workouts", Modifier.weight(1f))
        MiniStatCard("🏆", "$achievements", "Badges", Modifier.weight(1f))
    }
}

@Composable
fun MiniStatCard(icon: String, value: String, label: String, modifier: Modifier = Modifier) {
    FitCard(modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(icon, fontSize = 20.sp)
            Text(value, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TodayWorkoutCard(currentDay: Int, savedPlanJson: String, isCompleted: Boolean, onStart: () -> Unit) {
    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        Text("Today's Workout (Day $currentDay)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        
        Spacer(Modifier.height(Spacing.md))
        
        if (savedPlanJson.isEmpty()) {
            EmptyStateSmall("Start your first workout", "Setup your plan in the workouts tab.")
        } else {
            val plan = try { Json.decodeFromString<List<WorkoutDay>>(savedPlanJson) } catch(e: Exception) { emptyList() }
            val today = plan.getOrNull(currentDay - 1) ?: plan.firstOrNull()
            
            if (today != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(today.title, fontWeight = FontWeight.Bold)
                        Text("${today.exercises.size} Exercises • 30 Min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    
                    if (isCompleted) {
                        Icon(Icons.Default.CheckCircle, null, tint = NeonLime, modifier = Modifier.size(32.dp))
                    } else {
                        Button(
                            onClick = onStart,
                            shape = ShapeButton,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DeepCharcoal)
                        ) {
                            Text("START", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TodayNutritionCard(currentDay: Int, mealPlan: List<Meal>, consumedCalories: Int, targetCalories: Int, isCompleted: Boolean, onView: () -> Unit) {
    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Day $currentDay Nutrition", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (isCompleted) {
                Icon(Icons.Default.CheckCircle, null, tint = NeonLime, modifier = Modifier.size(24.dp))
            } else {
                TextButton(onClick = onView) {
                    Text("VIEW PLAN", color = NeonLime, fontWeight = FontWeight.Bold)
                }
            }
        }
        
        if (mealPlan.isEmpty() && !isCompleted) {
            EmptyStateSmall("Generate your meal plan", "Get your AI nutrition guide today.")
        } else if (isCompleted) {
            Text(
                "You've reached your targets for today! Great job staying on track.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onView,
                modifier = Modifier.fillMaxWidth(),
                shape = ShapeButton,
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime.copy(alpha = 0.1f), contentColor = NeonLime)
            ) {
                Text("PREVIEW TOMORROW'S PLAN")
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                mealPlan.forEach { meal ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (meal.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            null,
                            tint = if (meal.completed) NeonLime else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(meal.mealName, style = MaterialTheme.typography.bodySmall)
                    }
                }
                
                Spacer(Modifier.height(Spacing.sm))
                
                LinearProgressIndicator(
                    progress = { (consumedCalories.toFloat() / targetCalories.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = NeonLime,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    "$consumedCalories / $targetCalories kcal",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
fun WeeklyGoalsSection(workoutCompleted: Int, workoutGoal: Int, nutritionCompleted: Int) {
    Column(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        SectionHeader("Weekly Goals")
        Spacer(Modifier.height(Spacing.md))
        
        FitCard {
            GoalProgressBar("Workouts", workoutCompleted, workoutGoal, NeonLime)
            Spacer(Modifier.height(Spacing.md))
            GoalProgressBar("Nutrition Days", nutritionCompleted - 1, 7, ElectricBlue)
        }
    }
}

@Composable
fun GoalProgressBar(label: String, current: Int, total: Int, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("$current / $total", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (current.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun LatestAchievementCard(achievement: Achievement?, onViewAll: () -> Unit) {
    if (achievement != null) {
        FitCard(
            modifier = Modifier.padding(horizontal = Spacing.lg),
            onClick = onViewAll
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NeonLime.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(achievement.icon, fontSize = 24.sp)
                }
                Spacer(Modifier.width(Spacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text("🏆 Latest Achievement", style = MaterialTheme.typography.labelSmall, color = NeonLime, fontWeight = FontWeight.Bold)
                    Text(achievement.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(achievement.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
            }
        }
    }
}

@Composable
fun WeightTrendPreview(weightHistory: List<WeightEntry>, onClick: () -> Unit) {
    FitCard(
        modifier = Modifier.padding(horizontal = Spacing.lg),
        onClick = onClick
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Weight Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (weightHistory.isNotEmpty()) {
                    val current = weightHistory.last().weight
                    val start = weightHistory.first().weight
                    val diff = current - start
                    Text(
                        "${String.format("%.1f", current)} kg (${if(diff >= 0) "+" else ""}${String.format("%.1f", diff)} kg this month)",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (diff <= 0) NeonLime else Color.Red
                    )
                } else {
                    Text("No weight data yet", style = MaterialTheme.typography.bodySmall)
                }
            }
            Icon(Icons.Default.TrendingDown, null, tint = NeonLime)
        }
    }
}

@Composable
fun EmptyStateSmall(title: String, subtitle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(Spacing.md)) {
        Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}
