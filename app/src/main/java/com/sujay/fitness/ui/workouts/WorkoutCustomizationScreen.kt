package com.sujay.fitness.ui.workouts

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sujay.fitness.data.UserPreferences
import com.sujay.fitness.data.WorkoutProgressManager
import com.sujay.fitness.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkoutCustomizationScreen(onBack: () -> Unit, onGenerated: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { UserPreferences(context) }
    val progressManager = remember { WorkoutProgressManager(context) }
    val scope = rememberCoroutineScope()
    
    val profile by prefs.userProfile.collectAsState(initial = emptyMap())

    var goal by remember { mutableStateOf("Build Muscle") }
    var type by remember { mutableStateOf("Gym") }
    var days by remember { mutableStateOf("3") }
    var minutes by remember { mutableStateOf("45") }
    var selectedEquipment by remember { mutableStateOf(setOf<String>()) }

    val allEquipment = listOf("Dumbbells", "Resistance Bands", "Pull-up Bar", "Bench", "Barbell", "Full Gym")

    LaunchedEffect(profile) {
        if (profile.isNotEmpty()) {
            goal = profile["goal"] ?: "Build Muscle"
            type = profile["workout_type"] ?: "Gym"
            days = profile["days"] ?: "3"
            minutes = profile["minutes"] ?: "45"
            selectedEquipment = profile["equipment"]?.split(",")?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Customize Plan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.Close, null) }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.lg)
        ) {
            Text("Core Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(Spacing.md))
            
            SelectionRow("Goal", goal, listOf("Build Muscle", "Lose Fat", "Maintain")) { goal = it }
            SelectionRow("Type", type, listOf("Gym", "Home", "Hybrid")) { type = it }
            SelectionRow("Days/Week", days, listOf("2", "3", "4", "5", "6")) { days = it }
            SelectionRow("Duration (min)", minutes, listOf("20", "30", "45", "60")) { minutes = it }

            Spacer(Modifier.height(Spacing.xl))
            Text("Equipment Available", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(Spacing.sm))
            
            FlowRow(modifier = Modifier.fillMaxWidth()) {
                allEquipment.forEach { eq ->
                    FilterChip(
                        selected = selectedEquipment.contains(eq),
                        onClick = {
                            selectedEquipment = if (selectedEquipment.contains(eq)) selectedEquipment - eq else selectedEquipment + eq
                        },
                        label = { Text(eq) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
            
            if (selectedEquipment.isEmpty()) {
                Text("Bodyweight Only mode active", color = NeonLime, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
            }

            Spacer(Modifier.height(Spacing.xxl))
            
            Button(
                onClick = {
                    scope.launch {
                        val eqString = if (selectedEquipment.isEmpty()) "Bodyweight Only" else selectedEquipment.joinToString(",")
                        prefs.saveCustomization(goal, days, minutes, type, eqString)
                        progressManager.resetWeeklyProgress()
                        prefs.clearWorkoutPlan()
                        onGenerated()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = ShapeButton,
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DeepCharcoal)
            ) {
                Text("SAVE & GENERATE NEW PLAN", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelectionRow(label: String, selected: String, options: List<String>, onSelected: (String) -> Unit) {
    Column(modifier = Modifier.padding(vertical = Spacing.xs)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(modifier = Modifier.fillMaxWidth()) {
            options.forEach { opt ->
                val isSelected = opt == selected
                Surface(
                    modifier = Modifier
                        .padding(end = 8.dp, top = 8.dp)
                        .clickable { onSelected(opt) },
                    color = if (isSelected) NeonLime else MaterialTheme.colorScheme.surfaceVariant,
                    shape = CircleShape
                ) {
                    Text(
                        opt,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = if (isSelected) DeepCharcoal else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
