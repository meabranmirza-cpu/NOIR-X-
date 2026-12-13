package com.example.ui.settings

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.compat.ApiCompat
import com.example.core.model.AppLanguage
import com.example.core.model.PerformanceMode
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassPanel
import com.example.designsystem.LiquidGlassSettingsItem
import com.example.designsystem.LiquidGlassSlider
import com.example.designsystem.LiquidGlassSwitch
import com.example.launcher.NoirLauncherViewModel
import com.example.ui.theme.LocalAdaptiveRenderConfig
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette
import kotlinx.coroutines.launch

@Composable
fun AccessibilitySettingsSection(viewModel: NoirLauncherViewModel) {
    val settings = LocalLauncherSettings.current

    LiquidGlassPanel(title = stringResource(R.string.settings_accessibility)) {
        LiquidGlassSlider(
            label = stringResource(R.string.pref_font_scale),
            value = settings.fontScale,
            onValueChange = { v -> viewModel.updateSettings { it.copy(fontScale = v) } },
            valueRange = 0.85f..1.40f,
            valueText = "${(settings.fontScale * 100).toInt()}%"
        )
    }

    LiquidGlassSettingsItem(
        title = stringResource(R.string.pref_high_contrast),
        subtitle = "Strengthen glass borders and text contrast",
        trailing = {
            LiquidGlassSwitch(
                checked = settings.highContrast,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(highContrast = v) } }
            )
        }
    )

    LiquidGlassSettingsItem(
        title = stringResource(R.string.pref_reduced_motion),
        subtitle = "Reduce spring tilt and transition motion",
        trailing = {
            LiquidGlassSwitch(
                checked = settings.reducedMotion,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(reducedMotion = v) } }
            )
        }
    )

    LiquidGlassSettingsItem(
        title = stringResource(R.string.pref_disable_animations),
        subtitle = "Use instant transitions across launcher surfaces",
        trailing = {
            LiquidGlassSwitch(
                checked = settings.disableAnimations,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(disableAnimations = v) } }
            )
        }
    )

    val studio = com.example.ui.theme.LocalNoirStudioConfig.current
    LiquidGlassSettingsItem(
        title = "Simple-Use Accessibility Mode",
        subtitle = "Enlarge labels & simplify visual density for effortless reading",
        trailing = {
            LiquidGlassSwitch(
                checked = studio.simpleUseMode,
                onCheckedChange = { v -> viewModel.updateStudioConfig { it.copy(simpleUseMode = v) } }
            )
        }
    )
}

@Composable
fun PerformanceSettingsSection(viewModel: NoirLauncherViewModel) {
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    val adaptive by viewModel.adaptiveConfig.collectAsStateWithLifecycle()
    val caps by viewModel.deviceCapabilities.collectAsStateWithLifecycle()

    LiquidGlassPanel(
        title = "NOIR Adaptive Engine",
        subtitle = "Active Profile: ${adaptive.effectiveProfile.name} (${adaptive.adaptationReason})"
    ) {
        Text(
            text = "RAM: ${caps.availableRamMb}MB free / ${caps.totalRamMb}MB • ${caps.cpuCores} cores • Thermal: ${caps.thermalStatusLabel} • API ${caps.apiLevel}",
            style = MaterialTheme.typography.labelSmall,
            color = palette.mintHighlight
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val descriptions = mapOf(
                PerformanceMode.AUTO to "Automatically selects LOW, MEDIUM, or HIGH based on RAM, CPU, thermals, and Battery Saver.",
                PerformanceMode.LOW to "Lightweight glass, reduced blur, minimal reflections, and battery-first rendering.",
                PerformanceMode.MEDIUM to "Balanced frosted blur, smooth spring transitions, and moderate 3D depth.",
                PerformanceMode.HIGH to "Maximum Liquid Glass depth, rich reflections, and hardware RenderEffect blur."
            )
            PerformanceMode.entries.forEach { mode ->
                val selected = settings.performanceMode == mode
                LiquidGlassButton(
                    text = mode.name,
                    primary = selected,
                    onClick = { viewModel.updateSettings { it.copy(performanceMode = mode) } },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = descriptions[mode].orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        }
    }

    LiquidGlassSettingsItem(
        title = stringResource(R.string.pref_battery_saver),
        subtitle = "Reduce blur, reflections, and motion while keeping full launcher speed",
        trailing = {
            LiquidGlassSwitch(
                checked = settings.batterySaverEnabled,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(batterySaverEnabled = v) } }
            )
        }
    )

    LiquidGlassSettingsItem(
        title = stringResource(R.string.pref_auto_adapt),
        subtitle = "Step down effects smoothly under thermal or memory pressure",
        trailing = {
            LiquidGlassSwitch(
                checked = settings.dynamicAdaptationEnabled,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(dynamicAdaptationEnabled = v) } }
            )
        }
    )
}

