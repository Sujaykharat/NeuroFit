package com.sujay.fitness.ui.workouts

import android.util.Log
import androidx.activity.compose.BackHandler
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
import com.sujay.fitness.data.UserPreferences
import com.sujay.fitness.data.WorkoutHistory
import com.sujay.fitness.data.WorkoutProgressManager
import com.sujay.fitness.data.FitnessProgressManager
import com.sujay.fitness.ui.components.*
import com.sujay.fitness.ui.theme.*
import com.sujay.fitness.utils.WorkoutDay
import com.sujay.fitness.utils.Exercise
import kotlinx.coroutines.*

@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()

    val profile = uiState.userProfile
    val fitnessProgress = uiState.fitnessProgress ?: FitnessProgressManager.FitnessProgress(1, 0, 0L, 1, false, false)
    val history = uiState.workoutHistory
    val aiPlan = uiState.aiPlan
    val isLoading = uiState.isLoading
    val errorMessage = uiState.errorMessage

    val goal = profile["goal"] ?: "Maintain"
    val days = profile["days"]?.toIntOrNull() ?: 3
    val minutes = profile["minutes"]?.toIntOrNull() ?: 30

    val isWorkoutCompletedToday = fitnessProgress.isWorkoutDone

    // Session State
    var activeWorkoutDay by remember { mutableStateOf<WorkoutDay?>(null) }
    var isWorkoutComplete by remember { mutableStateOf(false) }
    var isCustomizing by remember { mutableStateOf(false) }

    // Exercise Replacement State
    var exerciseToReplace by remember { mutableStateOf<Pair<Int, Int>?>(null) } // DayIdx, ExerciseIdx

    // ── SCREEN ROUTING ──────────────────────────────────────────────────────
    when {
        isCustomizing -> {
            WorkoutCustomizationScreen(
                onBack = { isCustomizing = false },
                onGenerated = { 
                    isCustomizing = false 
                    viewModel.loadPlan(force = true)
                }
            )
        }
        isWorkoutComplete -> {
            WorkoutCompletionScreen(
                onReturn = {
                    isWorkoutComplete = false
                    activeWorkoutDay = null
                }
            )
        }
        activeWorkoutDay != null -> {
            WorkoutSessionContent(
                workoutDay = activeWorkoutDay!!,
                onFinish = {
                    viewModel.completeWorkout(activeWorkoutDay!!, fitnessProgress.currentDay, minutes)
                    
                    // Trigger Cloud Sync after completion
                    scope.launch {
                        val prefs = UserPreferences(context)
                        val syncManager = com.sujay.fitness.data.FirebaseSyncManager(prefs)
                        syncManager.pushLocalToCloud()
                    }

                    isWorkoutComplete = true
                },
                onCancel = { activeWorkoutDay = null }
            )
        }
        else -> {
            MainWorkoutContent(
                goal = goal,
                days = days,
                aiPlan = aiPlan,
                isLoading = isLoading,
                isRateLimited = uiState.isRateLimited,
                errorMessage = errorMessage,
                fitnessProgress = fitnessProgress,
                isAlreadyCompletedToday = isWorkoutCompletedToday,
                history = history,
                currentStreak = uiState.currentStreak,
                totalWorkouts = uiState.totalWorkouts,
                onStartWorkout = { activeWorkoutDay = it },
                onStartNextWeek = { viewModel.startNextWeek() },
                onCustomizePlan = { isCustomizing = true },
                onRegenerate = { viewModel.loadPlan(force = true) },
                onReplaceExercise = { dayIdx, exIdx -> exerciseToReplace = dayIdx to exIdx }
            )
        }
    }

    if (exerciseToReplace != null && aiPlan != null) {
        val (dIdx, eIdx) = exerciseToReplace!!
        val currentEx = aiPlan.getOrNull(dIdx)?.exercises?.getOrNull(eIdx)
        
        if (currentEx != null) {
            ExerciseReplacementDialog(
                exerciseName = currentEx.name,
                onDismiss = { exerciseToReplace = null },
                onReplace = { newName ->
                    viewModel.replaceExercise(dIdx, eIdx, newName)
                    exerciseToReplace = null
                }
            )
        }
    }
}

