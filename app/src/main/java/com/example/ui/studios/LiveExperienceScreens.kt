package com.example.ui.studios

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.model.ChargingConfig
import com.example.core.model.ChargingRingStyle
import com.example.core.model.StandbyConfig
import com.example.core.model.StandbyOrientation
import com.example.core.model.StandbyStyle
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassPanel
import com.example.launcher.NoirLauncherViewModel
import com.example.launcher.WeatherUiState
import com.example.live.NoirClockTimerEngine
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.live.NoirMusicIslandCard
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Screen 19a: Standby Studio Configurator
@Composable
fun StandbyStudioScreen(
    viewModel: NoirLauncherViewModel,
    onLaunchStandby: () -> Unit,
    onBack: () -> Unit
) {
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.standby

    StudioScaffold(
        title = "NOIR Standby Studio",
        subtitle = "9 interactive bedside & desk Standby displays",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(standby = StandbyConfig()) } }
    ) {
        LiquidGlassButton(
            text = "Launch Fullscreen Standby Experience",
            icon = Icons.Rounded.PlayArrow,
            onClick = onLaunchStandby,
            testTagName = "launch_standby_button",
            modifier = Modifier.fillMaxWidth()
        )

        LiquidGlassPanel(title = "9 Standby Styles") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StandbyStyle.entries.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { st ->
                            LiquidGlassButton(
                                text = st.label,
                                primary = cfg.style == st,
                                onClick = { viewModel.updateStudioConfig { it.copy(standby = it.standby.copy(style = st)) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }

        LiquidGlassPanel(title = "Orientation & Night Optics") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StandbyOrientation.entries.forEach { o ->
                    LiquidGlassButton(
                        text = o.label,
                        primary = cfg.orientation == o,
                        onClick = { viewModel.updateStudioConfig { it.copy(standby = it.standby.copy(orientation = o)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            StudioSwitchRow("Night Mode Warm Dim Tint", cfg.nightModeRedTint) { v ->
                viewModel.updateStudioConfig { it.copy(standby = it.standby.copy(nightModeRedTint = v)) }
            }
            StudioSwitchRow("Show Charging Status", cfg.showChargingInfo) { v ->
                viewModel.updateStudioConfig { it.copy(standby = it.standby.copy(showChargingInfo = v)) }
            }
            StudioSwitchRow("OLED Anti-Burn-In Drift", cfg.antiBurnInShift) { v ->
                viewModel.updateStudioConfig { it.copy(standby = it.standby.copy(antiBurnInShift = v)) }
            }
        }
    }
}

// Screen 19b: Fullscreen Interactive Standby Experience
@Composable
fun StandbyExperienceScreen(
    viewModel: NoirLauncherViewModel,
    onExit: () -> Unit
) {
    BackHandler { onExit() }
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.standby
    val battery by viewModel.batteryState.collectAsStateWithLifecycle()
    val media by viewModel.mediaState.collectAsStateWithLifecycle()
    val weather by viewModel.weatherState.collectAsStateWithLifecycle()
    val live by viewModel.liveActivityState.collectAsStateWithLifecycle()

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val primaryColor = if (cfg.nightModeRedTint) Color(0xFFE06D53) else Color(0xFF00D68F)
    val secondaryColor = if (cfg.nightModeRedTint) Color(0xFFFFB4A2) else Color(0xFFFFFFFF)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050706))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .testTag("standby_experience_screen")
    ) {
        if (cfg.style == StandbyStyle.PHOTO) {
            NoirWallpaperBackground(blurBackdrop = false)
            Box(modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.45f)))
        }

        IconButton(
            onClick = onExit,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Exit Standby", tint = secondaryColor)
        }

        val driftStep = nowMs / 15_000L
        val driftXDp = if (cfg.antiBurnInShift) ((driftStep % 5L).toInt() - 2) * 3 else 0
        val driftYDp = if (cfg.antiBurnInShift) (((driftStep / 2L) % 5L).toInt() - 2) * 3 else 0

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset { IntOffset(driftXDp.dp.roundToPx(), driftYDp.dp.roundToPx()) },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val timeStr = remember(nowMs) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMs)) }
            val dateStr = remember(nowMs) { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(nowMs)) }

            when (cfg.style) {
                StandbyStyle.ANALOG -> {
                    val cal = remember(nowMs) { java.util.Calendar.getInstance().apply { timeInMillis = nowMs } }
                    val sec = cal.get(java.util.Calendar.SECOND)
                    val min = cal.get(java.util.Calendar.MINUTE)
                    val hr = cal.get(java.util.Calendar.HOUR)
                    Canvas(modifier = Modifier.size(210.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension / 2f - 8.dp.toPx()
                        drawCircle(color = primaryColor.copy(alpha = 0.35f), radius = r, style = Stroke(4.dp.toPx()))
                        val hrAngle = ((hr + min / 60f) / 12f * 2f * PI - PI / 2).toFloat()
                        val minAngle = ((min + sec / 60f) / 60f * 2f * PI - PI / 2).toFloat()
                        val secAngle = (sec / 60f * 2f * PI - PI / 2).toFloat()
                        drawLine(secondaryColor, c, Offset(c.x + cos(hrAngle) * r * 0.52f, c.y + sin(hrAngle) * r * 0.52f), 6.dp.toPx(), StrokeCap.Round)
                        drawLine(secondaryColor, c, Offset(c.x + cos(minAngle) * r * 0.76f, c.y + sin(minAngle) * r * 0.76f), 4.dp.toPx(), StrokeCap.Round)
                        drawLine(primaryColor, c, Offset(c.x + cos(secAngle) * r * 0.85f, c.y + sin(secAngle) * r * 0.85f), 2.dp.toPx(), StrokeCap.Round)
                    }
                    Text(dateStr, style = MaterialTheme.typography.titleMedium, color = secondaryColor.copy(alpha = 0.75f))
                }

                StandbyStyle.VERTICAL -> {
                    val parts = timeStr.split(":")
                    Text(parts[0], fontSize = 84.sp, fontWeight = FontWeight.Bold, color = secondaryColor)
                    Text(parts.getOrElse(1) { "00" }, fontSize = 84.sp, fontWeight = FontWeight.Bold, color = primaryColor)
                }

                StandbyStyle.MUSIC -> {
                    Text(timeStr, style = MaterialTheme.typography.headlineLarge, color = secondaryColor)
                    NoirMusicIslandCard(
                        media = media,
                        onTogglePlayPause = { viewModel.mediaController.togglePlayPause() },
                        onSkipNext = { viewModel.mediaController.skipNext() },
                        onSkipPrev = { viewModel.mediaController.skipPrevious() },
                        onSeekTo = { viewModel.mediaController.seekTo(it) }
                    )
                }

                StandbyStyle.BATTERY -> {
                    BatteryRingCanvas(percent = battery.levelPercent, isCharging = battery.isCharging, accent = primaryColor)
                    Text("${battery.levelPercent}% • ${battery.plugTypeLabel}", style = MaterialTheme.typography.titleLarge, color = secondaryColor)
                }

                StandbyStyle.WEATHER -> {
                    Text(timeStr, fontSize = 68.sp, fontWeight = FontWeight.Bold, color = secondaryColor)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = primaryColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        val wText = (weather as? WeatherUiState.Available)?.let { "${it.info.temperatureC.toInt()}°C • ${it.info.conditionLabel}" } ?: "Tap Weather on Home to sync"
                        Text(wText, style = MaterialTheme.typography.titleMedium, color = primaryColor)
                    }
                }

                else -> {
                    Text(dateStr, style = MaterialTheme.typography.titleMedium, color = primaryColor)
                    Text(timeStr, fontSize = 84.sp, fontWeight = FontWeight.Bold, color = secondaryColor)
                    if (cfg.style == StandbyStyle.CALENDAR && live.nextAlarmLabel != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, tint = primaryColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Alarm ${live.nextAlarmLabel}", style = MaterialTheme.typography.bodyMedium, color = secondaryColor)
                        }
                    }
                }
            }

            if (cfg.showChargingInfo && cfg.style != StandbyStyle.BATTERY) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = primaryColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${battery.levelPercent}% • ${battery.plugTypeLabel}", style = MaterialTheme.typography.labelMedium, color = secondaryColor)
                }
            }
        }
    }
}

