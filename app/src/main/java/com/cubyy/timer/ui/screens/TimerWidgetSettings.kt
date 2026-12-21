package com.cubyy.timer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cubyy.timer.data.TimerWidget
import com.cubyy.timer.ui.localization.Text
import com.cubyy.timer.ui.localization.LocalAppLanguage
import com.cubyy.timer.ui.localization.localize

internal val TimerWidget.icon: ImageVector
    get() = when (this) {
        TimerWidget.SOLVES -> Icons.Default.Numbers
        TimerWidget.BEST, TimerWidget.WORST -> Icons.Default.EmojiEvents
        TimerWidget.BEST_TODAY -> Icons.Default.Today
        TimerWidget.LAST -> Icons.Default.History
        TimerWidget.MEAN -> Icons.Default.Insights
        else -> Icons.AutoMirrored.Filled.TrendingUp
    }

@Composable
internal fun TimerWidgetSettings(
    widgets: List<TimerWidget>,
    onChange: (Int, TimerWidget) -> Unit,
    onMove: (Int, Int) -> Unit,
    onReset: () -> Unit
) {
    var editing by rememberSaveable { mutableStateOf<Int?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Choose four statistics to display on the timer.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                widgets.chunked(2).forEachIndexed { row, pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEachIndexed { column, widget ->
                            Surface(
                                modifier = Modifier.weight(1f).clickable { editing = row * 2 + column },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ) {
                                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(widget.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(widget.label, style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface)
                                    Text("—", style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
        widgets.forEachIndexed { index, widget ->
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { editing = index },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(widget.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text("Widget ${index + 1}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(widget.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface)
                        Text(widget.description, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column {
                        IconButton(onClick = { onMove(index, index - 1) }, enabled = index > 0, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = localize("Move up", LocalAppLanguage.current))
                        }
                        IconButton(onClick = { onMove(index, index + 1) }, enabled = index < widgets.lastIndex, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = localize("Move down", LocalAppLanguage.current))
                        }
                    }
                }
            }
        }
        TextButton(onClick = onReset) {
            Icon(Icons.Default.RestartAlt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Restore defaults")
        }
    }

    editing?.let { slot ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Choose a statistic") },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 440.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(TimerWidget.entries.toList(), key = { it.name }) { widget ->
                        val selected = widgets.getOrNull(slot) == widget
                        val available = selected || widget !in widgets
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable(enabled = available) {
                                if (!selected) onChange(slot, widget)
                                editing = null
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                        ) {
                            Row(
                                Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(widget.icon, contentDescription = null, tint = if (available) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                                Column(Modifier.weight(1f)) {
                                    Text(widget.label, style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(widget.description, style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (!available) Text("Already in use", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }
}
