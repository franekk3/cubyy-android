package com.cubyy.timer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.cubyy.timer.ui.localization.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cubyy.timer.data.PuzzleSession
import com.cubyy.timer.data.Solve
import com.cubyy.timer.scramble.WcaEvent
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import com.cubyy.timer.data.Penalty

@Composable
internal fun OverallStatisticsSection(solves: List<Solve>, sessions: List<PuzzleSession>) {
    val today = remember { LocalDate.now() }
    val summary = remember(solves, sessions, today) { summarize(solves, sessions, today) }
    val totalDuration = summary.duration
    val cubeGroups = summary.cubes
    val sessionGroups = summary.sessions
    val activeDays = summary.activeDays
    val bestSingle = summary.bestSingle

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            "All saved solves, combined across every puzzle and session.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryMetric("Solves", solves.size.toString(), Modifier.weight(1f))
            SummaryMetric("Time spent", formatDuration(totalDuration), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryMetric("Active days · 30d", activeDays.toString(), Modifier.weight(1f))
            SummaryMetric("Best single", bestSingle?.let(Solve::formatMillis) ?: "—", Modifier.weight(1f))
        }
        StatisticsCard(title = "By puzzle", subtitle = "Solve count and recorded time") {
            if (cubeGroups.isEmpty()) EmptyStatisticsText() else cubeGroups.forEach {
                BreakdownRow(it, solves.size)
            }
        }
        StatisticsCard(title = "By session", subtitle = "Sessions from all puzzles") {
            if (sessionGroups.isEmpty()) EmptyStatisticsText() else sessionGroups.forEach {
                BreakdownRow(it, solves.size)
            }
        }
    }
}

private data class Breakdown(val label: String, val count: Int, val duration: Long)

@Composable
internal fun SummaryMetric(label: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
internal fun StatisticsCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f), contentColor = MaterialTheme.colorScheme.onSurface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            content()
        }
    }
}

@Composable
private fun BreakdownRow(item: Breakdown, totalCount: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(item.label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 1)
            Text("${item.count}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LinearProgressIndicator(
                progress = { (item.count.toFloat() / totalCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier.weight(1f).height(5.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Text(formatDuration(item.duration), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EmptyStatisticsText() {
    Text("Saved solves will appear here.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private data class OverallSummary(
    val duration: Long,
    val cubes: List<Breakdown>,
    val sessions: List<Breakdown>,
    val activeDays: Int,
    val bestSingle: Long?
)

private class Totals(val label: String) {
    var count = 0
    var duration = 0L
    fun add(time: Long) {
        count++
        duration += time
    }
    fun breakdown() = Breakdown(label, count, duration)
}

private fun summarize(solves: List<Solve>, sessions: List<PuzzleSession>, today: LocalDate): OverallSummary {
    val sessionNames = sessions.associate { it.id to it.name }
    val cubes = mutableMapOf<String, Totals>()
    val sessionTotals = mutableMapOf<String, Totals>()
    val activeDays = BooleanArray(30)
    val zone = ZoneId.systemDefault()
    val firstDay = today.minusDays(29).toEpochDay()
    var duration = 0L
    var best: Long? = null
    for (solve in solves) {
        val time = solve.timeMillis.coerceAtLeast(0L)
        duration += time
        if (solve.penalty != Penalty.DNF && (best == null || solve.effectiveTimeMillis < best)) {
            best = solve.effectiveTimeMillis
        }
        val cube = cubes.getOrPut(solve.eventId) { Totals(WcaEvent.fromId(solve.eventId).label) }
        cube.add(time)
        val session = sessionTotals.getOrPut(solve.sessionId) {
            Totals("${cube.label} · ${sessionNames[solve.sessionId] ?: solve.sessionName}")
        }
        session.add(time)
        val day = Instant.ofEpochMilli(solve.timestamp).atZone(zone).toLocalDate().toEpochDay() - firstDay
        if (day in 0L..29L) activeDays[day.toInt()] = true
    }
    return OverallSummary(
        duration,
        cubes.values.map { it.breakdown() }.sortedByDescending { it.count },
        sessionTotals.values.map { it.breakdown() }.sortedByDescending { it.count },
        activeDays.count { it },
        best
    )
}

private fun formatDuration(millis: Long): String {
    val totalMinutes = millis.coerceAtLeast(0L) / 60_000L
    val days = totalMinutes / (60 * 24)
    val hours = (totalMinutes / 60) % 24
    val minutes = totalMinutes % 60
    return when {
        days > 0 -> "${days}d ${hours}h"
        totalMinutes >= 60 -> "${totalMinutes / 60}h ${minutes}m"
        else -> "${totalMinutes}m"
    }
}
