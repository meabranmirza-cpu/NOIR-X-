package com.example.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.model.IconShapeOption
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette

// 1. LiquidGlassCard
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 10.dp,
    accentBorder: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactiveModifier = if (onClick != null || onLongPress != null) {
        Modifier.liquidPressFeedback(onTap = onClick, onLongPress = onLongPress)
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .then(interactiveModifier)
            .liquidGlassSurface(shape = shape, elevation = elevation, accentBorder = accentBorder)
            .padding(contentPadding),
        content = content
    )
}

// 2. LiquidGlassButton
@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    primary: Boolean = true,
    enabled: Boolean = true,
    testTagName: String = "liquid_button"
) {
    val palette = LocalNoirGlassPalette.current
    val shape = RoundedCornerShape(18.dp)
    val bgBrush = if (primary) {
        Brush.horizontalGradient(
            listOf(
                palette.accent.copy(alpha = if (enabled) 0.88f else 0.35f),
                palette.accentDeep.copy(alpha = if (enabled) 0.92f else 0.35f)
            )
        )
    } else {
        Brush.horizontalGradient(
            listOf(
                palette.glassElevatedSurface.copy(alpha = if (enabled) 0.78f else 0.4f),
                palette.glassSurface.copy(alpha = if (enabled) 0.72f else 0.35f)
            )
        )
    }
    Row(
        modifier = modifier
            .testTag(testTagName)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .liquidPressFeedback(enabled = enabled, onTap = onClick)
            .clip(shape)
            .background(bgBrush)
            .border(
                width = 1.dp,
                color = if (primary) palette.mintHighlight.copy(alpha = 0.48f) else palette.glassBorderHighlight,
                shape = shape
            )
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (primary) Color(0xFFDDE9E2) else palette.textPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (primary) Color(0xFFDDE9E2) else palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// 3. LiquidGlassDock
@Composable
fun LiquidGlassDock(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .navigationBarsPadding()
            .liquidGlassSurface(
                shape = RoundedCornerShape(30.dp),
                elevation = 14.dp,
                accentBorder = true
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

// 4. LiquidGlassSearchBar
@Composable
fun LiquidGlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    onBarClick: (() -> Unit)? = null,
    onAssistantClick: (() -> Unit)? = null,
    onCircleSearchClick: (() -> Unit)? = null,
    onSearchSubmit: (() -> Unit)? = null
) {
    val palette = LocalNoirGlassPalette.current
    val shape = RoundedCornerShape(24.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .then(
                if (readOnly && onBarClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onBarClick)
                } else {
                    Modifier
                }
            )
            .liquidGlassSurface(shape = shape, elevation = 10.dp)
            .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = palette.mintHighlight,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (readOnly) {
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                if (query.isEmpty()) {
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
                    cursorBrush = SolidColor(palette.accentGlow),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchSubmit?.invoke() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )
            }
        }
        if (query.isNotEmpty() && !readOnly) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.testTag("clear_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear",
                    tint = palette.textSecondary
                )
            }
        }
        if (onCircleSearchClick != null) {
            IconButton(
                onClick = onCircleSearchClick,
                modifier = Modifier.testTag("circle_search_trigger")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusWeak,
                    contentDescription = "NOIR Circle to Search",
                    tint = palette.mintHighlight
                )
            }
        }
        if (onAssistantClick != null) {
            IconButton(
                onClick = onAssistantClick,
                modifier = Modifier.testTag("assistant_trigger")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "NOIR Assistant",
                    tint = palette.accentGlow
                )
            }
        }
    }
}

// 5. LiquidGlassPanel
@Composable
fun LiquidGlassPanel(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(28.dp), elevation = 12.dp)
            .padding(18.dp)
    ) {
        if (title != null || trailing != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (title != null) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }
                trailing?.invoke()
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        content()
    }
}

