package com.example.storage

import com.example.core.model.*
import org.json.JSONArray
import org.json.JSONObject

object NoirStudioDefaults {
    val builtInThemes: List<NoirCustomTheme> = listOf(
        NoirCustomTheme(
            id = "theme_black_emerald",
            name = "Black Emerald",
            isBuiltIn = true,
            darkMode = true,
            accentHex = 0xFF00D68F,
            deepBgHex = 0xFF050706,
            surfaceHex = 0xFF080D0B,
            highlightHex = 0xFFC6D0CA,
            iconStyle = IconPackStyle.GLASS_3D,
            dockStyle = LiquidDockStyle.LIQUID,
            blurIntensity = 0.78f,
            glassTransparency = 0.74f
        ),
        NoirCustomTheme(
            id = "theme_midnight",
            name = "Midnight Obsidian",
            isBuiltIn = true,
            darkMode = true,
            accentHex = 0xFF267653,
            deepBgHex = 0xFF050706,
            surfaceHex = 0xFF0B0E0D,
            highlightHex = 0xFFC6D0CA,
            iconStyle = IconPackStyle.DARK_PACK,
            dockStyle = LiquidDockStyle.GLASS,
            blurIntensity = 0.72f,
            glassTransparency = 0.78f
        ),
        NoirCustomTheme(
            id = "theme_forest",
            name = "Deep Forest",
            isBuiltIn = true,
            darkMode = true,
            accentHex = 0xFF073D2B,
            deepBgHex = 0xFF040907,
            surfaceHex = 0xFF091611,
            highlightHex = 0xFFA9C9B8,
            iconStyle = IconPackStyle.EMERALD,
            dockStyle = LiquidDockStyle.FLOATING,
            blurIntensity = 0.76f,
            glassTransparency = 0.72f
        ),
        NoirCustomTheme(
            id = "theme_silver",
            name = "Silver Frost",
            isBuiltIn = true,
            darkMode = false,
            accentHex = 0xFF073D2B,
            deepBgHex = 0xFFD9E3DD,
            surfaceHex = 0xFFF2F6F4,
            highlightHex = 0xFF080D0B,
            iconStyle = IconPackStyle.SMOOTH_CURVED,
            dockStyle = LiquidDockStyle.ROUNDED,
            blurIntensity = 0.65f,
            glassTransparency = 0.82f
        ),
        NoirCustomTheme(
            id = "theme_glass",
            name = "Liquid Glass",
            isBuiltIn = true,
            darkMode = true,
            accentHex = 0xFF00D68F,
            deepBgHex = 0xFF060B09,
            surfaceHex = 0xFF0F1B17,
            highlightHex = 0xFFFFFFFF,
            iconStyle = IconPackStyle.GLOSSY,
            dockStyle = LiquidDockStyle.TRANSPARENT,
            blurIntensity = 0.90f,
            glassTransparency = 0.64f
        ),
        NoirCustomTheme(
            id = "theme_minimal",
            name = "Minimal Graphite",
            isBuiltIn = true,
            darkMode = true,
            accentHex = 0xFFC6D0CA,
            deepBgHex = 0xFF070808,
            surfaceHex = 0xFF141716,
            highlightHex = 0xFFFFFFFF,
            iconStyle = IconPackStyle.MINIMAL_MONO,
            dockStyle = LiquidDockStyle.MINIMAL,
            blurIntensity = 0.35f,
            glassTransparency = 0.84f
        )
    )

    val builtInProfiles: List<NoirCustomProfile> = listOf(
        NoirCustomProfile(
            id = "profile_emerald",
            name = "Emerald",
            kind = NoirProfileKind.EMERALD,
            isBuiltIn = true,
            themeId = "theme_black_emerald",
            islandEnabled = true,
            musicIslandEnabled = true,
            statusBarEnabled = true,
            batterySaver = false
        ),
        NoirCustomProfile(
            id = "profile_midnight",
            name = "Midnight",
            kind = NoirProfileKind.MIDNIGHT,
            isBuiltIn = true,
            themeId = "theme_midnight",
            islandEnabled = true,
            musicIslandEnabled = true,
            statusBarEnabled = true,
            batterySaver = false
        ),
        NoirCustomProfile(
            id = "profile_minimal",
            name = "Minimal",
            kind = NoirProfileKind.MINIMAL,
            isBuiltIn = true,
            themeId = "theme_minimal",
            islandEnabled = true,
            musicIslandEnabled = false,
            statusBarEnabled = true,
            batterySaver = false
        ),
        NoirCustomProfile(
            id = "profile_cinematic",
            name = "Cinematic",
            kind = NoirProfileKind.CINEMATIC,
            isBuiltIn = true,
            themeId = "theme_glass",
            islandEnabled = true,
            musicIslandEnabled = true,
            statusBarEnabled = true,
            batterySaver = false
        ),
        NoirCustomProfile(
            id = "profile_gaming",
            name = "Gaming",
            kind = NoirProfileKind.GAMING,
            isBuiltIn = true,
            themeId = "theme_black_emerald",
            islandEnabled = true,
            musicIslandEnabled = false,
            statusBarEnabled = true,
            batterySaver = false
        ),
        NoirCustomProfile(
            id = "profile_battery_saver",
            name = "Battery Saver",
            kind = NoirProfileKind.BATTERY_SAVER,
            isBuiltIn = true,
            themeId = "theme_minimal",
            islandEnabled = false,
            musicIslandEnabled = false,
            statusBarEnabled = true,
            batterySaver = true
        )
    )
}