// Screen 25a: Charging Studio
@Composable
fun ChargingStudioScreen(
    viewModel: NoirLauncherViewModel,
    onLaunchChargingExperience: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.charging
    val battery by viewModel.batteryState.collectAsStateWithLifecycle()

    StudioScaffold(
        title = "Battery Space & Charging",
        subtitle = "Real BatteryManager telemetry & animated ring styles",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(charging = ChargingConfig()) } }
    ) {
        LiquidGlassPanel(title = "Live Battery Telemetry") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${battery.levelPercent}% — ${battery.plugTypeLabel}", style = MaterialTheme.typography.titleLarge, color = palette.accentGlow)
                    Text("Temp: ${battery.temperatureC}°C • Voltage: ${battery.voltageMv}mV", style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                    Text("Health: ${battery.healthLabel}${battery.chargeRemainingMinutes?.let { " • ~${it}m to full" } ?: ""}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
                BatteryRingCanvas(percent = battery.levelPercent, isCharging = battery.isCharging, accent = palette.accentGlow, sizeDp = 74)
            }
            Spacer(modifier = Modifier.height(12.dp))
            LiquidGlassButton(
                text = "Open Fullscreen Charging Experience",
                icon = Icons.Rounded.BatteryChargingFull,
                onClick = onLaunchChargingExperience,
                testTagName = "launch_charging_experience",
                modifier = Modifier.fillMaxWidth()
            )
        }

        LiquidGlassPanel(title = "Charging Ring Style") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChargingRingStyle.entries.forEach { st ->
                    LiquidGlassButton(
                        text = st.label,
                        primary = cfg.style == st,
                        onClick = { viewModel.updateStudioConfig { it.copy(charging = it.charging.copy(style = st)) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            StudioSwitchRow("Show Voltage & Temperature", cfg.showVoltageAndTemp) { v ->
                viewModel.updateStudioConfig { it.copy(charging = it.charging.copy(showVoltageAndTemp = v)) }
            }
            StudioSwitchRow("Highlight Full Charge", cfg.fullChargeHighlight) { v ->
                viewModel.updateStudioConfig { it.copy(charging = it.charging.copy(fullChargeHighlight = v)) }
            }
            StudioSwitchRow("Minimal Companion View", cfg.minimalMode) { v ->
                viewModel.updateStudioConfig { it.copy(charging = it.charging.copy(minimalMode = v)) }
            }
        }
    }
}

// Screen 25b: Fullscreen Charging Experience
@Composable
fun ChargingExperienceScreen(
    viewModel: NoirLauncherViewModel,
    onExit: () -> Unit
) {
    BackHandler { onExit() }
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.charging
    val battery by viewModel.batteryState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF073D2B).copy(alpha = 0.42f), Color(0xFF050706))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .testTag("charging_experience_screen")
    ) {
        IconButton(
            onClick = onExit,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close Charging Experience", tint = Color.White)
        }

        val activeAccent = if (battery.isFull && cfg.fullChargeHighlight) Color(0xFF69F0AE) else Color(0xFF00D68F)

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (cfg.style) {
                ChargingRingStyle.MINIMAL_PILL -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.5.dp, activeAccent.copy(alpha = 0.65f), CircleShape)
                            .padding(horizontal = 24.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${battery.levelPercent}%",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((battery.levelPercent.coerceIn(0, 100) / 100f))
                                    .height(10.dp)
                                    .clip(CircleShape)
                                    .background(activeAccent)
                            )
                        }
                    }
                }
                else -> {
                    BatteryRingCanvas(
                        percent = battery.levelPercent,
                        isCharging = battery.isCharging,
                        accent = activeAccent,
                        sizeDp = 210,
                        style = cfg.style
                    )
                }
            }
            Text(
                text = if (battery.isFull) "Fully Charged" else battery.plugTypeLabel,
                style = MaterialTheme.typography.headlineSmall,
                color = if (battery.isFull && cfg.fullChargeHighlight) activeAccent else Color.White
            )
            if (cfg.showVoltageAndTemp && !cfg.minimalMode) {
                Text(
                    text = "${battery.temperatureC}°C • ${battery.voltageMv}mV • Health: ${battery.healthLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFC6D0CA)
                )
            }
            if (!cfg.minimalMode) {
                battery.chargeRemainingMinutes?.let { mins ->
                    Text(
                        text = "~$mins min remaining",
                        style = MaterialTheme.typography.labelLarge,
                        color = activeAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun BatteryRingCanvas(
    percent: Int,
    isCharging: Boolean,
    accent: Color,
    sizeDp: Int = 180,
    style: ChargingRingStyle = ChargingRingStyle.EMERALD_RING
) {
    val transition = rememberInfiniteTransition(label = "battery_ring")
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Reverse),
        label = "ring_pulse"
    )
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_wave_rot"
    )
    val sweep = (percent.coerceIn(0, 100) / 100f) * 360f

    Box(modifier = Modifier.size(sizeDp.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = (sizeDp * 0.08f).dp.toPx()
            val inset = strokeW / 2f
            if (style == ChargingRingStyle.LIQUID_PULSE) {
                drawCircle(
                    color = accent.copy(alpha = if (isCharging) pulse * 0.28f else 0.16f),
                    radius = (size.minDimension / 2f) * (0.86f + pulse * 0.12f),
                    style = Stroke(width = strokeW * 0.45f)
                )
            }
            if (style == ChargingRingStyle.CINEMATIC_WAVE) {
                drawArc(
                    color = accent.copy(alpha = 0.35f),
                    startAngle = rotation,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(inset * 0.35f, inset * 0.35f),
                    size = Size(size.width - inset * 0.7f, size.height - inset * 0.7f),
                    style = Stroke(width = strokeW * 0.32f, cap = StrokeCap.Round)
                )
            }
            drawArc(
                color = Color.White.copy(alpha = 0.12f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - strokeW, size.height - strokeW),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            drawArc(
                color = accent.copy(alpha = if (isCharging) pulse else 0.9f),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - strokeW, size.height - strokeW),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                style = if (sizeDp > 120) MaterialTheme.typography.displaySmall else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            if (isCharging && sizeDp > 120) {
                Text("CHARGING", style = MaterialTheme.typography.labelSmall, color = accent)
            }
        }
    }
}

// NOIR Ambient Display Companion Screen
@Composable
fun AmbientDisplayScreen(
    viewModel: NoirLauncherViewModel,
    onExit: () -> Unit
) {
    BackHandler { onExit() }
    val studio = LocalNoirStudioConfig.current
    val battery by viewModel.batteryState.collectAsStateWithLifecycle()
    val media by viewModel.mediaState.collectAsStateWithLifecycle()
    val notifications by viewModel.activeNotifications.collectAsStateWithLifecycle()

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val timeStr = remember(nowMs) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMs)) }
    val dateStr = remember(nowMs) { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMs)) }
    val driftStep = nowMs / 15_000L
    val driftXDp = if (studio.standby.antiBurnInShift) ((driftStep % 5L).toInt() - 2) * 3 else 0
    val driftYDp = if (studio.standby.antiBurnInShift) (((driftStep / 2L) % 5L).toInt() - 2) * 3 else 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050706))
            .statusBarsPadding()
            .navigationBarsPadding()
            .clickable { onExit() }
            .padding(32.dp)
            .testTag("ambient_display_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.offset { IntOffset(driftXDp.dp.roundToPx(), driftYDp.dp.roundToPx()) },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(timeStr, fontSize = 76.sp, fontWeight = FontWeight.Light, color = Color.White)
            Text(dateStr, style = MaterialTheme.typography.titleSmall, color = Color(0xFF00D68F))
            Spacer(modifier = Modifier.height(12.dp))
            Text("${battery.levelPercent}% • ${notifications.size} alerts", style = MaterialTheme.typography.labelMedium, color = Color(0xFFC6D0CA))
            if (media.isPlaying) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color(0xFF00D68F), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(media.title, style = MaterialTheme.typography.labelSmall, color = Color(0xFFC6D0CA))
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text("Tap anywhere to wake Home", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8C9991))
        }
    }
}

