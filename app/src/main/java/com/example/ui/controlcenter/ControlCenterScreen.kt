package com.example.ui.controlcenter

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Settings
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
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette

@Composable
fun ControlCenterScreen(
    viewModel: NoirLauncherViewModel,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    val state by viewModel.controlState.collectAsStateWithLifecycle()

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
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showCustomizeTiles = true }) {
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.feedbackMessage?.let { msg ->
                    LiquidGlassPanel {
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = palette.mintHighlight)
                    }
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

                // Customizable Control Tiles
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(settings.enabledControlTiles, key = { it.name }) { tile ->
                        when (tile) {
                            ControlTileType.WIFI -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_wifi),
                                statusText = if (state.wifiConnected) "Connected" else "Open Panel",
                                icon = Icons.Rounded.Wifi,
                                active = state.wifiConnected,
                                onClick = { viewModel.controlController.openWifiPanel() }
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
                                onClick = { viewModel.controlController.openBluetoothSettings() }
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
                                onClick = { viewModel.controlController.toggleFlashlight() }
                            )
                            ControlTileType.AIRPLANE_MODE -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_airplane),
                                statusText = if (state.airplaneModeOn) "On" else "Open Settings",
                                icon = Icons.Rounded.AirplanemodeActive,
                                active = state.airplaneModeOn,
                                onClick = { viewModel.controlController.openAirplaneSettings() }
                            )
                            ControlTileType.BATTERY_SAVER -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_battery_saver),
                                statusText = if (settings.batterySaverEnabled || state.systemBatterySaverOn) "Active" else "Off",
                                icon = Icons.Rounded.BatterySaver,
                                active = settings.batterySaverEnabled || state.systemBatterySaverOn,
                                onClick = {
                                    viewModel.updateSettings { it.copy(batterySaverEnabled = !it.batterySaverEnabled) }
                                }
                            )
                            ControlTileType.DARK_MODE -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_dark_mode),
                                statusText = settings.themeMode.name,
                                icon = Icons.Rounded.DarkMode,
                                active = settings.themeMode == ThemeMode.DARK,
                                onClick = {
                                    val next = if (settings.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                    viewModel.updateSettings { it.copy(themeMode = next) }
                                }
                            )
                            ControlTileType.DISPLAY_SETTINGS -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_display_settings),
                                statusText = "System",
                                icon = Icons.Rounded.Brightness6,
                                active = false,
                                onClick = { viewModel.controlController.openDisplaySettings() }
                            )
                            ControlTileType.SOUND_SETTINGS -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_sound_settings),
                                statusText = "System",
                                icon = Icons.Rounded.VolumeUp,
                                active = false,
                                onClick = { viewModel.controlController.openSoundSettings() }
                            )
                            ControlTileType.SYSTEM_SETTINGS -> LiquidGlassControlTile(
                                title = stringResource(R.string.control_system_settings),
                                statusText = "Android",
                                icon = Icons.Rounded.Settings,
                                active = false,
                                onClick = { viewModel.controlController.openSystemSettings() }
                            )
                            ControlTileType.LAUNCHER_SETTINGS -> LiquidGlassControlTile(
                                title = "NOIR Settings",
                                statusText = "Customize",
                                icon = Icons.Rounded.Tune,
                                active = false,
                                onClick = onOpenSettings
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
