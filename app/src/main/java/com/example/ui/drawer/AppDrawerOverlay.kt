package com.example.ui.drawer

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.compat.ApiCompat
import com.example.core.model.AppInfo
import com.example.core.model.DrawerSortMode
import com.example.core.model.HomeItem
import com.example.designsystem.LiquidGlassCard
import com.example.designsystem.LiquidGlassSearchBar
import com.example.launcher.NoirLauncherViewModel
import com.example.launcher.NoirSearchEngine
import com.example.ui.components.AppOptionsDialog
import com.example.ui.components.NoirAppItemTile
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette

@Composable
fun AppDrawerOverlay(
    installedApps: List<AppInfo>,
    dockPackageNames: Set<String>,
    folders: List<HomeItem.Folder>,
    currentHomePage: Int,
    viewModel: NoirLauncherViewModel,
    onClose: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenCircleSearch: () -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current

    var query by remember { mutableStateOf("") }
    var showHidden by remember { mutableStateOf(false) }
    var selectedAppForOptions by remember { mutableStateOf<AppInfo?>(null) }
    var appPendingFolderAssign by remember { mutableStateOf<AppInfo?>(null) }

    val visibleApps = remember(installedApps, query, settings.hiddenPackages, settings.drawerSortMode, showHidden) {
        val base = if (showHidden) installedApps else installedApps.filterNot { it.packageName in settings.hiddenPackages }
        val filtered = if (query.isBlank()) base else NoirSearchEngine.searchApps(query, base)
        if (query.isBlank() && settings.drawerSortMode == DrawerSortMode.RECENTLY_USED) {
            filtered.sortedWith(compareByDescending<AppInfo> { it.lastUsedTimeMs }.thenBy { it.label.lowercase() })
        } else {
            filtered
        }
    }

    val recentApps = remember(installedApps, settings.hiddenPackages, settings.showRecentAppsInDrawer) {
        if (!settings.showRecentAppsInDrawer) emptyList()
        else installedApps
            .filter { it.packageName !in settings.hiddenPackages && it.lastUsedTimeMs > 0L }
            .sortedByDescending { it.lastUsedTimeMs }
            .take(6)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NoirWallpaperBackground(blurBackdrop = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.deepBackground.copy(alpha = 0.52f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.drawer_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
                Row {
                    IconButton(onClick = {
                        val next = if (settings.drawerSortMode == DrawerSortMode.ALPHABETICAL) {
                            DrawerSortMode.RECENTLY_USED
                        } else {
                            DrawerSortMode.ALPHABETICAL
                        }
                        viewModel.updateSettings { it.copy(drawerSortMode = next) }
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.SortByAlpha,
                            contentDescription = stringResource(R.string.pref_drawer_sort),
                            tint = palette.mintHighlight
                        )
                    }
                    if (settings.hiddenPackages.isNotEmpty()) {
                        IconButton(onClick = { showHidden = !showHidden }) {
                            Icon(
                                imageVector = if (showHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = stringResource(R.string.drawer_show_hidden),
                                tint = palette.mintHighlight
                            )
                        }
                    }
                    IconButton(onClick = { viewModel.refreshApps() }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.drawer_refresh),
                            tint = palette.mintHighlight
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = palette.textPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LiquidGlassSearchBar(
                query = query,
                onQueryChange = { query = it },
                hint = stringResource(R.string.drawer_search_hint),
                onAssistantClick = onOpenAssistant,
                onCircleSearchClick = onOpenCircleSearch
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (visibleApps.isEmpty()) {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.drawer_empty_search, query),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(settings.drawerColumns),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (query.isBlank() && recentApps.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Column {
                                Text(
                                    text = stringResource(R.string.drawer_recent_apps),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.mintHighlight
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(recentApps, key = { "rec_${it.packageName}" }) { app ->
                                        NoirAppItemTile(
                                            app = app,
                                            viewModel = viewModel,
                                            onClick = {
                                                viewModel.launchApp(app.packageName, app.activityName)
                                                onClose()
                                            },
                                            onLongPress = { selectedAppForOptions = app },
                                            modifier = Modifier.width(72.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = stringResource(R.string.drawer_all_apps),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.mintHighlight
                                )
                            }
                        }
                    }

                    items(visibleApps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                        NoirAppItemTile(
                            app = app,
                            viewModel = viewModel,
                            onClick = {
                                viewModel.launchApp(app.packageName, app.activityName)
                                onClose()
                            },
                            onLongPress = { selectedAppForOptions = app },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    selectedAppForOptions?.let { app ->
        val shortcuts = remember(app.packageName) { viewModel.getAppShortcuts(app.packageName) }
        AppOptionsDialog(
            app = app,
            isHidden = app.packageName in settings.hiddenPackages,
            isPinnedInDock = app.packageName in dockPackageNames,
            shortcuts = shortcuts,
            onDismiss = { selectedAppForOptions = null },
            onLaunchShortcut = { sc ->
                viewModel.launchShortcut(sc)
                onClose()
            },
            onAddToHome = { viewModel.addAppToHome(currentHomePage, app) },
            onToggleDock = {
                if (app.packageName in dockPackageNames) viewModel.unpinFromDock(app.packageName)
                else viewModel.pinToDock(app)
            },
            onAddToFolder = { appPendingFolderAssign = app },
            onToggleHide = { viewModel.toggleHideApp(app.packageName) },
            onAppInfo = { ApiCompat.openAppInfo(context, app.packageName) },
            onUninstall = { ApiCompat.uninstallApp(context, app.packageName) }
        )
    }

    appPendingFolderAssign?.let { app ->
        com.example.designsystem.LiquidGlassDialog(
            onDismissRequest = { appPendingFolderAssign = null },
            title = stringResource(R.string.home_add_to_folder)
        ) {
            if (folders.isEmpty()) {
                Text(
                    text = "Create a new folder with ${app.label} on Home Screen?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                com.example.designsystem.LiquidGlassButton(
                    text = stringResource(R.string.home_new_folder),
                    onClick = {
                        viewModel.createFolder(currentHomePage, "Glass Folder", listOf(app.packageName))
                        appPendingFolderAssign = null
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                folders.forEach { fld ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .padding(vertical = 8.dp)
                    ) {
                        com.example.designsystem.LiquidGlassButton(
                            text = fld.name,
                            primary = false,
                            onClick = {
                                viewModel.updateFolder(currentHomePage, fld.id) {
                                    it.copy(packageNames = (it.packageNames + app.packageName).distinct())
                                }
                                appPendingFolderAssign = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
