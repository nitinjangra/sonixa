package com.pixelpushers.sonixa.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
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
    val elevation = (glassmorphicLevel * 7).dp

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && glassmorphicLevel >= 4) {
        Modifier.graphicsLayer {
            renderEffect = android.graphics.RenderEffect.createBlurEffect(
                glassmorphicLevel * 6f,
                glassmorphicLevel * 6f,
                android.graphics.Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        }
    } else {
        Modifier
    }

    val glassBackground = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.3f * alphaMultiplier + 0.15f),
                Color.White.copy(alpha = 0.12f * alphaMultiplier + 0.05f),
                Color(0xFF080B10).copy(alpha = 0.75f + 0.24f * alphaMultiplier)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.9f + 0.1f * alphaMultiplier),
                Color(0xFFE2E8F0).copy(alpha = 0.85f + 0.15f * alphaMultiplier)
            )
        )
    }

    val glassBorder = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.85f * alphaMultiplier),
                Color.White.copy(alpha = 0.35f * alphaMultiplier),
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

    val rootModifier = modifier
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.4f * alphaMultiplier),
            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f * alphaMultiplier)
        )
        .clip(shape)

    val innerContainer = @Composable {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier) // Blur applies ONLY to background layer
                .background(glassBackground)
                .border(width = (0.75f + 0.35f * glassmorphicLevel).dp, brush = glassBorder, shape = shape)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                content()
            }
        }
    }

    if (onClick != null) {
        Box(modifier = rootModifier.clickable { onClick() }) {
            innerContainer()
        }
    } else {
        Box(modifier = rootModifier) {
            innerContainer()
        }
    }
}
