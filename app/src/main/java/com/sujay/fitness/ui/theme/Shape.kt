package com.sujay.fitness.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// ─── Material Shapes (USED BY THEME) ─────────────────────────
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small      = RoundedCornerShape(8.dp),
    medium     = RoundedCornerShape(16.dp),
    large      = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// ─── Custom UI Shapes (USED IN SCREENS) ──────────────────────
val ShapeCard        = RoundedCornerShape(20.dp)
val ShapeChip        = RoundedCornerShape(50.dp)
val ShapeButton      = RoundedCornerShape(14.dp)
val ShapeBottomSheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
val ShapeAvatar      = RoundedCornerShape(50)