package com.cubyy.timer.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FolderDelete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import com.cubyy.timer.ui.localization.Text
import com.cubyy.timer.ui.localization.LocalAppLanguage
import com.cubyy.timer.ui.localization.localize
import androidx.compose.material3.TextButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Text as PlainText
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.cubyy.timer.smartcube.model.CubeMove
import com.cubyy.timer.smartcube.model.VirtualCube
import com.cubyy.timer.data.Penalty
import com.cubyy.timer.data.SessionStats
import com.cubyy.timer.data.Solve
import com.cubyy.timer.data.SolveRepository
import com.cubyy.timer.data.StatisticsCalculator
import com.cubyy.timer.timer.CubeTurnAnimation
import com.cubyy.timer.ui.components.VirtualCubeView
import com.cubyy.timer.ui.components.WcaScrambleImages
import com.cubyy.timer.ui.components.PuzzleSessionPickerDialog
import com.cubyy.timer.ui.components.ScrollToTopButton
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Date
import java.util.Locale
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(
    solveRepository: SolveRepository,
    cubeAppearance: String = "CLASSIC",
    smartCubeConnected: Boolean = false,
    timerRunning: Boolean = false
) {
    val context = LocalContext.current
    val currentSession by solveRepository.currentSession.collectAsState()
    val sessions by solveRepository.sessions.collectAsState()
    val allSolves by solveRepository.solves.collectAsState()

    val sessionSolves = remember(allSolves, currentSession.id) {
        allSolves.filter { it.sessionId == currentSession.id }
    }

    var selectedSolve by remember { mutableStateOf<Solve?>(null) }
    val solvesListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(currentSession.id) { solvesListState.scrollToItem(0) }
    var selectedStatsPage by remember { mutableIntStateOf(0) }
    var selectedActivityDate by remember(currentSession) { mutableStateOf<LocalDate?>(null) }
    var showNewSessionDialog by remember { mutableStateOf(false) }
    var showSessionPicker by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var sessionPendingDelete by remember { mutableStateOf<String?>(null) }
    var newSessionEventId by remember { mutableStateOf(currentSession.eventId) }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .widthIn(max = 1320.dp)
            .fillMaxSize()
            .align(Alignment.TopCenter)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Stats",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { showSessionPicker = true }, enabled = !timerRunning) {
                        Text("${currentSession.name}  ·  ${sessionSolves.size} solves")
                    }
                    if (currentSession.name != "Default") {
                        IconButton(
                            onClick = { sessionPendingDelete = currentSession.id },
                            enabled = !timerRunning
                        ) {
                            Icon(Icons.Default.FolderDelete, contentDescription = localize("Delete session", LocalAppLanguage.current), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Row {
                IconButton(
                    onClick = { newSessionEventId = currentSession.eventId; showNewSessionDialog = true },
                    enabled = !timerRunning
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = localize("New Session", LocalAppLanguage.current),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = { showClearConfirmDialog = true },
                    enabled = sessionSolves.isNotEmpty()
                ) {
                    Icon(
                        Icons.Default.DeleteSweep,
                        contentDescription = localize("Clear Session", LocalAppLanguage.current),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf("Overall", "Session", "Solves").forEachIndexed { index, label ->
                SegmentedButton(
                    selected = selectedStatsPage == index,
                    onClick = { selectedStatsPage = index },
                    shape = SegmentedButtonDefaults.itemShape(index, 3)
                ) { Text(label) }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (selectedStatsPage == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SessionActivityHeatmap(
                                solves = allSolves,
                                selectedDate = selectedActivityDate,
                                scopeLabel = "Daily solves across all puzzles · last 12 months",
                                onDateSelected = { selectedActivityDate = it }
                            )
                            selectedActivityDate?.let { date ->
                                DaySummaryCard(date = date, solves = allSolves.filter { it.localDate() == date })
                            }
                            OverallStatisticsSection(solves = allSolves, sessions = sessions)
                        }
                    }
                }
            } else if (selectedStatsPage == 1) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SessionActivityHeatmap(
                            solves = sessionSolves,
                            selectedDate = selectedActivityDate,
                            onDateSelected = { selectedActivityDate = it }
                        )
                    }
                    selectedActivityDate?.let { date ->
                        item {
                            DaySummaryCard(
                                date = date,
                                solves = sessionSolves.filter { it.localDate() == date }
                            )
                        }
                    }
                    item { SolveTimeTrendChart(sessionSolves) }
                    item {
                        val sessionStats = remember(sessionSolves) { StatisticsCalculator.calculateSessionStats(sessionSolves) }
                        SessionStatsCard(sessionStats, sessionSolves)
                    }
                }
            } else if (sessionSolves.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "No solves in this session yet.\nStart solving on the Timer tab!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                val indexStyle = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace)
                val textMeasurer = rememberTextMeasurer()
                val density = LocalDensity.current
                val indexWidth = remember(sessionSolves.size, indexStyle, textMeasurer, density) {
                    val digits = sessionSolves.size.toString().length
                    val labelWidth = textMeasurer.measure(
                        text = "#${"8".repeat(digits)}",
                        style = indexStyle,
                        softWrap = false,
                        maxLines = 1
                    ).size.width
                    maxOf(42.dp, with(density) { labelWidth.toDp() } + 12.dp)
                }
                val appLanguage = LocalAppLanguage.current
                val rowFormatters = remember(appLanguage) {
                    val locale = Locale.forLanguageTag(appLanguage)
                    RowFormatters(
                        DateTimeFormatter.ofPattern("HH:mm", locale).withZone(ZoneId.systemDefault()),
                        DecimalFormat("0.0", DecimalFormatSymbols.getInstance(locale))
                    )
                }
                LazyColumn(
                    state = solvesListState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        count = sessionSolves.size,
                        key = { index -> sessionSolves[sessionSolves.lastIndex - index].id },
                        contentType = { "solve" }
                    ) { revIndex ->
                        val solve = sessionSolves[sessionSolves.lastIndex - revIndex]
                        SolveHistoryItem(
                            index = sessionSolves.size - revIndex,
                            indexWidth = indexWidth,
                            solve = solve,
                            formatters = rowFormatters,
                            onClick = { selectedSolve = solve },
                            modifier = Modifier.animateItem(
                                fadeInSpec = tween(100),
                                placementSpec = null,
                                fadeOutSpec = tween(90)
                            )
                        )
                    }
                }
            }
        }
    }

    val showScrollToTop by remember(solvesListState) {
        derivedStateOf { solvesListState.firstVisibleItemIndex > 2 }
    }
    ScrollToTopButton(
        visible = selectedStatsPage == 2 && showScrollToTop,
        onClick = { coroutineScope.launch { solvesListState.animateScrollToItem(0) } },
        modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
    )

    if (showSessionPicker) {
        PuzzleSessionPickerDialog(
            sessions = sessions,
            currentSession = currentSession,
            restrictToThreeByThree = smartCubeConnected,
            title = "Select session",
            onSelect = { solveRepository.switchSession(it); showSessionPicker = false },
            onCreate = { eventId ->
                newSessionEventId = eventId
                showSessionPicker = false
                showNewSessionDialog = true
            },
            onDismiss = { showSessionPicker = false }
        )
    }

    sessionPendingDelete?.let { session ->
        val targetSession = sessions.firstOrNull { it.id == session }
        val solveCount = allSolves.count { it.sessionId == session }
        AlertDialog(
            onDismissRequest = { sessionPendingDelete = null },
            title = { Text("Delete session?") },
            text = { Text("Delete '${targetSession?.let { "${it.event.label} · ${it.name}" } ?: "session"}' and all $solveCount solve(s) in it? This cannot be undone.") },
            confirmButton = {
                Button(onClick = {
                    solveRepository.deleteSession(session)
                    sessionPendingDelete = null
                }) { Text("Delete session") }
            },
            dismissButton = { TextButton(onClick = { sessionPendingDelete = null }) { Text("Cancel") } }
        )
    }

    // Solve Detail Bottom Sheet
    selectedSolve?.let { solve ->
        ModalBottomSheet(
            onDismissRequest = { selectedSolve = null },
            sheetState = rememberModalBottomSheetState()
        ) {
            SolveDetailContent(
                solve = solve,
                cubeAppearance = cubeAppearance,
                onUpdatePenalty = { p ->
                    solveRepository.updatePenalty(solve.id, p)
                    selectedSolve = solve.copy(penalty = p)
                },
                onDelete = {
                    solveRepository.deleteSolve(solve.id)
                    selectedSolve = null
                },
                onShare = {
                    shareSolve(context, solve)
                }
            )
        }
    }

    // New Session Dialog
    if (showNewSessionDialog) {
        var sessionNameInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewSessionDialog = false },
            title = { Text("New Session") },
            text = {
                OutlinedTextField(
                    value = sessionNameInput,
                    onValueChange = { sessionNameInput = it },
                    label = { Text("Session Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (sessionNameInput.isNotBlank()) {
                            solveRepository.addSession(sessionNameInput.trim(), newSessionEventId)
                            showNewSessionDialog = false
                        }
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewSessionDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Clear Session Dialog
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text("Clear Session") },
            text = { Text("Are you sure you want to delete all ${sessionSolves.size} solves in '${currentSession.name}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        solveRepository.clearCurrentSession()
                        showClearConfirmDialog = false
                    }
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    }
}

@Composable
private fun SessionActivityHeatmap(
    solves: List<Solve>,
    selectedDate: LocalDate?,
    scopeLabel: String = "Daily solves · last 12 months",
    onDateSelected: (LocalDate) -> Unit
) {
    val appLanguage = LocalAppLanguage.current
    val appLocale = remember(appLanguage) { Locale.forLanguageTag(appLanguage) }
    val today = remember { LocalDate.now() }
    val firstDate = remember(today) {
        today.minusDays(363).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }
    val weekCount = (ChronoUnit.DAYS.between(firstDate, today).toInt() / 7) + 1
    val countsByDate = remember(solves) { solves.groupingBy { it.localDate() }.eachCount() }
    val heatmapScrollState = rememberScrollState()

    LaunchedEffect(weekCount) {
        withFrameNanos { }
        heatmapScrollState.scrollTo(heatmapScrollState.maxValue)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(
                        "Activity",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(scopeLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
                Text("${solves.size} total", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val cellSize = ((maxWidth.value - (weekCount - 1) * 3f) / weekCount).coerceIn(9f, 15f).dp
                val gap = 3.dp
                val colors = MaterialTheme.colorScheme
                val tileColors = listOf(
                    colors.surfaceVariant.copy(alpha = 0.72f),
                    colors.primary.copy(alpha = 0.30f),
                    colors.primary.copy(alpha = 0.52f),
                    colors.primary.copy(alpha = 0.76f),
                    colors.primary
                )
                val textMeasurer = rememberTextMeasurer()
                val labelStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurface)
                val months = remember(firstDate, weekCount, appLocale, textMeasurer, labelStyle) {
                    (0 until weekCount).mapNotNull { week ->
                        val start = firstDate.plusDays(week * 7L)
                        val month = (0..6).asSequence().map { start.plusDays(it.toLong()) }
                            .firstOrNull { it.dayOfMonth == 1 }
                        month?.let {
                            week to textMeasurer.measure(it.format(DateTimeFormatter.ofPattern("MMM", appLocale)), style = labelStyle)
                        }
                    }
                }
                val selectDate by rememberUpdatedState(onDateSelected)
                val gridDate = selectedDate?.takeIf { !it.isBefore(firstDate) && !it.isAfter(today) } ?: today
                val density = LocalDensity.current
                val cellPx = with(density) { cellSize.toPx() }
                val gapPx = with(density) { gap.toPx() }
                val labelHeightPx = with(density) { 16.dp.toPx() }
                Canvas(
                    Modifier
                        .horizontalScroll(heatmapScrollState)
                        .size(
                            width = cellSize * weekCount + gap * (weekCount - 1),
                            height = 16.dp + cellSize * 7 + gap * 7
                        )
                        .pointerInput(firstDate, today, cellPx, gapPx) {
                            detectTapGestures { point ->
                                val stride = cellPx + gapPx
                                val week = (point.x / stride).toInt()
                                val gridY = point.y - labelHeightPx - gapPx
                                val day = (gridY / stride).toInt()
                                if (point.x >= 0 && point.x % stride < cellPx && gridY >= 0 &&
                                    gridY % stride < cellPx && week in 0 until weekCount && day in 0..6
                                ) {
                                    val date = firstDate.plusDays(week * 7L + day)
                                    if (!date.isAfter(today)) selectDate(date)
                                }
                            }
                        }
                        .semantics {
                            contentDescription = gridDate.toString()
                            customActions = listOf(-1L, 1L).mapNotNull { step ->
                                val date = gridDate.plusDays(step)
                                if (date.isBefore(firstDate) || date.isAfter(today)) null
                                else CustomAccessibilityAction(date.toString()) { selectDate(date); true }
                            }
                        }
                ) {
                    val stride = cellPx + gapPx
                    for ((week, layout) in months) {
                        drawText(layout, topLeft = Offset(week * stride, 0f))
                    }
                    for (week in 0 until weekCount) {
                        for (day in 0..6) {
                            val date = firstDate.plusDays(week * 7L + day)
                            if (date.isAfter(today)) continue
                            val count = countsByDate[date] ?: 0
                            val colorIndex = when {
                                count == 0 -> 0
                                count <= 2 -> 1
                                count <= 5 -> 2
                                count <= 9 -> 3
                                else -> 4
                            }
                            val origin = Offset(week * stride, labelHeightPx + gapPx + day * stride)
                            val radius = CornerRadius(3.dp.toPx())
                            val tileSize = Size(cellPx, cellPx)
                            drawRoundRect(tileColors[colorIndex], origin, tileSize, radius)
                            if (date == selectedDate) {
                                drawRoundRect(colors.primary, origin, tileSize, radius, style = Stroke(1.5.dp.toPx()))
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Text("Less", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.width(6.dp))
                listOf(0, 1, 3, 6, 10).forEach { count ->
                    val tileColor = when (count) {
                        0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                        1 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
                        3 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.52f)
                        6 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.76f)
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Box(Modifier.padding(end = 3.dp).size(10.dp).background(tileColor, RoundedCornerShape(2.dp)))
                }
                Text("More", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun DaySummaryCard(date: LocalDate, solves: List<Solve>) {
    val appLanguage = LocalAppLanguage.current
    val appLocale = remember(appLanguage) { Locale.forLanguageTag(appLanguage) }
    val stats = remember(solves) { StatisticsCalculator.calculateSessionStats(solves) }
    val totalTime = solves.sumOf { it.timeMillis }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "${date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", appLocale))} summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                StatCell("Solves", solves.size.toString(), MaterialTheme.colorScheme.onPrimaryContainer)
                StatCell("Total time", Solve.formatMillis(totalTime), MaterialTheme.colorScheme.onPrimaryContainer)
                StatCell("Daily mean", stats.sessionMean?.let(Solve::formatMillis) ?: "-", MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

private fun Solve.localDate(): LocalDate =
    Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()

@Composable
private fun SolveTimeTrendChart(solves: List<Solve>) {
    val plotted = solves.takeLast(40).filter { it.penalty != Penalty.DNF }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Solve trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            if (plotted.size < 2) {
                Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                    Text("Complete at least two non-DNF solves to see a trend.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                val minimum = plotted.minOf { it.effectiveTimeMillis }
                val maximum = plotted.maxOf { it.effectiveTimeMillis }
                val range = (maximum - minimum).coerceAtLeast(1L).toFloat()
                val ao5Points = plotted.indices.mapNotNull { localIndex ->
                    val absoluteEnd = solves.size - plotted.size + localIndex + 1
                    if (absoluteEnd < 5) null else {
                        StatisticsCalculator.calculateAo5(solves.take(absoluteEnd))
                            ?.takeIf { it != Long.MAX_VALUE }
                    }
                }
                val gridColor = MaterialTheme.colorScheme.outlineVariant
                val singleColor = MaterialTheme.colorScheme.primary
                val averageColor = MaterialTheme.colorScheme.tertiary
                Canvas(Modifier.fillMaxWidth().height(168.dp)) {
                    val left = 10f
                    val right = size.width - 10f
                    val top = 10f
                    val bottom = size.height - 12f
                    val yRange = range.coerceAtLeast(1000f)
                    repeat(4) { row ->
                        val y = top + (bottom - top) * row / 3f
                        drawLine(gridColor, Offset(left, y), Offset(right, y), 1f)
                    }
                    fun point(index: Int, time: Long, count: Int): Offset {
                        val x = left + (right - left) * index / (count - 1).coerceAtLeast(1)
                        val y = bottom - (time - minimum).toFloat() / yRange * (bottom - top)
                        return Offset(x, y.coerceIn(top, bottom))
                    }
                    val rawPath = Path()
                    plotted.forEachIndexed { index, solve ->
                        val point = point(index, solve.effectiveTimeMillis, plotted.size)
                        if (index == 0) rawPath.moveTo(point.x, point.y) else rawPath.lineTo(point.x, point.y)
                    }
                    drawPath(rawPath, singleColor, style = Stroke(width = 3f, cap = StrokeCap.Round))

                    if (ao5Points.size > 1) {
                        val ao5Path = Path()
                        ao5Points.forEachIndexed { index, time ->
                            val point = point(index + plotted.size - ao5Points.size, time, plotted.size)
                            if (index == 0) ao5Path.moveTo(point.x, point.y) else ao5Path.lineTo(point.x, point.y)
                        }
                        drawPath(ao5Path, averageColor, style = Stroke(width = 2.5f, cap = StrokeCap.Round))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ChartLegend(MaterialTheme.colorScheme.primary, "Single")
                    ChartLegend(MaterialTheme.colorScheme.tertiary, "Ao5")
                }
            }
        }
    }
}

@Composable
private fun ChartLegend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        androidx.compose.foundation.Canvas(Modifier.size(8.dp)) { drawCircle(color) }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SessionStatsCard(stats: SessionStats, solves: List<Solve>) {
    val appLanguage = LocalAppLanguage.current
    val appLocale = remember(appLanguage) { Locale.forLanguageTag(appLanguage) }
    val metrics = listOf(
        "Solves" to stats.solveCount.toString(),
        "Mean" to (stats.sessionMean?.let(Solve::formatMillis) ?: "-"),
        "Best single" to (stats.bestSingle?.let(Solve::formatMillis) ?: "-"),
        "Worst single" to (stats.worstSingle?.let(Solve::formatMillis) ?: "-"),
        "Current Ao5" to (stats.currentAo5?.let(Solve::formatMillis) ?: "-"),
        "Best Ao5" to (stats.bestAo5?.let(Solve::formatMillis) ?: "-"),
        "Current Ao12" to (stats.currentAo12?.let(Solve::formatMillis) ?: "-"),
        "Best Ao12" to (stats.bestAo12?.let(Solve::formatMillis) ?: "-"),
        "Ao3" to (StatisticsCalculator.calculateAo3(solves)?.let(Solve::formatMillis) ?: "-"),
        "Ao100" to (StatisticsCalculator.calculateAo100(solves)?.let(Solve::formatMillis) ?: "-"),
        "Ao500" to (StatisticsCalculator.calculateAo500(solves)?.let(Solve::formatMillis) ?: "-"),
        "Ao1000" to (StatisticsCalculator.calculateAo1000(solves)?.let(Solve::formatMillis) ?: "-"),
        "Total time" to Solve.formatMillis(solves.sumOf { it.timeMillis }),
        "Average TPS" to (stats.averageTps?.let { String.format(appLocale, "%.2f", it) } ?: "-")
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Session statistics",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 700.dp) 4 else 2
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    metrics.chunked(columns).forEach { rowMetrics ->
                        Row(Modifier.fillMaxWidth()) {
                            rowMetrics.forEach { (label, value) ->
                                Box(
                                    Modifier.weight(1f).padding(vertical = 8.dp, horizontal = 3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    StatCell(label, value)
                                }
                            }
                            repeat(columns - rowMetrics.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(title: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(alpha = 0.82f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            ),
            color = color
        )
    }
}

private data class RowFormatters(val time: DateTimeFormatter, val tps: DecimalFormat)

@Composable
private fun SolveHistoryItem(
    index: Int,
    indexWidth: Dp,
    solve: Solve,
    formatters: RowFormatters,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeText = remember(solve) { solve.formattedTime() }
    val dateText = remember(solve.timestamp, formatters) { formatters.time.format(Instant.ofEpochMilli(solve.timestamp)) }
    val tpsText = remember(solve, formatters) { solve.turnsPerSecond?.let { "${formatters.tps.format(it)} TPS" } }
    val shape = remember { RoundedCornerShape(16.dp) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                PlainText(
                    text = "#$index",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.width(indexWidth),
                    maxLines = 1,
                    softWrap = false
                )
                PlainText(
                    text = timeText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    softWrap = false,
                    color = when (solve.penalty) {
                        Penalty.DNF -> MaterialTheme.colorScheme.error
                        Penalty.PLUS_TWO -> MaterialTheme.colorScheme.tertiary
                        Penalty.NONE -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                tpsText?.let { text ->
                    Box(
                        modifier = Modifier.padding(end = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        PlainText(
                            text = text,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                PlainText(
                    text = dateText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SolveDetailContent(
    solve: Solve,
    cubeAppearance: String,
    onUpdatePenalty: (Penalty) -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val appLocale = remember(appLanguage) { Locale.forLanguageTag(appLanguage) }
    val isTablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    val scrambleImageWidthFraction = if (isTablet) 0.45f else 0.75f
    val replayMoves = remember(solve.id, solve.reconstruction) {
        solve.reconstruction.orEmpty().split("\\s+".toRegex()).mapNotNull(CubeMove::fromNotation)
    }
    var replayCube by remember(solve.id, solve.scramble) {
        mutableStateOf(VirtualCube().apply { applyScramble(solve.scramble) })
    }
    var replayIndex by remember(solve.id) { mutableIntStateOf(0) }
    var isReplaying by remember(solve.id) { mutableStateOf(false) }
    var show2DScramble by remember(solve.id) { mutableStateOf(false) }
    var replayAnimation by remember(solve.id) { mutableStateOf<CubeTurnAnimation?>(null) }

    LaunchedEffect(isReplaying, solve.id) {
        while (isReplaying && replayIndex < replayMoves.size) {
            val move = replayMoves[replayIndex]
            val before = replayCube.clone()
            replayAnimation = CubeTurnAnimation(replayIndex.toLong() + 1L, before.clone(), move)
            before.applyMove(move)
            replayCube = before
            replayIndex++
            delay(340)
        }
        if (replayIndex >= replayMoves.size) isReplaying = false
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 760.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        // Time & Date
        Text(
            text = solve.formattedTime(),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        val fullDate = SimpleDateFormat("MMM d, yyyy  HH:mm:ss", appLocale).format(Date(solve.timestamp))
        Text(
            text = fullDate,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Penalty Selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Penalty.entries.forEach { p ->
                val selected = solve.penalty == p
                FilledTonalButton(
                    onClick = { onUpdatePenalty(p) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    colors = if (selected) {
                        androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    } else androidx.compose.material3.ButtonDefaults.filledTonalButtonColors()
                ) {
                    Text(p.name.replace("_", " "))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Scramble section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Scramble", style = MaterialTheme.typography.labelMedium)
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Scramble", solve.scramble))
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = localize("Copy Scramble", LocalAppLanguage.current), modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = solve.scramble,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
                )
                if (solve.reconstruction == null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    WcaScrambleImages(
                        eventId = solve.eventId,
                        scramble = solve.scramble,
                        renderScale = 4f,
                        modifier = Modifier
                            .fillMaxWidth(scrambleImageWidthFraction)
                            .widthIn(max = if (isTablet) 300.dp else 265.dp)
                            .height(if (isTablet) 180.dp else 195.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        // Reconstruction (if smart cube was used)
        solve.reconstruction?.let { reco ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Reconstruction (${solve.moveCount} moves • ${String.format("%.2f", solve.turnsPerSecond ?: 0.0)} TPS)",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = !show2DScramble,
                            onClick = { show2DScramble = false },
                            label = { Text("3D reconstruction") }
                        )
                        Spacer(Modifier.width(8.dp))
                        FilterChip(
                            selected = show2DScramble,
                            onClick = { isReplaying = false; show2DScramble = true },
                            label = { Text("2D scramble") }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (show2DScramble) {
                        WcaScrambleImages(
                            eventId = solve.eventId,
                            scramble = solve.scramble,
                            renderScale = 4f,
                            modifier = Modifier
                                .fillMaxWidth(scrambleImageWidthFraction)
                                .widthIn(max = if (isTablet) 300.dp else 265.dp)
                                .height(if (isTablet) 180.dp else 195.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                    } else {
                        Text(
                            text = reco,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        VirtualCubeView(
                            virtualCube = replayCube,
                            animation = replayAnimation,
                            appearance = cubeAppearance,
                            modifier = Modifier.fillMaxWidth(0.55f).align(Alignment.CenterHorizontally)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                if (replayIndex >= replayMoves.size) {
                                    replayCube = VirtualCube().apply { applyScramble(solve.scramble) }
                                    replayIndex = 0
                                    replayAnimation = null
                                }
                                isReplaying = !isReplaying
                            }, enabled = replayMoves.isNotEmpty()) {
                                Icon(
                                    imageVector = if (isReplaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isReplaying) "Pause replay" else "Play replay"
                                )
                            }
                            IconButton(onClick = {
                                isReplaying = false
                                replayCube = VirtualCube().apply { applyScramble(solve.scramble) }
                                replayIndex = 0
                                replayAnimation = null
                            }, enabled = replayMoves.isNotEmpty()) {
                                Icon(Icons.Default.Replay, contentDescription = localize("Restart replay", LocalAppLanguage.current))
                            }
                            Text(
                                "$replayIndex / ${replayMoves.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Keep delete below the replay area so the solve detail can be reviewed first.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onShare,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share")
            }

        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Delete solve")
        }
    }
}

private fun shareSolve(context: Context, solve: Solve) {
    val text = buildString {
        append("Cubyy Speedcube Solve\n")
        append("Time: ${solve.formattedTime()}\n")
        solve.turnsPerSecond?.let {
            append("Moves: ${solve.moveCount} (${String.format("%.2f", it)} TPS)\n")
        }
        append("Scramble: ${solve.scramble}\n")
        solve.reconstruction?.let {
            append("Reconstruction: $it\n")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share Solve"))
}

