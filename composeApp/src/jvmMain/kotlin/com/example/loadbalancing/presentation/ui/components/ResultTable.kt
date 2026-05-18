package com.example.loadbalancing.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.loadbalancing.data.simulation.CloudletExecutionResult
import com.example.loadbalancing.data.simulation.SimulationResult
import com.example.loadbalancing.utils.FormatUtils

@Composable
fun ResultTable(results: List<SimulationResult>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        TableRow(
            values = listOf("Algorithm", "Response", "Makespan", "CPU", "RAM", "Balance", "Decisions"),
            header = true
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        results.forEach { result ->
            TableRow(
                values = listOf(
                    result.algorithmName,
                    FormatUtils.number(result.averageResponseTime),
                    FormatUtils.number(result.makespan),
                    FormatUtils.percent(result.averageCpuUtilization),
                    FormatUtils.percent(result.averageRamUtilization),
                    FormatUtils.number(result.loadBalanceIndex),
                    result.migrationDecisions.toString()
                )
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        }
    }
}

@Composable
fun CloudletResultsTable(results: List<SimulationResult>, modifier: Modifier = Modifier) {
    val cloudletRows = results.flatMap { it.cloudletResults }.sortedWith(
        compareBy<CloudletExecutionResult> { it.algorithmName }.thenBy { it.cloudletId }
    )
    Column(modifier = modifier.fillMaxWidth()) {
        TableRow(
            values = listOf("Cloudlet", "VM", "Host", "Algorithm", "Start", "Finish", "Exec", "Length"),
            header = true
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        cloudletRows.take(80).forEach { row ->
            TableRow(
                values = listOf(
                    row.cloudletId.toString(),
                    row.assignedVm,
                    row.hostName,
                    row.algorithmName,
                    FormatUtils.number(row.startTime),
                    FormatUtils.number(row.finishTime),
                    FormatUtils.number(row.executionTime),
                    row.cloudletLength.toString()
                )
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.20f))
        }
    }
}

@Composable
private fun TableRow(values: List<String>, header: Boolean = false) {
    val background = if (header) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        values.forEachIndexed { index, value ->
            Text(
                text = value,
                modifier = Modifier.weight(if (index == 0 || value.length > 18) 2.0f else 1f),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (header) FontWeight.SemiBold else FontWeight.Normal,
                color = if (header) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
