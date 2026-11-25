package com.pixelpushers.sonixa.ui.sleeptimer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SleepTimerSheet(
    isTimerActive: Boolean = false,
    sleepTimerRemainingMs: Long = 0L,
    defaultMinutes: Int = 15,
    onDismiss: () -> Unit,
    onStartTimer: (minutes: Int) -> Unit,
    onStopTimer: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    materialDesignEnabled: Boolean = true
) {
    val sheetState = rememberModalBottomSheetState()
    var selectedMinutes by remember { mutableIntStateOf(if (defaultMinutes == 0) 15 else defaultMinutes) }
    var hasUserChangedOption by remember { mutableStateOf(false) }

    val options = listOf(15, 30, 45, 60, -1) // -1 for End of track

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isTimerActive) "Sleep Timer Active" else "Sleep Timer",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Timer Option Segmented Group (Always available so user can pick to override)
            if (materialDesignEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    options.forEachIndexed { index, min ->
                        val isSelected = selectedMinutes == min
                        val labelText = if (min == -1) "End of Track" else "$min min"
                        val shape = when (index) {
                            0 -> RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 6.dp, bottomEnd = 6.dp)
                            options.size - 1 -> RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp)
                            else -> RoundedCornerShape(6.dp)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(shape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable {
                                    selectedMinutes = min
                                    hasUserChangedOption = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = labelText,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    options.forEach { min ->
                        val isSelected = selectedMinutes == min
                        val labelText = if (min == -1) "End of Track" else "$min min"

                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedMinutes = min
                                hasUserChangedOption = true
                            },
                            label = { Text(labelText) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.Black
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Display current running timer time in between the time group button and primary CTA button
            if (isTimerActive) {
                val timerText = if (sleepTimerRemainingMs == -1L) {
                    "Timer active: Will stop at end of current track"
                } else {
                    val sec = (sleepTimerRemainingMs / 1000) % 60
                    val min = (sleepTimerRemainingMs / 1000) / 60
                    "Timer active: ${String.format(Locale.ROOT, "%d:%02d", min, sec)} remaining"
                }
                Text(
                    text = timerText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            } else if (defaultMinutes == 0) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Text(
                        text = "Default timer is not set.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Configure in Settings →",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable {
                            onDismiss()
                            onOpenSettings()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary CTA Button
            val showStopCta = isTimerActive && !hasUserChangedOption
            val buttonText = when {
                showStopCta -> "Stop Timer"
                isTimerActive -> "Update Timer"
                else -> "Start Timer"
            }
            val buttonContainerColor = if (showStopCta) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary
            val buttonTextColor = if (showStopCta) Color.White else Color.Black

            Button(
                onClick = {
                    if (showStopCta) {
                        onStopTimer()
                    } else {
                        onStartTimer(selectedMinutes)
                    }
                    onDismiss()
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonContainerColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = buttonText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = buttonTextColor
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
