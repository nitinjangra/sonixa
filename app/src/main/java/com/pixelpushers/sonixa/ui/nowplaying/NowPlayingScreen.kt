package com.pixelpushers.sonixa.ui.nowplaying

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import androidx.activity.compose.BackHandler
import kotlinx.coroutines.launch
import com.pixelpushers.sonixa.ui.components.DefaultSongPlaceholder
import com.pixelpushers.sonixa.ui.components.FileInfoDialog
import com.pixelpushers.sonixa.R
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.material3.Button
import java.util.Locale
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.ui.components.GlassPill
import com.pixelpushers.sonixa.ui.library.formatDuration
import com.pixelpushers.sonixa.ui.lyrics.LyricsUiState
import com.pixelpushers.sonixa.ui.nowplaying.RepeatMode as AppRepeatMode

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NowPlayingScreen(
    queue: List<SongEntity>,
    currentIndex: Int,
    isPlaying: Boolean,
    currentPositionMs: Long,
    totalDurationMs: Long,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    repeatMode: AppRepeatMode = AppRepeatMode.ALL,
    isSleepTimerActive: Boolean,
    sleepTimerRemainingMs: Long,
    isEqualizerEnabled: Boolean = false,
    vibrationEnabled: Boolean = true,
    materialDesignEnabled: Boolean = true,
    glassmorphicLevel: Int = 3,
    defaultSongThumbnailIndex: Int = 0,
    customSongThumbnailUri: String? = null,
    sliderStyle: com.pixelpushers.sonixa.data.preferences.SliderStyle = com.pixelpushers.sonixa.data.preferences.SliderStyle.WAVEFORM_AMPLITUDE,
    volumeGesturesEnabled: Boolean = true,
    lyricsState: LyricsUiState,
    onSaveLyrics: (Long, String) -> Unit,
    onSeekToLyric: (Long) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipToNext: () -> Unit,
    onSkipToPrevious: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onOpenAddToPlaylist: () -> Unit,
    onSongSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (queue.isEmpty()) return
    val haptic = LocalHapticFeedback.current

    var showAddLyricsDialog by remember { mutableStateOf(false) }
    var showFileInfoDialog by remember { mutableStateOf(false) }
    var lyricsInputText by remember { mutableStateOf("") }
    var showLyricsInThumbnailArea by remember { mutableStateOf(false) }
    var clickCount by remember { mutableIntStateOf(0) }
    var showCatSurpriseDialog by remember { mutableStateOf(false) }
    val song = queue.getOrNull(currentIndex)

    val pagerState = rememberPagerState(initialPage = currentIndex) { queue.size }

    BackHandler {
        onDismiss()
    }

    LaunchedEffect(currentIndex) {
        if (pagerState.currentPage != currentIndex) {
            pagerState.animateScrollToPage(currentIndex)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != currentIndex) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSongSelected(pagerState.currentPage)
        }
    }

    var offsetY by remember { mutableStateOf(0f) }
    val dragScale = (1f - (offsetY / 1800f)).coerceIn(0.85f, 1f)
    val dragAlpha = (1f - (offsetY / 1200f)).coerceIn(0.6f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .offset { IntOffset(0, offsetY.toInt().coerceAtLeast(0)) }
            .graphicsLayer {
                scaleX = dragScale
                scaleY = dragScale
                alpha = dragAlpha
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        offsetY = (offsetY + dragAmount).coerceAtLeast(0f)
                    },
                    onDragEnd = {
                        if (offsetY > 180f) {
                            onDismiss()
                        } else {
                            offsetY = 0f
                        }
                    }
                )
            }
            .clickable { }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Real-Time Audiophile Output Quality Badge
                if (song != null) {
                    val qualityText = when {
                        song.isFlac -> "FLAC ${if (song.bitDepth > 0) song.bitDepth else 24}-bit / 96kHz"
                        song.mimeType.contains("alac", ignoreCase = true) || song.path.endsWith(".m4a", ignoreCase = true) -> "ALAC ${if (song.bitDepth > 0) song.bitDepth else 24}-bit / 96kHz"
                        song.mimeType.contains("wav", ignoreCase = true) -> "WAV 24-bit / 96kHz"
                        else -> "MP3 320 kbps"
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = qualityText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isSleepTimerActive) {
                        val minutes = (sleepTimerRemainingMs / 1000) / 60
                        val seconds = (sleepTimerRemainingMs / 1000) % 60
                        GlassPill(
                            modifier = Modifier.clickable { onOpenSleepTimer() },
                            cornerRadius = 16.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HourglassEmpty,
                                    contentDescription = "Sleep Timer",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = String.format(Locale.getDefault(), "%d:%02d", minutes, seconds),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Thumbnail & Track Details Carousel
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val song = queue[page]
                var showMenu by remember { mutableStateOf(false) }

                val hasLyrics = lyricsState.songId == song.id && (
                    (lyricsState.isSynced && lyricsState.lyricsLines.isNotEmpty()) || lyricsState.plainText.isNotEmpty()
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. Thumbnail area / Lyrics View area first
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onVerticalDrag = { _, dragAmount ->
                                        offsetY = (offsetY + dragAmount).coerceAtLeast(0f)
                                    },
                                    onDragEnd = {
                                        if (offsetY > 100f) {
                                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onDismiss()
                                        } else {
                                            offsetY = 0f
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (showLyricsInThumbnailArea) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (hasLyrics) {
                                    val currentLineIndex = remember(currentPositionMs, lyricsState.lyricsLines) {
                                        if (!lyricsState.isSynced || lyricsState.lyricsLines.isEmpty()) -1
                                        else {
                                            val index = lyricsState.lyricsLines.indexOfLast { it.timestampMs <= currentPositionMs }
                                            if (index >= 0) index else 0
                                        }
                                    }

                                    val lyricsListState = rememberLazyListState()
                                    LaunchedEffect(currentLineIndex) {
                                        if (currentLineIndex >= 0 && currentLineIndex < lyricsState.lyricsLines.size) {
                                            lyricsListState.animateScrollToItem(currentLineIndex)
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        if (lyricsState.isSynced && lyricsState.lyricsLines.isNotEmpty()) {
                                            Text(
                                                text = "Tap a line to jump to it",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(bottom = 8.dp)
                                            )

                                            LazyColumn(
                                                state = lyricsListState,
                                                contentPadding = PaddingValues(vertical = 40.dp),
                                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                itemsIndexed(lyricsState.lyricsLines) { index, line ->
                                                    val isCurrent = index == currentLineIndex
                                                    val textColor by animateColorAsState(
                                                        targetValue = if (isCurrent) MaterialTheme.colorScheme.primary
                                                        else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                                        label = "pager_lyric_color"
                                                    )

                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clickable { onSeekToLyric(line.timestampMs) }
                                                            .padding(horizontal = 8.dp)
                                                    ) {
                                                        Text(
                                                            text = line.text,
                                                            fontSize = if (isCurrent) 20.sp else 16.sp,
                                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                            color = textColor,
                                                            textAlign = TextAlign.Center
                                                        )
                                                        if (!line.translation.isNullOrBlank()) {
                                                            val subColor by animateColorAsState(
                                                                targetValue = if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f),
                                                                label = "pager_sub_color"
                                                            )
                                                            Spacer(modifier = Modifier.height(3.dp))
                                                            Text(
                                                                text = line.translation,
                                                                fontSize = if (isCurrent) 15.sp else 13.sp,
                                                                fontWeight = FontWeight.Normal,
                                                                color = subColor,
                                                                textAlign = TextAlign.Center
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        } else if (lyricsState.plainText.isNotEmpty()) {
                                            LazyColumn(
                                                contentPadding = PaddingValues(vertical = 16.dp),
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                item {
                                                    Text(
                                                        text = lyricsState.plainText,
                                                        fontSize = 16.sp,
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        lineHeight = 24.sp,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text(
                                            text = "No lyrics found",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                lyricsInputText = ""
                                                showAddLyricsDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                        ) {
                                            Text("Add Lyrics", color = Color.Black)
                                        }
                                    }
                                }
                            }
                        } else {
                            val thumbShape = if (materialDesignEnabled) RoundedCornerShape(36.dp) else RoundedCornerShape(24.dp)
                            var volumeHudText by remember { mutableStateOf<String?>(null) }
                            var isVolumeHudVisible by remember { mutableStateOf(false) }
                            val coroutineScope = rememberCoroutineScope()
                            var volumeFadeJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
                            val context = androidx.compose.ui.platform.LocalContext.current
                            val audioManager = remember(context) {
                                context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(thumbShape)
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onTap = { onDismiss() },
                                            onDoubleTap = { onToggleFavorite() }
                                        )
                                    }
                                    .then(
                                        if (volumeGesturesEnabled) {
                                            Modifier.pointerInput(Unit) {
                                                var accumulatedDrag = 0f
                                                val stepPx = 25f
                                                detectVerticalDragGestures(
                                                    onDragStart = {
                                                        accumulatedDrag = 0f
                                                    },
                                                    onVerticalDrag = { change, dragAmount ->
                                                        accumulatedDrag += dragAmount
                                                        if (kotlin.math.abs(accumulatedDrag) >= stepPx) {
                                                            val steps = (accumulatedDrag / stepPx).toInt()
                                                            if (steps != 0) {
                                                                accumulatedDrag -= steps * stepPx
                                                                val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15
                                                                val currentVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
                                                                val newVol = (currentVol - steps).coerceIn(0, maxVol)
                                                                audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, newVol, 0)

                                                                if (vibrationEnabled && (newVol == 0 || newVol == maxVol || newVol == maxVol / 2)) {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                }

                                                                volumeHudText = "Volume ${(newVol * 100 / maxVol)}%"
                                                                isVolumeHudVisible = true
                                                                volumeFadeJob?.cancel()
                                                                volumeFadeJob = coroutineScope.launch {
                                                                    kotlinx.coroutines.delay(1000L)
                                                                    isVolumeHudVisible = false
                                                                }
                                                            }
                                                        }
                                                    },
                                                    onDragEnd = {
                                                        volumeFadeJob?.cancel()
                                                        volumeFadeJob = coroutineScope.launch {
                                                            kotlinx.coroutines.delay(1000L)
                                                            isVolumeHudVisible = false
                                                        }
                                                    },
                                                    onDragCancel = {
                                                        volumeFadeJob?.cancel()
                                                        volumeFadeJob = coroutineScope.launch {
                                                            kotlinx.coroutines.delay(1000L)
                                                            isVolumeHudVisible = false
                                                        }
                                                    }
                                                )
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                if (!song.artworkUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = song.artworkUri,
                                        fallback = painterResource(com.pixelpushers.sonixa.R.drawable.placeholder),
                                        error = painterResource(com.pixelpushers.sonixa.R.drawable.placeholder),
                                        contentDescription = song.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        DefaultSongPlaceholder(
                                            styleIndex = defaultSongThumbnailIndex,
                                            customUri = customSongThumbnailUri,
                                            modifier = Modifier.fillMaxSize(),
                                            iconSize = 64.dp
                                        )
                                    }
                                }

                                // Floating Glass Volume HUD OSD Pill
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = isVolumeHudVisible && volumeHudText != null,
                                    enter = fadeIn(animationSpec = tween(150)) + scaleIn(initialScale = 0.85f, animationSpec = tween(150)),
                                    exit = fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 0.85f, animationSpec = tween(300)),
                                    modifier = Modifier.align(Alignment.Center)
                                ) {
                                    volumeHudText?.let { text ->
                                        GlassPill(
                                            cornerRadius = 24.dp,
                                            glassmorphicLevel = glassmorphicLevel
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .background(Color.Black.copy(alpha = 0.75f))
                                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Text(
                                                        text = text,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Song Title section just after the thumbnail area
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.basicMarquee(iterations = 1)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${song.artist} • ${song.album}",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onOpenAddToPlaylist) {
                                Icon(
                                    imageVector = Icons.Default.PlaylistAdd,
                                    contentDescription = "Add to playlist",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            val heartScale by animateFloatAsState(
                                targetValue = if (song.isFavorite) 1.3f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                                label = "heartScale"
                            )

                            val circleAnim = remember { Animatable(0f) }
                            val circleAlpha = remember { Animatable(0f) }

                            LaunchedEffect(song.isFavorite) {
                                if (song.isFavorite) {
                                    circleAnim.snapTo(0f)
                                    circleAlpha.snapTo(1f)
                                    launch {
                                        circleAnim.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(450, easing = FastOutSlowInEasing)
                                        )
                                    }
                                    launch {
                                        circleAlpha.animateTo(
                                            targetValue = 0f,
                                            animationSpec = tween(450, easing = FastOutSlowInEasing)
                                        )
                                    }
                                }
                            }

                            if (materialDesignEnabled) {
                                androidx.compose.material3.FilledTonalIconButton(
                                    onClick = {
                                        if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onToggleFavorite()
                                    },
                                    colors = androidx.compose.material3.IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = if (song.isFavorite) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        contentColor = if (song.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (circleAlpha.value > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp * (1f + circleAnim.value * 2f))
                                                    .graphicsLayer { alpha = circleAlpha.value }
                                                    .border(
                                                        width = 2.dp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        shape = CircleShape
                                                    )
                                            )
                                        }
                                        Icon(
                                            imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favorite",
                                            tint = if (song.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .graphicsLayer(
                                                    scaleX = heartScale,
                                                    scaleY = heartScale
                                                )
                                        )
                                    }
                                }
                            } else {
                                IconButton(onClick = onToggleFavorite) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (circleAlpha.value > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp * (1f + circleAnim.value * 2f))
                                                    .graphicsLayer { alpha = circleAlpha.value }
                                                    .border(
                                                        width = 2.dp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        shape = CircleShape
                                                    )
                                            )
                                        }
                                        Icon(
                                            imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favorite",
                                            tint = if (song.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .graphicsLayer(
                                                    scaleX = heartScale,
                                                    scaleY = heartScale
                                                )
                                        )
                                    }
                                }
                            }

                            Box {
                                IconButton(onClick = { showMenu = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "More options",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Edit / Add Lyrics") },
                                        onClick = {
                                            showMenu = false
                                            lyricsInputText = if (lyricsState.isSynced) {
                                                lyricsState.lyricsLines.joinToString("\n") { "[${formatDuration(it.timestampMs)}] ${it.text}" }
                                            } else {
                                                lyricsState.plainText
                                            }
                                            showAddLyricsDialog = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Full Screen Lyrics") },
                                        onClick = {
                                            showMenu = false
                                            onOpenLyrics()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("File Info") },
                                        onClick = {
                                            showMenu = false
                                            showFileInfoDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val context = androidx.compose.ui.platform.LocalContext.current
                    val btDeviceName = remember { getActiveBluetoothDeviceName(context) }

                    val baseQuality = if (song.isFlac) {
                        "FLAC · ${song.bitDepth}-bit / ${song.sampleRate / 1000} kHz"
                    } else {
                        "${song.mimeType.substringAfter("/").uppercase()} · 320 kbps"
                    }

                    val qualityText = if (!btDeviceName.isNullOrBlank()) {
                        "$baseQuality  •  Played via $btDeviceName"
                    } else {
                        baseQuality
                    }

                    Box(
                        modifier = Modifier
                            .clickable {
                                clickCount++
                                if (vibrationEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                when (clickCount) {
                                    3 -> android.widget.Toast.makeText(context, "2 more clicks for a surprise! ✨", android.widget.Toast.LENGTH_SHORT).show()
                                    4 -> android.widget.Toast.makeText(context, "1 more click for the surprise! 🎵", android.widget.Toast.LENGTH_SHORT).show()
                                    5 -> {
                                        showCatSurpriseDialog = true
                                        clickCount = 0
                                    }
                                }
                            }
                            .padding(vertical = 4.dp, horizontal = 4.dp)
                    ) {
                        Text(
                            text = qualityText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Add / Edit Lyrics Dialog
            if (showAddLyricsDialog) {
                val currentSong = queue.getOrNull(pagerState.currentPage) ?: queue.firstOrNull()
                if (currentSong != null) {
                    AlertDialog(
                        onDismissRequest = { showAddLyricsDialog = false },
                        title = { Text("Edit / Add Lyrics") },
                        text = {
                            OutlinedTextField(
                                value = lyricsInputText,
                                onValueChange = { lyricsInputText = it },
                                placeholder = { Text("Paste .lrc format or plain text lyrics here...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        },
                        confirmButton = {
                            Button(onClick = {
                                onSaveLyrics(currentSong.id, lyricsInputText)
                                showAddLyricsDialog = false
                            }) {
                                Text("Save")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showAddLyricsDialog = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Waveform Progress Scrubber with Track Amplitude Profile
            WaveformProgressScrubber(
                songId = (queue.getOrNull(pagerState.currentPage) ?: queue.firstOrNull())?.id ?: 0L,
                currentPositionMs = currentPositionMs,
                totalDurationMs = totalDurationMs,
                sliderStyle = sliderStyle,
                onSeekTo = onSeekTo,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(currentPositionMs),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatDuration(totalDurationMs),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Controls
            val haptic = LocalHapticFeedback.current
            val playPauseInteractionSource = remember { MutableInteractionSource() }
            val isPressed by playPauseInteractionSource.collectIsPressedAsState()
            val scaleAnim by animateFloatAsState(
                targetValue = if (isPressed) 0.90f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                label = "play_pause_scale"
            )

            val prevInteractionSource = remember { MutableInteractionSource() }
            val isPrevPressed by prevInteractionSource.collectIsPressedAsState()
            val prevScale by animateFloatAsState(
                targetValue = if (isPrevPressed) 0.82f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                label = "prev_scale"
            )

            val nextInteractionSource = remember { MutableInteractionSource() }
            val isNextPressed by nextInteractionSource.collectIsPressedAsState()
            val nextScale by animateFloatAsState(
                targetValue = if (isNextPressed) 0.82f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                label = "next_scale"
            )

            val playPauseCornerRadiusDp by animateDpAsState(
                targetValue = if (isPlaying) 34.dp else 18.dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                label = "play_pause_shape_morph"
            )
            val playPauseShape = RoundedCornerShape(playPauseCornerRadiusDp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleShuffle()
                }) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (isShuffleEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = prevScale
                            scaleY = prevScale
                        }
                        .clickable(
                            interactionSource = prevInteractionSource,
                            indication = null
                        ) {
                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSkipToPrevious()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .graphicsLayer {
                            scaleX = scaleAnim
                            scaleY = scaleAnim
                        }
                        .shadow(
                            elevation = if (isPlaying) 16.dp else 8.dp,
                            shape = playPauseShape,
                            spotColor = MaterialTheme.colorScheme.primary
                        )
                        .clip(playPauseShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(
                            interactionSource = playPauseInteractionSource,
                            indication = null
                        ) {
                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTogglePlayPause()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = isPlaying,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(200)) + scaleIn(initialScale = 0.8f, animationSpec = tween(200)))
                                .togetherWith(fadeOut(animationSpec = tween(200)) + scaleOut(targetScale = 0.8f, animationSpec = tween(200)))
                        },
                        label = "play_pause_icon_transition"
                    ) { playing ->
                        Icon(
                            imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (playing) "Pause" else "Play",
                            tint = Color.Black,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = nextScale
                            scaleY = nextScale
                        }
                        .clickable(
                            interactionSource = nextInteractionSource,
                            indication = null
                        ) {
                            if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSkipToNext()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(onClick = {
                    if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleRepeat()
                }) {
                    val (repeatIcon, repeatTint, contentDesc) = when (repeatMode) {
                        AppRepeatMode.OFF -> Triple(Icons.Default.Repeat, MaterialTheme.colorScheme.onSurfaceVariant, "Repeat Off")
                        AppRepeatMode.ALL -> Triple(Icons.Default.Repeat, MaterialTheme.colorScheme.primary, "Repeat All")
                        AppRepeatMode.ONE -> Triple(Icons.Default.RepeatOne, MaterialTheme.colorScheme.primary, "Repeat 1")
                    }
                    Icon(
                        imageVector = repeatIcon,
                        contentDescription = contentDesc,
                        tint = repeatTint
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Glass Shortcut Pill
            GlassPill(
                glassmorphicLevel = glassmorphicLevel,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(60.dp)
                    .align(Alignment.CenterHorizontally),
                cornerRadius = 30.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShortcutItem(
                        icon = Icons.Default.Equalizer,
                        label = "EQ",
                        onClick = onOpenEqualizer,
                        isActive = isEqualizerEnabled,
                        activeSubLabel = "ON"
                    )
                    ShortcutItem(
                        icon = Icons.Default.Timer,
                        label = "Timer",
                        onClick = onOpenSleepTimer,
                        isActive = isSleepTimerActive,
                        activeSubLabel = if (sleepTimerRemainingMs == -1L) "End" else formatDuration(sleepTimerRemainingMs)
                    )
                    ShortcutItem(
                        icon = Icons.Default.MusicNote,
                        label = "Lyrics",
                        onClick = { showLyricsInThumbnailArea = !showLyricsInThumbnailArea },
                        isActive = showLyricsInThumbnailArea,
                        activeSubLabel = "ON"
                    )
                    ShortcutItem(
                        icon = Icons.AutoMirrored.Filled.QueueMusic,
                        label = "Queue",
                        onClick = onOpenQueue
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (showFileInfoDialog) {
            val currentSong = queue.getOrNull(currentIndex) ?: queue.firstOrNull()
            if (currentSong != null) {
                FileInfoDialog(
                    song = currentSong,
                    onDismiss = { showFileInfoDialog = false },
                    materialDesignEnabled = materialDesignEnabled
                )
            }
        }

        if (showCatSurpriseDialog) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { showCatSurpriseDialog = false }
            ) {
                GlassPill(
                    glassmorphicLevel = glassmorphicLevel,
                    materialDesignEnabled = materialDesignEnabled,
                    cornerRadius = 28.dp,
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🎵 Audiophile Mascot! 🐾",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Image(
                            painter = painterResource(id = R.drawable.cat_music_surprise),
                            contentDescription = "Surprise Cat",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(240.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Purr-fect bit-perfect playback!",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        val currentSong = queue.getOrNull(currentIndex) ?: queue.firstOrNull()
                        val context = androidx.compose.ui.platform.LocalContext.current
                        val btDeviceName = remember { getActiveBluetoothDeviceName(context) }
                        val outputDevice = if (!btDeviceName.isNullOrBlank()) "Bluetooth ($btDeviceName)" else "Built-in DAC / Audio Track"

                        if (currentSong != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            androidx.compose.material3.Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "⚡ SIGNAL PATH & QUALITY METRICS",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Source Input:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${currentSong.mimeType.substringAfter("/").uppercase()} · ${currentSong.bitDepth}-bit / ${currentSong.sampleRate / 1000} kHz", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Target Output:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(outputDevice, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val isBitPerfect = currentSong.isFlac || currentSong.bitDepth >= 24
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Decoding Mode:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = if (isBitPerfect) "Direct High-Res Bit-Perfect" else "Standard Decoding",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isBitPerfect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { showCatSurpriseDialog = false },
                            shape = RoundedCornerShape(24.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Meow! 🐾", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShortcutItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    isActive: Boolean = false,
    activeSubLabel: String? = null
) {
    val isTimer = label.lowercase().contains("timer") || activeSubLabel?.contains(":") == true || activeSubLabel == "End"
    val isLyrics = label.lowercase().contains("lyrics")
    val isEq = label.lowercase().contains("eq")
    val infiniteTransition = rememberInfiniteTransition(label = "hourglass_rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedContent(
            targetState = isActive && activeSubLabel != null,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "shortcut_transition"
        ) { active ->
            if (active) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isLyrics) {
                        com.pixelpushers.sonixa.ui.components.LyricsIcon(
                            tint = MaterialTheme.colorScheme.primary,
                            isActive = active,
                            modifier = Modifier.size(20.dp)
                        )
                    } else if (isEq) {
                        com.pixelpushers.sonixa.ui.components.WaveformIcon(
                            color = MaterialTheme.colorScheme.primary,
                            playing = true,
                            modifier = Modifier.size(24.dp, 20.dp)
                        )
                    } else {
                        val activeIcon = if (isTimer) Icons.Default.HourglassEmpty else icon
                        val iconModifier = if (isTimer) Modifier.size(20.dp).graphicsLayer(rotationZ = rotation) else Modifier.size(20.dp)

                        Icon(
                            imageVector = activeIcon,
                            contentDescription = label,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = iconModifier
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = activeSubLabel.orEmpty(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isLyrics) {
                        com.pixelpushers.sonixa.ui.components.LyricsIcon(
                            tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                            isActive = isActive,
                            modifier = Modifier.size(20.dp)
                        )
                    } else if (isEq) {
                        com.pixelpushers.sonixa.ui.components.WaveformIcon(
                            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                            playing = isActive,
                            modifier = Modifier.size(24.dp, 20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun WaveformProgressScrubber(
    songId: Long,
    currentPositionMs: Long,
    totalDurationMs: Long,
    sliderStyle: com.pixelpushers.sonixa.data.preferences.SliderStyle = com.pixelpushers.sonixa.data.preferences.SliderStyle.WAVEFORM_AMPLITUDE,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val barCount = 36
    val amplitudes = remember(songId) {
        val random = java.util.Random(songId)
        List(barCount) {
            random.nextFloat().coerceIn(0.25f, 1.0f)
        }
    }

    val progressFraction = if (totalDurationMs > 0) {
        (currentPositionMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    var isDragging by remember(songId) { mutableStateOf(false) }
    var dragProgress by remember(songId) { mutableFloatStateOf(0f) }

    val activeProgress = if (isDragging) dragProgress else progressFraction

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .focusable()
            .semantics {
                contentDescription = "Track progress scrubber"
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = activeProgress,
                    range = 0f..1f
                )
                setProgress { targetValue ->
                    val fraction = targetValue.coerceIn(0f, 1f)
                    onSeekTo((fraction * totalDurationMs).toLong())
                    true
                }
            }
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    val step = 0.05f
                    val current = progressFraction
                    when (keyEvent.key) {
                        Key.DirectionLeft -> {
                            val newProgress = (current - step).coerceIn(0f, 1f)
                            onSeekTo((newProgress * totalDurationMs).toLong())
                            true
                        }
                        Key.DirectionRight -> {
                            val newProgress = (current + step).coerceIn(0f, 1f)
                            onSeekTo((newProgress * totalDurationMs).toLong())
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .pointerInput(songId, totalDurationMs) {
                detectTapGestures { offset ->
                    val ratio = (offset.x / size.width).coerceIn(0f, 1f)
                    onSeekTo((ratio * totalDurationMs).toLong())
                }
            }
            .pointerInput(songId, totalDurationMs) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        dragProgress = (offset.x / size.width).coerceIn(0f, 1f)
                    },
                    onHorizontalDrag = { change, _ ->
                        dragProgress = (change.position.x / size.width).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        isDragging = false
                        onSeekTo((dragProgress * totalDurationMs).toLong())
                    },
                    onDragCancel = {
                        isDragging = false
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        val primaryColor = MaterialTheme.colorScheme.primary
        val inactiveColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)

        Canvas(modifier = Modifier.fillMaxSize()) {
            when (sliderStyle) {
                com.pixelpushers.sonixa.data.preferences.SliderStyle.WAVEFORM_AMPLITUDE -> {
                    val widthPerBar = size.width / barCount
                    val barWidth = widthPerBar * 0.65f
                    val maxBarHeight = size.height * 0.85f

                    amplitudes.forEachIndexed { index, amp ->
                        val barFraction = (index + 1).toFloat() / barCount
                        val isPlayed = barFraction <= activeProgress
                        val color = if (isPlayed) primaryColor else inactiveColor

                        val barHeight = maxBarHeight * amp
                        val left = index * widthPerBar + (widthPerBar - barWidth) / 2f
                        val top = (size.height - barHeight) / 2f

                        drawRoundRect(
                            color = color,
                            topLeft = androidx.compose.ui.geometry.Offset(left, top),
                            size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                    }
                }

                com.pixelpushers.sonixa.data.preferences.SliderStyle.MODERN_PULSE_LINE -> {
                    val trackHeight = 6.dp.toPx()
                    val activeHeight = 10.dp.toPx()
                    val centerY = size.height / 2f
                    val playedWidth = size.width * activeProgress

                    // Inactive track line
                    drawRoundRect(
                        color = inactiveColor,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                        size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f, trackHeight / 2f)
                    )

                    // Active track line
                    if (playedWidth > 0f) {
                        drawRoundRect(
                            color = primaryColor,
                            topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - activeHeight / 2f),
                            size = androidx.compose.ui.geometry.Size(playedWidth, activeHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(activeHeight / 2f, activeHeight / 2f)
                        )
                    }

                    // Glowing thumb dot
                    drawCircle(
                        color = primaryColor,
                        radius = 8.dp.toPx(),
                        center = androidx.compose.ui.geometry.Offset(playedWidth.coerceIn(8.dp.toPx(), size.width - 8.dp.toPx()), centerY)
                    )
                }

                com.pixelpushers.sonixa.data.preferences.SliderStyle.NEON_GLOW_CAPSULE -> {
                    val trackHeight = 12.dp.toPx()
                    val centerY = size.height / 2f
                    val playedWidth = size.width * activeProgress

                    // Background Capsule
                    drawRoundRect(
                        color = inactiveColor,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                        size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f, trackHeight / 2f)
                    )

                    // Active Neon Capsule Fill
                    if (playedWidth > 0f) {
                        drawRoundRect(
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(primaryColor.copy(alpha = 0.8f), primaryColor)
                            ),
                            topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                            size = androidx.compose.ui.geometry.Size(playedWidth, trackHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f, trackHeight / 2f)
                        )
                    }

                    // Capsule Thumb Knob
                    drawRoundRect(
                        color = Color.White,
                        topLeft = androidx.compose.ui.geometry.Offset((playedWidth - 8.dp.toPx()).coerceIn(0f, size.width - 16.dp.toPx()), centerY - 10.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(16.dp.toPx(), 20.dp.toPx()),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }

                com.pixelpushers.sonixa.data.preferences.SliderStyle.CLASSIC_DOT_LINE -> {
                    val trackHeight = 4.dp.toPx()
                    val centerY = size.height / 2f
                    val playedWidth = size.width * activeProgress

                    // Background Track
                    drawRoundRect(
                        color = inactiveColor,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                        size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f, trackHeight / 2f)
                    )

                    // Active Progress Line
                    if (playedWidth > 0f) {
                        drawRoundRect(
                            color = primaryColor,
                            topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                            size = androidx.compose.ui.geometry.Size(playedWidth, trackHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f, trackHeight / 2f)
                        )
                    }

                    // Classic Round Thumb Dot
                    drawCircle(
                        color = primaryColor,
                        radius = 7.dp.toPx(),
                        center = androidx.compose.ui.geometry.Offset(playedWidth.coerceIn(7.dp.toPx(), size.width - 7.dp.toPx()), centerY)
                    )
                }
            }
        }
    }
}

fun getActiveBluetoothDeviceName(context: Context): String? {
    try {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            for (device in devices) {
                if (device.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                    device.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                    device.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO) {
                    val productName = device.productName?.toString()
                    if (!productName.isNullOrBlank()) {
                        return productName
                    }
                }
            }
        }
        if (audioManager.isBluetoothA2dpOn) {
            return "Bluetooth Audio"
        }
    } catch (_: Exception) {}
    return null
}


