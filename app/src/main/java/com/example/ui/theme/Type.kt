package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.model.StudioFontFamily
import com.example.core.model.TypographyConfig

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold)
)

fun StudioFontFamily.toComposeFontFamily(): FontFamily = when (this) {
    StudioFontFamily.SPACE_GROTESK -> SpaceGroteskFontFamily
    StudioFontFamily.PLUS_JAKARTA -> PlusJakartaSansFontFamily
    StudioFontFamily.JETBRAINS_MONO -> JetBrainsMonoFontFamily
    StudioFontFamily.SYSTEM -> FontFamily.SansSerif
}

fun weightFromLevel(level: Int): FontWeight = when {
    level >= 700 -> FontWeight.Bold
    level >= 600 -> FontWeight.SemiBold
    level >= 500 -> FontWeight.Medium
    else -> FontWeight.Normal
}

fun createNoirTypography(
    fontScale: Float = 1f,
    typo: TypographyConfig = TypographyConfig()
): Typography {
    val s = fontScale.coerceIn(0.8f, 1.45f)
    val displayFamily = typo.fontFamily.toComposeFontFamily()
    val bodyFamily = when (typo.fontFamily) {
        StudioFontFamily.JETBRAINS_MONO -> JetBrainsMonoFontFamily
        StudioFontFamily.SYSTEM -> FontFamily.SansSerif
        else -> PlusJakartaSansFontFamily
    }
    val baseWeight = weightFromLevel(typo.weightLevel)
    val extraSpacing = typo.letterSpacingSp.sp
    val lh = typo.lineHeightScale.coerceIn(0.85f, 1.35f)

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (54f * s).sp,
            lineHeight = (60f * s * lh).sp,
            letterSpacing = (-1.2f + typo.letterSpacingSp).sp
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (38f * s).sp,
            lineHeight = (44f * s * lh).sp,
            letterSpacing = (-0.5f + typo.letterSpacingSp).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (28f * s).sp,
            lineHeight = (34f * s * lh).sp,
            letterSpacing = (-0.25f + typo.letterSpacingSp).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (22f * s).sp,
            lineHeight = (28f * s * lh).sp,
            letterSpacing = extraSpacing
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (19f * s).sp,
            lineHeight = (25f * s * lh).sp,
            letterSpacing = extraSpacing
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * s).sp,
            lineHeight = (22f * s * lh).sp,
            letterSpacing = extraSpacing
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = baseWeight,
            fontSize = (14f * s).sp,
            lineHeight = (20f * s * lh).sp,
            letterSpacing = extraSpacing
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = baseWeight,
            fontSize = (15f * s).sp,
            lineHeight = (22f * s * lh).sp,
            letterSpacing = extraSpacing
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = baseWeight,
            fontSize = (13.5f * s).sp,
            lineHeight = (19f * s * lh).sp,
            letterSpacing = extraSpacing
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12f * s).sp,
            lineHeight = (16f * s * lh).sp,
            letterSpacing = extraSpacing
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13.5f * s).sp,
            lineHeight = (18f * s * lh).sp,
            letterSpacing = (0.2f + typo.letterSpacingSp).sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11.5f * s).sp,
            lineHeight = (15f * s * lh).sp,
            letterSpacing = (0.3f + typo.letterSpacingSp).sp
        ),
        labelSmall = TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (10.5f * s).sp,
            lineHeight = (14f * s * lh).sp,
            letterSpacing = 0.4.sp
        )
    )
}
