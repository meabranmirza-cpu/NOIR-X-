package com.example.ui.studios

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.model.ClockStudioConfig
import com.example.core.model.DesktopClockStyle
import com.example.core.model.IconPackStyle
import com.example.core.model.IconStudioConfig
import com.example.core.model.LiquidDockConfig
import com.example.core.model.LiquidDockStyle
import com.example.core.model.LockAlignment
import com.example.core.model.LockClockStyle
import com.example.core.model.LockScreenStudioConfig
import com.example.core.model.LockVerticalPosition
import com.example.core.model.StudioFontFamily
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassDock
import com.example.designsystem.LiquidGlassIconContainer
import com.example.designsystem.LiquidGlassPanel
import com.example.designsystem.LiquidGlassSlider
import com.example.designsystem.liquidGlassSurface
import com.example.launcher.NoirLauncherViewModel
import com.example.ui.components.NoirAppItemTile
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig
import com.example.ui.theme.toComposeFontFamily
import com.example.ui.theme.weightFromLevel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Reusable stylized clock rendered on Home & Clock Studio
@Composable
fun NoirStylizedClock(
    timeMs: Long,
    config: ClockStudioConfig,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    val pattern = if (config.showSeconds) "HH:mm:ss" else "HH:mm"
    val timeText = remember(timeMs, pattern) { SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timeMs)) }
    val parts = remember(timeText) { timeText.split(":") }
    val primary = Color(config.primaryHex)
    val accent = Color(config.accentHex)
    val scale = config.clockScale.coerceIn(0.75f, 1.35f)

    when (config.style) {
        DesktopClockStyle.VERTICAL -> {
            Column(modifier = modifier) {
                Text(
                    text = parts.getOrElse(0) { "00" },
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = (54f * scale).sp, fontWeight = FontWeight.Bold),
                    color = primary
                )
                Text(
                    text = parts.getOrElse(1) { "00" },
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = (54f * scale).sp, fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
        }
        DesktopClockStyle.GLASS -> {
            Box(
                modifier = modifier
                    .liquidGlassSurface(shape = RoundedCornerShape(22.dp), alphaOverride = config.glassOpacity)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = (48f * scale).sp, fontWeight = FontWeight.SemiBold),
                    color = primary
                )
            }
        }
        DesktopClockStyle.GRADIENT -> {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (54f * scale).sp,
                    brush = Brush.horizontalGradient(listOf(primary, accent))
                ),
                modifier = modifier
            )
        }
        DesktopClockStyle.OUTLINE -> {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (52f * scale).sp,
                    color = accent,
                    drawStyle = Stroke(width = 3.5f),
                    shadow = Shadow(color = accent.copy(alpha = 0.65f), blurRadius = 10f)
                ),
                modifier = modifier
            )
        }
        DesktopClockStyle.LARGE_3D -> {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (58f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    shadow = Shadow(color = accent.copy(alpha = 0.6f), blurRadius = 22f)
                ),
                color = primary,
                modifier = modifier
            )
        }
        DesktopClockStyle.TRANSPARENT -> {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = (52f * scale).sp),
                color = primary.copy(alpha = 0.56f),
                modifier = modifier
            )
        }
        DesktopClockStyle.MINIMAL -> {
            Text(
                text = timeText,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = (38f * scale).sp, fontWeight = FontWeight.Medium),
                color = palette.textPrimary,
                modifier = modifier
            )
        }
    }
}

