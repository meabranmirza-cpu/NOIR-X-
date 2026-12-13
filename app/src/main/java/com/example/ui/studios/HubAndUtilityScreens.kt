package com.example.ui.studios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.compat.ApiCompat
import com.example.core.model.ControlCenterStudioConfig
import com.example.core.model.ControlTileType
import com.example.core.model.GestureAction
import com.example.core.model.GestureConfig
import com.example.core.model.NoirWidgetKind
import com.example.core.model.NotificationLayoutStyle
import com.example.core.model.NotificationStudioConfig
import com.example.core.model.SwipeDownAction
import com.example.core.model.TileSizeOption
import com.example.core.model.WidgetStudioConfig
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassPanel
import com.example.designsystem.LiquidGlassSlider
import com.example.designsystem.LiquidGlassSwitch
import com.example.launcher.NoirLauncherViewModel
import com.example.live.NoirClockTimerEngine
import com.example.ui.live.NoirMusicIslandCard
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig
import kotlinx.coroutines.delay
import java.util.Locale

// Screen 21: NOIR Smart Hub (Combined Control Center, Smart Cards, Ambient, Focus, Battery, Timer)
@Composable
fun SmartHubScreen(
    viewModel: NoirLauncherViewModel,
    onOpenControlCenter: () -> Unit,
    onOpenStandby: () -> Unit,
    onOpenCharging: () -> Unit,
    onOpenAmbient: () -> Unit,
    onOpenFocusSpace: () -> Unit,
    onOpenNotifications: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val battery by viewModel.batteryState.collectAsStateWithLifecycle()
    val media by viewModel.mediaState.collectAsStateWithLifecycle()
    val live by viewModel.liveActivityState.collectAsStateWithLifecycle()
    val caps by viewModel.deviceCapabilities.collectAsStateWithLifecycle()
    val notifications by viewModel.activeNotifications.collectAsStateWithLifecycle()

    StudioScaffold(
        title = "NOIR Smart Hub",
        subtitle = "Unified Live Spaces, Timer, Battery & Quick Control",
        onBack = onBack
    ) {
        NoirMusicIslandCard(
            media = media,
            onTogglePlayPause = { viewModel.mediaController.togglePlayPause() },
            onSkipNext = { viewModel.mediaController.skipNext() },
            onSkipPrev = { viewModel.mediaController.skipPrevious() },
            onSeekTo = { viewModel.mediaController.seekTo(it) }
        )

        LiquidGlassPanel(
            title = "Timer & Stopwatch",
            subtitle = live.nextAlarmLabel?.let { "Next Alarm: $it" } ?: "No upcoming alarm"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = NoirClockTimerEngine.formatSeconds(live.timerRemainingSec),
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.textPrimary
                    )
                    Text("Countdown Timer", style = MaterialTheme.typography.labelSmall, color = palette.mintHighlight)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassButton(
                        text = if (live.timerRunning) "Pause" else "Start",
                        icon = if (live.timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        onClick = { viewModel.clockTimerEngine.toggleTimer() }
                    )
                    IconButton(onClick = { viewModel.clockTimerEngine.resetTimer() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer", tint = palette.mintHighlight)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = NoirClockTimerEngine.formatStopwatch(live.stopwatchElapsedMs),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.accentGlow
                    )
                    Text("Stopwatch (${live.stopwatchLaps.size} laps)", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LiquidGlassButton(
                        text = if (live.stopwatchRunning) "Stop" else "Go",
                        primary = false,
                        onClick = { viewModel.clockTimerEngine.toggleStopwatch() }
                    )
                    LiquidGlassButton(
                        text = "Lap",
                        primary = false,
                        onClick = { viewModel.clockTimerEngine.lapStopwatch() }
                    )
                    LiquidGlassButton(
                        text = "Reset",
                        primary = false,
                        onClick = { viewModel.clockTimerEngine.resetStopwatch() }
                    )
                }
            }
        }

        LiquidGlassPanel(title = "Battery & Device Space") {
            Text(
                text = "${battery.levelPercent}% • ${battery.plugTypeLabel} • ${battery.temperatureC}°C • RAM ${caps.availableRamMb}/${caps.totalRamMb}MB",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LiquidGlassButton(
                    text = "Charging Space",
                    icon = Icons.Rounded.BatteryChargingFull,
                    onClick = onOpenCharging,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Control Center",
                    icon = Icons.Rounded.Tune,
                    primary = false,
                    onClick = onOpenControlCenter,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        LiquidGlassPanel(title = "Immersive Spaces") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LiquidGlassButton(
                    text = "Standby Mode",
                    icon = Icons.Rounded.Bedtime,
                    onClick = onOpenStandby,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Ambient OLED",
                    icon = Icons.Rounded.Schedule,
                    primary = false,
                    onClick = onOpenAmbient,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LiquidGlassButton(
                    text = if (studio.focusSpace.enabled) "Focus Active" else "Focus Space",
                    icon = Icons.Rounded.DoNotDisturbOn,
                    primary = studio.focusSpace.enabled,
                    onClick = onOpenFocusSpace,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Alerts (${notifications.size})",
                    icon = Icons.Rounded.Notifications,
                    primary = false,
                    onClick = onOpenNotifications,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// Screen 6: Dedicated Home Screen Editor
@Composable
fun HomeEditorScreen(
    viewModel: NoirLauncherViewModel,
    onOpenClockStudio: () -> Unit,
    onOpenWallpaperStudio: () -> Unit,
    onOpenWidgetStudio: () -> Unit,
    onOpenLiquidDockEditor: () -> Unit,
    onBack: () -> Unit
) {
    val settings = LocalLauncherSettings.current
    val pages by viewModel.homePages.collectAsStateWithLifecycle()

    StudioScaffold(
        title = "Home Screen Editor",
        subtitle = "Grid layout, pages, dock slots & visual links",
        onBack = onBack
    ) {
        LiquidGlassPanel(title = "Home Grid & Layout") {
            LiquidGlassSlider(
                label = "Grid Columns",
                value = settings.gridColumns.toFloat(),
                onValueChange = { v -> viewModel.updateSettings { it.copy(gridColumns = v.toInt()) } },
                valueRange = 3f..6f,
                valueText = "${settings.gridColumns} cols"
            )
            LiquidGlassSlider(
                label = "Grid Rows",
                value = settings.gridRows.toFloat(),
                onValueChange = { v -> viewModel.updateSettings { it.copy(gridRows = v.toInt()) } },
                valueRange = 4f..7f,
                valueText = "${settings.gridRows} rows"
            )
            LiquidGlassSlider(
                label = "Dock App Slots",
                value = settings.dockSlotCount.toFloat(),
                onValueChange = { v -> viewModel.updateSettings { it.copy(dockSlotCount = v.toInt()) } },
                valueRange = 3f..5f,
                valueText = "${settings.dockSlotCount} apps"
            )
            StudioSwitchRow("Show Header Weather Chip", settings.showWeatherWidget) { v ->
                viewModel.updateSettings { it.copy(showWeatherWidget = v) }
            }
        }

        LiquidGlassPanel(title = "Home Pages (${pages.size})") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LiquidGlassButton(text = "Add Page", onClick = { viewModel.addHomePage() }, modifier = Modifier.weight(1f))
                if (pages.size > 1) {
                    LiquidGlassButton(
                        text = "Remove Last",
                        primary = false,
                        onClick = { viewModel.removeHomePage(pages.lastIndex) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        LiquidGlassPanel(title = "Home Visual Studios") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LiquidGlassButton(text = "Clock Studio", onClick = onOpenClockStudio, modifier = Modifier.weight(1f))
                LiquidGlassButton(text = "Liquid Dock", primary = false, onClick = onOpenLiquidDockEditor, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LiquidGlassButton(text = "Wallpapers", primary = false, onClick = onOpenWallpaperStudio, modifier = Modifier.weight(1f))
                LiquidGlassButton(text = "Widget Studio", icon = Icons.Rounded.Widgets, onClick = onOpenWidgetStudio, modifier = Modifier.weight(1f))
            }
        }
    }
}

// Screen 22: NOIR Widget Studio
@Composable
fun WidgetStudioScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.widgetStudio
    var noteDraft by remember(cfg.quickNoteText) { mutableStateOf(cfg.quickNoteText) }
    var noteSavedFeedback by remember { mutableStateOf(false) }

    LaunchedEffect(noteSavedFeedback) {
        if (noteSavedFeedback) {
            delay(1800L)
            noteSavedFeedback = false
        }
    }

    StudioScaffold(
        title = "NOIR Widget Studio",
        subtitle = "Add & style NOIR Quick Widgets on Home Page 1",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(widgetStudio = WidgetStudioConfig()) } }
    ) {
        LiquidGlassPanel(title = "Quick Widgets Library") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NoirWidgetKind.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { kind ->
                            LiquidGlassButton(
                                text = "+ ${kind.label.removePrefix("NOIR ")}",
                                primary = false,
                                onClick = {
                                    viewModel.addNoirWidget(0, kind)
                                    viewModel.showBanner("Added ${kind.label} to Home")
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        LiquidGlassPanel(title = "Quick Note Widget Content") {
            OutlinedTextField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                label = { Text("Quick Note") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassButton(
                text = if (noteSavedFeedback) "Saved ✓" else "Save Note",
                onClick = {
                    viewModel.updateStudioConfig { it.copy(widgetStudio = it.widgetStudio.copy(quickNoteText = noteDraft)) }
                    viewModel.showBanner("Quick Note saved")
                    noteSavedFeedback = true
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        LiquidGlassPanel(title = "Widget Glass Styling") {
            LiquidGlassSlider(
                label = "Widget Opacity",
                value = cfg.bgOpacity,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(widgetStudio = it.widgetStudio.copy(bgOpacity = v)) } },
                valueRange = 0.35f..0.96f,
                valueText = "${(cfg.bgOpacity * 100).toInt()}%"
            )
            LiquidGlassSlider(
                label = "Corner Radius",
                value = cfg.cornerRadiusDp,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(widgetStudio = it.widgetStudio.copy(cornerRadiusDp = v)) } },
                valueRange = 10f..36f,
                valueText = "${cfg.cornerRadiusDp.toInt()}dp"
            )
            LiquidGlassSlider(
                label = "Text Scale",
                value = cfg.textScale,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(widgetStudio = it.widgetStudio.copy(textScale = v)) } },
                valueRange = 0.8f..1.3f,
                valueText = "${(cfg.textScale * 100).toInt()}%"
            )
            ColorChipSelector(
                label = "Widget Accent Highlight",
                selectedHex = cfg.accentHex,
                onSelect = { hex -> viewModel.updateStudioConfig { it.copy(widgetStudio = it.widgetStudio.copy(accentHex = hex)) } }
            )
        }
    }
}

// Screen 20: NOIR Control Center Editor
@Composable
fun ControlCenterEditorScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.controlStudio

    StudioScaffold(
        title = "Control Center Editor",
        subtitle = "Tile sizes, active accents, reordering & sliders",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(controlStudio = ControlCenterStudioConfig()) } }
    ) {
        LiquidGlassPanel(title = "Tile Sizing & Surface") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TileSizeOption.entries.forEach { sz ->
                    LiquidGlassButton(
                        text = sz.label,
                        primary = cfg.tileSize == sz,
                        onClick = { viewModel.updateStudioConfig { it.copy(controlStudio = it.controlStudio.copy(tileSize = sz)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            StudioSwitchRow("Show Expandable Music Panel", cfg.showExpandableMusicPanel) { v ->
                viewModel.updateStudioConfig { it.copy(controlStudio = it.controlStudio.copy(showExpandableMusicPanel = v)) }
            }
            LiquidGlassSlider(
                label = "Inactive Tile Opacity",
                value = cfg.inactiveOpacity,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(controlStudio = it.controlStudio.copy(inactiveOpacity = v)) } },
                valueRange = 0.35f..0.92f,
                valueText = "${(cfg.inactiveOpacity * 100).toInt()}%"
            )
            ColorChipSelector(
                label = "Active Tile Accent",
                selectedHex = cfg.activeColorHex,
                onSelect = { hex -> viewModel.updateStudioConfig { it.copy(controlStudio = it.controlStudio.copy(activeColorHex = hex)) } }
            )
        }

        LiquidGlassPanel(title = "Enable & Reorder Control Tiles") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ControlTileType.entries.forEach { tile ->
                    val enabled = tile in settings.enabledControlTiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(tile.defaultTitle, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, modifier = Modifier.weight(1f))
                        if (enabled) {
                            IconButton(onClick = { viewModel.moveControlTile(tile, -1) }) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", tint = palette.mintHighlight)
                            }
                            IconButton(onClick = { viewModel.moveControlTile(tile, 1) }) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", tint = palette.mintHighlight)
                            }
                        }
                        LiquidGlassSwitch(
                            checked = enabled,
                            onCheckedChange = { viewModel.toggleControlTile(tile) },
                            contentDescription = tile.defaultTitle
                        )
                    }
                }
            }
        }
    }
}

// Screen 23: NOIR Gesture Settings
@Composable
fun GestureSettingsScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.gestures

    StudioScaffold(
        title = "NOIR Gesture Engine",
        subtitle = "Customize double tap, swipes & long press",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(gestures = GestureConfig()) } }
    ) {
        LiquidGlassPanel(title = "Engine Controls") {
            StudioSwitchRow("Enable Home Screen Gestures", cfg.enabled) { v ->
                viewModel.updateStudioConfig { it.copy(gestures = it.gestures.copy(enabled = v)) }
            }
            LiquidGlassSlider(
                label = "Gesture Sensitivity",
                value = cfg.sensitivity,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(gestures = it.gestures.copy(sensitivity = v)) } },
                valueRange = 0.5f..1.5f,
                valueText = "${String.format(Locale.US, "%.1f", cfg.sensitivity)}x"
            )
        }

        GestureActionPickerPanel("Double Tap Home Background", cfg.doubleTapAction) { act ->
            viewModel.updateStudioConfig { it.copy(gestures = it.gestures.copy(doubleTapAction = act)) }
        }
        GestureActionPickerPanel("Swipe Up on Home", cfg.swipeUpAction) { act ->
            viewModel.updateStudioConfig { it.copy(gestures = it.gestures.copy(swipeUpAction = act)) }
        }
        GestureActionPickerPanel("Swipe Down on Home", cfg.swipeDownAction) { act ->
            val mappedLegacy = when (act) {
                GestureAction.CONTROL_CENTER -> SwipeDownAction.CONTROL_CENTER
                GestureAction.SEARCH -> SwipeDownAction.SEARCH
                else -> SwipeDownAction.NOTIFICATION_CENTER
            }
            viewModel.updateSettingsAndStudio { s, st ->
                s.copy(swipeDownAction = mappedLegacy) to st.copy(gestures = st.gestures.copy(swipeDownAction = act))
            }
        }
        GestureActionPickerPanel("Long Press Empty Home Area", cfg.longPressAction) { act ->
            viewModel.updateStudioConfig { it.copy(gestures = it.gestures.copy(longPressAction = act)) }
        }
    }
}

