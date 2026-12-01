package com.pixelpushers.sonixa.ui.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelpushers.sonixa.R
import com.pixelpushers.sonixa.data.preferences.AppTheme
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    appTheme: AppTheme = AppTheme.SYSTEM,
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSystemDark = isSystemInDarkTheme()
    val isNightTime = remember {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        hour < 6 || hour >= 18
    }
    val isDark = when (appTheme) {
        AppTheme.SYSTEM -> isSystemDark
        AppTheme.LIGHT -> false
        AppTheme.DARK, AppTheme.BLACK -> true
        AppTheme.DAY_NIGHT_AUTO -> isNightTime
    }

    val backgroundColor = when (appTheme) {
        AppTheme.BLACK -> Color.Black
        AppTheme.LIGHT -> Color(0xFFF5F7FA)
        else -> if (isDark) Color(0xFF0C0E12) else Color(0xFFF5F7FA)
    }

    var startAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2200)
        onSplashFinished()
    }

    val entranceAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "entranceAlpha"
    )

    val entranceScale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.82f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "entranceScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "splash_infinite")

    // Continuous rotation for outer spectrum halo
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotationAngle"
    )

    // Breathing pulse for center logo container
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Shimmer wave offset for text gradient
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        // Multi-layered Ambient Radial Backlight Glow
        Box(
            modifier = Modifier
                .size(380.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF5BE0B3).copy(alpha = if (isDark) 0.22f else 0.16f),
                            Color(0xFFA78BFA).copy(alpha = if (isDark) 0.14f else 0.10f),
                            Color(0xFF38BDF8).copy(alpha = if (isDark) 0.08f else 0.04f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .graphicsLayer {
                    alpha = entranceAlpha
                    scaleX = entranceScale
                    scaleY = entranceScale
                }
        ) {
            Box(
                modifier = Modifier.size(280.dp),
                contentAlignment = Alignment.Center
            ) {
                // 1. Pulsating Ring 1 (Mint Glow)
                val ring1Scale by infiniteTransition.animateFloat(
                    initialValue = 0.85f,
                    targetValue = 1.55f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ring1Scale"
                )
                val ring1Alpha by infiniteTransition.animateFloat(
                    initialValue = 0.7f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ring1Alpha"
                )

                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .graphicsLayer {
                            scaleX = ring1Scale
                            scaleY = ring1Scale
                            alpha = ring1Alpha
                        }
                        .border(2.dp, Color(0xFF5BE0B3), CircleShape)
                )

                // 2. Pulsating Ring 2 (Purple Squircle)
                val ring2Scale by infiniteTransition.animateFloat(
                    initialValue = 0.85f,
                    targetValue = 1.55f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, easing = FastOutSlowInEasing),
                        initialStartOffset = StartOffset(1000),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ring2Scale"
                )
                val ring2Alpha by infiniteTransition.animateFloat(
                    initialValue = 0.7f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, easing = FastOutSlowInEasing),
                        initialStartOffset = StartOffset(1000),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ring2Alpha"
                )

                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .graphicsLayer {
                            scaleX = ring2Scale
                            scaleY = ring2Scale
                            rotationZ = rotationAngle
                            alpha = ring2Alpha
                        }
                        .border(2.dp, Color(0xFFA78BFA), RoundedCornerShape(topStart = 42.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 42.dp))
                )

                // 3. Audio Equalizer Circular Spectrum Bars Canvas
                Canvas(
                    modifier = Modifier
                        .size(240.dp)
                        .graphicsLayer {
                            rotationZ = rotationAngle
                        }
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseRadius = 100.dp.toPx()
                    val barCount = 28
                    val barWidth = 3.dp.toPx()

                    for (i in 0 until barCount) {
                        val angleRad = (i.toFloat() / barCount.toFloat()) * (2f * Math.PI.toFloat())
                        val barHeight = ((sin(i * 1.5f + rotationAngle * 0.05f) + 1f) / 2f * 18.dp.toPx() + 6.dp.toPx())

                        val startX = center.x + baseRadius * cos(angleRad)
                        val startY = center.y + baseRadius * sin(angleRad)
                        val endX = center.x + (baseRadius + barHeight) * cos(angleRad)
                        val endY = center.y + (baseRadius + barHeight) * sin(angleRad)

                        val barColor = if (i % 2 == 0) Color(0xFF5BE0B3).copy(alpha = 0.65f) else Color(0xFFA78BFA).copy(alpha = 0.65f)

                        drawLine(
                            color = barColor,
                            start = Offset(startX, startY),
                            end = Offset(endX, endY),
                            strokeWidth = barWidth
                        )
                    }
                }

                // 4. Center Glassmorphic Logo Container Card
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .shadow(
                            elevation = 20.dp,
                            shape = CircleShape,
                            spotColor = Color(0xFF5BE0B3).copy(alpha = 0.5f),
                            ambientColor = Color(0xFFA78BFA).copy(alpha = 0.3f)
                        )
                        .clip(CircleShape)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = if (isDark) listOf(
                                    Color.White.copy(alpha = 0.18f),
                                    Color.White.copy(alpha = 0.05f)
                                ) else listOf(
                                    Color.White.copy(alpha = 0.95f),
                                    Color.White.copy(alpha = 0.80f)
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF5BE0B3).copy(alpha = 0.8f),
                                    Color(0xFFA78BFA).copy(alpha = 0.8f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "Sonixa Logo",
                        modifier = Modifier.size(110.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Brand Name with Animated Shimmer Gradient
            val titleGradient = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF5BE0B3),
                    Color(0xFFA78BFA),
                    Color(0xFF38BDF8),
                    Color(0xFF5BE0B3)
                ),
                startX = shimmerOffset,
                endX = shimmerOffset + 400f
            )

            Text(
                text = "Sonixa",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.5.sp,
                style = androidx.compose.ui.text.TextStyle(
                    brush = titleGradient
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "High-Resolution Audio Engine",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.2.sp,
                color = if (isDark) Color(0xFFA3A9B5) else Color(0xFF586070)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Lossless Audiophile Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
                    )
                    .border(
                        width = 1.dp,
                        color = Color(0xFF5BE0B3).copy(alpha = 0.4f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF5BE0B3))
                    )
                    Text(
                        text = "24-BIT / 96kHz BIT-PERFECT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = if (isDark) Color(0xFF5BE0B3) else Color(0xFF0B7A5A)
                    )
                }
            }
        }
    }
}