// Screen 13: NOIR Icon Studio (10 Styles + Per-App Override)
@Composable
fun IconStudioScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.iconStudio
    val apps by viewModel.installedApps.collectAsStateWithLifecycle()
    var selectedPkg by rememberSaveable { mutableStateOf("") }
    val activePkg = selectedPkg.ifBlank { apps.firstOrNull()?.packageName ?: "" }

    StudioScaffold(
        title = "NOIR Icon Studio",
        subtitle = "10 icon styles, depth & per-app packs",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(iconStudio = IconStudioConfig()) } }
    ) {
        LiquidGlassPanel(title = "Live Icon Preview") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val sample = apps.take(4)
                if (sample.isNotEmpty()) {
                    sample.forEach { app ->
                        NoirAppItemTile(app = app, viewModel = viewModel, onClick = {})
                    }
                } else {
                    listOf("NOIR", "Music", "Camera", "Settings").forEach { label ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            LiquidGlassIconContainer(iconBitmap = null, label = label, fallbackVector = Icons.Rounded.Settings)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                    }
                }
            }
        }

        LiquidGlassPanel(title = "10 Icon Pack Styles") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IconPackStyle.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { style ->
                            LiquidGlassButton(
                                text = style.label,
                                primary = cfg.style == style,
                                onClick = { viewModel.updateStudioConfig { it.copy(iconStudio = it.iconStudio.copy(style = style)) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        LiquidGlassPanel(title = "Geometry & Surface Tuning") {
            LiquidGlassSlider(
                label = "Corner Radius",
                value = cfg.cornerRadiusFraction,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(iconStudio = it.iconStudio.copy(cornerRadiusFraction = v)) } },
                valueRange = 0.08f..0.48f,
                valueText = "${(cfg.cornerRadiusFraction * 100).toInt()}%"
            )
            LiquidGlassSlider(
                label = "Background Opacity",
                value = cfg.bgOpacity,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(iconStudio = it.iconStudio.copy(bgOpacity = v)) } },
                valueRange = 0.25f..1.0f,
                valueText = "${(cfg.bgOpacity * 100).toInt()}%"
            )
            LiquidGlassSlider(
                label = "Border Width",
                value = cfg.borderWidthDp,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(iconStudio = it.iconStudio.copy(borderWidthDp = v)) } },
                valueRange = 0f..3f,
                valueText = "${String.format(Locale.US, "%.1f", cfg.borderWidthDp)}dp"
            )
            LiquidGlassSlider(
                label = "Shadow Depth",
                value = cfg.shadowStrength,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(iconStudio = it.iconStudio.copy(shadowStrength = v)) } },
                valueRange = 0f..1f,
                valueText = "${(cfg.shadowStrength * 100).toInt()}%"
            )
            ColorChipSelector(
                label = "Pack Accent Tint",
                selectedHex = cfg.tintColorHex,
                onSelect = { hex -> viewModel.updateStudioConfig { it.copy(iconStudio = it.iconStudio.copy(tintColorHex = hex)) } }
            )
        }

        if (apps.isNotEmpty()) {
            LiquidGlassPanel(
                title = "Per-App Icon Override",
                subtitle = "Assign a unique style to an individual app"
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    items(apps, key = { it.packageName }) { app ->
                        LiquidGlassButton(
                            text = app.label,
                            primary = activePkg == app.packageName,
                            onClick = { selectedPkg = app.packageName }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(IconPackStyle.NEON, IconPackStyle.EMERALD, IconPackStyle.MINIMAL_MONO).forEach { s ->
                        LiquidGlassButton(
                            text = s.label.substringBefore(" "),
                            primary = cfg.perAppStyleOverrides[activePkg] == s,
                            onClick = {
                                if (activePkg.isNotEmpty()) {
                                    viewModel.updateStudioConfig { cur ->
                                        val nextMap = cur.iconStudio.perAppStyleOverrides.toMutableMap()
                                        nextMap[activePkg] = s
                                        cur.copy(iconStudio = cur.iconStudio.copy(perAppStyleOverrides = nextMap))
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LiquidGlassButton(
                    text = "Clear App Override",
                    primary = false,
                    onClick = {
                        if (activePkg.isNotEmpty()) {
                            viewModel.updateStudioConfig { cur ->
                                val nextMap = cur.iconStudio.perAppStyleOverrides.toMutableMap()
                                nextMap.remove(activePkg)
                                cur.copy(iconStudio = cur.iconStudio.copy(perAppStyleOverrides = nextMap))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// Screen 14: NOIR Lock Screen Studio (Companion Interactive Preview — 8 Clock Styles)
@Composable
fun LockScreenStudioScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.lockScreen
    val battery by viewModel.batteryState.collectAsStateWithLifecycle()
    val media by viewModel.mediaState.collectAsStateWithLifecycle()
    val live by viewModel.liveActivityState.collectAsStateWithLifecycle()

    StudioScaffold(
        title = "NOIR Lock Screen Studio",
        subtitle = "Companion design preview (does not alter OS system lock screen)",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(lockScreen = LockScreenStudioConfig()) } }
    ) {
        // Live Interactive Lock Screen Companion Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(1.dp, palette.glassBorderHighlight, RoundedCornerShape(28.dp))
        ) {
            NoirWallpaperBackground(blurBackdrop = cfg.wallpaperBlur > 0.35f)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = cfg.overlayOpacity))
            )

            val verticalArrangement = when (cfg.position) {
                LockVerticalPosition.TOP -> Arrangement.Top
                LockVerticalPosition.CENTER -> Arrangement.Center
                LockVerticalPosition.BOTTOM -> Arrangement.Bottom
            }
            val horizontalAlign = when (cfg.alignment) {
                LockAlignment.START -> Alignment.Start
                LockAlignment.CENTER -> Alignment.CenterHorizontally
                LockAlignment.END -> Alignment.End
            }

            var lockNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
            LaunchedEffect(Unit) {
                while (true) {
                    lockNowMs = System.currentTimeMillis()
                    delay(10_000L)
                }
            }

            Column(
                modifier = Modifier
                    .matchParentSize()
                    .padding(20.dp),
                verticalArrangement = verticalArrangement,
                horizontalAlignment = horizontalAlign
            ) {
                val timeStr = remember(lockNowMs) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(lockNowMs)) }
                val dateFmt = buildString {
                    if (cfg.showWeekday) append("EEEE")
                    if (cfg.showWeekday && cfg.showMonthDay) append(", ")
                    if (cfg.showMonthDay) append("MMM d")
                }.ifBlank { "MMM d" }
                val dateStr = remember(lockNowMs, dateFmt) { SimpleDateFormat(dateFmt, Locale.getDefault()).format(Date(lockNowMs)) }

                val clockBrush = if (cfg.useGradientColor) {
                    Brush.linearGradient(listOf(Color(cfg.primaryColorHex), Color(cfg.secondaryColorHex)))
                } else null

                val clockShadow = if (cfg.clockStyle == LockClockStyle.TRANSPARENT_3D || cfg.clockStyle == LockClockStyle.OUTLINE) {
                    Shadow(color = Color(cfg.secondaryColorHex), blurRadius = 18f)
                } else null

                val textStyle = if (clockBrush != null) {
                    TextStyle(
                        brush = clockBrush,
                        fontFamily = cfg.fontFamily.toComposeFontFamily(),
                        fontWeight = weightFromLevel(cfg.fontWeightLevel),
                        fontSize = cfg.clockSizeSp.sp,
                        letterSpacing = cfg.letterSpacingSp.sp,
                        shadow = clockShadow
                    )
                } else {
                    TextStyle(
                        color = Color(cfg.primaryColorHex),
                        fontFamily = cfg.fontFamily.toComposeFontFamily(),
                        fontWeight = weightFromLevel(cfg.fontWeightLevel),
                        fontSize = cfg.clockSizeSp.sp,
                        letterSpacing = cfg.letterSpacingSp.sp,
                        shadow = clockShadow
                    )
                }

                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(cfg.secondaryColorHex).copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                when (cfg.clockStyle) {
                    LockClockStyle.VERTICAL_DIGITAL -> {
                        val parts = timeStr.split(":")
                        Text(parts[0], style = textStyle, modifier = Modifier.alpha(cfg.clockOpacity))
                        Text(parts.getOrElse(1) { "00" }, style = textStyle, modifier = Modifier.alpha(cfg.clockOpacity))
                    }
                    else -> {
                        Text(
                            text = timeStr,
                            style = textStyle,
                            textAlign = when (cfg.alignment) {
                                LockAlignment.START -> TextAlign.Start
                                LockAlignment.CENTER -> TextAlign.Center
                                LockAlignment.END -> TextAlign.End
                            },
                            modifier = Modifier.alpha(
                                if (cfg.clockStyle == LockClockStyle.TRANSPARENT_3D) cfg.clockOpacity * 0.78f else cfg.clockOpacity
                            )
                        )
                    }
                }

                if (cfg.showWidgets) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (cfg.showBatteryWidget) {
                            LockChip(Icons.Rounded.BatteryChargingFull, "${battery.levelPercent}%")
                        }
                        if (cfg.showAlarmWidget) {
                            LockChip(Icons.Rounded.Alarm, live.nextAlarmLabel ?: "No alarm")
                        }
                        if (cfg.showMusicWidget) {
                            LockChip(Icons.Rounded.MusicNote, if (media.isPlaying) media.title else "Music")
                        }
                    }
                }
            }
        }

        LiquidGlassPanel(title = "8 Lock Clock Styles") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LockClockStyle.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { st ->
                            LiquidGlassButton(
                                text = st.label,
                                primary = cfg.clockStyle == st,
                                onClick = { viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(clockStyle = st)) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        LiquidGlassPanel(title = "Typography, Position & Colors") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                StudioFontFamily.entries.forEach { ff ->
                    LiquidGlassButton(
                        text = ff.label.substringBefore(" "),
                        primary = cfg.fontFamily == ff,
                        onClick = { viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(fontFamily = ff)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LockVerticalPosition.entries.forEach { pos ->
                    LiquidGlassButton(
                        text = pos.label,
                        primary = cfg.position == pos,
                        onClick = { viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(position = pos)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LockAlignment.entries.forEach { al ->
                    LiquidGlassButton(
                        text = al.label,
                        primary = cfg.alignment == al,
                        onClick = { viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(alignment = al)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LiquidGlassSlider(
                label = "Clock Size",
                value = cfg.clockSizeSp,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(clockSizeSp = v)) } },
                valueRange = 36f..90f,
                valueText = "${cfg.clockSizeSp.toInt()}sp"
            )
            LiquidGlassSlider(
                label = "Clock Opacity",
                value = cfg.clockOpacity,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(clockOpacity = v)) } },
                valueRange = 0.30f..1.0f,
                valueText = "${(cfg.clockOpacity * 100).toInt()}%"
            )
            LiquidGlassSlider(
                label = "Backdrop Dim Overlay",
                value = cfg.overlayOpacity,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(overlayOpacity = v)) } },
                valueRange = 0f..0.80f,
                valueText = "${(cfg.overlayOpacity * 100).toInt()}%"
            )
            ColorChipSelector(
                label = "Accent / Gradient Secondary",
                selectedHex = cfg.secondaryColorHex,
                onSelect = { hex -> viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(secondaryColorHex = hex)) } }
            )
        }

        LiquidGlassPanel(title = "Date & Lock Widgets") {
            StudioSwitchRow("Use Gradient Clock Fill", cfg.useGradientColor) { v -> viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(useGradientColor = v)) } }
            StudioSwitchRow("Show Weekday", cfg.showWeekday) { v -> viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(showWeekday = v)) } }
            StudioSwitchRow("Show Month & Day", cfg.showMonthDay) { v -> viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(showMonthDay = v)) } }
            StudioSwitchRow("Show Lock Widgets", cfg.showWidgets) { v -> viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(showWidgets = v)) } }
            StudioSwitchRow("Blur Lock Wallpaper Preview", cfg.wallpaperBlur > 0.35f) { v ->
                viewModel.updateStudioConfig { it.copy(lockScreen = it.lockScreen.copy(wallpaperBlur = if (v) 0.7f else 0.1f)) }
            }
        }
    }
}