// NOIR Focus Space Mode
@Composable
fun FocusSpaceScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.focusSpace
    val live by viewModel.liveActivityState.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()

    StudioScaffold(
        title = "NOIR Focus Space",
        subtitle = "Minimal distraction profile with wallpaper dim & focus timer",
        onBack = onBack
    ) {
        LiquidGlassPanel(title = "Focus Mode Status") {
            StudioSwitchRow("Enable Focus Space", cfg.enabled) { v ->
                viewModel.updateStudioConfig { it.copy(focusSpace = it.focusSpace.copy(enabled = v)) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Deep Focus", "Study", "Sleep").forEach { profile ->
                    LiquidGlassButton(
                        text = profile,
                        primary = cfg.activeProfileName == profile,
                        onClick = { viewModel.updateStudioConfig { it.copy(focusSpace = it.focusSpace.copy(activeProfileName = profile, enabled = true)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        LiquidGlassPanel(title = "Focus Timer (${NoirClockTimerEngine.formatSeconds(live.timerRemainingSec)})") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(15 * 60 to "15m", 25 * 60 to "25m", 45 * 60 to "45m").forEach { (sec, lbl) ->
                    LiquidGlassButton(
                        text = lbl,
                        primary = live.timerTotalSec == sec,
                        onClick = { viewModel.clockTimerEngine.setTimerDurationSeconds(sec) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassButton(
                text = if (live.timerRunning) "Pause Focus Timer" else "Start Focus Timer",
                icon = Icons.Rounded.DoNotDisturbOn,
                onClick = { viewModel.clockTimerEngine.toggleTimer() },
                modifier = Modifier.fillMaxWidth()
            )
        }

        LiquidGlassPanel(title = "Focus Optics") {
            StudioSwitchRow("Dim Home Wallpaper", cfg.dimWallpaper) { v ->
                viewModel.updateStudioConfig { it.copy(focusSpace = it.focusSpace.copy(dimWallpaper = v)) }
            }
            StudioSwitchRow("Reduce Motion Effects", cfg.reduceMotionInFocus) { v ->
                viewModel.updateStudioConfig { it.copy(focusSpace = it.focusSpace.copy(reduceMotionInFocus = v)) }
            }
            StudioSwitchRow("Hide Notification Badges", cfg.hideNotificationBadges) { v ->
                viewModel.updateStudioConfig { it.copy(focusSpace = it.focusSpace.copy(hideNotificationBadges = v)) }
            }
        }

        if (installedApps.isNotEmpty()) {
            val focusCandidates = remember(installedApps, cfg.allowedPackages) {
                installedApps.sortedByDescending { it.packageName in cfg.allowedPackages }.take(15)
            }
            LiquidGlassPanel(
                title = "Pinned Focus Apps",
                subtitle = "Toggle Allow to add or remove from Focus Space"
            ) {
                focusCandidates.forEach { app ->
                    val allowed = app.packageName in cfg.allowedPackages
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassButton(
                            text = if (allowed) "Allowed" else "Allow",
                            primary = allowed,
                            onClick = {
                                viewModel.updateStudioConfig { cur ->
                                    val nextAllowed = if (allowed) {
                                        cur.focusSpace.allowedPackages - app.packageName
                                    } else {
                                        cur.focusSpace.allowedPackages + app.packageName
                                    }
                                    cur.copy(focusSpace = cur.focusSpace.copy(allowedPackages = nextAllowed))
                                }
                            }
                        )
                        if (allowed) {
                            LiquidGlassButton(
                                text = "Open",
                                primary = false,
                                onClick = { viewModel.launchApp(app.packageName, app.activityName) }
                            )
                        }
                    }
                }
            }
        }
    }
}
