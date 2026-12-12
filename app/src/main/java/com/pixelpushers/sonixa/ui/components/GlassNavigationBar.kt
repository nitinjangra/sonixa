package com.pixelpushers.sonixa.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class MainTab(
    val title: String,
    val icon: ImageVector,
    val accessibilityName: String
) {
    LIBRARY("Library", Icons.Default.Book, "Music Library"),
    SEARCH("Search", Icons.Default.Search, "Search Music"),
    PLAYLISTS("Playlists", Icons.AutoMirrored.Filled.QueueMusic, "Playlists"),
    SETTINGS("Settings", Icons.Default.Settings, "Settings")
}

@Composable
fun GlassNavigationBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    onTabReselected: (MainTab) -> Unit = {},
    vibrationEnabled: Boolean = true,
    materialDesignEnabled: Boolean = true,
    glassmorphicLevel: Int = 3,
    showHomePillLabels: Boolean = true,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    val content = @Composable {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab

                val backgroundColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    label = "tab_bg"
                )

                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "tab_content"
                )

                val tabScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.06f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "tab_scale"
                )

                Column(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = tabScale
                            scaleY = tabScale
                        }
                        .clip(RoundedCornerShape(20.dp))
                        .background(backgroundColor)
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (isSelected) {
                                onTabReselected(tab)
                            } else {
                                onTabSelected(tab)
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val iconSize = if (showHomePillLabels) 20.dp else 26.dp
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.accessibilityName,
                        tint = contentColor,
                        modifier = Modifier.size(iconSize)
                    )
                    if (showHomePillLabels) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.title,
                            color = contentColor,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    if (materialDesignEnabled) {
        Surface(
            modifier = modifier
                .width(260.dp)
                .height(72.dp),
            shape = RoundedCornerShape(36.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 8.dp
        ) {
            content()
        }
    } else {
        GlassPill(
            glassmorphicLevel = glassmorphicLevel,
            materialDesignEnabled = false,
            modifier = modifier
                .width(260.dp)
                .height(68.dp),
            cornerRadius = 36.dp
        ) {
            content()
        }
    }
}
