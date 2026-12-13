package com.example.core.model

import androidx.compose.runtime.Immutable

// ── Brand & Palette Presets (NOIR X Unified Spec) ─────────────────────────────

enum class NoirPaletteToken(val hex: Long, val label: String) {
    DEEP_BLACK(0xFF050706, "Deep Black"),
    MIDNIGHT_BLACK(0xFF080D0B, "Midnight Black"),
    FOREST_GREEN(0xFF073D2B, "Forest Green"),
    EMERALD_GREEN(0xFF00D68F, "Emerald Green"),
    GRAPHITE(0xFF232926, "Graphite"),
    SILVER(0xFFC6D0CA, "Silver"),
    SOFT_WHITE(0xFFFFFFFF, "Soft White")
}

// ── Feature 1: NOIR Dynamic Island ────────────────────────────────────────────

enum class DynamicIslandSize(val label: String) {
    COMPACT("Compact"),
    STANDARD("Standard"),
    EXPANDED("Expanded")
}

@Immutable
data class DynamicIslandConfig(
    val enabled: Boolean = true,
    val size: DynamicIslandSize = DynamicIslandSize.STANDARD,
    val transparency: Float = 0.86f,
    val accentHex: Long = 0xFF00D68F,
    val showMusic: Boolean = true,
    val showBatteryCharging: Boolean = true,
    val showTimerStopwatch: Boolean = true,
    val showAlarm: Boolean = true,
    val showNotifications: Boolean = true,
    val showConnectivity: Boolean = true,
    val tapToExpand: Boolean = true,
    val swipeToSwitchCard: Boolean = true
)

// ── Feature 2: NOIR Interactive Music Island & Visualizer ─────────────────────

enum class MusicIslandTheme(val label: String) {
    LIQUID_GLASS("Liquid Glass"),
    BLACK_EMERALD("Black Emerald"),
    ALBUM_TINT("Album Glow"),
    MINIMAL_MONO("Minimal Mono")
}

enum class VisualizerMode(val label: String) {
    WAVEFORM("Waveform"),
    EQUALIZER("Equalizer Bars"),
    CIRCULAR("Circular Halo"),
    LINEAR("Linear Pulse"),
    MINIMAL("Minimal Bar")
}

@Immutable
data class MusicIslandConfig(
    val enabled: Boolean = true,
    val theme: MusicIslandTheme = MusicIslandTheme.LIQUID_GLASS,
    val visualizerEnabled: Boolean = true,
    val visualizerMode: VisualizerMode = VisualizerMode.EQUALIZER,
    val visualizerSpeed: Float = 1.0f,
    val visualizerAccentHex: Long = 0xFF00D68F,
    val animatedAlbumArt: Boolean = true,
    val miniPlayerCompact: Boolean = false
)

// ── Feature 3: NOIR Super Island ──────────────────────────────────────────────

enum class SuperIslandLayout(val label: String) {
    STACKED_CARDS("Stacked Cards"),
    CAROUSEL("Glass Carousel"),
    MINI_DOCK("Compact Strip")
}

@Immutable
data class SuperIslandConfig(
    val enabled: Boolean = true,
    val layout: SuperIslandLayout = SuperIslandLayout.STACKED_CARDS,
    val showMusicCard: Boolean = true,
    val showChargingCard: Boolean = true,
    val showTimerCard: Boolean = true,
    val showAlarmCard: Boolean = true,
    val showNotificationsCard: Boolean = true,
    val showShortcutsRow: Boolean = true
)

// ── Feature 4: NOIR Status Bar (In-App Companion Bar) ─────────────────────────

enum class StatusBarLayout(val label: String) {
    MINIMAL("Minimal"),
    DETAILED("Detailed"),
    GLASS_PILL("Glass Pill")
}

enum class StatusBarClockFormat(val label: String) {
    FORMAT_24H("24H"),
    FORMAT_12H("12H"),
    WITH_SECONDS("24H + Sec")
}

