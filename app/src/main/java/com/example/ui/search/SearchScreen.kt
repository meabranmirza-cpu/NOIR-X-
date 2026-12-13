package com.example.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Public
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassCard
import com.example.designsystem.LiquidGlassSearchBar
import com.example.designsystem.LiquidGlassToolbar
import com.example.launcher.NoirLauncherViewModel
import com.example.launcher.NoirSearchEngine
import com.example.ui.components.NoirAppItemTile
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit,
    onOpenAssistant: (String?) -> Unit,
    onOpenCircleSearch: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current

    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }

    val matchedApps = remember(query, installedApps, settings.hiddenPackages) {
        NoirSearchEngine.searchApps(query, installedApps, settings.hiddenPackages)
    }

    val suggestions = remember(query, installedApps, recentSearches, settings.hiddenPackages) {
        NoirSearchEngine.buildSuggestions(query, installedApps, recentSearches, settings.hiddenPackages)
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
                title = stringResource(R.string.search_title),
                subtitle = if (isOnline) stringResource(R.string.status_online) else stringResource(R.string.status_offline),
                onBack = onBack
            )

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                LiquidGlassSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    hint = stringResource(R.string.search_hint),
                    onAssistantClick = { onOpenAssistant(query.takeIf { it.isNotBlank() }) },
                    onCircleSearchClick = onOpenCircleSearch,
                    onSearchSubmit = {
                        val trimmed = query.trim()
                        if (trimmed.isNotEmpty()) {
                            viewModel.addSearchQueryHistory(trimmed)
                            val first = matchedApps.firstOrNull()
                            if (first != null) {
                                viewModel.launchApp(first.packageName, first.activityName)
                            } else if (!settings.offlineSearchOnly && isOnline) {
                                NoirSearchEngine.openWebSearch(context, trimmed)
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (query.isBlank() && recentSearches.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.search_recent),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.mintHighlight
                        )
                        IconButton(onClick = { viewModel.clearSearchHistory() }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = stringResource(R.string.action_clear),
                                tint = palette.textSecondary
                            )
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentSearches.forEach { term ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.glassSurface.copy(alpha = 0.72f))
                                    .clickable { query = term }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.History, contentDescription = null, tint = palette.mintHighlight)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(term, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                if (suggestions.isNotEmpty() && query.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.search_suggestions),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.mintHighlight
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        suggestions.forEach { s ->
                            Text(
                                text = s,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.accent.copy(alpha = 0.24f))
                                    .clickable { query = s }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (query.isNotBlank() && !settings.offlineSearchOnly) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (isOnline) {
                            LiquidGlassButton(
                                text = stringResource(R.string.search_web_action, query),
                                icon = Icons.Rounded.Public,
                                primary = false,
                                onClick = {
                                    viewModel.addSearchQueryHistory(query)
                                    NoirSearchEngine.openWebSearch(context, query)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        LiquidGlassButton(
                            text = "Ask NOIR",
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = {
                                viewModel.addSearchQueryHistory(query)
                                onOpenAssistant(query)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = stringResource(R.string.search_apps_section),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.mintHighlight
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (matchedApps.isEmpty()) {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.search_no_results),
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
                        items(matchedApps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                            NoirAppItemTile(
                                app = app,
                                viewModel = viewModel,
                                onClick = {
                                    if (query.isNotBlank()) viewModel.addSearchQueryHistory(query)
                                    viewModel.launchApp(app.packageName, app.activityName)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
