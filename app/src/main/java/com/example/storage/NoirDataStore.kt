package com.example.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.AccentPreset
import com.example.core.model.AppLanguage
import com.example.core.model.ControlTileType
import com.example.core.model.DockItem
import com.example.core.model.DrawerSortMode
import com.example.core.model.HomeItem
import com.example.core.model.HomePage
import com.example.core.model.IconShapeOption
import com.example.core.model.LauncherSettings
import com.example.core.model.NoirCustomProfile
import com.example.core.model.NoirCustomTheme
import com.example.core.model.NoirStudioConfig
import com.example.core.model.NoirWidgetKind
import com.example.core.model.PerformanceMode
import com.example.core.model.SwipeDownAction
import com.example.core.model.ThemeMode
import com.example.core.model.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.noirDataStore: DataStore<Preferences> by preferencesDataStore(name = "noirx_launcher_store")

class NoirDataStore(private val context: Context) {

    private object Keys {
        val SETTINGS_JSON = stringPreferencesKey("settings_json")
        val STUDIO_CONFIG_JSON = stringPreferencesKey("studio_config_json")
        val CUSTOM_THEMES_JSON = stringPreferencesKey("custom_themes_json")
        val CUSTOM_PROFILES_JSON = stringPreferencesKey("custom_profiles_json")
        val HOME_PAGES_JSON = stringPreferencesKey("home_pages_json")
        val DOCK_JSON = stringPreferencesKey("dock_json")
        val RECENT_SEARCHES_JSON = stringPreferencesKey("recent_searches_json")
    }

    private val safePrefsFlow: Flow<Preferences>
        get() = context.noirDataStore.data.catch { emit(emptyPreferences()) }

    val settingsFlow: Flow<LauncherSettings>
        get() = safePrefsFlow.map { prefs -> parseSettings(prefs[Keys.SETTINGS_JSON]) }

    val studioConfigFlow: Flow<NoirStudioConfig>
        get() = safePrefsFlow.map { prefs -> NoirStudioSerializer.parseStudioConfig(prefs[Keys.STUDIO_CONFIG_JSON]) }

    val customThemesFlow: Flow<List<NoirCustomTheme>>
        get() = safePrefsFlow.map { prefs ->
            NoirStudioDefaults.builtInThemes + NoirStudioSerializer.parseCustomThemes(prefs[Keys.CUSTOM_THEMES_JSON])
        }

    val customProfilesFlow: Flow<List<NoirCustomProfile>>
        get() = safePrefsFlow.map { prefs ->
            NoirStudioDefaults.builtInProfiles + NoirStudioSerializer.parseCustomProfiles(prefs[Keys.CUSTOM_PROFILES_JSON])
        }

    val homePagesFlow: Flow<List<HomePage>>
        get() = safePrefsFlow.map { prefs -> parseHomePages(prefs[Keys.HOME_PAGES_JSON]) }

    val dockItemsFlow: Flow<List<DockItem>>
        get() = safePrefsFlow.map { prefs -> parseDock(prefs[Keys.DOCK_JSON]) }

    val recentSearchesFlow: Flow<List<String>>
        get() = safePrefsFlow.map { prefs -> parseStringList(prefs[Keys.RECENT_SEARCHES_JSON]) }

    suspend fun saveSettings(settings: LauncherSettings) {
        context.noirDataStore.edit { prefs ->
            prefs[Keys.SETTINGS_JSON] = serializeSettings(settings).toString()
        }
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings): LauncherSettings {
        var result = LauncherSettings()
        context.noirDataStore.edit { prefs ->
            val current = parseSettings(prefs[Keys.SETTINGS_JSON])
            result = transform(current)
            prefs[Keys.SETTINGS_JSON] = serializeSettings(result).toString()
        }
        return result
    }

    suspend fun saveStudioConfig(config: NoirStudioConfig) {
        context.noirDataStore.edit { prefs ->
            prefs[Keys.STUDIO_CONFIG_JSON] = NoirStudioSerializer.serializeStudioConfig(config).toString()
        }
    }

    suspend fun updateStudioConfig(transform: (NoirStudioConfig) -> NoirStudioConfig): NoirStudioConfig {
        var result = NoirStudioConfig()
        context.noirDataStore.edit { prefs ->
            val current = NoirStudioSerializer.parseStudioConfig(prefs[Keys.STUDIO_CONFIG_JSON])
            result = transform(current)
            prefs[Keys.STUDIO_CONFIG_JSON] = NoirStudioSerializer.serializeStudioConfig(result).toString()
        }
        return result
    }

