package com.cubyy.timer

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.blur
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Scaffold
import com.cubyy.timer.ui.localization.Text
import com.cubyy.timer.ui.localization.LocalAppLanguage
import com.cubyy.timer.ui.localization.FirstRunSetupDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.cubyy.timer.data.SettingsRepository
import com.cubyy.timer.data.UserSettings
import com.cubyy.timer.data.SolveRepository
import com.cubyy.timer.smartcube.SmartCubeManager
import com.cubyy.timer.timer.TimerEngine
import com.cubyy.timer.timer.TimerStatus
import com.cubyy.timer.ui.screens.HistoryScreen
import com.cubyy.timer.ui.screens.SettingsScreen
import com.cubyy.timer.ui.screens.TimerScreen
import com.cubyy.timer.ui.components.ConfettiOverlay
import com.cubyy.timer.ui.components.AppWallpaperLayer
import com.cubyy.timer.ui.components.WallpaperImage
import com.cubyy.timer.ui.theme.CubyyTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var solveRepository: SolveRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var smartCubeManager: SmartCubeManager
    private lateinit var timerEngine: TimerEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize core dependencies
        solveRepository = SolveRepository(applicationContext)
        settingsRepository = SettingsRepository(applicationContext)
        smartCubeManager = SmartCubeManager(applicationContext)
        timerEngine = TimerEngine(applicationContext, solveRepository, settingsRepository, smartCubeManager)
        smartCubeManager.reconnectToLastCubeIfPermitted()

        setContent {
            val settings by settingsRepository.settings.collectAsState()

            val isDark = when (settings.themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            CompositionLocalProvider(LocalAppLanguage provides settings.language) {
                SideEffect { Locale.setDefault(Locale.forLanguageTag(settings.language)) }
                CubyyTheme(
                    darkTheme = isDark,
                    dynamicColor = settings.colorTheme == "DYNAMIC",
                    colorTheme = settings.colorTheme,
                    appFont = settings.appFont
                ) {
                    MainAppContainer(
                        timerEngine = timerEngine,
                        solveRepository = solveRepository,
                        settingsRepository = settingsRepository,
                        smartCubeManager = smartCubeManager
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onPause() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        super.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        smartCubeManager.disconnect()
    }
}

sealed class NavigationTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Timer : NavigationTab("Timer", Icons.Filled.Timer, Icons.Outlined.Timer)
    data object Stats : NavigationTab("Stats", Icons.Filled.BarChart, Icons.Outlined.BarChart)
    data object Settings : NavigationTab("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun MainAppContainer(
    timerEngine: TimerEngine,
    solveRepository: SolveRepository,
    settingsRepository: SettingsRepository,
    smartCubeManager: SmartCubeManager
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var settingsRootRequest by remember { mutableIntStateOf(0) }
    val tabStateHolder = rememberSaveableStateHolder()
    val userSettings by settingsRepository.settings.collectAsState()
    val wallpaperDarkTheme = when (userSettings.themeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }
    val connectedDevice by smartCubeManager.connectedDevice.collectAsState()
    val timerStatus by timerEngine.status.collectAsState()
    val personalBestEvent by timerEngine.personalBestEvent.collectAsState()
    var showConfetti by remember { mutableStateOf(false) }
    LaunchedEffect(personalBestEvent) {
        if (personalBestEvent > 0L) showConfetti = true
    }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp
    val useSideNavigation = configuration.smallestScreenWidthDp >= 600 || isLandscape
    val tabs = remember {
        listOf(
            NavigationTab.Timer,
            NavigationTab.Stats,
            NavigationTab.Settings
        )
    }

    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
    AppWallpaperLayer(userSettings, wallpaperDarkTheme, Modifier.matchParentSize())
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        bottomBar = {
            if (!useSideNavigation) {
                FloatingTabBar(
                    settings = userSettings,
                    darkTheme = wallpaperDarkTheme,
                    tabs = tabs,
                    selectedTab = selectedTab,
                    onTabSelected = {
                        selectedTab = it
                        if (it == 2) settingsRootRequest++
                    }
                )
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useSideNavigation) {
                FloatingSideTabBar(
                    settings = userSettings,
                    darkTheme = wallpaperDarkTheme,
                    tabs = tabs,
                    selectedTab = selectedTab,
                    onTabSelected = {
                        selectedTab = it
                        if (it == 2) settingsRootRequest++
                    }
                )
            }
            AnimatedContent(
                targetState = selectedTab,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    if (useSideNavigation) {
                        (fadeIn(tween(190, easing = FastOutSlowInEasing)) +
                            slideInVertically(tween(210, easing = FastOutSlowInEasing)) { direction * it / 12 }) togetherWith
                            (fadeOut(tween(125, easing = FastOutLinearInEasing)) +
                                slideOutVertically(tween(150, easing = FastOutSlowInEasing)) { -direction * it / 12 })
                    } else {
                        (fadeIn(tween(190, easing = FastOutSlowInEasing)) +
                            slideInHorizontally(tween(210, easing = FastOutSlowInEasing)) { direction * it / 12 }) togetherWith
                            (fadeOut(tween(125, easing = FastOutLinearInEasing)) +
                                slideOutHorizontally(tween(150, easing = FastOutSlowInEasing)) { -direction * it / 12 })
                    }
                },
                contentKey = { it },
                label = "Fast tab transition"
            ) { destination ->
                tabStateHolder.SaveableStateProvider(destination) {
                    when (destination) {
                        0 -> TimerScreen(
                            timerEngine = timerEngine,
                            solveRepository = solveRepository,
                            smartCubeManager = smartCubeManager
                        )
                        1 -> HistoryScreen(
                            solveRepository = solveRepository,
                            cubeAppearance = userSettings.cubeAppearance,
                            smartCubeConnected = connectedDevice?.isTimer == false,
                            timerRunning = timerStatus == TimerStatus.RUNNING
                        )
                        2 -> SettingsScreen(
                            settingsRepository = settingsRepository,
                            solveRepository = solveRepository,
                        smartCubeManager = smartCubeManager,
                            rootRequest = settingsRootRequest
                        )
                    }
                }
            }
        }
    }
        if (showConfetti) {
            ConfettiOverlay(personalBestEvent) { showConfetti = false }
        }
        if (!userSettings.setupCompleted) {
            FirstRunSetupDialog(
                settings = userSettings,
                onSkip = settingsRepository::completeFirstRunSetup,
                onComplete = { language, themeMode, colorTheme, appFont ->
                    settingsRepository.updateLanguage(language)
                    settingsRepository.updateTheme(themeMode)
                    settingsRepository.updateColorTheme(colorTheme)
                    settingsRepository.updateAppFont(appFont)
                    settingsRepository.completeFirstRunSetup()
                }
            )
        }
    }
}

