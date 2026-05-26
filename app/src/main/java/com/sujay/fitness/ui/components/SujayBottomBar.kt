package com.sujay.fitness.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.sujay.fitness.ui.navigation.BottomDest

@Composable
fun SujayBottomBar(
  selected: BottomDest,
  onSelect: (BottomDest) -> Unit,
) {
  NavigationBar {
    NavigationBarItem(
      selected = selected == BottomDest.Home,
      onClick = { onSelect(BottomDest.Home) },
      icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
      label = { Text("Home") },
    )
    NavigationBarItem(
      selected = selected == BottomDest.Workouts,
      onClick = { onSelect(BottomDest.Workouts) },
      icon = { Icon(Icons.Rounded.FitnessCenter, contentDescription = null) },
      label = { Text("Workouts") },
    )
    NavigationBarItem(
      selected = selected == BottomDest.Nutrition,
      onClick = { onSelect(BottomDest.Nutrition) },
      icon = { Icon(Icons.Rounded.Restaurant, contentDescription = null) },
      label = { Text("Nutrition") },
    )
    NavigationBarItem(
      selected = selected == BottomDest.Progress,
      onClick = { onSelect(BottomDest.Progress) },
      icon = { Icon(Icons.Rounded.BarChart, contentDescription = null) },
      label = { Text("Progress") },
    )
  }
}

