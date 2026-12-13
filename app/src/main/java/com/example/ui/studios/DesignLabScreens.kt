package com.example.ui.studios

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.core.model.ColorLabConfig
import com.example.core.model.MotionConfig
import com.example.core.model.StudioFontFamily
import com.example.core.model.TypographyConfig
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassPanel
import com.example.designsystem.LiquidGlassSlider
import com.example.launcher.NoirLauncherViewModel
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig
import java.util.Locale

// Screen 27: NOIR Color Lab
@Composable
fun ColorLabScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.colorLab

    val accent = Color(cfg.primaryAccentHex)
    val red = (accent.red * 255f)
    val green = (accent.green * 255f)
    val blue = (accent.blue * 255f)

    fun updateAccentChannel(r: Int? = null, g: Int? = null, b: Int? = null) {
        viewModel.updateStudioConfig { cur ->
            val currentColor = Color(cur.colorLab.primaryAccentHex)
            val nextR = (r ?: (currentColor.red * 255f).toInt()).coerceIn(0, 255)
            val nextG = (g ?: (currentColor.green * 255f).toInt()).coerceIn(0, 255)
            val nextB = (b ?: (currentColor.blue * 255f).toInt()).coerceIn(0, 255)
            val colorInt = (0xFF shl 24) or (nextR shl 16) or (nextG shl 8) or nextB
            cur.copy(
                colorLab = cur.colorLab.copy(
                    enabled = true,
                    primaryAccentHex = colorInt.toLong() and 0xFFFFFFFFL
                )
            )
        }
    }

    StudioScaffold(
        title = "NOIR Color Lab",
        subtitle = "RGB engine, gradients & glass transparency",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(colorLab = ColorLabConfig()) } }
    ) {
        LiquidGlassPanel(title = "Live Gradient Preview") {
            val previewPrimary = Color(cfg.primaryAccentHex)
            val previewSecondary = if (cfg.useGradientAccent) Color(cfg.secondaryAccentHex) else previewPrimary
            val previewTextColor = if ((previewPrimary.luminance() + previewSecondary.luminance()) / 2f > 0.55f) {
                Color(0xFF050706)
            } else {
                Color(cfg.textHex)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(previewPrimary, previewSecondary)))
                    .border(1.dp, palette.glassBorderHighlight, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Text("NOIR X Accent & Glass Fill", style = MaterialTheme.typography.titleMedium, color = previewTextColor)
            }
            Spacer(modifier = Modifier.height(10.dp))
            StudioSwitchRow("Enable Custom Color Lab Palette", cfg.enabled) { v ->
                viewModel.updateStudioConfig { it.copy(colorLab = it.colorLab.copy(enabled = v)) }
            }
            StudioSwitchRow("Gradient Accent Mode", cfg.useGradientAccent) { v ->
                viewModel.updateStudioConfig { it.copy(colorLab = it.colorLab.copy(useGradientAccent = v)) }
            }
        }

        LiquidGlassPanel(title = "RGB Accent Channels") {
            LiquidGlassSlider(
                label = "Red",
                value = red,
                onValueChange = { r -> updateAccentChannel(r = r.toInt()) },
                valueRange = 0f..255f,
                valueText = red.toInt().toString()
            )
            LiquidGlassSlider(
                label = "Green",
                value = green,
                onValueChange = { g -> updateAccentChannel(g = g.toInt()) },
                valueRange = 0f..255f,
                valueText = green.toInt().toString()
            )
            LiquidGlassSlider(
                label = "Blue",
                value = blue,
                onValueChange = { b -> updateAccentChannel(b = b.toInt()) },
                valueRange = 0f..255f,
                valueText = blue.toInt().toString()
            )
            LiquidGlassSlider(
                label = "Global Surface Opacity",
                value = cfg.surfaceTransparency,
                onValueChange = { v ->
                    viewModel.updateSettingsAndStudio { s, st ->
                        s.copy(glassTransparency = v) to st.copy(
                            colorLab = st.colorLab.copy(enabled = true, surfaceTransparency = v)
                        )
                    }
                },
                valueRange = 0.42f..0.94f,
                valueText = "${(cfg.surfaceTransparency * 100).toInt()}%"
            )
        }

        LiquidGlassPanel(title = "Official NOIR Color Swatches") {
            ColorChipSelector(
                label = "Primary Accent",
                selectedHex = cfg.primaryAccentHex,
                onSelect = { hex ->
                    viewModel.updateStudioConfig {
                        it.copy(colorLab = it.colorLab.copy(enabled = true, primaryAccentHex = hex))
                    }
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            ColorChipSelector(
                label = "Highlight / Silver Tint",
                selectedHex = cfg.highlightHex,
                onSelect = { hex ->
                    viewModel.updateStudioConfig {
                        it.copy(colorLab = it.colorLab.copy(enabled = true, highlightHex = hex))
                    }
                }
            )
        }
    }
}