object NoirStudioSerializer {

    fun serializeStudioConfig(c: NoirStudioConfig): JSONObject = JSONObject().apply {
        put("onboardingCompleted", c.onboardingCompleted)
        put("simpleUseMode", c.simpleUseMode)
        put("activeThemeId", c.activeThemeId)
        put("activeProfileId", c.activeProfileId)

        put("dynamicIsland", JSONObject().apply {
            val d = c.dynamicIsland
            put("enabled", d.enabled)
            put("size", d.size.name)
            put("transparency", d.transparency.toDouble())
            put("accentHex", d.accentHex)
            put("showMusic", d.showMusic)
            put("showBatteryCharging", d.showBatteryCharging)
            put("showTimerStopwatch", d.showTimerStopwatch)
            put("showAlarm", d.showAlarm)
            put("showNotifications", d.showNotifications)
            put("showConnectivity", d.showConnectivity)
            put("tapToExpand", d.tapToExpand)
            put("swipeToSwitchCard", d.swipeToSwitchCard)
        })

        put("musicIsland", JSONObject().apply {
            val m = c.musicIsland
            put("enabled", m.enabled)
            put("theme", m.theme.name)
            put("visualizerEnabled", m.visualizerEnabled)
            put("visualizerMode", m.visualizerMode.name)
            put("visualizerSpeed", m.visualizerSpeed.toDouble())
            put("visualizerAccentHex", m.visualizerAccentHex)
            put("animatedAlbumArt", m.animatedAlbumArt)
            put("miniPlayerCompact", m.miniPlayerCompact)
        })

        put("superIsland", JSONObject().apply {
            val s = c.superIsland
            put("enabled", s.enabled)
            put("layout", s.layout.name)
            put("showMusicCard", s.showMusicCard)
            put("showChargingCard", s.showChargingCard)
            put("showTimerCard", s.showTimerCard)
            put("showAlarmCard", s.showAlarmCard)
            put("showNotificationsCard", s.showNotificationsCard)
            put("showShortcutsRow", s.showShortcutsRow)
        })

        put("statusBar", JSONObject().apply {
            val b = c.statusBar
            put("enabled", b.enabled)
            put("layout", b.layout.name)
            put("clockFormat", b.clockFormat.name)
            put("showDate", b.showDate)
            put("showBatteryPercent", b.showBatteryPercent)
            put("showWifi", b.showWifi)
            put("showCellular", b.showCellular)
            put("showNotificationIndicator", b.showNotificationIndicator)
            put("tintHex", b.tintHex)
            put("bgAlpha", b.bgAlpha.toDouble())
            put("horizontalPaddingDp", b.horizontalPaddingDp.toDouble())
        })

        put("iconStudio", JSONObject().apply {
            val i = c.iconStudio
            put("style", i.style.name)
            put("cornerRadiusFraction", i.cornerRadiusFraction.toDouble())
            put("bgOpacity", i.bgOpacity.toDouble())
            put("borderWidthDp", i.borderWidthDp.toDouble())
            put("borderColorHex", i.borderColorHex)
            put("shadowStrength", i.shadowStrength.toDouble())
            put("tintColorHex", i.tintColorHex)
            put("overrides", JSONObject().apply {
                i.perAppStyleOverrides.forEach { (pkg, style) -> put(pkg, style.name) }
            })
        })

        put("lockScreen", JSONObject().apply {
            val l = c.lockScreen
            put("clockStyle", l.clockStyle.name)
            put("fontFamily", l.fontFamily.name)
            put("fontWeightLevel", l.fontWeightLevel)
            put("clockSizeSp", l.clockSizeSp.toDouble())
            put("letterSpacingSp", l.letterSpacingSp.toDouble())
            put("position", l.position.name)
            put("alignment", l.alignment.name)
            put("showWeekday", l.showWeekday)
            put("showMonthDay", l.showMonthDay)
            put("useGradientColor", l.useGradientColor)
            put("primaryColorHex", l.primaryColorHex)
            put("secondaryColorHex", l.secondaryColorHex)
            put("clockOpacity", l.clockOpacity.toDouble())
            put("showWidgets", l.showWidgets)
            put("showBatteryWidget", l.showBatteryWidget)
            put("showAlarmWidget", l.showAlarmWidget)
            put("showMusicWidget", l.showMusicWidget)
            put("wallpaperBlur", l.wallpaperBlur.toDouble())
            put("wallpaperBrightness", l.wallpaperBrightness.toDouble())
            put("overlayOpacity", l.overlayOpacity.toDouble())
            put("depthSeparationEnabled", l.depthSeparationEnabled)
        })

        put("clockStudio", JSONObject().apply {
            val cs = c.clockStudio
            put("style", cs.style.name)
            put("showSeconds", cs.showSeconds)
            put("clockScale", cs.clockScale.toDouble())
            put("primaryHex", cs.primaryHex)
            put("accentHex", cs.accentHex)
            put("glassOpacity", cs.glassOpacity.toDouble())
        })

        put("depthEffect", JSONObject().apply {
            val de = c.depthEffect
            put("enabled", de.enabled)
            put("depthIntensity", de.depthIntensity.toDouble())
            put("backgroundBlur", de.backgroundBlur.toDouble())
            put("parallaxEnabled", de.parallaxEnabled)
            put("lightingGlowStrength", de.lightingGlowStrength.toDouble())
            put("colorGrading", de.colorGrading.name)
        })

        put("liquidDock", JSONObject().apply {
            val ld = c.liquidDock
            put("style", ld.style.name)
            put("heightDp", ld.heightDp.toDouble())
            put("widthFraction", ld.widthFraction.toDouble())
            put("iconSpacingDp", ld.iconSpacingDp.toDouble())
            put("bgOpacity", ld.bgOpacity.toDouble())
            put("reflectionsEnabled", ld.reflectionsEnabled)
            put("floatingAnimation", ld.floatingAnimation)
        })

        put("standby", JSONObject().apply {
            val st = c.standby
            put("style", st.style.name)
            put("nightModeRedTint", st.nightModeRedTint)
            put("orientation", st.orientation.name)
            put("showChargingInfo", st.showChargingInfo)
            put("antiBurnInShift", st.antiBurnInShift)
        })

        put("charging", JSONObject().apply {
            val ch = c.charging
            put("style", ch.style.name)
            put("showVoltageAndTemp", ch.showVoltageAndTemp)
            put("fullChargeHighlight", ch.fullChargeHighlight)
            put("minimalMode", ch.minimalMode)
        })

        put("gestures", JSONObject().apply {
            val g = c.gestures
            put("enabled", g.enabled)
            put("sensitivity", g.sensitivity.toDouble())
            put("doubleTapAction", g.doubleTapAction.name)
            put("swipeUpAction", g.swipeUpAction.name)
            put("swipeDownAction", g.swipeDownAction.name)
            put("longPressAction", g.longPressAction.name)
        })

        put("controlStudio", JSONObject().apply {
            val cc = c.controlStudio
            put("tileSize", cc.tileSize.name)
            put("activeColorHex", cc.activeColorHex)
            put("inactiveOpacity", cc.inactiveOpacity.toDouble())
            put("showExpandableMusicPanel", cc.showExpandableMusicPanel)
            put("pinnedAppPackages", JSONArray(cc.pinnedAppPackages))
        })

        put("widgetStudio", JSONObject().apply {
            val ws = c.widgetStudio
            put("bgOpacity", ws.bgOpacity.toDouble())
            put("borderOpacity", ws.borderOpacity.toDouble())
            put("shadowDp", ws.shadowDp.toDouble())
            put("cornerRadiusDp", ws.cornerRadiusDp.toDouble())
            put("textScale", ws.textScale.toDouble())
            put("accentHex", ws.accentHex)
            put("quickNoteText", ws.quickNoteText)
        })

        put("focusSpace", JSONObject().apply {
            val fs = c.focusSpace
            put("enabled", fs.enabled)
            put("activeProfileName", fs.activeProfileName)
            put("dimWallpaper", fs.dimWallpaper)
            put("reduceMotionInFocus", fs.reduceMotionInFocus)
            put("hideNotificationBadges", fs.hideNotificationBadges)
            put("allowedPackages", JSONArray(fs.allowedPackages.toList()))
        })

        put("notificationStudio", JSONObject().apply {
            val ns = c.notificationStudio
            put("islandBannerEnabled", ns.islandBannerEnabled)
            put("layoutStyle", ns.layoutStyle.name)
            put("cardOpacity", ns.cardOpacity.toDouble())
            put("highlightHex", ns.highlightHex)
            put("showTimestamps", ns.showTimestamps)
        })

        put("colorLab", JSONObject().apply {
            val cl = c.colorLab
            put("enabled", cl.enabled)
            put("useGradientAccent", cl.useGradientAccent)
            put("primaryAccentHex", cl.primaryAccentHex)
            put("secondaryAccentHex", cl.secondaryAccentHex)
            put("backgroundHex", cl.backgroundHex)
            put("surfaceHex", cl.surfaceHex)
            put("textHex", cl.textHex)
            put("highlightHex", cl.highlightHex)
            put("surfaceTransparency", cl.surfaceTransparency.toDouble())
        })

        put("typography", JSONObject().apply {
            val ty = c.typography
            put("fontFamily", ty.fontFamily.name)
            put("weightLevel", ty.weightLevel)
            put("letterSpacingSp", ty.letterSpacingSp.toDouble())
            put("lineHeightScale", ty.lineHeightScale.toDouble())
        })

        put("motion", JSONObject().apply {
            val mo = c.motion
            put("transitionSpeed", mo.transitionSpeed.toDouble())
            put("animationIntensity", mo.animationIntensity.toDouble())
            put("openCloseAnimEnabled", mo.openCloseAnimEnabled)
            put("floatingEffectsEnabled", mo.floatingEffectsEnabled)
            put("glassRippleEnabled", mo.glassRippleEnabled)
        })
    }