@Composable
private fun LockChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF080D0B).copy(alpha = 0.72f))
            .border(1.dp, Color(0xFFC6D0CA).copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF00D68F), modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
    }
}

// Screen 15: NOIR Clock Studio (7 Desktop / Cinematic Clocks)
@Composable
fun ClockStudioScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.clockStudio
    var clockNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(cfg.showSeconds) {
        while (true) {
            clockNowMs = System.currentTimeMillis()
            delay(if (cfg.showSeconds) 1_000L else 10_000L)
        }
    }

    StudioScaffold(
        title = "NOIR Clock Studio",
        subtitle = "7 desktop & cinematic home clock styles",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(clockStudio = ClockStudioConfig()) } }
    ) {
        LiquidGlassPanel(title = "Live Home Clock Preview") {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                NoirStylizedClock(timeMs = clockNowMs, config = cfg)
            }
        }

        LiquidGlassPanel(title = "Clock Style Presets") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DesktopClockStyle.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { st ->
                            LiquidGlassButton(
                                text = st.label,
                                primary = cfg.style == st,
                                onClick = { viewModel.updateStudioConfig { it.copy(clockStudio = it.clockStudio.copy(style = st)) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        LiquidGlassPanel(title = "Clock Appearance") {
            StudioSwitchRow("Show Seconds", cfg.showSeconds) { v ->
                viewModel.updateStudioConfig { it.copy(clockStudio = it.clockStudio.copy(showSeconds = v)) }
            }
            LiquidGlassSlider(
                label = "Clock Scale",
                value = cfg.clockScale,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(clockStudio = it.clockStudio.copy(clockScale = v)) } },
                valueRange = 0.75f..1.35f,
                valueText = "${(cfg.clockScale * 100).toInt()}%"
            )
            ColorChipSelector(
                label = "Clock Accent Tint",
                selectedHex = cfg.accentHex,
                onSelect = { hex -> viewModel.updateStudioConfig { it.copy(clockStudio = it.clockStudio.copy(accentHex = hex)) } }
            )
        }
    }
}

