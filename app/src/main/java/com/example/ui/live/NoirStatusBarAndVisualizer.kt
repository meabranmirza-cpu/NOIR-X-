package com.example.ui.live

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.controlcenter.ControlCenterState
import com.example.core.model.StatusBarClockFormat
import com.example.core.model.StatusBarConfig
import com.example.core.model.StatusBarLayout
import com.example.core.model.VisualizerMode
import com.example.live.BatteryLiveState
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * In-app NOIR Status Bar rendered inside NOIR X surfaces.
 * Displays customizable clock, date, Wi-Fi, cellular, notifications, and live battery telemetry.
 */
@Composable
fun NoirStatusBarCompanion(
    timeMs: Long,
    battery: BatteryLiveState,
    control: ControlCenterState,
    notificationCount: Int,
    modifier: Modifier = Modifier,
    configOverride: StatusBarConfig? = null,
    onClick: (() -> Unit)? = null
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = configOverride ?: studio.statusBar
    if (!cfg.enabled) return

    val timePattern = when (cfg.clockFormat) {
        StatusBarClockFormat.FORMAT_24H -> "HH:mm"
        StatusBarClockFormat.FORMAT_12H -> "hh:mm a"
        StatusBarClockFormat.WITH_SECONDS -> "HH:mm:ss"
    }
    val timeText = remember(timeMs, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(timeMs))
    }
    val dateText = remember(timeMs) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(timeMs))
    }
    val tint = Color(cfg.tintHex)
    val pillModifier = when (cfg.layout) {
        StatusBarLayout.GLASS_PILL -> Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(palette.glassSurface.copy(alpha = cfg.bgAlpha))
            .border(1.dp, palette.glassBorderHighlight.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
        StatusBarLayout.DETAILED -> Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.deepBackground.copy(alpha = cfg.bgAlpha * 0.65f))
        StatusBarLayout.MINIMAL -> Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = cfg.horizontalPaddingDp.dp, vertical = 4.dp)
            .then(pillModifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("noir_status_bar"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelLarge,
                color = tint
            )
            if (cfg.showDate && cfg.layout != StatusBarLayout.MINIMAL) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = tint.copy(alpha = 0.72f)
                )
            }
            if (cfg.showNotificationIndicator && notificationCount > 0 && !studio.focusSpace.hideNotificationBadges) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.28f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = "Notifications",
                        tint = palette.accentGlow,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = notificationCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = tint
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (cfg.showCellular && cfg.layout != StatusBarLayout.MINIMAL) {
                Icon(
                    imageVector = Icons.Rounded.SignalCellularAlt,
                    contentDescription = "Cellular",
                    tint = if (control.cellularConnected) tint else tint.copy(alpha = 0.35f),
                    modifier = Modifier.size(14.dp)
                )
            }
            if (cfg.showWifi) {
                Icon(
                    imageVector = Icons.Rounded.Wifi,
                    contentDescription = "Wi-Fi",
                    tint = if (control.wifiConnected) palette.accentGlow else tint.copy(alpha = 0.35f),
                    modifier = Modifier.size(14.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = "Battery",
                    tint = if (battery.isCharging) palette.accentGlow else tint,
                    modifier = Modifier.size(15.dp)
                )
                if (cfg.showBatteryPercent) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${battery.levelPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (battery.isCharging) palette.accentGlow else tint
                    )
                }
            }
        }
    }
}

/**
 * Real-time animated NOIR Music Visualizer Canvas supporting 5 visual modes.
 */
@Composable
fun NoirMusicVisualizerCanvas(
    isPlaying: Boolean,
    mode: VisualizerMode,
    accentColor: Color,
    speedMultiplier: Float = 1f,
    modifier: Modifier = Modifier
) {
    val settings = LocalLauncherSettings.current
    val studio = LocalNoirStudioConfig.current
    val animDisabled = settings.disableAnimations || settings.reducedMotion ||
        (studio.focusSpace.enabled && studio.focusSpace.reduceMotionInFocus)

    val phase = if (isPlaying && !animDisabled) {
        val durationMs = (1400f / speedMultiplier.coerceIn(0.4f, 2f)).toInt().coerceIn(500, 3200)
        val transition = rememberInfiniteTransition(label = "visualizer")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "vis_phase"
        )
        value
    } else {
        0.4f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val ampScale = if (isPlaying) 1f else 0.24f

        when (mode) {
            VisualizerMode.EQUALIZER -> {
                val count = 18
                val gap = w / (count * 2f)
                val barW = gap.coerceAtLeast(3f)
                for (i in 0 until count) {
                    val wave = 0.25f + 0.75f * abs(sin(phase + i * 0.55f))
                    val barH = (h * wave * ampScale).coerceAtLeast(4f)
                    val x = i * (w / count) + gap * 0.5f
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(accentColor, accentColor.copy(alpha = 0.35f))
                        ),
                        topLeft = Offset(x, (h - barH) / 2f),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }

            VisualizerMode.WAVEFORM -> {
                val path = Path()
                val midY = h / 2f
                val steps = 36
                for (i in 0..steps) {
                    val t = i / steps.toFloat()
                    val x = t * w
                    val y = midY + sin(phase + t * 10f) * (h * 0.36f * ampScale) * sin(t * PI).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = accentColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            VisualizerMode.CIRCULAR -> {
                val cx = w / 2f
                val cy = h / 2f
                val baseR = (minOf(w, h) * 0.30f).coerceAtLeast(8f)
                val rays = 24
                for (i in 0 until rays) {
                    val angle = (i / rays.toFloat()) * 2f * PI.toFloat()
                    val len = baseR * (0.28f + 0.45f * abs(sin(phase + i * 0.45f)) * ampScale)
                    val start = Offset(cx + cos(angle) * baseR, cy + sin(angle) * baseR)
                    val end = Offset(cx + cos(angle) * (baseR + len), cy + sin(angle) * (baseR + len))
                    drawLine(
                        color = accentColor.copy(alpha = 0.85f),
                        start = start,
                        end = end,
                        strokeWidth = 2.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            VisualizerMode.LINEAR -> {
                val segs = 28
                val segW = w / segs
                val midY = h / 2f
                for (i in 0 until segs) {
                    val offsetY = sin(phase * 1.4f + i * 0.35f) * (h * 0.32f * ampScale)
                    drawCircle(
                        color = accentColor.copy(alpha = 0.8f),
                        radius = 2.6.dp.toPx(),
                        center = Offset(i * segW + segW * 0.5f, midY + offsetY)
                    )
                }
            }

            VisualizerMode.MINIMAL -> {
                val barCount = 5
                val stepW = w / barCount
                for (i in 0 until barCount) {
                    val bh = (h * (0.25f + 0.65f * abs(sin(phase + i * 0.9f))) * ampScale).coerceAtLeast(4f)
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(i * stepW + stepW * 0.25f, (h - bh) / 2f),
                        size = Size(stepW * 0.5f, bh),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
            }
        }
    }
}
