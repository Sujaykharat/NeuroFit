package com.sujay.fitness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.sujay.fitness.ui.AppRoot
import com.sujay.fitness.ui.theme.SujayFitnessTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Edge-to-edge UI
    WindowCompat.setDecorFitsSystemWindows(window, false)

    setContent {
      SujayFitnessTheme {
        AppRoot()
      }
    }
  }
}