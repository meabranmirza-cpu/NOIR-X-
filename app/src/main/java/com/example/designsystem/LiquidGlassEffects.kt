package com.example.designsystem

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.model.EffectiveProfile
import com.example.ui.theme.LocalAdaptiveRenderConfig
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette
import kotlinx.coroutines.launch

/**
 * Applies NOIR X 3D Liquid Glass layered depth:
 * - Controlled translucent dark/light glass fill
 * - Diagonal specular reflection sheen (scaled by AdaptiveEngine & user reflectionStrength)
 * - Soft ambient emerald glow & shadow elevation
 * - Luminous top-left rim border + subtle bottom-right shadow rim
 */
fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 10.dp,
    alphaOverride: Float? = null,
    accentBorder: Boolean = false
): Modifier = composed {
    val palette = LocalNoirGlassPalette.current
    val adaptive = LocalAdaptiveRenderConfig.current
    val settings = LocalLauncherSettings.current
    val studio = com.example.ui.theme.LocalNoirStudioConfig.current

    val baseTransparency = if (studio.colorLab.enabled) studio.colorLab.surfaceTransparency else settings.glassTransparency
    val effectiveAlpha = (alphaOverride ?: (baseTransparency * adaptive.surfaceAlpha / 0.72f))
        .coerceIn(0.35f, 0.96f)
    val reflection = (settings.reflectionStrength * adaptive.reflectionStrength * studio.motion.animationIntensity)
        .coerceIn(0f, 1f)
    val scaledElevation = when (adaptive.effectiveProfile) {
        EffectiveProfile.LOW -> (elevation.value * 0.35f).dp
        EffectiveProfile.MEDIUM -> (elevation.value * 0.75f).dp
        EffectiveProfile.HIGH -> elevation
    }

    val fillBrush = Brush.linearGradient(
        colors = listOf(
            palette.glassElevatedSurface.copy(alpha = (effectiveAlpha + 0.08f).coerceAtMost(0.96f)),
            palette.glassSurface.copy(alpha = effectiveAlpha),
            palette.accentDeep.copy(alpha = (effectiveAlpha * 0.45f * settings.glassIntensity).coerceIn(0.10f, 0.55f))
        ),
        start = Offset.Zero,
        end = Offset(800f, 900f)
    )

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            if (accentBorder) palette.accentGlow.copy(alpha = 0.75f)
            else palette.glassBorderHighlight.copy(alpha = (0.22f + reflection * 0.42f).coerceIn(0.18f, 0.85f)),
            palette.accent.copy(alpha = (0.12f + reflection * 0.25f).coerceIn(0.08f, 0.50f)),
            palette.glassBorderLowlight.copy(alpha = 0.28f)
        ),
        start = Offset.Zero,
        end = Offset(600f, 600f)
    )

    val glassModifier = this
        .then(
            if (scaledElevation > 0.dp && !settings.batterySaverEnabled) {
                Modifier.shadow(
                    elevation = scaledElevation,
                    shape = shape,
                    ambientColor = palette.accent.copy(alpha = 0.25f),
                    spotColor = palette.shadowColor.copy(alpha = 0.65f)
                )
            } else {
                Modifier
            }
        )
        .clip(shape)
        .background(fillBrush)
        .drawBehind {
            // Specular liquid glass top-edge reflection highlight
            if (reflection > 0.08f && adaptive.effectiveProfile != EffectiveProfile.LOW) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = (0.14f * reflection).coerceAtMost(0.18f)),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.42f
                    ),
                    cornerRadius = CornerRadius(48f, 48f)
                )
            }
        }
        .border(
            width = if (settings.highContrast) 1.5.dp else 1.dp,
            brush = borderBrush,
            shape = shape
        )

    glassModifier
}

/**
 * Applies API 31+ hardware RenderEffect blur to background layers when enabled by NOIR Adaptive Engine.
 * Safely no-ops on API 26-30 where layered translucent glass gradients provide the frosted aesthetic.
 */
fun Modifier.adaptiveBackdropBlur(radiusDp: Dp): Modifier = composed {
    val adaptive = LocalAdaptiveRenderConfig.current
    val settings = LocalLauncherSettings.current
    val targetRadius = radiusDp.value * settings.blurIntensity * (adaptive.blurRadiusDp / 16f)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        adaptive.enableRenderEffectBlur &&
        !settings.batterySaverEnabled &&
        targetRadius > 1.5f
    ) {
        this.graphicsLayer {
            val px = targetRadius.dp.toPx().coerceIn(1f, 60f)
            renderEffect = RenderEffect.createBlurEffect(px, px, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        }
    } else {
        this
    }
}

/**
 * Provides responsive 3D Liquid Press & soft tilt feedback respecting Reduced Motion & Adaptive Engine.
 */
fun Modifier.liquidPressFeedback(
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null
): Modifier = composed {
    val adaptive = LocalAdaptiveRenderConfig.current
    val settings = LocalLauncherSettings.current
    var isPressed by remember { mutableStateOf(false) }
    val animEnabled = !settings.disableAnimations && !settings.reducedMotion && adaptive.animationScale > 0.2f

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = if (animEnabled) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        } else {
            tween(durationMillis = 0)
        },
        label = "liquid_scale"
    )
    val tiltX by animateFloatAsState(
        targetValue = if (isPressed && enabled && adaptive.enable3DTilt && animEnabled) 2.5f else 0f,
        animationSpec = tween(durationMillis = if (animEnabled) 120 else 0),
        label = "liquid_tilt"
    )

    val interactionModifier = if (onTap != null || onLongPress != null) {
        Modifier.pointerInput(enabled, onTap, onLongPress) {
            detectTapGestures(
                onPress = {
                    if (enabled) {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    }
                },
                onTap = { if (enabled) onTap?.invoke() },
                onLongPress = { if (enabled) onLongPress?.invoke() }
            )
        }
    } else {
        Modifier
    }

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationX = tiltX
            cameraDistance = 12f * density
        }
        .then(interactionModifier)
}

/**
 * Animated liquid ripple highlight pulse on interaction.
 */
@Composable
fun rememberLiquidPulse(): Pair<Float, () -> Unit> {
    val scope = rememberCoroutineScope()
    val settings = LocalLauncherSettings.current
    val animatable = remember { Animatable(0f) }
    val trigger = {
        if (!settings.disableAnimations && !settings.reducedMotion) {
            scope.launch {
                animatable.snapTo(1f)
                animatable.animateTo(0f, tween(350))
            }
        }
    }
    return animatable.value to trigger
}