// Screen 28: NOIR Typography Studio
@Composable
fun TypographyStudioScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.typography

    StudioScaffold(
        title = "NOIR Typography Studio",
        subtitle = "Fonts, weight, spacing & line cadence",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(typography = TypographyConfig()) } }
    ) {
        LiquidGlassPanel(title = "Live Typeface Preview") {
            Text("NOIR X Liquid Glass", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Balanced depth, razor-sharp silver typography, and calm midnight black surfaces built for effortless clarity.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }

        LiquidGlassPanel(title = "Font Family") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioFontFamily.entries.forEach { ff ->
                    LiquidGlassButton(
                        text = ff.label,
                        primary = cfg.fontFamily == ff,
                        onClick = { viewModel.updateStudioConfig { it.copy(typography = it.typography.copy(fontFamily = ff)) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        LiquidGlassPanel(title = "Weight & Spacing") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(400 to "Regular", 500 to "Medium", 600 to "SemiBold", 700 to "Bold").forEach { (w, lbl) ->
                    LiquidGlassButton(
                        text = lbl,
                        primary = cfg.weightLevel == w,
                        onClick = { viewModel.updateStudioConfig { it.copy(typography = it.typography.copy(weightLevel = w)) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LiquidGlassSlider(
                label = "Letter Spacing",
                value = cfg.letterSpacingSp,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(typography = it.typography.copy(letterSpacingSp = v)) } },
                valueRange = -1.2f..2.5f,
                valueText = "${String.format(Locale.US, "%.1f", cfg.letterSpacingSp)}sp"
            )
            LiquidGlassSlider(
                label = "Line Height Scale",
                value = cfg.lineHeightScale,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(typography = it.typography.copy(lineHeightScale = v)) } },
                valueRange = 0.85f..1.35f,
                valueText = "${(cfg.lineHeightScale * 100).toInt()}%"
            )
        }
    }
}

// Screen 29: NOIR Motion Studio
@Composable
fun MotionStudioScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.motion

    StudioScaffold(
        title = "NOIR Motion Studio",
        subtitle = "Transition pacing, reflections & reduced motion",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(motion = MotionConfig()) } }
    ) {
        LiquidGlassPanel(title = "Animation Tuning") {
            LiquidGlassSlider(
                label = "Transition Speed",
                value = cfg.transitionSpeed,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(motion = it.motion.copy(transitionSpeed = v)) } },
                valueRange = 0.5f..2.0f,
                valueText = "${String.format(Locale.US, "%.1f", cfg.transitionSpeed)}x"
            )
            LiquidGlassSlider(
                label = "Liquid Reflection & Glow Intensity",
                value = cfg.animationIntensity,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(motion = it.motion.copy(animationIntensity = v)) } },
                valueRange = 0f..1f,
                valueText = "${(cfg.animationIntensity * 100).toInt()}%"
            )
        }

        LiquidGlassPanel(title = "Effects & Accessibility Motion") {
            StudioSwitchRow("Open & Close Transitions", cfg.openCloseAnimEnabled) { v ->
                viewModel.updateStudioConfig { it.copy(motion = it.motion.copy(openCloseAnimEnabled = v)) }
            }
            StudioSwitchRow("Floating Glass Elevation", cfg.floatingEffectsEnabled) { v ->
                viewModel.updateStudioConfig { it.copy(motion = it.motion.copy(floatingEffectsEnabled = v)) }
            }
            StudioSwitchRow("Glass Press Ripple", cfg.glassRippleEnabled) { v ->
                viewModel.updateStudioConfig { it.copy(motion = it.motion.copy(glassRippleEnabled = v)) }
            }
        }
    }
}
