package com.example.ui.home

import android.net.Uri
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.AccentPreset
import com.example.core.model.AppInfo
import com.example.core.model.HomeItem
import com.example.core.model.NoirWidgetKind
import com.example.core.model.WallpaperPreset
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassCard
import com.example.designsystem.LiquidGlassDialog
import com.example.launcher.AvailableAndroidWidget
import com.example.launcher.NoirLauncherViewModel
import com.example.ui.components.NoirAppItemTile
import com.example.ui.theme.LocalNoirGlassPalette

@Composable
fun FolderOverlayDialog(
    folder: HomeItem.Folder,
    allApps: List<AppInfo>,
    viewModel: NoirLauncherViewModel,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit,
    onChangeTint: (Long) -> Unit,
    onAddApp: (String) -> Unit,
    onRemoveApp: (String) -> Unit,
    onDeleteFolder: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    var editingName by remember { mutableStateOf(false) }
    var nameDraft by remember(folder.name) { mutableStateOf(folder.name) }
    var showAddApps by remember { mutableStateOf(false) }

    val folderApps = remember(folder.packageNames, allApps) {
        folder.packageNames.mapNotNull { pkg -> allApps.firstOrNull { it.packageName == pkg } }
    }

    LiquidGlassDialog(onDismissRequest = onDismiss, title = if (editingName) "" else folder.name) {
        if (editingName) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text(stringResource(R.string.folder_name_hint)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.mintHighlight,
                        unfocusedBorderColor = palette.glassBorderHighlight,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    onRename(nameDraft.trim().ifBlank { folder.name })
                    editingName = false
                }) {
                    Icon(Icons.Rounded.Check, contentDescription = "Save name", tint = palette.mintHighlight)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccentPreset.entries.forEach { preset ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(preset.hex))
                                .border(
                                    width = if (folder.accentTintHex == preset.hex) 2.dp else 0.dp,
                                    color = palette.textPrimary,
                                    shape = CircleShape
                                )
                                .clickable { onChangeTint(preset.hex) }
                        )
                    }
                }
                Row {
                    IconButton(onClick = { editingName = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_rename), tint = palette.mintHighlight)
                    }
                    IconButton(onClick = { showAddApps = !showAddApps }) {
                        Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.folder_add_apps), tint = palette.mintHighlight)
                    }
                    IconButton(onClick = { onDismiss(); onDeleteFolder() }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (showAddApps) {
            val candidates = remember(allApps, folder.packageNames) {
                allApps.filterNot { it.packageName in folder.packageNames }
            }
            Text(
                text = stringResource(R.string.folder_add_apps),
                style = MaterialTheme.typography.labelMedium,
                color = palette.mintHighlight
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                items(candidates, key = { it.packageName }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onAddApp(app.packageName)
                                showAddApps = false
                            }
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(app.label, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.mintHighlight)
                    }
                }
            }
        } else if (folderApps.isEmpty()) {
            Text(
                text = stringResource(R.string.folder_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                modifier = Modifier.padding(vertical = 18.dp)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.heightIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(folderApps, key = { it.packageName }) { app ->
                    Box {
                        NoirAppItemTile(
                            app = app,
                            viewModel = viewModel,
                            onClick = {
                                onDismiss()
                                onLaunchApp(app)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        IconButton(
                            onClick = { onRemoveApp(app.packageName) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(palette.deepBackground.copy(alpha = 0.85f))
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_remove),
                                tint = palette.textPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        LiquidGlassButton(
            text = stringResource(R.string.action_done),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun WidgetPickerDialog(
    installedWidgets: List<AvailableAndroidWidget>,
    onDismiss: () -> Unit,
    onPickNoirWidget: (NoirWidgetKind) -> Unit,
    onPickAndroidWidget: (AvailableAndroidWidget) -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.home_widget_pick_title)
    ) {
        Text(
            text = stringResource(R.string.home_widget_noir_section),
            style = MaterialTheme.typography.labelMedium,
            color = palette.mintHighlight
        )
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NoirWidgetKind.entries.forEach { kind ->
                LiquidGlassCard(
                    onClick = {
                        onDismiss()
                        onPickNoirWidget(kind)
                    }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, tint = palette.mintHighlight)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(kind.label, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.home_widget_android_section),
            style = MaterialTheme.typography.labelMedium,
            color = palette.mintHighlight
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.heightIn(max = 220.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(installedWidgets) { widget ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.glassSurface.copy(alpha = 0.6f))
                        .clickable {
                            onDismiss()
                            onPickAndroidWidget(widget)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = widget.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${widget.minWidthDp}×${widget.minHeightDp}dp • ${widget.packageName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.mintHighlight)
                }
            }
        }
    }
}

@Composable
fun WallpaperPickerDialog(
    currentPreset: WallpaperPreset,
    onSelectPreset: (WallpaperPreset) -> Unit,
    onSelectCustomUri: (Uri) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onSelectCustomUri(uri)
                onDismiss()
            }
        }
    )

    LiquidGlassDialog(onDismissRequest = onDismiss, title = stringResource(R.string.home_wallpaper)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val presets = listOf(
                WallpaperPreset.OBSIDIAN_EMERALD to R.drawable.img_wallpaper_obsidian_emerald,
                WallpaperPreset.AURORA_GLASS to R.drawable.img_wallpaper_aurora_glass,
                WallpaperPreset.MONOLITH_MINT to R.drawable.img_wallpaper_monolith_mint
            )
            items(presets) { (preset, drawableId) ->
                val selected = currentPreset == preset
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectPreset(preset) }
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) palette.mintHighlight else palette.glassBorderHighlight,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(6.dp)
                ) {
                    Image(
                        painter = painterResource(id = drawableId),
                        contentDescription = preset.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 88.dp, height = 140.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(preset.title, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            LiquidGlassButton(
                text = "System",
                primary = currentPreset == WallpaperPreset.SYSTEM_WALLPAPER,
                onClick = { onSelectPreset(WallpaperPreset.SYSTEM_WALLPAPER) },
                modifier = Modifier.weight(1f)
            )
            LiquidGlassButton(
                text = "Pick Photo",
                icon = Icons.Rounded.PhotoLibrary,
                primary = currentPreset == WallpaperPreset.CUSTOM_URI,
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
        if (currentPreset == WallpaperPreset.SYSTEM_WALLPAPER && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Android 13+ restricts reading the live OS wallpaper; Pick Photo lets you choose any image.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LiquidGlassButton(
            text = stringResource(R.string.action_done),
            primary = false,
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
