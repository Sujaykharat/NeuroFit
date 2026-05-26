package com.sujay.fitness.ui.progress

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sujay.fitness.data.*
import com.sujay.fitness.network.AiProgressAnalysisService
import com.sujay.fitness.ui.components.*
import com.sujay.fitness.ui.theme.*
import com.sujay.fitness.utils.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProgressScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { UserPreferences(context) }
    val workoutProgressManager = remember { WorkoutProgressManager(context) }
    val workoutHistoryManager = remember { WorkoutHistoryManager(context) }
    val weightTrackerManager = remember { WeightTrackerManager(context, prefs) }
    val achievementManager = remember { AchievementManager(prefs) }
    val historyManager = remember { AnalysisHistoryManager(prefs) }
    val aiAnalysisService = remember { AiProgressAnalysisService() }

    val profile by prefs.userProfile.collectAsState(initial = emptyMap())
    val workoutProgress by workoutProgressManager.progress.collectAsState(initial = null)
    val workoutHistory by workoutHistoryManager.history.collectAsState(initial = emptyList())
    val weightHistory by weightTrackerManager.weightHistory.collectAsState(initial = emptyList())
    val achievements by achievementManager.achievements.collectAsState(initial = emptyList())
    val analysisHistory by historyManager.history.collectAsState(initial = emptyList())

    val nutritionHistory = remember(profile) {
        val jsonStr = profile["nutrition_history"] ?: "[]"
        try { Json.decodeFromString<List<NutritionHistory>>(jsonStr) } catch (e: Exception) { emptyList() }
    }

    var showWeightDialog by remember { mutableStateOf(false) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var selectedAnalysis by remember { mutableStateOf<AnalysisEntry?>(null) }

    // Auto-check achievements
    LaunchedEffect(workoutHistory, nutritionHistory, weightHistory, workoutProgress) {
        if (workoutProgress != null) {
            achievementManager.checkAndUnlock(
                workoutHistory,
                nutritionHistory,
                weightHistory,
                workoutProgress!!.currentStreak
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = Spacing.xxxl)
    ) {
        item {
            Text(
                "Progress",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(Spacing.lg)
            )
        }

        // 1. Monthly Summary Card
        item {
            MonthlySummaryCard(
                workouts = workoutHistory.size,
                caloriesBurned = workoutHistory.sumOf { it.caloriesBurned },
                avgNutritionScore = if (nutritionHistory.isEmpty()) 0 else nutritionHistory.sumOf { it.score } / nutritionHistory.size,
                currentStreak = workoutProgress?.currentStreak ?: 0
            )
        }

        // 2. Trend Comparison Section (NEW)
        item {
            SectionHeader("Trends", modifier = Modifier.padding(Spacing.lg))
            if (analysisHistory.isNotEmpty()) {
                val latest = analysisHistory.first()
                val previous = analysisHistory.getOrNull(1)
                
                TrendComparisonSection(
                    currentWeight = weightHistory.lastOrNull()?.weight?.toDouble() ?: 0.0,
                    prevWeight = weightHistory.getOrNull(weightHistory.size - 2)?.weight?.toDouble(),
                    currentWorkouts = workoutHistory.size,
                    prevWorkouts = null, // Could be calculated if needed
                    currentNutrition = latest.score,
                    prevNutrition = previous?.score
                )
            } else {
                EmptyStateCard(
                    title = "No trends yet",
                    subtitle = "Generate your first AI analysis to see progress trends."
                )
            }
        }

        // 3. Weight Tracking (RESTORED)
        item {
            SectionHeader("Weight Log", modifier = Modifier.padding(Spacing.lg))
            WeightTrendCard(
                weightHistory = weightHistory,
                onAddWeight = { showWeightDialog = true }
            )
        }

        // 6. AI Progress Analysis (REFACTORED)
        item {
            SectionHeader("AI Insight", modifier = Modifier.padding(Spacing.lg))
            AiAnalysisSection(
                isAnalyzing = isAnalyzing,
                latestInsight = analysisHistory.firstOrNull(),
                canAnalyze = workoutHistory.size >= 1 && weightHistory.isNotEmpty(),
                onAnalyze = {
                    scope.launch {
                        isAnalyzing = true
                        val currentWeight = weightHistory.lastOrNull()?.weight ?: 0.0
                        val startWeight = weightHistory.firstOrNull()?.weight ?: currentWeight
                        val streak = workoutProgress?.currentStreak ?: 0
                        val avgNutrition = if (nutritionHistory.isEmpty()) 0 else nutritionHistory.sumOf { it.score } / nutritionHistory.size

                        val prompt = """
                            You are a fitness coach. Analyze this data and respond in concise JSON.
                            Respond ONLY JSON. Max 5 insights, max 150 words total.
                            
                            Data:
                            - Weight: ${startWeight}kg -> ${currentWeight}kg
                            - Workouts: ${workoutHistory.size} completed
                            - Streak: $streak days
                            - Avg Nutrition: $avgNutrition%
                            
                            JSON Schema:
                            {
                              "score": Int (0-100, judge based on consistency, weight trend, streak),
                              "summary": "Concise overview",
                              "wins": ["bullet 1", "bullet 2"],
                              "improvement": "Biggest issue",
                              "focus": "Main focus for next week"
                            }
                            
                            Prioritize biggest win and biggest issue.
                        """.trimIndent()
                        
                        val result = aiAnalysisService.analyzeProgressStructured(prompt)
                        if (result != null) {
                            historyManager.addInsight(result)
                        }
                        isAnalyzing = false
                    }
                }
            )
        }

        // 7. Recent Insights History (NEW)
        if (analysisHistory.size > 1) {
            item {
                SectionHeader("Recent Insights", modifier = Modifier.padding(Spacing.lg))
                RecentInsightsList(analysisHistory.drop(1))
            }
        }

        // 7. Progress Overview
        item {
            ProgressOverviewCard(
                weightHistory = weightHistory,
                workoutHistory = workoutHistory,
                nutritionHistory = nutritionHistory
            )
        }
    }

    if (showWeightDialog) {
        AddWeightDialog(
            onDismiss = { showWeightDialog = false },
            onSave = { weight ->
                scope.launch {
                    weightTrackerManager.addWeightEntry(weight)
                    showWeightDialog = false
                }
            }
        )
    }

    if (selectedAnalysis != null) {
        val date = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date(selectedAnalysis!!.date))
        AlertDialog(
            onDismissRequest = { selectedAnalysis = null },
            title = { Text("Progress Insights - $date", fontWeight = FontWeight.Bold) },
            text = {
                Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    FormattedAiReport(selectedAnalysis!!.result)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedAnalysis = null }) {
                    Text("Close", color = NeonLime)
                }
            }
        )
    }
}

