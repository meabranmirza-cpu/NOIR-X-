package com.example.ui.settings

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.assistant.AssistantViewModel
import com.example.core.compat.ApiCompat
import com.example.core.model.AccentPreset
import com.example.core.model.ControlTileType
import com.example.core.model.DrawerSortMode
import com.example.core.model.GestureAction
import com.example.core.model.IconShapeOption
import com.example.core.model.SwipeDownAction
import com.example.core.model.ThemeMode
import com.example.core.model.WallpaperPreset
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassPanel
import com.example.designsystem.LiquidGlassSettingsItem
import com.example.designsystem.LiquidGlassSlider
import com.example.designsystem.LiquidGlassSwitch
import com.example.designsystem.LiquidGlassToolbar
import com.example.launcher.NoirLauncherViewModel
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.home.WallpaperPickerDialog
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette

enum class SettingsSection(val id: String, val icon: ImageVector) {
    APPEARANCE("appearance", Icons.Rounded.Palette),
    HOME("home", Icons.Rounded.Home),
    DRAWER("drawer", Icons.Rounded.Apps),
    NOTIFICATIONS("notifications", Icons.Rounded.Notifications),
    CONTROL("control", Icons.Rounded.Tune),
    ASSISTANT("assistant", Icons.Rounded.AutoAwesome),
    ACCESSIBILITY("accessibility", Icons.Rounded.AccessibilityNew),
    PERFORMANCE("performance", Icons.Rounded.Speed),
    OFFLINE("offline", Icons.Rounded.CloudOff),
    PRIVACY("privacy", Icons.Rounded.Security),
    LANGUAGE("language", Icons.Rounded.Language),
    ABOUT("about", Icons.Rounded.Info),
    LAUNCHER("launcher", Icons.Rounded.Home)
}

