package com.example.core.model

import androidx.compose.runtime.Immutable

enum class PerformanceMode {
    AUTO,
    LOW,
    MEDIUM,
    HIGH
}

enum class EffectiveProfile {
    LOW,
    MEDIUM,
    HIGH
}

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

enum class AccentPreset(val hex: Long, val label: String) {
    EMERALD(0xFF267653, "Emerald"),
    SILVER_MINT(0xFF7FA994, "Silver Mint"),
    FOREST_TEAL(0xFF1A6B5C, "Forest Teal"),
    FROST_CYAN(0xFF4C9A8E, "Frost Cyan"),
    OBSIDIAN_JADE(0xFF338A63, "Obsidian Jade")
}

enum class IconShapeOption(val label: String) {
    SQUIRCLE("Squircle"),
    ROUNDED_SQUARE("Rounded"),
    CIRCLE("Circle"),
    TEARDROP("Prism")
}

enum class SwipeDownAction(val label: String) {
    NOTIFICATION_CENTER("Notification Center"),
    CONTROL_CENTER("Control Center"),
    SEARCH("NOIR Smart Search")
}

enum class DrawerSortMode(val label: String) {
    ALPHABETICAL("Alphabetical"),
    RECENTLY_USED("Recently Used")
}

enum class AppLanguage(val tag: String, val displayName: String) {
    SYSTEM("system", "System Default"),
    ENGLISH("en", "English"),
    BENGALI("bn", "বাংলা (Bengali)")
}

enum class WallpaperPreset(val id: String, val title: String) {
    OBSIDIAN_EMERALD("obsidian_emerald", "Obsidian Emerald"),
    AURORA_GLASS("aurora_glass", "Aurora Glass"),
    MONOLITH_MINT("monolith_mint", "Monolith Mint"),
    SYSTEM_WALLPAPER("system", "System Wallpaper"),
    CUSTOM_URI("custom", "Custom Image")
}

enum class ControlTileType(val defaultTitle: String) {
    WIFI("Wi-Fi"),
    BLUETOOTH("Bluetooth"),
    MOBILE_DATA("Mobile Data"),
    FLASHLIGHT("Flashlight"),
    AIRPLANE_MODE("Airplane Mode"),
    SCREEN_ROTATION("Auto Rotate"),
    SCREEN_TIMEOUT("Screen Timeout"),
    BATTERY_SAVER("Battery Saver"),
    DARK_MODE("Dark Mode"),
    FOCUS_MODE("Focus Space"),
    ALARM("Alarm"),
    CALCULATOR("Calculator"),
    CAMERA("Camera"),
    STANDBY_MODE("Standby Mode"),
    CHARGING_SPACE("Charging Space"),
    SYSTEM_SETTINGS("System Settings"),
    DISPLAY_SETTINGS("Display"),
    SOUND_SETTINGS("Sound"),
    LAUNCHER_SETTINGS("NOIR Studio")
}

enum class NoirWidgetKind(val label: String) {
    CLOCK("NOIR Glass Clock"),
    WEATHER("NOIR Weather Glass"),
    SYSTEM_PULSE("NOIR System Pulse"),
    BATTERY("NOIR Battery Ring"),
    MUSIC("NOIR Music Deck"),
    QUICK_NOTE("NOIR Quick Note"),
    SHORTCUTS("NOIR Studio Shortcuts")
}

@Immutable
data class AdaptiveRenderConfig(
    val effectiveProfile: EffectiveProfile = EffectiveProfile.MEDIUM,
    val blurRadiusDp: Float = 16f,
    val surfaceAlpha: Float = 0.72f,
    val reflectionStrength: Float = 0.55f,
    val shadowElevationDp: Float = 10f,
    val enableRenderEffectBlur: Boolean = true,
    val enable3DTilt: Boolean = true,
    val animationScale: Float = 1f,
    val isBatterySaverActive: Boolean = false,
    val adaptationReason: String = "Balanced"
)

@Immutable
data class DeviceCapabilitiesSnapshot(
    val apiLevel: Int = 26,
    val totalRamMb: Long = 4096L,
    val availableRamMb: Long = 2048L,
    val memoryClassMb: Int = 256,
    val isLowRamDevice: Boolean = false,
    val cpuCores: Int = 8,
    val screenWidthPx: Int = 1080,
    val screenHeightPx: Int = 2400,
    val densityDpi: Int = 420,
    val thermalStatusLabel: String = "Nominal",
    val isSystemPowerSave: Boolean = false,
    val avgFrameTimeMs: Float = 16.6f
)