@Composable
fun AchievementSection(achievements: List<Achievement>) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = Spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        items(achievements) { achievement ->
            AchievementCard(achievement)
        }
    }
}

@Composable
fun AchievementCard(achievement: Achievement) {
    val isUnlocked = achievement.unlockedAt != null
    FitCard(
        modifier = Modifier.width(160.dp),
        containerColor = if (isUnlocked) NeonLime.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) NeonLime else Color.Gray.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Text(achievement.icon, fontSize = 24.sp)
            }
            Spacer(Modifier.height(Spacing.sm))
            Text(
                achievement.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                achievement.description,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            if (isUnlocked) {
                val date = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date(achievement.unlockedAt!!))
                Text(
                    "Unlocked $date",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonLime,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            } else {
                Text(
                    "Locked",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun AiAnalysisSection(
    isAnalyzing: Boolean,
    latestInsight: ProgressInsight?,
    canAnalyze: Boolean,
    onAnalyze: () -> Unit
) {
    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        if (!canAnalyze) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Lock, null, tint = Color.Gray)
                Text("Need more data", fontWeight = FontWeight.Bold)
                Text("Log workouts and weight to unlock.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        } else if (isAnalyzing) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                CircularProgressIndicator(color = NeonLime)
                Text("Analyzing...")
            }
        } else if (latestInsight == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.AutoAwesome, null, tint = NeonLime)
                Text("No previous insights", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(Spacing.md))
                Button(onClick = onAnalyze) { Text("Generate First Analysis") }
            }
        } else {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                        CircularProgressIndicator(
                            progress = { latestInsight.score / 100f },
                            modifier = Modifier.fillMaxSize(),
                            color = NeonLime,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text("${latestInsight.score}", fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(Spacing.md))
                    Column {
                        Text("Progress Score", style = MaterialTheme.typography.labelSmall)
                        Text(latestInsight.summary, fontWeight = FontWeight.Bold, maxLines = 2)
                    }
                }
                
                Spacer(Modifier.height(Spacing.lg))
                
                latestInsight.wins.take(3).forEach { win ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                        Icon(Icons.Default.CheckCircle, null, tint = NeonLime, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(win, style = MaterialTheme.typography.bodySmall)
                    }
                }
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    Icon(Icons.Default.Warning, null, tint = FitnessWarning, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(latestInsight.improvement, style = MaterialTheme.typography.bodySmall)
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    Icon(Icons.Default.AdsClick, null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(latestInsight.focus, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
                
                Spacer(Modifier.height(Spacing.md))
                
                Button(onClick = onAnalyze, modifier = Modifier.fillMaxWidth()) {
                    Text("Refresh Insights")
                }
            }
        }
    }
}

