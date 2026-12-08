package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.util.ReplayGainCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentChangesTest {

    @Test
    fun testTimestampRemovalRegexPositive() {
        val regex = Regex("\\[\\d+:\\d+(?:\\.\\d+)?\\]")

        val lineWithDecimal = "[00:15.20]Hello World"
        val cleanedDecimal = lineWithDecimal.replace(regex, "").trim()
        assertEquals("Hello World", cleanedDecimal)

        val lineWithMillis = "[01:23.456]Test Lyrics"
        val cleanedMillis = lineWithMillis.replace(regex, "").trim()
        assertEquals("Test Lyrics", cleanedMillis)

        val lineWithoutFraction = "[00:15]No Fraction"
        val cleanedWithoutFraction = lineWithoutFraction.replace(regex, "").trim()
        assertEquals("No Fraction", cleanedWithoutFraction)
    }

    @Test
    fun testTimestampRemovalRegexNegative() {
        val regex = Regex("\\[\\d+:\\d+(?:\\.\\d+)?\\]")

        val plainText = "00:15.20 Hello World"
        val cleanedPlain = plainText.replace(regex, "").trim()
        assertEquals("00:15.20 Hello World", cleanedPlain)

        val malformedBracket = "[00:15 Hello World"
        val cleanedMalformed = malformedBracket.replace(regex, "").trim()
        assertEquals("[00:15 Hello World", cleanedMalformed)
    }

    @Test
    fun testSoftKneeLimiterUnityPassthroughPositive() {
        val unityMultiplier = 1.0f
        val result = ReplayGainCalculator.applySoftKneeLimiter(unityMultiplier)
        assertEquals("Unity multiplier 1.0f must pass through unchanged", 1.0f, result, 0.001f)

        val quietMultiplier = 0.5f
        val quietResult = ReplayGainCalculator.applySoftKneeLimiter(quietMultiplier)
        assertEquals("Quiet multiplier below threshold must pass through unchanged", 0.5f, quietResult, 0.001f)
    }

    @Test
    fun testSoftKneeLimiterBoostNegative() {
        val massiveBoost = 2.5f // Extremely high gain boost
        val result = ReplayGainCalculator.applySoftKneeLimiter(massiveBoost)
        assertTrue("Massive boost must be compressed to <= 1.0f", result <= 1.0f)
        assertTrue("Compressed output must remain above threshold", result > 0.85f)
    }
}