@Composable
fun SettingsScreen(
    onOpenSection: (SettingsSection) -> Unit,
    onOpenRoute: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studioRoutes = remember {
        listOf(
            "Dynamic Island" to com.example.core.model.ScreenRoute.DynamicIslandEditor.route,
            "Music Island" to com.example.core.model.ScreenRoute.MusicIslandEditor.route,
            "Super Island" to com.example.core.model.ScreenRoute.SuperIslandEditor.route,
            "NOIR Status Bar" to com.example.core.model.ScreenRoute.StatusBarEditor.route,
            "Icon Studio" to com.example.core.model.ScreenRoute.IconStudio.route,
            "Lock Screen Studio" to com.example.core.model.ScreenRoute.LockScreenStudio.route,
            "Clock Studio" to com.example.core.model.ScreenRoute.ClockStudio.route,
            "Liquid Dock" to com.example.core.model.ScreenRoute.LiquidDockEditor.route,
            "Glass Gallery" to com.example.core.model.ScreenRoute.WallpaperStudio.route,
            "Depth Editor" to com.example.core.model.ScreenRoute.DepthEffectEditor.route,
            "Standby Studio" to com.example.core.model.ScreenRoute.StandbyStudio.route,
            "Charging Space" to com.example.core.model.ScreenRoute.ChargingStudio.route,
            "Smart Hub" to com.example.core.model.ScreenRoute.SmartHub.route,
            "Home Editor" to com.example.core.model.ScreenRoute.HomeEditor.route,
            "Widget Studio" to com.example.core.model.ScreenRoute.WidgetStudio.route,
            "Control Editor" to com.example.core.model.ScreenRoute.ControlCenterEditor.route,
            "Gesture Engine" to com.example.core.model.ScreenRoute.GestureSettings.route,
            "Notif Island" to com.example.core.model.ScreenRoute.NotificationSettings.route,
            "Theme Engine" to com.example.core.model.ScreenRoute.ThemeGallery.route,
            "Color Lab" to com.example.core.model.ScreenRoute.ColorLab.route,
            "Typography Studio" to com.example.core.model.ScreenRoute.TypographyStudio.route,
            "Motion Studio" to com.example.core.model.ScreenRoute.MotionStudio.route,
            "Focus Space" to com.example.core.model.ScreenRoute.FocusSpace.route,
            "Ambient OLED" to com.example.core.model.ScreenRoute.AmbientDisplay.route,
            "Setup Wizard" to com.example.core.model.ScreenRoute.InitialSetup.route,
            "Permission Guide" to com.example.core.model.ScreenRoute.PermissionGuide.route
        )
    }

    val sections = remember {
        listOf(
            Triple(SettingsSection.APPEARANCE, R.string.settings_appearance, R.string.settings_appearance_sub),
            Triple(SettingsSection.HOME, R.string.settings_home, R.string.settings_home_sub),
            Triple(SettingsSection.DRAWER, R.string.settings_drawer, R.string.settings_drawer_sub),
            Triple(SettingsSection.NOTIFICATIONS, R.string.settings_notifications, R.string.settings_notifications_sub),
            Triple(SettingsSection.CONTROL, R.string.settings_control, R.string.settings_control_sub),
            Triple(SettingsSection.ASSISTANT, R.string.settings_assistant, R.string.settings_assistant_sub),
            Triple(SettingsSection.ACCESSIBILITY, R.string.settings_accessibility, R.string.settings_accessibility_sub),
            Triple(SettingsSection.PERFORMANCE, R.string.settings_performance, R.string.settings_performance_sub),
            Triple(SettingsSection.OFFLINE, R.string.settings_offline, R.string.settings_offline_sub),
            Triple(SettingsSection.PRIVACY, R.string.settings_privacy, R.string.settings_privacy_sub),
            Triple(SettingsSection.LANGUAGE, R.string.settings_language, R.string.settings_language_sub),
            Triple(SettingsSection.ABOUT, R.string.settings_about, R.string.settings_about_sub),
            Triple(SettingsSection.LAUNCHER, R.string.settings_launcher, R.string.settings_launcher_sub)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NoirWallpaperBackground(blurBackdrop = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.deepBackground.copy(alpha = 0.58f))
                .navigationBarsPadding()
        ) {
            LiquidGlassToolbar(
                title = "NOIR Personalization Studio",
                subtitle = "Islands, Studios, Labs & System Settings",
                onBack = onBack
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "studio_hub_header") {
                    LiquidGlassPanel(
                        title = "NOIR X Studios & Live Experiences",
                        subtitle = "Priority islands, visual labs & immersive modes"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            studioRoutes.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    pair.forEach { (label, route) ->
                                        LiquidGlassButton(
                                            text = label,
                                            primary = route in listOf(
                                                com.example.core.model.ScreenRoute.DynamicIslandEditor.route,
                                                com.example.core.model.ScreenRoute.MusicIslandEditor.route,
                                                com.example.core.model.ScreenRoute.SuperIslandEditor.route,
                                                com.example.core.model.ScreenRoute.StatusBarEditor.route
                                            ),
                                            onClick = { onOpenRoute(route) },
                                            testTagName = "studio_hub_$route",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                items(sections, key = { it.first.id }) { (section, titleRes, subRes) ->
                    LiquidGlassSettingsItem(
                        title = stringResource(titleRes),
                        subtitle = stringResource(subRes),
                        icon = section.icon,
                        onClick = { onOpenSection(section) },
                        modifier = Modifier.testTag("settings_item_${section.id}")
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsDetailScreen(
    sectionId: String,
    viewModel: NoirLauncherViewModel,
    assistantViewModel: AssistantViewModel,
    onBack: () -> Unit
) {
    val section = remember(sectionId) {
        SettingsSection.entries.firstOrNull { it.id == sectionId } ?: SettingsSection.APPEARANCE
    }
    val palette = LocalNoirGlassPalette.current

    val titleRes = when (section) {
        SettingsSection.APPEARANCE -> R.string.settings_appearance
        SettingsSection.HOME -> R.string.settings_home
        SettingsSection.DRAWER -> R.string.settings_drawer
        SettingsSection.NOTIFICATIONS -> R.string.settings_notifications
        SettingsSection.CONTROL -> R.string.settings_control
        SettingsSection.ASSISTANT -> R.string.settings_assistant
        SettingsSection.ACCESSIBILITY -> R.string.settings_accessibility
        SettingsSection.PERFORMANCE -> R.string.settings_performance
        SettingsSection.OFFLINE -> R.string.settings_offline
        SettingsSection.PRIVACY -> R.string.settings_privacy
        SettingsSection.LANGUAGE -> R.string.settings_language
        SettingsSection.ABOUT -> R.string.settings_about
        SettingsSection.LAUNCHER -> R.string.settings_launcher
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NoirWallpaperBackground(blurBackdrop = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.deepBackground.copy(alpha = 0.58f))
                .navigationBarsPadding()
        ) {
            LiquidGlassToolbar(title = stringResource(titleRes), onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (section) {
                    SettingsSection.APPEARANCE -> AppearanceSection(viewModel)
                    SettingsSection.HOME -> HomeSettingsSection(viewModel)
                    SettingsSection.DRAWER -> DrawerSettingsSection(viewModel)
                    SettingsSection.NOTIFICATIONS -> NotificationSettingsSection(viewModel)
                    SettingsSection.CONTROL -> ControlCenterSettingsSection(viewModel)
                    SettingsSection.ASSISTANT -> AssistantSettingsSection(viewModel, assistantViewModel)
                    SettingsSection.ACCESSIBILITY -> AccessibilitySettingsSection(viewModel)
                    SettingsSection.PERFORMANCE -> PerformanceSettingsSection(viewModel)
                    SettingsSection.OFFLINE -> OfflineSettingsSection(viewModel)
                    SettingsSection.PRIVACY -> PrivacySettingsSection(viewModel)
                    SettingsSection.LANGUAGE -> LanguageSettingsSection(viewModel)
                    SettingsSection.ABOUT -> AboutSettingsSection(viewModel)
                    SettingsSection.LAUNCHER -> LauncherManagementSection(viewModel)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AppearanceSection(viewModel: NoirLauncherViewModel) {
    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    var showWallpaperDialog by remember { mutableStateOf(false) }

    LiquidGlassPanel(title = stringResource(R.string.pref_theme_mode)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEach { mode ->
                LiquidGlassButton(
                    text = mode.name.lowercase().replaceFirstChar { it.uppercase() },
                    primary = settings.themeMode == mode,
                    onClick = { viewModel.updateSettings { it.copy(themeMode = mode) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    LiquidGlassPanel(title = stringResource(R.string.pref_accent_color)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AccentPreset.entries.forEach { preset ->
                val selected = settings.accentPreset == preset
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable {
                            viewModel.updateSettingsAndStudio { s, st ->
                                s.copy(accentPreset = preset) to st.copy(
                                    colorLab = if (st.colorLab.enabled) {
                                        st.colorLab.copy(primaryAccentHex = preset.hex)
                                    } else st.colorLab
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(preset.hex))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) palette.textPrimary else palette.glassBorderHighlight,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }

    LiquidGlassSettingsItem(
        title = stringResource(R.string.home_wallpaper),
        subtitle = settings.wallpaperPreset.title,
        icon = Icons.Rounded.Wallpaper,
        onClick = { showWallpaperDialog = true }
    )

    LiquidGlassPanel(title = stringResource(R.string.pref_icon_shape)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            IconShapeOption.entries.forEach { shape ->
                LiquidGlassButton(
                    text = shape.label,
                    primary = settings.iconShape == shape,
                    onClick = { viewModel.updateSettings { it.copy(iconShape = shape) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LiquidGlassSlider(
            label = stringResource(R.string.pref_icon_size),
            value = settings.iconSizeDp,
            onValueChange = { v -> viewModel.updateSettings { it.copy(iconSizeDp = v) } },
            valueRange = 42f..68f,
            valueText = "${settings.iconSizeDp.toInt()}dp"
        )
        LiquidGlassSlider(
            label = stringResource(R.string.pref_font_scale),
            value = settings.fontScale,
            onValueChange = { v -> viewModel.updateSettings { it.copy(fontScale = v) } },
            valueRange = 0.85f..1.35f,
            valueText = "${(settings.fontScale * 100).toInt()}%"
        )
    }

    LiquidGlassPanel(title = "Liquid Glass Optics") {
        LiquidGlassSlider(
            label = stringResource(R.string.pref_transparency),
            value = settings.glassTransparency,
            onValueChange = { v ->
                viewModel.updateSettingsAndStudio { s, st ->
                    s.copy(glassTransparency = v) to st.copy(
                        colorLab = st.colorLab.copy(surfaceTransparency = v)
                    )
                }
            },
            valueRange = 0.45f..0.92f,
            valueText = "${(settings.glassTransparency * 100).toInt()}%"
        )
        LiquidGlassSlider(
            label = stringResource(R.string.pref_blur_strength),
            value = settings.blurIntensity,
            onValueChange = { v -> viewModel.updateSettings { it.copy(blurIntensity = v) } },
            valueRange = 0f..1f,
            valueText = "${(settings.blurIntensity * 100).toInt()}%"
        )
        LiquidGlassSlider(
            label = stringResource(R.string.pref_glass_intensity),
            value = settings.glassIntensity,
            onValueChange = { v -> viewModel.updateSettings { it.copy(glassIntensity = v) } },
            valueRange = 0.2f..1f,
            valueText = "${(settings.glassIntensity * 100).toInt()}%"
        )
        LiquidGlassSlider(
            label = stringResource(R.string.pref_reflection_strength),
            value = settings.reflectionStrength,
            onValueChange = { v -> viewModel.updateSettings { it.copy(reflectionStrength = v) } },
            valueRange = 0f..1f,
            valueText = "${(settings.reflectionStrength * 100).toInt()}%"
        )
    }

    if (showWallpaperDialog) {
        WallpaperPickerDialog(
            currentPreset = settings.wallpaperPreset,
            onSelectPreset = { preset -> viewModel.updateSettings { it.copy(wallpaperPreset = preset) } },
            onSelectCustomUri = { uri ->
                try {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {
                }
                viewModel.updateSettings {
                    it.copy(wallpaperPreset = WallpaperPreset.CUSTOM_URI, customWallpaperUri = uri.toString())
                }
            },
            onDismiss = { showWallpaperDialog = false }
        )
    }
}

@Composable
private fun HomeSettingsSection(viewModel: NoirLauncherViewModel) {
    val settings = LocalLauncherSettings.current
    val pages by viewModel.homePages.collectAsStateWithLifecycle()

    LiquidGlassPanel(title = "Grid & Dock") {
        LiquidGlassSlider(
            label = stringResource(R.string.pref_grid_columns),
            value = settings.gridColumns.toFloat(),
            onValueChange = { v -> viewModel.updateSettings { it.copy(gridColumns = v.toInt()) } },
            valueRange = 3f..6f,
            valueText = "${settings.gridColumns} cols"
        )
        LiquidGlassSlider(
            label = stringResource(R.string.pref_grid_rows),
            value = settings.gridRows.toFloat(),
            onValueChange = { v -> viewModel.updateSettings { it.copy(gridRows = v.toInt()) } },
            valueRange = 4f..7f,
            valueText = "${settings.gridRows} rows"
        )
        LiquidGlassSlider(
            label = stringResource(R.string.pref_dock_count),
            value = settings.dockSlotCount.toFloat(),
            onValueChange = { v -> viewModel.updateSettings { it.copy(dockSlotCount = v.toInt()) } },
            valueRange = 3f..5f,
            valueText = "${settings.dockSlotCount} apps"
        )
    }

    LiquidGlassSettingsItem(
        title = stringResource(R.string.pref_show_weather),
        trailing = {
            LiquidGlassSwitch(
                checked = settings.showWeatherWidget,
                onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(showWeatherWidget = enabled) } }
            )
        }
    )

    LiquidGlassPanel(title = stringResource(R.string.pref_swipe_down_action)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SwipeDownAction.entries.forEach { action ->
                LiquidGlassButton(
                    text = action.label,
                    primary = settings.swipeDownAction == action,
                    onClick = {
                        val mappedGesture = when (action) {
                            SwipeDownAction.NOTIFICATION_CENTER -> GestureAction.NOTIFICATION_CENTER
                            SwipeDownAction.CONTROL_CENTER -> GestureAction.CONTROL_CENTER
                            SwipeDownAction.SEARCH -> GestureAction.SEARCH
                        }
                        viewModel.updateSettingsAndStudio { s, st ->
                            s.copy(swipeDownAction = action) to st.copy(
                                gestures = st.gestures.copy(swipeDownAction = mappedGesture)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    LiquidGlassPanel(title = "Home Pages (${pages.size})") {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            LiquidGlassButton(
                text = stringResource(R.string.home_add_page),
                onClick = { viewModel.addHomePage() },
                modifier = Modifier.weight(1f)
            )
            if (pages.size > 1) {
                LiquidGlassButton(
                    text = stringResource(R.string.home_remove_page),
                    primary = false,
                    onClick = { viewModel.removeHomePage(pages.lastIndex) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DrawerSettingsSection(viewModel: NoirLauncherViewModel) {
    val settings = LocalLauncherSettings.current
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()

    LiquidGlassPanel(title = "App Drawer Grid & Sorting") {
        LiquidGlassSlider(
            label = stringResource(R.string.pref_drawer_columns),
            value = settings.drawerColumns.toFloat(),
            onValueChange = { v -> viewModel.updateSettings { it.copy(drawerColumns = v.toInt()) } },
            valueRange = 3f..6f,
            valueText = "${settings.drawerColumns} cols"
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            DrawerSortMode.entries.forEach { mode ->
                LiquidGlassButton(
                    text = mode.label,
                    primary = settings.drawerSortMode == mode,
                    onClick = { viewModel.updateSettings { it.copy(drawerSortMode = mode) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    LiquidGlassSettingsItem(
        title = stringResource(R.string.pref_show_recent_apps),
        trailing = {
            LiquidGlassSwitch(
                checked = settings.showRecentAppsInDrawer,
                onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(showRecentAppsInDrawer = enabled) } }
            )
        }
    )

    if (settings.hiddenPackages.isNotEmpty()) {
        LiquidGlassPanel(title = stringResource(R.string.drawer_hidden_apps, settings.hiddenPackages.size)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                settings.hiddenPackages.forEach { pkg ->
                    val label = installedApps.firstOrNull { it.packageName == pkg }?.label ?: pkg
                    LiquidGlassButton(
                        text = "Unhide $label",
                        primary = false,
                        onClick = { viewModel.toggleHideApp(pkg) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationSettingsSection(viewModel: NoirLauncherViewModel) {
    val context = LocalContext.current
    val settings = LocalLauncherSettings.current
    val hasAccess by viewModel.hasNotificationAccess.collectAsStateWithLifecycle()

    LiquidGlassPanel(
        title = stringResource(R.string.notifications_permission_title),
        subtitle = if (hasAccess) "Notification access granted" else "Notification access not granted"
    ) {
        Text(
            text = stringResource(R.string.notifications_permission_desc),
            style = MaterialTheme.typography.bodySmall,
            color = LocalNoirGlassPalette.current.textSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        LiquidGlassButton(
            text = stringResource(R.string.notifications_open_settings),
            onClick = { ApiCompat.openNotificationListenerSettings(context) },
            modifier = Modifier.fillMaxWidth()
        )
    }

    LiquidGlassSettingsItem(
        title = stringResource(R.string.pref_notif_grouping),
        trailing = {
            LiquidGlassSwitch(
                checked = settings.notificationGrouping,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(notificationGrouping = v) } }
            )
        }
    )

    LiquidGlassSettingsItem(
        title = stringResource(R.string.notifications_privacy_mode),
        trailing = {
            LiquidGlassSwitch(
                checked = settings.notificationPrivacyMode,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(notificationPrivacyMode = v) } }
            )
        }
    )

    LiquidGlassSettingsItem(
        title = stringResource(R.string.pref_notif_history),
        trailing = {
            LiquidGlassSwitch(
                checked = settings.notificationHistoryEnabled,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(notificationHistoryEnabled = v) } }
            )
        }
    )
}

@Composable
private fun ControlCenterSettingsSection(viewModel: NoirLauncherViewModel) {
    val settings = LocalLauncherSettings.current
    val palette = LocalNoirGlassPalette.current

    LiquidGlassPanel(title = stringResource(R.string.control_customize_tiles)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ControlTileType.entries.forEach { tile ->
                val enabled = tile in settings.enabledControlTiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(tile.defaultTitle, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, modifier = Modifier.weight(1f))
                    if (enabled) {
                        IconButton(onClick = { viewModel.moveControlTile(tile, -1) }) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", tint = palette.mintHighlight)
                        }
                        IconButton(onClick = { viewModel.moveControlTile(tile, 1) }) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", tint = palette.mintHighlight)
                        }
                    }
                    LiquidGlassSwitch(
                        checked = enabled,
                        onCheckedChange = { viewModel.toggleControlTile(tile) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantSettingsSection(
    viewModel: NoirLauncherViewModel,
    assistantViewModel: AssistantViewModel
) {
    val settings = LocalLauncherSettings.current
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

    LiquidGlassPanel(
        title = "AI Provider",
        subtitle = "Firebase AI Logic • Gemini (App Check Secured)"
    ) {
        Text(
            text = if (isOnline) "Connected & ready. Zero client-side API keys are stored in the APK."
            else "Currently offline. NOIR Assistant requires internet; all launcher features continue offline.",
            style = MaterialTheme.typography.bodySmall,
            color = LocalNoirGlassPalette.current.textSecondary
        )
    }

    LiquidGlassSettingsItem(
        title = stringResource(R.string.assistant_voice_input),
        subtitle = "Enable microphone speech-to-text shortcut",
        trailing = {
            LiquidGlassSwitch(
                checked = settings.voiceInputEnabled,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(voiceInputEnabled = v) } }
            )
        }
    )

    LiquidGlassButton(
        text = stringResource(R.string.assistant_clear_chat),
        primary = false,
        onClick = { assistantViewModel.clearConversation() },
        modifier = Modifier.fillMaxWidth()
    )
}
