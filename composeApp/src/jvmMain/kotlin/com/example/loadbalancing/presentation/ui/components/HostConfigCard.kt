package com.example.loadbalancing.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.loadbalancing.domain.model.HostConfig
import com.example.loadbalancing.domain.model.VmConfig
import com.example.loadbalancing.utils.FormatUtils

@Composable
fun HostConfigCard(
    host: HostConfig,
    onChange: (HostConfig) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val errors = host.validationErrors()
    val border = if (errors.isNotEmpty()) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.error)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        border = border,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Field("Host name", host.name, { onChange(host.copy(name = it)) }, Modifier.weight(1.5f))
                Field("CPU MIPS", host.totalMips.toText(), { onChange(host.copy(totalMips = it.toPositiveDouble(host.totalMips))) }, Modifier.weight(1f), host.remainingMips < 0)
                Field("PEs", host.pes.toString(), { onChange(host.copy(pes = it.toPositiveInt(host.pes))) }, Modifier.weight(1f), host.remainingPes < 0)
                Button(onClick = onRemove) {
                    Text("Remove Host")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Field("RAM MB", host.ram.toString(), { onChange(host.copy(ram = it.toPositiveLong(host.ram))) }, Modifier.weight(1f), host.remainingRam < 0)
                Field("Bandwidth", host.bandwidth.toString(), { onChange(host.copy(bandwidth = it.toPositiveLong(host.bandwidth))) }, Modifier.weight(1f), host.remainingBandwidth < 0)
                Field("Storage", host.storage.toString(), { onChange(host.copy(storage = it.toPositiveLong(host.storage))) }, Modifier.weight(1f), host.remainingStorage < 0)
            }

            Text("Remaining resources", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                text = "CPU ${FormatUtils.number(host.remainingMips)} MIPS | RAM ${host.remainingRam} MB | BW ${host.remainingBandwidth} | Storage ${host.remainingStorage} | PEs ${host.remainingPes}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (errors.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
            )
            errors.forEach {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Text("VMs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            host.vms.forEachIndexed { index, vm ->
                VmConfigCard(
                    vm = vm,
                    onChange = { updated ->
                        onChange(host.copy(vms = host.vms.toMutableList().also { it[index] = updated }))
                    },
                    onRemove = {
                        onChange(host.copy(vms = host.vms.filterIndexed { vmIndex, _ -> vmIndex != index }))
                    }
                )
            }
            Button(
                onClick = {
                    onChange(
                        host.copy(
                            vms = host.vms + VmConfig(
                                name = "${host.name}-VM-${host.vms.size + 1}",
                                mips = 2_000.0,
                                pes = 1,
                                ram = 2_048,
                                bandwidth = 10_000,
                                storage = 40_000
                            )
                        )
                    )
                }
            ) {
                Text("Add VM")
            }
        }
    }
}
