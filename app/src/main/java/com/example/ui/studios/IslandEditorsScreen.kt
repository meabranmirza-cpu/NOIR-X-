package com.example.ui.studios

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.compat.ApiCompat
import com.example.core.model.DynamicIslandConfig
import com.example.core.model.DynamicIslandSize
import com.example.core.model.MusicIslandConfig
import com.example.core.model.MusicIslandTheme
import com.example.core.model.StatusBarClockFormat
import com.example.core.model.StatusBarConfig
import com.example.core.model.StatusBarLayout
import com.example.core.model.SuperIslandConfig
import com.example.core.model.SuperIslandLayout
import com.example.core.model.VisualizerMode
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassPanel
import com.example.designsystem.LiquidGlassSlider
import com.example.designsystem.LiquidGlassSwitch
import com.example.designsystem.LiquidGlassToolbar
import com.example.launcher.NoirLauncherViewModel
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.live.NoirDynamicIslandBar
import com.example.ui.live.NoirMusicIslandCard
import com.example.ui.live.NoirMusicVisualizerCanvas
import com.example.ui.live.NoirStatusBarCompanion
import com.example.ui.live.NoirSuperIslandStack
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig
import kotlinx.coroutines.delay
import java.util.Locale

// Screen 9: Dynamic Island Editor
@Composable
fun DynamicIslandEditorScreen(
    viewModel: NoirLauncherViewModel,
    onOpenNotifications: () -> Unit,
    onOpenChargingSpace: () -> Unit,
    onOpenMusicEditor: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.dynamicIsland
    val battery by viewModel.batteryState.collectAsStateWithLifecycle()
    val media by viewModel.mediaState.collectAsStateWithLifecycle()
    val live by viewModel.liveActivityState.collectAsStateWithLifecycle()
    val control by viewModel.controlState.collectAsStateWithLifecycle()
    val notifications by viewModel.activeNotifications.collectAsStateWithLifecycle()

    StudioScaffold(
        title = "NOIR Dynamic Island",
        subtitle = "Interactive live pill & activity modules",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(dynamicIsland = DynamicIslandConfig()) } }
    ) {
        LiquidGlassPanel(title = "Live Preview") {
            NoirDynamicIslandBar(
                battery = battery,
                media = media,
                liveActivity = live,
                control = control,
                notifications = notifications,
                onTogglePlayPause = { viewModel.mediaController.togglePlayPause() },
                onSkipNext = { viewModel.mediaController.skipNext() },
                onSkipPrev = { viewModel.mediaController.skipPrevious() },
                onToggleTimer = { viewModel.clockTimerEngine.toggleTimer() },
                onResetTimer = { viewModel.clockTimerEngine.resetTimer() },
                onToggleStopwatch = { viewModel.clockTimerEngine.toggleStopwatch() },
                onOpenNotifications = onOpenNotifications,
                onOpenChargingSpace = onOpenChargingSpace,
                onOpenMusicEditor = onOpenMusicEditor
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LiquidGlassButton(
                    text = if (live.timerRunning) "Pause Timer" else "Start 5m Timer",
                    icon = Icons.Rounded.Timer,
                    primary = false,
                    onClick = { viewModel.clockTimerEngine.toggleTimer() },
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (media.isPlaying) "Pause Audio" else "Ambient Test",
                    icon = Icons.Rounded.MusicNote,
                    primary = false,
                    onClick = { viewModel.mediaController.togglePlayPause() },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        LiquidGlassPanel(title = "Pill Size & Transparency") {
            StudioSwitchRow("Enable Dynamic Island", cfg.enabled) { v ->
                viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(enabled = v)) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                DynamicIslandSize.entries.forEach { sz ->
                    LiquidGlassButton(
                        text = sz.label,
                        primary = cfg.size == sz,
                        onClick = { viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(size = sz)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LiquidGlassSlider(
                label = "Opacity",
                value = cfg.transparency,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(transparency = v)) } },
                valueRange = 0.50f..0.98f,
                valueText = "${(cfg.transparency * 100).toInt()}%"
            )
            ColorChipSelector(
                label = "Island Glow Color",
                selectedHex = cfg.accentHex,
                onSelect = { hex -> viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(accentHex = hex)) } }
            )
        }

        LiquidGlassPanel(title = "Live Activity Modules & Gestures") {
            StudioSwitchRow("Music Playback", cfg.showMusic) { v -> viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(showMusic = v)) } }
            StudioSwitchRow("Battery & Charging %", cfg.showBatteryCharging) { v -> viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(showBatteryCharging = v)) } }
            StudioSwitchRow("Timer & Stopwatch", cfg.showTimerStopwatch) { v -> viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(showTimerStopwatch = v)) } }
            StudioSwitchRow("Next Alarm Indicator", cfg.showAlarm) { v -> viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(showAlarm = v)) } }
            StudioSwitchRow("Notifications", cfg.showNotifications) { v -> viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(showNotifications = v)) } }
            StudioSwitchRow("Tap Pill to Expand", cfg.tapToExpand) { v -> viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(tapToExpand = v)) } }
            StudioSwitchRow("Horizontal Swipe Tabs", cfg.swipeToSwitchCard) { v -> viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(swipeToSwitchCard = v)) } }
        }
    }
}