@Composable
fun RecentInsightsList(insights: List<ProgressInsight>) {
    Column(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        insights.forEach { insight ->
            var expanded by remember { mutableStateOf(false) }
            val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(insight.date))
            
            FitCard(
                modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth(),
                onClick = { expanded = !expanded }
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(dateStr, style = MaterialTheme.typography.labelSmall)
                            Text(insight.summary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Text("Score: ${insight.score}", color = NeonLime, fontWeight = FontWeight.ExtraBold)
                    }
                    
                    AnimatedVisibility(visible = expanded) {
                        Column(modifier = Modifier.padding(top = Spacing.md)) {
                            insight.wins.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                            Text("Improvement: ${insight.improvement}", style = MaterialTheme.typography.bodySmall, color = FitnessWarning)
                            Text("Focus: ${insight.focus}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(title: String, subtitle: String) {
    FitCard(modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun MonthlySummaryCard(workouts: Int, caloriesBurned: Int, avgNutritionScore: Int, currentStreak: Int) {
    val monthName = SimpleDateFormat("MMMM", Locale.getDefault()).format(Date())
    
    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        Text("$monthName Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Spacing.md))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SummaryStat("🏋 Workouts", workouts.toString())
            SummaryStat("🔥 Calories", caloriesBurned.toString())
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SummaryStat("🍽 Avg Score", "$avgNutritionScore%")
            SummaryStat("⚡ Streak", "$currentStreak Days")
        }
    }
}

@Composable
fun SummaryStat(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = NeonLime)
    }
}

@Composable
fun WeightTrendCard(weightHistory: List<WeightEntry>, onAddWeight: () -> Unit) {
    val currentWeight = weightHistory.lastOrNull()?.weight ?: 0.0
    val startWeight = weightHistory.firstOrNull()?.weight ?: currentWeight
    val weightChange = currentWeight - startWeight
    
    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Current Weight", style = MaterialTheme.typography.labelSmall)
                Text("${String.format("%.1f", currentWeight)} kg", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Monthly Change", style = MaterialTheme.typography.labelSmall)
                Text(
                    text = "${if (weightChange >= 0) "+" else ""}${String.format("%.1f", weightChange)} kg",
                    color = if (weightChange <= 0) NeonLime else Color.Red,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(Modifier.height(Spacing.lg))
        
        WeightChart(weightHistory = weightHistory)
        
        Spacer(Modifier.height(Spacing.lg))
        
        Button(
            onClick = onAddWeight,
            modifier = Modifier.fillMaxWidth(),
            shape = ShapeButton,
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DeepCharcoal)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("LOG WEIGHT", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun WeightChart(weightHistory: List<WeightEntry>) {
    val weights = weightHistory.takeLast(30).map { it.weight.toFloat() }
    
    if (weights.size < 2) {
        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
            Text("Log more weight entries to see trend", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val maxWeight = weights.maxOrNull() ?: 100f
    val minWeight = weights.minOrNull() ?: 0f
    val range = (maxWeight - minWeight).coerceAtLeast(1f)

    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        val width = size.width
        val height = size.height
        val stepX = width / (weights.size - 1)
        
        val points = weights.mapIndexed { index, weight ->
            val x = index * stepX
            val y = height - ((weight - minWeight) / range) * height
            Offset(x, y)
        }
        
        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
            }
        }
        
        drawPath(
            path = path,
            color = NeonLime,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        
        // Fill area under path
        val fillPath = Path().apply {
            addPath(path)
            lineTo(points.last().x, height)
            lineTo(points.first().x, height)
            close()
        }
        
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(NeonLime.copy(alpha = 0.3f), Color.Transparent)
            )
        )
    }
}

@Composable
fun WorkoutCalendarCard(workoutHistory: List<WorkoutHistory>) {
    val calendar = Calendar.getInstance()
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val currentMonth = calendar.get(Calendar.MONTH)
    val currentYear = calendar.get(Calendar.YEAR)
    
    val workoutDays = workoutHistory.filter { 
        val c = Calendar.getInstance().apply { timeInMillis = it.date }
        c.get(Calendar.MONTH) == currentMonth && c.get(Calendar.YEAR) == currentYear
    }.map { 
        Calendar.getInstance().apply { timeInMillis = it.date }.get(Calendar.DAY_OF_MONTH) 
    }.toSet()

    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val monthYear = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
            Text(monthYear, fontWeight = FontWeight.Bold)
            Text("${workoutDays.size} Days Active", color = NeonLime, style = MaterialTheme.typography.labelMedium)
        }
        
        Spacer(Modifier.height(Spacing.md))
        
        val columns = 7
        val rows = (daysInMonth + columns - 1) / columns
        
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (col in 0 until columns) {
                        val day = row * columns + col + 1
                        if (day <= daysInMonth) {
                            val isActive = workoutDays.contains(day)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(if (isActive) NeonLime else MaterialTheme.colorScheme.surfaceVariant)
                                    .border(
                                        width = 1.dp,
                                        color = if (isActive) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isActive) DeepCharcoal else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StreakCardDetailed(currentStreak: Int, longestStreak: Int) {
    GradientCard(modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md).fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Text("🔥", fontSize = 28.sp)
            }
            Spacer(Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text("Current Streak", color = DeepCharcoal, fontWeight = FontWeight.Bold)
                Text("$currentStreak Days", color = DeepCharcoal, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Best", color = DeepCharcoal.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                Text("$longestStreak", color = DeepCharcoal, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun ProgressOverviewCard(
    weightHistory: List<WeightEntry>,
    workoutHistory: List<WorkoutHistory>,
    nutritionHistory: List<NutritionHistory>
) {
    val calendar = Calendar.getInstance()
    val currentMonth = calendar.get(Calendar.MONTH)
    val currentYear = calendar.get(Calendar.YEAR)

    val monthlyWorkouts = workoutHistory.count {
        val c = Calendar.getInstance().apply { timeInMillis = it.date }
        c.get(Calendar.MONTH) == currentMonth && c.get(Calendar.YEAR) == currentYear
    }
    val workoutProgressValue = (monthlyWorkouts.toFloat() / 20).coerceIn(0f, 1f)

    val daysPassed = calendar.get(Calendar.DAY_OF_MONTH)
    val goodNutritionDays = nutritionHistory.count {
        val c = Calendar.getInstance().apply { timeInMillis = it.date }
        c.get(Calendar.MONTH) == currentMonth && c.get(Calendar.YEAR) == currentYear && it.score >= 80
    }
    val nutritionProgressValue = (goodNutritionDays.toFloat() / daysPassed).coerceIn(0f, 1f)

    val overallProgress = ((workoutProgressValue + nutritionProgressValue) / 2).coerceIn(0f, 1f)

    FitCard(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        Text("Overall Adherence", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(Spacing.md))
        
        OverviewItem("Workouts (Goal: 20)", workoutProgressValue, NeonLime)
        OverviewItem("Nutrition (Score > 80)", nutritionProgressValue, ElectricBlue)
        OverviewItem("Monthly Goal", overallProgress, FitnessWarning)
    }
}

@Composable
fun OverviewItem(label: String, progressValue: Float, color: Color) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("${(progressValue * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progressValue },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun AddWeightDialog(onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var weightText by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Weight", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Enter your current weight in kg:", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(Spacing.md))
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. 70.5") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { weightText.toDoubleOrNull()?.let { onSave(it) } },
                enabled = weightText.toDoubleOrNull() != null,
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DeepCharcoal)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun FormattedAiReport(text: String) {
    // Split by markdown headers or dividers
    val sections = text.split(Regex("(?=##)|(?=---)")).filter { it.isNotBlank() }

    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        sections.forEach { section ->
            val cleanSection = section.replace("---", "").trim()
            if (cleanSection.isEmpty()) return@forEach

            val lines = cleanSection.lines()
            val title = if (lines.first().startsWith("##")) {
                lines.first().replace("##", "").replace("*", "").trim()
            } else null
            
            val bodyLines = if (title != null) lines.drop(1) else lines

            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = NeonLime,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            bodyLines.forEach { line ->
                val cleanedLine = line.trim().replace("**", "")
                if (cleanedLine.isEmpty()) return@forEach

                if (cleanedLine.startsWith("-") || cleanedLine.startsWith("*")) {
                    Row(modifier = Modifier.padding(start = 8.dp, top = 2.dp, bottom = 2.dp)) {
                        Text("•", modifier = Modifier.padding(end = 8.dp), color = NeonLime, fontWeight = FontWeight.Bold)
                        Text(
                            text = cleanedLine.substring(1).trim(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else {
                    Text(
                        text = cleanedLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
            
            if (section != sections.last()) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}
