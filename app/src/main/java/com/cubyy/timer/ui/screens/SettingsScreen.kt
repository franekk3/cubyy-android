package com.cubyy.timer.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import com.cubyy.timer.ui.localization.Text
import com.cubyy.timer.ui.localization.LocalAppLanguage
import com.cubyy.timer.ui.localization.localize
import com.cubyy.timer.ui.localization.supportedLanguages
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Rotate90DegreesCw
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.window.DialogProperties
import com.cubyy.timer.data.wallpaperFor
import com.cubyy.timer.data.SettingsRepository
import com.cubyy.timer.data.SolveRepository
import com.cubyy.timer.data.CsTimerImportSummary
import com.cubyy.timer.data.CsTimerBackup
import com.cubyy.timer.data.CsTimerBackupImport
import com.cubyy.timer.data.FullAppBackup
import com.cubyy.timer.data.FullAppBackupDocument
import com.cubyy.timer.smartcube.SmartCubeManager
import com.cubyy.timer.smartcube.model.VirtualCube
import com.cubyy.timer.scramble.WcaEvent
import com.cubyy.timer.ui.components.VirtualCubeView
import com.cubyy.timer.ui.components.ScrollToTopButton
import com.cubyy.timer.ui.components.WallpaperImage
import com.cubyy.timer.ui.theme.fontFamilyFor
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    solveRepository: SolveRepository,
    smartCubeManager: SmartCubeManager,
    rootRequest: Int,
    dataActionsEnabled: Boolean,
    onDataCleared: () -> Unit
) {
    val isTablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    val settings by settingsRepository.settings.collectAsState()
    val sessions by solveRepository.sessions.collectAsState()
    val solves by solveRepository.solves.collectAsState()
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<SettingsCategory?>(null) }
    val pageListStates = remember { mutableMapOf<SettingsCategory?, LazyListState>() }
    val settingsListState = pageListStates.getOrPut(selectedCategory) { LazyListState() }
    val coroutineScope = rememberCoroutineScope()
    var showCustomColorDialog by remember { mutableStateOf(false) }
    var customHue by remember { mutableStateOf(210f) }
    var customSaturation by remember { mutableStateOf(0.75f) }
    var customBrightness by remember { mutableStateOf(0.85f) }
    var customHexInput by remember { mutableStateOf("") }
    LaunchedEffect(settings.colorTheme) {
        customHexInput = parseCustomColor(settings.colorTheme)?.toHexString().orEmpty()
    }
    LaunchedEffect(rootRequest) {
        selectedCategory = null
        pageListStates.getOrPut(null) { LazyListState() }.scrollToItem(0)
    }
    var pendingImport by remember { mutableStateOf<CsTimerBackupImport?>(null) }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }
    var pendingFullBackup by remember { mutableStateOf<FullAppBackupDocument?>(null) }
    var backupMessage by remember { mutableStateOf<String?>(null) }
    var pendingDataAction by remember { mutableStateOf<String?>(null) }
    var dataActionMessage by remember { mutableStateOf<String?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showWallpaperDialog by remember { mutableStateOf(false) }
    var showWallpaperSliders by remember { mutableStateOf(false) }
    var wallpaperLandscape by remember { mutableStateOf(false) }
    var selectedExportSessionIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val exportableSessions = remember(sessions, solves) {
        sessions.filter { session -> solves.any { it.sessionId == session.id } }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { writer ->
                    writer.write(solveRepository.exportCsTimerBackup(selectedExportSessionIds))
                } ?: error("Could not open the selected file.")
            }.onSuccess {
                backupMessage = "csTimer backup exported."
            }.onFailure {
                backupMessage = "Export failed: ${it.message ?: "unknown error"}"
            }
        }
    }

    val fullBackupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = FullAppBackup.export(settingsRepository, solveRepository, smartCubeManager)
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(json) }
                    ?: error("Could not open the selected file.")
            }.onSuccess {
                backupMessage = "Full app backup exported."
            }.onFailure {
                backupMessage = "Full backup export failed: ${it.message ?: "unknown error"}"
            }
        }
    }

    val fullBackupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: error("Could not read the selected file.")
                FullAppBackup.parse(json, settingsRepository, solveRepository)
            }.onSuccess { pendingFullBackup = it }
                .onFailure { backupMessage = "Full backup restore failed: ${it.message ?: "invalid backup file"}" }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: error("Could not read the selected file.")
                json to CsTimerBackup.parse(json)
            }.onSuccess { (json, backup) ->
                val hasNameCollision = backup.sessions.any { incoming ->
                    sessions.any { it.eventId == incoming.eventId && it.name == incoming.name }
                }
                if (hasNameCollision) {
                    pendingImport = backup
                    pendingImportJson = json
                } else {
                    backupMessage = solveRepository.importCsTimerBackup(json, mergeMatchingSessions = true).toMessage()
                }
            }.onFailure {
                backupMessage = "Import failed: ${it.message ?: "invalid csTimer backup"}"
            }
        }
    }

    val wallpaperLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            settingsRepository.updateWallpaper(wallpaperLandscape, uri.toString())
        }
    }

    fun importBackup(json: String, merge: Boolean) {
        runCatching {
            solveRepository.importCsTimerBackup(json, mergeMatchingSessions = merge)
        }.onSuccess { backupMessage = it.toMessage() }
            .onFailure { backupMessage = "Import failed: ${it.message ?: "unknown error"}" }
        pendingImport = null
        pendingImportJson = null
    }

    val systemBackEnabled = selectedCategory != null && !showCustomColorDialog &&
        !showWallpaperDialog && !showExportDialog && pendingImport == null && pendingFullBackup == null && backupMessage == null && pendingDataAction == null && dataActionMessage == null
    BackHandler(enabled = systemBackEnabled) {
        selectedCategory = null
        coroutineScope.launch { pageListStates[null]?.scrollToItem(0) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    AnimatedContent(
        targetState = selectedCategory,
        transitionSpec = {
            val enteringCategory = targetState != null
            (fadeIn(tween(135)) + slideInHorizontally(tween(165)) { if (enteringCategory) it / 14 else -it / 14 }) togetherWith
                (fadeOut(tween(95)) + slideOutHorizontally(tween(120)) { if (enteringCategory) -it / 14 else it / 14 })
        },
        modifier = Modifier
            .widthIn(max = 1000.dp)
            .fillMaxSize()
            .align(Alignment.TopCenter),
        label = "Settings category transition"
    ) { displayedCategory ->
    val displayedListState = pageListStates.getOrPut(displayedCategory) { LazyListState() }
    LazyColumn(
        state = displayedListState,
        contentPadding = PaddingValues(bottom = 104.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            if (displayedCategory == null) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Choose a category to customize your timer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = {
                        selectedCategory = null
                        coroutineScope.launch { settingsListState.scrollToItem(0) }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("All sections")
                    }
                    Column {
                        Text(
                            text = displayedCategory!!.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = displayedCategory!!.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (displayedCategory == null) {
            SettingsCategory.entries.forEach { category ->
                item(key = "settings-category-${category.name}") {
                    SettingsCategoryCard(category) {
                        selectedCategory = category
                        coroutineScope.launch { settingsListState.scrollToItem(0) }
                    }
                }
            }
        }

        // Only the selected category's setting groups are added to the list.
        if (displayedCategory == SettingsCategory.GENERAL)
        item {
            SettingSectionHeader("Language")
            LanguageSettingCard(
                languageCode = settings.language,
                onLanguageSelected = settingsRepository::updateLanguage
            )
        }

        if (displayedCategory == SettingsCategory.GENERAL)
        item {
            SettingSectionHeader("Timer & Inspection")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SettingToggleRow(
                        title = "WCA Inspection",
                        subtitle = "15-second countdown with haptic cues at 8s and 12s",
                        checked = settings.inspectionEnabled,
                        onCheckedChange = { settingsRepository.updateInspection(it) }
                    )

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hold-to-Start Duration",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${String.format(java.util.Locale.ROOT, "%.2f", settings.holdToStartMillis / 1000f)}s",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "Time to hold before the timer becomes ready (0.15–0.75s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = settings.holdToStartMillis.toFloat(),
                            onValueChange = { settingsRepository.updateHoldMillis(it.toLong()) },
                            valueRange = 150f..750f,
                            steps = 11
                        )
                    }

                    SettingToggleRow(
                        title = "Haptic Feedback",
                        subtitle = "Vibrate when ready, during inspection, and on solve stop",
                        checked = settings.hapticFeedback,
                        onCheckedChange = { settingsRepository.updateHaptic(it) }
                    )

                    SettingToggleRow(
                        title = "Hide timer while solving",
                        subtitle = "Hide the time display during a solve",
                        checked = settings.hideTimerDuringSolve,
                        onCheckedChange = settingsRepository::updateHideTimerDuringSolve
                    )
                }
            }
        }

        if (displayedCategory == SettingsCategory.WIDGETS)
        item {
            TimerWidgetSettings(
                widgets = settings.timerWidgets,
                onChange = settingsRepository::updateTimerWidget,
                onMove = settingsRepository::moveTimerWidget,
                onReset = settingsRepository::resetTimerWidgets
            )
        }

        if (displayedCategory == SettingsCategory.BEHAVIOR)
        item {
            SettingSectionHeader("Navigation")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    SettingToggleRow(
                        title = "Swipe to change tabs",
                        subtitle = "Swipe along the navigation bar to switch tabs",
                        checked = settings.navigationSwipeEnabled,
                        onCheckedChange = settingsRepository::updateNavigationSwipe
                    )
                }
            }
        }

        if (displayedCategory == SettingsCategory.BEHAVIOR)
        item {
            SettingSectionHeader("Smart Cube Automation")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SettingToggleRow(
                        title = "Auto-Start on First Turn",
                        subtitle = "Starts on the first solve turn after the scramble is complete",
                        checked = settings.smartCubeAutoStart,
                        onCheckedChange = { settingsRepository.updateSmartAutoStart(it) }
                    )

                    SettingToggleRow(
                        title = "Auto-Stop on Solved",
                        subtitle = "Instantly stops the timer the exact moment the cube is solved",
                        checked = settings.smartCubeAutoStop,
                        onCheckedChange = { settingsRepository.updateSmartAutoStop(it) }
                    )
                }
            }
        }

        if (displayedCategory == SettingsCategory.DATA)
        item {
            SettingSectionHeader("Full App Backup")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Back up or restore all sessions, solves, settings, wallpapers, and the saved smart cube.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { fullBackupExportLauncher.launch("Cubyy-full-backup.json") },
                            modifier = Modifier.weight(1f)
                        ) { Text("Backup all") }
                        OutlinedButton(
                            onClick = { fullBackupImportLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Restore") }
                    }
                }
            }
        }

        if (displayedCategory == SettingsCategory.DATA)
        item {
            SettingSectionHeader("Session Backups")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Import csTimer backups or export selected sessions that contain solves.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                selectedExportSessionIds = exportableSessions.mapTo(mutableSetOf()) { it.id }
                                showExportDialog = true
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Export") }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Import") }
                    }
                }
            }
        }

        if (displayedCategory == SettingsCategory.DATA)
        item {
            SettingSectionHeader("Data management")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Restore all app preferences to their defaults. Your solves and sessions are kept.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = { pendingDataAction = "settings" }, enabled = dataActionsEnabled,
                        modifier = Modifier.fillMaxWidth()) { Text("Reset settings") }
                    Text("Delete all solves, sessions, preferences, wallpapers and the saved device from Cubyy.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { pendingDataAction = "all" }, enabled = dataActionsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )) { Text("Delete all data") }
                    if (!dataActionsEnabled) {
                        Text("Stop the timer before changing app data.", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Appearance category contains the cube preview, theme controls, and wallpaper.
        if (displayedCategory == SettingsCategory.APPEARANCE)
        item {
            SettingSectionHeader("3D Cube Appearance")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CubeAppearanceOption(
                    title = "Classic",
                    description = "Black body with colored stickers",
                    appearance = "CLASSIC",
                    selected = settings.cubeAppearance == "CLASSIC",
                    onSelect = { settingsRepository.updateCubeAppearance("CLASSIC") },
                    isTablet = isTablet,
                    modifier = Modifier.weight(1f)
                )
                CubeAppearanceOption(
                    title = "Stickerless",
                    description = "Rounded colored cubies",
                    appearance = "STICKERLESS",
                    selected = settings.cubeAppearance == "STICKERLESS",
                    onSelect = { settingsRepository.updateCubeAppearance("STICKERLESS") },
                    isTablet = isTablet,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Section: Appearance & Theme
        if (displayedCategory == SettingsCategory.APPEARANCE)
        item {
            SettingSectionHeader("Appearance & Theme")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    InterfaceScaleSetting(settings.interfaceScale, settingsRepository::updateInterfaceScale)
                    SettingToggleRow(
                        title = "Show scramble preview",
                        subtitle = "Display the puzzle diagram beside timer widgets",
                        checked = settings.showScramblePreview,
                        onCheckedChange = settingsRepository::updateShowScramblePreview
                    )
                    Text("Scramble preview position", style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold)
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        listOf("LEFT" to "Left", "CENTER" to "Center", "RIGHT" to "Right").forEachIndexed { index, (position, label) ->
                            SegmentedButton(
                                selected = settings.scramblePreviewPosition == position,
                                onClick = { settingsRepository.updatePreviewPosition(position) },
                                shape = SegmentedButtonDefaults.itemShape(index, 3)
                            ) { Text(label) }
                        }
                    }
                    ScaleSetting(
                        title = "Scramble preview size",
                        value = settings.scramblePreviewScale,
                        valueRange = 0.7f..1.4f,
                        onValueChange = settingsRepository::updatePreviewScale
                    )
                    ScaleSetting(
                        title = "GAN timer graphic size",
                        value = settings.ganTimerScale,
                        valueRange = 0.7f..1.3f,
                        onValueChange = settingsRepository::updateGanTimerScale
                    )
                    ScaleSetting(
                        title = "3D cube size",
                        value = settings.cubeScale,
                        valueRange = 0.7f..1.3f,
                        onValueChange = settingsRepository::updateCubeScale
                    )
                    ScaleSetting(
                        title = "Scramble text size",
                        value = settings.scrambleFontScale,
                        valueRange = 0.75f..1.5f,
                        onValueChange = settingsRepository::updateScrambleFontScale
                    )
                    ScaleSetting(
                        title = "Solve time text size",
                        value = settings.timerFontScale,
                        valueRange = 0.75f..1.5f,
                        onValueChange = settingsRepository::updateTimerFontScale
                    )
                    FontSetting(
                        title = "App font",
                        selected = settings.appFont,
                        options = listOf(
                            "SANS" to "Sans",
                            "SERIF" to "Serif",
                            "MONO" to "Monospace",
                            "CURSIVE" to "Cursive"
                        ),
                        onSelect = settingsRepository::updateAppFont
                    )
                    FontSetting(
                        title = "Timer font",
                        selected = settings.timerFont,
                        options = listOf(
                            "APP" to "Match app",
                            "SANS" to "Sans",
                            "SERIF" to "Serif",
                            "MONO" to "Monospace",
                            "CURSIVE" to "Cursive"
                        ),
                        onSelect = settingsRepository::updateTimerFont
                    )
                    Text(
                        text = "Theme Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Material You dynamic colors adapt to your Android wallpaper",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val themeModes = listOf("SYSTEM" to "System", "DARK" to "Dark", "LIGHT" to "Light")
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        themeModes.forEachIndexed { index, (mode, label) ->
                            SegmentedButton(
                                selected = settings.themeMode == mode,
                                onClick = { settingsRepository.updateTheme(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = themeModes.size)
                            ) {
                                Text(label)
                            }
                        }
                    }
                    Text(
                        text = "Color Theme",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Choose a palette or create your own accent color.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val colorThemes = listOf(
                        Triple("DYNAMIC", "Dynamic", MaterialTheme.colorScheme.primary),
                        Triple("BLUE", "Blue", Color(0xFF3D6FD5)),
                        Triple("GREEN", "Green", Color(0xFF27845A)),
                        Triple("YELLOW", "Yellow", Color(0xFFA38300)),
                        Triple("RED", "Red", Color(0xFFBA1B1B)),
                        Triple("CUSTOM", "Custom", parseCustomColor(settings.colorTheme)
                            ?: Color.hsv(customHue, customSaturation, customBrightness))
                    )
                    val defaultCustomPickerColor = MaterialTheme.colorScheme.primary
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        colorThemes.chunked(2).forEach { rowOptions ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowOptions.forEach { (theme, label, swatch) ->
                                    if (theme == "CUSTOM") {
                                        ColorThemeOptionCard(
                                            title = parseCustomColor(settings.colorTheme)?.toHexString() ?: "Custom",
                                            swatch = swatch,
                                            selected = settings.colorTheme.startsWith("CUSTOM:"),
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                val initialColor = parseCustomColor(settings.colorTheme)
                                                    ?: defaultCustomPickerColor
                                                val hsv = FloatArray(3)
                                                android.graphics.Color.colorToHSV(initialColor.toArgb(), hsv)
                                                customHue = hsv[0]
                                                customSaturation = hsv[1]
                                                customBrightness = hsv[2]
                                                customHexInput = initialColor.toHexString()
                                                showCustomColorDialog = true
                                            }
                                        )
                                    } else {
                                        ColorThemeOptionCard(
                                            title = label,
                                            swatch = swatch,
                                            selected = settings.colorTheme == theme,
                                            modifier = Modifier.weight(1f),
                                            onClick = { settingsRepository.updateColorTheme(theme) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (displayedCategory == SettingsCategory.APPEARANCE)
        item {
            SettingSectionHeader("Wallpaper")
            val hasWallpaper = settings.portraitWallpaperUri != null || settings.landscapeWallpaperUri != null
            Card(
                onClick = { showWallpaperDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val thumbnailLandscape = settings.portraitWallpaperUri == null
                    val thumbnailUri = settings.portraitWallpaperUri ?: settings.landscapeWallpaperUri
                    if (thumbnailUri != null) {
                        Box(Modifier.width(64.dp).height(64.dp).clip(RoundedCornerShape(8.dp))) {
                            WallpaperImage(
                                thumbnailUri,
                                if (thumbnailLandscape) settings.landscapeWallpaperScale else settings.portraitWallpaperScale,
                                if (thumbnailLandscape) settings.landscapeWallpaperOffsetX else settings.portraitWallpaperOffsetX,
                                if (thumbnailLandscape) settings.landscapeWallpaperOffsetY else settings.portraitWallpaperOffsetY,
                                Modifier.fillMaxSize(),
                                if (thumbnailLandscape) settings.landscapeWallpaperRotation.toFloat() else settings.portraitWallpaperRotation.toFloat()
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Set app wallpaper", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (hasWallpaper) "Wallpaper configured" else "No custom wallpaper",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("Edit", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (displayedCategory == SettingsCategory.ABOUT)
        item {
            SettingSectionHeader("About Cubyy")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Cubyy - Speedcubing Timer v1.3",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Cubyy is a speedcubing timer with session statistics, WCA scrambles and smart cube integration. Customize your timer and keep your progress in one place.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/franekk3/cubyy-android")
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            painter = painterResource(com.cubyy.timer.R.drawable.ic_github),
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("View project on GitHub")
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://cubyy.franekk3.workers.dev"))) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Visit Cubyy website") }
                }
            }
        }
        if (displayedCategory == SettingsCategory.ABOUT)
        item {
            SettingSectionHeader("Device support")
            HardwareSupportSection()
        }

    }
    }
    ScrollToTopButton(
        visible = settingsListState.firstVisibleItemIndex > 1,
        onClick = { coroutineScope.launch { settingsListState.animateScrollToItem(0) } },
        modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
    )

    if (showCustomColorDialog) {
        val previewColor = parseHexColor(customHexInput) ?: Color.hsv(customHue, customSaturation, customBrightness)
        AlertDialog(
            onDismissRequest = { showCustomColorDialog = false },
            title = { Text("Choose custom color") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = previewColor
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            val hexTextColor = if (previewColor.luminance() > 0.48f) Color.Black else Color.White
                            BasicTextField(
                                value = customHexInput,
                                onValueChange = { input ->
                                    customHexInput = input.uppercase(java.util.Locale.ROOT).filterIndexed { index, char ->
                                        (char == '#' && index == 0) || char in '0'..'9' || char in 'A'..'F'
                                    }.take(7)
                                    parseHexColor(customHexInput)?.let { color ->
                                        val hsv = FloatArray(3)
                                        android.graphics.Color.colorToHSV(color.toArgb(), hsv)
                                        customHue = hsv[0]
                                        customSaturation = hsv[1]
                                        customBrightness = hsv[2]
                                    }
                                },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.titleMedium.copy(
                                    color = hexTextColor,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                ),
                                cursorBrush = SolidColor(hexTextColor),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.Center) { innerTextField() }
                                }
                            )
                        }
                    }
                    Text("Hue · ${customHue.toInt()}°", style = MaterialTheme.typography.labelLarge)
                    Slider(value = customHue, onValueChange = {
                        customHue = it
                        customHexInput = Color.hsv(it, customSaturation, customBrightness).toHexString()
                    }, valueRange = 0f..360f)
                    Text("Saturation · ${(customSaturation * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                    Slider(value = customSaturation, onValueChange = {
                        customSaturation = it
                        customHexInput = Color.hsv(customHue, it, customBrightness).toHexString()
                    }, valueRange = 0f..1f)
                    Text("Brightness · ${(customBrightness * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                    Slider(value = customBrightness, onValueChange = {
                        customBrightness = it
                        customHexInput = Color.hsv(customHue, customSaturation, it).toHexString()
                    }, valueRange = 0.2f..1f)
                }
            },
            confirmButton = {
                Button(onClick = {
                    settingsRepository.updateColorTheme("CUSTOM:${previewColor.toHexString()}")
                    showCustomColorDialog = false
                }, enabled = parseHexColor(customHexInput) != null) { Text("Apply color") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomColorDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showWallpaperDialog) {
        val selectedUri = if (wallpaperLandscape) settings.landscapeWallpaperUri else settings.portraitWallpaperUri
        val fallbackUri = if (wallpaperLandscape) settings.portraitWallpaperUri else settings.landscapeWallpaperUri
        val transform = settings.wallpaperFor(wallpaperLandscape)
        val previewUri = transform.uri
        val scale = transform.scale
        val offsetX = transform.offsetX
        val offsetY = transform.offsetY
        val rotation = transform.rotation
        val savedOverlayAlpha = transform.overlayAlpha
        val defaultOverlayAlpha = when (settings.themeMode) {
            "DARK" -> 0.46f
            "LIGHT" -> 0.58f
            else -> if (isSystemInDarkTheme()) 0.46f else 0.58f
        }
        val overlayAlpha = if (savedOverlayAlpha >= 0f) savedOverlayAlpha else defaultOverlayAlpha
        var previewImageDimensions by remember(previewUri) { mutableStateOf<Pair<Int, Int>?>(null) }
        val imageDimensionsCallback: (Int, Int) -> Unit = remember(previewUri) {
            { width, height -> previewImageDimensions = width to height }
        }
        val screenWidth = LocalConfiguration.current.screenWidthDp.toFloat()
        val screenHeight = LocalConfiguration.current.screenHeightDp.toFloat()
        val landscapeScreenAspect = maxOf(screenWidth / screenHeight, screenHeight / screenWidth)
        val frameAspect = if (wallpaperLandscape) landscapeScreenAspect else 1f / landscapeScreenAspect
        val imageAspect = previewImageDimensions?.let { (width, height) ->
            if (rotation % 180 != 0) height.toFloat() / width else width.toFloat() / height
        }
        val fillScale = imageAspect?.let { maxOf(it / frameAspect, frameAspect / it) }
        val panFactor = maxOf(kotlin.math.abs(scale - 1f), 0.25f)
        val widthCoverage = imageAspect?.let { if (it > frameAspect) scale else scale * it / frameAspect }
        val heightCoverage = imageAspect?.let { if (it > frameAspect) scale * frameAspect / it else scale }
        val fillsScreen = widthCoverage != null && heightCoverage != null &&
            widthCoverage >= 1f && heightCoverage >= 1f &&
            kotlin.math.abs(offsetX) <= (widthCoverage - 1f) / panFactor &&
            kotlin.math.abs(offsetY) <= (heightCoverage - 1f) / panFactor
        val currentScale by rememberUpdatedState(scale)
        val currentOffsetX by rememberUpdatedState(offsetX)
        val currentOffsetY by rememberUpdatedState(offsetY)
        val updateTransform by rememberUpdatedState<(Float, Float, Float) -> Unit> { nextScale, nextX, nextY ->
            settingsRepository.updateWallpaperTransform(wallpaperLandscape, nextScale, nextX, nextY)
        }
        AlertDialog(
            modifier = Modifier.fillMaxWidth(0.94f).widthIn(max = 720.dp),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            onDismissRequest = {
                showWallpaperDialog = false
                showWallpaperSliders = false
            },
            title = { Text("Set app wallpaper") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Choose an image, GIF or video for both orientations or set each separately.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val orientations = listOf("Portrait" to false, "Landscape" to true)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        orientations.forEachIndexed { index, (label, landscape) ->
                            SegmentedButton(
                                selected = wallpaperLandscape == landscape,
                                onClick = { wallpaperLandscape = landscape },
                                shape = SegmentedButtonDefaults.itemShape(index, orientations.size)
                            ) { Text(label) }
                        }
                    }
                    Text(
                        if (wallpaperLandscape) "LANDSCAPE SCREEN" else "PORTRAIT SCREEN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val previewHeight = minOf(
                            if (wallpaperLandscape) 220.dp else 360.dp,
                            maxWidth / frameAspect
                        )
                        val previewWidth = previewHeight * frameAspect
                        Box(
                            modifier = Modifier
                                .width(previewWidth)
                                .height(previewHeight)
                                .align(Alignment.Center)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                                .pointerInput(wallpaperLandscape, rotation) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        val nextScale = (currentScale * zoom).coerceIn(0.35f, 6f)
                                        val gesturePanFactor = maxOf(kotlin.math.abs(nextScale - 1f), 0.25f)
                                        val maxPanX = size.width * gesturePanFactor / 2f
                                        val maxPanY = size.height * gesturePanFactor / 2f
                                        val nextX = if (maxPanX > 0f) currentOffsetX + pan.x / maxPanX else currentOffsetX
                                        val nextY = if (maxPanY > 0f) currentOffsetY + pan.y / maxPanY else currentOffsetY
                                        updateTransform(nextScale, nextX, nextY)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (previewUri != null) {
                                WallpaperImage(
                                    previewUri,
                                    scale,
                                    offsetX,
                                    offsetY,
                                    Modifier.fillMaxSize(),
                                    rotation.toFloat(),
                                    imageDimensionsCallback
                                )
                                Box(
                                    Modifier.fillMaxSize().background(
                                        MaterialTheme.colorScheme.background.copy(alpha = overlayAlpha)
                                    )
                                )
                            } else {
                                Text("No wallpaper selected", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = if (fillsScreen) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            when {
                                previewUri == null -> "Choose an image to preview its screen fit."
                                imageAspect == null -> "Loading image preview..."
                                fillsScreen -> "Fills the screen"
                                else -> "Margins are visible · the full image is fitted"
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (fillsScreen) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = scale == 1f && offsetX == 0f && offsetY == 0f,
                            onClick = {
                                settingsRepository.updateWallpaperTransform(wallpaperLandscape, 1f, 0f, 0f)
                            },
                            enabled = fillScale != null,
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) { Text("Fit whole image") }
                        SegmentedButton(
                            selected = fillsScreen,
                            onClick = {
                                settingsRepository.updateWallpaperTransform(
                                    wallpaperLandscape,
                                    fillScale?.coerceIn(0.35f, 6f) ?: 1f,
                                    0f,
                                    0f
                                )
                            },
                            enabled = fillScale != null,
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) { Text("Fill screen") }
                    }
                    WallpaperScaleSetting("Background tint", overlayAlpha, 0f..0.85f) {
                        settingsRepository.updateWallpaperOverlay(wallpaperLandscape, it)
                    }
                    if (savedOverlayAlpha >= 0f) {
                        TextButton(
                            onClick = { settingsRepository.updateWallpaperOverlay(wallpaperLandscape, null) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Reset to theme default")
                        }
                    }
                    Text(
                        "Pinch to zoom · drag to reposition",
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { settingsRepository.rotateWallpaperClockwise(wallpaperLandscape) },
                            enabled = previewUri != null,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Rotate90DegreesCw, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Rotate 90°")
                        }
                        OutlinedButton(
                            onClick = { showWallpaperSliders = !showWallpaperSliders },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (showWallpaperSliders) "Hide" else "Sliders")
                        }
                    }
                    if (selectedUri == null && fallbackUri != null) {
                        Text(
                            "Using the ${if (wallpaperLandscape) "portrait" else "landscape"} image, cropped for this orientation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { wallpaperLauncher.launch(arrayOf("image/*", "video/*")) },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (selectedUri == null) "Choose media" else "Change media") }
                        if (previewUri != null) {
                            OutlinedButton(
                                onClick = { settingsRepository.removeAllWallpapers() },
                                modifier = Modifier.weight(1f)
                            ) { Text("Remove wallpapers") }
                        }
                    }
                    if (showWallpaperSliders) {
                        WallpaperScaleSetting("Zoom", scale, 0.35f..6f) {
                            settingsRepository.updateWallpaperTransform(wallpaperLandscape, it, offsetX, offsetY)
                        }
                        WallpaperScaleSetting("Horizontal position", offsetX, -1f..1f) {
                            settingsRepository.updateWallpaperTransform(wallpaperLandscape, scale, it, offsetY)
                        }
                        WallpaperScaleSetting("Vertical position", offsetY, -1f..1f) {
                            settingsRepository.updateWallpaperTransform(wallpaperLandscape, scale, offsetX, it)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showWallpaperDialog = false
                    showWallpaperSliders = false
                }) { Text("Done") }
            }
        )
    }

    if (showExportDialog) {
        val allIds = exportableSessions.mapTo(mutableSetOf()) { it.id }
        val allSelected = allIds.isNotEmpty() && selectedExportSessionIds.containsAll(allIds)
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Choose sessions to export") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = {
                            selectedExportSessionIds = if (allSelected) emptySet() else allIds
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (allSelected) "Deselect all" else "Select all") }
                    if (exportableSessions.isEmpty()) {
                        Text("There are no sessions with solves to export.")
                    }
                    exportableSessions.forEach { session ->
                        val count = solves.count { it.sessionId == session.id }
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                selectedExportSessionIds = if (session.id in selectedExportSessionIds) {
                                    selectedExportSessionIds - session.id
                                } else selectedExportSessionIds + session.id
                            },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = session.id in selectedExportSessionIds,
                                onCheckedChange = { checked ->
                                    selectedExportSessionIds = if (checked) selectedExportSessionIds + session.id
                                    else selectedExportSessionIds - session.id
                                }
                            )
                            Column {
                                Text("${session.event.label} · ${session.name}")
                                Text("$count solves", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = selectedExportSessionIds.isNotEmpty(),
                    onClick = {
                        showExportDialog = false
                        exportLauncher.launch("Cubyy-csTimer-backup.json")
                    }
                ) { Text("Export") }
            },
            dismissButton = { TextButton(onClick = { showExportDialog = false }) { Text("Cancel") } }
        )
    }

    pendingDataAction?.let { action ->
        val deleteAll = action == "all"
        AlertDialog(
            onDismissRequest = { pendingDataAction = null },
            title = { Text(if (deleteAll) "Delete all data?" else "Reset settings?") },
            text = {
                Text(if (deleteAll)
                    "This permanently deletes all solves, sessions, settings, wallpapers and the saved device from Cubyy. Exported backups and original wallpaper files are kept."
                else "All app preferences will return to their defaults. Your solves and sessions will be kept.")
            },
            confirmButton = {
                Button(
                    enabled = dataActionsEnabled,
                    onClick = {
                        if (dataActionsEnabled) {
                            runCatching {
                                if (deleteAll) {
                                    smartCubeManager.stopScan()
                                    smartCubeManager.disconnect()
                                    smartCubeManager.restoreConnectionBackupData(org.json.JSONObject())
                                    solveRepository.clearAllData()
                                    onDataCleared()
                                }
                                settingsRepository.resetToDefaults(restartSetup = deleteAll)
                            }.onSuccess {
                                if (!deleteAll) dataActionMessage = "Settings reset. Solves and sessions were kept."
                            }.onFailure {
                                dataActionMessage = "Could not complete the data action."
                            }
                            pendingDataAction = null
                        }
                    },
                    colors = if (deleteAll) androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ) else androidx.compose.material3.ButtonDefaults.buttonColors()
                ) { Text(if (deleteAll) "Delete all data" else "Reset settings") }
            },
            dismissButton = { TextButton(onClick = { pendingDataAction = null }) { Text("Cancel") } }
        )
    }

    dataActionMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { dataActionMessage = null },
            title = { Text("Data management") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { dataActionMessage = null }) { Text("Done") } }
        )
    }

    pendingFullBackup?.let { fullBackup ->
        AlertDialog(
            onDismissRequest = { pendingFullBackup = null },
            title = { Text("Restore full app backup?") },
            text = {
                Text(
                    "This replaces the current sessions, solves, app settings, wallpapers, and saved smart cube with the contents of this backup. " +
                        "It contains ${fullBackup.solveData.sessions.size} sessions and ${fullBackup.solveData.solves.size} solves."
                )
            },
            confirmButton = {
                Button(onClick = {
                    runCatching {
                        settingsRepository.restoreFullBackupData(fullBackup.settings)
                        solveRepository.restoreFullBackupData(fullBackup.solveData)
                        smartCubeManager.restoreConnectionBackupData(fullBackup.smartCubeData)
                    }.onSuccess {
                        backupMessage = "Full app backup restored."
                    }.onFailure {
                        backupMessage = "Full backup restore failed: ${it.message ?: "unknown error"}"
                    }
                    pendingFullBackup = null
                }) { Text("Restore backup") }
            },
            dismissButton = {
                TextButton(onClick = { pendingFullBackup = null }) { Text("Cancel") }
            }
        )
    }

    val collisionBackup = pendingImport
    val collisionJson = pendingImportJson
    if (collisionBackup != null && collisionJson != null) {
        val collidingNames = collisionBackup.sessions
            .filter { incoming -> sessions.any { it.eventId == incoming.eventId && it.name == incoming.name } }
            .map { "${WcaEvent.fromId(it.eventId).label}: ${it.name}" }
            .distinct()
        AlertDialog(
            onDismissRequest = {
                pendingImport = null
                pendingImportJson = null
            },
            title = { Text("Matching sessions found") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("The backup contains session names already in Cubyy:")
                    Text(collidingNames.joinToString(", "), fontWeight = FontWeight.SemiBold)
                    Text("Sessions are matched by puzzle and name. Merge matching sessions and skip duplicate solves, or import them separately.")
                }
            },
            confirmButton = {
                TextButton(onClick = { importBackup(collisionJson, merge = true) }) { Text("Merge matching") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { importBackup(collisionJson, merge = false) }) { Text("Import separately") }
                    TextButton(onClick = {
                        pendingImport = null
                        pendingImportJson = null
                    }) { Text("Cancel") }
                }
            }
        )
    }

    backupMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { backupMessage = null },
            title = { Text("Session backup") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { backupMessage = null }) { Text("Done") } }
        )
    }
    }
}

@Composable
private fun CubeAppearanceOption(
    title: String,
    description: String,
    appearance: String,
    selected: Boolean,
    onSelect: () -> Unit,
    isTablet: Boolean,
    modifier: Modifier = Modifier
) {
    val previewCube = remember { VirtualCube() }
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.56f)
        else MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
        animationSpec = tween(180),
        label = "Cube appearance selection"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        animationSpec = tween(180),
        label = "Cube appearance border"
    )
    Card(
        modifier = modifier.animateContentSize(tween(180)).clickable(onClick = onSelect),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 0.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                VirtualCubeView(
                    virtualCube = previewCube,
                    appearance = appearance,
                    autoRotate = true,
                    modifier = if (isTablet) Modifier.widthIn(max = 220.dp).heightIn(max = 190.dp)
                    else Modifier.fillMaxWidth()
                )
            }
            Text(
                description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun InterfaceScaleSetting(value: Float, onChange: (Float) -> Unit) {
    var draft by remember(value) { mutableStateOf(value) }
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("Interface scale", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text("${(draft * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("Applied when you release the slider.", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Slider(value = draft, onValueChange = { draft = it }, onValueChangeFinished = { onChange(draft) },
            valueRange = 0.8f..1.2f, steps = 7)
    }
}

@Composable
private fun ScaleSetting(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = 0
        )
    }
}

@Composable
private fun WallpaperScaleSetting(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val valueLabel = if (valueRange.start < 0f) {
        if (kotlin.math.abs(value) < 0.02f) "Center" else "${(value * 100).toInt()}%"
    } else "${(value * 100).toInt()}%"
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(valueLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = valueRange)
    }
}

@Composable
private fun FontSetting(
    title: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second.orEmpty()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(selectedLabel) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (value, label) ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                label,
                                fontFamily = if (value == "APP") MaterialTheme.typography.bodyMedium.fontFamily
                                else fontFamilyFor(value)
                            )
                        },
                        onClick = {
                            onSelect(value)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

private fun CsTimerImportSummary.toMessage(): String =
    "Imported $addedSolves solve(s) into $addedSessions new session(s). Skipped $skippedDuplicates duplicate solve(s)."

@Composable
private fun LanguageSettingCard(languageCode: String, onLanguageSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLanguage = supportedLanguages.firstOrNull { it.code == languageCode } ?: supportedLanguages.first()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Choose app language", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Box {
                OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(selectedLanguage.nativeName)
                        Text("⌄", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    supportedLanguages.forEach { language ->
                        DropdownMenuItem(
                            text = { Text(language.nativeName) },
                            onClick = { onLanguageSelected(language.code); expanded = false }
                        )
                    }
                }
            }
        }
    }
}

private enum class SettingsCategory(val title: String, val description: String) {
    GENERAL("General", "Timer, inspection, and touch controls"),
    WIDGETS("Timer widgets", "Customize the four statistics on the timer"),
    BEHAVIOR("Behavior", "Smart cube automation and navigation gestures"),
    APPEARANCE("Appearance", "Cube style, colors, text, and wallpaper"),
    DATA("Data", "Import and export solve sessions"),
    ABOUT("Project Information", "About Cubyy and supported hardware")
}

@Composable
private fun ColorThemeOptionCard(
    title: String,
    swatch: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Card(
        onClick = onClick,
        modifier = if (selected) modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, shape) else modifier,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(modifier = Modifier.size(22.dp), shape = CircleShape, color = swatch) { }
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = localize("Selected", LocalAppLanguage.current),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun parseCustomColor(theme: String): Color? {
    if (!theme.startsWith("CUSTOM:")) return null
    return runCatching { Color(android.graphics.Color.parseColor(theme.substringAfter(':'))) }.getOrNull()
}

private fun parseHexColor(input: String): Color? {
    val digits = input.trim().removePrefix("#")
    if (!digits.matches(Regex("[0-9A-Fa-f]{6}"))) return null
    return runCatching { Color(android.graphics.Color.parseColor("#$digits")) }.getOrNull()
}

private fun Color.toHexString(): String =
    "#%06X".format(java.util.Locale.ROOT, toArgb() and 0xFFFFFF)

@Composable
private fun SettingsCategoryCard(category: SettingsCategory, onClick: () -> Unit) {
    val icon = when (category) {
        SettingsCategory.GENERAL -> Icons.Filled.Timer
        SettingsCategory.WIDGETS -> Icons.Filled.Dashboard
        SettingsCategory.BEHAVIOR -> Icons.Filled.Tune
        SettingsCategory.APPEARANCE -> Icons.Filled.Palette
        SettingsCategory.DATA -> Icons.Filled.FolderOpen
        SettingsCategory.ABOUT -> Icons.Filled.Info
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = localize("Open ${category.title}", LocalAppLanguage.current),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

