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
        assertEquals(null, nonExistent)
    }

    @Test
    fun testOfflineUpdateDetectionLogic() {
        val installedVersionCode = 7
        var lastSeenVersionCode = 6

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
        val installedVersionCode = 7
        var lastSeenVersionCode = 0 // Initial state for brand new install

        val isFirstLaunchAfterUpdate = lastSeenVersionCode > 0 && installedVersionCode > lastSeenVersionCode
        assertFalse("Fresh install MUST NOT trigger update changelog sheet", isFirstLaunchAfterUpdate)

        // Initialize lastSeenVersionCode on fresh install
        lastSeenVersionCode = installedVersionCode
        assertEquals(7, lastSeenVersionCode)
    }
}
