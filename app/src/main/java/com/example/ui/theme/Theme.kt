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
    adaptiveConfig: AdaptiveRenderConfig = AdaptiveRenderConfig(),
    content: @Composable () -> Unit
) {
    val isDark = when (settings.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val accentColor = Color(settings.accentPreset.hex)
    val glassPalette = createNoirGlassPalette(
        isDark = isDark,
        accent = accentColor,
        highContrast = settings.highContrast
    )

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = FrostWhite,
            primaryContainer = glassPalette.accentDeep,
            onPrimaryContainer = SilverMint,
            secondary = SilverMint,
            onSecondary = DeepBlack,
            secondaryContainer = ForestGreen,
            onSecondaryContainer = FrostWhite,
            tertiary = glassPalette.accentGlow,
            background = MidnightBlack,
            onBackground = FrostWhite,
            surface = glassPalette.glassSurface,
            onSurface = FrostWhite,
            surfaceVariant = glassPalette.glassElevatedSurface,
            onSurfaceVariant = glassPalette.textSecondary,
            outline = glassPalette.glassBorderHighlight,
            error = NoirError
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            primaryContainer = accentColor.copy(alpha = 0.16f),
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

    CompositionLocalProvider(
        LocalNoirGlassPalette provides glassPalette,
        LocalAdaptiveRenderConfig provides adaptiveConfig,
        LocalLauncherSettings provides settings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = createNoirTypography(settings.fontScale),
            shapes = NoirShapes,
            content = content
        )
    }
}