@Composable
fun OfflineSettingsSection(viewModel: NoirLauncherViewModel) {
    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var backupStatus by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
        onResult = { uri ->
            if (uri != null) {
                scope.launch {
                    try {
                        val json = viewModel.exportBackup()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                        backupStatus = "Settings backup exported successfully."
                    } catch (e: Exception) {
                        backupStatus = e.localizedMessage ?: "Export failed."
                    }
                }
            }
        }
    )

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                scope.launch {
                    try {
                        val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        val ok = raw != null && viewModel.importBackup(raw)
                        backupStatus = if (ok) "Settings backup restored." else "Invalid NOIR X backup file."
                    } catch (e: Exception) {
                        backupStatus = e.localizedMessage ?: "Import failed."
                    }
                }
            }
        }
    )

    LiquidGlassPanel(
        title = "Offline Launcher Readiness",
        subtitle = if (isOnline) "Network: Online" else "Network: Offline"
    ) {
        Text(
            text = "Offline ready (${installedApps.size} installed apps cached): Home Screen, App Drawer, NOIR Smart App Search, Folders, App Launching, Customization, and Android Widgets work without internet. NOIR Assistant, Circle to Search, Web Search, and Live Weather require internet.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )
    }

    LiquidGlassSettingsItem(
        title = "Offline Search Only",
        subtitle = "Hide web search shortcuts inside NOIR Smart Search",
        trailing = {
            LiquidGlassSwitch(
                checked = settings.offlineSearchOnly,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(offlineSearchOnly = v) } }
            )
        }
    )

    LiquidGlassPanel(title = "Local Backup & Restore") {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            LiquidGlassButton(
                text = stringResource(R.string.pref_export_backup),
                icon = Icons.Rounded.Upload,
                onClick = { exportLauncher.launch("noirx_backup.json") },
                modifier = Modifier.weight(1f)
            )
            LiquidGlassButton(
                text = stringResource(R.string.pref_import_backup),
                icon = Icons.Rounded.Download,
                primary = false,
                onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                modifier = Modifier.weight(1f)
            )
        }
        backupStatus?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(msg, style = MaterialTheme.typography.labelSmall, color = palette.mintHighlight)
        }
    }
}

@Composable
fun PrivacySettingsSection(viewModel: NoirLauncherViewModel) {
    val context = LocalContext.current
    val hasNotif by viewModel.hasNotificationAccess.collectAsStateWithLifecycle()
    val hasUsage by viewModel.hasUsageAccess.collectAsStateWithLifecycle()
    val isDefault by viewModel.isDefaultLauncher.collectAsStateWithLifecycle()

    LiquidGlassPanel(title = "Privacy Guarantees") {
        Text(
            text = "NOIR X stores your layout, folders, preferences, and notification history locally on-device. Notifications are never transmitted to external servers. Screen capture for Circle to Search only runs once with explicit Android consent.",
            style = MaterialTheme.typography.bodySmall,
            color = LocalNoirGlassPalette.current.textSecondary
        )
    }

    LiquidGlassSettingsItem(
        title = "Notification Listener Access",
        subtitle = if (hasNotif) "Granted" else "Not granted — tap to configure",
        onClick = { ApiCompat.openNotificationListenerSettings(context) }
    )

    LiquidGlassSettingsItem(
        title = "Usage Access (Recently Used Apps)",
        subtitle = if (hasUsage) "Granted" else "Optional — tap to grant in Android Settings",
        onClick = { ApiCompat.openUsageAccessSettings(context) }
    )

    LiquidGlassSettingsItem(
        title = "Default Home Launcher",
        subtitle = if (isDefault) "NOIR X is active Home" else "Optional — tap to select default Home",
        onClick = { ApiCompat.openDefaultHomeSettings(context) }
    )
}

@Composable
fun LanguageSettingsSection(viewModel: NoirLauncherViewModel) {
    val settings = LocalLauncherSettings.current
    LiquidGlassPanel(title = stringResource(R.string.settings_language)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppLanguage.entries.forEach { lang ->
                LiquidGlassButton(
                    text = lang.displayName,
                    primary = settings.language == lang,
                    onClick = { viewModel.updateSettings { it.copy(language = lang) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun AboutSettingsSection(viewModel: NoirLauncherViewModel) {
    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current
    val caps by viewModel.deviceCapabilities.collectAsStateWithLifecycle()
    val adaptive = LocalAdaptiveRenderConfig.current

    val versionName = remember {
        try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            info.versionName ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }
    }

    LiquidGlassPanel(title = "NOIR X Launcher", subtitle = "Version $versionName") {
        Text(
            text = "3D Liquid Glass Native Android Launcher (Android 8.0+ / API ${Build.VERSION.SDK_INT}).",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Device: ${Build.MANUFACTURER} ${Build.MODEL} • Adaptive Profile: ${adaptive.effectiveProfile.name} • Display ${caps.screenWidthPx}×${caps.screenHeightPx} (${caps.densityDpi}dpi)",
            style = MaterialTheme.typography.labelSmall,
            color = palette.mintHighlight
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Open-source libraries: Jetpack Compose, Material 3, AndroidX Navigation, DataStore, Room, Coil, OkHttp, Firebase AI Logic, Space Grotesk, Plus Jakarta Sans, and JetBrains Mono.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )
    }
}

@Composable
fun LauncherManagementSection(viewModel: NoirLauncherViewModel) {
    val context = LocalContext.current
    val isDefault by viewModel.isDefaultLauncher.collectAsStateWithLifecycle()

    LiquidGlassPanel(
        title = stringResource(R.string.settings_launcher),
        subtitle = if (isDefault) "NOIR X is currently your Default Home App" else "System launcher is currently active"
    ) {
        Text(
            text = stringResource(R.string.launcher_recovery_instructions),
            style = MaterialTheme.typography.bodySmall,
            color = LocalNoirGlassPalette.current.textSecondary
        )
        Spacer(modifier = Modifier.height(14.dp))
        LiquidGlassButton(
            text = stringResource(R.string.pref_set_default_home),
            icon = Icons.Rounded.Home,
            onClick = { ApiCompat.openDefaultHomeSettings(context) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        LiquidGlassButton(
            text = stringResource(R.string.pref_restore_original_launcher),
            icon = Icons.Rounded.Restore,
            primary = false,
            onClick = { ApiCompat.openDefaultHomeSettings(context) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