@Immutable
data class StatusBarConfig(
    val enabled: Boolean = true,
    val layout: StatusBarLayout = StatusBarLayout.DETAILED,
    val clockFormat: StatusBarClockFormat = StatusBarClockFormat.FORMAT_24H,
    val showDate: Boolean = true,
    val showBatteryPercent: Boolean = true,
    val showWifi: Boolean = true,
    val showCellular: Boolean = true,
    val showNotificationIndicator: Boolean = true,
    val tintHex: Long = 0xFFC6D0CA,
    val bgAlpha: Float = 0.55f,
    val horizontalPaddingDp: Float = 16f
)

// ── Icon Studio (10 Styles + Per-App Overrides) ───────────────────────────────

enum class IconPackStyle(val label: String) {
    ROUNDED_SQUARE("Rounded Square"),
    SMOOTH_CURVED("Smooth Curved"),
    GLASS_3D("3D Glass"),
    MINIMAL_MONO("Minimal Mono"),
    GRADIENT("Gradient"),
    NEON("Neon Emerald"),
    GLOSSY("Glossy"),
    SOFT_SHADOW("Soft Shadow"),
    EMERALD("Emerald Pack"),
    DARK_PACK("Dark Pack")
}

@Immutable
data class IconStudioConfig(
    val style: IconPackStyle = IconPackStyle.GLASS_3D,
    val cornerRadiusFraction: Float = 0.28f,
    val bgOpacity: Float = 0.80f,
    val borderWidthDp: Float = 1.0f,
    val borderColorHex: Long = 0xFFC6D0CA,
    val shadowStrength: Float = 0.70f,
    val tintColorHex: Long = 0xFF00D68F,
    val perAppStyleOverrides: Map<String, IconPackStyle> = emptyMap()
)

// ── Lock Screen Studio (Companion Interactive Preview — 8 Clock Styles) ───────

enum class LockClockStyle(val label: String) {
    DIGITAL("Digital"),
    VERTICAL_DIGITAL("Vertical Digital"),
    HORIZONTAL("Horizontal"),
    MINIMAL("Minimal"),
    TRANSPARENT_3D("Transparent 3D"),
    OUTLINE("Outline"),
    LARGE_TYPOGRAPHY("Large Type"),
    COMPACT("Compact")
}

enum class LockAlignment(val label: String) {
    START("Left"),
    CENTER("Center"),
    END("Right")
}

enum class LockVerticalPosition(val label: String) {
    TOP("Top"),
    CENTER("Center"),
    BOTTOM("Bottom")
}

@Immutable
data class LockScreenStudioConfig(
    val clockStyle: LockClockStyle = LockClockStyle.TRANSPARENT_3D,
    val fontFamily: StudioFontFamily = StudioFontFamily.SPACE_GROTESK,
    val fontWeightLevel: Int = 600,
    val clockSizeSp: Float = 64f,
    val letterSpacingSp: Float = -1.5f,
    val position: LockVerticalPosition = LockVerticalPosition.TOP,
    val alignment: LockAlignment = LockAlignment.CENTER,
    val showWeekday: Boolean = true,
    val showMonthDay: Boolean = true,
    val useGradientColor: Boolean = true,
    val primaryColorHex: Long = 0xFFFFFFFF,
    val secondaryColorHex: Long = 0xFF00D68F,
    val clockOpacity: Float = 0.94f,
    val showWidgets: Boolean = true,
    val showBatteryWidget: Boolean = true,
    val showAlarmWidget: Boolean = true,
    val showMusicWidget: Boolean = true,
    val wallpaperBlur: Float = 0.15f,
    val wallpaperBrightness: Float = 0.85f,
    val overlayOpacity: Float = 0.35f,
    val depthSeparationEnabled: Boolean = true
)

// ── Clock Studio (7 Desktop / Cinematic Clocks) ───────────────────────────────