// 6. LiquidGlassDialog
@Composable
fun LiquidGlassDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 520.dp)
                .liquidGlassSurface(
                    shape = RoundedCornerShape(30.dp),
                    elevation = 18.dp,
                    alphaOverride = 0.90f,
                    accentBorder = true
                )
                .padding(22.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

// 7. LiquidGlassBottomSheet
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiquidGlassBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = palette.glassElevatedSurface.copy(alpha = 0.95f),
        contentColor = palette.textPrimary,
        scrimColor = Color.Black.copy(alpha = 0.55f),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        modifier = modifier,
        content = content
    )
}

// 8. LiquidGlassNavigationBar
data class GlassNavDestination(
    val id: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun LiquidGlassNavigationBar(
    destinations: List<GlassNavDestination>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .navigationBarsPadding()
            .liquidGlassSurface(shape = RoundedCornerShape(28.dp), elevation = 12.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        destinations.forEach { dest ->
            val selected = dest.id == selectedId
            val pillColor by animateColorAsState(
                targetValue = if (selected) palette.accent.copy(alpha = 0.30f) else Color.Transparent,
                label = "nav_pill"
            )
            Row(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(pillColor)
                    .clickable { onSelect(dest.id) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = dest.icon,
                    contentDescription = dest.label,
                    tint = if (selected) palette.mintHighlight else palette.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                if (selected) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// 9. LiquidGlassIconContainer
@Composable
fun LiquidGlassIconContainer(
    iconBitmap: ImageBitmap?,
    label: String,
    modifier: Modifier = Modifier,
    sizeDp: Dp? = null,
    fallbackVector: ImageVector? = null
) {
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    val finalSize = sizeDp ?: settings.iconSizeDp.dp

    val shape = when (settings.iconShape) {
        IconShapeOption.SQUIRCLE -> RoundedCornerShape(finalSize * 0.28f)
        IconShapeOption.ROUNDED_SQUARE -> RoundedCornerShape(finalSize * 0.18f)
        IconShapeOption.CIRCLE -> CircleShape
        IconShapeOption.TEARDROP -> RoundedCornerShape(
            topStart = finalSize * 0.36f,
            topEnd = finalSize * 0.14f,
            bottomEnd = finalSize * 0.36f,
            bottomStart = finalSize * 0.14f
        )
    }

    Box(
        modifier = modifier
            .size(finalSize)
            .liquidGlassSurface(shape = shape, elevation = 6.dp, alphaOverride = 0.78f),
        contentAlignment = Alignment.Center
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(finalSize - 6.dp)
                    .clip(shape)
            )
        } else if (fallbackVector != null) {
            Icon(
                imageVector = fallbackVector,
                contentDescription = label,
                tint = palette.mintHighlight,
                modifier = Modifier.size(finalSize * 0.48f)
            )
        } else {
            Text(
                text = label.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.mintHighlight
            )
        }
    }
}

// 10. LiquidGlassSlider
@Composable
fun LiquidGlassSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    valueText: String = "",
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary
            )
            if (valueText.isNotEmpty()) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mintHighlight
                )
            }
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = palette.mintHighlight,
                activeTrackColor = palette.accent,
                inactiveTrackColor = palette.glassBorderHighlight.copy(alpha = 0.3f)
            )
        )
    }
}

// 11. LiquidGlassSwitch
@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    val animEnabled = !settings.disableAnimations && !settings.reducedMotion

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = if (animEnabled) spring(stiffness = Spring.StiffnessMedium) else spring(stiffness = Spring.StiffnessHigh),
        label = "switch_thumb"
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) palette.accent.copy(alpha = 0.85f) else palette.glassSurface.copy(alpha = 0.75f),
        label = "switch_track"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
            .clickable(
                role = Role.Switch,
                onClickLabel = contentDescription,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(28.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(
                    width = 1.dp,
                    color = if (checked) palette.mintHighlight.copy(alpha = 0.7f) else palette.glassBorderHighlight,
                    shape = CircleShape
                )
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (checked) Color(0xFFDDE9E2) else palette.textSecondary)
            )
        }
    }
}
