package com.sujay.fitness.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sujay.fitness.data.FirebaseSyncManager
import com.sujay.fitness.data.UserPreferences
import com.sujay.fitness.data.UserSetupManager
import com.sujay.fitness.data.AiRequestManager
import com.sujay.fitness.data.PlanRepository
import com.sujay.fitness.ui.components.*
import com.sujay.fitness.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { UserPreferences(context) }
    val planRepository = remember { PlanRepository(prefs) }
    val syncManager = remember { FirebaseSyncManager(prefs) }
    val setupManager = remember { UserSetupManager(prefs, planRepository, syncManager) }
    val scope = rememberCoroutineScope()

    var step by remember { mutableStateOf(0) }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("Lose Fat") }
    var activity by remember { mutableStateOf("Beginner") }
    var days by remember { mutableStateOf("3") }
    var minutes by remember { mutableStateOf("30") }
    var dietType by remember { mutableStateOf("Non-Veg") }
    var equipment by remember { mutableStateOf("Full Gym") }

    val isSetupLoading by remember { derivedStateOf { step == 6 } }

    if (isSetupLoading) {
        InitialSetupLoadingScreen(
            setupManager = setupManager,
            onSuccess = onFinish,
            onRetry = { step = 0 }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                "Setup Your Fitness Plan",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(Spacing.lg))

            when (step) {
                0 -> {
                    Text("Vital Stats", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Spacing.md))
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = it },
                        label = { Text("Height (cm)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(Spacing.md))
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Weight (kg)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                1 -> {
                    Text("Your Goal", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Spacing.md))
                    listOf("Lose Fat", "Build Muscle", "Maintain").forEach {
                        FitChip(
                            label = it,
                            selected = goal == it,
                            onClick = { goal = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(Spacing.sm))
                    }
                }

                2 -> {
                    Text("Activity Level", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Spacing.md))
                    listOf("Beginner", "Intermediate", "Advanced").forEach {
                        FitChip(
                            label = it,
                            selected = activity == it,
                            onClick = { activity = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(Spacing.sm))
                    }
                }

                3 -> {
                    Text("Frequency", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Spacing.md))
                    OutlinedTextField(
                        value = days,
                        onValueChange = { days = it },
                        label = { Text("Workout days/week") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(Spacing.md))
                    OutlinedTextField(
                        value = minutes,
                        onValueChange = { minutes = it },
                        label = { Text("Minutes per session") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                4 -> {
                    Text("Dietary Preference", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Spacing.md))
                    listOf("Non-Veg", "Vegetarian", "Vegan", "Jain").forEach {
                        FitChip(
                            label = it,
                            selected = dietType == it,
                            onClick = { dietType = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(Spacing.sm))
                    }
                }
                
                5 -> {
                    Text("Equipment", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Spacing.md))
                    listOf("Full Gym", "Home (Dumbbells)", "Bodyweight Only").forEach {
                        FitChip(
                            label = it,
                            selected = equipment == it,
                            onClick = { equipment = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(Spacing.sm))
                    }
                }
            }
        }

        PrimaryButton(
            text = if (step == 5) "Generate My Plans" else "Next",
            onClick = {
                if (step < 5) {
                    step++
                } else {
                    step++ // Move to step 6 (Loading Screen)
                    scope.launch {
                        setupManager.startSetup(
                            height, weight, goal, activity, days, minutes, dietType, equipment
                        )
                    }
                }
            }
        )
    }
}