@Immutable
data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.EMERALD,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.OBSIDIAN_EMERALD,
    val customWallpaperUri: String? = null,
    val fontScale: Float = 1.0f,
    val iconSizeDp: Float = 54f,
    val iconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    val glassTransparency: Float = 0.72f,
    val blurIntensity: Float = 0.75f,
    val glassIntensity: Float = 0.80f,
    val reflectionStrength: Float = 0.65f,
    val gridColumns: Int = 4,
    val gridRows: Int = 5,
    val dockSlotCount: Int = 4,
    val showWeatherWidget: Boolean = true,
    val swipeDownAction: SwipeDownAction = SwipeDownAction.NOTIFICATION_CENTER,
    val drawerColumns: Int = 4,
    val drawerSortMode: DrawerSortMode = DrawerSortMode.ALPHABETICAL,
    val showRecentAppsInDrawer: Boolean = true,
    val hiddenPackages: Set<String> = emptySet(),
    val notificationGrouping: Boolean = true,
    val notificationPrivacyMode: Boolean = false,
    val notificationHistoryEnabled: Boolean = true,
    val highContrast: Boolean = false,
    val reducedMotion: Boolean = false,
    val disableAnimations: Boolean = false,
    val performanceMode: PerformanceMode = PerformanceMode.AUTO,
    val batterySaverEnabled: Boolean = false,
    val dynamicAdaptationEnabled: Boolean = true,
    val voiceInputEnabled: Boolean = true,
    val offlineSearchOnly: Boolean = false,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val enabledControlTiles: List<ControlTileType> = listOf(
        ControlTileType.WIFI,
        ControlTileType.BLUETOOTH,
        ControlTileType.FLASHLIGHT,
        ControlTileType.AIRPLANE_MODE,
        ControlTileType.BATTERY_SAVER,
        ControlTileType.DARK_MODE,
        ControlTileType.DISPLAY_SETTINGS,
        ControlTileType.SOUND_SETTINGS,
        ControlTileType.SYSTEM_SETTINGS,
        ControlTileType.LAUNCHER_SETTINGS
    )
)

@Immutable
data class AppShortcutEntry(
    val id: String,
    val label: String,
    val packageName: String
)

@Immutable
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val lastUsedTimeMs: Long = 0L,
    val isSystemApp: Boolean = false
)

@Immutable
sealed interface HomeItem {
    val id: String
    val spanX: Int
    val spanY: Int

    @Immutable
    data class AppShortcut(
        override val id: String,
        val packageName: String,
        val activityName: String = "",
        val label: String,
        override val spanX: Int = 1,
        override val spanY: Int = 1
    ) : HomeItem

    @Immutable
    data class Folder(
        override val id: String,
        val name: String,
        val packageNames: List<String>,
        val accentTintHex: Long = 0xFF267653,
        override val spanX: Int = 1,
        override val spanY: Int = 1
    ) : HomeItem

    @Immutable
    data class NoirWidget(
        override val id: String,
        val kind: NoirWidgetKind,
        override val spanX: Int = 4,
        override val spanY: Int = 1
    ) : HomeItem

    @Immutable
    data class AndroidWidget(
        override val id: String,
        val appWidgetId: Int,
        val providerPackage: String,
        val label: String,
        override val spanX: Int = 4,
        override val spanY: Int = 2
    ) : HomeItem
}

@Immutable
data class HomePage(
    val id: String,
    val items: List<HomeItem> = emptyList()
)

@Immutable
data class DockItem(
    val packageName: String,
    val activityName: String = "",
    val label: String
)

@Immutable
data class NotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestampMs: Long,
    val isClearable: Boolean = true
)

@Immutable
data class NotificationGroup(
    val packageName: String,
    val appName: String,
    val items: List<NotificationItem>
)

@Immutable
data class ChatMessage(
    val id: Long = 0L,
    val role: String, // "user" or "model"
    val text: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val isStreaming: Boolean = false
)

@Immutable
data class WeatherInfo(
    val temperatureC: Double,
    val conditionLabel: String,
    val locationLabel: String,
    val updatedAtMs: Long
)

sealed class ScreenRoute(val route: String) {
    data object Splash : ScreenRoute("splash")
    data object Welcome : ScreenRoute("welcome")
    data object InitialSetup : ScreenRoute("initial_setup")
    data object PermissionGuide : ScreenRoute("permission_guide")

    data object Home : ScreenRoute("home")
    data object HomeEditor : ScreenRoute("home_editor")
    data object Search : ScreenRoute("search")
    data object Assistant : ScreenRoute("assistant")
    data object CircleToSearch : ScreenRoute("circle_search")
    data object Notifications : ScreenRoute("notifications")
    data object ControlCenter : ScreenRoute("control_center")
    data object SmartHub : ScreenRoute("smart_hub")

    data object DynamicIslandEditor : ScreenRoute("studio_dynamic_island")
    data object MusicIslandEditor : ScreenRoute("studio_music_island")
    data object SuperIslandEditor : ScreenRoute("studio_super_island")
    data object StatusBarEditor : ScreenRoute("studio_status_bar")

    data object IconStudio : ScreenRoute("studio_icons")
    data object LockScreenStudio : ScreenRoute("studio_lock_screen")
    data object ClockStudio : ScreenRoute("studio_clock")
    data object WallpaperStudio : ScreenRoute("studio_wallpaper")
    data object DepthEffectEditor : ScreenRoute("studio_depth")
    data object LiquidDockEditor : ScreenRoute("studio_dock")

    data object StandbyStudio : ScreenRoute("studio_standby")
    data object StandbyExperience : ScreenRoute("experience_standby")
    data object ChargingStudio : ScreenRoute("studio_charging")
    data object ChargingExperience : ScreenRoute("experience_charging")
    data object AmbientDisplay : ScreenRoute("experience_ambient")
    data object FocusSpace : ScreenRoute("experience_focus")

    data object ControlCenterEditor : ScreenRoute("studio_control_center")
    data object WidgetStudio : ScreenRoute("studio_widgets")
    data object GestureSettings : ScreenRoute("studio_gestures")
    data object NotificationSettings : ScreenRoute("studio_notifications")

    data object ThemeGallery : ScreenRoute("studio_themes")
    data object ColorLab : ScreenRoute("studio_color_lab")
    data object TypographyStudio : ScreenRoute("studio_typography")
    data object MotionStudio : ScreenRoute("studio_motion")

    data object Settings : ScreenRoute("settings")
    data object SettingsDetail : ScreenRoute("settings/{section}") {
        fun create(section: String) = "settings/$section"
    }
}