@Composable
fun MainWorkoutContent(
    goal: String,
    days: Int,
    aiPlan: List<WorkoutDay>?,
    isLoading: Boolean,
    isRateLimited: Boolean,
    errorMessage: String?,
    fitnessProgress: FitnessProgressManager.FitnessProgress,
    isAlreadyCompletedToday: Boolean,
    history: List<WorkoutHistory>,
    currentStreak: Int,
    totalWorkouts: Int,
    onStartWorkout: (WorkoutDay) -> Unit,
    onStartNextWeek: () -> Unit,
    onCustomizePlan: () -> Unit,
    onRegenerate: () -> Unit,
    onReplaceExercise: (Int, Int) -> Unit
) {
    val isWeekComplete = fitnessProgress.currentDay > days
    val canWorkoutToday = !isAlreadyCompletedToday && !isWeekComplete

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(Spacing.lg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Workout Plan", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$goal • $days days/week", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (!isLoading && aiPlan != null) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "Week ${fitnessProgress.weekNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
            Row {
                IconButton(onClick = onCustomizePlan, enabled = !isLoading) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            }
        }

        // 1. Weekly Progress Section
        WeeklyProgressSection(completed = (fitnessProgress.currentDay - 1).coerceAtMost(days), total = days)

        // 2. Workout Streak Card
        StreakCard(streak = currentStreak)

        // Content
        Column(modifier = Modifier.padding(horizontal = Spacing.lg)) {
            if (isRateLimited) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.xs),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = "⏳ Too many AI requests. Please wait a few minutes before generating a new plan.", 
                         modifier = Modifier.padding(Spacing.md), 
                         style = MaterialTheme.typography.bodySmall, 
                         color = MaterialTheme.colorScheme.onErrorContainer)
                }
            } else if (errorMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.xs),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = "⚠️ $errorMessage", modifier = Modifier.padding(Spacing.md), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }

            when {
                isLoading -> {
                    FitCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(Spacing.xl), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                            CircularProgressIndicator(color = NeonLime)
                            Text("Generating your personalized workout plan...", textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                isWeekComplete -> {
                    WeekCompletedCard(
                        fitnessProgress = fitnessProgress,
                        currentStreak = currentStreak,
                        totalWorkouts = totalWorkouts,
                        onStartNextWeek = onStartNextWeek,
                        onCustomizePlan = onCustomizePlan
                    )
                }
                aiPlan != null && aiPlan.isNotEmpty() -> {
                    val displayType = if (goal.contains("Muscle")) "🏋 Gym" else "🏠 Home"
                    
                    Surface(
                        color = NeonLime.copy(alpha = 0.1f),
                        shape = ShapeCard,
                        modifier = Modifier.padding(bottom = Spacing.md)
                    ) {
                        Row(modifier = Modifier.padding(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                            Text("Mode: $displayType", fontWeight = FontWeight.Bold, color = NeonLime, fontSize = 12.sp)
                        }
                    }

                    val currentDayIdx = (fitnessProgress.currentDay - 1).coerceAtLeast(0)
                    val currentDay = aiPlan.getOrNull(currentDayIdx) ?: aiPlan.first()
                    EnhancedTodayCardLocked(
                        workout = currentDay,
                        isLocked = !canWorkoutToday,
                        onStart = { onStartWorkout(currentDay) }
                    )

                    Spacer(Modifier.height(Spacing.lg))
                    Text("🤖 Weekly Schedule", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Spacing.sm))

                    aiPlan.forEachIndexed { index, day ->
                        val isCompleted = index < (fitnessProgress.currentDay - 1)
                        ExpandableWorkoutDay(
                            day = day, 
                            isCompleted = isCompleted, 
                            onReplace = { exIdx -> onReplaceExercise(index, exIdx) }
                        )
                    }
                }
            }
            
            if (history.isNotEmpty()) {
                Spacer(Modifier.height(Spacing.xl))
                Text("Recent Activity", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Spacing.sm))
                history.take(5).forEach { entry ->
                    HistoryItem(entry)
                }
            }
        }
        Spacer(Modifier.height(Spacing.xxxl))
    }
}

