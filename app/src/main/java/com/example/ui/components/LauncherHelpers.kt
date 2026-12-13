package com.example.ui.components

import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.compat.ApiCompat
import com.example.core.model.AppInfo
import com.example.core.model.AppShortcutEntry
import com.example.core.model.WallpaperPreset
import com.example.designsystem.LiquidGlassDialog
import com.example.designsystem.LiquidGlassIconContainer
import com.example.designsystem.adaptiveBackdropBlur
import com.example.designsystem.liquidPressFeedback
import com.example.launcher.NoirLauncherViewModel
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig

@Composable
fun rememberAppIcon(
    viewModel: NoirLauncherViewModel,
    packageName: String,
    activityName: String = ""
): ImageBitmap? {
    var icon by remember(packageName, activityName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(packageName, activityName) {
        icon = viewModel.loadIcon(packageName, activityName)
    }
    return icon
}

@Composable
fun NoirAppItemTile(
    app: AppInfo,
    viewModel: NoirLauncherViewModel,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    iconSizeDp: Dp? = null,
    showLabel: Boolean = true
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val bitmap = rememberAppIcon(viewModel, app.packageName, app.activityName)
    val perAppOverride = studio.iconStudio.perAppStyleOverrides[app.packageName]

    Column(
        modifier = modifier
            .liquidPressFeedback(onTap = onClick, onLongPress = onLongPress)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LiquidGlassIconContainer(
            iconBitmap = bitmap,
            label = app.label,
            sizeDp = iconSizeDp,
            styleOverride = perAppOverride
        )
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun NoirWallpaperBackground(
    blurBackdrop: Boolean = false,
    modifier: Modifier = Modifier
) {
    val settings = LocalLauncherSettings.current
    val studio = LocalNoirStudioConfig.current
    val palette = LocalNoirGlassPalette.current
    val context = LocalContext.current
    val depth = studio.depthEffect
    val focusDim = if (studio.focusSpace.enabled && studio.focusSpace.dimWallpaper) 0.42f else 0f

    val systemBitmap = remember(settings.wallpaperPreset) {
        if (settings.wallpaperPreset == WallpaperPreset.SYSTEM_WALLPAPER) {
            val d = ApiCompat.getSystemWallpaperDrawableSafely(context)
            (d as? BitmapDrawable)?.bitmap?.asImageBitmap()
        } else {
            null
        }
    }

    val targetBlurDp = when {
        blurBackdrop -> 14.dp
        depth.enabled && depth.backgroundBlur > 0.05f -> (depth.backgroundBlur * 18f).dp
        else -> 0.dp
    }
    val blurModifier = if (targetBlurDp > 0.dp) Modifier.adaptiveBackdropBlur(targetBlurDp) else Modifier

    Box(modifier = modifier.fillMaxSize().background(palette.deepBackground)) {
        when (settings.wallpaperPreset) {
            WallpaperPreset.CUSTOM_URI -> {
                if (!settings.customWallpaperUri.isNullOrBlank()) {
                    AsyncImage(
                        model = settings.customWallpaperUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().then(blurModifier)
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_obsidian_emerald),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().then(blurModifier)
                    )
                }
            }
            WallpaperPreset.SYSTEM_WALLPAPER -> {
                if (systemBitmap != null) {
                    Image(
                        bitmap = systemBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().then(blurModifier)
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_obsidian_emerald),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().then(blurModifier)
                    )
                }
            }
            WallpaperPreset.AURORA_GLASS -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_aurora_glass),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().then(blurModifier)
                )
            }
            WallpaperPreset.MONOLITH_MINT -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_monolith_mint),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().then(blurModifier)
                )
            }
            WallpaperPreset.OBSIDIAN_EMERALD -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_obsidian_emerald),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().then(blurModifier)
                )
            }
        }

        // Depth Effect lighting + color grading + Focus dimming veil
        val lightingBoost = if (depth.enabled) depth.lightingGlowStrength * 0.22f else 0f
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.background.copy(alpha = (if (palette.isDark) 0.30f else 0.68f) + focusDim * 0.6f),
                            palette.accentDeep.copy(alpha = (if (palette.isDark) 0.14f + lightingBoost else 0.24f)),
                            palette.deepBackground.copy(alpha = (if (palette.isDark) 0.42f else 0.76f) + focusDim * 0.5f)
                        )
                    )
                )
        )
        if (depth.enabled && depth.colorGrading.alpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(depth.colorGrading.tintHex).copy(alpha = depth.colorGrading.alpha))
            )
        }
    }
}

@Composable
fun AppOptionsDialog(
    app: AppInfo,
    isHidden: Boolean,
    isPinnedInDock: Boolean,
    shortcuts: List<AppShortcutEntry>,
    onDismiss: () -> Unit,
    onLaunchShortcut: (AppShortcutEntry) -> Unit,
    onAddToHome: () -> Unit,
    onToggleDock: () -> Unit,
    onAddToFolder: () -> Unit,
    onToggleHide: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    LiquidGlassDialog(onDismissRequest = onDismiss, title = app.label) {
        if (shortcuts.isNotEmpty()) {
            Text(
                text = stringResource(R.string.drawer_shortcuts),
                style = MaterialTheme.typography.labelMedium,
                color = palette.mintHighlight
            )
            Spacer(modifier = Modifier.height(6.dp))
            shortcuts.forEach { sc ->
                DialogActionRow(
                    icon = Icons.Rounded.Bolt,
                    label = sc.label,
                    onClick = {
                        onDismiss()
                        onLaunchShortcut(sc)
                    }
                )
            }
            HorizontalDivider(
                color = palette.glassBorderHighlight.copy(alpha = 0.25f),
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        DialogActionRow(
            icon = Icons.Rounded.AddToHomeScreen,
            label = stringResource(R.string.home_add_to_home),
            onClick = { onDismiss(); onAddToHome() }
        )
        DialogActionRow(
            icon = Icons.Rounded.PushPin,
            label = if (isPinnedInDock) stringResource(R.string.home_remove_from_dock)
            else stringResource(R.string.home_add_to_dock),
            onClick = { onDismiss(); onToggleDock() }
        )
        DialogActionRow(
            icon = Icons.Rounded.CreateNewFolder,
            label = stringResource(R.string.home_add_to_folder),
            onClick = { onDismiss(); onAddToFolder() }
        )
        DialogActionRow(
            icon = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
            label = if (isHidden) stringResource(R.string.drawer_unhide_app)
            else stringResource(R.string.drawer_hide_app),
            onClick = { onDismiss(); onToggleHide() }
        )
        DialogActionRow(
            icon = Icons.Rounded.Info,
            label = stringResource(R.string.drawer_app_info),
            onClick = { onDismiss(); onAppInfo() }
        )
        if (!app.isSystemApp) {
            DialogActionRow(
                icon = Icons.Rounded.DeleteOutline,
                label = stringResource(R.string.drawer_uninstall),
                tint = MaterialTheme.colorScheme.error,
                onClick = { onDismiss(); onUninstall() }
            )
        }
    }
}

@Composable
private fun DialogActionRow(
    icon: ImageVector,
    label: String,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint ?: palette.mintHighlight,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = tint ?: palette.textPrimary
        )
    }
}
