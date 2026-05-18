package com.example.loadbalancing.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.loadbalancing.domain.model.AlgorithmType
import com.example.loadbalancing.data.simulation.CloudSimulationRunner
import com.example.loadbalancing.domain.model.HostConfig
import com.example.loadbalancing.domain.model.SimulationConfig
import com.example.loadbalancing.data.simulation.SimulationResult
import com.example.loadbalancing.domain.model.VmConfig
import com.example.loadbalancing.domain.model.defaultCloudlets
import com.example.loadbalancing.domain.model.defaultHosts
import com.example.loadbalancing.domain.model.generateRandomInfrastructure
import com.example.loadbalancing.presentation.ui.components.CloudletConfigSection
import com.example.loadbalancing.presentation.ui.components.CloudletResultsTable
import com.example.loadbalancing.presentation.ui.components.HostConfigCard
import com.example.loadbalancing.presentation.ui.components.MetricCard
import com.example.loadbalancing.presentation.ui.components.MetricsCharts
import com.example.loadbalancing.presentation.ui.components.ResultTable
import com.example.loadbalancing.utils.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SimulationScreen() {
    var selectedAlgorithm by remember { mutableStateOf(AlgorithmType.COMPARE_BOTH) }
    var isRunning by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<SimulationResult>>(emptyList()) }
    var logs by remember { mutableStateOf(listOf("Ready to run simulation.")) }
    val scope = rememberCoroutineScope()

    var hosts by remember { mutableStateOf(defaultHosts()) }
    var cloudlets by remember { mutableStateOf(defaultCloudlets()) }
    var cpuUpper by remember { mutableStateOf("80") }
    var cpuLower by remember { mutableStateOf("30") }
    var ramUpper by remember { mutableStateOf("80") }
    var ramLower by remember { mutableStateOf("30") }
    var cpuWeight by remember { mutableStateOf("0.50") }
    var ramWeight by remember { mutableStateOf("0.30") }
    var bandwidthWeight by remember { mutableStateOf("0.20") }

    val config = SimulationConfig(
        hosts = hosts,
        cloudlets = cloudlets,
        cpuUpperThreshold = cpuUpper.toPercent(0.80),
        cpuLowerThreshold = cpuLower.toPercent(0.30),
        ramUpperThreshold = ramUpper.toPercent(0.80),
        ramLowerThreshold = ramLower.toPercent(0.30),
        cpuWeight = cpuWeight.toPositiveDouble(0.50),
        ramWeight = ramWeight.toPositiveDouble(0.30),
        bandwidthWeight = bandwidthWeight.toPositiveDouble(0.20)
    )
    val validationErrors = config.validationErrors()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Header()

        ThresholdAndWeightPanel(
            cpuUpper = cpuUpper,
            onCpuUpperChange = { cpuUpper = it },
            cpuLower = cpuLower,
            onCpuLowerChange = { cpuLower = it },
            ramUpper = ramUpper,
            onRamUpperChange = { ramUpper = it },
            ramLower = ramLower,
            onRamLowerChange = { ramLower = it },
            cpuWeight = cpuWeight,
            onCpuWeightChange = { cpuWeight = it },
            ramWeight = ramWeight,
            onRamWeightChange = { ramWeight = it },
            bandwidthWeight = bandwidthWeight,
            onBandwidthWeightChange = { bandwidthWeight = it }
        )

        InfrastructureSection(
            hosts = hosts,
            onHostsChange = { hosts = it },
            validationErrors = validationErrors
        )

        CloudletConfigSection(
            cloudlets = cloudlets,
            onCloudletsChange = { cloudlets = it }
        )

        AlgorithmSelector(selectedAlgorithm) { selectedAlgorithm = it }

        if (validationErrors.isNotEmpty()) {
            ValidationPanel(validationErrors)
        }

        Button(
            onClick = {
                isRunning = true
                results = emptyList()
                logs = listOf("Creating datacenter...")
                scope.launch {
                    val collectedLogs = mutableListOf<String>()
                    val output = withContext(Dispatchers.Default) {
                        CloudSimulationRunner().run(selectedAlgorithm, config) { message ->
                            collectedLogs += message
                        }
                    }
                    results = output
                    logs = listOf("Creating datacenter...") + collectedLogs + "Simulation completed."
                    isRunning = false
                }
            },
            enabled = !isRunning && validationErrors.isEmpty()
        ) {
            Text(if (isRunning) "Running..." else "Start Simulation")
        }

        if (results.isNotEmpty()) {
            ResultsSummary(results)
            ResultSection(results)
            MetricsCharts(results)
            CloudletAssignmentSection(results)
        }

        StatusArea(logs)
    }
}

