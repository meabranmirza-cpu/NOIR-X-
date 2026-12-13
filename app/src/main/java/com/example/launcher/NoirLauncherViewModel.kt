package com.example.launcher

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.controlcenter.ControlCenterController
import com.example.controlcenter.ControlCenterState
import com.example.core.compat.ApiCompat
import com.example.core.model.AdaptiveRenderConfig
import com.example.core.model.AppInfo
import com.example.core.model.AppShortcutEntry
import com.example.core.model.ControlTileType
import com.example.core.model.DeviceCapabilitiesSnapshot
import com.example.core.model.DockItem
import com.example.core.model.HomeItem
import com.example.core.model.HomePage
import com.example.core.model.LauncherSettings
import com.example.core.model.NoirCustomProfile
import com.example.core.model.NoirCustomTheme
import com.example.core.model.NoirProfileKind
import com.example.core.model.NoirStudioConfig
import com.example.core.model.NoirWidgetKind
import com.example.core.model.NotificationItem
import com.example.core.model.ThemeMode
import com.example.live.BatteryLiveState
import com.example.live.LiveActivityState
import com.example.live.MediaLiveState
import com.example.live.NoirBatteryController
import com.example.live.NoirClockTimerEngine
import com.example.live.NoirMediaSessionController
import com.example.notifications.NotificationBridge
import com.example.performance.NoirAdaptiveEngine
import com.example.storage.NoirDataStore
import com.example.storage.NoirDatabase
import com.example.storage.NoirStudioDefaults
import com.example.storage.NotificationHistoryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import java.util.UUID

private const val TAG = "NoirLauncherVM"

class NoirLauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext ?: application
    val dataStore by lazy { NoirDataStore(appContext) }
    val database by lazy { NoirDatabase.getInstance(appContext) }
    val adaptiveEngine = NoirAdaptiveEngine(appContext)
    val appsRepository = InstalledAppsRepository(appContext)
    val widgetHostManager = NoirWidgetHostManager(appContext)
    val weatherRepository = WeatherRepository(appContext)
    val controlController = ControlCenterController(appContext)
    val batteryController = NoirBatteryController(appContext)
    val mediaController = NoirMediaSessionController(appContext)
    val clockTimerEngine = NoirClockTimerEngine(appContext)

    val settings: StateFlow<LauncherSettings> = flow {
        emitAll(dataStore.settingsFlow)
    }.catch { e ->
        Log.w(TAG, "Settings flow failed", e)
        emit(LauncherSettings())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings())

    val studioConfig: StateFlow<NoirStudioConfig> = flow {
        emitAll(dataStore.studioConfigFlow)
    }.catch { e ->
        Log.w(TAG, "Studio config flow failed", e)
        emit(NoirStudioConfig())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, NoirStudioConfig())

    val themes: StateFlow<List<NoirCustomTheme>> = flow {
        emitAll(dataStore.customThemesFlow)
    }.catch {
        emit(NoirStudioDefaults.builtInThemes)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NoirStudioDefaults.builtInThemes)

    val profiles: StateFlow<List<NoirCustomProfile>> = flow {
        emitAll(dataStore.customProfilesFlow)
    }.catch {
        emit(NoirStudioDefaults.builtInProfiles)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NoirStudioDefaults.builtInProfiles)

    val batteryState: StateFlow<BatteryLiveState> = batteryController.state
    val mediaState: StateFlow<MediaLiveState> = mediaController.state
    val liveActivityState: StateFlow<LiveActivityState> = clockTimerEngine.state

    val homePages: StateFlow<List<HomePage>> = flow {
        emitAll(dataStore.homePagesFlow)
    }.catch { e ->
        Log.w(TAG, "HomePages flow failed", e)
        emit(listOf(HomePage("page_1")))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(HomePage("page_1")))

    val dockItems: StateFlow<List<DockItem>> = flow {
        emitAll(dataStore.dockItemsFlow)
    }.catch { e ->
        Log.w(TAG, "Dock flow failed", e)
        emit(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentSearches: StateFlow<List<String>> = flow {
        emitAll(dataStore.recentSearchesFlow)
    }.catch { e ->
        Log.w(TAG, "Recent searches flow failed", e)
        emit(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val installedApps: StateFlow<List<AppInfo>> = appsRepository.apps

    val adaptiveConfig: StateFlow<AdaptiveRenderConfig> = adaptiveEngine.renderConfig
    val deviceCapabilities: StateFlow<DeviceCapabilitiesSnapshot> = adaptiveEngine.capabilities
    val controlState: StateFlow<ControlCenterState> = controlController.state

    val activeNotifications: StateFlow<List<NotificationItem>> = NotificationBridge.activeNotifications
    val notificationHistory: StateFlow<List<NotificationHistoryEntity>> = flow {
        emitAll(database.notificationHistoryDao().observeAll())
    }.catch { e ->
        Log.w(TAG, "Notification history unavailable", e)
        emit(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _isDefaultLauncher = MutableStateFlow(false)
    val isDefaultLauncher: StateFlow<Boolean> = _isDefaultLauncher.asStateFlow()

    private val _hasNotificationAccess = MutableStateFlow(false)
    val hasNotificationAccess: StateFlow<Boolean> = _hasNotificationAccess.asStateFlow()

    private val _hasUsageAccess = MutableStateFlow(false)
    val hasUsageAccess: StateFlow<Boolean> = _hasUsageAccess.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isStudioLoaded = MutableStateFlow(false)
    val isStudioLoaded: StateFlow<Boolean> = _isStudioLoaded.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = true
        }

        override fun onLost(network: Network) {
            _isOnline.value = ApiCompat.isNetworkConnected(appContext)
        }
    }

    init {
        viewModelScope.launch {
            try {
                dataStore.settingsFlow.first()
                dataStore.studioConfigFlow.first()
            } catch (t: Throwable) {
                Log.w(TAG, "Initial preferences preload failed", t)
            } finally {
                _isStudioLoaded.value = true
            }
        }
        viewModelScope.launch {
            yield()
            try {
                adaptiveEngine.initialize()
                controlController.initialize()
                batteryController.start()
                mediaController.start()
                clockTimerEngine.refreshNextAlarm()
                appsRepository.registerPackageListeners {
                    viewModelScope.launch { appsRepository.refreshInstalledApps() }
                }
                registerNetworkMonitor()
                refreshSystemStates()
            } catch (t: Throwable) {
                Log.e(TAG, "Deferred launcher startup failed", t)
            }
        }

        viewModelScope.launch {
            yield()
            try {
                settings.collect { current ->
                    adaptiveEngine.refresh(current)
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Settings collector stopped", t)
            }
        }

        viewModelScope.launch {
            yield()
            try {
                val loadedApps = appsRepository.refreshInstalledApps()
                val savedDock = dataStore.dockItemsFlow.first()
                if (savedDock.isEmpty() && loadedApps.isNotEmpty()) {
                    val maxDock = settings.value.dockSlotCount
                    val initialDock = pickDefaultDockFromRealApps(loadedApps, maxDock)
                    dataStore.saveDockItems(initialDock)
                }
                val savedPages = dataStore.homePagesFlow.first()
                // Populate page 1 with up to 4 real installed apps if page 1 only has the default widget
                if (savedPages.isNotEmpty() &&
                    savedPages.first().items.none { it is HomeItem.AppShortcut } &&
                    loadedApps.isNotEmpty()
                ) {
                    val starterShortcuts = loadedApps.take(4).map { app ->
                        HomeItem.AppShortcut(
                            id = "sc_${app.packageName}_${UUID.randomUUID().toString().take(6)}",
                            packageName = app.packageName,
                            activityName = app.activityName,
                            label = app.label
                        )
                    }
                    val updated = savedPages.toMutableList()
                    updated[0] = updated[0].copy(items = updated[0].items + starterShortcuts)
                    dataStore.saveHomePages(updated)
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Initial app/dock setup failed", t)
            }
        }
    }

    private fun pickDefaultDockFromRealApps(apps: List<AppInfo>, maxSlots: Int): List<DockItem> {
        val preferredKeywords = listOf("dialer", "phone", "messaging", "messages", "camera", "chrome", "browser", "settings")
        val picked = mutableListOf<AppInfo>()
        for (kw in preferredKeywords) {
            val match = apps.firstOrNull {
                (it.packageName.contains(kw, ignoreCase = true) || it.label.contains(kw, ignoreCase = true)) &&
                    it !in picked
            }
            if (match != null) picked.add(match)
            if (picked.size >= maxSlots) break
        }
        if (picked.size < maxSlots) {
            apps.filterNot { it in picked }.take(maxSlots - picked.size).forEach { picked.add(it) }
        }
        return picked.map { DockItem(it.packageName, it.activityName, it.label) }
    }

    private fun registerNetworkMonitor() {
        try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            cm?.registerDefaultNetworkCallback(networkCallback)
        } catch (_: Throwable) {
        }
    }

    override fun onCleared() {
        appsRepository.unregisterPackageListeners()
        adaptiveEngine.release()
        controlController.release()
        batteryController.stop()
        mediaController.release()
        clockTimerEngine.release()
        try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            cm?.unregisterNetworkCallback(networkCallback)
        } catch (_: Throwable) {
        }
        super.onCleared()
    }

    fun refreshSystemStates() {
        try {
            _isOnline.value = ApiCompat.isNetworkConnected(appContext)
            _isDefaultLauncher.value = ApiCompat.isDefaultHomeLauncher(appContext)
            _hasNotificationAccess.value = ApiCompat.isNotificationListenerEnabled(appContext)
            _hasUsageAccess.value = ApiCompat.hasUsageStatsPermission(appContext)
            controlController.refresh()
            batteryController.refreshNow()
            mediaController.refreshSessions()
            clockTimerEngine.refreshNextAlarm()
            adaptiveEngine.refresh(settings.value)
            if (_hasNotificationAccess.value) {
                NotificationBridge.refreshNow()
            }
            viewModelScope.launch { appsRepository.refreshInstalledApps() }
        } catch (t: Throwable) {
            Log.w(TAG, "refreshSystemStates failed", t)
        }
    }

    fun refreshApps() {
        viewModelScope.launch {
            appsRepository.refreshInstalledApps()
        }
    }

    fun refreshWeather() {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            _weatherState.value = weatherRepository.fetchLiveWeather()
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun showBanner(message: String) {
        _statusBanner.value = message
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            val updated = dataStore.updateSettings(transform)
            adaptiveEngine.refresh(updated)
        }
    }

    fun updateStudioConfig(transform: (NoirStudioConfig) -> NoirStudioConfig) {
        viewModelScope.launch {
            dataStore.updateStudioConfig(transform)
        }
    }

    fun updateSettingsAndStudio(
        transform: (LauncherSettings, NoirStudioConfig) -> Pair<LauncherSettings, NoirStudioConfig>
    ) {
        viewModelScope.launch {
            val (updatedSettings, _) = dataStore.updateSettingsAndStudio(transform)
            adaptiveEngine.refresh(updatedSettings)
        }
    }

    fun completeOnboarding() {
        updateStudioConfig { it.copy(onboardingCompleted = true) }
    }

    fun applyTheme(theme: NoirCustomTheme) {
        viewModelScope.launch {
            val (nextSettings, _) = dataStore.updateSettingsAndStudio { curSettings, curStudio ->
                val nextStudio = curStudio.copy(
                    activeThemeId = theme.id,
                    iconStudio = curStudio.iconStudio.copy(style = theme.iconStyle, tintColorHex = theme.accentHex),
                    liquidDock = curStudio.liquidDock.copy(style = theme.dockStyle),
                    colorLab = curStudio.colorLab.copy(
                        enabled = true,
                        primaryAccentHex = theme.accentHex,
                        backgroundHex = theme.surfaceHex,
                        surfaceHex = theme.deepBgHex,
                        highlightHex = theme.highlightHex,
                        surfaceTransparency = theme.glassTransparency
                    )
                )
                val updatedSettings = curSettings.copy(
                    themeMode = if (theme.darkMode) ThemeMode.DARK else ThemeMode.LIGHT,
                    blurIntensity = theme.blurIntensity,
                    glassTransparency = theme.glassTransparency
                )
                updatedSettings to nextStudio
            }
            adaptiveEngine.refresh(nextSettings)
            _statusBanner.value = "Applied theme: ${theme.name}"
        }
    }

    fun saveCustomTheme(name: String) {
        viewModelScope.launch {
            val st = studioConfig.value
            val curSettings = settings.value
            val newTheme = NoirCustomTheme(
                id = "custom_theme_${UUID.randomUUID().toString().take(8)}",
                name = name.ifBlank { "Custom Glass" },
                isBuiltIn = false,
                darkMode = curSettings.themeMode != ThemeMode.LIGHT,
                accentHex = if (st.colorLab.enabled) st.colorLab.primaryAccentHex else curSettings.accentPreset.hex,
                deepBgHex = st.colorLab.surfaceHex,
                surfaceHex = st.colorLab.backgroundHex,
                highlightHex = st.colorLab.highlightHex,
                iconStyle = st.iconStudio.style,
                dockStyle = st.liquidDock.style,
                blurIntensity = curSettings.blurIntensity,
                glassTransparency = curSettings.glassTransparency
            )
            val customOnly = themes.value.filterNot { it.isBuiltIn } + newTheme
            dataStore.saveCustomThemes(customOnly)
            updateStudioConfig { it.copy(activeThemeId = newTheme.id) }
            _statusBanner.value = "Saved theme: ${newTheme.name}"
        }
    }

    fun renameCustomTheme(id: String, newName: String) {
        viewModelScope.launch {
            val trimmed = newName.trim()
            if (trimmed.isEmpty()) return@launch
            val updated = themes.value.filterNot { it.isBuiltIn }.map {
                if (it.id == id) it.copy(name = trimmed) else it
            }
            dataStore.saveCustomThemes(updated)
        }
    }

    fun duplicateTheme(theme: NoirCustomTheme) {
        viewModelScope.launch {
            val copy = theme.copy(
                id = "custom_theme_${UUID.randomUUID().toString().take(8)}",
                name = "${theme.name} Copy",
                isBuiltIn = false
            )
            val updated = themes.value.filterNot { it.isBuiltIn } + copy
            dataStore.saveCustomThemes(updated)
        }
    }

    fun deleteCustomTheme(id: String) {
        viewModelScope.launch {
            val updated = themes.value.filterNot { it.isBuiltIn || it.id == id }
            dataStore.saveCustomThemes(updated)
        }
    }

    fun applyProfile(profile: NoirCustomProfile) {
        viewModelScope.launch {
            val theme = themes.value.firstOrNull { it.id == profile.themeId }
                ?: NoirStudioDefaults.builtInThemes.first()
            val (nextSettings, _) = dataStore.updateSettingsAndStudio { curSettings, curStudio ->
                val nextStudio = curStudio.copy(
                    activeProfileId = profile.id,
                    activeThemeId = theme.id,
                    iconStudio = curStudio.iconStudio.copy(style = theme.iconStyle, tintColorHex = theme.accentHex),
                    liquidDock = curStudio.liquidDock.copy(style = theme.dockStyle),
                    colorLab = curStudio.colorLab.copy(
                        enabled = true,
                        primaryAccentHex = theme.accentHex,
                        backgroundHex = theme.surfaceHex,
                        surfaceHex = theme.deepBgHex,
                        highlightHex = theme.highlightHex,
                        surfaceTransparency = theme.glassTransparency
                    ),
                    dynamicIsland = curStudio.dynamicIsland.copy(enabled = profile.islandEnabled),
                    musicIsland = curStudio.musicIsland.copy(enabled = profile.musicIslandEnabled),
                    statusBar = curStudio.statusBar.copy(enabled = profile.statusBarEnabled),
                    focusSpace = curStudio.focusSpace.copy(enabled = profile.kind == NoirProfileKind.GAMING)
                )
                val updatedSettings = curSettings.copy(
                    themeMode = if (theme.darkMode) ThemeMode.DARK else ThemeMode.LIGHT,
                    blurIntensity = theme.blurIntensity,
                    glassTransparency = theme.glassTransparency,
                    batterySaverEnabled = profile.batterySaver
                )
                updatedSettings to nextStudio
            }
            adaptiveEngine.refresh(nextSettings)
            _statusBanner.value = "Profile active: ${profile.name}"
        }
    }

    fun saveCustomProfile(name: String) {
        viewModelScope.launch {
            val st = studioConfig.value
            val created = NoirCustomProfile(
                id = "custom_prof_${UUID.randomUUID().toString().take(8)}",
                name = name.ifBlank { "My Profile" },
                kind = NoirProfileKind.EMERALD,
                isBuiltIn = false,
                themeId = st.activeThemeId,
                islandEnabled = st.dynamicIsland.enabled,
                musicIslandEnabled = st.musicIsland.enabled,
                statusBarEnabled = st.statusBar.enabled,
                batterySaver = settings.value.batterySaverEnabled
            )
            dataStore.saveCustomProfiles(profiles.value.filterNot { it.isBuiltIn } + created)
            updateStudioConfig { it.copy(activeProfileId = created.id) }
        }
    }

    fun deleteCustomProfile(id: String) {
        viewModelScope.launch {
            dataStore.saveCustomProfiles(profiles.value.filterNot { it.isBuiltIn || it.id == id })
        }
    }

    fun resetAllCustomization() {
        viewModelScope.launch {
            dataStore.resetAllCustomizationToDefaults()
            _statusBanner.value = "All NOIR X settings reset to defaults"
        }
    }

    suspend fun loadIcon(packageName: String, activityName: String = ""): ImageBitmap? {
        return appsRepository.getAppIcon(packageName, activityName)
    }

    fun launchApp(packageName: String, activityName: String = "") {
        val ok = appsRepository.launchApp(packageName, activityName)
        if (!ok) {
            _statusBanner.value = "Unable to open application."
        }
    }

    fun getAppShortcuts(packageName: String): List<AppShortcutEntry> =
        appsRepository.getAppShortcuts(packageName)

    fun launchShortcut(entry: AppShortcutEntry) {
        if (!appsRepository.launchShortcut(entry)) {
            launchApp(entry.packageName)
        }
    }

    fun addSearchQueryHistory(query: String) {
        viewModelScope.launch { dataStore.addRecentSearch(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { dataStore.clearRecentSearches() }
    }

    // Home screen & Folder management
    fun addAppToHome(pageIndex: Int, app: AppInfo) {
        viewModelScope.launch {
            dataStore.updateHomePages { current ->
                if (current.isEmpty()) return@updateHomePages current
                val pages = current.toMutableList()
                val idx = pageIndex.coerceIn(0, pages.lastIndex)
                val newItem = HomeItem.AppShortcut(
                    id = "sc_${app.packageName}_${UUID.randomUUID().toString().take(6)}",
                    packageName = app.packageName,
                    activityName = app.activityName,
                    label = app.label
                )
                pages[idx] = pages[idx].copy(items = pages[idx].items + newItem)
                pages
            }
            _statusBanner.value = "${app.label} added to Home"
        }
    }

    fun removeItemFromHome(pageIndex: Int, itemId: String) {
        viewModelScope.launch {
            var removedWidgetId: Int? = null
            dataStore.updateHomePages { current ->
                if (current.isEmpty()) return@updateHomePages current
                val pages = current.toMutableList()
                val idx = pageIndex.coerceIn(0, pages.lastIndex)
                val target = pages[idx].items.firstOrNull { it.id == itemId }
                if (target is HomeItem.AndroidWidget) {
                    removedWidgetId = target.appWidgetId
                }
                pages[idx] = pages[idx].copy(items = pages[idx].items.filterNot { it.id == itemId })
                pages
            }
            removedWidgetId?.let { widgetHostManager.deleteWidgetId(it) }
        }
    }

    fun moveItemInPage(pageIndex: Int, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            dataStore.updateHomePages { current ->
                if (current.isEmpty()) return@updateHomePages current
                val pages = current.toMutableList()
                val idx = pageIndex.coerceIn(0, pages.lastIndex)
                val items = pages[idx].items.toMutableList()
                if (fromIndex !in items.indices || toIndex !in items.indices) return@updateHomePages current
                val moved = items.removeAt(fromIndex)
                items.add(toIndex, moved)
                pages[idx] = pages[idx].copy(items = items)
                pages
            }
        }
    }

    fun moveItemToPage(fromPage: Int, itemId: String, toPage: Int) {
        viewModelScope.launch {
            dataStore.updateHomePages { current ->
                if (fromPage !in current.indices || toPage !in current.indices || fromPage == toPage) {
                    return@updateHomePages current
                }
                val item = current[fromPage].items.firstOrNull { it.id == itemId }
                    ?: return@updateHomePages current
                val pages = current.toMutableList()
                pages[fromPage] = pages[fromPage].copy(items = pages[fromPage].items.filterNot { it.id == itemId })
                pages[toPage] = pages[toPage].copy(items = pages[toPage].items + item)
                pages
            }
        }
    }

    fun createFolder(pageIndex: Int, name: String, packageNames: List<String>) {
        viewModelScope.launch {
            val accentHex = settings.value.accentPreset.hex
            dataStore.updateHomePages { current ->
                if (current.isEmpty()) return@updateHomePages current
                val pages = current.toMutableList()
                val idx = pageIndex.coerceIn(0, pages.lastIndex)
                val folder = HomeItem.Folder(
                    id = "fld_${UUID.randomUUID().toString().take(8)}",
                    name = name.ifBlank { "Glass Folder" },
                    packageNames = packageNames.distinct(),
                    accentTintHex = accentHex
                )
                pages[idx] = pages[idx].copy(items = pages[idx].items + folder)
                pages
            }
        }
    }

    fun updateFolder(pageIndex: Int, folderId: String, transform: (HomeItem.Folder) -> HomeItem.Folder) {
        viewModelScope.launch {
            dataStore.updateHomePages { current ->
                if (current.isEmpty()) return@updateHomePages current
                val pages = current.toMutableList()
                val idx = pageIndex.coerceIn(0, pages.lastIndex)
                val updatedItems = pages[idx].items.map { item ->
                    if (item is HomeItem.Folder && item.id == folderId) transform(item) else item
                }
                pages[idx] = pages[idx].copy(items = updatedItems)
                pages
            }
        }
    }

    fun addNoirWidget(pageIndex: Int, kind: NoirWidgetKind) {
        viewModelScope.launch {
            val cols = settings.value.gridColumns
            dataStore.updateHomePages { current ->
                if (current.isEmpty()) return@updateHomePages current
                val pages = current.toMutableList()
                val idx = pageIndex.coerceIn(0, pages.lastIndex)
                val widget = HomeItem.NoirWidget(
                    id = "nw_${kind.name}_${UUID.randomUUID().toString().take(6)}",
                    kind = kind,
                    spanX = cols,
                    spanY = if (kind == NoirWidgetKind.CLOCK) 2 else 1
                )
                pages[idx] = pages[idx].copy(items = pages[idx].items + widget)
                pages
            }
        }
    }

    fun addAndroidWidget(pageIndex: Int, appWidgetId: Int, providerPackage: String, label: String) {
        viewModelScope.launch {
            val cols = settings.value.gridColumns
            dataStore.updateHomePages { current ->
                if (current.isEmpty()) return@updateHomePages current
                val pages = current.toMutableList()
                val idx = pageIndex.coerceIn(0, pages.lastIndex)
                val widget = HomeItem.AndroidWidget(
                    id = "aw_${appWidgetId}",
                    appWidgetId = appWidgetId,
                    providerPackage = providerPackage,
                    label = label,
                    spanX = cols,
                    spanY = 2
                )
                pages[idx] = pages[idx].copy(items = pages[idx].items + widget)
                pages
            }
        }
    }

    fun resizeWidget(pageIndex: Int, itemId: String, newSpanY: Int) {
        viewModelScope.launch {
            dataStore.updateHomePages { current ->
                if (current.isEmpty()) return@updateHomePages current
                val pages = current.toMutableList()
                val idx = pageIndex.coerceIn(0, pages.lastIndex)
                val updatedItems = pages[idx].items.map { item ->
                    if (item.id == itemId) {
                        when (item) {
                            is HomeItem.NoirWidget -> item.copy(spanY = newSpanY.coerceIn(1, 3))
                            is HomeItem.AndroidWidget -> item.copy(spanY = newSpanY.coerceIn(1, 4))
                            else -> item
                        }
                    } else {
                        item
                    }
                }
                pages[idx] = pages[idx].copy(items = updatedItems)
                pages
            }
        }
    }

    fun addHomePage() {
        viewModelScope.launch {
            dataStore.updateHomePages { current ->
                current + HomePage(id = "page_${UUID.randomUUID().toString().take(6)}")
            }
        }
    }

    fun removeHomePage(pageIndex: Int) {
        viewModelScope.launch {
            val removedWidgetIds = mutableListOf<Int>()
            dataStore.updateHomePages { current ->
                if (current.size <= 1 || pageIndex !in current.indices) return@updateHomePages current
                val pages = current.toMutableList()
                pages[pageIndex].items.filterIsInstance<HomeItem.AndroidWidget>().forEach {
                    removedWidgetIds.add(it.appWidgetId)
                }
                pages.removeAt(pageIndex)
                pages
            }
            removedWidgetIds.forEach { widgetHostManager.deleteWidgetId(it) }
        }
    }

    fun pinToDock(app: AppInfo) {
        viewModelScope.launch {
            var added = false
            dataStore.updateDockItems { saved ->
                val maxSlots = settings.value.dockSlotCount
                if (saved.any { it.packageName == app.packageName }) return@updateDockItems saved
                val current = saved.toMutableList()
                if (current.size >= maxSlots && current.isNotEmpty()) {
                    current.removeAt(current.lastIndex)
                }
                current.add(DockItem(app.packageName, app.activityName, app.label))
                added = true
                current
            }
            if (added) {
                _statusBanner.value = "${app.label} pinned to Dock"
            }
        }
    }

    fun unpinFromDock(packageName: String) {
        viewModelScope.launch {
            dataStore.updateDockItems { saved ->
                saved.filterNot { it.packageName == packageName }
            }
        }
    }

    fun toggleHideApp(packageName: String) {
        updateSettings { s ->
            val next = s.hiddenPackages.toMutableSet()
            if (packageName in next) next.remove(packageName) else next.add(packageName)
            s.copy(hiddenPackages = next)
        }
    }

    fun toggleControlTile(tile: ControlTileType) {
        updateSettings { s ->
            val list = s.enabledControlTiles.toMutableList()
            if (tile in list) {
                if (list.size > 2) list.remove(tile)
            } else {
                list.add(tile)
            }
            s.copy(enabledControlTiles = list)
        }
    }

    fun moveControlTile(tile: ControlTileType, delta: Int) {
        updateSettings { s ->
            val list = s.enabledControlTiles.toMutableList()
            val idx = list.indexOf(tile)
            val target = idx + delta
            if (idx in list.indices && target in list.indices) {
                list.removeAt(idx)
                list.add(target, tile)
            }
            s.copy(enabledControlTiles = list)
        }
    }

    fun clearNotificationHistory() {
        viewModelScope.launch {
            database.notificationHistoryDao().clearAll()
        }
    }

    suspend fun exportBackup(): String = dataStore.exportBackupJson()

    suspend fun importBackup(raw: String): Boolean = dataStore.importBackupJson(raw)
}
