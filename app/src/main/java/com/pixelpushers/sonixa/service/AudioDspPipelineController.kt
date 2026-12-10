package com.pixelpushers.sonixa.service

import com.pixelpushers.sonixa.util.ReplayGainCalculator
import com.pixelpushers.sonixa.util.ReplayGainMode
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioDspPipelineController @Inject constructor(
    private val audioFxController: AudioFxController
) {
    private var isDspEnabled: Boolean = false
    private var currentReplayGainMultiplier: Float = 1.0f

    fun applyDspChain(
        audioSessionId: Int,
        enabled: Boolean,
        volumeNormalizationEnabled: Boolean,
        replayGainMode: ReplayGainMode,
        trackGain: Float,
        albumGain: Float,
        bassBoostPercent: Int,
        virtualizerPercent: Int
    ) {
        isDspEnabled = enabled
        audioFxController.bindAudioSession(audioSessionId)
        audioFxController.setEnabled(enabled)

        if (enabled) {
            audioFxController.setBassBoost(bassBoostPercent)
            audioFxController.setVirtualizer(virtualizerPercent)
        }

        currentReplayGainMultiplier = if (volumeNormalizationEnabled && replayGainMode != ReplayGainMode.OFF) {
            val gainDb = if (replayGainMode == ReplayGainMode.ALBUM) albumGain else trackGain
            val rawMultiplier = ReplayGainCalculator.dbToMultiplier(gainDb)
            ReplayGainCalculator.applySoftKneeLimiter(rawMultiplier).coerceIn(0.1f, 1.0f)
        } else {
            1.0f
        }
    }

    fun getReplayGainMultiplier(): Float = currentReplayGainMultiplier

    fun releasePipeline() {
        audioFxController.release()
    }
}
