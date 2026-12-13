package com.example.ui.studios

import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.model.ColorGradingPreset
import com.example.core.model.DepthEffectConfig
import com.example.core.model.WallpaperPreset
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassCard
import com.example.designsystem.LiquidGlassDialog
import com.example.designsystem.LiquidGlassPanel
import com.example.designsystem.LiquidGlassSlider
import com.example.launcher.NoirLauncherViewModel
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig

private data class GalleryBackdropItem(
    val title: String,
    val category: String,
    val preset: WallpaperPreset,
    val drawableRes: Int,
    val grading: ColorGradingPreset
)

// Screen 16: Wallpaper Studio & NOIR Glass Gallery
@Composable
fun WallpaperStudioScreen(
    viewModel: NoirLauncherViewModel,
    onOpenDepthEditor: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current

    val categories = remember {
        listOf("All", "Liquid Glass", "Black Emerald", "Cinematic", "Space", "Nature", "Abstract", "Minimal", "Depth")
    }
    var selectedCat by remember { mutableStateOf("All") }

    val gallery = remember {
        listOf(
            GalleryBackdropItem("Obsidian Emerald", "Black Emerald", WallpaperPreset.OBSIDIAN_EMERALD, R.drawable.img_wallpaper_obsidian_emerald, ColorGradingPreset.EMERALD_NOIR),
            GalleryBackdropItem("Aurora Refraction", "Liquid Glass", WallpaperPreset.AURORA_GLASS, R.drawable.img_wallpaper_aurora_glass, ColorGradingPreset.CYBER_MINT),
            GalleryBackdropItem("Monolith Mint", "Minimal", WallpaperPreset.MONOLITH_MINT, R.drawable.img_wallpaper_monolith_mint, ColorGradingPreset.SILVER_FROST),
            GalleryBackdropItem("Deep Space Horizon", "Space", WallpaperPreset.OBSIDIAN_EMERALD, R.drawable.img_wallpaper_obsidian_emerald, ColorGradingPreset.DEEP_OBSIDIAN),
            GalleryBackdropItem("Emerald Canopy", "Nature", WallpaperPreset.AURORA_GLASS, R.drawable.img_wallpaper_aurora_glass, ColorGradingPreset.EMERALD_NOIR),
            GalleryBackdropItem("Cinematic Prism", "Cinematic", WallpaperPreset.MONOLITH_MINT, R.drawable.img_wallpaper_monolith_mint, ColorGradingPreset.DEEP_OBSIDIAN),
            GalleryBackdropItem("Glass Monolith", "Abstract", WallpaperPreset.AURORA_GLASS, R.drawable.img_wallpaper_aurora_glass, ColorGradingPreset.NONE),
            GalleryBackdropItem("Depth Layer Dark", "Depth", WallpaperPreset.OBSIDIAN_EMERALD, R.drawable.img_wallpaper_obsidian_emerald, ColorGradingPreset.EMERALD_NOIR)
        )
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {
                }
                viewModel.updateSettings {
                    it.copy(wallpaperPreset = WallpaperPreset.CUSTOM_URI, customWallpaperUri = uri.toString())
                }
            }
        }
    )

    StudioScaffold(
        title = "NOIR Glass Gallery",
        subtitle = "Curated wallpapers, depth layers & device photos",
        onBack = onBack
    ) {
        LiquidGlassPanel(title = "Active Wallpaper & Actions") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, palette.glassBorderHighlight, RoundedCornerShape(20.dp))
            ) {
                NoirWallpaperBackground(blurBackdrop = false)
                Text(
                    text = settings.wallpaperPreset.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LiquidGlassButton(
                    text = "Pick Photo",
                    icon = Icons.Rounded.PhotoLibrary,
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Depth Editor",
                    icon = Icons.Rounded.Wallpaper,
                    primary = false,
                    onClick = onOpenDepthEditor,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassButton(
                text = "Use Android System Wallpaper",
                primary = settings.wallpaperPreset == WallpaperPreset.SYSTEM_WALLPAPER,
                onClick = { viewModel.updateSettings { it.copy(wallpaperPreset = WallpaperPreset.SYSTEM_WALLPAPER) } },
                modifier = Modifier.fillMaxWidth()
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Android 13+ restricts direct reading of the OS wallpaper; NOIR uses its Glass backdrop fallback or choose Pick Photo above.",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                LiquidGlassButton(
                    text = cat,
                    primary = selectedCat == cat,
                    onClick = { selectedCat = cat }
                )
            }
        }

        val filtered = remember(selectedCat) {
            if (selectedCat == "All") gallery else gallery.filter { it.category == selectedCat }
        }
        filtered.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { item ->
                    LiquidGlassCard(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.updateSettings { it.copy(wallpaperPreset = item.preset) }
                            viewModel.updateStudioConfig { it.copy(depthEffect = it.depthEffect.copy(colorGrading = item.grading)) }
                            viewModel.showBanner("Applied ${item.title}")
                        }
                    ) {
                        Image(
                            painter = painterResource(id = item.drawableRes),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(item.title, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary, maxLines = 1)
                        Text(item.category, style = MaterialTheme.typography.labelSmall, color = palette.mintHighlight)
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

// Screen 17: NOIR Depth Effect Editor
@Composable
fun DepthEffectEditorScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val cfg = studio.depthEffect

    StudioScaffold(
        title = "NOIR Depth Effect Editor",
        subtitle = "Foreground/background separation, blur & grading",
        onBack = onBack,
        onReset = { viewModel.updateStudioConfig { it.copy(depthEffect = DepthEffectConfig()) } }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, palette.glassBorderHighlight, RoundedCornerShape(24.dp))
        ) {
            NoirWallpaperBackground(blurBackdrop = false)
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.glassSurface.copy(alpha = 0.55f))
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("12:45", style = MaterialTheme.typography.displayMedium, color = palette.textPrimary)
                Text("Layered Depth Plane (${cfg.colorGrading.label})", style = MaterialTheme.typography.labelSmall, color = palette.accentGlow)
            }
        }

        LiquidGlassPanel(title = "Depth & Optics") {
            StudioSwitchRow("Enable Wallpaper Depth Layers", cfg.enabled) { v ->
                viewModel.updateStudioConfig { it.copy(depthEffect = it.depthEffect.copy(enabled = v)) }
            }
            StudioSwitchRow("Parallax Tilt Response", cfg.parallaxEnabled) { v ->
                viewModel.updateStudioConfig { it.copy(depthEffect = it.depthEffect.copy(parallaxEnabled = v)) }
            }
            LiquidGlassSlider(
                label = "Depth Separation",
                value = cfg.depthIntensity,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(depthEffect = it.depthEffect.copy(depthIntensity = v)) } },
                valueRange = 0f..1f,
                valueText = "${(cfg.depthIntensity * 100).toInt()}%"
            )
            LiquidGlassSlider(
                label = "Background Blur",
                value = cfg.backgroundBlur,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(depthEffect = it.depthEffect.copy(backgroundBlur = v)) } },
                valueRange = 0f..1f,
                valueText = "${(cfg.backgroundBlur * 100).toInt()}%"
            )
            LiquidGlassSlider(
                label = "Ambient Lighting Glow",
                value = cfg.lightingGlowStrength,
                onValueChange = { v -> viewModel.updateStudioConfig { it.copy(depthEffect = it.depthEffect.copy(lightingGlowStrength = v)) } },
                valueRange = 0f..1f,
                valueText = "${(cfg.lightingGlowStrength * 100).toInt()}%"
            )
        }

        LiquidGlassPanel(title = "Color Grading Presets") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ColorGradingPreset.entries.forEach { preset ->
                    LiquidGlassButton(
                        text = preset.label,
                        primary = cfg.colorGrading == preset,
                        onClick = { viewModel.updateStudioConfig { it.copy(depthEffect = it.depthEffect.copy(colorGrading = preset)) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// Screen 26: NOIR Theme Gallery & Customization Profiles
@Composable
fun ThemeGalleryScreen(
    viewModel: NoirLauncherViewModel,
    onOpenColorLab: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val themes by viewModel.themes.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()

    var showCreateThemeDialog by remember { mutableStateOf(false) }
    var newThemeName by remember { mutableStateOf("") }
    var renameTargetId by remember { mutableStateOf<String?>(null) }
    var renameText by remember { mutableStateOf("") }

    StudioScaffold(
        title = "NOIR Theme Engine",
        subtitle = "Themes, custom theme manager & smart profiles",
        onBack = onBack,
        onReset = { viewModel.resetAllCustomization() }
    ) {
        LiquidGlassPanel(
            title = "Customization Profiles",
            subtitle = "Switch complete launcher personality in one tap"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                profiles.forEach { profile ->
                    val active = studio.activeProfileId == profile.id
                    LiquidGlassButton(
                        text = "${profile.name} — ${profile.kind.subtitle}",
                        primary = active,
                        onClick = { viewModel.applyProfile(profile) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        LiquidGlassPanel(
            title = "Theme Gallery",
            subtitle = "Apply presets or save your own theme"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LiquidGlassButton(
                    text = "Save Current",
                    icon = Icons.Rounded.Add,
                    onClick = { showCreateThemeDialog = true },
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Color Lab",
                    primary = false,
                    onClick = onOpenColorLab,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                themes.forEach { theme ->
                    val active = studio.activeThemeId == theme.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (active) palette.accent.copy(alpha = 0.22f) else palette.glassSurface.copy(alpha = 0.65f))
                            .border(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) palette.accentGlow else palette.glassBorderHighlight,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { viewModel.applyTheme(theme) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(theme.accentHex))
                                .border(1.dp, Color(theme.highlightHex), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(theme.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(
                                text = "${if (theme.darkMode) "Dark" else "Light"} • ${theme.iconStyle.label} • ${theme.dockStyle.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                        IconButton(onClick = { viewModel.duplicateTheme(theme) }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate", tint = palette.mintHighlight, modifier = Modifier.size(18.dp))
                        }
                        if (!theme.isBuiltIn) {
                            IconButton(onClick = {
                                renameTargetId = theme.id
                                renameText = theme.name
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Rename", tint = palette.mintHighlight, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { viewModel.deleteCustomTheme(theme.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateThemeDialog) {
        LiquidGlassDialog(
            onDismissRequest = { showCreateThemeDialog = false },
            title = "Save Custom Theme"
        ) {
            OutlinedTextField(
                value = newThemeName,
                onValueChange = { newThemeName = it },
                label = { Text("Theme Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            LiquidGlassButton(
                text = "Save Theme",
                onClick = {
                    viewModel.saveCustomTheme(newThemeName)
                    newThemeName = ""
                    showCreateThemeDialog = false
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    renameTargetId?.let { targetId ->
        LiquidGlassDialog(
            onDismissRequest = { renameTargetId = null },
            title = "Rename Custom Theme"
        ) {
            OutlinedTextField(
                value = renameText,
                onValueChange = { renameText = it },
                label = { Text("New Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            LiquidGlassButton(
                text = "Rename",
                onClick = {
                    viewModel.renameCustomTheme(targetId, renameText)
                    renameTargetId = null
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
