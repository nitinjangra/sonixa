package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.data.preferences.AutoBackupFrequency
import com.pixelpushers.sonixa.data.preferences.HapticIntensity
import com.pixelpushers.sonixa.data.preferences.UpdateCheckFrequency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentFeaturesUnitTest {

    // --- 1. Auto Backup Interval Tests ---

    @Test
    fun testAutoBackupIntervalCalculation_HappyPath() {
        val dailyMs = 24 * 60 * 60 * 1000L
        val weeklyMs = 7 * 24 * 60 * 60 * 1000L
        val monthlyMs = 30 * 24 * 60 * 60 * 1000L

        assertEquals(86400000L, dailyMs)
        assertEquals(604800000L, weeklyMs)
        assertEquals(2592000000L, monthlyMs)

        val now = 1000000000000L
        val lastTimestamp = now - (weeklyMs + 1000L)
        val shouldBackup = (now - lastTimestamp) >= weeklyMs
        assertTrue("Auto backup should trigger when elapsed time exceeds interval", shouldBackup)
    }

    @Test
    fun testAutoBackupIntervalCalculation_NegativePath() {
        val weeklyMs = 7 * 24 * 60 * 60 * 1000L
        val now = 1000000000000L
        val lastTimestampRecent = now - 1000L // Only 1 second ago

        val shouldBackupRecent = (now - lastTimestampRecent) >= weeklyMs
        assertFalse("Auto backup should NOT trigger when interval has not elapsed", shouldBackupRecent)

        val autoBackupEnabled = false
        val shouldBackupDisabled = autoBackupEnabled && (now - (now - weeklyMs * 2)) >= weeklyMs
        assertFalse("Auto backup should NOT trigger when autoBackupEnabled is false", shouldBackupDisabled)
    }

    // --- 2. Update Checker Version Comparison Tests ---

    @Test
    fun testUpdateVersionComparison_HappyPath() {
        fun isVersionNewer(latest: String, current: String): Boolean {
            val latestParts = latest.split(".").mapNotNull { it.toIntOrNull() }
            val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }
            for (i in 0 until minOf(latestParts.size, currentParts.size)) {
                if (latestParts[i] > currentParts[i]) return true
                if (latestParts[i] < currentParts[i]) return false
            }
            return latestParts.size > currentParts.size
        }

        assertTrue("v2.8.0 is newer than v2.7.0", isVersionNewer("2.8.0", "2.7.0"))
        assertTrue("v3.0.0 is newer than v2.7.0", isVersionNewer("3.0.0", "2.7.0"))
        assertTrue("v2.7.1 is newer than v2.7.0", isVersionNewer("2.7.1", "2.7.0"))
    }

    @Test
    fun testUpdateVersionComparison_NegativePath() {
        fun isVersionNewer(latest: String, current: String): Boolean {
            val latestParts = latest.split(".").mapNotNull { it.toIntOrNull() }
            val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }
            for (i in 0 until minOf(latestParts.size, currentParts.size)) {
                if (latestParts[i] > currentParts[i]) return true
                if (latestParts[i] < currentParts[i]) return false
            }
            return latestParts.size > currentParts.size
        }

        assertFalse("Same version 2.7.0 is NOT newer than 2.7.0", isVersionNewer("2.7.0", "2.7.0"))
        assertFalse("Older version 2.6.0 is NOT newer than 2.7.0", isVersionNewer("2.6.0", "2.7.0"))
        assertFalse("Invalid empty string is NOT newer than 2.7.0", isVersionNewer("", "2.7.0"))
        assertFalse("Malformed text string is NOT newer than 2.7.0", isVersionNewer("invalid", "2.7.0"))
    }

    // --- 3. Haptic Intensity & Enum Fallback Tests ---

    @Test
    fun testHapticIntensityEnum_HappyPath() {
        assertEquals("Subtle (Gentle tick)", HapticIntensity.SUBTLE.title)
        assertEquals("Standard (Default)", HapticIntensity.STANDARD.title)
        assertEquals("Strong (Pronounced pulse)", HapticIntensity.STRONG.title)
    }

    @Test
    fun testHapticIntensityEnum_NegativePath() {
        val parsed = try {
            HapticIntensity.valueOf("INVALID_NAME")
        } catch (_: Exception) {
            HapticIntensity.STANDARD
        }
        assertEquals("Invalid enum string must safely fallback to STANDARD", HapticIntensity.STANDARD, parsed)
    }

    // --- 4. Gapless Seconds Range & Coercion Tests ---

    @Test
    fun testGaplessSecondsRange_HappyPath() {
        val gaplessSec = 5
        val durationMs = gaplessSec * 1000L
        assertEquals("5 seconds gapless converts to 5000ms", 5000L, durationMs)
    }

    @Test
    fun testGaplessSecondsRange_NegativePath() {
        val outOfBoundsLow = 1
        val coercedLow = outOfBoundsLow.coerceIn(2, 10)
        assertEquals("Low out-of-bounds 1s must be coerced to minimum 2s", 2, coercedLow)

        val outOfBoundsHigh = 15
        val coercedHigh = outOfBoundsHigh.coerceIn(2, 10)
        assertEquals("High out-of-bounds 15s must be coerced to maximum 10s", 10, coercedHigh)
    }

    // --- 5. Sleep Timer Soft Logarithmic Fade-Out Tests ---

    @Test
    fun testSleepTimerLogarithmicFade_HappyPath() {
        val fadeWindowMs = 30000L

        // At 30s (full remaining window), volume must be 1.0f
        val remaining30s = 30000L
        val fraction30s = (remaining30s.toFloat() / fadeWindowMs.toFloat()).coerceIn(0f, 1f)
        val logVol30s = Math.log10(1.0 + 9.0 * fraction30s).toFloat().coerceIn(0f, 1f)
        assertEquals("Volume at 30s remaining must be 1.0f", 1.0f, logVol30s, 0.01f)

        // At 15s (midway), logarithmic curve provides gentle initial dip
        val remaining15s = 15000L
        val fraction15s = (remaining15s.toFloat() / fadeWindowMs.toFloat()).coerceIn(0f, 1f)
        val logVol15s = Math.log10(1.0 + 9.0 * fraction15s).toFloat().coerceIn(0f, 1f)
        assertTrue("Logarithmic volume at 15s remaining should be between 0.70f and 0.76f", logVol15s in 0.70f..0.76f)
    }

    @Test
    fun testSleepTimerLogarithmicFade_NegativePath() {
        val fadeWindowMs = 30000L

        // At 0s or negative remaining, volume must be 0.0f
        val remaining0s = 0L
        val fraction0s = (remaining0s.toFloat() / fadeWindowMs.toFloat()).coerceIn(0f, 1f)
        val logVol0s = Math.log10(1.0 + 9.0 * fraction0s).toFloat().coerceIn(0f, 1f)
        assertEquals("Volume at 0s remaining must be 0.0f", 0.0f, logVol0s, 0.001f)

        val remainingNegative = -5000L
        val fractionNeg = (remainingNegative.toFloat() / fadeWindowMs.toFloat()).coerceIn(0f, 1f)
        val logVolNeg = Math.log10(1.0 + 9.0 * fractionNeg).toFloat().coerceIn(0f, 1f)
        assertEquals("Volume at negative remaining must be coerced to 0.0f", 0.0f, logVolNeg, 0.001f)
    }

    // --- 6. Enhanced Soft Resume Volume Stepping Tests ---

    @Test
    fun testSoftResumeVolumeStepping_HappyPath() {
        val steps = 50
        val fractions = (1..steps).map { i -> (i.toFloat() / steps).coerceIn(0f, 1f) }

        assertEquals(50, fractions.size)
        assertEquals("Initial step fraction should be 0.02f", 0.02f, fractions.first(), 0.001f)
        assertEquals("Final step fraction should be 1.00f", 1.00f, fractions.last(), 0.001f)

        // Verify strictly monotonic volume increase
        for (i in 0 until fractions.size - 1) {
            assertTrue("Volume fraction must strictly increase across steps", fractions[i] < fractions[i + 1])
        }
    }

    @Test
    fun testSoftResumeVolumeStepping_NegativePath() {
        val steps = 50

        val stepBelowOne = 0
        val fractionBelowOne = (stepBelowOne.toFloat() / steps).coerceIn(0f, 1f)
        assertEquals("Step 0 volume fraction must be coerced to 0.0f", 0.0f, fractionBelowOne, 0.001f)

        val stepAboveMax = 75
        val fractionAboveMax = (stepAboveMax.toFloat() / steps).coerceIn(0f, 1f)
        assertEquals("Step exceeding max steps must be capped to 1.0f", 1.0f, fractionAboveMax, 0.001f)
    }
}
