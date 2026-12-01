package com.pixelpushers.sonixa.ui.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
        else -> if (isDark) Color(0xFF0F1115) else Color(0xFFF5F7FA)
    }

    LaunchedEffect(Unit) {
        delay(1800)
        onSplashFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        // Ambient background radial glow
        Box(
            modifier = Modifier
                .size(320.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF5BE0B3).copy(alpha = 0.18f),
                            Color(0xFFA78BFA).copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(260.dp),
                contentAlignment = Alignment.Center
            ) {
                // Rotating Material Loading Shapes
                val rotTransition = rememberInfiniteTransition(label = "material_loader_rotation")
                val rotationAngle by rotTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(4000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "rotation"
                )

                // Shape 1: Circle ring pulse
                val ring1Transition = rememberInfiniteTransition(label = "ring1")
                val ring1Scale by ring1Transition.animateFloat(
                    initialValue = 0.8f,
                    targetValue = 1.6f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1800, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ring1Scale"
                )
                val ring1Alpha by ring1Transition.animateFloat(
                    initialValue = 0.8f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1800, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ring1Alpha"
                )

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .graphicsLayer {
                            scaleX = ring1Scale
                            scaleY = ring1Scale
                            alpha = ring1Alpha
                        }
                        .border(2.5.dp, Color(0xFF5BE0B3), CircleShape)
                )

                // Shape 2: Asymmetric Squircle morphing ring
                val ring2Transition = rememberInfiniteTransition(label = "ring2")
                val ring2Scale by ring2Transition.animateFloat(
                    initialValue = 0.8f,
                    targetValue = 1.6f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1800, easing = FastOutSlowInEasing),
                        initialStartOffset = StartOffset(900),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ring2Scale"
                )
                val ring2Alpha by ring2Transition.animateFloat(
                    initialValue = 0.8f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1800, easing = FastOutSlowInEasing),
                        initialStartOffset = StartOffset(900),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ring2Alpha"
                )

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .graphicsLayer {
                            scaleX = ring2Scale
                            scaleY = ring2Scale
                            rotationZ = rotationAngle
                            alpha = ring2Alpha
                        }
                        .border(2.5.dp, Color(0xFFA78BFA), RoundedCornerShape(topStart = 48.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 48.dp))
                )

                // Shape 3: Third accent pulse ring
                val ring3Transition = rememberInfiniteTransition(label = "ring3")
                val ring3Scale by ring3Transition.animateFloat(
                    initialValue = 0.8f,
                    targetValue = 1.6f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1800, easing = FastOutSlowInEasing),
                        initialStartOffset = StartOffset(450),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ring3Scale"
                )
                val ring3Alpha by ring3Transition.animateFloat(
                    initialValue = 0.8f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1800, easing = FastOutSlowInEasing),
                        initialStartOffset = StartOffset(450),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ring3Alpha"
                )

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .graphicsLayer {
                            scaleX = ring3Scale
                            scaleY = ring3Scale
                            rotationZ = -rotationAngle * 0.75f
                            alpha = ring3Alpha
                        }
                        .border(2.5.dp, Color(0xFF38BDF8), RoundedCornerShape(24.dp))
                )

                // Center Sonixa Logo Image with smooth breathing scale animation
                val logoTransition = rememberInfiniteTransition(label = "logo_pop")
                val logoScale by logoTransition.animateFloat(
                    initialValue = 0.95f,
                    targetValue = 1.08f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "logoScale"
                )

                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Sonixa Logo",
                    modifier = Modifier
                        .size(130.dp)
                        .graphicsLayer {
                            scaleX = logoScale
                            scaleY = logoScale
                        }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // App Name & Tagline
            Text(
                text = "Sonixa",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = if (isDark) Color.White else Color(0xFF14171C)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "High-Resolution Audio Experience",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                color = if (isDark) Color(0xFFA3A9B5) else Color(0xFF586070)
            )
        }
    }
}
