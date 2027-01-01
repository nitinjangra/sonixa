package com.pixelpushers.sonixa.service

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import androidx.compose.runtime.Immutable
import javax.inject.Inject
import javax.inject.Singleton

@Immutable
data class EqualizerState(
    val isEnabled: Boolean = false,
    val numberOfBands: Int = 5,
    val bandFrequenciesHz: List<Int> = listOf(60, 230, 910, 3600, 14000),
    val bandLevels: List<Int> = listOf(0, 0, 0, 0, 0), // Levels in dB (-12 to +12)
    val presets: List<String> = listOf("Flat", "Rock", "Pop", "Jazz", "Bass"),
    val currentPreset: Int = 0,
    val bassBoostStrength: Int = 0, // 0 to 100
    val virtualizerStrength: Int = 0, // 0 to 100
    val isBypassed: Boolean = false
)

@Singleton
class AudioFxController @Inject constructor() {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null

    private var currentAudioSessionId: Int = 0

    fun bindAudioSession(audioSessionId: Int) {
        if (audioSessionId == 0 || audioSessionId == currentAudioSessionId) return
        release()

        try {
            currentAudioSessionId = audioSessionId
            equalizer = Equalizer(0, audioSessionId)
            bassBoost = BassBoost(0, audioSessionId)
            virtualizer = Virtualizer(0, audioSessionId)
        } catch (_: Exception) {
            // Some devices restricted or audioFx unavailable
        }
    }

    fun setEnabled(enabled: Boolean) {
        try {
            equalizer?.enabled = enabled
            bassBoost?.enabled = enabled
            virtualizer?.enabled = enabled
        } catch (_: Exception) {}
    }

    fun setBandLevel(band: Int, levelDb: Int) {
        try {
            val millibels = (levelDb * 100).coerceIn(-1200, 1200).toShort()
            val cached = preBypassLevels?.toMutableList()
            if (cached != null) {
                if (band in cached.indices) {
                    cached[band] = levelDb
                    preBypassLevels = cached
                }
            } else {
                equalizer?.setBandLevel(band.toShort(), millibels)
            }
        } catch (_: Exception) {}
    }

    fun setPreset(presetIndex: Int) {
        try {
            val eq = equalizer ?: return
            if (presetIndex in 0 until eq.numberOfPresets.toInt()) {
                if (preBypassLevels != null) {
                    eq.usePreset(presetIndex.toShort())
                    val numBands = eq.numberOfBands.toInt().coerceAtMost(10)
                    val levels = mutableListOf<Int>()
                    for (i in 0 until numBands) {
                        levels.add((eq.getBandLevel(i.toShort()) / 100).toInt())
                    }
                    preBypassLevels = levels
                    for (i in 0 until numBands) {
                        eq.setBandLevel(i.toShort(), 0)
                    }
                } else {
                    eq.usePreset(presetIndex.toShort())
                }
            }
        } catch (_: Exception) {}
    }

    fun getPresetNames(): List<String> {
        return try {
            val eq = equalizer ?: return listOf("Flat", "Rock", "Pop", "Jazz", "Bass")
            val count = eq.numberOfPresets.toInt()
            val list = mutableListOf<String>()
            for (i in 0 until count) {
                list.add(eq.getPresetName(i.toShort()))
            }
            if (list.isEmpty()) listOf("Flat", "Rock", "Pop", "Jazz", "Bass") else list
        } catch (_: Exception) {
            listOf("Flat", "Rock", "Pop", "Jazz", "Bass")
        }
    }

    fun getCurrentBandLevels(): List<Int> {
        return try {
            val cached = preBypassLevels
            if (cached != null) {
                cached
            } else {
                val eq = equalizer ?: return listOf(0, 0, 0, 0, 0)
                val numBands = eq.numberOfBands.toInt().coerceAtMost(10)
                val levels = mutableListOf<Int>()
                for (i in 0 until numBands) {
                    val mb = eq.getBandLevel(i.toShort())
                    levels.add((mb / 100).toInt())
                }
                if (levels.isEmpty()) listOf(0, 0, 0, 0, 0) else levels
            }
        } catch (_: Exception) {
            listOf(0, 0, 0, 0, 0)
        }
    }

