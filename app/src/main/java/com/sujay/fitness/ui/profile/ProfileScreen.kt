package com.sujay.fitness.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.sujay.fitness.data.*
import com.sujay.fitness.ui.components.*
import com.sujay.fitness.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(onBack: () -> Unit, onLogout: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { UserPreferences(context) }
    val syncManager = remember { FirebaseSyncManager(prefs) }
    val planRepo = remember { PlanRepository(prefs) }
    val authVm: com.sujay.fitness.ui.auth.AuthViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val profile by prefs.userProfile.collectAsState(initial = emptyMap())

    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var activity by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("") }
    
    var syncStatus by remember { mutableStateOf("Ready") }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    LaunchedEffect(profile) {
        if (profile.isNotEmpty()) {
            weight = profile["weight"] ?: ""
            height = profile["height"] ?: ""
            goal = profile["goal"] ?: ""
            activity = profile["activity"] ?: ""
            days = profile["days"] ?: ""
            minutes = profile["minutes"] ?: ""
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            syncStatus = "Syncing..."
                            val result = syncManager.syncNow()
                            syncStatus = result.getOrNull() ?: "Sync Failed"
                        }
                    }) {
                        Icon(Icons.Default.Sync, contentDescription = "Sync")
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
            // 🔹 USER INFO
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(NeonLime)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (profile["displayName"]?.take(1) ?: "U").uppercase(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepCharcoal
                )
            }
            
            Text(
                text = profile["displayName"] ?: "User",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = Spacing.sm)
            )
            
            Text(
                text = profile["email"] ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(Spacing.xl))

            // 🔹 SYNC STATUS
            Surface(
                color = if (syncStatus.contains("Failed")) MaterialTheme.colorScheme.errorContainer else NeonLime.copy(alpha = 0.1f),
                shape = ShapeCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (syncStatus == "Already in sync") Icons.Default.CloudDone else Icons.Default.CloudQueue,
                        contentDescription = null,
                        tint = if (syncStatus.contains("Failed")) MaterialTheme.colorScheme.error else NeonLime
                    )
                    Spacer(Modifier.width(Spacing.md))
                    Text(syncStatus, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(Spacing.xl))

            // 🔹 STATS SUMMARY
            SectionHeader("Stats Summary")
            FitCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatBox("Streak", "${profile["current_streak"] ?: 0}d")
                    StatBox("Workouts", profile["total_workouts"] ?: "0")
                    StatBox("Day", "${profile["nutrition_day"] ?: 1}/7")
                }
            }

            Spacer(Modifier.height(Spacing.xl))

            // 🔹 EDIT FIELDS
            SectionHeader("Edit Profile")
            
            ProfileField("Weight (kg)", weight, onValueChange = { weight = it }, KeyboardType.Number)
            ProfileField("Height (cm)", height, onValueChange = { height = it }, KeyboardType.Number)
            
            Text("Goal", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = Spacing.md))
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                listOf("Lose Fat", "Build Muscle", "Maintain").forEach { g ->
                    FilterChip(
                        selected = goal == g,
                        onClick = { goal = g },
                        label = { Text(g) }
                    )
                }
            }

            Text("Activity Level", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = Spacing.md))
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                listOf("Low", "Medium", "High").forEach { a ->
                    FilterChip(
                        selected = activity == a,
                        onClick = { activity = a },
                        label = { Text(a) }
                    )
                }
            }

            ProfileField("Workout Days / Week", days, onValueChange = { days = it }, KeyboardType.Number)
            ProfileField("Workout Duration (min)", minutes, onValueChange = { minutes = it }, KeyboardType.Number)

            Spacer(Modifier.height(Spacing.xl))

            Button(
                onClick = {
                    scope.launch {
                        prefs.saveProfile(
                            height = height,
                            weight = weight,
                            goal = goal,
                            activity = activity,
                            days = days,
                            minutes = minutes
                        )
                        prefs.markUpdated()
                        syncStatus = "Saving Local..."
                        syncManager.pushLocalToCloud()
                        syncStatus = "Cloud Synced"
                        snackbarHostState.showSnackbar("Profile updated successfully ✅")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = ShapeButton,
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DeepCharcoal)
            ) {
                Text("SAVE CHANGES", fontWeight = FontWeight.ExtraBold)
            }

            Spacer(Modifier.height(Spacing.xl))

            SectionHeader("Account Management")
            
            // 🔹 REFRESH PLANS
            FitCard(onClick = {
                scope.launch {
                    syncStatus = "Refreshing..."
                    planRepo.refreshMyPlans()
                    syncManager.pushLocalToCloud()
                    syncStatus = "Plans Refreshed"
                    snackbarHostState.showSnackbar("Plans updated locally ✅")
                }
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Refresh, null, tint = NeonLime)
                    Spacer(Modifier.width(Spacing.md))
                    Column {
                        Text("Refresh My Plans", fontWeight = FontWeight.Bold)
                        Text("Regenerate workout and meal plans", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(Spacing.md))

            // 🔹 RESET DATA
            FitCard(onClick = { showResetDialog = true }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep, 
                        contentDescription = null, 
                        tint = FitnessWarning
                    )
                    Spacer(Modifier.width(Spacing.md))
                    Column {
                        Text("Reset Saved Data", fontWeight = FontWeight.Bold)
                        Text("Clear progress and plans (keep account)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(Spacing.md))

            // 🔹 DELETE ACCOUNT
            FitCard(onClick = { showDeleteDialog = true }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PersonRemove, 
                        contentDescription = null, 
                        tint = Color.Red
                    )
                    Spacer(Modifier.width(Spacing.md))
                    Column {
                        Text("Delete Account", fontWeight = FontWeight.Bold, color = Color.Red)
                        Text("Erase all data and account permanently", style = MaterialTheme.typography.bodySmall, color = Color.Red.copy(alpha = 0.7f))
                    }
                }
            }

            Spacer(Modifier.height(Spacing.xl))

            // 🔹 LOGOUT
            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = ShapeButton,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(Spacing.sm))
                Text("LOGOUT")
            }

            Spacer(Modifier.height(Spacing.xxxl))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Saved Data?") },
            text = { Text("This will clear all your progress, achievements, and weight history. Your account will remain active.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        prefs.resetAppData()
                        syncManager.resetCloudData()
                        showResetDialog = false
                        snackbarHostState.showSnackbar("All data reset successfully ✅")
                    }
                }) {
                    Text("Reset", color = FitnessWarning)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account?") },
            text = { Text("This action cannot be undone. All your data and your account will be permanently deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        syncStatus = "Deleting data..."
                        syncManager.deleteUserData()
                        prefs.clearAll()
                        
                        val user = FirebaseAuth.getInstance().currentUser
                        user?.delete()?.addOnCompleteListener {
                            authVm.signOut()
                            onLogout()
                        }
                    }
                }) {
                    Text("Delete Permanently", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout?") },
            text = { Text("Are you sure you want to sign out?") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        prefs.clearAll()
                        authVm.signOut()
                        onLogout()
                    }
                }) {
                    Text("Logout", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun StatBox(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.ExtraBold, color = NeonLime, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ProfileField(label: String, value: String, onValueChange: (String) -> Unit, keyboardType: KeyboardType) {
    Column(modifier = Modifier.padding(vertical = Spacing.xs)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true
        )
    }
}
