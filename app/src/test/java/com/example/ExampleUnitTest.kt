package com.example

import com.example.core.model.AppInfo
import com.example.core.model.ChargingConfig
import com.example.core.model.ChargingRingStyle
import com.example.core.model.ColorLabConfig
import com.example.core.model.GestureAction
import com.example.core.model.GestureConfig
import com.example.core.model.NoirStudioConfig
import com.example.launcher.NoirSearchEngine
import com.example.live.NoirClockTimerEngine
import com.example.storage.NoirStudioDefaults
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun smartSearchMatchesExactPrefixAcronymAndTypos() {
        val apps = listOf(
            AppInfo("com.android.settings", "", "Settings"),
            AppInfo("com.google.android.youtube", "", "YouTube Studio"),
            AppInfo("com.android.camera", "", "Camera"),
            AppInfo("com.hidden.app", "", "Camera Vault")
        )

        val acronymMatch = NoirSearchEngine.searchApps("ys", apps)
        assertEquals("YouTube Studio", acronymMatch.first().label)

        val typoMatch = NoirSearchEngine.searchApps("Camrea", apps)
        assertEquals("Camera", typoMatch.first().label)

        val caseMatch = NoirSearchEngine.searchApps("settings", apps)
        assertEquals("Settings", caseMatch.first().label)

        val filtered = NoirSearchEngine.searchApps("", apps, hiddenPackages = setOf("com.hidden.app"))
        assertTrue(filtered.none { it.packageName == "com.hidden.app" })

        val suggestions = NoirSearchEngine.buildSuggestions(
            query = "cam",
            apps = apps,
            recentSearches = listOf("Calculator", "Camera"),
            hiddenPackages = setOf("com.hidden.app")
        )
        assertTrue(suggestions.contains("Camera"))
        assertFalse(suggestions.contains("Camera Vault"))
    }

    @Test
    fun clockTimerAndStopwatchAdvanceAndFormatCorrectly() {
        val engine = NoirClockTimerEngine(context = null)
        try {
            engine.setTimerDurationSeconds(90)
            assertEquals("01:30", NoirClockTimerEngine.formatSeconds(engine.state.value.timerRemainingSec))

            engine.toggleTimer()
            assertTrue(engine.state.value.timerRunning)
            engine.stepTick(5000L)
            assertEquals(85, engine.state.value.timerRemainingSec)

            engine.resetTimer()
            assertFalse(engine.state.value.timerRunning)
            assertEquals(90, engine.state.value.timerRemainingSec)

            engine.toggleStopwatch()
            engine.stepTick(1200L)
            engine.lapStopwatch()
            assertEquals("00:01.2", NoirClockTimerEngine.formatStopwatch(engine.state.value.stopwatchElapsedMs))
            assertEquals(1, engine.state.value.stopwatchLaps.size)

            engine.resetStopwatch()
            assertEquals(0L, engine.state.value.stopwatchElapsedMs)
            assertTrue(engine.state.value.stopwatchLaps.isEmpty())
        } finally {
            engine.release()
        }
    }

    @Test
    fun studioBuiltInThemesProfilesAndConfigsPreserveExpectedSettings() {
        assertTrue(NoirStudioDefaults.builtInThemes.size >= 6)
        assertTrue(NoirStudioDefaults.builtInProfiles.size >= 6)
        assertTrue(NoirStudioDefaults.builtInThemes.any { it.id == "theme_black_emerald" && it.isBuiltIn })
        assertTrue(NoirStudioDefaults.builtInProfiles.any { it.id == "profile_emerald" && it.islandEnabled })

        val customConfig = NoirStudioConfig(
            charging = ChargingConfig(style = ChargingRingStyle.CINEMATIC_WAVE, fullChargeHighlight = true),
            colorLab = ColorLabConfig(enabled = true, surfaceTransparency = 0.82f),
            gestures = GestureConfig(enabled = true, swipeDownAction = GestureAction.NONE)
        )
        assertEquals(ChargingRingStyle.CINEMATIC_WAVE, customConfig.charging.style)
        assertEquals(0.82f, customConfig.colorLab.surfaceTransparency, 0.001f)
        assertEquals(GestureAction.NONE, customConfig.gestures.swipeDownAction)
    }
}