@Composable
private fun Header() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Dynamic Load Balancing in Cloud Data Centers",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Simulation using CloudSim Plus, Kotlin, and Jetpack Compose",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ThresholdAndWeightPanel(
    cpuUpper: String,
    onCpuUpperChange: (String) -> Unit,
    cpuLower: String,
    onCpuLowerChange: (String) -> Unit,
    ramUpper: String,
    onRamUpperChange: (String) -> Unit,
    ramLower: String,
    onRamLowerChange: (String) -> Unit,
    cpuWeight: String,
    onCpuWeightChange: (String) -> Unit,
    ramWeight: String,
    onRamWeightChange: (String) -> Unit,
    bandwidthWeight: String,
    onBandwidthWeightChange: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Algorithm Parameters", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                SmallField("CPU Upper %", cpuUpper, onCpuUpperChange, Modifier.weight(1f))
                SmallField("CPU Lower %", cpuLower, onCpuLowerChange, Modifier.weight(1f))
                SmallField("RAM Upper %", ramUpper, onRamUpperChange, Modifier.weight(1f))
                SmallField("RAM Lower %", ramLower, onRamLowerChange, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                SmallField("CPU Weight", cpuWeight, onCpuWeightChange, Modifier.weight(1f))
                SmallField("RAM Weight", ramWeight, onRamWeightChange, Modifier.weight(1f))
                SmallField("Bandwidth Weight", bandwidthWeight, onBandwidthWeightChange, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun InfrastructureSection(
    hosts: List<HostConfig>,
    onHostsChange: (List<HostConfig>) -> Unit,
    validationErrors: List<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column {
                Text("Infrastructure", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${hosts.size} hosts, ${hosts.sumOf { it.vms.size }} VMs",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { onHostsChange(generateRandomInfrastructure()) }) {
                    Text("Generate Random Infrastructure")
                }
                Button(
                    onClick = {
                        onHostsChange(
                            hosts + HostConfig(
                                name = "Host-${hosts.size + 1}",
                                totalMips = 18_000.0,
                                pes = 6,
                                ram = 24_576,
                                bandwidth = 80_000,
                                storage = 500_000,
                                vms = listOf(VmConfig("Host-${hosts.size + 1}-VM-1", 3_000.0, 2, 4_096, 15_000, 60_000))
                            )
                        )
                    }
                ) {
                    Text("Add Host")
                }
            }
        }
        hosts.forEachIndexed { index, host ->
            HostConfigCard(
                host = host,
                onChange = { updated ->
                    onHostsChange(hosts.toMutableList().also { it[index] = updated })
                },
                onRemove = {
                    onHostsChange(hosts.filterIndexed { hostIndex, _ -> hostIndex != index })
                }
            )
        }
        if (validationErrors.isNotEmpty()) {
            Text("Fix validation errors before running the simulation.", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun SmallField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        singleLine = true
    )
}

@Composable
private fun AlgorithmSelector(
    selectedAlgorithm: AlgorithmType,
    onAlgorithmSelected: (AlgorithmType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Algorithm", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
            AlgorithmType.entries.forEach { type ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedAlgorithm == type,
                        onClick = { onAlgorithmSelected(type) }
                    )
                    Text(type.displayName)
                }
            }
        }
    }
}

@Composable
private fun ValidationPanel(errors: List<String>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Validation errors", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onErrorContainer)
            errors.forEach {
                Text("- $it", color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

@Composable
private fun ResultsSummary(results: List<SimulationResult>) {
    val primary = results.minBy { it.averageResponseTime }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Results", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MetricCard("Average Response Time", FormatUtils.number(primary.averageResponseTime), Modifier.weight(1f))
            MetricCard("Makespan", FormatUtils.number(primary.makespan), Modifier.weight(1f))
            MetricCard("CPU Utilization", FormatUtils.percent(primary.averageCpuUtilization), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MetricCard("RAM Utilization", FormatUtils.percent(primary.averageRamUtilization), Modifier.weight(1f))
            MetricCard("Load Balance Index", FormatUtils.number(primary.loadBalanceIndex), Modifier.weight(1f))
            MetricCard("Migration Decisions", primary.migrationDecisions.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun ResultSection(results: List<SimulationResult>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Comparison Table", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        ResultTable(results)
    }
}

@Composable
private fun CloudletAssignmentSection(results: List<SimulationResult>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Cloudlet Assignments", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        CloudletResultsTable(results)
    }
}

@Composable
private fun StatusArea(logs: List<String>) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Status", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            logs.takeLast(10).forEach { message ->
                Text("- $message", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun String.toPositiveDouble(defaultValue: Double): Double =
    toDoubleOrNull()?.coerceAtLeast(0.01) ?: defaultValue

private fun String.toPercent(defaultValue: Double): Double =
    toDoubleOrNull()?.div(100.0)?.coerceIn(0.0, 1.0) ?: defaultValue
