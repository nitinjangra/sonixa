package com.pixelpushers.sonixa.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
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
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f

    if (glassmorphicLevel == 0) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            content()
        }
        return
    }

    val alphaMultiplier = glassmorphicLevel / 5f
    val elevation = (glassmorphicLevel * 6).dp

    val glassBackground = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.2f * alphaMultiplier + 0.1f),
                Color.White.copy(alpha = 0.08f * alphaMultiplier),
                Color(0xFA0D1017).copy(alpha = 0.6f + 0.4f * alphaMultiplier)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White,
                Color(0xFAEDF2F7)
            )
        )
    }

    val glassBorder = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.8f * alphaMultiplier),
                Color.White.copy(alpha = 0.3f * alphaMultiplier),
                Color.Transparent
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.6f * alphaMultiplier),
                Color.Transparent
            )
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.4f * alphaMultiplier),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f * alphaMultiplier)
            )
            .clip(shape)
            .background(glassBackground)
            .border(width = (0.5f + 0.3f * glassmorphicLevel).dp, brush = glassBorder, shape = shape)
    ) {
        content()
    }
}
