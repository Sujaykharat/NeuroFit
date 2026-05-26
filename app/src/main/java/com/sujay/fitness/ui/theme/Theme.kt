package com.sujay.fitness.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

// ─────────────────────────────────────────────────────────────
// DARK COLOR SCHEME
// ─────────────────────────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
  primary = NeonLime,
  onPrimary = DeepCharcoal,

  secondary = ElectricBlue,
  onSecondary = DeepCharcoal,

  background = DeepCharcoal,
  onBackground = TextPrimaryDark,

  surface = SurfaceDark,
  onSurface = TextPrimaryDark,

  surfaceVariant = SurfaceMid,
  onSurfaceVariant = TextSecondaryDark,

  error = ErrorRed
)

// ─────────────────────────────────────────────────────────────
// LIGHT COLOR SCHEME
// ─────────────────────────────────────────────────────────────
private val LightColorScheme = lightColorScheme(
  primary = NeonLime,
  onPrimary = LightSurface,

  secondary = ElectricBlue,
  onSecondary = LightSurface,

  background = LightBackground,
  onBackground = TextPrimaryLight,

  surface = LightSurface,
  onSurface = TextPrimaryLight,

  surfaceVariant = LightSurfaceMid,
  onSurfaceVariant = TextSecondaryLight,

  error = ErrorRed
)

// ─────────────────────────────────────────────────────────────
// MAIN THEME
// ─────────────────────────────────────────────────────────────
@Composable
fun SujayFitnessTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,   // from Type.kt
    shapes = Shapes,           // from Shape.kt
    content = content
  )
}