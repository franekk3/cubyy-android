package com.cubyy.timer.ui.localization

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cubyy.timer.data.UserSettings

@Composable
fun FirstRunSetupDialog(
    settings: UserSettings,
    onSkip: () -> Unit,
    onComplete: (language: String, themeMode: String, colorTheme: String, appFont: String) -> Unit
) {
    var language by remember(settings.language) { mutableStateOf(settings.language) }
    var themeMode by remember(settings.themeMode) { mutableStateOf(settings.themeMode) }
    var colorTheme by remember(settings.colorTheme) { mutableStateOf(settings.colorTheme) }
    var appFont by remember(settings.appFont) { mutableStateOf(settings.appFont) }
    val maxDialogHeight = (LocalConfiguration.current.screenHeightDp - 48).coerceAtLeast(420).dp

    CompositionLocalProvider(LocalAppLanguage provides language) {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(0.94f).heightIn(max = minOf(720.dp, maxDialogHeight)),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Welcome to Cubyy", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Set up the app your way. You can change these choices later in Settings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SetupChoice(
                        title = "Choose a language",
                        selected = supportedLanguages.first { it.code == language }.nativeName,
                        options = supportedLanguages.map { it.code to it.nativeName },
                        onSelect = { language = it }
                    )
                    SetupChoice(
                        title = "Choose theme mode",
                        selected = localizedChoice(themeMode),
                        options = listOf("SYSTEM", "LIGHT", "DARK").map { it to localizedChoice(it) },
                        onSelect = { themeMode = it }
                    )
                    SetupChoice(
                        title = "Choose a color theme",
                        selected = localizedChoice(colorTheme),
                        options = listOf("DYNAMIC", "BLUE", "GREEN", "YELLOW", "RED").map { it to localizedChoice(it) },
                        onSelect = { colorTheme = it }
                    )
                    SetupChoice(
                        title = "Choose an app font",
                        selected = localizedChoice(appFont),
                        options = listOf("SANS", "SERIF", "MONO", "CURSIVE").map { it to localizedChoice(it) },
                        onSelect = { appFont = it }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onSkip) { Text("Skip setup") }
                        Button(onClick = { onComplete(language, themeMode, colorTheme, appFont) }) {
                            Text("Continue")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupChoice(
    title: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        androidx.compose.material3.OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(selected)
                Text("⌄", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, label) ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = { onSelect(value); expanded = false }
                )
            }
        }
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
    "CUSTOM" -> localize("Custom", LocalAppLanguage.current)
    "SANS" -> "Sans"
    "SERIF" -> "Serif"
    "MONO" -> "Monospace"
    "CURSIVE" -> "Cursive"
    else -> value
}