    fun parseStudioConfig(raw: String?): NoirStudioConfig {
        if (raw.isNullOrBlank()) return NoirStudioConfig()
        return try {
            val o = JSONObject(raw)
            val def = NoirStudioConfig()
            val dObj = o.optJSONObject("dynamicIsland") ?: JSONObject()
            val mObj = o.optJSONObject("musicIsland") ?: JSONObject()
            val sObj = o.optJSONObject("superIsland") ?: JSONObject()
            val bObj = o.optJSONObject("statusBar") ?: JSONObject()
            val iObj = o.optJSONObject("iconStudio") ?: JSONObject()
            val lObj = o.optJSONObject("lockScreen") ?: JSONObject()
            val csObj = o.optJSONObject("clockStudio") ?: JSONObject()
            val deObj = o.optJSONObject("depthEffect") ?: JSONObject()
            val ldObj = o.optJSONObject("liquidDock") ?: JSONObject()
            val stObj = o.optJSONObject("standby") ?: JSONObject()
            val chObj = o.optJSONObject("charging") ?: JSONObject()
            val gObj = o.optJSONObject("gestures") ?: JSONObject()
            val ccObj = o.optJSONObject("controlStudio") ?: JSONObject()
            val wsObj = o.optJSONObject("widgetStudio") ?: JSONObject()
            val fsObj = o.optJSONObject("focusSpace") ?: JSONObject()
            val nsObj = o.optJSONObject("notificationStudio") ?: JSONObject()
            val clObj = o.optJSONObject("colorLab") ?: JSONObject()
            val tyObj = o.optJSONObject("typography") ?: JSONObject()
            val moObj = o.optJSONObject("motion") ?: JSONObject()

            val overridesMap = mutableMapOf<String, IconPackStyle>()
            iObj.optJSONObject("overrides")?.let { ov ->
                ov.keys().forEach { key ->
                    runCatching { IconPackStyle.valueOf(ov.getString(key)) }.getOrNull()?.let {
                        overridesMap[key] = it
                    }
                }
            }

            NoirStudioConfig(
                onboardingCompleted = o.optBoolean("onboardingCompleted", def.onboardingCompleted),
                simpleUseMode = o.optBoolean("simpleUseMode", def.simpleUseMode),
                activeThemeId = o.optString("activeThemeId", def.activeThemeId),
                activeProfileId = o.optString("activeProfileId", def.activeProfileId),
                dynamicIsland = DynamicIslandConfig(
                    enabled = dObj.optBoolean("enabled", def.dynamicIsland.enabled),
                    size = enumVal(dObj.optString("size"), def.dynamicIsland.size),
                    transparency = dObj.optDouble("transparency", def.dynamicIsland.transparency.toDouble()).toFloat().coerceIn(0.45f, 0.98f),
                    accentHex = dObj.optLong("accentHex", def.dynamicIsland.accentHex),
                    showMusic = dObj.optBoolean("showMusic", def.dynamicIsland.showMusic),
                    showBatteryCharging = dObj.optBoolean("showBatteryCharging", def.dynamicIsland.showBatteryCharging),
                    showTimerStopwatch = dObj.optBoolean("showTimerStopwatch", def.dynamicIsland.showTimerStopwatch),
                    showAlarm = dObj.optBoolean("showAlarm", def.dynamicIsland.showAlarm),
                    showNotifications = dObj.optBoolean("showNotifications", def.dynamicIsland.showNotifications),
                    showConnectivity = dObj.optBoolean("showConnectivity", def.dynamicIsland.showConnectivity),
                    tapToExpand = dObj.optBoolean("tapToExpand", def.dynamicIsland.tapToExpand),
                    swipeToSwitchCard = dObj.optBoolean("swipeToSwitchCard", def.dynamicIsland.swipeToSwitchCard)
                ),
                musicIsland = MusicIslandConfig(
                    enabled = mObj.optBoolean("enabled", def.musicIsland.enabled),
                    theme = enumVal(mObj.optString("theme"), def.musicIsland.theme),
                    visualizerEnabled = mObj.optBoolean("visualizerEnabled", def.musicIsland.visualizerEnabled),
                    visualizerMode = enumVal(mObj.optString("visualizerMode"), def.musicIsland.visualizerMode),
                    visualizerSpeed = mObj.optDouble("visualizerSpeed", def.musicIsland.visualizerSpeed.toDouble()).toFloat().coerceIn(0.4f, 2f),
                    visualizerAccentHex = mObj.optLong("visualizerAccentHex", def.musicIsland.visualizerAccentHex),
                    animatedAlbumArt = mObj.optBoolean("animatedAlbumArt", def.musicIsland.animatedAlbumArt),
                    miniPlayerCompact = mObj.optBoolean("miniPlayerCompact", def.musicIsland.miniPlayerCompact)
                ),
                superIsland = SuperIslandConfig(
                    enabled = sObj.optBoolean("enabled", def.superIsland.enabled),
                    layout = enumVal(sObj.optString("layout"), def.superIsland.layout),
                    showMusicCard = sObj.optBoolean("showMusicCard", def.superIsland.showMusicCard),
                    showChargingCard = sObj.optBoolean("showChargingCard", def.superIsland.showChargingCard),
                    showTimerCard = sObj.optBoolean("showTimerCard", def.superIsland.showTimerCard),
                    showAlarmCard = sObj.optBoolean("showAlarmCard", def.superIsland.showAlarmCard),
                    showNotificationsCard = sObj.optBoolean("showNotificationsCard", def.superIsland.showNotificationsCard),
                    showShortcutsRow = sObj.optBoolean("showShortcutsRow", def.superIsland.showShortcutsRow)
                ),
                statusBar = StatusBarConfig(
                    enabled = bObj.optBoolean("enabled", def.statusBar.enabled),
                    layout = enumVal(bObj.optString("layout"), def.statusBar.layout),
                    clockFormat = enumVal(bObj.optString("clockFormat"), def.statusBar.clockFormat),
                    showDate = bObj.optBoolean("showDate", def.statusBar.showDate),
                    showBatteryPercent = bObj.optBoolean("showBatteryPercent", def.statusBar.showBatteryPercent),
                    showWifi = bObj.optBoolean("showWifi", def.statusBar.showWifi),
                    showCellular = bObj.optBoolean("showCellular", def.statusBar.showCellular),
                    showNotificationIndicator = bObj.optBoolean("showNotificationIndicator", def.statusBar.showNotificationIndicator),
                    tintHex = bObj.optLong("tintHex", def.statusBar.tintHex),
                    bgAlpha = bObj.optDouble("bgAlpha", def.statusBar.bgAlpha.toDouble()).toFloat().coerceIn(0.15f, 0.95f),
                    horizontalPaddingDp = bObj.optDouble("horizontalPaddingDp", def.statusBar.horizontalPaddingDp.toDouble()).toFloat().coerceIn(8f, 28f)
                ),
                iconStudio = IconStudioConfig(
                    style = enumVal(iObj.optString("style"), def.iconStudio.style),
                    cornerRadiusFraction = iObj.optDouble("cornerRadiusFraction", def.iconStudio.cornerRadiusFraction.toDouble()).toFloat().coerceIn(0.08f, 0.50f),
                    bgOpacity = iObj.optDouble("bgOpacity", def.iconStudio.bgOpacity.toDouble()).toFloat().coerceIn(0.25f, 1f),
                    borderWidthDp = iObj.optDouble("borderWidthDp", def.iconStudio.borderWidthDp.toDouble()).toFloat().coerceIn(0f, 3f),
                    borderColorHex = iObj.optLong("borderColorHex", def.iconStudio.borderColorHex),
                    shadowStrength = iObj.optDouble("shadowStrength", def.iconStudio.shadowStrength.toDouble()).toFloat().coerceIn(0f, 1f),
                    tintColorHex = iObj.optLong("tintColorHex", def.iconStudio.tintColorHex),
                    perAppStyleOverrides = overridesMap
                ),
                lockScreen = LockScreenStudioConfig(
                    clockStyle = enumVal(lObj.optString("clockStyle"), def.lockScreen.clockStyle),
                    fontFamily = enumVal(lObj.optString("fontFamily"), def.lockScreen.fontFamily),
                    fontWeightLevel = lObj.optInt("fontWeightLevel", def.lockScreen.fontWeightLevel).coerceIn(300, 800),
                    clockSizeSp = lObj.optDouble("clockSizeSp", def.lockScreen.clockSizeSp.toDouble()).toFloat().coerceIn(32f, 96f),
                    letterSpacingSp = lObj.optDouble("letterSpacingSp", def.lockScreen.letterSpacingSp.toDouble()).toFloat().coerceIn(-3f, 8f),
                    position = enumVal(lObj.optString("position"), def.lockScreen.position),
                    alignment = enumVal(lObj.optString("alignment"), def.lockScreen.alignment),
                    showWeekday = lObj.optBoolean("showWeekday", def.lockScreen.showWeekday),
                    showMonthDay = lObj.optBoolean("showMonthDay", def.lockScreen.showMonthDay),
                    useGradientColor = lObj.optBoolean("useGradientColor", def.lockScreen.useGradientColor),
                    primaryColorHex = lObj.optLong("primaryColorHex", def.lockScreen.primaryColorHex),
                    secondaryColorHex = lObj.optLong("secondaryColorHex", def.lockScreen.secondaryColorHex),
                    clockOpacity = lObj.optDouble("clockOpacity", def.lockScreen.clockOpacity.toDouble()).toFloat().coerceIn(0.25f, 1f),
                    showWidgets = lObj.optBoolean("showWidgets", def.lockScreen.showWidgets),
                    showBatteryWidget = lObj.optBoolean("showBatteryWidget", def.lockScreen.showBatteryWidget),
                    showAlarmWidget = lObj.optBoolean("showAlarmWidget", def.lockScreen.showAlarmWidget),
                    showMusicWidget = lObj.optBoolean("showMusicWidget", def.lockScreen.showMusicWidget),
                    wallpaperBlur = lObj.optDouble("wallpaperBlur", def.lockScreen.wallpaperBlur.toDouble()).toFloat().coerceIn(0f, 1f),
                    wallpaperBrightness = lObj.optDouble("wallpaperBrightness", def.lockScreen.wallpaperBrightness.toDouble()).toFloat().coerceIn(0.35f, 1.2f),
                    overlayOpacity = lObj.optDouble("overlayOpacity", def.lockScreen.overlayOpacity.toDouble()).toFloat().coerceIn(0f, 0.85f),
                    depthSeparationEnabled = lObj.optBoolean("depthSeparationEnabled", def.lockScreen.depthSeparationEnabled)
                ),
                clockStudio = ClockStudioConfig(
                    style = enumVal(csObj.optString("style"), def.clockStudio.style),
                    showSeconds = csObj.optBoolean("showSeconds", def.clockStudio.showSeconds),
                    clockScale = csObj.optDouble("clockScale", def.clockStudio.clockScale.toDouble()).toFloat().coerceIn(0.75f, 1.35f),
                    primaryHex = csObj.optLong("primaryHex", def.clockStudio.primaryHex),
                    accentHex = csObj.optLong("accentHex", def.clockStudio.accentHex),
                    glassOpacity = csObj.optDouble("glassOpacity", def.clockStudio.glassOpacity.toDouble()).toFloat().coerceIn(0.3f, 0.96f)
                ),
                depthEffect = DepthEffectConfig(
                    enabled = deObj.optBoolean("enabled", def.depthEffect.enabled),
                    depthIntensity = deObj.optDouble("depthIntensity", def.depthEffect.depthIntensity.toDouble()).toFloat().coerceIn(0f, 1f),
                    backgroundBlur = deObj.optDouble("backgroundBlur", def.depthEffect.backgroundBlur.toDouble()).toFloat().coerceIn(0f, 1f),
                    parallaxEnabled = deObj.optBoolean("parallaxEnabled", def.depthEffect.parallaxEnabled),
                    lightingGlowStrength = deObj.optDouble("lightingGlowStrength", def.depthEffect.lightingGlowStrength.toDouble()).toFloat().coerceIn(0f, 1f),
                    colorGrading = enumVal(deObj.optString("colorGrading"), def.depthEffect.colorGrading)
                ),
                liquidDock = LiquidDockConfig(
                    style = enumVal(ldObj.optString("style"), def.liquidDock.style),
                    heightDp = ldObj.optDouble("heightDp", def.liquidDock.heightDp.toDouble()).toFloat().coerceIn(58f, 92f),
                    widthFraction = ldObj.optDouble("widthFraction", def.liquidDock.widthFraction.toDouble()).toFloat().coerceIn(0.76f, 0.98f),
                    iconSpacingDp = ldObj.optDouble("iconSpacingDp", def.liquidDock.iconSpacingDp.toDouble()).toFloat().coerceIn(4f, 22f),
                    bgOpacity = ldObj.optDouble("bgOpacity", def.liquidDock.bgOpacity.toDouble()).toFloat().coerceIn(0.25f, 0.95f),
                    reflectionsEnabled = ldObj.optBoolean("reflectionsEnabled", def.liquidDock.reflectionsEnabled),
                    floatingAnimation = ldObj.optBoolean("floatingAnimation", def.liquidDock.floatingAnimation)
                ),
                standby = StandbyConfig(
                    style = enumVal(stObj.optString("style"), def.standby.style),
                    nightModeRedTint = stObj.optBoolean("nightModeRedTint", def.standby.nightModeRedTint),
                    orientation = enumVal(stObj.optString("orientation"), def.standby.orientation),
                    showChargingInfo = stObj.optBoolean("showChargingInfo", def.standby.showChargingInfo),
                    antiBurnInShift = stObj.optBoolean("antiBurnInShift", def.standby.antiBurnInShift)
                ),
                charging = ChargingConfig(
                    style = enumVal(chObj.optString("style"), def.charging.style),
                    showVoltageAndTemp = chObj.optBoolean("showVoltageAndTemp", def.charging.showVoltageAndTemp),
                    fullChargeHighlight = chObj.optBoolean("fullChargeHighlight", def.charging.fullChargeHighlight),
                    minimalMode = chObj.optBoolean("minimalMode", def.charging.minimalMode)
                ),
                gestures = GestureConfig(
                    enabled = gObj.optBoolean("enabled", def.gestures.enabled),
                    sensitivity = gObj.optDouble("sensitivity", def.gestures.sensitivity.toDouble()).toFloat().coerceIn(0.5f, 1.5f),
                    doubleTapAction = enumVal(gObj.optString("doubleTapAction"), def.gestures.doubleTapAction),
                    swipeUpAction = enumVal(gObj.optString("swipeUpAction"), def.gestures.swipeUpAction),
                    swipeDownAction = enumVal(gObj.optString("swipeDownAction"), def.gestures.swipeDownAction),
                    longPressAction = enumVal(gObj.optString("longPressAction"), def.gestures.longPressAction)
                ),
                controlStudio = ControlCenterStudioConfig(
                    tileSize = enumVal(ccObj.optString("tileSize"), def.controlStudio.tileSize),
                    activeColorHex = ccObj.optLong("activeColorHex", def.controlStudio.activeColorHex),
                    inactiveOpacity = ccObj.optDouble("inactiveOpacity", def.controlStudio.inactiveOpacity.toDouble()).toFloat().coerceIn(0.35f, 0.92f),
                    showExpandableMusicPanel = ccObj.optBoolean("showExpandableMusicPanel", def.controlStudio.showExpandableMusicPanel),
                    pinnedAppPackages = jsonStrings(ccObj.optJSONArray("pinnedAppPackages"))
                ),
                widgetStudio = WidgetStudioConfig(
                    bgOpacity = wsObj.optDouble("bgOpacity", def.widgetStudio.bgOpacity.toDouble()).toFloat().coerceIn(0.35f, 0.96f),
                    borderOpacity = wsObj.optDouble("borderOpacity", def.widgetStudio.borderOpacity.toDouble()).toFloat().coerceIn(0.1f, 1f),
                    shadowDp = wsObj.optDouble("shadowDp", def.widgetStudio.shadowDp.toDouble()).toFloat().coerceIn(0f, 20f),
                    cornerRadiusDp = wsObj.optDouble("cornerRadiusDp", def.widgetStudio.cornerRadiusDp.toDouble()).toFloat().coerceIn(10f, 36f),
                    textScale = wsObj.optDouble("textScale", def.widgetStudio.textScale.toDouble()).toFloat().coerceIn(0.8f, 1.3f),
                    accentHex = wsObj.optLong("accentHex", def.widgetStudio.accentHex),
                    quickNoteText = wsObj.optString("quickNoteText", def.widgetStudio.quickNoteText)
                ),
                focusSpace = FocusSpaceConfig(
                    enabled = fsObj.optBoolean("enabled", def.focusSpace.enabled),
                    activeProfileName = fsObj.optString("activeProfileName", def.focusSpace.activeProfileName),
                    dimWallpaper = fsObj.optBoolean("dimWallpaper", def.focusSpace.dimWallpaper),
                    reduceMotionInFocus = fsObj.optBoolean("reduceMotionInFocus", def.focusSpace.reduceMotionInFocus),
                    hideNotificationBadges = fsObj.optBoolean("hideNotificationBadges", def.focusSpace.hideNotificationBadges),
                    allowedPackages = jsonStrings(fsObj.optJSONArray("allowedPackages")).toSet()
                ),
                notificationStudio = NotificationStudioConfig(
                    islandBannerEnabled = nsObj.optBoolean("islandBannerEnabled", def.notificationStudio.islandBannerEnabled),
                    layoutStyle = enumVal(nsObj.optString("layoutStyle"), def.notificationStudio.layoutStyle),
                    cardOpacity = nsObj.optDouble("cardOpacity", def.notificationStudio.cardOpacity.toDouble()).toFloat().coerceIn(0.4f, 0.95f),
                    highlightHex = nsObj.optLong("highlightHex", def.notificationStudio.highlightHex),
                    showTimestamps = nsObj.optBoolean("showTimestamps", def.notificationStudio.showTimestamps)
                ),
                colorLab = ColorLabConfig(
                    enabled = clObj.optBoolean("enabled", def.colorLab.enabled),
                    useGradientAccent = clObj.optBoolean("useGradientAccent", def.colorLab.useGradientAccent),
                    primaryAccentHex = clObj.optLong("primaryAccentHex", def.colorLab.primaryAccentHex),
                    secondaryAccentHex = clObj.optLong("secondaryAccentHex", def.colorLab.secondaryAccentHex),
                    backgroundHex = clObj.optLong("backgroundHex", def.colorLab.backgroundHex),
                    surfaceHex = clObj.optLong("surfaceHex", def.colorLab.surfaceHex),
                    textHex = clObj.optLong("textHex", def.colorLab.textHex),
                    highlightHex = clObj.optLong("highlightHex", def.colorLab.highlightHex),
                    surfaceTransparency = clObj.optDouble("surfaceTransparency", def.colorLab.surfaceTransparency.toDouble()).toFloat().coerceIn(0.4f, 0.94f)
                ),
                typography = TypographyConfig(
                    fontFamily = enumVal(tyObj.optString("fontFamily"), def.typography.fontFamily),
                    weightLevel = tyObj.optInt("weightLevel", def.typography.weightLevel).coerceIn(300, 700),
                    letterSpacingSp = tyObj.optDouble("letterSpacingSp", def.typography.letterSpacingSp.toDouble()).toFloat().coerceIn(-1.5f, 3f),
                    lineHeightScale = tyObj.optDouble("lineHeightScale", def.typography.lineHeightScale.toDouble()).toFloat().coerceIn(0.85f, 1.35f)
                ),
                motion = MotionConfig(
                    transitionSpeed = moObj.optDouble("transitionSpeed", def.motion.transitionSpeed.toDouble()).toFloat().coerceIn(0.4f, 2f),
                    animationIntensity = moObj.optDouble("animationIntensity", def.motion.animationIntensity.toDouble()).toFloat().coerceIn(0f, 1f),
                    openCloseAnimEnabled = moObj.optBoolean("openCloseAnimEnabled", def.motion.openCloseAnimEnabled),
                    floatingEffectsEnabled = moObj.optBoolean("floatingEffectsEnabled", def.motion.floatingEffectsEnabled),
                    glassRippleEnabled = moObj.optBoolean("glassRippleEnabled", def.motion.glassRippleEnabled)
                )
            )
        } catch (_: Exception) {
            NoirStudioConfig()
        }
    }

