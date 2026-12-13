package com.example.ui.live

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.controlcenter.ControlCenterState
import com.example.core.model.DynamicIslandSize
import com.example.core.model.MusicIslandTheme
import com.example.core.model.NotificationItem
import com.example.core.model.SuperIslandLayout
import com.example.designsystem.LiquidGlassCard
import com.example.designsystem.liquidGlassSurface
import com.example.live.BatteryLiveState
import com.example.live.LiveActivityState
import com.example.live.MediaLiveState
import com.example.live.NoirClockTimerEngine
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig

/**
 * Interactive NOIR Dynamic Island Pill & Expanded Capsule.
 */
@Composable
fun NoirDynamicIslandBar(
    battery: BatteryLiveState,
    media: MediaLiveState,
    liveActivity: LiveActivityState,
    control: ControlCenterState,
    notifications: List<NotificationItem>,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrev: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onToggleStopwatch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenChargingSpace: () -> Unit,
    onOpenMusicEditor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.dynamicIsland
    if (!cfg.enabled) return

    var expanded by remember(cfg.size) {
        mutableStateOf(cfg.size == DynamicIslandSize.EXPANDED)
    }
    var activeTabIndex by remember { mutableIntStateOf(0) }
    val accent = Color(cfg.accentHex)

    val pillWidthFraction = when {
        expanded -> 0.94f
        cfg.size == DynamicIslandSize.COMPACT -> 0.56f
        else -> 0.78f
    }

    var swipeDelta by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(pillWidthFraction)
                .animateContentSize()
                .clip(RoundedCornerShape(if (expanded) 28.dp else 999.dp))
                .background(Color(0xFF050706).copy(alpha = cfg.transparency))
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            accent.copy(alpha = if (expanded || media.isPlaying || battery.isCharging) 0.75f else 0.32f),
                            palette.glassBorderHighlight.copy(alpha = 0.25f)
                        )
                    ),
                    shape = RoundedCornerShape(if (expanded) 28.dp else 999.dp)
                )
                .pointerInput(cfg.swipeToSwitchCard) {
                    if (cfg.swipeToSwitchCard) {
                        detectHorizontalDragGestures(
                            onDragStart = { swipeDelta = 0f },
                            onHorizontalDrag = { _, d -> swipeDelta += d },
                            onDragEnd = {
                                if (swipeDelta > 55f) activeTabIndex = (activeTabIndex + 2) % 3
                                else if (swipeDelta < -55f) activeTabIndex = (activeTabIndex + 1) % 3
                                swipeDelta = 0f
                            }
                        )
                    }
                }
                .clickable(enabled = cfg.tapToExpand) { expanded = !expanded }
                .padding(horizontal = 14.dp, vertical = if (expanded) 12.dp else 8.dp)
                .testTag("noir_dynamic_island")
        ) {
            // Compact Header Capsule
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                media.isPlaying && cfg.showMusic -> Icons.Rounded.MusicNote
                                liveActivity.timerRunning && cfg.showTimerStopwatch -> Icons.Rounded.Timer
                                battery.isCharging && cfg.showBatteryCharging -> Icons.Rounded.BatteryChargingFull
                                notifications.isNotEmpty() && cfg.showNotifications -> Icons.Rounded.NotificationsActive
                                else -> Icons.Rounded.GraphicEq
                            },
                            contentDescription = "NOIR Dynamic Island",
                            tint = accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    val primaryText = when {
                        media.isPlaying && cfg.showMusic -> media.title
                        liveActivity.timerRunning && cfg.showTimerStopwatch ->
                            "Timer ${NoirClockTimerEngine.formatSeconds(liveActivity.timerRemainingSec)}"
                        liveActivity.stopwatchRunning && cfg.showTimerStopwatch ->
                            "Stopwatch ${NoirClockTimerEngine.formatStopwatch(liveActivity.stopwatchElapsedMs)}"
                        battery.isCharging && cfg.showBatteryCharging ->
                            "Charging ${battery.levelPercent}% • ${battery.plugTypeLabel}"
                        notifications.isNotEmpty() && cfg.showNotifications ->
                            "${notifications.first().appName}: ${notifications.first().title}"
                        else -> "NOIR Dynamic Island"
                    }
                    Text(
                        text = primaryText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (cfg.showMusic && media.isPlaying && studio.musicIsland.visualizerEnabled) {
                        NoirMusicVisualizerCanvas(
                            isPlaying = true,
                            mode = studio.musicIsland.visualizerMode,
                            accentColor = accent,
                            speedMultiplier = studio.musicIsland.visualizerSpeed,
                            modifier = Modifier
                                .width(34.dp)
                                .height(16.dp)
                        )
                    }
                    if (cfg.showBatteryCharging) {
                        Text(
                            text = "${battery.levelPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (battery.isCharging) accent else Color(0xFFC6D0CA)
                        )
                    }
                }
            }

            // Expanded Dynamic Island Modules
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Quick Mode Tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val tabs = listOf("Now Playing", "Timer / Clock", "Activity")
                        tabs.forEachIndexed { idx, label ->
                            val selected = activeTabIndex == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.06f))
                                    .clickable { activeTabIndex = idx }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) accent else Color(0xFFC6D0CA),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    when (activeTabIndex) {
                        0 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).clickable { onOpenMusicEditor() }) {
                                    Text(
                                        text = media.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = media.artist,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFC6D0CA),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = onSkipPrev, modifier = Modifier.size(36.dp)) {
                                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White)
                                    }
                                    IconButton(
                                        onClick = onTogglePlayPause,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(accent.copy(alpha = 0.30f))
                                    ) {
                                        Icon(
                                            imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (media.isPlaying) "Pause" else "Play",
                                            tint = Color.White
                                        )
                                    }
                                    IconButton(onClick = onSkipNext, modifier = Modifier.size(36.dp)) {
                                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White)
                                    }
                                }
                            }
                        }

                        1 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Timer ${NoirClockTimerEngine.formatSeconds(liveActivity.timerRemainingSec)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Stopwatch ${NoirClockTimerEngine.formatStopwatch(liveActivity.stopwatchElapsedMs)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(
                                        onClick = onToggleTimer,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(accent.copy(alpha = 0.25f))
                                    ) {
                                        Icon(
                                            imageVector = if (liveActivity.timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Toggle Timer",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = onResetTimer,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.08f))
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset Timer", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = onToggleStopwatch,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.08f))
                                    ) {
                                        Icon(Icons.Rounded.Timer, contentDescription = "Stopwatch", tint = accent, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        else -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).clickable { onOpenChargingSpace() }) {
                                    Text(
                                        text = "${battery.levelPercent}% • ${battery.plugTypeLabel} (${battery.temperatureC}°C)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent
                                    )
                                    val alarmStr = liveActivity.nextAlarmLabel ?: "No alarm scheduled"
                                    Text(
                                        text = "Alarm: $alarmStr • Wi-Fi: ${if (control.wifiConnected) "Connected" else "Off"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFC6D0CA),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${notifications.size} alerts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.1f))
                                        .clickable { onOpenNotifications() }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive NOIR Music Island Card (Play/Pause/Next/Prev/Scrub + Audio Visualizer).
 */
@Composable
fun NoirMusicIslandCard(
    media: MediaLiveState,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrev: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenMusicEditor: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.musicIsland
    if (!cfg.enabled) return

    val visAccent = when (cfg.theme) {
        MusicIslandTheme.MINIMAL_MONO -> Color(0xFFC6D0CA)
        MusicIslandTheme.BLACK_EMERALD -> Color(0xFF00D68F)
        else -> Color(cfg.visualizerAccentHex)
    }

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth().testTag("noir_music_island"),
        shape = RoundedCornerShape(26.dp),
        accentBorder = true,
        contentPadding = PaddingValues(14.dp),
        onClick = onOpenMusicEditor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.accentDeep.copy(alpha = 0.65f))
                    .border(1.dp, visAccent.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (media.albumArt != null) {
                    Image(
                        bitmap = media.albumArt,
                        contentDescription = media.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = media.title,
                        tint = visAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = media.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = media.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSkipPrev, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = palette.textPrimary)
                }
                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(visAccent.copy(alpha = 0.25f))
                ) {
                    Icon(
                        imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (media.isPlaying) "Pause" else "Play",
                        tint = visAccent
                    )
                }
                IconButton(onClick = onSkipNext, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = palette.textPrimary)
                }
            }
        }

        if (cfg.visualizerEnabled && !cfg.miniPlayerCompact) {
            Spacer(modifier = Modifier.height(8.dp))
            NoirMusicVisualizerCanvas(
                isPlaying = media.isPlaying,
                mode = cfg.visualizerMode,
                accentColor = visAccent,
                speedMultiplier = cfg.visualizerSpeed,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
            )
        }

        if (!cfg.miniPlayerCompact) {
            val dur = media.durationMs.coerceAtLeast(1000L)
            Slider(
                value = (media.positionMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f),
                onValueChange = { frac -> onSeekTo((frac * dur).toLong()) },
                colors = SliderDefaults.colors(
                    thumbColor = visAccent,
                    activeTrackColor = visAccent,
                    inactiveTrackColor = palette.glassBorderHighlight.copy(alpha = 0.25f)
                ),
                modifier = Modifier.height(24.dp)
            )
        }
    }
}

/**
 * Stacked NOIR Super Island combining active notifications, music, charging, timer, alarm, and shortcuts.
 */
@Composable
fun NoirSuperIslandStack(
    battery: BatteryLiveState,
    media: MediaLiveState,
    liveActivity: LiveActivityState,
    control: ControlCenterState,
    notifications: List<NotificationItem>,
    onOpenMusicEditor: () -> Unit,
    onOpenChargingSpace: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSmartHub: () -> Unit,
    onToggleTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.superIsland
    if (!cfg.enabled) return

    data class SuperCardModel(
        val id: String,
        val title: String,
        val subtitle: String,
        val icon: androidx.compose.ui.graphics.vector.ImageVector,
        val onClick: () -> Unit
    )

    val cards = buildList {
        if (cfg.showMusicCard) {
            add(
                SuperCardModel(
                    id = "music",
                    title = media.title,
                    subtitle = if (media.isPlaying) "Playing • ${media.artist}" else "Music Island Ready",
                    icon = Icons.Rounded.MusicNote,
                    onClick = onOpenMusicEditor
                )
            )
        }
        if (cfg.showChargingCard) {
            add(
                SuperCardModel(
                    id = "charging",
                    title = "${battery.levelPercent}% • ${battery.plugTypeLabel}",
                    subtitle = "${battery.temperatureC}°C • ${battery.healthLabel}",
                    icon = Icons.Rounded.BatteryChargingFull,
                    onClick = onOpenChargingSpace
                )
            )
        }
        if (cfg.showTimerCard) {
            add(
                SuperCardModel(
                    id = "timer",
                    title = if (liveActivity.timerRunning) "Timer ${NoirClockTimerEngine.formatSeconds(liveActivity.timerRemainingSec)}"
                    else "Timer ${NoirClockTimerEngine.formatSeconds(liveActivity.timerRemainingSec)} (Tap)",
                    subtitle = if (liveActivity.stopwatchRunning) "Stopwatch ${NoirClockTimerEngine.formatStopwatch(liveActivity.stopwatchElapsedMs)}"
                    else "Tap to start / pause",
                    icon = Icons.Rounded.Timer,
                    onClick = onToggleTimer
                )
            )
        }
        if (cfg.showNotificationsCard) {
            val topNotif = notifications.firstOrNull()
            add(
                SuperCardModel(
                    id = "notif",
                    title = topNotif?.appName ?: "Alerts (${notifications.size})",
                    subtitle = topNotif?.title?.ifBlank { topNotif.text } ?: "Notification Center",
                    icon = Icons.Rounded.NotificationsActive,
                    onClick = onOpenNotifications
                )
            )
        }
        if (cfg.showAlarmCard) {
            add(
                SuperCardModel(
                    id = "alarm",
                    title = liveActivity.nextAlarmLabel ?: "No Upcoming Alarm",
                    subtitle = if (control.wifiConnected) "Wi-Fi Connected" else "Smart Hub",
                    icon = if (liveActivity.nextAlarmLabel != null) Icons.Rounded.Alarm else Icons.Rounded.Wifi,
                    onClick = onOpenSmartHub
                )
            )
        }
    }

    if (cards.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth().testTag("noir_super_island"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (cfg.layout) {
            SuperIslandLayout.MINI_DOCK -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(20.dp), elevation = 6.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    cards.take(3).forEach { card ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = card.onClick)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(card.icon, contentDescription = card.title, tint = palette.accentGlow, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(card.title, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            else -> {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(cards, key = { it.id }) { card ->
                        Row(
                            modifier = Modifier
                                .width(196.dp)
                                .liquidGlassSurface(shape = RoundedCornerShape(20.dp), elevation = 8.dp, accentBorder = true)
                                .clickable(onClick = card.onClick)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(card.icon, contentDescription = card.title, tint = palette.accentGlow, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(card.title, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(card.subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}