enum class DesktopClockStyle(val label: String) {
    LARGE_3D("Large 3D"),
    TRANSPARENT("Transparent"),
    VERTICAL("Vertical"),
    OUTLINE("Outline"),
    GLASS("Glass"),
    GRADIENT("Gradient"),
    MINIMAL("Minimal")
}

@Immutable
data class ClockStudioConfig(
    val style: DesktopClockStyle = DesktopClockStyle.GLASS,
    val showSeconds: Boolean = false,
    val clockScale: Float = 1.0f,
    val primaryHex: Long = 0xFFFFFFFF,
    val accentHex: Long = 0xFF00D68F,
    val glassOpacity: Float = 0.72f
)

// ── Depth Effect & Liquid Dock ────────────────────────────────────────────────

enum class ColorGradingPreset(val label: String, val tintHex: Long, val alpha: Float) {
    NONE("Natural", 0xFF000000, 0f),
    EMERALD_NOIR("Emerald Noir", 0xFF073D2B, 0.24f),
    SILVER_FROST("Silver Frost", 0xFFC6D0CA, 0.16f),
    DEEP_OBSIDIAN("Deep Obsidian", 0xFF050706, 0.34f),
    CYBER_MINT("Cyber Mint", 0xFF00D68F, 0.18f)
}

@Immutable
data class DepthEffectConfig(
    val enabled: Boolean = true,
    val depthIntensity: Float = 0.70f,
    val backgroundBlur: Float = 0.22f,
    val parallaxEnabled: Boolean = true,
    val lightingGlowStrength: Float = 0.65f,
    val colorGrading: ColorGradingPreset = ColorGradingPreset.EMERALD_NOIR
)

enum class LiquidDockStyle(val label: String) {
    LIQUID("Liquid"),
    TRANSPARENT("Transparent"),
    GLASS("Glass"),
    MINIMAL("Minimal"),
    FLOATING("Floating"),
    ROUNDED("Rounded")
}

@Immutable
data class LiquidDockConfig(
    val style: LiquidDockStyle = LiquidDockStyle.LIQUID,
    val heightDp: Float = 72f,
    val widthFraction: Float = 0.92f,
    val iconSpacingDp: Float = 10f,
    val bgOpacity: Float = 0.76f,
    val reflectionsEnabled: Boolean = true,
    val floatingAnimation: Boolean = true
)

// ── Standby, Charging & Ambient ───────────────────────────────────────────────

enum class StandbyStyle(val label: String) {
    DIGITAL("Digital"),
    ANALOG("Analog"),
    VERTICAL("Vertical"),
    MINIMAL("Minimal"),
    CALENDAR("Calendar"),
    WEATHER("Weather"),
    MUSIC("Music"),
    BATTERY("Battery"),
    PHOTO("Photo Frame")
}

enum class StandbyOrientation(val label: String) {
    AUTO("Auto"),
    LANDSCAPE("Landscape"),
    PORTRAIT("Portrait")
}

@Immutable
data class StandbyConfig(
    val style: StandbyStyle = StandbyStyle.DIGITAL,
    val nightModeRedTint: Boolean = false,
    val orientation: StandbyOrientation = StandbyOrientation.AUTO,
    val showChargingInfo: Boolean = true,
    val antiBurnInShift: Boolean = true
)

enum class ChargingRingStyle(val label: String) {
    EMERALD_RING("Emerald Ring"),
    LIQUID_PULSE("Liquid Pulse"),
    MINIMAL_PILL("Minimal Pill"),
    CINEMATIC_WAVE("Cinematic Wave")
}

@Immutable
data class ChargingConfig(
    val style: ChargingRingStyle = ChargingRingStyle.EMERALD_RING,
    val showVoltageAndTemp: Boolean = true,
    val fullChargeHighlight: Boolean = true,
    val minimalMode: Boolean = false
)

// ── Gestures, Control Center, Widgets, Focus, Notifications ───────────────────