    fun getBandFrequencies(): List<Int> {
        return try {
            val eq = equalizer ?: return listOf(60, 230, 910, 3600, 14000)
            val numBands = eq.numberOfBands.toInt().coerceAtMost(10)
            val freqs = mutableListOf<Int>()
            for (i in 0 until numBands) {
                val mHz = eq.getCenterFreq(i.toShort())
                freqs.add((mHz / 1000).toInt())
            }
            if (freqs.isEmpty()) listOf(60, 230, 910, 3600, 14000) else freqs
        } catch (_: Exception) {
            listOf(60, 230, 910, 3600, 14000)
        }
    }

    fun setBassBoost(strengthPercent: Int) {
        try {
            bassBoost?.let {
                val strength = ((strengthPercent / 100f) * 1000).toInt().coerceIn(0, 1000).toShort()
                it.setStrength(strength)
                it.enabled = strengthPercent > 0
            }
        } catch (_: Exception) {}
    }

    fun setVirtualizer(strengthPercent: Int) {
        try {
            virtualizer?.let {
                val strength = ((strengthPercent / 100f) * 1000).toInt().coerceIn(0, 1000).toShort()
                it.setStrength(strength)
                it.enabled = strengthPercent > 0
            }
        } catch (_: Exception) {}
    }

    private var preBypassLevels: List<Int>? = null
    private var preBypassBassBoostStrength: Short? = null
    private var preBypassBassBoostEnabled: Boolean? = null
    private var preBypassVirtualizerStrength: Short? = null
    private var preBypassVirtualizerEnabled: Boolean? = null

    @Suppress("DEPRECATION")
    fun setTransientBypass(bypassed: Boolean) {
        try {
            if (bypassed) {
                if (preBypassLevels == null) {
                    equalizer?.let { eq ->
                        val numBands = eq.numberOfBands.toInt().coerceAtMost(10)
                        val levels = mutableListOf<Int>()
                        for (i in 0 until numBands) {
                            levels.add((eq.getBandLevel(i.toShort()) / 100).toInt())
                        }
                        preBypassLevels = levels
                    }
                    bassBoost?.let { bb ->
                        preBypassBassBoostStrength = try { bb.roundedStrength } catch (_: Exception) { 0 }
                        preBypassBassBoostEnabled = bb.enabled
                    }
                    virtualizer?.let { virt ->
                        preBypassVirtualizerStrength = try { virt.roundedStrength } catch (_: Exception) { 0 }
                        preBypassVirtualizerEnabled = virt.enabled
                    }
                }

                equalizer?.let { eq ->
                    val numBands = eq.numberOfBands.toInt().coerceAtMost(10)
                    for (i in 0 until numBands) {
                        eq.setBandLevel(i.toShort(), 0)
                    }
                }
                bassBoost?.enabled = false
                virtualizer?.enabled = false
            } else {
                preBypassLevels?.forEachIndexed { i, levelDb ->
                    val millibels = (levelDb * 100).coerceIn(-1200, 1200).toShort()
                    equalizer?.setBandLevel(i.toShort(), millibels)
                }
                preBypassBassBoostStrength?.let { bassBoost?.setStrength(it) }
                preBypassBassBoostEnabled?.let { bassBoost?.enabled = it }
                preBypassVirtualizerStrength?.let { virtualizer?.setStrength(it) }
                preBypassVirtualizerEnabled?.let { virtualizer?.enabled = it }

                preBypassLevels = null
                preBypassBassBoostStrength = null
                preBypassBassBoostEnabled = null
                preBypassVirtualizerStrength = null
                preBypassVirtualizerEnabled = null
            }
        } catch (_: Exception) {}
    }

    fun release() {
        try { equalizer?.release() } catch (_: Exception) {}
        try { bassBoost?.release() } catch (_: Exception) {}
        try { virtualizer?.release() } catch (_: Exception) {}
        equalizer = null
        bassBoost = null
        virtualizer = null
        currentAudioSessionId = 0
    }
}
