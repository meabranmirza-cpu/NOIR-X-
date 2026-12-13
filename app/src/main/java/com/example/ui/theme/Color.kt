package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Official NOIR X Color Palette
val MidnightBlack = Color(0xFF080B09)
val DeepBlack = Color(0xFF050706)
val ForestGreen = Color(0xFF123D2D)
val EmeraldGreen = Color(0xFF267653)
val SilverMint = Color(0xFFA9C9B8)
val FrostWhite = Color(0xFFDDE9E2)
val SecondaryGrey = Color(0xFF8C9991)

// Light mode complementary glass tokens
val LightMist = Color(0xFFEBF2EE)
val LightSurfaceGlass = Color(0xFFF6FAF8)
val LightInk = Color(0xFF0C1712)
val LightSecondaryInk = Color(0xFF475B51)

// Semantic feedback colors
val NoirError = Color(0xFFCF6679)
val NoirWarning = Color(0xFFE0A954)
val NoirSuccess = Color(0xFF34A876)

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
    highContrast: Boolean
): NoirGlassPalette {
    return if (isDark) {
        val baseGlass = if (highContrast) Color(0xFF0E1612) else Color(0xFF0D1410)
        val elevated = if (highContrast) Color(0xFF14211B) else Color(0xFF131D18)
        NoirGlassPalette(
            isDark = true,
            background = MidnightBlack,
            deepBackground = DeepBlack,
            glassSurface = baseGlass,
            glassElevatedSurface = elevated,
            glassBorderHighlight = if (highContrast) FrostWhite.copy(alpha = 0.42f) else SilverMint.copy(alpha = 0.28f),
            glassBorderLowlight = ForestGreen.copy(alpha = 0.35f),
            accent = accent,
            accentDeep = lerp(accent, DeepBlack, 0.55f),
            accentGlow = lerp(accent, SilverMint, 0.35f),
            textPrimary = FrostWhite,
            textSecondary = if (highContrast) SilverMint else SecondaryGrey,
            mintHighlight = SilverMint,
            shadowColor = Color.Black
        )
    } else {
        NoirGlassPalette(
            isDark = false,
            background = LightMist,
            deepBackground = Color(0xFFDDE8E2),
            glassSurface = LightSurfaceGlass,
            glassElevatedSurface = Color(0xFFFFFFFF),
            glassBorderHighlight = if (highContrast) accent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.82f),
            glassBorderLowlight = accent.copy(alpha = 0.25f),
            accent = accent,
            accentDeep = ForestGreen,
            accentGlow = lerp(accent, SilverMint, 0.25f),
            textPrimary = LightInk,
            textSecondary = LightSecondaryInk,
            mintHighlight = ForestGreen,
            shadowColor = Color(0xFF0A1D15)
        )
    }
}
