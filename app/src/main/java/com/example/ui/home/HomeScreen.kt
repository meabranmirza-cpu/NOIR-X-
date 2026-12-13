package com.example.ui.home

import android.Manifest
import android.app.Activity
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.model.GestureAction
import com.example.core.model.HomeItem
import com.example.core.model.NoirWidgetKind
import com.example.core.model.SwipeDownAction
import com.example.designsystem.LiquidGlassAppFolder
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassCard
import com.example.designsystem.LiquidGlassDock
import com.example.designsystem.LiquidGlassFloatingAction
import com.example.designsystem.LiquidGlassSearchBar
import com.example.designsystem.LiquidGlassWidget
import com.example.launcher.AvailableAndroidWidget
import com.example.launcher.NoirLauncherViewModel
import com.example.launcher.WeatherUiState
import com.example.live.BatteryLiveState
import com.example.live.MediaLiveState
import com.example.ui.components.NoirAppItemTile
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.drawer.AppDrawerOverlay
import com.example.ui.live.NoirDynamicIslandBar
import com.example.ui.live.NoirMusicIslandCard
import com.example.ui.live.NoirStatusBarCompanion
import com.example.ui.live.NoirSuperIslandStack
import com.example.ui.studios.NoirStylizedClock
import com.example.ui.theme.LocalAdaptiveRenderConfig
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: NoirLauncherViewModel,
    drawerOpen: Boolean,
    onSetDrawerOpen: (Boolean) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenCircleSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSmartHub: () -> Unit = {},
    onOpenHomeEditor: () -> Unit = {},
    onOpenMusicEditor: () -> Unit = {},
    onOpenStatusBarEditor: () -> Unit = {},
    onOpenChargingSpace: () -> Unit = {},
    onOpenStandby: () -> Unit = {},
    onOpenAmbient: () -> Unit = {},
    onOpenFocusSpace: () -> Unit = {},
    onOpenWidgetStudio: () -> Unit = {}
) {
    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    val studio = LocalNoirStudioConfig.current
    val adaptive = LocalAdaptiveRenderConfig.current
    val scope = rememberCoroutineScope()

    val pages by viewModel.homePages.collectAsStateWithLifecycle()
    val dockItems by viewModel.dockItems.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val capabilities by viewModel.deviceCapabilities.collectAsStateWithLifecycle()
    val activeNotifications by viewModel.activeNotifications.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val batteryState by viewModel.batteryState.collectAsStateWithLifecycle()
    val mediaState by viewModel.mediaState.collectAsStateWithLifecycle()
    val liveActivity by viewModel.liveActivityState.collectAsStateWithLifecycle()
    val controlState by viewModel.controlState.collectAsStateWithLifecycle()

    var editMode by remember { mutableStateOf(false) }
    var openedFolderId by remember { mutableStateOf<String?>(null) }
    var showWidgetPicker by remember { mutableStateOf(false) }
    var showWallpaperPicker by remember { mutableStateOf(false) }
    var pendingBindWidget by remember { mutableStateOf<Pair<Int, AvailableAndroidWidget>?>(null) }

    val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })

    BackHandler(enabled = editMode || drawerOpen || openedFolderId != null) {
        when {
            openedFolderId != null -> openedFolderId = null
            drawerOpen -> onSetDrawerOpen(false)
            editMode -> editMode = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) viewModel.refreshWeather()
        }
    )

    val widgetBindLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            val pending = pendingBindWidget
            pendingBindWidget = null
            if (result.resultCode == Activity.RESULT_OK && pending != null) {
                val (widgetId, info) = pending
                viewModel.addAndroidWidget(pagerState.currentPage, widgetId, info.packageName, info.label)
            } else if (pending != null) {
                viewModel.widgetHostManager.deleteWidgetId(pending.first)
            }
        }
    )

    LaunchedEffect(settings.showWeatherWidget) {
        if (settings.showWeatherWidget && weatherState is WeatherUiState.Idle) {
            viewModel.refreshWeather()
        }
    }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(2500)
            viewModel.clearBanner()
        }
    }

    var currentTimeMs by remember { mutableStateOf(System.currentTimeMillis()) }
    val needSecondsTicker = studio.clockStudio.showSeconds ||
        studio.statusBar.clockFormat == com.example.core.model.StatusBarClockFormat.WITH_SECONDS
    LaunchedEffect(needSecondsTicker) {
        while (true) {
            currentTimeMs = System.currentTimeMillis()
            delay(if (needSecondsTicker) 1_000L else 15_000L)
        }
    }

    fun dispatchGesture(action: GestureAction) {
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.APP_DRAWER -> onSetDrawerOpen(true)
            GestureAction.SEARCH -> onOpenSearch()
            GestureAction.NOTIFICATION_CENTER -> onOpenNotifications()
            GestureAction.CONTROL_CENTER -> onOpenControlCenter()
            GestureAction.SMART_HUB -> onOpenSmartHub()
            GestureAction.ASSISTANT -> onOpenAssistant()
            GestureAction.CIRCLE_SEARCH -> onOpenCircleSearch()
            GestureAction.AMBIENT_DISPLAY -> onOpenAmbient()
            GestureAction.STANDBY_MODE -> onOpenStandby()
            GestureAction.FOCUS_SPACE -> {
                viewModel.updateStudioConfig {
                    it.copy(focusSpace = it.focusSpace.copy(enabled = !it.focusSpace.enabled))
                }
            }
            GestureAction.HOME_EDITOR -> editMode = true
        }
    }

    var dragAccumulator by remember { mutableFloatStateOf(0f) }
    val swipeThreshold = (115f / studio.gestures.sensitivity.coerceIn(0.5f, 1.8f))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(drawerOpen, editMode, studio.gestures, settings.swipeDownAction) {
                detectTapGestures(
                    onDoubleTap = {
                        if (!drawerOpen && !editMode && studio.gestures.enabled) {
                            dispatchGesture(studio.gestures.doubleTapAction)
                        }
                    },
                    onLongPress = {
                        if (!drawerOpen && !editMode && studio.gestures.enabled) {
                            dispatchGesture(studio.gestures.longPressAction)
                        }
                    }
                )
            }
            .pointerInput(drawerOpen, editMode, studio.gestures, settings.swipeDownAction) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccumulator = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccumulator += dragAmount
                    },
                    onDragEnd = {
                        if (!drawerOpen && !editMode) {
                            if (dragAccumulator < -swipeThreshold) {
                                if (studio.gestures.enabled) {
                                    dispatchGesture(studio.gestures.swipeUpAction)
                                } else {
                                    onSetDrawerOpen(true)
                                }
                            } else if (dragAccumulator > swipeThreshold) {
                                if (studio.gestures.enabled) {
                                    dispatchGesture(studio.gestures.swipeDownAction)
                                } else {
                                    when (settings.swipeDownAction) {
                                        SwipeDownAction.NOTIFICATION_CENTER -> onOpenNotifications()
                                        SwipeDownAction.CONTROL_CENTER -> onOpenControlCenter()
                                        SwipeDownAction.SEARCH -> onOpenSearch()
                                    }
                                }
                            }
                        }
                        dragAccumulator = 0f
                    }
                )
            }
    ) {
        NoirWallpaperBackground(blurBackdrop = editMode)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Priority Feature 4: In-App NOIR Status Bar Companion
            NoirStatusBarCompanion(
                timeMs = currentTimeMs,
                battery = batteryState,
                control = controlState,
                notificationCount = activeNotifications.size,
                onClick = onOpenStatusBarEditor
            )

            // Top Utility Bar (Notifications, Control Center, Smart Hub, Studio/Edit)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier
                            .testTag("home_notifications_button")
                            .clip(CircleShape)
                            .background(palette.glassSurface.copy(alpha = 0.55f))
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = stringResource(R.string.notifications_title),
                                tint = palette.mintHighlight
                            )
                            if (activeNotifications.isNotEmpty() && !studio.focusSpace.hideNotificationBadges) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(palette.accentGlow)
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onOpenControlCenter,
                        modifier = Modifier
                            .testTag("home_control_center_button")
                            .clip(CircleShape)
                            .background(palette.glassSurface.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.control_title),
                            tint = palette.mintHighlight
                        )
                    }
                    IconButton(
                        onClick = onOpenSmartHub,
                        modifier = Modifier
                            .testTag("home_smart_hub_button")
                            .clip(CircleShape)
                            .background(palette.glassSurface.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Hub,
                            contentDescription = "NOIR Smart Hub",
                            tint = palette.mintHighlight
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (studio.focusSpace.enabled) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.accent.copy(alpha = 0.25f))
                                .border(1.dp, palette.accentGlow.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .clickable { onOpenFocusSpace() }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.DoNotDisturbOn, contentDescription = "Focus Space", tint = palette.accentGlow, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = studio.focusSpace.activeProfileName,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentGlow
                            )
                        }
                    }

                    if (editMode) {
                        LiquidGlassButton(
                            text = stringResource(R.string.home_exit_edit),
                            icon = Icons.Rounded.Check,
                            onClick = { editMode = false },
                            testTagName = "exit_edit_button"
                        )
                    } else {
                        IconButton(
                            onClick = { editMode = true },
                            modifier = Modifier
                                .testTag("home_edit_button")
                                .clip(CircleShape)
                                .background(palette.glassSurface.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = stringResource(R.string.home_edit_mode),
                                tint = palette.mintHighlight
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .testTag("home_settings_button")
                                .clip(CircleShape)
                                .background(palette.glassSurface.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.action_settings),
                                tint = palette.mintHighlight
                            )
                        }
                    }
                }
            }

            // Priority Feature 1: NOIR Dynamic Island Pill / Capsule
            NoirDynamicIslandBar(
                battery = batteryState,
                media = mediaState,
                liveActivity = liveActivity,
                control = controlState,
                notifications = activeNotifications,
                onTogglePlayPause = { viewModel.mediaController.togglePlayPause() },
                onSkipNext = { viewModel.mediaController.skipNext() },
                onSkipPrev = { viewModel.mediaController.skipPrevious() },
                onToggleTimer = { viewModel.clockTimerEngine.toggleTimer() },
                onResetTimer = { viewModel.clockTimerEngine.resetTimer() },
                onToggleStopwatch = { viewModel.clockTimerEngine.toggleStopwatch() },
                onOpenNotifications = onOpenNotifications,
                onOpenChargingSpace = onOpenChargingSpace,
                onOpenMusicEditor = onOpenMusicEditor,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )

            // Stylized Clock + Date + Optional Weather Header
            ClockAndWeatherHeader(
                timeMs = currentTimeMs,
                showWeather = settings.showWeatherWidget,
                weatherState = weatherState,
                onRefreshWeather = { viewModel.refreshWeather() },
                onRequestWeatherLocation = {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            // Glass Search Bar
            LiquidGlassSearchBar(
                query = "",
                onQueryChange = {},
                hint = stringResource(R.string.home_search_hint),
                readOnly = true,
                onBarClick = onOpenSearch,
                onAssistantClick = onOpenAssistant,
                onCircleSearchClick = onOpenCircleSearch,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Edit Mode Toolbar
            AnimatedVisibility(visible = editMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassButton(
                        text = stringResource(R.string.home_add_widget),
                        icon = Icons.Rounded.Widgets,
                        onClick = { showWidgetPicker = true },
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = stringResource(R.string.home_new_folder),
                        icon = Icons.Rounded.CreateNewFolder,
                        primary = false,
                        onClick = {
                            val defaults = installedApps.take(2).map { it.packageName }
                            viewModel.createFolder(pagerState.currentPage, "Glass Folder", defaults)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { showWallpaperPicker = true },
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.glassSurface.copy(alpha = 0.72f))
                    ) {
                        Icon(Icons.Rounded.Wallpaper, contentDescription = stringResource(R.string.home_wallpaper), tint = palette.mintHighlight)
                    }
                    IconButton(
                        onClick = onOpenHomeEditor,
                        modifier = Modifier
                            .testTag("home_open_studio_editor")
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.glassSurface.copy(alpha = 0.72f))
                    ) {
                        Icon(Icons.Rounded.DashboardCustomize, contentDescription = "Home Editor Studio", tint = palette.accentGlow)
                    }
                }
            }

            // Multi-Page Home Grid
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val page = pages.getOrNull(pageIndex)
                if (page != null) {
                    val visibleItems = remember(page.items, studio.focusSpace, editMode) {
                        if (!editMode && studio.focusSpace.enabled && studio.focusSpace.allowedPackages.isNotEmpty()) {
                            page.items.filter { item ->
                                item !is HomeItem.AppShortcut || item.packageName in studio.focusSpace.allowedPackages
                            }
                        } else {
                            page.items
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(settings.gridColumns),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Priority Feature 3: NOIR Super Island Stack on Primary Page
                        if (pageIndex == 0 && studio.superIsland.enabled && !editMode) {
                            item(key = "super_island_header", span = { GridItemSpan(maxLineSpan) }) {
                                NoirSuperIslandStack(
                                    battery = batteryState,
                                    media = mediaState,
                                    liveActivity = liveActivity,
                                    control = controlState,
                                    notifications = activeNotifications,
                                    onOpenMusicEditor = onOpenMusicEditor,
                                    onOpenChargingSpace = onOpenChargingSpace,
                                    onOpenNotifications = onOpenNotifications,
                                    onOpenSmartHub = onOpenSmartHub,
                                    onToggleTimer = { viewModel.clockTimerEngine.toggleTimer() }
                                )
                            }
                        }

                        itemsIndexed(
                            items = visibleItems,
                            key = { _, item -> item.id },
                            span = { _, item ->
                                GridItemSpan(item.spanX.coerceIn(1, settings.gridColumns))
                            }
                        ) { idx, item ->
                            when (item) {
                                is HomeItem.AppShortcut -> {
                                    Box {
                                        val appInfo = installedApps.firstOrNull { it.packageName == item.packageName }
                                            ?: com.example.core.model.AppInfo(item.packageName, item.activityName, item.label)
                                        NoirAppItemTile(
                                            app = appInfo,
                                            viewModel = viewModel,
                                            onClick = {
                                                if (!editMode) viewModel.launchApp(item.packageName, item.activityName)
                                            },
                                            onLongPress = { editMode = true },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        if (editMode) {
                                            EditItemBadgeRow(
                                                canMoveLeft = idx > 0,
                                                canMoveRight = idx < page.items.lastIndex,
                                                onMoveLeft = { viewModel.moveItemInPage(pageIndex, idx, idx - 1) },
                                                onMoveRight = { viewModel.moveItemInPage(pageIndex, idx, idx + 1) },
                                                onRemove = { viewModel.removeItemFromHome(pageIndex, item.id) },
                                                modifier = Modifier.align(Alignment.TopEnd)
                                            )
                                        }
                                    }
                                }

                                is HomeItem.Folder -> {
                                    Box {
                                        FolderTileLoader(
                                            folder = item,
                                            viewModel = viewModel,
                                            onClick = { openedFolderId = item.id },
                                            onLongPress = { editMode = true }
                                        )
                                        if (editMode) {
                                            EditItemBadgeRow(
                                                canMoveLeft = idx > 0,
                                                canMoveRight = idx < page.items.lastIndex,
                                                onMoveLeft = { viewModel.moveItemInPage(pageIndex, idx, idx - 1) },
                                                onMoveRight = { viewModel.moveItemInPage(pageIndex, idx, idx + 1) },
                                                onRemove = { viewModel.removeItemFromHome(pageIndex, item.id) },
                                                modifier = Modifier.align(Alignment.TopEnd)
                                            )
                                        }
                                    }
                                }

                                is HomeItem.NoirWidget -> {
                                    Box {
                                        NoirGlassWidgetCard(
                                            widget = item,
                                            timeMs = currentTimeMs,
                                            weatherState = weatherState,
                                            batteryState = batteryState,
                                            mediaState = mediaState,
                                            adaptiveLabel = adaptive.effectiveProfile.name,
                                            ramText = "${capabilities.availableRamMb}MB / ${capabilities.totalRamMb}MB",
                                            thermalText = capabilities.thermalStatusLabel,
                                            onTogglePlayPause = { viewModel.mediaController.togglePlayPause() },
                                            onSkipNext = { viewModel.mediaController.skipNext() },
                                            onSkipPrev = { viewModel.mediaController.skipPrevious() },
                                            onSeekTo = { pos -> viewModel.mediaController.seekTo(pos) },
                                            onLongPress = { editMode = true },
                                            onClick = {
                                                when (item.kind) {
                                                    NoirWidgetKind.WEATHER -> viewModel.refreshWeather()
                                                    NoirWidgetKind.BATTERY -> onOpenChargingSpace()
                                                    NoirWidgetKind.MUSIC -> onOpenMusicEditor()
                                                    NoirWidgetKind.QUICK_NOTE -> onOpenWidgetStudio()
                                                    NoirWidgetKind.SHORTCUTS -> onOpenSmartHub()
                                                    else -> Unit
                                                }
                                            },
                                            onOpenSmartHub = onOpenSmartHub,
                                            onOpenStandby = onOpenStandby,
                                            onOpenFocus = onOpenFocusSpace,
                                            onOpenSettings = onOpenSettings
                                        )
                                        if (editMode) {
                                            WidgetEditControls(
                                                spanY = item.spanY,
                                                onToggleHeight = {
                                                    val next = if (item.spanY >= 2) 1 else 2
                                                    viewModel.resizeWidget(pageIndex, item.id, next)
                                                },
                                                onRemove = { viewModel.removeItemFromHome(pageIndex, item.id) },
                                                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                            )
                                        }
                                    }
                                }

                                is HomeItem.AndroidWidget -> {
                                    Box {
                                        AndroidWidgetHostCard(
                                            item = item,
                                            viewModel = viewModel,
                                            onLongPress = { editMode = true }
                                        )
                                        if (editMode) {
                                            WidgetEditControls(
                                                spanY = item.spanY,
                                                onToggleHeight = {
                                                    val next = (item.spanY % 3) + 1
                                                    viewModel.resizeWidget(pageIndex, item.id, next)
                                                },
                                                onRemove = { viewModel.removeItemFromHome(pageIndex, item.id) },
                                                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (editMode) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LiquidGlassButton(
                                        text = stringResource(R.string.home_add_page),
                                        primary = false,
                                        onClick = {
                                            viewModel.addHomePage()
                                            scope.launch { pagerState.animateScrollToPage(pages.size) }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (pages.size > 1) {
                                        LiquidGlassButton(
                                            text = stringResource(R.string.home_remove_page),
                                            primary = false,
                                            onClick = { viewModel.removeHomePage(pageIndex) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Page Dots + App Drawer Trigger Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(pages.size) { index ->
                        val active = index == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 20.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) palette.mintHighlight else palette.glassBorderHighlight
                                )
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSetDrawerOpen(true) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("open_drawer_pill"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = stringResource(R.string.drawer_title),
                        tint = palette.mintHighlight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.home_swipe_up_apps),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }

            // Favorite App Dock (Styled by Liquid Dock Studio)
            LiquidGlassDock {
                dockItems.take(settings.dockSlotCount).forEach { dockItem ->
                    val app = installedApps.firstOrNull { it.packageName == dockItem.packageName }
                        ?: com.example.core.model.AppInfo(dockItem.packageName, dockItem.activityName, dockItem.label)
                    NoirAppItemTile(
                        app = app,
                        viewModel = viewModel,
                        onClick = { viewModel.launchApp(dockItem.packageName, dockItem.activityName) },
                        onLongPress = { editMode = true },
                        iconSizeDp = (settings.iconSizeDp - 4f).dp,
                        showLabel = false
                    )
                }
                if (dockItems.isEmpty()) {
                    Text(
                        text = stringResource(R.string.home_swipe_up_apps),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary,
                        modifier = Modifier.clickable { onSetDrawerOpen(true) }.padding(12.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Floating NOIR Assistant entry point
        if (!drawerOpen && !editMode) {
            LiquidGlassFloatingAction(
                icon = Icons.Rounded.AutoAwesome,
                contentDescription = stringResource(R.string.assistant_title),
                onClick = onOpenAssistant,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 104.dp)
                    .testTag("floating_assistant_fab")
            )
        }

        // Transient feedback banner
        statusBanner?.let { msg ->
            LiquidGlassCard(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp, start = 24.dp, end = 24.dp)
            ) {
                Text(msg, style = MaterialTheme.typography.bodySmall, color = palette.mintHighlight)
            }
        }

        // App Drawer Overlay
        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInVertically { it / 3 } + fadeIn(),
            exit = slideOutVertically { it / 3 } + fadeOut()
        ) {
            val allFolders = pages.flatMap { it.items.filterIsInstance<HomeItem.Folder>() }
            AppDrawerOverlay(
                installedApps = installedApps,
                dockPackageNames = dockItems.map { it.packageName }.toSet(),
                folders = allFolders,
                currentHomePage = pagerState.currentPage,
                viewModel = viewModel,
                onClose = { onSetDrawerOpen(false) },
                onOpenAssistant = {
                    onSetDrawerOpen(false)
                    onOpenAssistant()
                },
                onOpenCircleSearch = {
                    onSetDrawerOpen(false)
                    onOpenCircleSearch()
                }
            )
        }
    }

    // Folder Dialog
    openedFolderId?.let { fId ->
        val pageIdx = pagerState.currentPage
        val folder = pages.getOrNull(pageIdx)?.items?.filterIsInstance<HomeItem.Folder>()?.firstOrNull { it.id == fId }
        if (folder != null) {
            FolderOverlayDialog(
                folder = folder,
                allApps = installedApps,
                viewModel = viewModel,
                onDismiss = { openedFolderId = null },
                onRename = { newName ->
                    viewModel.updateFolder(pageIdx, fId) { it.copy(name = newName) }
                },
                onChangeTint = { hex ->
                    viewModel.updateFolder(pageIdx, fId) { it.copy(accentTintHex = hex) }
                },
                onAddApp = { pkg ->
                    viewModel.updateFolder(pageIdx, fId) { it.copy(packageNames = (it.packageNames + pkg).distinct()) }
                },
                onRemoveApp = { pkg ->
                    viewModel.updateFolder(pageIdx, fId) { it.copy(packageNames = it.packageNames.filterNot { p -> p == pkg }) }
                },
                onDeleteFolder = { viewModel.removeItemFromHome(pageIdx, fId) },
                onLaunchApp = { app -> viewModel.launchApp(app.packageName, app.activityName) }
            )
        }
    }

    if (showWidgetPicker) {
        val androidWidgets = remember { viewModel.widgetHostManager.getInstalledWidgets() }
        WidgetPickerDialog(
            installedWidgets = androidWidgets,
            onDismiss = { showWidgetPicker = false },
            onPickNoirWidget = { kind -> viewModel.addNoirWidget(pagerState.currentPage, kind) },
            onPickAndroidWidget = { widget ->
                val id = viewModel.widgetHostManager.allocateWidgetId()
                if (id != null) {
                    if (viewModel.widgetHostManager.tryBindWidget(id, widget.providerInfo)) {
                        viewModel.addAndroidWidget(pagerState.currentPage, id, widget.packageName, widget.label)
                    } else {
                        pendingBindWidget = id to widget
                        widgetBindLauncher.launch(
                            viewModel.widgetHostManager.createBindIntent(id, widget.providerInfo)
                        )
                    }
                }
            }
        )
    }

    if (showWallpaperPicker) {
        WallpaperPickerDialog(
            currentPreset = settings.wallpaperPreset,
            onSelectPreset = { preset ->
                viewModel.updateSettings { it.copy(wallpaperPreset = preset) }
            },
            onSelectCustomUri = { uri ->
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                }
                viewModel.updateSettings {
                    it.copy(
                        wallpaperPreset = com.example.core.model.WallpaperPreset.CUSTOM_URI,
                        customWallpaperUri = uri.toString()
                    )
                }
            },
            onDismiss = { showWallpaperPicker = false }
        )
    }
}

@Composable
private fun ClockAndWeatherHeader(
    timeMs: Long,
    showWeather: Boolean,
    weatherState: WeatherUiState,
    onRefreshWeather: () -> Unit,
    onRequestWeatherLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val dateText = remember(timeMs) { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date(timeMs)) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            NoirStylizedClock(
                timeMs = timeMs,
                config = studio.clockStudio
            )
            Text(
                text = dateText,
                style = MaterialTheme.typography.titleSmall,
                color = palette.mintHighlight
            )
        }

        if (showWeather) {
            LiquidGlassCard(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(18.dp),
                onClick = {
                    if (weatherState is WeatherUiState.NeedsLocationPermission) onRequestWeatherLocation()
                    else onRefreshWeather()
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = "Weather",
                        tint = palette.mintHighlight,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    val label = when (weatherState) {
                        is WeatherUiState.Available -> "${weatherState.info.temperatureC.toInt()}°C • ${weatherState.info.conditionLabel}"
                        is WeatherUiState.Loading -> "Updating…"
                        is WeatherUiState.Offline -> stringResource(R.string.home_weather_offline)
                        is WeatherUiState.NeedsLocationPermission -> stringResource(R.string.home_weather_enable)
                        is WeatherUiState.Error -> stringResource(R.string.home_weather_tap_refresh)
                        WeatherUiState.Idle -> stringResource(R.string.home_weather_tap_refresh)
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderTileLoader(
    folder: HomeItem.Folder,
    viewModel: NoirLauncherViewModel,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    var icons by remember(folder.packageNames) { mutableStateOf<List<ImageBitmap?>>(emptyList()) }
    LaunchedEffect(folder.packageNames) {
        icons = folder.packageNames.take(4).map { pkg -> viewModel.loadIcon(pkg) }
    }
    LiquidGlassAppFolder(
        name = folder.name,
        previewIcons = icons,
        accentTintHex = folder.accentTintHex,
        onClick = onClick,
        onLongPress = onLongPress
    )
}

@Composable
private fun NoirGlassWidgetCard(
    widget: HomeItem.NoirWidget,
    timeMs: Long,
    weatherState: WeatherUiState,
    batteryState: BatteryLiveState,
    mediaState: MediaLiveState,
    adaptiveLabel: String,
    ramText: String,
    thermalText: String,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrev: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onLongPress: () -> Unit,
    onClick: () -> Unit,
    onOpenSmartHub: () -> Unit,
    onOpenStandby: () -> Unit,
    onOpenFocus: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val studio = LocalNoirStudioConfig.current
    val wCfg = studio.widgetStudio

    if (widget.kind == NoirWidgetKind.MUSIC) {
        NoirMusicIslandCard(
            media = mediaState,
            onTogglePlayPause = onTogglePlayPause,
            onSkipNext = onSkipNext,
            onSkipPrev = onSkipPrev,
            onSeekTo = onSeekTo,
            onOpenMusicEditor = onClick,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }

    val minHeight = (widget.spanY * 92).dp
    val accent = Color(wCfg.accentHex)

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(minHeight),
        shape = RoundedCornerShape(wCfg.cornerRadiusDp.dp),
        elevation = wCfg.shadowDp.dp,
        alphaOverride = wCfg.bgOpacity,
        accentBorder = true,
        onClick = onClick,
        onLongPress = onLongPress
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = widget.kind.label,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
            Text(
                text = adaptiveLabel,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.20f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        when (widget.kind) {
            NoirWidgetKind.CLOCK -> {
                val full = remember(timeMs) { SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timeMs)) }
                val day = remember(timeMs) { SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date(timeMs)) }
                Text(
                    full,
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = (28f * wCfg.textScale).sp),
                    color = palette.textPrimary
                )
                Text(day, style = MaterialTheme.typography.bodySmall, color = accent)
            }
            NoirWidgetKind.WEATHER -> {
                val detail = when (weatherState) {
                    is WeatherUiState.Available -> "${weatherState.info.temperatureC}°C • ${weatherState.info.conditionLabel} (${weatherState.info.locationLabel})"
                    is WeatherUiState.Offline -> stringResource(R.string.home_weather_offline)
                    is WeatherUiState.NeedsLocationPermission -> stringResource(R.string.home_weather_enable)
                    is WeatherUiState.Loading -> "Fetching live weather…"
                    is WeatherUiState.Error -> weatherState.message
                    WeatherUiState.Idle -> stringResource(R.string.home_weather_tap_refresh)
                }
                Text(
                    detail,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14f * wCfg.textScale).sp),
                    color = palette.textPrimary
                )
            }
            NoirWidgetKind.SYSTEM_PULSE -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("RAM: $ramText", style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                    Text("Thermal: $thermalText", style = MaterialTheme.typography.labelSmall, color = accent)
                }
            }
            NoirWidgetKind.BATTERY -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "${batteryState.levelPercent}% • ${batteryState.plugTypeLabel}",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                    Text(
                        "${batteryState.temperatureC}°C",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
            }
            NoirWidgetKind.QUICK_NOTE -> {
                Text(
                    text = wCfg.quickNoteText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14f * wCfg.textScale).sp),
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            NoirWidgetKind.SHORTCUTS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WidgetChipButton("Smart Hub", onClick = onOpenSmartHub, modifier = Modifier.weight(1f))
                    WidgetChipButton("Standby", onClick = onOpenStandby, modifier = Modifier.weight(1f))
                    WidgetChipButton("Focus", onClick = onOpenFocus, modifier = Modifier.weight(1f))
                    WidgetChipButton("Studio", onClick = onOpenSettings, modifier = Modifier.weight(1f))
                }
            }
            NoirWidgetKind.MUSIC -> Unit
        }
    }
}

@Composable
private fun WidgetChipButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalNoirGlassPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.accent.copy(alpha = 0.22f))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary, maxLines = 1)
    }
}

@Composable
private fun AndroidWidgetHostCard(
    item: HomeItem.AndroidWidget,
    viewModel: NoirLauncherViewModel,
    onLongPress: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val hostView = remember(item.appWidgetId) {
        viewModel.widgetHostManager.createWidgetView(item.appWidgetId)
    }
    val heightDp = (item.spanY * 92).dp

    LiquidGlassWidget(
        title = item.label,
        onLongPress = onLongPress,
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
    ) {
        if (hostView != null) {
            AndroidView(
                factory = { hostView },
                update = { view ->
                    viewModel.widgetHostManager.updateWidgetSize(view, 320, item.spanY * 84)
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = stringResource(R.string.home_widget_unsupported),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }
    }
}

@Composable
private fun EditItemBadgeRow(
    canMoveLeft: Boolean,
    canMoveRight: Boolean,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.deepBackground.copy(alpha = 0.88f))
            .border(1.dp, palette.glassBorderHighlight, RoundedCornerShape(12.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (canMoveLeft) {
            IconButton(onClick = onMoveLeft, modifier = Modifier.size(26.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Move left", tint = palette.mintHighlight, modifier = Modifier.size(14.dp))
            }
        }
        if (canMoveRight) {
            IconButton(onClick = onMoveRight, modifier = Modifier.size(26.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Move right", tint = palette.mintHighlight, modifier = Modifier.size(14.dp))
            }
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(26.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun WidgetEditControls(
    spanY: Int,
    onToggleHeight: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirGlassPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.deepBackground.copy(alpha = 0.90f))
            .border(1.dp, palette.glassBorderHighlight, RoundedCornerShape(12.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggleHeight, modifier = Modifier.size(30.dp)) {
            Icon(Icons.Rounded.Height, contentDescription = "Resize widget ($spanY)", tint = palette.mintHighlight, modifier = Modifier.size(16.dp))
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(30.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "Remove widget", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
        }
    }
}

