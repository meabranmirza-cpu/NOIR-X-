package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.core.model.AdaptiveRenderConfig
import com.example.core.model.LauncherSettings
import com.example.core.model.NoirStudioConfig
import com.example.core.model.ThemeMode

val LocalNoirGlassPalette = staticCompositionLocalOf {
    createNoirGlassPalette(isDark = true, accent = EmeraldGreen, highContrast = false)
}

val LocalAdaptiveRenderConfig = staticCompositionLocalOf {
    AdaptiveRenderConfig()
}

val LocalLauncherSettings = staticCompositionLocalOf {
    LauncherSettings()
}

val LocalNoirStudioConfig = staticCompositionLocalOf {
    NoirStudioConfig()
}

val NoirShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NoirXTheme(
    settings: LauncherSettings = LauncherSettings(),
    studioConfig: NoirStudioConfig = NoirStudioConfig(),
    adaptiveConfig: AdaptiveRenderConfig = AdaptiveRenderConfig(),
    content: @Composable () -> Unit
) {
    val isDark = when (settings.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val accentColor = if (studioConfig.colorLab.enabled) {
        Color(studioConfig.colorLab.primaryAccentHex)
    } else {
        Color(settings.accentPreset.hex)
    }
    val glassPalette = createNoirGlassPalette(
        isDark = isDark,
        accent = accentColor,
        highContrast = settings.highContrast,
        colorLab = studioConfig.colorLab
    )

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = glassPalette.accent,
            onPrimary = FrostWhite,
            primaryContainer = glassPalette.accentDeep,
            onPrimaryContainer = glassPalette.mintHighlight,
            secondary = glassPalette.mintHighlight,
            onSecondary = DeepBlack,
            secondaryContainer = ForestGreen,
            onSecondaryContainer = FrostWhite,
            tertiary = glassPalette.accentGlow,
            background = glassPalette.background,
            onBackground = glassPalette.textPrimary,
            surface = glassPalette.glassSurface,
            onSurface = glassPalette.textPrimary,
            surfaceVariant = glassPalette.glassElevatedSurface,
            onSurfaceVariant = glassPalette.textSecondary,
            outline = glassPalette.glassBorderHighlight,
            error = NoirError
        )
    } else {
        lightColorScheme(
            primary = glassPalette.accent,
            onPrimary = Color.White,
            primaryContainer = glassPalette.accent.copy(alpha = 0.16f),
            onPrimaryContainer = LightInk,
            secondary = ForestGreen,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFD3E4DB),
            onSecondaryContainer = LightInk,
            background = LightMist,
            onBackground = LightInk,
            surface = LightSurfaceGlass,
            onSurface = LightInk,
            surfaceVariant = Color(0xFFE2ECE7),
            onSurfaceVariant = LightSecondaryInk,
            outline = glassPalette.glassBorderHighlight,
            error = Color(0xFFB3261E)
        )
    }

    val effectiveFontScale = if (studioConfig.simpleUseMode) {
        (settings.fontScale * 1.18f).coerceAtMost(1.42f)
    } else {
        settings.fontScale
    }

    CompositionLocalProvider(
        LocalNoirGlassPalette provides glassPalette,
        LocalAdaptiveRenderConfig provides adaptiveConfig,
        LocalLauncherSettings provides settings,
        LocalNoirStudioConfig provides studioConfig
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = createNoirTypography(effectiveFontScale, studioConfig.typography),
            shapes = NoirShapes,
            content = content
        )
    }
}
