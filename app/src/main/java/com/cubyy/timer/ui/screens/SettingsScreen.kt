package com.cubyy.timer.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Rotate90DegreesCw
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.cubyy.timer.data.SettingsRepository
import com.cubyy.timer.data.SolveRepository
import com.cubyy.timer.data.CsTimerImportSummary
import com.cubyy.timer.data.CsTimerBackup
import com.cubyy.timer.data.CsTimerBackupImport
import com.cubyy.timer.smartcube.model.VirtualCube
import com.cubyy.timer.scramble.WcaEvent
import com.cubyy.timer.ui.components.VirtualCubeView
import com.cubyy.timer.ui.components.ScrollToTopButton
import com.cubyy.timer.ui.components.WallpaperImage
import com.cubyy.timer.ui.theme.fontFamilyFor
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(settingsRepository: SettingsRepository, solveRepository: SolveRepository) {
    val isTablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    val settings by settingsRepository.settings.collectAsState()
    val sessions by solveRepository.sessions.collectAsState()
    val solves by solveRepository.solves.collectAsState()
    val context = LocalContext.current
    val settingsListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var pendingImport by remember { mutableStateOf<CsTimerBackupImport?>(null) }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }
    var backupMessage by remember { mutableStateOf<String?>(null) }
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

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        state = settingsListState,
        modifier = Modifier
            .widthIn(max = 1000.dp)
            .fillMaxSize()
            .align(Alignment.TopCenter)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Customize your speedcubing timer and smart cube experience.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Section: Timer & Inspection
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

        // Section: Smart Cube Automation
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

        // Section: Virtual cube styles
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
        item {
            SettingSectionHeader("Appearance")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                        text = "Dynamic uses colors from your wallpaper. Palettes adapt to light and dark mode.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val colorThemes = listOf(
                        "DYNAMIC" to "Dynamic",
                        "BLUE" to "Blue",
                        "GREEN" to "Green",
                        "YELLOW" to "Yellow",
                        "RED" to "Red"
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        colorThemes.forEachIndexed { index, (theme, label) ->
                            SegmentedButton(
                                selected = settings.colorTheme == theme,
                                onClick = { settingsRepository.updateColorTheme(theme) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = colorThemes.size)
                            ) {
                                Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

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

        // Section: About & Supported Hardware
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
                        text = "Cubyy - Speedcubing Timer v1.0",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Created with Kotlin & Jetpack Compose.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Supported Hardware:\n• GAN smart cubes: 356 i, i Play, i2, i3, i Carry, i Carry S, i Carry 2, GAN 12 ui, Monster Go 3Ai\n• GAN timer: Halo Smart Timer (Bluetooth)\n• MoYu: WeiLong AI, AI 2023\n• GiiKER: Super Cube i3s, i2",
                        style = MaterialTheme.typography.bodySmall,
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
                }
            }
        }
    }
    ScrollToTopButton(
        visible = settingsListState.firstVisibleItemIndex > 1,
        onClick = { coroutineScope.launch { settingsListState.animateScrollToItem(0) } },
        modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
    )

    if (showWallpaperDialog) {
        val selectedUri = if (wallpaperLandscape) settings.landscapeWallpaperUri else settings.portraitWallpaperUri
        val fallbackUri = if (wallpaperLandscape) settings.portraitWallpaperUri else settings.landscapeWallpaperUri
        val previewUri = selectedUri ?: fallbackUri
        val scale = if (wallpaperLandscape) settings.landscapeWallpaperScale else settings.portraitWallpaperScale
        val offsetX = if (wallpaperLandscape) settings.landscapeWallpaperOffsetX else settings.portraitWallpaperOffsetX
        val offsetY = if (wallpaperLandscape) settings.landscapeWallpaperOffsetY else settings.portraitWallpaperOffsetY
        val rotation = if (wallpaperLandscape) settings.landscapeWallpaperRotation else settings.portraitWallpaperRotation
        val savedOverlayAlpha = if (wallpaperLandscape) {
            settings.landscapeWallpaperOverlayAlpha
        } else {
            settings.portraitWallpaperOverlayAlpha
        }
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
                        "Set one image for both orientations or choose a separate image for each.",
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
                            onClick = { wallpaperLauncher.launch(arrayOf("image/*")) },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (selectedUri == null) "Choose image" else "Change image") }
                        if (selectedUri != null) {
                            OutlinedButton(
                                onClick = { settingsRepository.updateWallpaper(wallpaperLandscape, null) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Remove") }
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

