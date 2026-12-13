package com.example.ui.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.compat.ApiCompat
import com.example.core.model.WallpaperPreset
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassCard
import com.example.designsystem.LiquidGlassPanel
import com.example.designsystem.LiquidGlassSwitch
import com.example.designsystem.LiquidGlassToolbar
import com.example.launcher.NoirLauncherViewModel
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

// Screen 1: Splash Screen
@Composable
fun SplashScreen(
    isStudioLoaded: Boolean,
    onboardingCompleted: Boolean,
    onContinueToWelcome: () -> Unit,
    onContinueToHome: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val scale = remember { Animatable(0.86f) }
    val alpha = remember { Animatable(0f) }
    val loadedState by rememberUpdatedState(isStudioLoaded)
    val completedState by rememberUpdatedState(onboardingCompleted)
    val goWelcome by rememberUpdatedState(onContinueToWelcome)
    val goHome by rememberUpdatedState(onContinueToHome)

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(320))
        scale.animateTo(1f, tween(420))
        delay(450L)
        snapshotFlow { loadedState }.first { it }
        if (completedState) goHome() else goWelcome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF073D2B).copy(alpha = 0.45f), Color(0xFF050706))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF080D0B))
                    .border(1.5.dp, Color(0xFF00D68F).copy(alpha = 0.7f), RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "NOIR X",
                    tint = Color(0xFF00D68F),
                    modifier = Modifier.size(42.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "NOIR X",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "3D LIQUID GLASS EXPERIENCE",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF00D68F)
            )
        }
    }
}

