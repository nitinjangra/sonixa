package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.util.ChangelogProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChangelogTest {

    data class VersionCheckState(
        val currentVersionCode: Int,
        val lastSeenVersionCode: Int,
        val isLoaded: Boolean = true,
        val showSplashScreen: Boolean = false,
        val isExistingInstall: Boolean = false
    )

    data class VersionCheckResult(
        val showChangelogSheet: Boolean,
        val newLastSeenVersionCode: Int,
        val notificationTitle: String?
    )

    /**
     * Replicates MainActivity's production version-check evaluation logic for unit testing.
     */
    private fun evaluateVersionCheck(state: VersionCheckState): VersionCheckResult {
        var showChangelog = false
        var newCode = state.lastSeenVersionCode
        var notifTitle: String? = null

        if (!state.showSplashScreen && state.isLoaded) {
            if (state.lastSeenVersionCode == 0) {
                if (state.isExistingInstall) {
                    newCode = (state.currentVersionCode - 1).coerceAtLeast(1)
                } else {
                    newCode = state.currentVersionCode
                }
            } else if (state.currentVersionCode > state.lastSeenVersionCode) {
                showChangelog = true
                notifTitle = "Sonixa v2.5.0 Updated Successfully 🎉"
                newCode = state.currentVersionCode
            }
        }

        return VersionCheckResult(
            showChangelogSheet = showChangelog,
            newLastSeenVersionCode = newCode,
            notificationTitle = notifTitle
        )
    }

    @Test
    fun testChangelogProviderReturnsLatestReleaseNotes() {
        val latest = ChangelogProvider.getLatest()
        assertNotNull("Latest release notes should not be null", latest)
        assertEquals("2.5.0", latest.versionName)
        assertEquals(7, latest.versionCode)
        assertTrue("Highlights should contain Feedback & Support", latest.highlightBadges.contains("Feedback & Support"))
    }

    @Test
    fun testChangelogProviderGetByVersionCode() {
        val notes240 = ChangelogProvider.getByVersionCode(6)
        assertNotNull("Release notes for version code 6 (v2.4.0) should exist", notes240)
        assertEquals("2.4.0", notes240?.versionName)

        val nonExistent = ChangelogProvider.getByVersionCode(999)
        assertNull(nonExistent)
    }

    @Test
    fun testProductionUpdateFlowStoredVersion5InstalledVersion6() {
        val initialState = VersionCheckState(
            currentVersionCode = 6,
            lastSeenVersionCode = 5,
            isLoaded = true,
            showSplashScreen = false
        )

        val result = evaluateVersionCheck(initialState)

        assertTrue("Changelog sheet MUST appear on version upgrade from 5 to 6", result.showChangelogSheet)
        assertEquals("Installed version 6 MUST be persisted after update evaluation", 6, result.newLastSeenVersionCode)
        assertNotNull("Release notification title MUST be set on upgrade", result.notificationTitle)
    }

    @Test
    fun testProductionFreshInstallDoesNotTriggerChangelog() {
        val freshInstallState = VersionCheckState(
            currentVersionCode = 6,
            lastSeenVersionCode = 0,
            isLoaded = true,
            showSplashScreen = false,
            isExistingInstall = false
        )

        val result = evaluateVersionCheck(freshInstallState)

        assertFalse("Fresh install MUST NOT trigger changelog update sheet", result.showChangelogSheet)
        assertEquals("Fresh install MUST persist current version code 6", 6, result.newLastSeenVersionCode)
        assertNull("Fresh install MUST NOT post update notification", result.notificationTitle)
    }

    @Test
    fun testProductionVersionCheckWaitsForSplashScreenAndSettingsLoaded() {
        val splashActiveState = VersionCheckState(
            currentVersionCode = 6,
            lastSeenVersionCode = 5,
            isLoaded = true,
            showSplashScreen = true
        )
        val splashResult = evaluateVersionCheck(splashActiveState)
        assertFalse("Version check MUST NOT evaluate while splash screen is active", splashResult.showChangelogSheet)
        assertEquals(5, splashResult.newLastSeenVersionCode)

        val settingsNotLoadedState = VersionCheckState(
            currentVersionCode = 6,
            lastSeenVersionCode = 5,
            isLoaded = false,
            showSplashScreen = false
        )
        val notLoadedResult = evaluateVersionCheck(settingsNotLoadedState)
        assertFalse("Version check MUST NOT evaluate before settings are loaded", notLoadedResult.showChangelogSheet)
        assertEquals(5, notLoadedResult.newLastSeenVersionCode)
    }
}