// Screen 10: Interactive Music Island & Visualizer Editor
@Composable
fun MusicIslandEditorScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.musicIsland
    val media by viewModel.mediaState.collectAsStateWithLifecycle()
    val hasNotifAccess by viewModel.hasNotificationAccess.collectAsStateWithLifecycle()

    StudioScaffold(
        title = "Music Island & Visualizer",
        subtitle = "Media session controls & 5 real-time visualizer engines",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(musicIsland = MusicIslandConfig()) } }
    ) {
        NoirMusicIslandCard(
            media = media,
            onTogglePlayPause = { viewModel.mediaController.togglePlayPause() },
            onSkipNext = { viewModel.mediaController.skipNext() },
            onSkipPrev = { viewModel.mediaController.skipPrevious() },
            onSeekTo = { viewModel.mediaController.seekTo(it) }
        )

        if (!hasNotifAccess) {
            LiquidGlassPanel(
                title = "Connect External Music Players",
                subtitle = "Spotify, YouTube Music, Apple Music & local players"
            ) {
                Text(
                    text = "Grant Notification Access to mirror active system media sessions. Or tap Play above to test NOIR's built-in Ambient Synth.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LiquidGlassButton(
                    text = "Open Notification Access",
                    icon = Icons.Rounded.Notifications,
                    primary = false,
                    onClick = { ApiCompat.openNotificationListenerSettings(context) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        LiquidGlassPanel(title = "Music Island Settings") {
            StudioSwitchRow("Enable Music Island", cfg.enabled) { v -> viewModel.updateStudioConfig { it.copy(musicIsland = it.musicIsland.copy(enabled = v)) } }
            StudioSwitchRow("Compact Mini-Player", cfg.miniPlayerCompact) { v -> viewModel.updateStudioConfig { it.copy(musicIsland = it.musicIsland.copy(miniPlayerCompact = v)) } }
            StudioSwitchRow("Enable Audio Visualizer", cfg.visualizerEnabled) { v -> viewModel.updateStudioConfig { it.copy(musicIsland = it.musicIsland.copy(visualizerEnabled = v)) } }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Music Island Theme", style = MaterialTheme.typography.labelMedium, color = palette.mintHighlight)
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MusicIslandTheme.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { t ->
                            LiquidGlassButton(
                                text = t.label,
                                primary = cfg.theme == t,
                                onClick = { viewModel.updateStudioConfig { it.copy(musicIsland = it.musicIsland.copy(theme = t)) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        LiquidGlassPanel(title = "NOIR Visualizer Studio") {
            NoirMusicVisualizerCanvas(
                isPlaying = true,
                mode = cfg.visualizerMode,
                accentColor = Color(cfg.visualizerAccentHex),
                speedMultiplier = cfg.visualizerSpeed,
                modifier = Modifier.fillMaxWidth().height(54.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VisualizerMode.entries.forEach { mode ->
                    LiquidGlassButton(
                        text = mode.label,
                        primary = cfg.visualizerMode == mode,
                        onClick = { viewModel.updateStudioConfig { it.copy(musicIsland = it.musicIsland.copy(visualizerMode = mode)) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassSlider(
                label = "Visualizer Speed",
                value = cfg.visualizerSpeed,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(musicIsland = it.musicIsland.copy(visualizerSpeed = v)) } },
                valueRange = 0.4f..2.0f,
                valueText = "${String.format(Locale.US, "%.1f", cfg.visualizerSpeed)}x"
            )
            ColorChipSelector(
                label = "Visualizer Accent",
                selectedHex = cfg.visualizerAccentHex,
                onSelect = { hex -> viewModel.updateStudioConfig { it.copy(musicIsland = it.musicIsland.copy(visualizerAccentHex = hex)) } }
            )
        }
    }
}

// Screen 11: NOIR Super Island Editor
@Composable
fun SuperIslandEditorScreen(
    viewModel: NoirLauncherViewModel,
    onOpenMusicEditor: () -> Unit,
    onOpenChargingSpace: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSmartHub: () -> Unit,
    onBack: () -> Unit
) {
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.superIsland
    val battery by viewModel.batteryState.collectAsStateWithLifecycle()
    val media by viewModel.mediaState.collectAsStateWithLifecycle()
    val live by viewModel.liveActivityState.collectAsStateWithLifecycle()
    val control by viewModel.controlState.collectAsStateWithLifecycle()
    val notifications by viewModel.activeNotifications.collectAsStateWithLifecycle()

    StudioScaffold(
        title = "NOIR Super Island",
        subtitle = "Stacked multi-activity interactive cards",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(superIsland = SuperIslandConfig()) } }
    ) {
        LiquidGlassPanel(title = "Live Super Island Preview") {
            NoirSuperIslandStack(
                battery = battery,
                media = media,
                liveActivity = live,
                control = control,
                notifications = notifications,
                onOpenMusicEditor = onOpenMusicEditor,
                onOpenChargingSpace = onOpenChargingSpace,
                onOpenNotifications = onOpenNotifications,
                onOpenSmartHub = onOpenSmartHub,
                onToggleTimer = { viewModel.clockTimerEngine.toggleTimer() }
            )
        }

        LiquidGlassPanel(title = "Layout Style") {
            StudioSwitchRow("Enable Super Island on Home", cfg.enabled) { v ->
                viewModel.updateStudioConfig { it.copy(superIsland = it.superIsland.copy(enabled = v)) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SuperIslandLayout.entries.forEach { layout ->
                    LiquidGlassButton(
                        text = layout.label,
                        primary = cfg.layout == layout,
                        onClick = { viewModel.updateStudioConfig { it.copy(superIsland = it.superIsland.copy(layout = layout)) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        LiquidGlassPanel(title = "Active Activity Cards") {
            StudioSwitchRow("Music Activity Card", cfg.showMusicCard) { v -> viewModel.updateStudioConfig { it.copy(superIsland = it.superIsland.copy(showMusicCard = v)) } }
            StudioSwitchRow("Charging & Battery Card", cfg.showChargingCard) { v -> viewModel.updateStudioConfig { it.copy(superIsland = it.superIsland.copy(showChargingCard = v)) } }
            StudioSwitchRow("Timer & Stopwatch Card", cfg.showTimerCard) { v -> viewModel.updateStudioConfig { it.copy(superIsland = it.superIsland.copy(showTimerCard = v)) } }
            StudioSwitchRow("Notifications Card", cfg.showNotificationsCard) { v -> viewModel.updateStudioConfig { it.copy(superIsland = it.superIsland.copy(showNotificationsCard = v)) } }
            StudioSwitchRow("Alarm & Connectivity Card", cfg.showAlarmCard) { v -> viewModel.updateStudioConfig { it.copy(superIsland = it.superIsland.copy(showAlarmCard = v)) } }
        }
    }
}

// Screen 12: NOIR Status Bar Editor
@Composable
fun StatusBarEditorScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.statusBar
    val battery by viewModel.batteryState.collectAsStateWithLifecycle()
    val control by viewModel.controlState.collectAsStateWithLifecycle()
    val notifications by viewModel.activeNotifications.collectAsStateWithLifecycle()
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(5_000L)
        }
    }

    StudioScaffold(
        title = "NOIR Status Bar",
        subtitle = "In-app companion bar inside NOIR X surfaces",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(statusBar = StatusBarConfig()) } }
    ) {
        LiquidGlassPanel(
            title = "Live Preview",
            subtitle = "Note: Renders cleanly inside NOIR X screens without altering OS system bars."
        ) {
            NoirStatusBarCompanion(
                timeMs = nowMs,
                battery = battery,
                control = control,
                notificationCount = notifications.size,
                configOverride = cfg
            )
        }

        LiquidGlassPanel(title = "Layout & Clock") {
            StudioSwitchRow("Show NOIR Status Bar", cfg.enabled) { v ->
                viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(enabled = v)) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatusBarLayout.entries.forEach { l ->
                    LiquidGlassButton(
                        text = l.label,
                        primary = cfg.layout == l,
                        onClick = { viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(layout = l)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatusBarClockFormat.entries.forEach { f ->
                    LiquidGlassButton(
                        text = f.label,
                        primary = cfg.clockFormat == f,
                        onClick = { viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(clockFormat = f)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        LiquidGlassPanel(title = "Indicators & Styling") {
            StudioSwitchRow("Show Date", cfg.showDate) { v -> viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(showDate = v)) } }
            StudioSwitchRow("Battery Percentage", cfg.showBatteryPercent) { v -> viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(showBatteryPercent = v)) } }
            StudioSwitchRow("Wi-Fi Indicator", cfg.showWifi) { v -> viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(showWifi = v)) } }
            StudioSwitchRow("Cellular Indicator", cfg.showCellular) { v -> viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(showCellular = v)) } }
            StudioSwitchRow("Notification Badge", cfg.showNotificationIndicator) { v -> viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(showNotificationIndicator = v)) } }
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassSlider(
                label = "Bar Glass Opacity",
                value = cfg.bgAlpha,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(bgAlpha = v)) } },
                valueRange = 0.15f..0.95f,
                valueText = "${(cfg.bgAlpha * 100).toInt()}%"
            )
            LiquidGlassSlider(
                label = "Side Padding",
                value = cfg.horizontalPaddingDp,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(horizontalPaddingDp = v)) } },
                valueRange = 8f..28f,
                valueText = "${cfg.horizontalPaddingDp.toInt()}dp"
            )
            ColorChipSelector(
                label = "Icon & Text Tint",
                selectedHex = cfg.tintHex,
                onSelect = { hex -> viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(tintHex = hex)) } }
            )
        }
    }
}
