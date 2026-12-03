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
}
