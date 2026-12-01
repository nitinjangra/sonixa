package com.pixelpushers.sonixa.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassPill(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 32.dp,
    glassmorphicLevel: Int = 3,
    materialDesignEnabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)

    if (materialDesignEnabled) {
        if (onClick != null) {
            Surface(
                onClick = onClick,
                shape = shape,
                tonalElevation = (glassmorphicLevel * 2).dp,
                modifier = modifier
            ) {
                content()
            }
        } else {
            Surface(
                shape = shape,
                tonalElevation = (glassmorphicLevel * 2).dp,
                modifier = modifier
            ) {
                content()
            }
        }
        return
    }

    val isBlackTheme = MaterialTheme.colorScheme.background == Color.Black
    val isDark = isBlackTheme || MaterialTheme.colorScheme.background.red < 0.5f

    if (glassmorphicLevel == 0) {
        val solidColor = when {
            isBlackTheme -> Color(0xFF121212)
            isDark -> MaterialTheme.colorScheme.surfaceVariant
            else -> Color.White
        }
        Box(
            modifier = modifier
                .clip(shape)
                .background(solidColor)
        ) {
            content()
        }
        return
    }

    val alphaMultiplier = glassmorphicLevel / 5f
    val elevation = (glassmorphicLevel * 8).dp

    val specularHighlight = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.22f * alphaMultiplier + 0.05f),
            Color.Transparent
        ),
        radius = 500f
    )

    val glassBorderColor = if (isDark) {
        Color.White.copy(alpha = 0.12f + 0.18f * alphaMultiplier)
    } else {
        Color.White.copy(alpha = 0.6f + 0.3f * alphaMultiplier)
    }

    val glassBackground = when {
        isBlackTheme -> {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.18f * alphaMultiplier + 0.05f),
                    Color(0xFF1E222B).copy(alpha = 0.75f + 0.20f * alphaMultiplier),
                    Color.Black.copy(alpha = 0.90f)
                )
            )
        }
        isDark -> {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.35f * alphaMultiplier + 0.10f),
                    Color(0xFF232833).copy(alpha = 0.65f + 0.25f * alphaMultiplier),
                    Color(0xFF0F1115).copy(alpha = 0.85f + 0.15f * alphaMultiplier)
                )
            )
        }
        else -> {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.85f + 0.15f * alphaMultiplier),
                    Color(0xFFF1F5F9).copy(alpha = 0.70f + 0.20f * alphaMultiplier),
                    Color(0xFFE2E8F0).copy(alpha = 0.85f + 0.15f * alphaMultiplier)
                )
            )
        }
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.5f * alphaMultiplier),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f * alphaMultiplier)
            )
            .clip(shape)
            .background(glassBackground)
            .background(specularHighlight)
            .border(width = 1.dp, color = glassBorderColor, shape = shape)
    ) {
        content()
    }
}
