package com.pixelpushers.sonixa.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    glassmorphicLevel: Int = 3,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f

    if (glassmorphicLevel == 0) {
        val solidModifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
        if (onClick != null) {
            Box(modifier = solidModifier.clickable { onClick() }) { content() }
        } else {
            Box(modifier = solidModifier) { content() }
        }
        return
    }

    val alphaMultiplier = glassmorphicLevel / 5f
    val elevation = (glassmorphicLevel * 5).dp

    val glassBackground = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.15f * alphaMultiplier + 0.1f),
                Color.White.copy(alpha = 0.05f * alphaMultiplier),
                Color(0xEE12151E).copy(alpha = 0.5f + 0.5f * alphaMultiplier)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.8f + 0.2f * alphaMultiplier),
                Color(0xE6F0F4F8).copy(alpha = 0.7f + 0.3f * alphaMultiplier)
            )
        )
    }

    val glassBorder = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.7f * alphaMultiplier),
                Color.White.copy(alpha = 0.25f * alphaMultiplier),
                Color.Transparent
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.5f * alphaMultiplier),
                Color.Transparent
            )
        )
    }

    val boxModifier = modifier
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.3f * alphaMultiplier),
            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f * alphaMultiplier)
        )
        .clip(shape)
        .background(glassBackground)
        .border(width = (0.5f + 0.2f * glassmorphicLevel).dp, brush = glassBorder, shape = shape)

    if (onClick != null) {
        Box(modifier = boxModifier.clickable { onClick() }) { content() }
    } else {
        Box(modifier = boxModifier) { content() }
    }
}
