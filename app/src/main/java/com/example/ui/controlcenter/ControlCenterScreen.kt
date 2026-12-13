package com.example.ui.controlcenter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.model.ControlTileType
import com.example.core.model.ThemeMode
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassControlTile
import com.example.designsystem.LiquidGlassDialog
import com.example.designsystem.LiquidGlassPanel
import com.example.designsystem.LiquidGlassSlider
import com.example.designsystem.LiquidGlassSwitch
import com.example.designsystem.LiquidGlassToolbar
import com.example.launcher.NoirLauncherViewModel
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.live.NoirMusicIslandCard
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig

@Composable
fun ControlCenterScreen(
    viewModel: NoirLauncherViewModel,
    onOpenSettings: () -> Unit,
    onOpenControlEditor: () -> Unit = onOpenSettings,
    onOpenStandby: () -> Unit = {},
    onOpenCharging: () -> Unit = {},
    onOpenFocus: () -> Unit = {},
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    val studio = LocalNoirStudioConfig.current
    val state by viewModel.controlState.collectAsStateWithLifecycle()
    val media by viewModel.mediaState.collectAsStateWithLifecycle()
    val battery by viewModel.batteryState.collectAsStateWithLifecycle()

    var showCustomizeTiles by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.controlController.refresh()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NoirWallpaperBackground(blurBackdrop = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.deepBackground.copy(alpha = 0.56f))
                .navigationBarsPadding()
        ) {
            LiquidGlassToolbar(
                title = stringResource(R.string.control_title),
                subtitle = "${battery.levelPercent}% • ${battery.plugTypeLabel}",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onOpenControlEditor) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.control_customize_tiles),
                            tint = palette.mintHighlight
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.feedbackMessage?.let { msg ->
                    LiquidGlassPanel {
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = palette.mintHighlight)
                    }
                }

                if (studio.controlStudio.showExpandableMusicPanel) {
                    NoirMusicIslandCard(
                        media = media,
                        onTogglePlayPause = { viewModel.mediaController.togglePlayPause() },
                        onSkipNext = { viewModel.mediaController.skipNext() },
                        onSkipPrev = { viewModel.mediaController.skipPrevious() },
                        onSeekTo = { viewModel.mediaController.seekTo(it) }
                    )
                }

                // Sliders panel (Brightness & Volume)
                LiquidGlassPanel {
                    LiquidGlassSlider(
                        label = stringResource(R.string.control_brightness),
                        value = state.brightnessFraction,
                        onValueChange = { viewModel.controlController.setBrightnessFraction(it) },
                        valueRange = 0.04f..1f,
                        valueText = "${(state.brightnessFraction * 100).toInt()}%"
                    )
                    if (!state.canWriteSystemSettings) {
                        LiquidGlassButton(
                            text = stringResource(R.string.control_write_settings_prompt),
                            primary = false,
                            onClick = { viewModel.controlController.openWriteSettingsPermission() },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    LiquidGlassSlider(
                        label = stringResource(R.string.control_volume),
                        value = state.mediaVolume.toFloat(),
                        onValueChange = { viewModel.controlController.setMediaVolume(it.toInt()) },
                        valueRange = 0f..state.mediaVolumeMax.toFloat().coerceAtLeast(1f),
                        valueText = "${state.mediaVolume}/${state.mediaVolumeMax}"
                    )
                }

                val tileHeight = studio.controlStudio.tileSize.heightDp.dp
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(settings.enabledControlTiles, key = { it.name }) { tile ->
                        val mod = Modifier.defaultMinSize(minHeight = tileHeight)
                        when (tile) {
                            ControlTileType.WIFI -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_wifi),
                                statusText = if (state.wifiConnected) "Connected" else "Open Panel",
                                icon = Icons.Rounded.Wifi,
                                active = state.wifiConnected,
                                onClick = { viewModel.controlController.openWifiPanel() },
                                modifier = mod
                            )
                            ControlTileType.BLUETOOTH -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_bluetooth),
                                statusText = when (state.bluetoothEnabled) {
                                    true -> "On"
                                    false -> "Off"
                                    null -> "Open Settings"
                                },
                                icon = Icons.Rounded.Bluetooth,
                                active = state.bluetoothEnabled == true,
                                onClick = { viewModel.controlController.openBluetoothSettings() },
                                modifier = mod
                            )
                            ControlTileType.MOBILE_DATA -> LiquidGlassControlTile(
                                title = "Mobile Data",
                                statusText = if (state.cellularConnected) "Active" else "Data Settings",
                                icon = Icons.Rounded.SignalCellularAlt,
                                active = state.cellularConnected,
                                onClick = { viewModel.controlController.openMobileDataSettings() },
                                modifier = mod
                            )
                            ControlTileType.FLASHLIGHT -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_flashlight),
                                statusText = when {
                                    !state.flashlightAvailable -> "Unavailable"
                                    state.flashlightOn -> "On"
                                    else -> "Off"
                                },
                                icon = Icons.Rounded.FlashlightOn,
                                active = state.flashlightOn,
                                available = state.flashlightAvailable,
                                onClick = { viewModel.controlController.toggleFlashlight() },
                                modifier = mod
                            )
                            ControlTileType.AIRPLANE_MODE -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_airplane),
                                statusText = if (state.airplaneModeOn) "On" else "Open Settings",
                                icon = Icons.Rounded.AirplanemodeActive,
                                active = state.airplaneModeOn,
                                onClick = { viewModel.controlController.openAirplaneSettings() },
                                modifier = mod
                            )
                            ControlTileType.SCREEN_ROTATION -> LiquidGlassControlTile(
                                title = "Auto Rotate",
                                statusText = if (state.autoRotateEnabled) "On" else "Locked",
                                icon = Icons.Rounded.ScreenRotation,
                                active = state.autoRotateEnabled,
                                onClick = { viewModel.controlController.toggleAutoRotation() },
                                modifier = mod
                            )
                            ControlTileType.SCREEN_TIMEOUT -> LiquidGlassControlTile(
                                title = "Timeout",
                                statusText = "${state.screenTimeoutMs / 1000}s",
                                icon = Icons.Rounded.Timer,
                                active = state.canWriteSystemSettings,
                                onClick = { viewModel.controlController.cycleScreenTimeout() },
                                modifier = mod
                            )
                            ControlTileType.BATTERY_SAVER -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_battery_saver),
                                statusText = if (settings.batterySaverEnabled || state.systemBatterySaverOn) "Active" else "Off",
                                icon = Icons.Rounded.BatterySaver,
                                active = settings.batterySaverEnabled || state.systemBatterySaverOn,
                                onClick = { viewModel.updateSettings { it.copy(batterySaverEnabled = !it.batterySaverEnabled) } },
                                modifier = mod
                            )
                            ControlTileType.DARK_MODE -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_dark_mode),
                                statusText = settings.themeMode.name,
                                icon = Icons.Rounded.DarkMode,
                                active = settings.themeMode == ThemeMode.DARK,
                                onClick = {
                                    val next = if (settings.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                    viewModel.updateSettings { it.copy(themeMode = next) }
                                },
                                modifier = mod
                            )
                            ControlTileType.FOCUS_MODE -> LiquidGlassControlTile(
                                title = "Focus Space",
                                statusText = if (studio.focusSpace.enabled) studio.focusSpace.activeProfileName else "Off",
                                icon = Icons.Rounded.DoNotDisturbOn,
                                active = studio.focusSpace.enabled,
                                onClick = onOpenFocus,
                                modifier = mod
                            )
                            ControlTileType.ALARM -> LiquidGlassControlTile(
                                title = "Alarms",
                                statusText = "Clock",
                                icon = Icons.Rounded.Alarm,
                                active = false,
                                onClick = { viewModel.controlController.openAlarmClock() },
                                modifier = mod
                            )
                            ControlTileType.CALCULATOR -> LiquidGlassControlTile(
                                title = "Calculator",
                                statusText = "Quick Launch",
                                icon = Icons.Rounded.Calculate,
                                active = false,
                                onClick = { viewModel.controlController.openCalculator() },
                                modifier = mod
                            )
                            ControlTileType.CAMERA -> LiquidGlassControlTile(
                                title = "Camera",
                                statusText = "Quick Launch",
                                icon = Icons.Rounded.CameraAlt,
                                active = false,
                                onClick = { viewModel.controlController.openCamera() },
                                modifier = mod
                            )
                            ControlTileType.STANDBY_MODE -> LiquidGlassControlTile(
                                title = "Standby",
                                statusText = studio.standby.style.label,
                                icon = Icons.Rounded.Bedtime,
                                active = false,
                                onClick = onOpenStandby,
                                modifier = mod
                            )
                            ControlTileType.CHARGING_SPACE -> LiquidGlassControlTile(
                                title = "Battery Space",
                                statusText = "${battery.levelPercent}%",
                                icon = Icons.Rounded.BatteryChargingFull,
                                active = battery.isCharging,
                                onClick = onOpenCharging,
                                modifier = mod
                            )
                            ControlTileType.DISPLAY_SETTINGS -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_display_settings),
                                statusText = "System",
                                icon = Icons.Rounded.Brightness6,
                                active = false,
                                onClick = { viewModel.controlController.openDisplaySettings() },
                                modifier = mod
                            )
                            ControlTileType.SOUND_SETTINGS -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_sound_settings),
                                statusText = "System",
                                icon = Icons.Rounded.VolumeUp,
                                active = false,
                                onClick = { viewModel.controlController.openSoundSettings() },
                                modifier = mod
                            )
                            ControlTileType.SYSTEM_SETTINGS -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_system_settings),
                                statusText = "Android",
                                icon = Icons.Rounded.Settings,
                                active = false,
                                onClick = { viewModel.controlController.openSystemSettings() },
                                modifier = mod
                            )
                            ControlTileType.LAUNCHER_SETTINGS -> LiquidGlassControlTile(
                                title = "NOIR Studio",
                                statusText = "Customize",
                                icon = Icons.Rounded.Tune,
                                active = false,
                                onClick = onOpenSettings,
                                modifier = mod
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCustomizeTiles) {
        LiquidGlassDialog(
            onDismissRequest = { showCustomizeTiles = false },
            title = stringResource(R.string.control_customize_tiles)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ControlTileType.entries.forEach { tile ->
                    val enabled = tile in settings.enabledControlTiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tile.defaultTitle, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                        LiquidGlassSwitch(
                            checked = enabled,
                            onCheckedChange = { viewModel.toggleControlTile(tile) },
                            contentDescription = tile.defaultTitle
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LiquidGlassButton(
                text = stringResource(R.string.action_done),
                onClick = { showCustomizeTiles = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
