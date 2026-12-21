package com.cubyy.timer.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cubyy.timer.ui.localization.Text

private enum class SupportStatus(val title: String, val description: String) {
    FULL("Fully supported", "All features are working."),
    PARTIAL("Partially supported", "Some features may be unavailable."),
    UNSUPPORTED("Not supported", "This device is currently not working."),
    UNTESTED("Not tested", "Support for this device has not been verified.")
}

private val hardware = listOf(
    "GAN Halo Smart Timer" to SupportStatus.FULL,
    "GAN 356 i" to SupportStatus.UNTESTED,
    "GAN 356 i Play" to SupportStatus.UNTESTED,
    "GAN 356 i2" to SupportStatus.UNTESTED,
    "GAN 356 i3" to SupportStatus.FULL,
    "GAN i Carry" to SupportStatus.FULL,
    "GAN i Carry S" to SupportStatus.UNTESTED,
    "GAN i Carry 2" to SupportStatus.UNTESTED,
    "GAN 12 ui" to SupportStatus.UNTESTED,
    "Monster Go 3Ai" to SupportStatus.UNTESTED,
    "MoYu WeiLong AI" to SupportStatus.UNTESTED,
    "MoYu AI 2023" to SupportStatus.UNTESTED,
    "GiiKER Super Cube i3s" to SupportStatus.UNSUPPORTED,
    "GiiKER Super Cube i2" to SupportStatus.UNSUPPORTED
)

@Composable
internal fun HardwareSupportSection() {
    var selected by remember { mutableStateOf<Pair<String, SupportStatus>?>(null) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Device support", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            hardware.forEach { device ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(device.first, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    val status = device.second
                    val tint = when (status) {
                        SupportStatus.FULL -> Color(0xFF4CAF78)
                        SupportStatus.PARTIAL -> Color(0xFFD58A24)
                        SupportStatus.UNSUPPORTED -> MaterialTheme.colorScheme.error
                        SupportStatus.UNTESTED -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    }
                    IconButton(onClick = { selected = device }) {
                        Icon(
                            if (status == SupportStatus.FULL || status == SupportStatus.PARTIAL) Icons.Default.Check else Icons.Default.Close,
                            contentDescription = status.title,
                            tint = tint
                        )
                    }
                }
            }
        }
    }
    selected?.let { (name, status) ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(status.title) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(name, fontWeight = FontWeight.SemiBold)
                Text(status.description)
            } },
            confirmButton = { TextButton(onClick = { selected = null }) { Text("Done") } }
        )
    }
}
