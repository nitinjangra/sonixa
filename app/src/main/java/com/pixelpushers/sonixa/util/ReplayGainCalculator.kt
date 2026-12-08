package com.pixelpushers.sonixa.util

import kotlin.math.pow

enum class ReplayGainMode {
    TRACK, ALBUM, OFF
}

object ReplayGainCalculator {
    /**
     * Converts a ReplayGain value in decibels (dB) to a linear volume multiplier.
     * Formula: multiplier = 10^(gainDb / 20)
     * Clamped between -24 dB and +12 dB to prevent extreme amplification or clipping.
     */
    fun dbToMultiplier(gainDb: Float, preampDb: Float = 0.0f): Float {
        val totalDb = (gainDb + preampDb).coerceIn(-24.0f, 12.0f)
        return 10.0f.pow(totalDb / 20.0f)
    }

    /**
     * Applies a soft-knee peak limiter to linear volume multipliers.
     * Prevents inter-sample digital clipping on positive gain boosts (> 1.0)
     * by applying a smooth soft-knee compression curve as output approaches 1.0f.
     * Multipliers at or below 1.0f (including unity multiplier 1.0f) pass through unchanged.
     */
    fun applySoftKneeLimiter(linearMultiplier: Float, threshold: Float = 1.0f): Float {
        if (linearMultiplier <= threshold) {
            return linearMultiplier.coerceIn(0.0f, 1.0f)
        }
        val over = linearMultiplier - threshold
        val compressed = threshold - (0.05f / (1.0f + over * 2.0f))
        return compressed.coerceIn(0.0f, 1.0f)
    }
}
