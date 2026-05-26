package com.sujay.fitness.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sujay.fitness.ui.components.FitCard
import com.sujay.fitness.ui.theme.NeonLime
import com.sujay.fitness.ui.theme.ElectricBlue
import com.sujay.fitness.ui.theme.Spacing

@Composable
fun TrendComparisonSection(
    currentWeight: Double,
    prevWeight: Double?,
    currentWorkouts: Int,
    prevWorkouts: Int?,
    currentNutrition: Int,
    prevNutrition: Int?
) {
    Column(modifier = Modifier.padding(horizontal = Spacing.lg)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            TrendBox("Weight", "${currentWeight}kg", prevWeight?.let { "${it}kg" }, Modifier.weight(1f))
            TrendBox("Workouts", "$currentWorkouts", prevWorkouts?.toString(), Modifier.weight(1f))
            TrendBox("Nutrition", "$currentNutrition", prevNutrition?.toString(), Modifier.weight(1f))
        }
        
        Spacer(Modifier.height(Spacing.lg))
        
        ComparisonBarChart(
            labels = listOf("Weight", "Workouts", "Nutrition"),
            currentValues = listOf(currentWeight.toFloat(), currentWorkouts.toFloat(), currentNutrition.toFloat()),
            prevValues = listOf(prevWeight?.toFloat() ?: 0f, prevWorkouts?.toFloat() ?: 0f, prevNutrition?.toFloat() ?: 0f)
        )
    }
}

@Composable
fun TrendBox(label: String, current: String, previous: String?, modifier: Modifier = Modifier) {
    FitCard(modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(current, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeonLime)
            if (previous != null) {
                Text("Prev: $previous", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}

@Composable
fun ComparisonBarChart(
    labels: List<String>,
    currentValues: List<Float>,
    prevValues: List<Float>
) {
    FitCard(modifier = Modifier.fillMaxWidth()) {
        Text("Trend Analysis", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(Spacing.md))
        
        labels.forEachIndexed { index, label ->
            val current = currentValues[index]
            val prev = prevValues[index]
            val maxVal = maxOf(current, prev).coerceAtLeast(1f)
            
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall)
                Row(
                    modifier = Modifier.fillMaxWidth().height(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Previous bar
                    if (prev > 0) {
                        Surface(
                            modifier = Modifier.weight(prev / maxVal).fillMaxHeight().padding(end = 2.dp),
                            color = ElectricBlue.copy(alpha = 0.5f),
                            shape = MaterialTheme.shapes.extraSmall
                        ) {}
                    }
                    // Current bar
                    Surface(
                        modifier = Modifier.weight(current / maxVal).fillMaxHeight(),
                        color = NeonLime,
                        shape = MaterialTheme.shapes.extraSmall
                    ) {}
                    
                    // Fill remaining space to keep weights balanced if needed, or just let them expand
                    val remaining = 1f - (current/maxVal)
                    if (remaining > 0) {
                        Spacer(modifier = Modifier.weight(remaining.coerceAtLeast(0.01f)))
                    }
                }
            }
        }
        
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
            ChartLegend("Previous", ElectricBlue.copy(alpha = 0.5f))
            Spacer(Modifier.width(16.dp))
            ChartLegend("Current", NeonLime)
        }
    }
}

@Composable
fun ChartLegend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(modifier = Modifier.size(8.dp), color = color, shape = MaterialTheme.shapes.extraSmall) {}
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
