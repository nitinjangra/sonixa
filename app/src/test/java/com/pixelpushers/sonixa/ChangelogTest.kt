package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.util.ChangelogProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChangelogTest {

    @Test
    fun testChangelogProviderReturnsLatestReleaseNotes() {
        val latest = ChangelogProvider.getLatest()
        assertNotNull("Latest release notes should not be null", latest)
        assertEquals("2.4.0", latest.versionName)
        assertEquals(6, latest.versionCode)
        assertTrue("Highlights should contain ReplayGain", latest.highlightBadges.contains("ReplayGain"))
    }

    @Test
    fun testChangelogProviderGetByVersionCode() {
        val notes230 = ChangelogProvider.getByVersionCode(5)
        assertNotNull("Release notes for version code 5 (v2.3.0) should exist", notes230)
        assertEquals("2.3.0", notes230?.versionName)

        val nonExistent = ChangelogProvider.getByVersionCode(999)
        assertEquals(null, nonExistent)
    }

    @Test
    fun testOfflineUpdateDetectionLogic() {
        val installedVersionCode = 6
        var lastSeenVersionCode = 5

        // Check if update sheet should trigger
        val isFirstLaunchAfterUpdate = lastSeenVersionCode > 0 && installedVersionCode > lastSeenVersionCode
        assertTrue("Update sheet SHOULD trigger when installed version code > lastSeenVersionCode", isFirstLaunchAfterUpdate)

        // Simulate acknowledging update
        lastSeenVersionCode = installedVersionCode

        val isFirstLaunchAfterAck = lastSeenVersionCode > 0 && installedVersionCode > lastSeenVersionCode
        assertFalse("Update sheet MUST NOT trigger again after acknowledging update", isFirstLaunchAfterAck)
    }

    @Test
    fun testFirstInstallDoesNotTriggerUpdateSheet() {
        val installedVersionCode = 6
        var lastSeenVersionCode = 0 // Initial state for brand new install

        val isFirstLaunchAfterUpdate = lastSeenVersionCode > 0 && installedVersionCode > lastSeenVersionCode
        assertFalse("Fresh install MUST NOT trigger update changelog sheet", isFirstLaunchAfterUpdate)

        // Initialize lastSeenVersionCode on fresh install
        lastSeenVersionCode = installedVersionCode
        assertEquals(6, lastSeenVersionCode)
    }
}
