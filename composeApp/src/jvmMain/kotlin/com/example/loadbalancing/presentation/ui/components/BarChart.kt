package com.example.loadbalancing.presentation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.loadbalancing.data.simulation.SimulationResult
import com.example.loadbalancing.utils.FormatUtils

@Composable
fun BarChart(
    title: String,
    results: List<SimulationResult>,
    valueSelector: (SimulationResult) -> Double,
    modifier: Modifier = Modifier
) {
    if (results.isEmpty()) return

    val colors = listOf(Color(0xFF0F3D73), Color(0xFF2F6F5E), Color(0xFF875C16))
    val maxValue = results.map(valueSelector).maxOrNull()?.coerceAtLeast(1.0) ?: 1.0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val gap = 20f
            val barWidth = (size.width - gap * (results.size + 1)) / results.size
            results.forEachIndexed { index, result ->
                val barHeight = (valueSelector(result) / maxValue * (size.height - 20f)).toFloat()
                val left = gap + index * (barWidth + gap)
                val top = size.height - barHeight
                drawRoundRect(
                    color = colors[index % colors.size],
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }
        results.forEachIndexed { index, result ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = result.algorithmName,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors[index % colors.size]
                )
                Text(
                    text = FormatUtils.number(valueSelector(result)),
                    modifier = Modifier.padding(start = 12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
