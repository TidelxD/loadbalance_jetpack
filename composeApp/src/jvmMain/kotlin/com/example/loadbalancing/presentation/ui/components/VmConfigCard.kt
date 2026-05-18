package com.example.loadbalancing.presentation.ui.components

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.loadbalancing.domain.model.VmConfig

@Composable
fun VmConfigCard(
    vm: VmConfig,
    onChange: (VmConfig) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Field("VM name", vm.name, { onChange(vm.copy(name = it)) }, Modifier.weight(1.4f))
                Field("MIPS", vm.mips.toText(), { onChange(vm.copy(mips = it.toPositiveDouble(vm.mips))) }, Modifier.weight(1f))
                Field("PEs", vm.pes.toString(), { onChange(vm.copy(pes = it.toPositiveInt(vm.pes))) }, Modifier.weight(1f))
                Button(onClick = onRemove) {
                    Text("Remove VM")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Field("RAM MB", vm.ram.toString(), { onChange(vm.copy(ram = it.toPositiveLong(vm.ram))) }, Modifier.weight(1f))
                Field("Bandwidth", vm.bandwidth.toString(), { onChange(vm.copy(bandwidth = it.toPositiveLong(vm.bandwidth))) }, Modifier.weight(1f))
                Field("Storage", vm.storage.toString(), { onChange(vm.copy(storage = it.toPositiveLong(vm.storage))) }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
internal fun Field(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        singleLine = true,
        isError = isError
    )
}

internal fun String.toPositiveInt(defaultValue: Int): Int =
    toIntOrNull()?.coerceAtLeast(1) ?: defaultValue

internal fun String.toPositiveLong(defaultValue: Long): Long =
    toLongOrNull()?.coerceAtLeast(1L) ?: defaultValue

internal fun String.toPositiveDouble(defaultValue: Double): Double =
    toDoubleOrNull()?.coerceAtLeast(0.01) ?: defaultValue

internal fun Double.toText(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()
