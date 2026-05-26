package com.sujay.fitness.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.sujay.fitness.data.UserPreferences
import com.sujay.fitness.ui.navigation.Route
import com.sujay.fitness.ui.onboarding.OnboardingScreen
import com.sujay.fitness.ui.theme.NeonLime

@Composable
fun HomeRoute(onNavigate: (String) -> Unit) {

  val context = LocalContext.current
  val prefs = remember { UserPreferences(context) }

  val isOnboarded by prefs.isOnboarded.collectAsState(initial = null)
  val profileMap by prefs.userProfile.collectAsState(initial = emptyMap())

  // Existing users who have "onboarded" set to true should be allowed in.
  // The setup logic in HomeScreen or sub-screens will handle missing plans.
  val isSetupComplete = remember(profileMap) {
      val onboarded = (profileMap as Map<String, String>)["onboarded"] == "true"
      onboarded
  }

  when {
    isOnboarded == null || profileMap.isEmpty() -> {
      // ⏳ LOADING STATE (Prevents Flash)
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
      ) {
        CircularProgressIndicator(color = NeonLime)
      }
    }
    !isSetupComplete -> {
      OnboardingScreen(
        onFinish = {
          // Re-triggered by status change
        }
      )
    }
    else -> {
      HomeScreen(
        onStartWorkout = { onNavigate(Route.Workouts) },
        onViewMealPlan = { onNavigate(Route.Nutrition) },
        onViewProgress = { onNavigate(Route.Progress) },
        onProfileClick = { onNavigate(Route.Profile) }
      )
    }
  }
}
