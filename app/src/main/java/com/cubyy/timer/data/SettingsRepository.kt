package com.cubyy.timer.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class UserSettings(
    val timerWidgets: List<TimerWidget> = TimerWidget.defaults,
    val interfaceScale: Float = 1f,
    val showScramblePreview: Boolean = true,
    val scramblePreviewPosition: String = "RIGHT",
    val scramblePreviewScale: Float = 1f,
    val inspectionEnabled: Boolean = false,
    val inspectionSeconds: Int = 15,
    val holdToStartMillis: Long = 300L,
    val hapticFeedback: Boolean = true,
    val smartCubeAutoStart: Boolean = true,
    val smartCubeAutoStop: Boolean = true,
    val navigationSwipeEnabled: Boolean = false,
    val cubeScale: Float = 1f,
    val ganTimerScale: Float = 1f,
    val scrambleFontScale: Float = 1f,
    val timerFontScale: Float = 1f,
    val appFont: String = "SANS",
    val language: String = "en",
    val setupCompleted: Boolean = false,
    val timerFont: String = "APP",
    val cubeAppearance: String = "CLASSIC",
    val themeMode: String = "SYSTEM", // "SYSTEM", "LIGHT", "DARK"
    val colorTheme: String = "DYNAMIC",
    val hideTimerDuringSolve: Boolean = false,
    val portraitWallpaperUri: String? = null,
    val landscapeWallpaperUri: String? = null,
    val portraitWallpaperScale: Float = 1f,
    val portraitWallpaperOffsetX: Float = 0f,
    val portraitWallpaperOffsetY: Float = 0f,
    val landscapeWallpaperScale: Float = 1f,
    val landscapeWallpaperOffsetX: Float = 0f,
    val landscapeWallpaperOffsetY: Float = 0f,
    val portraitWallpaperRotation: Int = 0,
    val landscapeWallpaperRotation: Int = 0,
    val portraitWallpaperOverlayAlpha: Float = -1f,
    val landscapeWallpaperOverlayAlpha: Float = -1f
)

data class WallpaperTransform(
    val uri: String?,
    val scale: Float,
    val offsetX: Float,
    val offsetY: Float,
    val rotation: Int,
    val overlayAlpha: Float
)

fun UserSettings.wallpaperFor(landscape: Boolean): WallpaperTransform {
    val useLandscape = if (landscape) landscapeWallpaperUri != null || portraitWallpaperUri == null
        else portraitWallpaperUri == null && landscapeWallpaperUri != null
    return if (useLandscape) WallpaperTransform(
        landscapeWallpaperUri, landscapeWallpaperScale, landscapeWallpaperOffsetX,
        landscapeWallpaperOffsetY, landscapeWallpaperRotation, landscapeWallpaperOverlayAlpha
    ) else WallpaperTransform(
        portraitWallpaperUri, portraitWallpaperScale, portraitWallpaperOffsetX,
        portraitWallpaperOffsetY, portraitWallpaperRotation, portraitWallpaperOverlayAlpha
    )
}

class SettingsRepository(context: Context) {

