package com.pixelpushers.sonixa.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pixelpushers.sonixa.data.local.entity.SongEntity

@Composable
fun MiniPlayerPill(
    song: SongEntity?,
    isPlaying: Boolean,
    vibrationEnabled: Boolean = true,
    materialDesignEnabled: Boolean = true,
    glassmorphicLevel: Int = 3,
    currentPositionMs: Long = 0L,
    totalDurationMs: Long = 0L,
    swipeGesturesEnabled: Boolean = true,
    defaultSongThumbnailIndex: Int = 0,
    customSongThumbnailUri: String? = null,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit = {},
    isSleepTimerActive: Boolean = false,
    sleepTimerRemainingMs: Long = 0L,
    onClick: () -> Unit,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier,
    onToggleFavorite: () -> Unit = {}
) {
    if (song == null) return
    val haptic = LocalHapticFeedback.current

    var shapeStateIndex by remember { mutableIntStateOf(0) }
    var dragAmountTotal by remember { mutableFloatStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "mini_player_rotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val currentThumbnailShape = remember(shapeStateIndex) {
        when (shapeStateIndex % 4) {
            0 -> CircleShape
            1 -> RoundedCornerShape(topStart = 20.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 20.dp)
            2 -> RoundedCornerShape(topStart = 8.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 8.dp)
            else -> RoundedCornerShape(14.dp)
        }
    }

    var verticalDragY by remember { mutableFloatStateOf(0f) }

    val pillModifier = if (swipeGesturesEnabled) {
        Modifier
            .fillMaxSize()
            .pointerInput(song) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        if (dragAmount > 0) {
                            verticalDragY += dragAmount
                        }
                    },
                    onDragEnd = {
                        if (verticalDragY > 70f) {
                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDismiss()
                        }
                        verticalDragY = 0f
                    }
                )
            }
            .pointerInput(song) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragAmountTotal > 40f) {
                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPreviousTrack()
                        } else if (dragAmountTotal < -40f) {
                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNextTrack()
                        }
                        dragAmountTotal = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAmountTotal += dragAmount
                    }
                )
            }
            .clickable { onClick() }
    } else {
        Modifier
            .fillMaxSize()
            .clickable { onClick() }
    }

    Box(
        modifier = modifier
            .fillMaxWidth(0.9f)
            .height(64.dp)
    ) {
        GlassPill(
            glassmorphicLevel = glassmorphicLevel,
            modifier = pillModifier,
            cornerRadius = 36.dp
        ) {
            val heartScale by animateFloatAsState(
                targetValue = if (song?.isFavorite == true) 1.25f else 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "mini_player_heart_scale"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Album Artwork CD Thumbnail
                AnimatedContent(
                    targetState = song,
                    contentKey = { it?.id to it?.artworkUri },
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.85f, animationSpec = tween(300)))
                            .togetherWith(fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 1.15f, animationSpec = tween(300)))
                    },
                    label = "mini_player_art_transition"
                ) { animatedSong ->
                    MiniPlayerCdThumbnail(
                        song = animatedSong,
                        isPlaying = isPlaying,
                        rotationAngle = rotationAngle,
                        defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                        customSongThumbnailUri = customSongThumbnailUri,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Animated Title & Artist
                AnimatedContent(
                    targetState = song,
                    contentKey = { it?.id to it?.title },
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = tween(300)) { it / 2 })
                            .togetherWith(fadeOut(animationSpec = tween(300)) + slideOutVertically(animationSpec = tween(300)) { -it / 2 })
                    },
                    modifier = Modifier.weight(1f),
                    label = "mini_player_text_transition"
                ) { animatedSong ->
                    val targetSong = animatedSong ?: return@AnimatedContent
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = targetSong.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .basicMarquee(iterations = 1)
                            )
                            if (isSleepTimerActive) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val minutes = (sleepTimerRemainingMs / 1000) / 60
                                    val seconds = (sleepTimerRemainingMs / 1000) % 60
                                    val timeStr = if (sleepTimerRemainingMs == -1L) "End of track" else if (minutes > 0) "${minutes}m" else "${seconds}s"
                                    Text(
                                        text = "⏱️ $timeStr",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = targetSong.artist,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Connected Button Group Controls for Material Design
                if (materialDesignEnabled) {
                    Row(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(topStart = 17.dp, bottomStart = 17.dp, topEnd = 4.dp, bottomEnd = 4.dp))
                                .clickable {
                                    if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onPreviousTrack()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Previous song",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable {
                                    if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onToggleFavorite()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (song.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer(scaleX = heartScale, scaleY = heartScale)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable {
                                    if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTogglePlayPause()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 17.dp, bottomEnd = 17.dp))
                                .clickable {
                                    if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onNextTrack()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next song",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    IconButton(
                        onClick = {
                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPreviousTrack()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous song",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleFavorite()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (song.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer(scaleX = heartScale, scaleY = heartScale)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTogglePlayPause()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNextTrack()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next song",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Bottom Progress Bar Strip
        if (totalDurationMs > 0) {
            val progress = (currentPositionMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(2.dp)
                    .align(Alignment.BottomCenter)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

@Composable
fun MiniPlayerCdThumbnail(
    song: SongEntity?,
    isPlaying: Boolean,
    rotationAngle: Float,
    defaultSongThumbnailIndex: Int,
    customSongThumbnailUri: String?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .graphicsLayer {
                rotationZ = if (isPlaying) rotationAngle else 0f
            }
            .clip(CircleShape)
            .background(Color(0xFF141414))
            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Outer CD Grooves Surface
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val centerPt = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = size.minDimension / 2f

            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = maxRadius * 0.90f,
                center = centerPt,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = maxRadius * 0.80f,
                center = centerPt,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Song Thumbnail Artwork Center Sticker
        Box(
            modifier = Modifier
                .fillMaxSize(0.68f)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            var isError by remember(song?.artworkUri) { mutableStateOf(false) }
            if (!song?.artworkUri.isNullOrBlank() && !isError) {
                AsyncImage(
                    model = song?.artworkUri,
                    contentDescription = "Album cover",
                    contentScale = ContentScale.Crop,
                    onError = { isError = true },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                DefaultSongPlaceholder(
                    styleIndex = defaultSongThumbnailIndex,
                    customUri = customSongThumbnailUri,
                    modifier = Modifier.fillMaxSize(),
                    iconSize = 12.dp
                )
            }
        }

        // Center Spindle Hole with Silver Ring
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(Color(0xFF0F1115))
                .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
        )
    }
}
