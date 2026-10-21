package com.example.spendwise.ui.card

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun ExpenseDonutChart(categoryTotals: Map<String, Double>) {
    val totalSpent = categoryTotals.values.sum()

    val categoryColors = mapOf(
        "Food" to Color(0xFFE57373),
        "Travel" to Color(0xFF64B5F6),
        "Bills" to Color(0xFFFFB74D),
        "Shopping" to Color(0xFF81C784),
        "Others" to Color(0xFF90A4AE)
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface

    var animationPlayed by remember { mutableStateOf(false) }
    val sweepAngle by animateFloatAsState(
        targetValue = if (animationPlayed) 360f else 0f,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "DonutAnimation"
    )

    LaunchedEffect(Unit) { animationPlayed = true }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(160.dp)) {
                val strokeWidth = 50.dp.toPx()
                var startAngle = -90f

                if (totalSpent == 0.0) {
                    drawArc(
                        color = onSurfaceVariant.copy(alpha = 0.3f),
                        startAngle = 0f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = strokeWidth)
                    )
                } else {
                    categoryTotals.forEach { (category, amount) ->
                        val sweep = ((amount / totalSpent) * sweepAngle).toFloat()
                        drawArc(
                            color = categoryColors[category] ?: Color.Gray,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                        startAngle += sweep
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(text = "Total Spent", style = MaterialTheme.typography.labelMedium, color = onSurfaceVariant)
                Text(
                    text = formatCompactAmount(totalSpent),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = primaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            categoryTotals.entries.sortedByDescending { it.value }.forEach { (category, amount) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(14.dp).clip(CircleShape).background(categoryColors[category] ?: Color.Gray)
                    )
                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = category,
                        style = MaterialTheme.typography.bodyLarge,
                        color = onSurface,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    val percentage = if (totalSpent > 0) ((amount / totalSpent) * 100).toInt() else 0

                    Text(
                        text = "${formatCompactAmount(amount)} ($percentage%)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                }
            }
        }
    }
}

private fun formatCompactAmount(amount: Double): String {
    return when {
        amount >= 1_00_00_000 -> String.format(Locale.getDefault(), "₹%.1fCr", amount / 1_00_00_000)
        amount >= 1_00_000 -> String.format(Locale.getDefault(), "₹%.1fL", amount / 1_00_000)
        amount >= 1_000 -> String.format(Locale.getDefault(), "₹%.0fk", amount / 1_000)
        else -> String.format(Locale.getDefault(), "₹%.0f", amount)
    }
}