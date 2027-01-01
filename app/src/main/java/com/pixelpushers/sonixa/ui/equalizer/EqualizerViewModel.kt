package com.pixelpushers.sonixa.ui.equalizer

import androidx.lifecycle.ViewModel
import com.pixelpushers.sonixa.service.AudioFxController
import com.pixelpushers.sonixa.service.EqualizerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class EqualizerViewModel @Inject constructor(
    private val audioFxController: AudioFxController
) : ViewModel() {

    private val _state = MutableStateFlow(EqualizerState())
    val state: StateFlow<EqualizerState> = _state.asStateFlow()

    init {
        // Load initial presets and bands
        val levels = audioFxController.getCurrentBandLevels()
        val freqs = audioFxController.getBandFrequencies()
        val presets = audioFxController.getPresetNames()
        _state.value = _state.value.copy(
            bandLevels = levels,
            bandFrequenciesHz = freqs,
            presets = presets,
            numberOfBands = levels.size
        )
    }

    fun toggleEnabled(enabled: Boolean) {
        audioFxController.setEnabled(enabled)
        val levels = audioFxController.getCurrentBandLevels()
        val freqs = audioFxController.getBandFrequencies()
        val presets = audioFxController.getPresetNames()
        _state.value = _state.value.copy(
            isEnabled = enabled,
            bandLevels = levels,
            bandFrequenciesHz = freqs,
            presets = presets,
            numberOfBands = levels.size
        )
    }

    fun setBandLevel(bandIndex: Int, levelDb: Int) {
        val updatedLevels = _state.value.bandLevels.toMutableList()
        if (bandIndex in updatedLevels.indices) {
            updatedLevels[bandIndex] = levelDb
            _state.value = _state.value.copy(bandLevels = updatedLevels)
            audioFxController.setBandLevel(bandIndex, levelDb)
        }
    }

    fun selectPreset(presetIndex: Int) {
        audioFxController.setPreset(presetIndex)
        val levels = audioFxController.getCurrentBandLevels()
        val freqs = audioFxController.getBandFrequencies()
        val presets = audioFxController.getPresetNames()
        _state.value = _state.value.copy(
            currentPreset = presetIndex,
            bandLevels = levels,
            bandFrequenciesHz = freqs,
            presets = presets,
            numberOfBands = levels.size
        )
    }

    fun setBassBoost(percent: Int) {
        _state.value = _state.value.copy(bassBoostStrength = percent)
        audioFxController.setBassBoost(percent)
    }

    fun setVirtualizer(percent: Int) {
        _state.value = _state.value.copy(virtualizerStrength = percent)
        audioFxController.setVirtualizer(percent)
    }

    fun setTransientBypass(bypassed: Boolean) {
        audioFxController.setTransientBypass(bypassed)
        val levels = audioFxController.getCurrentBandLevels()
        _state.value = _state.value.copy(
            isBypassed = bypassed,
            bandLevels = levels
        )
    }
}
