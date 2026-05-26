package com.sujay.fitness.ui.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sujay.fitness.data.UserPreferences
import com.sujay.fitness.ui.components.*
import com.sujay.fitness.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NutritionCustomizationScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()
    val profile by prefs.userProfile.collectAsState(initial = emptyMap())

    var dietType by remember { mutableStateOf("Non-Veg") }
    var mealCount by remember { mutableStateOf("4") }
    var budget by remember { mutableStateOf("Medium") }
    var goal by remember { mutableStateOf("Maintain") }

    LaunchedEffect(profile) {
        if (profile.isNotEmpty()) {
            dietType = profile["diet_type"] ?: "Non-Veg"
            mealCount = profile["meal_count"] ?: "4"
            budget = profile["budget"] ?: "Medium"
            goal = profile["goal"] ?: "Maintain"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customize Nutrition", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.lg)
        ) {
            Text("Dietary Preference", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(Spacing.sm))
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                listOf("Non-Veg", "Vegetarian", "Vegan", "Jain").forEach { type ->
                    FilterChip(
                        selected = dietType == type,
                        onClick = { dietType = type },
                        label = { Text(type) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonLime,
                            selectedLabelColor = DeepCharcoal
                        )
                    )
                }
            }

            Spacer(Modifier.height(Spacing.xl))

            Text("Daily Meals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(Spacing.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                listOf("3", "4", "5").forEach { count ->
                    FilterChip(
                        selected = mealCount == count,
                        onClick = { mealCount = count },
                        label = { Text("$count Meals") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonLime,
                            selectedLabelColor = DeepCharcoal
                        )
                    )
                }
            }

            Spacer(Modifier.height(Spacing.xl))

            Text("Budget Range", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(Spacing.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                listOf("Low", "Medium", "High").forEach { b ->
                    FilterChip(
                        selected = budget == b,
                        onClick = { budget = b },
                        label = { Text(b) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonLime,
                            selectedLabelColor = DeepCharcoal
                        )
                    )
                }
            }

            Spacer(Modifier.height(Spacing.xl))

            Text("Primary Goal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(Spacing.sm))
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                listOf("Lose Fat", "Build Muscle", "Maintain").forEach { g ->
                    FilterChip(
                        selected = goal == g,
                        onClick = { goal = g },
                        label = { Text(g) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonLime,
                            selectedLabelColor = DeepCharcoal
                        )
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(Spacing.xxl))

            Button(
                onClick = {
                    scope.launch {
                        prefs.saveNutritionPrefs(dietType, mealCount, budget)
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = ShapeButton,
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DeepCharcoal)
            ) {
                Text("SAVE PREFERENCES", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