// Screen 18: NOIR Liquid Dock Editor (6 Styles)
@Composable
fun LiquidDockEditorScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.liquidDock
    val dockItems by viewModel.dockItems.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()

    StudioScaffold(
        title = "NOIR Liquid Dock",
        subtitle = "6 dock styles, sizing & reflection controls",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(liquidDock = LiquidDockConfig()) } }
    ) {
        LiquidGlassPanel(title = "Live Dock Preview") {
            LiquidGlassDock(applyNavBarPadding = false) {
                val preview = dockItems.take(4)
                if (preview.isNotEmpty()) {
                    preview.forEach { d ->
                        val app = installedApps.firstOrNull { it.packageName == d.packageName }
                            ?: com.example.core.model.AppInfo(d.packageName, d.activityName, d.label)
                        NoirAppItemTile(app = app, viewModel = viewModel, onClick = {}, showLabel = false, iconSizeDp = 44.dp)
                    }
                } else {
                    repeat(4) {
                        LiquidGlassIconContainer(iconBitmap = null, label = "A${it + 1}", sizeDp = 44.dp)
                    }
                }
            }
        }

        LiquidGlassPanel(title = "6 Liquid Dock Styles") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidDockStyle.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { st ->
                            LiquidGlassButton(
                                text = st.label,
                                primary = cfg.style == st,
                                onClick = { viewModel.updateStudioConfig { it.copy(liquidDock = it.liquidDock.copy(style = st)) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        LiquidGlassPanel(title = "Dimensions & Reflections") {
            LiquidGlassSlider(
                label = "Dock Height",
                value = cfg.heightDp,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(liquidDock = it.liquidDock.copy(heightDp = v)) } },
                valueRange = 58f..92f,
                valueText = "${cfg.heightDp.toInt()}dp"
            )
            LiquidGlassSlider(
                label = "Dock Width",
                value = cfg.widthFraction,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(liquidDock = it.liquidDock.copy(widthFraction = v)) } },
                valueRange = 0.76f..0.98f,
                valueText = "${(cfg.widthFraction * 100).toInt()}%"
            )
            LiquidGlassSlider(
                label = "Icon Spacing",
                value = cfg.iconSpacingDp,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(liquidDock = it.liquidDock.copy(iconSpacingDp = v)) } },
                valueRange = 4f..22f,
                valueText = "${cfg.iconSpacingDp.toInt()}dp"
            )
            LiquidGlassSlider(
                label = "Background Opacity",
                value = cfg.bgOpacity,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(liquidDock = it.liquidDock.copy(bgOpacity = v)) } },
                valueRange = 0.25f..0.95f,
                valueText = "${(cfg.bgOpacity * 100).toInt()}%"
            )
            StudioSwitchRow("Glass Rim Reflections", cfg.reflectionsEnabled) { v ->
                viewModel.updateStudioConfig { it.copy(liquidDock = it.liquidDock.copy(reflectionsEnabled = v)) }
            }
            StudioSwitchRow("Floating Dock Motion", cfg.floatingAnimation) { v ->
                viewModel.updateStudioConfig { it.copy(liquidDock = it.liquidDock.copy(floatingAnimation = v)) }
            }
        }
    }
}