    fun serializeThemes(themes: List<NoirCustomTheme>): JSONArray = JSONArray().apply {
        themes.forEach { t ->
            put(JSONObject().apply {
                put("id", t.id)
                put("name", t.name)
                put("isBuiltIn", t.isBuiltIn)
                put("darkMode", t.darkMode)
                put("accentHex", t.accentHex)
                put("deepBgHex", t.deepBgHex)
                put("surfaceHex", t.surfaceHex)
                put("highlightHex", t.highlightHex)
                put("iconStyle", t.iconStyle.name)
                put("dockStyle", t.dockStyle.name)
                put("blurIntensity", t.blurIntensity.toDouble())
                put("glassTransparency", t.glassTransparency.toDouble())
            })
        }
    }

    fun parseCustomThemes(raw: String?): List<NoirCustomTheme> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                NoirCustomTheme(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    isBuiltIn = o.optBoolean("isBuiltIn", false),
                    darkMode = o.optBoolean("darkMode", true),
                    accentHex = o.optLong("accentHex", 0xFF00D68F),
                    deepBgHex = o.optLong("deepBgHex", 0xFF050706),
                    surfaceHex = o.optLong("surfaceHex", 0xFF080D0B),
                    highlightHex = o.optLong("highlightHex", 0xFFC6D0CA),
                    iconStyle = enumVal(o.optString("iconStyle"), IconPackStyle.GLASS_3D),
                    dockStyle = enumVal(o.optString("dockStyle"), LiquidDockStyle.LIQUID),
                    blurIntensity = o.optDouble("blurIntensity", 0.75).toFloat(),
                    glassTransparency = o.optDouble("glassTransparency", 0.74).toFloat()
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun serializeProfiles(profiles: List<NoirCustomProfile>): JSONArray = JSONArray().apply {
        profiles.forEach { p ->
            put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("kind", p.kind.name)
                put("isBuiltIn", p.isBuiltIn)
                put("themeId", p.themeId)
                put("islandEnabled", p.islandEnabled)
                put("musicIslandEnabled", p.musicIslandEnabled)
                put("statusBarEnabled", p.statusBarEnabled)
                put("batterySaver", p.batterySaver)
            })
        }
    }

    fun parseCustomProfiles(raw: String?): List<NoirCustomProfile> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                NoirCustomProfile(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    kind = enumVal(o.optString("kind"), NoirProfileKind.EMERALD),
                    isBuiltIn = o.optBoolean("isBuiltIn", false),
                    themeId = o.optString("themeId", "theme_black_emerald"),
                    islandEnabled = o.optBoolean("islandEnabled", true),
                    musicIslandEnabled = o.optBoolean("musicIslandEnabled", true),
                    statusBarEnabled = o.optBoolean("statusBarEnabled", true),
                    batterySaver = o.optBoolean("batterySaver", false)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private inline fun <reified T : Enum<T>> enumVal(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }

    private fun jsonStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
    }
}
