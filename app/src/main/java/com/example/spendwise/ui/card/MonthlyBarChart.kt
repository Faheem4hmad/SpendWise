package com.example.spendwise.ui.card

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MonthlyBarChart(monthlyTotals: Map<String, Double>) {
    val last6Months = remember(monthlyTotals) {
        val cal = Calendar.getInstance()
        List(6) { i ->
            cal.time = Date()
            cal.add(Calendar.MONTH, -(5 - i))
            val monthPrefix = SimpleDateFormat("yyyy-MM", Locale.ENGLISH).format(cal.time)
            val monthLabel = SimpleDateFormat("MMM", Locale.ENGLISH).format(cal.time)
            Pair(monthLabel, monthlyTotals[monthPrefix] ?: 0.0)
        }
    }

    val maxAmount = last6Months.maxOfOrNull { it.second }?.takeIf { it > 0 } ?: 1.0

    var animationPlayed by remember { mutableStateOf(false) }
    val heightMultiplier by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "BarAnimation"
    )

    LaunchedEffect(Unit) { animationPlayed = true }

    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        last6Months.forEach { (month, amount) ->
            val fillFraction = (amount / maxAmount).toFloat() * heightMultiplier

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                if (amount > 0) {
                    Text(
                        text = formatCompactAmount(amount),
                        style = MaterialTheme.typography.labelSmall,
                        color = primaryColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .fillMaxHeight(fillFraction.coerceAtLeast(0.02f))
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(
                            if (amount > 0) primaryColor
                            else onSurfaceVariantColor.copy(alpha = 0.2f)
                        )
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = month,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = onSurfaceColor,
                    maxLines = 1
                )
            }
        }
    }
}

private fun formatCompactAmount(amount: Double): String {
    return when {
        amount >= 10_00_00_00 -> String.format(Locale.getDefault(), "₹%.1fCr", amount / 10_00_00_00)
        amount >= 1_00_000 -> String.format(Locale.getDefault(), "₹%.1fL", amount / 1_00_000)
        amount >= 1_000 -> String.format(Locale.getDefault(), "₹%.0fk", amount / 1_000)
        else -> String.format(Locale.getDefault(), "₹%.0f", amount)
    }
}