@Composable
private fun FloatingTabBar(
    settings: UserSettings,
    darkTheme: Boolean,
    tabs: List<NavigationTab>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val outerShape = RoundedCornerShape(32.dp)
    val configuration = LocalConfiguration.current
    val landscape = configuration.screenWidthDp > configuration.screenHeightDp
    val wallpaperUri = if (landscape) {
        settings.landscapeWallpaperUri ?: settings.portraitWallpaperUri
    } else {
        settings.portraitWallpaperUri ?: settings.landscapeWallpaperUri
    }
    val wallpaperScale = if (landscape) settings.landscapeWallpaperScale else settings.portraitWallpaperScale
    val wallpaperOffsetX = if (landscape) settings.landscapeWallpaperOffsetX else settings.portraitWallpaperOffsetX
    val wallpaperOffsetY = if (landscape) settings.landscapeWallpaperOffsetY else settings.portraitWallpaperOffsetY
    val wallpaperRotation = if (landscape) settings.landscapeWallpaperRotation else settings.portraitWallpaperRotation
    Box(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 4.dp),
            shape = outerShape,
            color = if (wallpaperUri == null) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.94f)
            } else Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = if (wallpaperUri == null) 2.dp else 0.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f))
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .pointerInput(selectedTab, tabs.size) {
                    var horizontalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            val threshold = 48.dp.toPx()
                            if (horizontalDrag > threshold) onTabSelected((selectedTab + 1).coerceAtMost(tabs.lastIndex))
                            if (horizontalDrag < -threshold) onTabSelected((selectedTab - 1).coerceAtLeast(0))
                            horizontalDrag = 0f
                        },
                        onDragCancel = { horizontalDrag = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            horizontalDrag += dragAmount
                        }
                    )
                    }
                ) {
            if (wallpaperUri != null) {
                WallpaperImage(
                    uri = wallpaperUri,
                    scale = wallpaperScale,
                    offsetX = wallpaperOffsetX,
                    offsetY = wallpaperOffsetY,
                    modifier = Modifier.fillMaxSize().blur(16.dp),
                    rotationDegrees = wallpaperRotation.toFloat(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    Modifier.fillMaxSize().background(
                        MaterialTheme.colorScheme.surface.copy(alpha = if (darkTheme) 0.56f else 0.48f)
                    )
                )
            }
            val itemWidth: Dp = maxWidth / tabs.size
            val indicatorOffset = animateDpAsState(
                targetValue = itemWidth * selectedTab,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 520f),
                label = "Tab selection indicator"
            )
            Surface(
                modifier = Modifier
                    .offset { IntOffset(x = indicatorOffset.value.roundToPx(), y = 0) }
                    .padding(4.dp)
                    .width(itemWidth - 8.dp)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f),
                tonalElevation = 0.dp
            ) {}
            Row(Modifier.fillMaxSize().zIndex(1f)) {
                tabs.forEachIndexed { index, tab ->
                    val selected = selectedTab == index
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(interactionSource = null, indication = null) { onTabSelected(index) },
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.title,
                            modifier = Modifier.size(21.dp),
                            tint = if (selected) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun FloatingSideTabBar(
    settings: UserSettings,
    darkTheme: Boolean,
    tabs: List<NavigationTab>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val configuration = LocalConfiguration.current
    val landscape = configuration.screenWidthDp > configuration.screenHeightDp
    val wallpaperUri = if (landscape) {
        settings.landscapeWallpaperUri ?: settings.portraitWallpaperUri
    } else {
        settings.portraitWallpaperUri ?: settings.landscapeWallpaperUri
    }
    val wallpaperScale = if (landscape) settings.landscapeWallpaperScale else settings.portraitWallpaperScale
    val wallpaperOffsetX = if (landscape) settings.landscapeWallpaperOffsetX else settings.portraitWallpaperOffsetX
    val wallpaperOffsetY = if (landscape) settings.landscapeWallpaperOffsetY else settings.portraitWallpaperOffsetY
    val wallpaperRotation = if (landscape) settings.landscapeWallpaperRotation else settings.portraitWallpaperRotation

    Box(
        modifier = Modifier.width(82.dp).fillMaxHeight().padding(vertical = 14.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Surface(
            modifier = Modifier.width(66.dp).heightIn(max = 360.dp).fillMaxHeight(0.82f),
            shape = RoundedCornerShape(32.dp),
            color = if (wallpaperUri == null) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.94f)
            else Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = if (wallpaperUri == null) 2.dp else 0.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f))
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().pointerInput(selectedTab, tabs.size) {
                    var verticalDrag = 0f
                    detectVerticalDragGestures(
                        onDragEnd = {
                            val threshold = 40.dp.toPx()
                                if (verticalDrag < -threshold) onTabSelected((selectedTab - 1).coerceAtLeast(0))
                                if (verticalDrag > threshold) onTabSelected((selectedTab + 1).coerceAtMost(tabs.lastIndex))
                            verticalDrag = 0f
                        },
                        onDragCancel = { verticalDrag = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            verticalDrag += dragAmount
                        }
                    )
                },
                contentAlignment = androidx.compose.ui.Alignment.TopCenter
            ) {
                if (wallpaperUri != null) {
                    WallpaperImage(
                        uri = wallpaperUri,
                        scale = wallpaperScale,
                        offsetX = wallpaperOffsetX,
                        offsetY = wallpaperOffsetY,
                        modifier = Modifier.fillMaxSize().blur(16.dp),
                        rotationDegrees = wallpaperRotation.toFloat(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        Modifier.fillMaxSize().background(
                            MaterialTheme.colorScheme.surface.copy(alpha = if (darkTheme) 0.56f else 0.48f)
                        )
                    )
                }
                val itemHeight = maxHeight / tabs.size
                val indicatorOffset = animateDpAsState(
                    targetValue = itemHeight * selectedTab,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 520f),
                    label = "Side tab indicator"
                )
                Surface(
                    modifier = Modifier
                        .offset { IntOffset(x = 0, y = indicatorOffset.value.roundToPx()) }
                        .padding(5.dp)
                        .fillMaxWidth()
                        .height(itemHeight - 10.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)
                ) {}
                Column(Modifier.fillMaxSize().zIndex(1f)) {
                    tabs.forEachIndexed { index, tab ->
                        val selected = selectedTab == index
                        Column(
                            modifier = Modifier.weight(1f).fillMaxWidth()
                                .clickable(interactionSource = null, indication = null) { onTabSelected(index) },
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.title,
                                modifier = Modifier.size(21.dp),
                                tint = if (selected) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                tab.title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}