// Screen 2: Welcome Screen
@Composable
fun WelcomeScreen(
    onStartSetup: () -> Unit,
    onSkipToHome: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    Box(modifier = Modifier.fillMaxSize()) {
        NoirWallpaperBackground(blurBackdrop = false)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Welcome to NOIR X",
                    style = MaterialTheme.typography.headlineLarge,
                    color = palette.textPrimary
                )
                Text(
                    text = "A futuristic Liquid Glass Android launcher built around four equal-priority live experiences, deep personalization studios, and smooth adaptive performance.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )

                PillarWelcomeCard(
                    icon = Icons.Rounded.DynamicFeed,
                    title = "NOIR Dynamic Island",
                    desc = "Interactive pill for timers, charging, music, calls/status & notifications."
                )
                PillarWelcomeCard(
                    icon = Icons.Rounded.MusicNote,
                    title = "Interactive Music Island",
                    desc = "Live playback controls, animated art & 5-mode real-time audio visualizer."
                )
                PillarWelcomeCard(
                    icon = Icons.Rounded.Layers,
                    title = "NOIR Super Island",
                    desc = "Swipeable stacked glass cards combining active tasks and smart shortcuts."
                )
                PillarWelcomeCard(
                    icon = Icons.Rounded.GraphicEq,
                    title = "NOIR Status Bar",
                    desc = "Clean in-app status bar with custom typography, clock, Wi-Fi & battery."
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 20.dp)) {
                LiquidGlassButton(
                    text = "Personalize Setup",
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = onStartSetup,
                    testTagName = "welcome_start_setup",
                    modifier = Modifier.fillMaxWidth()
                )
                LiquidGlassButton(
                    text = "Skip to Home",
                    primary = false,
                    onClick = onSkipToHome,
                    testTagName = "welcome_skip_home",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PillarWelcomeCard(icon: ImageVector, title: String, desc: String) {
    val palette = LocalNoirGlassPalette.current
    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = palette.accentGlow, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.size(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
        }
    }
}

// Screen 3: Initial Setup
@Composable
fun InitialSetupScreen(
    viewModel: NoirLauncherViewModel,
    onNextPermissions: () -> Unit,
    onFinishHome: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    val studio = LocalNoirStudioConfig.current
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        NoirWallpaperBackground(blurBackdrop = true)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.deepBackground.copy(alpha = 0.56f))
                .navigationBarsPadding()
        ) {
            LiquidGlassToolbar(title = "Initial Setup", subtitle = "Tailor NOIR X to your style", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassPanel(title = "Choose Starter Profile") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        profiles.take(4).forEach { profile ->
                            val selected = studio.activeProfileId == profile.id
                            LiquidGlassButton(
                                text = "${profile.name} — ${profile.kind.subtitle}",
                                primary = selected,
                                onClick = { viewModel.applyProfile(profile) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                LiquidGlassPanel(title = "Four Priority Features") {
                    SetupToggleRow("NOIR Dynamic Island", studio.dynamicIsland.enabled) { v ->
                        viewModel.updateStudioConfig { it.copy(dynamicIsland = it.dynamicIsland.copy(enabled = v)) }
                    }
                    SetupToggleRow("Interactive Music Island", studio.musicIsland.enabled) { v ->
                        viewModel.updateStudioConfig { it.copy(musicIsland = it.musicIsland.copy(enabled = v)) }
                    }
                    SetupToggleRow("NOIR Super Island", studio.superIsland.enabled) { v ->
                        viewModel.updateStudioConfig { it.copy(superIsland = it.superIsland.copy(enabled = v)) }
                    }
                    SetupToggleRow("NOIR Status Bar", studio.statusBar.enabled) { v ->
                        viewModel.updateStudioConfig { it.copy(statusBar = it.statusBar.copy(enabled = v)) }
                    }
                }

                LiquidGlassPanel(title = "Glass Wallpaper Preset") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            WallpaperPreset.OBSIDIAN_EMERALD,
                            WallpaperPreset.AURORA_GLASS,
                            WallpaperPreset.MONOLITH_MINT
                        ).forEach { preset ->
                            LiquidGlassButton(
                                text = preset.title.substringBefore(" "),
                                primary = settings.wallpaperPreset == preset,
                                onClick = { viewModel.updateSettings { it.copy(wallpaperPreset = preset) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassButton(
                    text = "Permissions",
                    primary = false,
                    icon = Icons.Rounded.Security,
                    onClick = onNextPermissions,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Launch Home",
                    icon = Icons.Rounded.CheckCircle,
                    onClick = {
                        viewModel.completeOnboarding()
                        onFinishHome()
                    },
                    testTagName = "initial_setup_finish",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SetupToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val palette = LocalNoirGlassPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
        LiquidGlassSwitch(checked = checked, onCheckedChange = onChange, contentDescription = label)
    }
}

// Screen 4: Permission Explanation Screen
@Composable
fun PermissionGuideScreen(
    viewModel: NoirLauncherViewModel,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current
    val hasNotif by viewModel.hasNotificationAccess.collectAsStateWithLifecycle()
    val hasUsage by viewModel.hasUsageAccess.collectAsStateWithLifecycle()
    val isDefault by viewModel.isDefaultLauncher.collectAsStateWithLifecycle()
    val controlState by viewModel.controlState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        NoirWallpaperBackground(blurBackdrop = true)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.deepBackground.copy(alpha = 0.56f))
                .navigationBarsPadding()
        ) {
            LiquidGlassToolbar(
                title = "Permission Guide",
                subtitle = "Optional system capabilities — all user-controlled",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PermissionCard(
                    icon = Icons.Rounded.Notifications,
                    title = "Notification & Media Session Access",
                    granted = hasNotif,
                    explanation = "Powers NOIR Notification Center, Super Island alert cards, and live Spotify/YouTube/Music controls + album art inside Interactive Music Island. All data stays strictly on your device.",
                    buttonText = if (hasNotif) "Access Granted" else "Open Notification Access",
                    onClick = { ApiCompat.openNotificationListenerSettings(context) }
                )

                PermissionCard(
                    icon = Icons.Rounded.Tune,
                    title = "Modify System Settings",
                    granted = controlState.canWriteSystemSettings,
                    explanation = "Lets NOIR Control Center adjust screen brightness, auto-rotation, and screen timeout directly.",
                    buttonText = if (controlState.canWriteSystemSettings) "Permission Granted" else "Allow Modify Settings",
                    onClick = { viewModel.controlController.openWriteSettingsPermission() }
                )

                PermissionCard(
                    icon = Icons.Rounded.Settings,
                    title = "App Usage Access (Optional)",
                    granted = hasUsage,
                    explanation = "Enables Recently Used sorting inside NOIR App Drawer and Smart Search.",
                    buttonText = if (hasUsage) "Access Granted" else "Open Usage Access",
                    onClick = { ApiCompat.openUsageAccessSettings(context) }
                )

                PermissionCard(
                    icon = Icons.Rounded.Home,
                    title = "Default Home Launcher",
                    granted = isDefault,
                    explanation = "Optional: Set NOIR X as your Android Home App. You can switch back to OxygenOS/system launcher anytime from Android Settings.",
                    buttonText = if (isDefault) "Active Home App" else "Choose Default Home",
                    onClick = { ApiCompat.openDefaultHomeSettings(context) }
                )

                LiquidGlassButton(
                    text = "Continue to NOIR X",
                    icon = Icons.Rounded.CheckCircle,
                    onClick = {
                        viewModel.completeOnboarding()
                        onDone()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "permission_guide_done"
                )
            }
        }
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    granted: Boolean,
    explanation: String,
    buttonText: String,
    onClick: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    LiquidGlassPanel(
        title = title,
        subtitle = if (granted) "Enabled" else "Optional"
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(icon, contentDescription = null, tint = if (granted) palette.accentGlow else palette.mintHighlight, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LiquidGlassButton(
            text = buttonText,
            primary = !granted,
            onClick = onClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
