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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.loadbalancing.domain.model.CloudletConfig
import com.example.loadbalancing.domain.model.generateRandomWorkload

@Composable
fun CloudletConfigSection(
    cloudlets: List<CloudletConfig>,
    onCloudletsChange: (List<CloudletConfig>) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Workload", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "${cloudlets.size} heterogeneous cloudlets",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = { onCloudletsChange(generateRandomWorkload()) }) {
                    Text("Generate Random Workload")
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("ID", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.SemiBold)
                Text("Length", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text("PEs", modifier = Modifier.weight(0.6f), fontWeight = FontWeight.SemiBold)
                Text("File", modifier = Modifier.weight(0.8f), fontWeight = FontWeight.SemiBold)
                Text("Output", modifier = Modifier.weight(0.8f), fontWeight = FontWeight.SemiBold)
            }
            cloudlets.take(8).forEach { cloudlet ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(cloudlet.id.toString(), modifier = Modifier.weight(0.5f))
                    Text(cloudlet.length.toString(), modifier = Modifier.weight(1f))
                    Text(cloudlet.pes.toString(), modifier = Modifier.weight(0.6f))
                    Text(cloudlet.fileSize.toString(), modifier = Modifier.weight(0.8f))
                    Text(cloudlet.outputSize.toString(), modifier = Modifier.weight(0.8f))
                }
            }
            if (cloudlets.size > 8) {
                Text("Showing first 8 cloudlets.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