    companion object {
        private const val PREFS_NAME = "cubyy_settings"
        private const val KEY_TIMER_WIDGETS = "timer_widgets"
        private const val KEY_SHOW_SCRAMBLE_PREVIEW = "show_scramble_preview"
        private const val KEY_INTERFACE_SCALE = "interface_scale"
        private const val KEY_PREVIEW_POSITION = "scramble_preview_position"
        private const val KEY_PREVIEW_SCALE = "scramble_preview_scale"
        private const val KEY_INSPECTION_ENABLED = "inspection_enabled"
        private const val KEY_INSPECTION_SECONDS = "inspection_seconds"
        private const val KEY_HOLD_MILLIS = "hold_millis"
        private const val KEY_HAPTIC = "haptic"
        private const val KEY_SMART_START = "smart_start"
        private const val KEY_SMART_STOP = "smart_stop"
        private const val KEY_NAVIGATION_SWIPE = "navigation_swipe"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_COLOR_THEME = "color_theme"
        private const val KEY_HIDE_TIMER = "hide_timer_during_solve"
        private const val KEY_GAN_TIMER_SCALE = "gan_timer_scale"
        private const val KEY_CUBE_SCALE = "cube_scale"
        private const val KEY_CUBE_APPEARANCE = "cube_appearance"
        private const val KEY_SCRAMBLE_FONT_SCALE = "scramble_font_scale"
        private const val KEY_TIMER_FONT_SCALE = "timer_font_scale"
        private const val KEY_APP_FONT = "app_font"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_SETUP_COMPLETED = "setup_completed"
        private const val KEY_TIMER_FONT = "timer_font"
        private const val KEY_PORTRAIT_WALLPAPER = "portrait_wallpaper"
        private const val KEY_LANDSCAPE_WALLPAPER = "landscape_wallpaper"
        private const val KEY_PORTRAIT_WALLPAPER_SCALE = "portrait_wallpaper_scale"
        private const val KEY_PORTRAIT_WALLPAPER_X = "portrait_wallpaper_x"
        private const val KEY_PORTRAIT_WALLPAPER_Y = "portrait_wallpaper_y"
        private const val KEY_LANDSCAPE_WALLPAPER_SCALE = "landscape_wallpaper_scale"
        private const val KEY_LANDSCAPE_WALLPAPER_X = "landscape_wallpaper_x"
        private const val KEY_LANDSCAPE_WALLPAPER_Y = "landscape_wallpaper_y"
        private const val KEY_PORTRAIT_WALLPAPER_ROTATION = "portrait_wallpaper_rotation"
        private const val KEY_LANDSCAPE_WALLPAPER_ROTATION = "landscape_wallpaper_rotation"
        private const val KEY_PORTRAIT_WALLPAPER_OVERLAY = "portrait_wallpaper_overlay"
        private const val KEY_LANDSCAPE_WALLPAPER_OVERLAY = "landscape_wallpaper_overlay"
        private val FONT_OPTIONS = setOf("SANS", "SERIF", "MONO", "CURSIVE")
        private val SUPPORTED_LANGUAGES = setOf("en", "pl", "de", "es", "fr", "ru", "uk", "ja", "zh")
        private val TIMER_FONT_OPTIONS = FONT_OPTIONS + "APP"
        private val COLOR_THEMES = setOf("DYNAMIC", "BLUE", "GREEN", "YELLOW", "RED")
        private val CUSTOM_COLOR_PATTERN = Regex("CUSTOM:#[0-9A-Fa-f]{6}")
    }

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private fun loadSettings(): UserSettings {
        return UserSettings(
            timerWidgets = TimerWidget.normalize(prefs.getString(KEY_TIMER_WIDGETS, "")?.split(",").orEmpty()),
            showScramblePreview = prefs.getBoolean(KEY_SHOW_SCRAMBLE_PREVIEW, true),
            interfaceScale = prefs.getFloat(KEY_INTERFACE_SCALE, 1f).coerceIn(0.8f, 1.2f),
            scramblePreviewPosition = prefs.getString(KEY_PREVIEW_POSITION, "RIGHT").validPreviewPosition(),
            scramblePreviewScale = prefs.getFloat(KEY_PREVIEW_SCALE, 1f).coerceIn(0.7f, 1.4f),
            inspectionEnabled = prefs.getBoolean(KEY_INSPECTION_ENABLED, false),
            inspectionSeconds = prefs.getInt(KEY_INSPECTION_SECONDS, 15).coerceIn(1, 60),
            holdToStartMillis = prefs.getLong(KEY_HOLD_MILLIS, 300L).coerceIn(150L, 750L),
            hapticFeedback = prefs.getBoolean(KEY_HAPTIC, true),
            smartCubeAutoStart = prefs.getBoolean(KEY_SMART_START, true),
            smartCubeAutoStop = prefs.getBoolean(KEY_SMART_STOP, true),
            navigationSwipeEnabled = prefs.getBoolean(KEY_NAVIGATION_SWIPE, false),
            ganTimerScale = prefs.getFloat(KEY_GAN_TIMER_SCALE, 1f).coerceIn(0.7f, 1.3f),
            cubeScale = prefs.getFloat(KEY_CUBE_SCALE, 1f).coerceIn(0.7f, 1.3f),
            cubeAppearance = prefs.getString(KEY_CUBE_APPEARANCE, "CLASSIC")
                ?.takeIf { it == "CLASSIC" || it == "STICKERLESS" } ?: "CLASSIC",
            scrambleFontScale = prefs.getFloat(KEY_SCRAMBLE_FONT_SCALE, 1f).coerceIn(0.75f, 1.5f),
            timerFontScale = prefs.getFloat(KEY_TIMER_FONT_SCALE, 1f).coerceIn(0.75f, 1.5f),
            appFont = prefs.getString(KEY_APP_FONT, "SANS")
                ?.takeIf { it in FONT_OPTIONS } ?: "SANS",
            language = prefs.getString(KEY_LANGUAGE, "en")
                ?.takeIf { it in SUPPORTED_LANGUAGES } ?: "en",
            setupCompleted = prefs.getBoolean(KEY_SETUP_COMPLETED, false),
            timerFont = prefs.getString(KEY_TIMER_FONT, "APP")
                ?.takeIf { it in TIMER_FONT_OPTIONS } ?: "APP",
            themeMode = prefs.getString(KEY_THEME, "SYSTEM") ?: "SYSTEM",
            colorTheme = normalizeColorTheme(prefs.getString(KEY_COLOR_THEME, "DYNAMIC") ?: "DYNAMIC"),
            hideTimerDuringSolve = prefs.getBoolean(KEY_HIDE_TIMER, false),
            portraitWallpaperUri = prefs.getString(KEY_PORTRAIT_WALLPAPER, null),
            landscapeWallpaperUri = prefs.getString(KEY_LANDSCAPE_WALLPAPER, null),
            portraitWallpaperScale = prefs.getFloat(KEY_PORTRAIT_WALLPAPER_SCALE, 1f).coerceIn(0.35f, 6f),
            portraitWallpaperOffsetX = prefs.getFloat(KEY_PORTRAIT_WALLPAPER_X, 0f).coerceIn(-1f, 1f),
            portraitWallpaperOffsetY = prefs.getFloat(KEY_PORTRAIT_WALLPAPER_Y, 0f).coerceIn(-1f, 1f),
            landscapeWallpaperScale = prefs.getFloat(KEY_LANDSCAPE_WALLPAPER_SCALE, 1f).coerceIn(0.35f, 6f),
            landscapeWallpaperOffsetX = prefs.getFloat(KEY_LANDSCAPE_WALLPAPER_X, 0f).coerceIn(-1f, 1f),
            landscapeWallpaperOffsetY = prefs.getFloat(KEY_LANDSCAPE_WALLPAPER_Y, 0f).coerceIn(-1f, 1f),
            portraitWallpaperRotation = prefs.getInt(KEY_PORTRAIT_WALLPAPER_ROTATION, 0).normalizedRotation(),
            landscapeWallpaperRotation = prefs.getInt(KEY_LANDSCAPE_WALLPAPER_ROTATION, 0).normalizedRotation(),
            portraitWallpaperOverlayAlpha = loadWallpaperOverlay(KEY_PORTRAIT_WALLPAPER_OVERLAY),
            landscapeWallpaperOverlayAlpha = loadWallpaperOverlay(KEY_LANDSCAPE_WALLPAPER_OVERLAY)
        )
    }

