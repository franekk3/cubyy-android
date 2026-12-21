package com.cubyy.timer.ui.localization

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import com.cubyy.timer.ui.theme.fontFamilyFor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cubyy.timer.data.FullAppBackup
import com.cubyy.timer.data.FullAppBackupDocument
import com.cubyy.timer.data.SettingsRepository
import com.cubyy.timer.data.SolveRepository
import com.cubyy.timer.data.UserSettings
import com.cubyy.timer.smartcube.SmartCubeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun FirstRunSetup(
    settings: UserSettings,
    settingsRepository: SettingsRepository,
    solveRepository: SolveRepository,
    smartCubeManager: SmartCubeManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<FullAppBackupDocument?>(null) }
    var error by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            loading = true
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val json = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                            ?: error("Unable to read backup")
                        FullAppBackup.parse(json, settingsRepository, solveRepository)
                    }
                }
                loading = false
                result.onSuccess { pending = it }.onFailure { error = true }
            }
        }
    }
    FirstRunSetupDialog(
        settings = settings,
        onImport = { launcher.launch(arrayOf("application/json", "text/*")) },
        loading = loading,
        onSkip = settingsRepository::completeFirstRunSetup,
        onComplete = { language, themeMode, colorTheme, appFont ->
            settingsRepository.updateLanguage(language)
            settingsRepository.updateTheme(themeMode)
            settingsRepository.updateColorTheme(colorTheme)
            settingsRepository.updateAppFont(appFont)
            settingsRepository.completeFirstRunSetup()
        }
    )
    pending?.let { backup ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("Restore full app backup?") },
            text = { Text("This replaces the current sessions, solves, app settings, wallpapers, and saved smart cube with the contents of this backup.") },
            confirmButton = {
                Button(onClick = {
                    runCatching {
                        settingsRepository.restoreFullBackupData(backup.settings)
                        solveRepository.restoreFullBackupData(backup.solveData)
                        smartCubeManager.restoreConnectionBackupData(backup.smartCubeData)
                        settingsRepository.completeFirstRunSetup()
                    }.onFailure { error = true }
                    pending = null
                }) { Text("Restore backup") }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancel") } }
        )
    }
    if (error) {
        AlertDialog(
            onDismissRequest = { error = false },
            title = { Text("Backup could not be restored") },
            text = { Text("Check that the file is a valid Cubyy full backup and try again.") },
            confirmButton = { TextButton(onClick = { error = false }) { Text("Done") } }
        )
    }
}

