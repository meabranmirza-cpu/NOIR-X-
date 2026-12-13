package com.example

import com.example.core.model.AppInfo
import com.example.launcher.NoirSearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun smartSearchMatchesExactPrefixAcronymAndTypos() {
        val apps = listOf(
            AppInfo("com.android.settings", "", "Settings"),
            AppInfo("com.google.android.youtube", "", "YouTube Studio"),
            AppInfo("com.android.camera", "", "Camera"),
            AppInfo("com.hidden.app", "", "Hidden Vault")
        )

        val acronymMatch = NoirSearchEngine.searchApps("ys", apps)
        assertEquals("YouTube Studio", acronymMatch.first().label)

        val typoMatch = NoirSearchEngine.searchApps("Camrea", apps)
        assertEquals("Camera", typoMatch.first().label)

        val caseMatch = NoirSearchEngine.searchApps("settings", apps)
        assertEquals("Settings", caseMatch.first().label)

        val filtered = NoirSearchEngine.searchApps("", apps, hiddenPackages = setOf("com.hidden.app"))
        assertTrue(filtered.none { it.packageName == "com.hidden.app" })

        val suggestions = NoirSearchEngine.buildSuggestions("cam", apps, listOf("Calculator", "Camera"))
        assertTrue(suggestions.contains("Camera"))
    }
}