enum class GestureAction(val label: String) {
    NONE("Disabled"),
    APP_DRAWER("Open App Drawer"),
    SEARCH("NOIR Smart Search"),
    NOTIFICATION_CENTER("Notification Center"),
    CONTROL_CENTER("Control Center"),
    SMART_HUB("NOIR Smart Hub"),
    ASSISTANT("NOIR Assistant"),
    CIRCLE_SEARCH("Circle to Search"),
    AMBIENT_DISPLAY("NOIR Ambient Display"),
    STANDBY_MODE("Standby Experience"),
    FOCUS_SPACE("Toggle Focus Space"),
    HOME_EDITOR("Open Home Editor")
}

@Immutable
data class GestureConfig(
    val enabled: Boolean = true,
    val sensitivity: Float = 1.0f,
    val doubleTapAction: GestureAction = GestureAction.AMBIENT_DISPLAY,
    val swipeUpAction: GestureAction = GestureAction.APP_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.NOTIFICATION_CENTER,
    val longPressAction: GestureAction = GestureAction.HOME_EDITOR
)

enum class TileSizeOption(val label: String, val heightDp: Float) {
    COMPACT("Compact", 58f),
    STANDARD("Standard", 70f),
    LARGE("Large", 86f)
}

@Immutable
data class ControlCenterStudioConfig(
    val tileSize: TileSizeOption = TileSizeOption.STANDARD,
    val activeColorHex: Long = 0xFF00D68F,
    val inactiveOpacity: Float = 0.68f,
    val showExpandableMusicPanel: Boolean = true,
    val pinnedAppPackages: List<String> = emptyList()
)

@Immutable
data class WidgetStudioConfig(
    val bgOpacity: Float = 0.72f,
    val borderOpacity: Float = 0.45f,
    val shadowDp: Float = 10f,
    val cornerRadiusDp: Float = 26f,
    val textScale: Float = 1.0f,
    val accentHex: Long = 0xFF00D68F,
    val quickNoteText: String = "Stay focused. Build with clarity."
)

@Immutable
data class FocusSpaceConfig(
    val enabled: Boolean = false,
    val activeProfileName: String = "Deep Focus",
    val dimWallpaper: Boolean = true,
    val reduceMotionInFocus: Boolean = true,
    val hideNotificationBadges: Boolean = true,
    val allowedPackages: Set<String> = emptySet()
)

enum class NotificationLayoutStyle(val label: String) {
    STACKED("Stacked"),
    GROUPED("Grouped"),
    EXPANDABLE("Expandable")
}

@Immutable
data class NotificationStudioConfig(
    val islandBannerEnabled: Boolean = true,
    val layoutStyle: NotificationLayoutStyle = NotificationLayoutStyle.GROUPED,
    val cardOpacity: Float = 0.80f,
    val highlightHex: Long = 0xFF00D68F,
    val showTimestamps: Boolean = true
)

// ── Theme Engine, Color Lab, Typography, Motion & Profiles ────────────────────

enum class StudioFontFamily(val label: String) {
    SPACE_GROTESK("Space Grotesk"),
    PLUS_JAKARTA("Plus Jakarta"),
    JETBRAINS_MONO("JetBrains Mono"),
    SYSTEM("System Sans")
}

@Immutable
data class ColorLabConfig(
    val enabled: Boolean = false,
    val useGradientAccent: Boolean = true,
    val primaryAccentHex: Long = 0xFF00D68F,
    val secondaryAccentHex: Long = 0xFF073D2B,
    val backgroundHex: Long = 0xFF080D0B,
    val surfaceHex: Long = 0xFF0E1713,
    val textHex: Long = 0xFFFFFFFF,
    val highlightHex: Long = 0xFFC6D0CA,
    val surfaceTransparency: Float = 0.74f
)

