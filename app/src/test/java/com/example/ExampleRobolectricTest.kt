package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.model.AppInfo
import com.example.core.model.DynamicIslandSize
import com.example.core.model.EffectiveProfile
import com.example.core.model.GestureAction
import com.example.core.model.IconPackStyle
import com.example.core.model.LauncherSettings
import com.example.core.model.LockClockStyle
import com.example.core.model.NoirCustomProfile
import com.example.core.model.NoirCustomTheme
import com.example.core.model.NoirProfileKind
import com.example.core.model.NoirStudioConfig
import com.example.core.model.PerformanceMode
import com.example.core.model.StatusBarClockFormat
import com.example.core.model.StudioFontFamily
import com.example.core.model.VisualizerMode
import com.example.launcher.NoirSearchEngine
import com.example.performance.NoirAdaptiveEngine
import com.example.storage.NoirStudioSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read noir x app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("NOIR X", appName)
    }

    @Test
    fun `smart search handles case insensitive acronym and typo tolerance`() {
        val apps = listOf(
            AppInfo("com.android.settings", "", "Settings"),
            AppInfo("com.google.android.youtube", "", "YouTube Studio"),
            AppInfo("com.android.camera", "", "Camera")
        )

        val acronymMatch = NoirSearchEngine.searchApps("ys", apps)
        assertEquals("YouTube Studio", acronymMatch.first().label)

        val typoMatch = NoirSearchEngine.searchApps("Camrea", apps)
        assertEquals("Camera", typoMatch.first().label)

        val caseMatch = NoirSearchEngine.searchApps("settings", apps)
        assertEquals("Settings", caseMatch.first().label)
    }

    @Test
    fun `adaptive engine respects manual low medium high and battery saver`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = NoirAdaptiveEngine(context)

        engine.refresh(LauncherSettings(performanceMode = PerformanceMode.LOW))
        assertEquals(EffectiveProfile.LOW, engine.renderConfig.value.effectiveProfile)
        assertEquals(false, engine.renderConfig.value.enable3DTilt)

        engine.refresh(LauncherSettings(performanceMode = PerformanceMode.MEDIUM))
        assertEquals(EffectiveProfile.MEDIUM, engine.renderConfig.value.effectiveProfile)

        engine.refresh(LauncherSettings(performanceMode = PerformanceMode.HIGH))
        assertEquals(EffectiveProfile.HIGH, engine.renderConfig.value.effectiveProfile)
        assertTrue(engine.renderConfig.value.reflectionStrength > 0.8f)

        engine.refresh(LauncherSettings(performanceMode = PerformanceMode.AUTO, batterySaverEnabled = true))
        assertEquals(EffectiveProfile.LOW, engine.renderConfig.value.effectiveProfile)
        assertTrue(engine.renderConfig.value.isBatterySaverActive)

        engine.release()
    }

    @Test
    fun `studio serializer roundtrips islands icon overrides themes and profiles`() {
        val original = NoirStudioConfig(
            onboardingCompleted = true,
            simpleUseMode = true,
            activeThemeId = "custom_t1",
            activeProfileId = "custom_p1"
        ).copy(
            dynamicIsland = com.example.core.model.DynamicIslandConfig(
                enabled = true,
                size = DynamicIslandSize.EXPANDED,
                accentHex = 0xFF00D68FL
            ),
            musicIsland = com.example.core.model.MusicIslandConfig(
                visualizerMode = VisualizerMode.CIRCULAR,
                visualizerSpeed = 1.4f
            ),
            statusBar = com.example.core.model.StatusBarConfig(
                clockFormat = StatusBarClockFormat.WITH_SECONDS,
                showCellular = false
            ),
            iconStudio = com.example.core.model.IconStudioConfig(
                style = IconPackStyle.NEON,
                perAppStyleOverrides = mapOf("com.android.settings" to IconPackStyle.GLOSSY)
            ),
            lockScreen = com.example.core.model.LockScreenStudioConfig(
                clockStyle = LockClockStyle.VERTICAL_DIGITAL
            ),
            gestures = com.example.core.model.GestureConfig(
                doubleTapAction = GestureAction.SMART_HUB
            ),
            typography = com.example.core.model.TypographyConfig(
                fontFamily = StudioFontFamily.JETBRAINS_MONO
            )
        )

        val json = NoirStudioSerializer.serializeStudioConfig(original).toString()
        val parsed = NoirStudioSerializer.parseStudioConfig(json)

        assertTrue(parsed.onboardingCompleted)
        assertTrue(parsed.simpleUseMode)
        assertEquals(DynamicIslandSize.EXPANDED, parsed.dynamicIsland.size)
        assertEquals(VisualizerMode.CIRCULAR, parsed.musicIsland.visualizerMode)
        assertEquals(StatusBarClockFormat.WITH_SECONDS, parsed.statusBar.clockFormat)
        assertEquals(IconPackStyle.GLOSSY, parsed.iconStudio.perAppStyleOverrides["com.android.settings"])
        assertEquals(LockClockStyle.VERTICAL_DIGITAL, parsed.lockScreen.clockStyle)
        assertEquals(GestureAction.SMART_HUB, parsed.gestures.doubleTapAction)
        assertEquals(StudioFontFamily.JETBRAINS_MONO, parsed.typography.fontFamily)

        val customThemes = listOf(NoirCustomTheme(id = "custom_t1", name = "Obsidian Lab", accentHex = 0xFF00D68FL))
        val parsedThemes = NoirStudioSerializer.parseCustomThemes(NoirStudioSerializer.serializeThemes(customThemes).toString())
        assertEquals("Obsidian Lab", parsedThemes.first().name)

        val customProfiles = listOf(NoirCustomProfile(id = "custom_p1", name = "Night Drive", kind = NoirProfileKind.CINEMATIC))
        val parsedProfiles = NoirStudioSerializer.parseCustomProfiles(NoirStudioSerializer.serializeProfiles(customProfiles).toString())
        assertEquals("Night Drive", parsedProfiles.first().name)
    }
}