    suspend fun updateSettingsAndStudio(
        transform: (LauncherSettings, NoirStudioConfig) -> Pair<LauncherSettings, NoirStudioConfig>
    ): Pair<LauncherSettings, NoirStudioConfig> {
        var result = LauncherSettings() to NoirStudioConfig()
        context.noirDataStore.edit { prefs ->
            val currentSettings = parseSettings(prefs[Keys.SETTINGS_JSON])
            val currentStudio = NoirStudioSerializer.parseStudioConfig(prefs[Keys.STUDIO_CONFIG_JSON])
            result = transform(currentSettings, currentStudio)
            prefs[Keys.SETTINGS_JSON] = serializeSettings(result.first).toString()
            prefs[Keys.STUDIO_CONFIG_JSON] = NoirStudioSerializer.serializeStudioConfig(result.second).toString()
        }
        return result
    }

    suspend fun saveCustomThemes(userThemes: List<NoirCustomTheme>) {
        context.noirDataStore.edit { prefs ->
            val filtered = userThemes.filterNot { it.isBuiltIn }
            prefs[Keys.CUSTOM_THEMES_JSON] = NoirStudioSerializer.serializeThemes(filtered).toString()
        }
    }

    suspend fun saveCustomProfiles(userProfiles: List<NoirCustomProfile>) {
        context.noirDataStore.edit { prefs ->
            val filtered = userProfiles.filterNot { it.isBuiltIn }
            prefs[Keys.CUSTOM_PROFILES_JSON] = NoirStudioSerializer.serializeProfiles(filtered).toString()
        }
    }

    suspend fun resetAllCustomizationToDefaults() {
        context.noirDataStore.edit { prefs ->
            prefs[Keys.SETTINGS_JSON] = serializeSettings(LauncherSettings()).toString()
            prefs[Keys.STUDIO_CONFIG_JSON] = NoirStudioSerializer.serializeStudioConfig(
                NoirStudioConfig(onboardingCompleted = true)
            ).toString()
        }
    }

    suspend fun saveHomePages(pages: List<HomePage>) {
        context.noirDataStore.edit { prefs ->
            prefs[Keys.HOME_PAGES_JSON] = serializeHomePages(pages).toString()
        }
    }

    suspend fun updateHomePages(transform: (List<HomePage>) -> List<HomePage>): List<HomePage> {
        var result = defaultHomePages()
        context.noirDataStore.edit { prefs ->
            val current = parseHomePages(prefs[Keys.HOME_PAGES_JSON])
            result = transform(current)
            prefs[Keys.HOME_PAGES_JSON] = serializeHomePages(result).toString()
        }
        return result
    }

    suspend fun saveDockItems(items: List<DockItem>) {
        context.noirDataStore.edit { prefs ->
            prefs[Keys.DOCK_JSON] = serializeDock(items).toString()
        }
    }

    suspend fun updateDockItems(transform: (List<DockItem>) -> List<DockItem>): List<DockItem> {
        var result = emptyList<DockItem>()
        context.noirDataStore.edit { prefs ->
            val current = parseDock(prefs[Keys.DOCK_JSON])
            result = transform(current)
            prefs[Keys.DOCK_JSON] = serializeDock(result).toString()
        }
        return result
    }