@Immutable
data class TypographyConfig(
    val fontFamily: StudioFontFamily = StudioFontFamily.SPACE_GROTESK,
    val weightLevel: Int = 500,
    val letterSpacingSp: Float = 0f,
    val lineHeightScale: Float = 1.0f
)

@Immutable
data class MotionConfig(
    val transitionSpeed: Float = 1.0f,
    val animationIntensity: Float = 0.85f,
    val openCloseAnimEnabled: Boolean = true,
    val floatingEffectsEnabled: Boolean = true,
    val glassRippleEnabled: Boolean = true
)

@Immutable
data class NoirCustomTheme(
    val id: String,
    val name: String,
    val isBuiltIn: Boolean = false,
    val darkMode: Boolean = true,
    val accentHex: Long = 0xFF00D68F,
    val deepBgHex: Long = 0xFF050706,
    val surfaceHex: Long = 0xFF080D0B,
    val highlightHex: Long = 0xFFC6D0CA,
    val iconStyle: IconPackStyle = IconPackStyle.GLASS_3D,
    val dockStyle: LiquidDockStyle = LiquidDockStyle.LIQUID,
    val blurIntensity: Float = 0.75f,
    val glassTransparency: Float = 0.74f
)

enum class NoirProfileKind(val label: String, val subtitle: String) {
    MIDNIGHT("Midnight", "Pure Obsidian glass with crisp silver contrast"),
    EMERALD("Emerald", "NOIR X signature forest & emerald illumination"),
    MINIMAL("Minimal", "Distraction-free ultra-clean typography & surfaces"),
    CINEMATIC("Cinematic", "Deep blur, specular glow & animated music island"),
    GAMING("Gaming", "High-contrast dark surfaces & zero-distraction focus"),
    BATTERY_SAVER("Battery Saver", "Low blur & motion for maximum battery endurance")
}

@Immutable
data class NoirCustomProfile(
    val id: String,
    val name: String,
    val kind: NoirProfileKind = NoirProfileKind.EMERALD,
    val isBuiltIn: Boolean = false,
    val themeId: String = "theme_black_emerald",
    val islandEnabled: Boolean = true,
    val musicIslandEnabled: Boolean = true,
    val statusBarEnabled: Boolean = true,
    val batterySaver: Boolean = false
)

// ── Aggregate Studio Config ───────────────────────────────────────────────────

@Immutable
data class NoirStudioConfig(
    val onboardingCompleted: Boolean = false,
    val simpleUseMode: Boolean = false,
    val activeThemeId: String = "theme_black_emerald",
    val activeProfileId: String = "profile_emerald",
    val dynamicIsland: DynamicIslandConfig = DynamicIslandConfig(),
    val musicIsland: MusicIslandConfig = MusicIslandConfig(),
    val superIsland: SuperIslandConfig = SuperIslandConfig(),
    val statusBar: StatusBarConfig = StatusBarConfig(),
    val iconStudio: IconStudioConfig = IconStudioConfig(),
    val lockScreen: LockScreenStudioConfig = LockScreenStudioConfig(),
    val clockStudio: ClockStudioConfig = ClockStudioConfig(),
    val depthEffect: DepthEffectConfig = DepthEffectConfig(),
    val liquidDock: LiquidDockConfig = LiquidDockConfig(),
    val standby: StandbyConfig = StandbyConfig(),
    val charging: ChargingConfig = ChargingConfig(),
    val gestures: GestureConfig = GestureConfig(),
    val controlStudio: ControlCenterStudioConfig = ControlCenterStudioConfig(),
    val widgetStudio: WidgetStudioConfig = WidgetStudioConfig(),
    val focusSpace: FocusSpaceConfig = FocusSpaceConfig(),
    val notificationStudio: NotificationStudioConfig = NotificationStudioConfig(),
    val colorLab: ColorLabConfig = ColorLabConfig(),
    val typography: TypographyConfig = TypographyConfig(),
    val motion: MotionConfig = MotionConfig()
)