@Composable
private fun GestureActionPickerPanel(
    title: String,
    current: GestureAction,
    onSelect: (GestureAction) -> Unit
) {
    LiquidGlassPanel(title = title, subtitle = "Selected: ${current.label}") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GestureAction.entries.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    pair.forEach { act ->
                        LiquidGlassButton(
                            text = act.label,
                            primary = current == act,
                            onClick = { onSelect(act) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

// Screen 24: NOIR Notification Settings
@Composable
fun NotificationSettingsScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val settings = LocalLauncherSettings.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.notificationStudio
    val hasAccess by viewModel.hasNotificationAccess.collectAsStateWithLifecycle()

    StudioScaffold(
        title = "Notification Island & Alerts",
        subtitle = "Grouping, privacy, island banners & local history",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(notificationStudio = NotificationStudioConfig()) } }
    ) {
        LiquidGlassPanel(
            title = "Android Notification Access",
            subtitle = if (hasAccess) "Granted" else "Not granted"
        ) {
            LiquidGlassButton(
                text = if (hasAccess) "Access Active — Manage" else "Open Notification Access",
                primary = !hasAccess,
                onClick = { ApiCompat.openNotificationListenerSettings(context) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        LiquidGlassPanel(title = "Notification Layout Style") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                NotificationLayoutStyle.entries.forEach { st ->
                    LiquidGlassButton(
                        text = st.label,
                        primary = cfg.layoutStyle == st,
                        onClick = { viewModel.updateStudioConfig { it.copy(notificationStudio = it.notificationStudio.copy(layoutStyle = st)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            StudioSwitchRow("Show Alerts inside Dynamic Island", cfg.islandBannerEnabled) { v ->
                viewModel.updateStudioConfig { it.copy(notificationStudio = it.notificationStudio.copy(islandBannerEnabled = v)) }
            }
            StudioSwitchRow("Group Notifications by App", settings.notificationGrouping) { v ->
                viewModel.updateSettings { it.copy(notificationGrouping = v) }
            }
            StudioSwitchRow("Privacy Mode (Hide Body)", settings.notificationPrivacyMode) { v ->
                viewModel.updateSettings { it.copy(notificationPrivacyMode = v) }
            }
            StudioSwitchRow("Save Local Notification History", settings.notificationHistoryEnabled) { v ->
                viewModel.updateSettings { it.copy(notificationHistoryEnabled = v) }
            }
            LiquidGlassSlider(
                label = "Card Glass Opacity",
                value = cfg.cardOpacity,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(notificationStudio = it.notificationStudio.copy(cardOpacity = v)) } },
                valueRange = 0.40f..0.95f,
                valueText = "${(cfg.cardOpacity * 100).toInt()}%"
            )
        }
    }
}