@Composable
private fun FirstRunSetupDialog(
    settings: UserSettings,
    onImport: () -> Unit,
    loading: Boolean,
    onSkip: () -> Unit,
    onComplete: (String, String, String, String) -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var forward by remember { mutableStateOf(true) }
    var language by rememberSaveable { mutableStateOf(settings.language) }
    var themeMode by rememberSaveable { mutableStateOf(settings.themeMode) }
    var colorTheme by rememberSaveable { mutableStateOf(settings.colorTheme) }
    var appFont by rememberSaveable { mutableStateOf(settings.appFont) }
    val context = LocalContext.current
    val appIcon = remember(context) {
        context.packageManager.getApplicationIcon(context.applicationInfo).toBitmap(256, 256).asImageBitmap()
    }
    val configuration = LocalConfiguration.current
    val isTablet = configuration.smallestScreenWidthDp >= 600
    val maxHeight = (configuration.screenHeightDp - 32).coerceAtLeast(280).dp
    val titles = listOf("Welcome to Cubyy", "Restore or start fresh", "Choose a language", "Choose a color theme", "Choose an app font")
    CompositionLocalProvider(LocalAppLanguage provides language) {
        Dialog(
            onDismissRequest = { if (step > 0) { forward = false; step-- } },
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false, usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier.widthIn(max = if (isTablet) 500.dp else 600.dp)
                    .fillMaxWidth(0.94f).heightIn(max = minOf(680.dp, maxHeight)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(titles.size) { index ->
                            Box(Modifier.weight(1f).height(4.dp).background(
                                if (index <= step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            ))
                        }
                    }
                    AnimatedContent(
                        targetState = step,
                        modifier = Modifier.weight(1f, fill = false),
                        transitionSpec = {
                            (fadeIn(tween(160)) + slideInHorizontally(tween(180)) { if (forward) it / 8 else -it / 8 }) togetherWith
                                (fadeOut(tween(100)) + slideOutHorizontally(tween(140)) { if (forward) -it / 8 else it / 8 })
                        },
                        label = "Setup step"
                    ) { page ->
                        Column(
                            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (page == 0) {
                                Box(
                                    Modifier.fillMaxWidth().height(160.dp).background(
                                        Brush.linearGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.tertiaryContainer)),
                                        RoundedCornerShape(22.dp)
                                    ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(appIcon, contentDescription = "Cubyy", modifier = Modifier.size(112.dp))
                                }
                            }
                            Text(titles[page], style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            when (page) {
                                0 -> {
                                    Text("v1.3", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Set up the app your way. You can change these choices later in Settings.", style = MaterialTheme.typography.bodyMedium)
                                }
                                1 -> {
                                    Text("Restore a full Cubyy backup or configure the app from scratch.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    FilledTonalButton(onClick = onImport, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
                                        if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                        else Icon(Icons.Default.FolderOpen, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Load backup")
                                    }
                                    Text("Continue to configure from scratch.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                2 -> supportedLanguages.forEach { option ->
                                    SetupOption(option.nativeName, language == option.code) { language = option.code }
                                }
                                3 -> {
                                    Text("Choose theme mode", style = MaterialTheme.typography.titleSmall)
                                    listOf("SYSTEM", "LIGHT", "DARK").forEach { value ->
                                        SetupOption(localizedChoice(value), themeMode == value) { themeMode = value }
                                    }
                                    Text("Choose a color theme", style = MaterialTheme.typography.titleSmall)
                                    listOf("DYNAMIC", "BLUE", "GREEN", "YELLOW", "RED").forEach { value ->
                                        val swatch = when (value) {
                                            "BLUE" -> Color(0xFF3D6FD5)
                                            "GREEN" -> Color(0xFF27845A)
                                            "YELLOW" -> Color(0xFFA38300)
                                            "RED" -> Color(0xFFBA1B1B)
                                            else -> MaterialTheme.colorScheme.primary
                                        }
                                        SetupOption(localizedChoice(value), colorTheme == value, swatch = swatch) { colorTheme = value }
                                    }
                                }
                                4 -> listOf("SANS", "SERIF", "MONO", "CURSIVE").forEach { value ->
                                    SetupOption(localizedChoice(value), appFont == value, font = value) { appFont = value }
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        if (step > 0) {
                            TextButton(onClick = { forward = false; step-- }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Back")
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }
                        Button(onClick = {
                            if (step == titles.lastIndex) onComplete(language, themeMode, colorTheme, appFont)
                            else { forward = true; step++ }
                        }, enabled = !loading) {
                            Text(when (step) {
                                titles.lastIndex -> "Finish setup"
                                1 -> "Configure from scratch"
                                else -> "Next"
                            })
                            Spacer(Modifier.width(6.dp))
                            Icon(if (step == titles.lastIndex) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${step + 1} / ${titles.size}", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = onSkip, enabled = !loading) { Text("Skip setup") }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupOption(label: String, selected: Boolean, swatch: Color? = null, font: String? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().background(
            if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), shape
        ).then(if (selected) Modifier.border(1.dp, MaterialTheme.colorScheme.primary, shape) else Modifier)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (swatch != null) {
            Box(Modifier.size(20.dp).background(swatch, CircleShape))
            Spacer(Modifier.width(10.dp))
        }
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge,
            fontFamily = font?.let(::fontFamilyFor))
        if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun localizedChoice(value: String): String = when (value) {
    "SYSTEM" -> localize("System", LocalAppLanguage.current)
    "LIGHT" -> localize("Light", LocalAppLanguage.current)
    "DARK" -> localize("Dark", LocalAppLanguage.current)
    "DYNAMIC" -> localize("Dynamic", LocalAppLanguage.current)
    "BLUE" -> localize("Blue", LocalAppLanguage.current)
    "GREEN" -> localize("Green", LocalAppLanguage.current)
    "YELLOW" -> localize("Yellow", LocalAppLanguage.current)
    "RED" -> localize("Red", LocalAppLanguage.current)
    "SANS" -> "Sans"
    "SERIF" -> "Serif"
    "MONO" -> "Monospace"
    "CURSIVE" -> "Cursive"
    else -> value
}
