package com.example.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette

// 12. LiquidGlassWidget
@Composable
fun LiquidGlassWidget(
    title: String,
    modifier: Modifier = Modifier,
    trailingBadge: String? = null,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    LiquidGlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        elevation = 12.dp,
        accentBorder = true,
        onClick = onClick,
        onLongPress = onLongPress
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = palette.mintHighlight
            )
            if (trailingBadge != null) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.accent.copy(alpha = 0.22f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

// 13. LiquidGlassAppFolder
@Composable
fun LiquidGlassAppFolder(
    name: String,
    previewIcons: List<ImageBitmap?>,
    accentTintHex: Long,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    val iconSize = settings.iconSizeDp.dp
    val tint = Color(accentTintHex)

    Column(
        modifier = modifier
            .liquidPressFeedback(onTap = onClick, onLongPress = onLongPress)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .liquidGlassSurface(
                    shape = RoundedCornerShape(iconSize * 0.28f),
                    elevation = 8.dp,
                    alphaOverride = 0.78f,
                    accentBorder = true
                )
                .background(tint.copy(alpha = 0.16f))
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            val shown = previewIcons.take(4)
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (rowIdx in 0..1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (colIdx in 0..1) {
                            val idx = rowIdx * 2 + colIdx
                            val bmp = shown.getOrNull(idx)
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size((iconSize - 18.dp) / 2f)
                                        .clip(RoundedCornerShape(5.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size((iconSize - 18.dp) / 2f)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(palette.glassBorderHighlight.copy(alpha = 0.14f))
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

// 14. LiquidGlassNotificationCard
@Composable
fun LiquidGlassNotificationCard(
    appName: String,
    title: String,
    body: String,
    timeLabel: String,
    privacyHidden: Boolean,
    hiddenHint: String,
    onDismiss: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.accentGlow)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = appName,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.mintHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
            if (onDismiss != null) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss notification",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title.ifBlank { appName },
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (privacyHidden) hiddenHint else body,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// 15. LiquidGlassControlTile
@Composable
fun LiquidGlassControlTile(
    title: String,
    statusText: String,
    icon: ImageVector,
    active: Boolean,
    available: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    val activeBg by animateColorAsState(
        targetValue = if (active) palette.accent.copy(alpha = 0.72f) else palette.glassSurface.copy(alpha = 0.68f),
        label = "tile_bg"
    )
    val brightAccent = palette.accent.luminance() > 0.55f
    val activePrimaryText = if (brightAccent) Color(0xFF050706) else Color(0xFFDDE9E2)
    val activeSecondaryText = if (brightAccent) Color(0xFF1A241F) else Color(0xFFA9C9B8)
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 68.dp)
            .liquidPressFeedback(enabled = available, onTap = onClick)
            .clip(RoundedCornerShape(22.dp))
            .background(activeBg)
            .border(
                width = 1.dp,
                color = if (active) palette.mintHighlight.copy(alpha = 0.65f) else palette.glassBorderHighlight,
                shape = RoundedCornerShape(22.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (active) Color.White.copy(alpha = 0.16f) else palette.accent.copy(alpha = 0.18f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) activePrimaryText else palette.mintHighlight,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) activePrimaryText else palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) activeSecondaryText else palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// 16. LiquidGlassToolbar
@Composable
fun LiquidGlassToolbar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val palette = LocalNoirGlassPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .liquidGlassSurface(shape = RoundedCornerShape(24.dp), elevation = 8.dp)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("toolbar_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = palette.textPrimary
                )
            }
        } else {
            Spacer(modifier = Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mintHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

// 17. LiquidGlassPopup
@Composable
fun LiquidGlassPopup(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!visible) return
    val palette = LocalNoirGlassPalette.current
    DropdownMenu(
        expanded = visible,
        onDismissRequest = onDismiss,
        modifier = modifier
            .background(palette.glassElevatedSurface.copy(alpha = 0.96f))
            .border(1.dp, palette.glassBorderHighlight, RoundedCornerShape(16.dp)),
        content = content
    )
}

// 18. LiquidGlassMenu
data class GlassMenuOption(
    val id: String,
    val label: String,
    val icon: ImageVector? = null,
    val destructive: Boolean = false
)

@Composable
fun LiquidGlassMenu(
    expanded: Boolean,
    options: List<GlassMenuOption>,
    onDismiss: () -> Unit,
    onSelect: (GlassMenuOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    LiquidGlassPopup(visible = expanded, onDismiss = onDismiss, modifier = modifier) {
        options.forEach { option ->
            DropdownMenuItem(
                text = {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (option.destructive) MaterialTheme.colorScheme.error else palette.textPrimary
                    )
                },
                leadingIcon = option.icon?.let { vec ->
                    {
                        Icon(
                            imageVector = vec,
                            contentDescription = null,
                            tint = if (option.destructive) MaterialTheme.colorScheme.error else palette.mintHighlight
                        )
                    }
                },
                onClick = {
                    onDismiss()
                    onSelect(option)
                }
            )
        }
    }
}

// 19. LiquidGlassSettingsItem
@Composable
fun LiquidGlassSettingsItem(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .liquidGlassSurface(shape = RoundedCornerShape(20.dp), elevation = 6.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.accent.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.mintHighlight,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = palette.textPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(10.dp))
            trailing()
        } else if (onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textSecondary
            )
        }
    }
}

// 20. LiquidGlassFloatingAction
@Composable
fun LiquidGlassFloatingAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null
) {
    val palette = LocalNoirGlassPalette.current
    val blendedLuma = palette.accent.luminance() * 0.45f + palette.glassSurface.luminance() * 0.55f
    val fgColor = if (blendedLuma > 0.45f) Color(0xFF050706) else Color(0xFFDDE9E2)
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 54.dp, minHeight = 54.dp)
            .liquidPressFeedback(onTap = onClick)
            .liquidGlassSurface(
                shape = RoundedCornerShape(24.dp),
                elevation = 14.dp,
                alphaOverride = 0.88f,
                accentBorder = true
            )
            .background(palette.accent.copy(alpha = 0.45f))
            .padding(horizontal = if (label != null) 18.dp else 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = fgColor,
            modifier = Modifier.size(22.dp)
        )
        if (label != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fgColor
            )
        }
    }
}
