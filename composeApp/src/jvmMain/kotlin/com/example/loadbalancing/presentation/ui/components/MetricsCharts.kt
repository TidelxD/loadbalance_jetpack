package com.example.loadbalancing.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.loadbalancing.data.simulation.SimulationResult

@Composable
fun MetricsCharts(results: List<SimulationResult>) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("Charts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxWidth()) {
            BarChart("Response Time", results, { it.averageResponseTime }, Modifier.weight(1f))
            BarChart("Makespan", results, { it.makespan }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxWidth()) {
            BarChart("CPU Utilization", results, { it.averageCpuUtilization }, Modifier.weight(1f))
            BarChart("RAM Utilization", results, { it.averageRamUtilization }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxWidth()) {
            BarChart("Load Balance Index", results, { it.loadBalanceIndex }, Modifier.weight(1f))
        }
    }
}
