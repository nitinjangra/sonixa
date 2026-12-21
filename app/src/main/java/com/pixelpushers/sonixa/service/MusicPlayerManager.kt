package com.pixelpushers.sonixa.service

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import androidx.compose.runtime.Immutable
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.data.preferences.UserSettingsRepository
import com.pixelpushers.sonixa.util.LocalLogger
import com.pixelpushers.sonixa.util.ReplayGainCalculator
import com.pixelpushers.sonixa.util.ReplayGainMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicPlayerManager @Inject constructor(
    @ApplicationContext private val context: Context,
    val visualizerController: VisualizerController,
    private val settingsRepository: UserSettingsRepository,
    private val localLogger: LocalLogger,
    private val audioDspPipelineController: AudioDspPipelineController
) {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var controllerFuture: ListenableFuture<MediaController>? = null
    var mediaController: MediaController? = null
        private set

    var currentQueue: List<SongEntity> = emptyList()
        private set
    private var cachedSettings: com.pixelpushers.sonixa.data.preferences.UserSettings = com.pixelpushers.sonixa.data.preferences.UserSettings()

    private val _playbackState = MutableStateFlow(PlaybackStateModel())
    val playbackState: StateFlow<PlaybackStateModel> = _playbackState.asStateFlow()

    private val _currentMediaIndex = MutableStateFlow(0)
    val currentMediaIndex: StateFlow<Int> = _currentMediaIndex.asStateFlow()

    init {
        scope.launch {
            var retryDelayMs = 500L
            while (true) {
                try {
                    settingsRepository.userSettingsFlow.collect { settings ->
                        cachedSettings = settings
                        retryDelayMs = 500L
                    }
                    break
                } catch (_: java.io.IOException) {
                    delay(retryDelayMs)
                    retryDelayMs = (retryDelayMs * 2).coerceAtMost(10000L)
                } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    throw e
                }
            }
        }

        // Volume observer to pause when media volume reaches 0 (driven by settings toggle)
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
        val volumeObserver = object : android.database.ContentObserver(android.os.Handler(android.os.Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                super.onChange(selfChange)
                try {
                    val currentVolume = audioManager?.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) ?: 1
                    if (currentVolume == 0) {
                        val controller = mediaController
                        if (controller != null && controller.isPlaying && cachedSettings.pauseOnZeroVolume) {
                            controller.pause()
                        }
                    }
                } catch (_: Exception) {}
            }
        }
        try {
            context.contentResolver.registerContentObserver(
                android.provider.Settings.System.CONTENT_URI,
                true,
                volumeObserver
            )
        } catch (_: Exception) {}
        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture?.addListener({
            try {
                mediaController = controllerFuture?.get()?.apply {
                    addListener(object : Player.Listener {
                        override fun onIsPlayingChanged(isPlaying: Boolean) {
                            val active = isPlaying || (playWhenReady && playbackState != Player.STATE_ENDED)
                            _playbackState.value = _playbackState.value.copy(isPlaying = active)
                        }

                        override fun onPlaybackStateChanged(playbackState: Int) {
                            val active = isPlaying || (playWhenReady && playbackState != Player.STATE_ENDED)
                            if (playbackState == Player.STATE_READY) {
                                _playbackState.value = _playbackState.value.copy(
                                    isPlaying = active,
                                    durationMs = duration.coerceAtLeast(0L)
                                )
                            } else if (playbackState == Player.STATE_ENDED) {
                                if (hasNextMediaItem()) {
                                    seekToNextMediaItem()
                                    prepare()
                                    play()
                                } else {
                                    _playbackState.value = _playbackState.value.copy(isPlaying = false)
                                }
                            }
                        }

                        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                            _currentMediaIndex.value = currentMediaItemIndex.coerceAtLeast(0)
                        }

                        override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
                            _currentMediaIndex.value = currentMediaItemIndex.coerceAtLeast(0)
                        }
                    })
                }
            } catch (_: Exception) {}
        }, MoreExecutors.directExecutor())

        var isCrossfading = false

        scope.launch {
            while (true) {
                delay(100)
                mediaController?.let { controller ->
                    val active = controller.isPlaying || (controller.playWhenReady && controller.playbackState != Player.STATE_ENDED)
                    val pos = controller.currentPosition.coerceAtLeast(0L)
                    val dur = controller.duration.coerceAtLeast(0L)

                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = active,
                        currentPositionMs = pos,
                        durationMs = dur
                    )

                    // Crossfade, Gapless & ReplayGain volume envelope
                    try {
                        val settings = cachedSettings
                        val crossfadeMs = settings.crossfadeSeconds * 1000L

                        var targetVolume = 1.0f
                        val currentSong = currentQueue.getOrNull(controller.currentMediaItemIndex)
                        if (currentSong != null) {
                            targetVolume = if (settings.volumeNormalizationEnabled && settings.replayGainMode != ReplayGainMode.OFF) {
                                val gainDb = if (settings.replayGainMode == ReplayGainMode.ALBUM) currentSong.albumGain else currentSong.trackGain
                                val rawMultiplier = ReplayGainCalculator.dbToMultiplier(gainDb)
                                ReplayGainCalculator.applySoftKneeLimiter(rawMultiplier).coerceIn(0.1f, 1.0f)
                            } else {
                                1.0f
                            }
                        }

                        if (controller.isPlaying && crossfadeMs > 0 && dur > crossfadeMs * 2) {
                            val remainingMs = dur - pos
                            if (remainingMs in 1..crossfadeMs && controller.hasNextMediaItem()) {
                                val fadeOutFraction = (remainingMs.toFloat() / crossfadeMs).coerceIn(0.05f, 1f)
                                controller.volume = fadeOutFraction * targetVolume
                                isCrossfading = true
                            } else if (isCrossfading && pos in 0..crossfadeMs) {
                                val fadeInFraction = (pos.toFloat() / crossfadeMs).coerceIn(0.05f, 1f)
                                controller.volume = fadeInFraction * targetVolume
                            } else if (isCrossfading && pos > crossfadeMs) {
                                controller.volume = targetVolume
                                isCrossfading = false
                            } else {
                                if (!isCrossfading && controller.volume != targetVolume) {
                                    controller.volume = targetVolume
                                }
                            }
                        } else {
                            if (controller.volume != targetVolume) {
                                controller.volume = targetVolume
                            }
                            isCrossfading = false
                        }
                    } catch (_: Exception) {}
                }
            }
        }
    }

    fun updateQueueMetadata(refreshedSongs: List<SongEntity>) {
        if (currentQueue.isEmpty() || refreshedSongs.isEmpty()) return
        val songMap = refreshedSongs.associateBy { it.id }
        currentQueue = currentQueue.map { song ->
            songMap[song.id] ?: song
        }
    }

    fun playQueue(
        queue: List<SongEntity>,
        startIndex: Int,
        startPositionMs: Long = 0L,
        playWhenReady: Boolean = true,
        isStartupResume: Boolean = false
    ) {
        scope.launch {
            try {
                val controller = mediaController
                if (controller != null && queue.isNotEmpty()) {
                    currentQueue = queue
                    val songToPlay = queue.getOrNull(startIndex)
                    val targetMime = when {
                        songToPlay?.path?.endsWith(".m4a", ignoreCase = true) == true -> "audio/m4a"
                        songToPlay?.path?.endsWith(".mp3", ignoreCase = true) == true -> "audio/mpeg"
                        else -> songToPlay?.mimeType
                    }
                    localLogger.log(
                        "MusicPlayerManager",
                        "playQueue index $startIndex/${queue.size}: '${songToPlay?.title}' | Path: ${songToPlay?.path} | URI: ${songToPlay?.uri} | MIME: $targetMime"
                    )

                    val settings = cachedSettings
                    val mediaItems = queue.map { song ->
                        val resolvedArtworkUri = when {
                            !song.artworkUri.isNullOrEmpty() -> Uri.parse(song.artworkUri)
                            !settings.customSongThumbnailUri.isNullOrEmpty() -> Uri.parse(settings.customSongThumbnailUri)
                            !settings.customAlbumThumbnailUri.isNullOrEmpty() -> Uri.parse(settings.customAlbumThumbnailUri)
                            else -> {
                                val style = com.pixelpushers.sonixa.ui.components.DefaultSongThumbnailStyle.entries.getOrElse(settings.defaultSongThumbnailIndex) {
                                    com.pixelpushers.sonixa.ui.components.DefaultSongThumbnailStyle.NOTE
                                }
                                val resId = style.drawableRes ?: com.pixelpushers.sonixa.R.drawable.placeholder
                                Uri.parse("android.resource://${context.packageName}/$resId")
                            }
                        }

                        val metadata = MediaMetadata.Builder()
                            .setTitle(song.title)
                            .setArtist(song.artist)
                            .setArtworkUri(resolvedArtworkUri)
                            .build()

                        val songUri = try {
                            val parsed = Uri.parse(song.uri)
                            if (parsed != null && !parsed.toString().isBlank() && parsed.scheme != null) {
                                parsed
                            } else {
                                Uri.fromFile(java.io.File(song.path))
                            }
                        } catch (_: Exception) {
                            Uri.fromFile(java.io.File(song.path))
                        }

                        val mimeType = when {
                            song.path.endsWith(".m4a", ignoreCase = true) -> "audio/m4a"
                            song.path.endsWith(".mp3", ignoreCase = true) -> "audio/mpeg"
                            song.path.endsWith(".aac", ignoreCase = true) -> "audio/aac"
                            song.path.endsWith(".flac", ignoreCase = true) -> "audio/flac"
                            song.path.endsWith(".wav", ignoreCase = true) -> "audio/wav"
                            song.path.endsWith(".ogg", ignoreCase = true) -> "audio/ogg"
                            !song.mimeType.isNullOrBlank() && song.mimeType != "audio/*" && song.mimeType != "audio/mp4" -> song.mimeType
                            else -> null
                        }

                        MediaItem.Builder()
                            .setUri(songUri)
                            .apply {
                                if (mimeType != null) {
                                    setMimeType(mimeType)
                                }
                            }
                            .setMediaMetadata(metadata)
                            .build()
                    }

                    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
                    val finalPlayWhenReady = if (isStartupResume && playWhenReady && settings.preventResumeIfAudioPlaying && (audioManager?.isMusicActive == true)) {
                        false
                    } else {
                        playWhenReady
                    }

                    controller.setMediaItems(mediaItems)
                    controller.seekTo(startIndex.coerceIn(0, queue.size - 1), startPositionMs.coerceAtLeast(0L))
                    controller.prepare()
                    controller.playWhenReady = finalPlayWhenReady
                    if (finalPlayWhenReady) {
                        controller.play()
                    } else {
                        controller.pause()
                    }
                }
            } catch (e: Exception) {
                localLogger.log("MusicPlayerManager", "Exception in playQueue: ${e.message}")
            }
        }
    }

    fun removeItemFromQueue(index: Int, updatedQueue: List<SongEntity>) {
        val controller = mediaController
        if (controller != null && index in 0 until controller.mediaItemCount) {
            currentQueue = updatedQueue
            controller.removeMediaItem(index)
        } else if (updatedQueue.isNotEmpty()) {
            val newIndex = index.coerceIn(0, updatedQueue.size - 1)
            playQueue(updatedQueue, newIndex)
        }
    }

    fun moveQueueItem(from: Int, to: Int, updatedQueue: List<SongEntity>) {
        val controller = mediaController
        if (controller != null && from in 0 until controller.mediaItemCount && to in 0 until controller.mediaItemCount) {
            currentQueue = updatedQueue
            controller.moveMediaItem(from, to)
            _currentMediaIndex.value = controller.currentMediaItemIndex.coerceAtLeast(0)
        } else if (updatedQueue.isNotEmpty()) {
            val oldIndex = controller?.currentMediaItemIndex ?: -1
            val currentSong = currentQueue.getOrNull(oldIndex)
            val newIndex = if (currentSong != null) {
                updatedQueue.indexOfFirst { it.id == currentSong.id }.let { if (it >= 0) it else 0 }
            } else {
                0
            }
            val currentPos = controller?.currentPosition ?: 0L
            playQueue(updatedQueue, newIndex, currentPos, playWhenReady = controller?.playWhenReady == true)
        }
    }

    fun purgeMissingSongs(missingIds: List<Long>) {
        if (missingIds.isEmpty()) return
        scope.launch {
            val controller = mediaController
            val oldCurrentIndex = controller?.currentMediaItemIndex ?: -1
            val currentSong = currentQueue.getOrNull(oldCurrentIndex)
            val currentSongRemains = currentSong != null && !missingIds.contains(currentSong.id)

            val updatedQueue = currentQueue.filter { !missingIds.contains(it.id) }
            currentQueue = updatedQueue

            val activeSong = currentSong
            if (controller != null && updatedQueue.isNotEmpty()) {
                val newIndex = if (activeSong != null && currentSongRemains) {
                    updatedQueue.indexOfFirst { it.id == activeSong.id }.coerceAtLeast(0)
                } else {
                    oldCurrentIndex.coerceIn(0, updatedQueue.size - 1)
                }
                val currentPos = if (currentSongRemains) controller.currentPosition else 0L
                val playWhenReady = controller.playWhenReady && currentSongRemains
                playQueue(updatedQueue, newIndex, currentPos, playWhenReady = playWhenReady)
            } else if (controller != null && updatedQueue.isEmpty()) {
                controller.stop()
                controller.clearMediaItems()
            }
        }
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            controller.play()
        }
    }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs)
    }

    fun skipToNext() {
        mediaController?.seekToNextMediaItem()
    }

    fun skipToPrevious() {
        mediaController?.seekToPreviousMediaItem()
    }

    fun release() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        mediaController = null
    }
}

@Immutable
data class PlaybackStateModel(
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L
)
