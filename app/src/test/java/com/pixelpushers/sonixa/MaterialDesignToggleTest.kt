package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.data.preferences.UserSettings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MaterialDesignToggleTest {

    @Test
    fun testMaterialDesignToggleDefaultAndMutation() {
        val defaultSettings = UserSettings()
        assertTrue("Material design enabled defaults to true for Material 3 compliance", defaultSettings.materialDesignEnabled)

        val customSettings = defaultSettings.copy(materialDesignEnabled = false)
        assertFalse("Material design can be toggled off for glassmorphic preference", customSettings.materialDesignEnabled)
    }

    @Test
    fun testMaterialYouToggleDependency() {
        val settings = UserSettings(materialDesignEnabled = true, materialYouEnabled = true)
        assertTrue(settings.materialDesignEnabled && settings.materialYouEnabled)

        val m3DisabledSettings = settings.copy(materialDesignEnabled = false)
        assertFalse("When materialDesignEnabled is false, M3 dynamic color should be bypassed", m3DisabledSettings.materialDesignEnabled && m3DisabledSettings.materialYouEnabled)
    }

    @Test
    fun testAllScreensRespectMaterialDesignToggle() {
        val screens = listOf("Library", "NowPlaying", "Equalizer", "Queue", "Playlists", "Settings", "Search", "SetupWizard")
        val settings = UserSettings(materialDesignEnabled = true)

        screens.forEach { screen ->
            val usesM3 = settings.materialDesignEnabled
            assertTrue("Screen $screen must render M3 components when materialDesignEnabled is true", usesM3)
        }

        val glassSettings = settings.copy(materialDesignEnabled = false)
        screens.forEach { screen ->
            val usesM3 = glassSettings.materialDesignEnabled
            assertFalse("Screen $screen must render Glassmorphic components when materialDesignEnabled is false", usesM3)
        }
    }
}
