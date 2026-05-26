package com.sujay.fitness.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sujay.fitness.data.UserSetupManager
import com.sujay.fitness.ui.theme.*

@Composable
fun InitialSetupLoadingScreen(
    setupManager: UserSetupManager,
    onSuccess: () -> Unit,
    onRetry: () -> Unit
) {
    val state by setupManager.setupState.collectAsState()

    LaunchedEffect(state) {
        if (state is UserSetupManager.SetupState.Success) {
            onSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (state) {
            is UserSetupManager.SetupState.Error -> {
                Icon(
                    Icons.Default.Error,
                    contentDescription = null,
                    tint = Color.Red,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(Spacing.lg))
                Text(
                    "Oops! Setup Failed",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    (state as UserSetupManager.SetupState.Error).message,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Spacing.xl))
                Button(
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = ShapeButton,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black)
                ) {
                    Text("RETRY SETUP", fontWeight = FontWeight.ExtraBold)
                }
            }
            else -> {
                CircularProgressIndicator(
                    color = NeonLime,
                    modifier = Modifier.size(64.dp),
                    strokeWidth = 6.dp
                )
                Spacer(Modifier.height(Spacing.xl))
                Text(
                    "Creating Your Personalized Fitness Plan...",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(Spacing.xxl))
                
                SetupStep("Saving Profile", state !is UserSetupManager.SetupState.SavingProfile && state !is UserSetupManager.SetupState.Idle)
                SetupStep("Generating Workout Plan", state is UserSetupManager.SetupState.GeneratingNutrition || state is UserSetupManager.SetupState.Finalizing || state is UserSetupManager.SetupState.Success)
                SetupStep("Generating Nutrition Plan", state is UserSetupManager.SetupState.Finalizing || state is UserSetupManager.SetupState.Success)
                SetupStep("Finalizing Setup", state is UserSetupManager.SetupState.Success)
            }
        }
    }
}

@Composable
fun SetupStep(label: String, isCompleted: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (isCompleted) Icons.Default.CheckCircle else Icons.Default.CheckCircle,
            contentDescription = null,
            tint = if (isCompleted) NeonLime else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(Spacing.md))
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