    suspend fun addRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        context.noirDataStore.edit { prefs ->
            val current = parseStringList(prefs[Keys.RECENT_SEARCHES_JSON]).toMutableList()
            current.removeAll { it.equals(trimmed, ignoreCase = true) }
            current.add(0, trimmed)
            val limited = current.take(10)
            prefs[Keys.RECENT_SEARCHES_JSON] = JSONArray(limited).toString()
        }
    }

    suspend fun clearRecentSearches() {
        context.noirDataStore.edit { prefs ->
            prefs[Keys.RECENT_SEARCHES_JSON] = "[]"
        }
    }

    suspend fun exportBackupJson(): String {
        val prefs = context.noirDataStore.data.first()
        val root = JSONObject().apply {
            put("app", "NOIR X")
            put("version", 2)
            put("settings", serializeSettings(parseSettings(prefs[Keys.SETTINGS_JSON])))
            put("studioConfig", NoirStudioSerializer.serializeStudioConfig(
                NoirStudioSerializer.parseStudioConfig(prefs[Keys.STUDIO_CONFIG_JSON])
            ))
            put("customThemes", NoirStudioSerializer.serializeThemes(
                NoirStudioSerializer.parseCustomThemes(prefs[Keys.CUSTOM_THEMES_JSON])
            ))
            put("customProfiles", NoirStudioSerializer.serializeProfiles(
                NoirStudioSerializer.parseCustomProfiles(prefs[Keys.CUSTOM_PROFILES_JSON])
            ))
            put("homePages", serializeHomePages(parseHomePages(prefs[Keys.HOME_PAGES_JSON])))
            put("dock", serializeDock(parseDock(prefs[Keys.DOCK_JSON])))
        }
        return root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Boolean {
        return try {
            val root = JSONObject(rawJson)
            if (root.optString("app") != "NOIR X") return false
            val settings = parseSettings(root.optJSONObject("settings")?.toString())
            val studio = root.optJSONObject("studioConfig")?.let {
                NoirStudioSerializer.parseStudioConfig(it.toString())
            }
            val themes = root.optJSONArray("customThemes")?.let {
                NoirStudioSerializer.parseCustomThemes(it.toString())
            }
            val profiles = root.optJSONArray("customProfiles")?.let {
                NoirStudioSerializer.parseCustomProfiles(it.toString())
            }
            val pages = parseHomePages(root.optJSONArray("homePages")?.toString())
            val dock = parseDock(root.optJSONArray("dock")?.toString())
            context.noirDataStore.edit { prefs ->
                prefs[Keys.SETTINGS_JSON] = serializeSettings(settings).toString()
                if (studio != null) {
                    prefs[Keys.STUDIO_CONFIG_JSON] = NoirStudioSerializer.serializeStudioConfig(studio).toString()
                }
                if (themes != null) {
                    prefs[Keys.CUSTOM_THEMES_JSON] = NoirStudioSerializer.serializeThemes(themes).toString()
                }
                if (profiles != null) {
                    prefs[Keys.CUSTOM_PROFILES_JSON] = NoirStudioSerializer.serializeProfiles(profiles).toString()
                }
                prefs[Keys.HOME_PAGES_JSON] = serializeHomePages(pages).toString()
                prefs[Keys.DOCK_JSON] = serializeDock(dock).toString()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun serializeSettings(s: LauncherSettings): JSONObject = JSONObject().apply {
        put("themeMode", s.themeMode.name)
        put("accentPreset", s.accentPreset.name)
        put("wallpaperPreset", s.wallpaperPreset.name)
        put("customWallpaperUri", s.customWallpaperUri ?: "")
        put("fontScale", s.fontScale.toDouble())
        put("iconSizeDp", s.iconSizeDp.toDouble())
        put("iconShape", s.iconShape.name)
        put("glassTransparency", s.glassTransparency.toDouble())
        put("blurIntensity", s.blurIntensity.toDouble())
        put("glassIntensity", s.glassIntensity.toDouble())
        put("reflectionStrength", s.reflectionStrength.toDouble())
        put("gridColumns", s.gridColumns)
        put("gridRows", s.gridRows)
        put("dockSlotCount", s.dockSlotCount)
        put("showWeatherWidget", s.showWeatherWidget)
        put("swipeDownAction", s.swipeDownAction.name)
        put("drawerColumns", s.drawerColumns)
        put("drawerSortMode", s.drawerSortMode.name)
        put("showRecentAppsInDrawer", s.showRecentAppsInDrawer)
        put("hiddenPackages", JSONArray(s.hiddenPackages.toList()))
        put("notificationGrouping", s.notificationGrouping)
        put("notificationPrivacyMode", s.notificationPrivacyMode)
        put("notificationHistoryEnabled", s.notificationHistoryEnabled)
        put("highContrast", s.highContrast)
        put("reducedMotion", s.reducedMotion)
        put("disableAnimations", s.disableAnimations)
        put("performanceMode", s.performanceMode.name)
        put("batterySaverEnabled", s.batterySaverEnabled)
        put("dynamicAdaptationEnabled", s.dynamicAdaptationEnabled)
        put("voiceInputEnabled", s.voiceInputEnabled)
        put("offlineSearchOnly", s.offlineSearchOnly)
        put("language", s.language.name)
        put("enabledControlTiles", JSONArray(s.enabledControlTiles.map { it.name }))
    }

    private fun parseSettings(raw: String?): LauncherSettings {
        if (raw.isNullOrBlank()) return LauncherSettings()
        return try {
            val o = JSONObject(raw)
            val def = LauncherSettings()
            LauncherSettings(
                themeMode = runCatching { ThemeMode.valueOf(o.optString("themeMode", def.themeMode.name)) }.getOrDefault(def.themeMode),
                accentPreset = runCatching { AccentPreset.valueOf(o.optString("accentPreset", def.accentPreset.name)) }.getOrDefault(def.accentPreset),
                wallpaperPreset = runCatching { WallpaperPreset.valueOf(o.optString("wallpaperPreset", def.wallpaperPreset.name)) }.getOrDefault(def.wallpaperPreset),
                customWallpaperUri = o.optString("customWallpaperUri", "").ifBlank { null },
                fontScale = o.optDouble("fontScale", def.fontScale.toDouble()).toFloat().coerceIn(0.8f, 1.4f),
                iconSizeDp = o.optDouble("iconSizeDp", def.iconSizeDp.toDouble()).toFloat().coerceIn(42f, 68f),
                iconShape = runCatching { IconShapeOption.valueOf(o.optString("iconShape", def.iconShape.name)) }.getOrDefault(def.iconShape),
                glassTransparency = o.optDouble("glassTransparency", def.glassTransparency.toDouble()).toFloat().coerceIn(0.42f, 0.94f),
                blurIntensity = o.optDouble("blurIntensity", def.blurIntensity.toDouble()).toFloat().coerceIn(0f, 1f),
                glassIntensity = o.optDouble("glassIntensity", def.glassIntensity.toDouble()).toFloat().coerceIn(0.2f, 1f),
                reflectionStrength = o.optDouble("reflectionStrength", def.reflectionStrength.toDouble()).toFloat().coerceIn(0f, 1f),
                gridColumns = o.optInt("gridColumns", def.gridColumns).coerceIn(3, 6),
                gridRows = o.optInt("gridRows", def.gridRows).coerceIn(4, 7),
                dockSlotCount = o.optInt("dockSlotCount", def.dockSlotCount).coerceIn(3, 5),
                showWeatherWidget = o.optBoolean("showWeatherWidget", def.showWeatherWidget),
                swipeDownAction = runCatching { SwipeDownAction.valueOf(o.optString("swipeDownAction", def.swipeDownAction.name)) }.getOrDefault(def.swipeDownAction),
                drawerColumns = o.optInt("drawerColumns", def.drawerColumns).coerceIn(3, 6),
                drawerSortMode = runCatching { DrawerSortMode.valueOf(o.optString("drawerSortMode", def.drawerSortMode.name)) }.getOrDefault(def.drawerSortMode),
                showRecentAppsInDrawer = o.optBoolean("showRecentAppsInDrawer", def.showRecentAppsInDrawer),
                hiddenPackages = parseJsonStringArray(o.optJSONArray("hiddenPackages")).toSet(),
                notificationGrouping = o.optBoolean("notificationGrouping", def.notificationGrouping),
                notificationPrivacyMode = o.optBoolean("notificationPrivacyMode", def.notificationPrivacyMode),
                notificationHistoryEnabled = o.optBoolean("notificationHistoryEnabled", def.notificationHistoryEnabled),
                highContrast = o.optBoolean("highContrast", def.highContrast),
                reducedMotion = o.optBoolean("reducedMotion", def.reducedMotion),
                disableAnimations = o.optBoolean("disableAnimations", def.disableAnimations),
                performanceMode = runCatching { PerformanceMode.valueOf(o.optString("performanceMode", def.performanceMode.name)) }.getOrDefault(def.performanceMode),
                batterySaverEnabled = o.optBoolean("batterySaverEnabled", def.batterySaverEnabled),
                dynamicAdaptationEnabled = o.optBoolean("dynamicAdaptationEnabled", def.dynamicAdaptationEnabled),
                voiceInputEnabled = o.optBoolean("voiceInputEnabled", def.voiceInputEnabled),
                offlineSearchOnly = o.optBoolean("offlineSearchOnly", def.offlineSearchOnly),
                language = runCatching { AppLanguage.valueOf(o.optString("language", def.language.name)) }.getOrDefault(def.language),
                enabledControlTiles = o.optJSONArray("enabledControlTiles")?.let { arr ->
                    (0 until arr.length()).mapNotNull { idx ->
                        runCatching { ControlTileType.valueOf(arr.getString(idx)) }.getOrNull()
                    }.ifEmpty { def.enabledControlTiles }
                } ?: def.enabledControlTiles
            )
        } catch (_: Exception) {
            LauncherSettings()
        }
    }

    private fun serializeHomePages(pages: List<HomePage>): JSONArray {
        return JSONArray().apply {
            pages.forEach { page ->
                put(JSONObject().apply {
                    put("id", page.id)
                    put("items", JSONArray().apply {
                        page.items.forEach { item ->
                            put(JSONObject().apply {
                                put("id", item.id)
                                put("spanX", item.spanX)
                                put("spanY", item.spanY)
                                when (item) {
                                    is HomeItem.AppShortcut -> {
                                        put("type", "shortcut")
                                        put("packageName", item.packageName)
                                        put("activityName", item.activityName)
                                        put("label", item.label)
                                    }
                                    is HomeItem.Folder -> {
                                        put("type", "folder")
                                        put("name", item.name)
                                        put("packageNames", JSONArray(item.packageNames))
                                        put("accentTintHex", item.accentTintHex)
                                    }
                                    is HomeItem.NoirWidget -> {
                                        put("type", "noir_widget")
                                        put("kind", item.kind.name)
                                    }
                                    is HomeItem.AndroidWidget -> {
                                        put("type", "android_widget")
                                        put("appWidgetId", item.appWidgetId)
                                        put("providerPackage", item.providerPackage)
                                        put("label", item.label)
                                    }
                                }
                            })
                        }
                    })
                })
            }
        }
    }

    private fun parseHomePages(raw: String?): List<HomePage> {
        if (raw.isNullOrBlank()) {
            return defaultHomePages()
        }
        return try {
            val arr = JSONArray(raw)
            val result = mutableListOf<HomePage>()
            for (i in 0 until arr.length()) {
                val pObj = arr.getJSONObject(i)
                val itemsArr = pObj.optJSONArray("items") ?: JSONArray()
                val items = mutableListOf<HomeItem>()
                for (j in 0 until itemsArr.length()) {
                    val iObj = itemsArr.getJSONObject(j)
                    val id = iObj.getString("id")
                    val spanX = iObj.optInt("spanX", 1)
                    val spanY = iObj.optInt("spanY", 1)
                    when (iObj.optString("type")) {
                        "shortcut" -> items.add(
                            HomeItem.AppShortcut(
                                id = id,
                                packageName = iObj.getString("packageName"),
                                activityName = iObj.optString("activityName", ""),
                                label = iObj.getString("label"),
                                spanX = spanX,
                                spanY = spanY
                            )
                        )
                        "folder" -> items.add(
                            HomeItem.Folder(
                                id = id,
                                name = iObj.optString("name", "Glass Folder"),
                                packageNames = parseJsonStringArray(iObj.optJSONArray("packageNames")),
                                accentTintHex = iObj.optLong("accentTintHex", 0xFF267653),
                                spanX = spanX,
                                spanY = spanY
                            )
                        )
                        "noir_widget" -> {
                            val kind = runCatching { NoirWidgetKind.valueOf(iObj.optString("kind")) }
                                .getOrDefault(NoirWidgetKind.SYSTEM_PULSE)
                            items.add(HomeItem.NoirWidget(id = id, kind = kind, spanX = spanX, spanY = spanY))
                        }
                        "android_widget" -> items.add(
                            HomeItem.AndroidWidget(
                                id = id,
                                appWidgetId = iObj.getInt("appWidgetId"),
                                providerPackage = iObj.optString("providerPackage", ""),
                                label = iObj.optString("label", "Widget"),
                                spanX = spanX,
                                spanY = spanY
                            )
                        )
                    }
                }
                result.add(HomePage(id = pObj.getString("id"), items = items))
            }
            if (result.isEmpty()) defaultHomePages() else result
        } catch (_: Exception) {
            defaultHomePages()
        }
    }

    private fun defaultHomePages(): List<HomePage> = listOf(
        HomePage(
            id = "page_1",
            items = listOf(
                HomeItem.NoirWidget(
                    id = "widget_pulse_default",
                    kind = NoirWidgetKind.SYSTEM_PULSE,
                    spanX = 4,
                    spanY = 1
                )
            )
        ),
        HomePage(id = "page_2", items = emptyList())
    )

    private fun serializeDock(items: List<DockItem>): JSONArray {
        return JSONArray().apply {
            items.forEach { d ->
                put(JSONObject().apply {
                    put("packageName", d.packageName)
                    put("activityName", d.activityName)
                    put("label", d.label)
                })
            }
        }
    }

    private fun parseDock(raw: String?): List<DockItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                DockItem(
                    packageName = o.getString("packageName"),
                    activityName = o.optString("activityName", ""),
                    label = o.getString("label")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            parseJsonStringArray(JSONArray(raw))
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseJsonStringArray(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { idx ->
            arr.optString(idx, "").takeIf { it.isNotEmpty() }
        }
    }
}
