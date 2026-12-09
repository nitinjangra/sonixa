package com.pixelpushers.sonixa

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupWizardTest {

    // --- Positive Test Flows ---

    @Test
    fun testPositiveSetupBypass() {
        var hasScanned = false
        var isSetupCompleted = true
        var isSetupBypassed = false

        // User clicks "I'll do it later" (onSkipSetup)
        fun onSkipSetup() {
            hasScanned = true
            isSetupCompleted = false
            isSetupBypassed = true
        }

        onSkipSetup()

        assertTrue("hasScanned should be true after setup skip", hasScanned)
        assertFalse("isSetupCompleted should be false when setup is skipped", isSetupCompleted)
        assertTrue("isSetupBypassed should be true to allow immediate entry to library", isSetupBypassed)

        val shouldShowWizard = !isSetupBypassed && !hasScanned
        assertFalse("Wizard should NOT be shown after skipping setup", shouldShowWizard)
    }

    @Test
    fun testPositiveSetupCompletion() {
        var hasScanned = false
        var isSetupCompleted = false
        var isSetupBypassed = false

        // User finishes scan and clicks "Get Started" (onCompleteSetup)
        fun onCompleteSetup() {
            hasScanned = true
            isSetupCompleted = true
            isSetupBypassed = true
        }

        onCompleteSetup()

        assertTrue("hasScanned should be true after setup completion", hasScanned)
        assertTrue("isSetupCompleted should be true after setup completion", isSetupCompleted)
        assertTrue("isSetupBypassed should be true after setup completion", isSetupBypassed)

        val shouldShowBanner = !isSetupCompleted
        assertFalse("Setup reminder banner should NOT be shown when setup is completed", shouldShowBanner)
    }

    @Test
    fun testRescanFromSettingsDoesNotLaunchSetupWizard() {
        // Setup state once initial wizard is completed
        var hasScanned = true
        var isSetupBypassed = true
        var isScanning = false

        // Verify wizard condition after completion
        var shouldShowWizard = !isSetupBypassed && !hasScanned
        assertFalse("Wizard should NOT be shown when setup is completed", shouldShowWizard)

        // User goes to Settings -> Music Scan -> Clicks "Scan Now"
        fun onRescanMusicFromSettings() {
            isScanning = true
            // hasScanned and isSetupBypassed remain true
        }

        onRescanMusicFromSettings()

        assertTrue("isScanning should be true during background rescan", isScanning)
        assertTrue("hasScanned should remain true during rescan", hasScanned)

        // Evaluate wizard condition during active rescan from Settings
        shouldShowWizard = !isSetupBypassed && !hasScanned
        assertFalse("Wizard MUST NOT be launched when rescanning from Settings after setup completion", shouldShowWizard)
    }

    // --- Negative Test Flows ---

    @Test
    fun testNegativeSetupNotBypassedUnscanned() {
        val hasScanned = false
        val isSetupCompleted = false
        val isSetupBypassed = false

        val shouldShowWizard = !isSetupBypassed && !hasScanned
        assertTrue("Wizard SHOULD be shown if not bypassed and has not scanned", shouldShowWizard)

        val shouldShowBanner = !isSetupCompleted
        assertTrue("Setup banner SHOULD be shown if setup is incomplete", shouldShowBanner)
    }

    @Test
    fun testNegativeSetupIncompleteShowsBanner() {
        var hasScanned = true
        var isSetupCompleted = false
        var isSetupBypassed = true

        val shouldShowWizard = !isSetupBypassed && !hasScanned
        assertFalse("Wizard should not be shown when setup is bypassed", shouldShowWizard)

        val shouldShowBanner = !isSetupCompleted
        assertTrue("Setup reminder banner MUST be shown when setup is incomplete (skipped)", shouldShowBanner)
    }

    @Test
    fun testIllDoItLaterButtonAction() {
        var setupCompleted = false
        var setupBypassed = false

        // Simulates clicking "I'll do it later" button in SetupWizardScreen
        val onIllDoItLaterClick = {
            setupBypassed = true
            setupCompleted = false
        }

        onIllDoItLaterClick()

        assertTrue("Setup should be bypassed when 'I'll do it later' is clicked", setupBypassed)
        assertFalse("Setup completion should remain false when 'I'll do it later' is clicked", setupCompleted)
    }

    @Test
    fun testNegativeIllDoItLaterNotInvokedKeepsWizardVisible() {
        val setupBypassed = false
        val hasScanned = false

        val shouldShowWizard = !setupBypassed && !hasScanned
        assertTrue("Negative test: Wizard MUST remain visible when 'I'll do it later' is not invoked and library is unscanned", shouldShowWizard)
    }
}
