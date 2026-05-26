package com.sujay.fitness.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.sujay.fitness.profile.UserProfileRepository
import com.sujay.fitness.ui.auth.AuthRoute
import com.sujay.fitness.ui.auth.AuthViewModel
import com.sujay.fitness.ui.components.SujayBottomBar
import com.sujay.fitness.ui.navigation.BottomDest
import com.sujay.fitness.ui.navigation.Route
import com.sujay.fitness.ui.navigation.toBottomDestOrNull
import com.sujay.fitness.ui.theme.NeonLime

// ROUTES
import com.sujay.fitness.ui.home.HomeRoute
import com.sujay.fitness.ui.workouts.WorkoutsRoute
import com.sujay.fitness.ui.nutrition.NutritionRoute
import com.sujay.fitness.ui.progress.ProgressRoute
import com.sujay.fitness.ui.profile.ProfileScreen

import javax.inject.Inject
import kotlinx.coroutines.launch

private fun getRouteIndex(route: String?): Int {
    return when (route) {
        Route.Home -> 0
        Route.Workouts -> 1
        Route.Nutrition -> 2
        Route.Progress -> 3
        Route.Profile -> 4
        else -> 0
    }
}

@Composable
fun AppRoot(
  navController: NavHostController = rememberNavController(),
) {
  val authVm: AuthViewModel = hiltViewModel()
  val authState by authVm.authState.collectAsState()
  val context = androidx.compose.ui.platform.LocalContext.current
  val scope = rememberCoroutineScope()

  val profileBootstrapVm: ProfileBootstrapViewModel = hiltViewModel()

  LaunchedEffect(authState) {
    val s = authState
    if (s is com.sujay.fitness.auth.AuthState.SignedIn) {
      profileBootstrapVm.ensureProfile(
        s.user.uid,
        s.user.email,
        s.user.displayName
      )
      
      // Phase 2: Cloud Sync
      val prefs = com.sujay.fitness.data.UserPreferences(context)
      val syncManager = com.sujay.fitness.data.FirebaseSyncManager(prefs)
      
      scope.launch {
          syncManager.syncNow()
          // After sync, if it was a new user with no cloud data, ensure basic info is at least local
          prefs.saveBasicInfo(s.user.displayName ?: "Athlete", s.user.email ?: "")
      }

      // ✅ Redirect to Home if currently on Auth
      if (navController.currentBackStackEntry != null && navController.currentDestination?.route == Route.Auth) {
        navController.navigate(Route.Home) {
          popUpTo(Route.Auth) { inclusive = true }
        }
      }
    } else if (s is com.sujay.fitness.auth.AuthState.SignedOut) {
      // ✅ Redirect to Auth if NOT on Auth
      if (navController.currentBackStackEntry != null && navController.currentDestination?.route != Route.Auth) {
        navController.navigate(Route.Auth) {
          popUpTo(0) { inclusive = true }
        }
      }
    }
  }

  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route
  val currentBottomDest = currentRoute?.toBottomDestOrNull()

  // ✅ Hide bottom bar on Auth screen
  val showBottomBar = currentBottomDest != null

  Scaffold(
    bottomBar = {
      if (showBottomBar) {
        SujayBottomBar(
          selected = currentBottomDest ?: BottomDest.Home,
          onSelect = { dest ->
            navController.navigate(dest.route) {
              launchSingleTop = true
              restoreState = true
              popUpTo(Route.Home) { saveState = true }
            }
          },
        )
      }
    },
  ) { padding ->

    // ✅ Don't render content until auth state is known
    val currentAuthState = authState
    if (currentAuthState is com.sujay.fitness.auth.AuthState.Unknown) {
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
      ) {
        CircularProgressIndicator(color = NeonLime)
      }
      return@Scaffold
    }

    val startDest = if (currentAuthState is com.sujay.fitness.auth.AuthState.SignedIn) Route.Home else Route.Auth

    NavHost(
      navController = navController,

      // startDestination is chosen based on auth state
      startDestination = startDest,

      modifier = Modifier.padding(padding),

      enterTransition = {
        val initialIndex = getRouteIndex(initialState.destination.route)
        val targetIndex = getRouteIndex(targetState.destination.route)
        
        slideIntoContainer(
          if (targetIndex > initialIndex) AnimatedContentTransitionScope.SlideDirection.Left 
          else AnimatedContentTransitionScope.SlideDirection.Right,
          animationSpec = tween(300)
        )
      },
      exitTransition = {
        val initialIndex = getRouteIndex(initialState.destination.route)
        val targetIndex = getRouteIndex(targetState.destination.route)
        
        slideOutOfContainer(
          if (targetIndex > initialIndex) AnimatedContentTransitionScope.SlideDirection.Left 
          else AnimatedContentTransitionScope.SlideDirection.Right,
          animationSpec = tween(300)
        )
      },
      popEnterTransition = {
        val initialIndex = getRouteIndex(initialState.destination.route)
        val targetIndex = getRouteIndex(targetState.destination.route)
        
        slideIntoContainer(
          if (targetIndex > initialIndex) AnimatedContentTransitionScope.SlideDirection.Left 
          else AnimatedContentTransitionScope.SlideDirection.Right,
          animationSpec = tween(300)
        )
      },
      popExitTransition = {
        val initialIndex = getRouteIndex(initialState.destination.route)
        val targetIndex = getRouteIndex(targetState.destination.route)
        
        slideOutOfContainer(
          if (targetIndex > initialIndex) AnimatedContentTransitionScope.SlideDirection.Left 
          else AnimatedContentTransitionScope.SlideDirection.Right,
          animationSpec = tween(300)
        )
      },
    ) {

      // AUTH (still exists but not default now)
      composable(Route.Auth) {
        AuthRoute(vm = hiltViewModel())
      }

      // HOME
      composable(Route.Home) {
        HomeRoute(onNavigate = { route -> 
            navController.navigate(route) {
                launchSingleTop = true
                restoreState = true
                popUpTo(Route.Home) { saveState = true }
            }
        })
      }

      // WORKOUT
      composable(Route.Workouts) {
        WorkoutsRoute()
      }

      // NUTRITION
      composable(Route.Nutrition) {
        NutritionRoute()
      }

      // PROGRESS
      composable(Route.Progress) {
        ProgressRoute()
      }

      // PROFILE
      composable(Route.Profile) {
        ProfileScreen(onBack = { navController.popBackStack() }, onLogout = {
          navController.navigate(Route.Auth) {
            popUpTo(0) { inclusive = true }
          }
        })
      }
    }
  }
}

@dagger.hilt.android.lifecycle.HiltViewModel
class ProfileBootstrapViewModel @Inject constructor(
  private val repo: UserProfileRepository,
  @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context
) : androidx.lifecycle.ViewModel() {

  fun ensureProfile(uid: String, email: String?, displayName: String?) {
    viewModelScope.launch {
      repo.ensureProfile(uid, email, displayName)
      
      // Save local copy for profile screen
      val prefs = com.sujay.fitness.data.UserPreferences(context)
      prefs.saveBasicInfo(displayName ?: "Athlete", email ?: "")
    }
  }
}