@Composable
fun EnhancedTodayCardLocked(workout: WorkoutDay, isLocked: Boolean, onStart: () -> Unit) {
    FitCard(modifier = Modifier.padding(vertical = Spacing.md)) {
        Text("TODAY'S SESSION", style = MaterialTheme.typography.labelSmall, color = if (isLocked) Color.Gray else NeonLime, fontWeight = FontWeight.ExtraBold)
        Text(workout.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
        
        Spacer(Modifier.height(Spacing.md))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            WorkoutInfoIcon(Icons.Default.Timer, "30 min")
            WorkoutInfoIcon(Icons.Default.FitnessCenter, "${workout.exercises.size} ex")
            WorkoutInfoIcon(Icons.Default.LocalFireDepartment, "250 kcal")
        }

        Spacer(Modifier.height(Spacing.lg))
        
        if (isLocked) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = ShapeButton
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Already completed today's session. Come back tomorrow!", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = ShapeButton,
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DeepCharcoal)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("START WORKOUT", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun WeekCompletedCard(
    fitnessProgress: FitnessProgressManager.FitnessProgress,
    currentStreak: Int,
    totalWorkouts: Int,
    onStartNextWeek: () -> Unit,
    onCustomizePlan: () -> Unit
) {
    FitCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(Spacing.lg), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🎉", fontSize = 64.sp)
            Text("Week ${fitnessProgress.weekNumber} Complete!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(Spacing.md))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                StatItem("Streak", "${currentStreak}d")
                StatItem("Total", "$totalWorkouts")
            }
            
            Spacer(Modifier.height(Spacing.xl))
            
            Button(
                onClick = onStartNextWeek,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = ShapeButton,
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DeepCharcoal)
            ) {
                Text("START WEEK ${fitnessProgress.weekNumber + 1}", fontWeight = FontWeight.ExtraBold)
            }
            
            Spacer(Modifier.height(Spacing.sm))
            
            TextButton(onClick = onCustomizePlan, modifier = Modifier.fillMaxWidth()) {
                Text("Customize & Regenerate Plan", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = NeonLime)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun WeeklyProgressSection(completed: Int, total: Int) {
    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg).padding(bottom = Spacing.md)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Weekly Goal", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("$completed / $total workouts completed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${((completed.toFloat() / total) * 100).toInt()}%", fontWeight = FontWeight.Bold, color = NeonLime)
        }
        Spacer(Modifier.height(Spacing.md))
        LinearProgressIndicator(
            progress = { completed.toFloat() / total.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = NeonLime,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun StreakCard(streak: Int) {
    GradientCard(modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md).fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Text("🔥", fontSize = 24.sp)
            }
            Spacer(Modifier.width(Spacing.md))
            Column {
                Text("Current Streak", color = DeepCharcoal, fontWeight = FontWeight.Bold)
                Text("$streak Days", color = DeepCharcoal, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                val msg = if (streak > 0) "Keep going! You're building consistency." else "Start your first workout today!"
                Text(msg, color = DeepCharcoal.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun WorkoutInfoIcon(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ExpandableWorkoutDay(day: WorkoutDay, isCompleted: Boolean, onReplace: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    FitCard(
        modifier = Modifier.padding(vertical = Spacing.xs).clickable { expanded = !expanded }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                if (isCompleted) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonLime, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(day.title, fontWeight = FontWeight.Bold, color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface)
            }
            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
        }
        AnimatedVisibility(visible = expanded) {
            Column {
                Spacer(Modifier.height(Spacing.sm))
                day.exercises.forEachIndexed { idx, ex ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(if (isCompleted) NeonLime.copy(alpha = 0.4f) else NeonLime))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ex.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(ex.reps, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!isCompleted) {
                            IconButton(onClick = { onReplace(idx) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Cached, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryItem(entry: WorkoutHistory) {
    val sdf = remember { java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault()) }
    val dateStr = sdf.format(java.util.Date(entry.date))

    FitCard(modifier = Modifier.padding(vertical = Spacing.xs)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonLime, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(Spacing.md))
                Column {
                    Text(entry.workoutTitle, fontWeight = FontWeight.Bold)
                    Text(dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${entry.caloriesBurned} kcal", fontWeight = FontWeight.Bold, color = NeonLime)
                Text("${entry.duration} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun WorkoutSessionContent(
    workoutDay: WorkoutDay,
    onFinish: () -> Unit,
    onCancel: () -> Unit
) {
    var currentExerciseIndex by remember { mutableIntStateOf(0) }
    val currentExercise = workoutDay.exercises.getOrNull(currentExerciseIndex)
    val progress = (currentExerciseIndex + 1).toFloat() / workoutDay.exercises.size

    BackHandler { onCancel() }

    Column(modifier = Modifier.fillMaxSize().background(DeepCharcoal).padding(Spacing.lg)) {
        // Progress Top
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancel) { Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White) }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                color = NeonLime,
                trackColor = Color.White.copy(alpha = 0.1f)
            )
            Text("${currentExerciseIndex + 1}/${workoutDay.exercises.size}", color = Color.White, modifier = Modifier.padding(start = Spacing.md), fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(Spacing.xxl))

        if (currentExercise != null) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("EXERCISE ${currentExerciseIndex + 1}", color = NeonLime, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(Spacing.md))
                Text(currentExercise.name, color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(Spacing.lg))
                Surface(color = Color.White.copy(alpha = 0.05f), shape = ShapeCard) {
                    Text(currentExercise.reps, color = Color.White, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Button(
                    onClick = {
                        if (currentExerciseIndex < workoutDay.exercises.size - 1) {
                            currentExerciseIndex++
                        } else {
                            onFinish()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = ShapeButton,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DeepCharcoal)
                ) {
                    Text("COMPLETE SET", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }

                TextButton(
                    onClick = {
                        if (currentExerciseIndex < workoutDay.exercises.size - 1) {
                            currentExerciseIndex++
                        } else {
                            onFinish()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Skip Exercise", color = Color.White.copy(alpha = 0.6f))
                }
            }
        }
        Spacer(Modifier.height(Spacing.xl))
    }
}

@Composable
fun WorkoutCompletionScreen(onReturn: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(DeepCharcoal).padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎉", fontSize = 80.sp)
        Text("Workout Complete!", color = NeonLime, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
        Text("Great job keeping the streak alive!", color = Color.White.copy(alpha = 0.7f))
        
        Spacer(Modifier.height(Spacing.xxl))
        
        FitCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                CompletionStat("Duration", "30", "min")
                CompletionStat("Calories", "250", "kcal")
            }
        }

        Spacer(Modifier.height(Spacing.xxl))

        Button(
            onClick = onReturn,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = ShapeButton,
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DeepCharcoal)
        ) {
            Text("RETURN TO HOME", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ExerciseReplacementDialog(exerciseName: String, onDismiss: () -> Unit, onReplace: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Replace Exercise", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Select an alternative for '$exerciseName':", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(Spacing.md))
                
                val alternatives = listOf("Push-ups (Bodyweight)", "Dumbbell Press (Equipment)", "Incline Push-ups", "Diamond Push-ups")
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
                        Text(alt)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun CompletionStat(label: String, value: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.width(4.dp))
            Text(unit, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(bottom = 4.dp))
        }
    }
}
