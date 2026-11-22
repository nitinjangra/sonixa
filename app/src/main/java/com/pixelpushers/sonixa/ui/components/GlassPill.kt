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
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f

    // Ultra-luxurious multi-stop frosted glass gradient fill
    val glassBackgroundBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0x70FFFFFF), // Crystalline top edge highlight
                Color(0x2EFFFFFF), // Translucent light refraction body
                Color(0xFA0D1017)  // Deep rich frosted glass base with high contrast
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFAEDF2F7)
            )
        )
    }

    // Refractive 3D specular border gradient (brilliant rim fading down)
    val glassBorderBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFFFF), // Bright specular highlight edge
                Color(0x77FFFFFF),
                Color(0x22FFFFFF),
                Color(0x55000000)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xCC000000),
                Color(0x44000000),
                Color(0x11000000)
            )
        )
    }

    val glowSpotColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.55f else 0.35f)

    Box(
        modifier = modifier
            .shadow(
                elevation = 28.dp,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.75f),
                spotColor = glowSpotColor
            )
            .clip(shape)
            .background(glassBackgroundBrush)
            .border(width = 1.5.dp, brush = glassBorderBrush, shape = shape)
    ) {
        // Top Specular Crystalline Reflection Shine Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.35f else 0.6f),
                            Color.White.copy(alpha = if (isDark) 0.10f else 0.2f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = 120f
                    )
                )
        )
        content()
    }
}
