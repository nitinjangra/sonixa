package com.pixelpushers.sonixa.ui.equalizer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelpushers.sonixa.data.preferences.HandOrientation
import com.pixelpushers.sonixa.service.EqualizerState
import com.pixelpushers.sonixa.ui.components.GlassCard
import com.pixelpushers.sonixa.ui.components.VisualizerSpectrumCanvas

@Composable
fun EqualizerScreen(
    state: EqualizerState,
    onToggleEnabled: (Boolean) -> Unit,
    onBandLevelChange: (Int, Int) -> Unit,
    onPresetSelect: (Int) -> Unit,
    onBassBoostChange: (Int) -> Unit,
    onVirtualizerChange: (Int) -> Unit,
    onTransientBypassChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    glassmorphicLevel: Int = 3,
    materialDesignEnabled: Boolean = true,
    handOrientation: HandOrientation = HandOrientation.RIGHT,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    BackHandler {
        onBack()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable { }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Text(
                    text = "Equalizer",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Switch(
                    checked = state.isEnabled,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleEnabled(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Real-time Audio Visualizer Spectrum Card (if enabled)
            if (state.isEnabled) {
                GlassCard(
                    glassmorphicLevel = glassmorphicLevel,
                    materialDesignEnabled = materialDesignEnabled,
                    cornerRadius = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(70.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        VisualizerSpectrumCanvas(
                            waveform = null,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // A/B Comparison Toggle
            if (state.isEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (state.isBypassed) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTransientBypassChange(!state.isBypassed)
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                            contentDescription = null,
                            tint = if (state.isBypassed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = if (state.isBypassed) "A/B Test: Comparing FLAT (Bypassed)" else "A/B Test: Custom DSP Active",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Tap to instantly compare Flat vs Custom profile",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = if (state.isBypassed) "FLAT" else "CUSTOM",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = if (state.isBypassed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Presets Row / Connected Button Group
            if (materialDesignEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(3.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    state.presets.forEachIndexed { index, preset ->
                        val isSelected = state.currentPreset == index
                        val shape = when (index) {
                            0 -> RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp, topEnd = 6.dp, bottomEnd = 6.dp)
                            state.presets.size - 1 -> RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp)
                            else -> RoundedCornerShape(6.dp)
                        }

                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(shape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPresetSelect(index)
                                }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    state.presets.forEachIndexed { index, preset ->
                        val isSelected = state.currentPreset == index
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPresetSelect(index)
                            },
                            label = { Text(preset) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onBackground,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.Black
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            val screenHeight = LocalConfiguration.current.screenHeightDp.dp
            val sliderTrackHeight = screenHeight * 0.36f

            // 5-Band Equalizer Card with True Vertical Sliders (36% Viewport Height, Greyed out when disabled)
            GlassCard(
                glassmorphicLevel = glassmorphicLevel,
                materialDesignEnabled = materialDesignEnabled,
                cornerRadius = 24.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer(alpha = if (state.isEnabled) 1.0f else 0.4f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isLeft = handOrientation == HandOrientation.LEFT
                    val indices = if (isLeft) state.bandFrequenciesHz.indices.reversed() else state.bandFrequenciesHz.indices
                    indices.forEach { bandIndex ->
                        val freqHz = state.bandFrequenciesHz[bandIndex]
                        val freqLabel = if (freqHz >= 1000) "${freqHz / 1000} kHz" else "$freqHz Hz"
                        val levelDb = state.bandLevels.getOrElse(bandIndex) { 0 }
                        val dbLabel = "${if (levelDb > 0) "+" else ""}$levelDb dB"

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(60.dp)
                        ) {
                            Text(
                                text = dbLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Box(
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(sliderTrackHeight),
                                contentAlignment = Alignment.Center
                            ) {
                                VerticalSlider(
                                    value = levelDb.toFloat(),
                                    onValueChange = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onBandLevelChange(bandIndex, it.toInt())
                                    },
                                    valueRange = -12f..12f,
                                    enabled = state.isEnabled,
                                    activeColor = MaterialTheme.colorScheme.primary,
                                    inactiveColor = if (materialDesignEnabled) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.background,
                                    thumbColor = if (materialDesignEnabled) MaterialTheme.colorScheme.primary else Color.White,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = freqLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bass Boost
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bass boost",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.bassBoostStrength}%",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Slider(
                    value = state.bassBoostStrength.toFloat(),
                    onValueChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBassBoostChange(it.toInt())
                    },
                    valueRange = 0f..100f,
                    enabled = state.isEnabled,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Virtualizer
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Virtualizer",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.virtualizerStrength}%",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Slider(
                    value = state.virtualizerStrength.toFloat(),
                    onValueChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onVirtualizerChange(it.toInt())
                    },
                    valueRange = 0f..100f,
                    enabled = state.isEnabled,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun VerticalSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    activeColor: Color,
    inactiveColor: Color,
    thumbColor: Color
) {
    val rangeSpan = valueRange.endInclusive - valueRange.start

    Box(
        modifier = modifier
            .semantics {
                contentDescription = "Equalizer Frequency Band Slider"
                stateDescription = "${if (value > 0) "+" else ""}${value.toInt()} dB"
            }
            .pointerInput(enabled, valueRange) {
                if (!enabled) return@pointerInput
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    val height = size.height.toFloat()
                    if (height > 0f) {
                        val deltaValue = (-dragAmount / height) * rangeSpan
                        val newValue = (value + deltaValue).coerceIn(valueRange)
                        onValueChange(newValue)
                    }
                }
            }
            .pointerInput(enabled, valueRange) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val height = size.height.toFloat()
                    if (height > 0f) {
                        val fraction = 1f - (offset.y / height).coerceIn(0f, 1f)
                        val newValue = valueRange.start + fraction * rangeSpan
                        onValueChange(newValue)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackWidth = 8.dp.toPx()
            val thumbRadius = 14.dp.toPx()
            val height = size.height
            val width = size.width
            val centerX = width / 2f

            // Inactive track
            drawRoundRect(
                color = inactiveColor,
                topLeft = Offset(centerX - trackWidth / 2f, 0f),
                size = Size(trackWidth, height),
                cornerRadius = CornerRadius(trackWidth / 2f, trackWidth / 2f)
            )

            val fraction = ((value - valueRange.start) / rangeSpan).coerceIn(0f, 1f)
            val activeHeight = height * fraction
            val activeTop = height - activeHeight

            // Active track
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(centerX - trackWidth / 2f, activeTop),
                size = Size(trackWidth, activeHeight),
                cornerRadius = CornerRadius(trackWidth / 2f, trackWidth / 2f)
            )

            // Thumb
            val thumbY = activeTop
            drawCircle(
                color = thumbColor,
                radius = thumbRadius,
                center = Offset(centerX, thumbY.coerceIn(thumbRadius, height - thumbRadius))
            )
        }
    }
}
