package com.pixelpushers.sonixa

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixelpushers.sonixa.service.EqualizerState
import com.pixelpushers.sonixa.ui.equalizer.EqualizerScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EqualizerUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testEqualizerScreenInteractions() {
        val state = EqualizerState(
            isEnabled = true,
            numberOfBands = 5,
            bandFrequenciesHz = listOf(60, 230, 910, 3600, 14000),
            bandLevels = listOf(0, 0, 0, 0, 0),
            presets = listOf("Flat", "Rock", "Pop", "Jazz", "Bass"),
            currentPreset = 0,
            bassBoostStrength = 10,
            virtualizerStrength = 10,
            isBypassed = false
        )

        composeTestRule.setContent {
            EqualizerScreen(
                state = state,
                onToggleEnabled = {},
                onBandLevelChange = { _, _ -> },
                onPresetSelect = {},
                onBassBoostChange = {},
                onVirtualizerChange = {},
                onTransientBypassChange = {},
                onBack = {}
            )
        }

        // Verify title
        composeTestRule.onNodeWithText("Equalizer").assertExists()
    }
}