    fun resetToDefaults(restartSetup: Boolean = false) {
        val oldWallpapers = listOfNotNull(_settings.value.portraitWallpaperUri, _settings.value.landscapeWallpaperUri).distinct()
        val defaults = UserSettings(setupCompleted = !restartSetup)
        restoreFullBackupData(SettingsRepositoryBackupSnapshot(defaults, null, null))
        _settings.value = defaults
        prefs.edit().putBoolean(KEY_SETUP_COMPLETED, defaults.setupCompleted).apply()
        for (uri in oldWallpapers.map(Uri::parse)) {
            if (uri.scheme == "content") {
                runCatching {
                    appContext.contentResolver.releasePersistableUriPermission(
                        uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }
        }
        File(appContext.filesDir, "restored_wallpapers").deleteRecursively()
    }

    fun updateShowScramblePreview(enabled: Boolean) {
        _settings.value = _settings.value.copy(showScramblePreview = enabled)
        prefs.edit().putBoolean(KEY_SHOW_SCRAMBLE_PREVIEW, enabled).apply()
    }

    fun updateInterfaceScale(scale: Float) {
        val value = scale.coerceIn(0.8f, 1.2f)
        _settings.value = _settings.value.copy(interfaceScale = value)
        prefs.edit().putFloat(KEY_INTERFACE_SCALE, value).apply()
    }

    fun updatePreviewPosition(position: String) {
        val value = position.validPreviewPosition()
        _settings.value = _settings.value.copy(scramblePreviewPosition = value)
        prefs.edit().putString(KEY_PREVIEW_POSITION, value).apply()
    }

    fun updatePreviewScale(scale: Float) {
        val value = scale.coerceIn(0.7f, 1.4f)
        _settings.value = _settings.value.copy(scramblePreviewScale = value)
        prefs.edit().putFloat(KEY_PREVIEW_SCALE, value).apply()
    }

    fun updateTimerWidget(slot: Int, widget: TimerWidget) {
        val current = _settings.value.timerWidgets
        if (slot !in current.indices || widget in current) return
        val updated = current.toMutableList().apply { this[slot] = widget }.toList()
        _settings.value = _settings.value.copy(timerWidgets = updated)
        prefs.edit().putString(KEY_TIMER_WIDGETS, updated.joinToString(",") { it.name }).apply()
    }

    fun moveTimerWidget(slot: Int, destination: Int) {
        val current = _settings.value.timerWidgets
        if (slot !in current.indices || destination !in current.indices) return
        val updated = current.toMutableList().apply {
            val widget = this[slot]
            this[slot] = this[destination]
            this[destination] = widget
        }.toList()
        _settings.value = _settings.value.copy(timerWidgets = updated)
        prefs.edit().putString(KEY_TIMER_WIDGETS, updated.joinToString(",") { it.name }).apply()
    }

    fun resetTimerWidgets() {
        _settings.value = _settings.value.copy(timerWidgets = TimerWidget.defaults)
        prefs.edit().putString(KEY_TIMER_WIDGETS, TimerWidget.defaults.joinToString(",") { it.name }).apply()
    }

    fun updateLanguage(language: String) {
        val value = language.takeIf { it in SUPPORTED_LANGUAGES } ?: "en"
        _settings.value = _settings.value.copy(language = value)
        prefs.edit().putString(KEY_LANGUAGE, value).apply()
    }

    fun completeFirstRunSetup() {
        _settings.value = _settings.value.copy(setupCompleted = true)
        prefs.edit().putBoolean(KEY_SETUP_COMPLETED, true).apply()
    }

    internal fun exportFullBackupData(): JSONObject {
        val value = _settings.value
        return JSONObject()
            .put("timerWidgets", org.json.JSONArray(value.timerWidgets.map { it.name }))
            .put("interfaceScale", value.interfaceScale)
            .put("showScramblePreview", value.showScramblePreview)
            .put("scramblePreviewPosition", value.scramblePreviewPosition)
            .put("scramblePreviewScale", value.scramblePreviewScale)
            .put("inspectionEnabled", value.inspectionEnabled)
            .put("inspectionSeconds", value.inspectionSeconds)
            .put("holdToStartMillis", value.holdToStartMillis)
            .put("hapticFeedback", value.hapticFeedback)
            .put("smartCubeAutoStart", value.smartCubeAutoStart)
            .put("smartCubeAutoStop", value.smartCubeAutoStop)
            .put("navigationSwipeEnabled", value.navigationSwipeEnabled)
            .put("cubeScale", value.cubeScale)
            .put("ganTimerScale", value.ganTimerScale)
            .put("scrambleFontScale", value.scrambleFontScale)
            .put("timerFontScale", value.timerFontScale)
            .put("appFont", value.appFont)
            .put("language", value.language)
            .put("timerFont", value.timerFont)
            .put("cubeAppearance", value.cubeAppearance)
            .put("themeMode", value.themeMode)
            .put("colorTheme", value.colorTheme)
            .put("hideTimerDuringSolve", value.hideTimerDuringSolve)
            .put("portraitWallpaperUri", value.portraitWallpaperUri ?: JSONObject.NULL)
            .put("landscapeWallpaperUri", value.landscapeWallpaperUri ?: JSONObject.NULL)
            .put("portraitWallpaperScale", value.portraitWallpaperScale)
            .put("portraitWallpaperOffsetX", value.portraitWallpaperOffsetX)
            .put("portraitWallpaperOffsetY", value.portraitWallpaperOffsetY)
            .put("landscapeWallpaperScale", value.landscapeWallpaperScale)
            .put("landscapeWallpaperOffsetX", value.landscapeWallpaperOffsetX)
            .put("landscapeWallpaperOffsetY", value.landscapeWallpaperOffsetY)
            .put("portraitWallpaperRotation", value.portraitWallpaperRotation)
            .put("landscapeWallpaperRotation", value.landscapeWallpaperRotation)
            .put("portraitWallpaperOverlayAlpha", value.portraitWallpaperOverlayAlpha)
            .put("landscapeWallpaperOverlayAlpha", value.landscapeWallpaperOverlayAlpha)
            .put("portraitWallpaperImage", exportWallpaper(value.portraitWallpaperUri))
            .put("landscapeWallpaperImage", exportWallpaper(value.landscapeWallpaperUri))
    }

    internal fun parseFullBackupData(data: JSONObject): SettingsRepositoryBackupSnapshot {
        val defaults = UserSettings()
        val themeMode = data.optString("themeMode", defaults.themeMode)
            .takeIf { it in setOf("SYSTEM", "LIGHT", "DARK") } ?: defaults.themeMode
        val appFont = data.optString("appFont", defaults.appFont)
            .takeIf { it in FONT_OPTIONS } ?: defaults.appFont
        val language = data.optString("language", defaults.language)
            .takeIf { it in SUPPORTED_LANGUAGES } ?: defaults.language
        val timerFont = data.optString("timerFont", defaults.timerFont)
            .takeIf { it in TIMER_FONT_OPTIONS } ?: defaults.timerFont
        val cubeAppearance = data.optString("cubeAppearance", defaults.cubeAppearance)
            .takeIf { it in setOf("CLASSIC", "STICKERLESS") } ?: defaults.cubeAppearance
        val widgetArray = data.optJSONArray("timerWidgets")
        val widgets = if (widgetArray == null) defaults.timerWidgets else TimerWidget.normalize(
            (0 until widgetArray.length()).map { widgetArray.optString(it) }
        )
        val settings = UserSettings(
            timerWidgets = widgets,
            showScramblePreview = data.optBoolean("showScramblePreview", true),
            interfaceScale = data.optDouble("interfaceScale", 1.0).toFloat().coerceIn(0.8f, 1.2f),
            scramblePreviewPosition = data.optString("scramblePreviewPosition", "RIGHT").validPreviewPosition(),
            scramblePreviewScale = data.optDouble("scramblePreviewScale", 1.0).toFloat().coerceIn(0.7f, 1.4f),
            inspectionEnabled = data.optBoolean("inspectionEnabled", defaults.inspectionEnabled),
            inspectionSeconds = data.optInt("inspectionSeconds", defaults.inspectionSeconds).coerceIn(1, 60),
            holdToStartMillis = data.optLong("holdToStartMillis", defaults.holdToStartMillis).coerceIn(150L, 750L),
            hapticFeedback = data.optBoolean("hapticFeedback", defaults.hapticFeedback),
            smartCubeAutoStart = data.optBoolean("smartCubeAutoStart", defaults.smartCubeAutoStart),
            smartCubeAutoStop = data.optBoolean("smartCubeAutoStop", defaults.smartCubeAutoStop),
            navigationSwipeEnabled = data.optBoolean("navigationSwipeEnabled", defaults.navigationSwipeEnabled),
            ganTimerScale = data.optDouble("ganTimerScale", 1.0).toFloat().coerceIn(0.7f, 1.3f),
            cubeScale = data.optDouble("cubeScale", defaults.cubeScale.toDouble()).toFloat().coerceIn(0.7f, 1.3f),
            scrambleFontScale = data.optDouble("scrambleFontScale", defaults.scrambleFontScale.toDouble()).toFloat().coerceIn(0.75f, 1.5f),
            timerFontScale = data.optDouble("timerFontScale", defaults.timerFontScale.toDouble()).toFloat().coerceIn(0.75f, 1.5f),
            appFont = appFont,
            language = language,
            timerFont = timerFont,
            cubeAppearance = cubeAppearance,
            themeMode = themeMode,
            colorTheme = normalizeColorTheme(data.optString("colorTheme", defaults.colorTheme)),
            hideTimerDuringSolve = data.optBoolean("hideTimerDuringSolve", defaults.hideTimerDuringSolve),
            portraitWallpaperUri = data.optString("portraitWallpaperUri").takeUnless { data.isNull("portraitWallpaperUri") || it.isBlank() },
            landscapeWallpaperUri = data.optString("landscapeWallpaperUri").takeUnless { data.isNull("landscapeWallpaperUri") || it.isBlank() },
            portraitWallpaperScale = data.optDouble("portraitWallpaperScale", defaults.portraitWallpaperScale.toDouble()).toFloat().coerceIn(0.35f, 6f),
            portraitWallpaperOffsetX = data.optDouble("portraitWallpaperOffsetX", defaults.portraitWallpaperOffsetX.toDouble()).toFloat().coerceIn(-1f, 1f),
            portraitWallpaperOffsetY = data.optDouble("portraitWallpaperOffsetY", defaults.portraitWallpaperOffsetY.toDouble()).toFloat().coerceIn(-1f, 1f),
            landscapeWallpaperScale = data.optDouble("landscapeWallpaperScale", defaults.landscapeWallpaperScale.toDouble()).toFloat().coerceIn(0.35f, 6f),
            landscapeWallpaperOffsetX = data.optDouble("landscapeWallpaperOffsetX", defaults.landscapeWallpaperOffsetX.toDouble()).toFloat().coerceIn(-1f, 1f),
            landscapeWallpaperOffsetY = data.optDouble("landscapeWallpaperOffsetY", defaults.landscapeWallpaperOffsetY.toDouble()).toFloat().coerceIn(-1f, 1f),
            portraitWallpaperRotation = data.optInt("portraitWallpaperRotation", defaults.portraitWallpaperRotation).normalizedRotation(),
            landscapeWallpaperRotation = data.optInt("landscapeWallpaperRotation", defaults.landscapeWallpaperRotation).normalizedRotation(),
            portraitWallpaperOverlayAlpha = data.optDouble("portraitWallpaperOverlayAlpha", defaults.portraitWallpaperOverlayAlpha.toDouble()).toFloat().let { if (it < 0f) -1f else it.coerceIn(0f, 0.85f) },
            landscapeWallpaperOverlayAlpha = data.optDouble("landscapeWallpaperOverlayAlpha", defaults.landscapeWallpaperOverlayAlpha.toDouble()).toFloat().let { if (it < 0f) -1f else it.coerceIn(0f, 0.85f) }
        )
        return SettingsRepositoryBackupSnapshot(
            settings = settings,
            portraitWallpaperBytes = decodeWallpaper(data, "portraitWallpaperImage"),
            landscapeWallpaperBytes = decodeWallpaper(data, "landscapeWallpaperImage")
        )
    }

    internal fun restoreFullBackupData(snapshot: SettingsRepositoryBackupSnapshot) {
        val restored = snapshot.settings.copy(
            setupCompleted = _settings.value.setupCompleted,
            portraitWallpaperUri = snapshot.portraitWallpaperBytes?.let { saveWallpaperAsset("portrait", it) }
                ?: snapshot.settings.portraitWallpaperUri,
            landscapeWallpaperUri = snapshot.landscapeWallpaperBytes?.let { saveWallpaperAsset("landscape", it) }
                ?: snapshot.settings.landscapeWallpaperUri
        )
        val editor = prefs.edit().clear()
            .putString(KEY_TIMER_WIDGETS, restored.timerWidgets.joinToString(",") { it.name })
            .putFloat(KEY_INTERFACE_SCALE, restored.interfaceScale)
            .putBoolean(KEY_SHOW_SCRAMBLE_PREVIEW, restored.showScramblePreview)
            .putString(KEY_PREVIEW_POSITION, restored.scramblePreviewPosition)
            .putFloat(KEY_PREVIEW_SCALE, restored.scramblePreviewScale)
            .putBoolean(KEY_INSPECTION_ENABLED, restored.inspectionEnabled)
            .putInt(KEY_INSPECTION_SECONDS, restored.inspectionSeconds)
            .putLong(KEY_HOLD_MILLIS, restored.holdToStartMillis)
            .putBoolean(KEY_HAPTIC, restored.hapticFeedback)
            .putBoolean(KEY_SMART_START, restored.smartCubeAutoStart)
            .putBoolean(KEY_SMART_STOP, restored.smartCubeAutoStop)
            .putBoolean(KEY_NAVIGATION_SWIPE, restored.navigationSwipeEnabled)
            .putFloat(KEY_CUBE_SCALE, restored.cubeScale)
            .putFloat(KEY_GAN_TIMER_SCALE, restored.ganTimerScale)
            .putFloat(KEY_SCRAMBLE_FONT_SCALE, restored.scrambleFontScale)
            .putFloat(KEY_TIMER_FONT_SCALE, restored.timerFontScale)
            .putString(KEY_APP_FONT, restored.appFont)
            .putString(KEY_LANGUAGE, restored.language)
            .putBoolean(KEY_SETUP_COMPLETED, restored.setupCompleted)
            .putString(KEY_TIMER_FONT, restored.timerFont)
            .putString(KEY_CUBE_APPEARANCE, restored.cubeAppearance)
            .putString(KEY_THEME, restored.themeMode)
            .putString(KEY_COLOR_THEME, restored.colorTheme)
            .putBoolean(KEY_HIDE_TIMER, restored.hideTimerDuringSolve)
            .putFloat(KEY_PORTRAIT_WALLPAPER_SCALE, restored.portraitWallpaperScale)
            .putFloat(KEY_PORTRAIT_WALLPAPER_X, restored.portraitWallpaperOffsetX)
            .putFloat(KEY_PORTRAIT_WALLPAPER_Y, restored.portraitWallpaperOffsetY)
            .putFloat(KEY_LANDSCAPE_WALLPAPER_SCALE, restored.landscapeWallpaperScale)
            .putFloat(KEY_LANDSCAPE_WALLPAPER_X, restored.landscapeWallpaperOffsetX)
            .putFloat(KEY_LANDSCAPE_WALLPAPER_Y, restored.landscapeWallpaperOffsetY)
            .putInt(KEY_PORTRAIT_WALLPAPER_ROTATION, restored.portraitWallpaperRotation)
            .putInt(KEY_LANDSCAPE_WALLPAPER_ROTATION, restored.landscapeWallpaperRotation)
        if (restored.portraitWallpaperUri != null) editor.putString(KEY_PORTRAIT_WALLPAPER, restored.portraitWallpaperUri)
        if (restored.landscapeWallpaperUri != null) editor.putString(KEY_LANDSCAPE_WALLPAPER, restored.landscapeWallpaperUri)
        if (restored.portraitWallpaperOverlayAlpha >= 0f) editor.putFloat(KEY_PORTRAIT_WALLPAPER_OVERLAY, restored.portraitWallpaperOverlayAlpha)
        if (restored.landscapeWallpaperOverlayAlpha >= 0f) editor.putFloat(KEY_LANDSCAPE_WALLPAPER_OVERLAY, restored.landscapeWallpaperOverlayAlpha)
        editor.apply()
        _settings.value = restored
    }

    private fun exportWallpaper(uriString: String?): Any {
        if (uriString == null) return JSONObject.NULL
        val encoded = runCatching {
            appContext.contentResolver.openInputStream(Uri.parse(uriString))?.use { Base64.encodeToString(it.readBytes(), Base64.NO_WRAP) }
        }.getOrNull()
        return encoded ?: JSONObject.NULL
    }

    private fun decodeWallpaper(data: JSONObject, key: String): ByteArray? {
        if (data.isNull(key)) return null
        val encoded = data.optString(key).takeIf(String::isNotBlank) ?: return null
        require(encoded.length <= 80_000_000) { "A wallpaper image in the backup is too large." }
        return runCatching { Base64.decode(encoded, Base64.DEFAULT) }
            .getOrElse { throw IllegalArgumentException("A wallpaper image in the backup is invalid.") }
    }

    private fun saveWallpaperAsset(name: String, bytes: ByteArray): String {
        val directory = File(appContext.filesDir, "restored_wallpapers").apply { mkdirs() }
        val file = File(directory, "${name}_${UUID.randomUUID()}.img")
        file.writeBytes(bytes)
        return Uri.fromFile(file).toString()
    }

    fun updateInspection(enabled: Boolean) {
        _settings.value = _settings.value.copy(inspectionEnabled = enabled)
        prefs.edit().putBoolean(KEY_INSPECTION_ENABLED, enabled).apply()
    }

    fun updateHoldMillis(millis: Long) {
        val value = millis.coerceIn(150L, 750L)
        _settings.value = _settings.value.copy(holdToStartMillis = value)
        prefs.edit().putLong(KEY_HOLD_MILLIS, value).apply()
    }

    fun updateHaptic(enabled: Boolean) {
        _settings.value = _settings.value.copy(hapticFeedback = enabled)
        prefs.edit().putBoolean(KEY_HAPTIC, enabled).apply()
    }

    fun updateSmartAutoStart(enabled: Boolean) {
        _settings.value = _settings.value.copy(smartCubeAutoStart = enabled)
        prefs.edit().putBoolean(KEY_SMART_START, enabled).apply()
    }

    fun updateSmartAutoStop(enabled: Boolean) {
        _settings.value = _settings.value.copy(smartCubeAutoStop = enabled)
        prefs.edit().putBoolean(KEY_SMART_STOP, enabled).apply()
    }

    fun updateNavigationSwipe(enabled: Boolean) {
        _settings.value = _settings.value.copy(navigationSwipeEnabled = enabled)
        prefs.edit().putBoolean(KEY_NAVIGATION_SWIPE, enabled).apply()
    }

    fun updateTheme(theme: String) {
        _settings.value = _settings.value.copy(themeMode = theme)
        prefs.edit().putString(KEY_THEME, theme).apply()
    }

    fun updateColorTheme(theme: String) {
        val value = normalizeColorTheme(theme)
        _settings.value = _settings.value.copy(colorTheme = value)
        prefs.edit().putString(KEY_COLOR_THEME, value).apply()
    }

    private fun normalizeColorTheme(theme: String): String = when {
        theme in COLOR_THEMES -> theme
        CUSTOM_COLOR_PATTERN.matches(theme) -> theme.uppercase(java.util.Locale.ROOT)
        else -> "DYNAMIC"
    }

    fun updateHideTimerDuringSolve(hidden: Boolean) {
        _settings.value = _settings.value.copy(hideTimerDuringSolve = hidden)
        prefs.edit().putBoolean(KEY_HIDE_TIMER, hidden).apply()
    }

    fun updateGanTimerScale(scale: Float) {
        val value = scale.coerceIn(0.7f, 1.3f)
        _settings.value = _settings.value.copy(ganTimerScale = value)
        prefs.edit().putFloat(KEY_GAN_TIMER_SCALE, value).apply()
    }

    fun updateCubeScale(scale: Float) {
        val value = scale.coerceIn(0.7f, 1.3f)
        _settings.value = _settings.value.copy(cubeScale = value)
        prefs.edit().putFloat(KEY_CUBE_SCALE, value).apply()
    }

    fun updateCubeAppearance(appearance: String) {
        val value = appearance.takeIf { it == "CLASSIC" || it == "STICKERLESS" } ?: "CLASSIC"
        _settings.value = _settings.value.copy(cubeAppearance = value)
        prefs.edit().putString(KEY_CUBE_APPEARANCE, value).apply()
    }

    fun updateScrambleFontScale(scale: Float) {
        val value = scale.coerceIn(0.75f, 1.5f)
        _settings.value = _settings.value.copy(scrambleFontScale = value)
        prefs.edit().putFloat(KEY_SCRAMBLE_FONT_SCALE, value).apply()
    }

    fun updateTimerFontScale(scale: Float) {
        val value = scale.coerceIn(0.75f, 1.5f)
        _settings.value = _settings.value.copy(timerFontScale = value)
        prefs.edit().putFloat(KEY_TIMER_FONT_SCALE, value).apply()
    }

    fun updateWallpaper(landscape: Boolean, uri: String?) {
        val key = if (landscape) KEY_LANDSCAPE_WALLPAPER else KEY_PORTRAIT_WALLPAPER
        _settings.value = if (landscape) _settings.value.copy(landscapeWallpaperUri = uri)
        else _settings.value.copy(portraitWallpaperUri = uri)
        prefs.edit().apply {
            if (uri == null) remove(key) else putString(key, uri)
        }.apply()
    }

    /** Remove both orientations so the other image cannot reappear as a fallback. */
    fun removeAllWallpapers() {
        val oldUris = listOfNotNull(
            _settings.value.portraitWallpaperUri, _settings.value.landscapeWallpaperUri
        ).distinct()
        _settings.value = _settings.value.copy(
            portraitWallpaperUri = null, landscapeWallpaperUri = null,
            portraitWallpaperScale = 1f, landscapeWallpaperScale = 1f,
            portraitWallpaperOffsetX = 0f, portraitWallpaperOffsetY = 0f,
            landscapeWallpaperOffsetX = 0f, landscapeWallpaperOffsetY = 0f,
            portraitWallpaperRotation = 0, landscapeWallpaperRotation = 0,
            portraitWallpaperOverlayAlpha = -1f, landscapeWallpaperOverlayAlpha = -1f
        )
        prefs.edit().apply {
            listOf(
                KEY_PORTRAIT_WALLPAPER, KEY_LANDSCAPE_WALLPAPER,
                KEY_PORTRAIT_WALLPAPER_SCALE, KEY_PORTRAIT_WALLPAPER_X, KEY_PORTRAIT_WALLPAPER_Y,
                KEY_LANDSCAPE_WALLPAPER_SCALE, KEY_LANDSCAPE_WALLPAPER_X, KEY_LANDSCAPE_WALLPAPER_Y,
                KEY_PORTRAIT_WALLPAPER_ROTATION, KEY_LANDSCAPE_WALLPAPER_ROTATION,
                KEY_PORTRAIT_WALLPAPER_OVERLAY, KEY_LANDSCAPE_WALLPAPER_OVERLAY
            ).forEach { remove(it) }
        }.apply()
        oldUris.map(Uri::parse).filter { it.scheme == "content" }.forEach { uri ->
            runCatching {
                appContext.contentResolver.releasePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
        // Only remove copies owned by Cubyy. Original media remains untouched.
        File(appContext.filesDir, "restored_wallpapers").deleteRecursively()
    }

    // A shared image also shares its transform until this orientation is edited.
    private fun detachWallpaperForEditing(landscape: Boolean) {
        val current = _settings.value
        val targetUri = if (landscape) current.landscapeWallpaperUri else current.portraitWallpaperUri
        val source = current.wallpaperFor(landscape)
        if (targetUri != null || source.uri == null) return
        _settings.value = if (landscape) current.copy(
            landscapeWallpaperUri = source.uri, landscapeWallpaperScale = source.scale,
            landscapeWallpaperOffsetX = source.offsetX, landscapeWallpaperOffsetY = source.offsetY,
            landscapeWallpaperRotation = source.rotation, landscapeWallpaperOverlayAlpha = source.overlayAlpha
        ) else current.copy(
            portraitWallpaperUri = source.uri, portraitWallpaperScale = source.scale,
            portraitWallpaperOffsetX = source.offsetX, portraitWallpaperOffsetY = source.offsetY,
            portraitWallpaperRotation = source.rotation, portraitWallpaperOverlayAlpha = source.overlayAlpha
        )
        prefs.edit().apply {
            putString(if (landscape) KEY_LANDSCAPE_WALLPAPER else KEY_PORTRAIT_WALLPAPER, source.uri)
            putFloat(if (landscape) KEY_LANDSCAPE_WALLPAPER_SCALE else KEY_PORTRAIT_WALLPAPER_SCALE, source.scale)
            putFloat(if (landscape) KEY_LANDSCAPE_WALLPAPER_X else KEY_PORTRAIT_WALLPAPER_X, source.offsetX)
            putFloat(if (landscape) KEY_LANDSCAPE_WALLPAPER_Y else KEY_PORTRAIT_WALLPAPER_Y, source.offsetY)
            putInt(if (landscape) KEY_LANDSCAPE_WALLPAPER_ROTATION else KEY_PORTRAIT_WALLPAPER_ROTATION, source.rotation)
            putFloat(if (landscape) KEY_LANDSCAPE_WALLPAPER_OVERLAY else KEY_PORTRAIT_WALLPAPER_OVERLAY, source.overlayAlpha)
        }.apply()
    }

    fun updateWallpaperTransform(landscape: Boolean, scale: Float, offsetX: Float, offsetY: Float) {
        detachWallpaperForEditing(landscape)
        val safeScale = scale.coerceIn(0.35f, 6f)
        val safeX = offsetX.coerceIn(-1f, 1f)
        val safeY = offsetY.coerceIn(-1f, 1f)
        _settings.value = if (landscape) {
            _settings.value.copy(
                landscapeWallpaperScale = safeScale,
                landscapeWallpaperOffsetX = safeX,
                landscapeWallpaperOffsetY = safeY
            )
        } else {
            _settings.value.copy(
                portraitWallpaperScale = safeScale,
                portraitWallpaperOffsetX = safeX,
                portraitWallpaperOffsetY = safeY
            )
        }
        val scaleKey = if (landscape) KEY_LANDSCAPE_WALLPAPER_SCALE else KEY_PORTRAIT_WALLPAPER_SCALE
        val xKey = if (landscape) KEY_LANDSCAPE_WALLPAPER_X else KEY_PORTRAIT_WALLPAPER_X
        val yKey = if (landscape) KEY_LANDSCAPE_WALLPAPER_Y else KEY_PORTRAIT_WALLPAPER_Y
        prefs.edit().putFloat(scaleKey, safeScale).putFloat(xKey, safeX).putFloat(yKey, safeY).apply()
    }

    fun rotateWallpaperClockwise(landscape: Boolean) {
        detachWallpaperForEditing(landscape)
        val key = if (landscape) KEY_LANDSCAPE_WALLPAPER_ROTATION else KEY_PORTRAIT_WALLPAPER_ROTATION
        val current = if (landscape) _settings.value.landscapeWallpaperRotation else _settings.value.portraitWallpaperRotation
        val rotation = (current + 90) % 360
        _settings.value = if (landscape) {
            _settings.value.copy(landscapeWallpaperRotation = rotation)
        } else {
            _settings.value.copy(portraitWallpaperRotation = rotation)
        }
        prefs.edit().putInt(key, rotation).apply()
    }

    fun updateWallpaperOverlay(landscape: Boolean, alpha: Float?) {
        detachWallpaperForEditing(landscape)
        val safeAlpha = alpha?.coerceIn(0f, 0.85f) ?: -1f
        val key = if (landscape) KEY_LANDSCAPE_WALLPAPER_OVERLAY else KEY_PORTRAIT_WALLPAPER_OVERLAY
        _settings.value = if (landscape) {
            _settings.value.copy(landscapeWallpaperOverlayAlpha = safeAlpha)
        } else {
            _settings.value.copy(portraitWallpaperOverlayAlpha = safeAlpha)
        }
        prefs.edit().apply {
            if (alpha == null) remove(key) else putFloat(key, safeAlpha)
        }.apply()
    }

    private fun loadWallpaperOverlay(key: String): Float =
        prefs.getFloat(key, -1f).let { if (it < 0f) -1f else it.coerceIn(0f, 0.85f) }

    fun updateAppFont(font: String) {
        val value = font.takeIf { it in FONT_OPTIONS } ?: "SANS"
        _settings.value = _settings.value.copy(appFont = value)
        prefs.edit().putString(KEY_APP_FONT, value).apply()
    }

    fun updateTimerFont(font: String) {
        val value = font.takeIf { it in TIMER_FONT_OPTIONS } ?: "APP"
        _settings.value = _settings.value.copy(timerFont = value)
        prefs.edit().putString(KEY_TIMER_FONT, value).apply()
    }

}

internal data class SettingsRepositoryBackupSnapshot(
    val settings: UserSettings,
    val portraitWallpaperBytes: ByteArray?,
    val landscapeWallpaperBytes: ByteArray?
)

private fun Int.normalizedRotation(): Int = ((this % 360) + 360) % 360


private fun String?.validPreviewPosition(): String = this?.takeIf { it in setOf("LEFT", "CENTER", "RIGHT") } ?: "RIGHT"
