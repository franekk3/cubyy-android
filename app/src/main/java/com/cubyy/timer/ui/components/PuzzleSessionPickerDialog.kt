package com.cubyy.timer.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.RadioButton
import com.cubyy.timer.ui.localization.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.cubyy.timer.data.PuzzleSession
import com.cubyy.timer.scramble.WcaEvent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PuzzleSessionPickerDialog(
    sessions: List<PuzzleSession>,
    currentSession: PuzzleSession,
    restrictToThreeByThree: Boolean,
    title: String,
    onSelect: (PuzzleSession) -> Unit,
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val availableEvents = if (restrictToThreeByThree) {
        WcaEvent.all.filter { it.threeByThreeHardware }
    } else WcaEvent.all
    var selectedEventId by remember(currentSession.id, restrictToThreeByThree) {
        mutableStateOf(
            currentSession.eventId.takeIf { eventId -> availableEvents.any { it.id == eventId } }
                ?: availableEvents.firstOrNull()?.id.orEmpty()
        )
    }
    var showPuzzleChooser by remember(currentSession.id, restrictToThreeByThree) { mutableStateOf(true) }
    val eventSessions = sessions.filter { it.eventId == selectedEventId }
    AlertDialog(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(0.94f),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (showPuzzleChooser) {
                    Text(
                        "Choose a puzzle",
                        style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Column(
                        Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableEvents.chunked(3).forEach { rowEvents ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                rowEvents.forEach { event ->
                                val selected = event.id == selectedEventId
                                val labels = event.pickerLabels()
                                Card(
                                    onClick = {
                                        selectedEventId = event.id
                                        showPuzzleChooser = false
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected) {
                                            androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        }
                                    ),
                                    border = if (selected) BorderStroke(
                                        1.dp,
                                        androidx.compose.material3.MaterialTheme.colorScheme.primary
                                    ) else null
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().height(74.dp).padding(4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically)
                                    ) {
                                        PuzzleSymbol(
                                            event.id,
                                            Modifier.fillMaxWidth().height(28.dp)
                                        )
                                        Text(
                                            labels.first,
                                            style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        if (labels.second.isNotEmpty()) {
                                            Text(
                                                labels.second,
                                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                }
                                repeat(3 - rowEvents.size) {
                                    androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                availableEvents.firstOrNull { it.id == selectedEventId }?.label.orEmpty(),
                                style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "${eventSessions.size} session${if (eventSessions.size == 1) "" else "s"}",
                                style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { showPuzzleChooser = true }) { Text("Change puzzle") }
                    }
                    if (eventSessions.isEmpty()) {
                        Text(
                            "No sessions for this puzzle yet.",
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    eventSessions.forEach { session ->
                        val selected = session.id == currentSession.id
                        Card(
                            onClick = { onSelect(session) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
                                else androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selected, onClick = { onSelect(session) })
                                Column(modifier = Modifier.weight(1f).padding(vertical = 4.dp)) {
                                    Text(session.name, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
                                    if (selected) {
                                        Text(
                                            "Current session",
                                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onCreate(selectedEventId) }) { Text("New session") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

private fun WcaEvent.pickerLabels(): Pair<String, String> = when (id) {
    "333" -> "3x3" to "Standard"
    "222" -> "2x2" to "Cube"
    "444" -> "4x4" to "Cube"
    "555" -> "5x5" to "Cube"
    "666" -> "6x6" to "Cube"
    "777" -> "7x7" to "Cube"
    "333bf" -> "3x3" to "Blindfold"
    "444bf" -> "4x4" to "Blindfold"
    "555bf" -> "5x5" to "Blindfold"
    "333oh" -> "3x3" to "One hand"
    "clock" -> "Clock" to ""
    "megaminx" -> "Mega" to "Minx"
    "pyraminx" -> "Pyra" to "Minx"
    "skewb" -> "Skewb" to ""
    "square1" -> "Square-1" to ""
    "333fm" -> "3x3" to "Fewest moves"
    "333mbf" -> "3x3" to "Multi-blind"
    "fto" -> "FTO" to "Octahedron"
    else -> label to ""
}
