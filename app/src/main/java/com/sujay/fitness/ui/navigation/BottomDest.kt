package com.sujay.fitness.ui.navigation

enum class BottomDest(val route: String) {
  Home(Route.Home),
  Workouts(Route.Workouts),
  Nutrition(Route.Nutrition),
  Progress(Route.Progress),
}

fun String?.toBottomDestOrNull(): BottomDest? = when (this) {
  Route.Home -> BottomDest.Home
  Route.Workouts -> BottomDest.Workouts
  Route.Nutrition -> BottomDest.Nutrition
  Route.Progress -> BottomDest.Progress
  else -> null
}

