package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.model.AppInfo
import com.example.core.model.EffectiveProfile
import com.example.core.model.LauncherSettings
import com.example.core.model.PerformanceMode
import com.example.launcher.NoirSearchEngine
import com.example.performance.NoirAdaptiveEngine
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
}
