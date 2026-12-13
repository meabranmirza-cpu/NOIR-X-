package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.core.model.ColorLabConfig

// Unified NOIR X Brand Palette (Part 1 Spec)
val MidnightBlack = Color(0xFF080D0B)
val DeepBlack = Color(0xFF050706)
val ForestGreen = Color(0xFF073D2B)
val EmeraldGreen = Color(0xFF00D68F)
val Graphite = Color(0xFF232926)
val SilverMint = Color(0xFFC6D0CA)
val FrostWhite = Color(0xFFFFFFFF)
val SecondaryGrey = Color(0xFF8C9991)

// Light mode complementary glass tokens
val LightMist = Color(0xFFEBF2EE)
val LightSurfaceGlass = Color(0xFFF6FAF8)
val LightInk = Color(0xFF080D0B)
val LightSecondaryInk = Color(0xFF475B51)

// Semantic feedback colors
val NoirError = Color(0xFFCF6679)
val NoirWarning = Color(0xFFE0A954)
val NoirSuccess = Color(0xFF00D68F)

data class NoirGlassPalette(
    val isDark: Boolean,
    val background: Color,
    val deepBackground: Color,
    val glassSurface: Color,
    val glassElevatedSurface: Color,
    val glassBorderHighlight: Color,
    val glassBorderLowlight: Color,
    val accent: Color,
    val accentDeep: Color,
    val accentGlow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val mintHighlight: Color,
    val shadowColor: Color
)

fun createNoirGlassPalette(
    isDark: Boolean,
    accent: Color,
    highContrast: Boolean,
    colorLab: ColorLabConfig = ColorLabConfig()
): NoirGlassPalette {
    val activeAccent = if (colorLab.enabled) Color(colorLab.primaryAccentHex) else accent
    return if (isDark) {
        val customBg = if (colorLab.enabled) Color(colorLab.backgroundHex) else MidnightBlack
        val customDeep = if (colorLab.enabled) Color(colorLab.surfaceHex) else DeepBlack
        val baseGlass = if (highContrast) lerp(customBg, Color.White, 0.08f) else lerp(customBg, Color.White, 0.04f)
        val elevated = if (highContrast) lerp(customBg, Color.White, 0.14f) else lerp(customBg, Color.White, 0.08f)
        val textCol = if (colorLab.enabled) Color(colorLab.textHex) else FrostWhite
        val highlightCol = if (colorLab.enabled) Color(colorLab.highlightHex) else SilverMint

        NoirGlassPalette(
            isDark = true,
            background = customBg,
            deepBackground = customDeep,
            glassSurface = baseGlass,
            glassElevatedSurface = elevated,
            glassBorderHighlight = if (highContrast) FrostWhite.copy(alpha = 0.44f) else highlightCol.copy(alpha = 0.28f),
            glassBorderLowlight = ForestGreen.copy(alpha = 0.42f),
            accent = activeAccent,
            accentDeep = if (colorLab.enabled) Color(colorLab.secondaryAccentHex) else lerp(activeAccent, DeepBlack, 0.62f),
            accentGlow = lerp(activeAccent, highlightCol, 0.30f),
            textPrimary = textCol,
            textSecondary = if (highContrast) highlightCol else SecondaryGrey,
            mintHighlight = highlightCol,
            shadowColor = Color.Black
        )
    } else {
        NoirGlassPalette(
            isDark = false,
            background = LightMist,
            deepBackground = Color(0xFFDDE8E2),
            glassSurface = LightSurfaceGlass,
            glassElevatedSurface = Color(0xFFFFFFFF),
            glassBorderHighlight = if (highContrast) activeAccent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.85f),
            glassBorderLowlight = activeAccent.copy(alpha = 0.28f),
            accent = activeAccent,
            accentDeep = ForestGreen,
            accentGlow = lerp(activeAccent, SilverMint, 0.25f),
            textPrimary = LightInk,
            textSecondary = LightSecondaryInk,
            mintHighlight = ForestGreen,
            shadowColor = Color(0xFF0A1D15)
        )
    }
}
