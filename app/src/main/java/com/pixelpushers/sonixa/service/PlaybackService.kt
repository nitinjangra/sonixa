package com.pixelpushers.sonixa.service

import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.mp3.Mp3Extractor
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.extractor.mp4.Mp4Extractor
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaLibraryService.LibraryParams
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import kotlinx.coroutines.cancel
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.pixelpushers.sonixa.data.local.dao.SongDao
import com.pixelpushers.sonixa.data.preferences.UserSettingsRepository
import com.pixelpushers.sonixa.util.LocalLogger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class PlaybackService : MediaLibraryService() {

    @Inject lateinit var audioFxController: AudioFxController
    @Inject lateinit var visualizerController: VisualizerController
    @Inject lateinit var userSettingsRepository: UserSettingsRepository
    @Inject lateinit var localLogger: LocalLogger
    @Inject lateinit var songDao: SongDao

    private var exoPlayer: ExoPlayer? = null
    private var mediaLibrarySession: MediaLibrarySession? = null
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action
            if (action == BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED || action == BluetoothDevice.ACTION_ACL_CONNECTED) {
                val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                val player = exoPlayer ?: return
                if (audioManager != null && !player.isPlaying) {
                    if (audioManager.isMusicActive) {
                        serviceScope.launch {
                            val settings = userSettingsRepository.userSettingsFlow.first()
                            if (settings.preventResumeIfAudioPlaying) {
                                player.playWhenReady = false
                                player.pause()
                            }
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_FAVORITE = "com.pixelpushers.sonixa.ACTION_FAVORITE"
    }

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val extractorsFactory = DefaultExtractorsFactory()
            .setMp3ExtractorFlags(Mp3Extractor.FLAG_ENABLE_INDEX_SEEKING or Mp3Extractor.FLAG_ENABLE_CONSTANT_BITRATE_SEEKING)
            .setMp4ExtractorFlags(Mp4Extractor.FLAG_WORKAROUND_IGNORE_EDIT_LISTS)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                50000,  // Min buffer ms (50s ahead for robust high-res lossless pre-buffering)
                120000, // Max buffer ms (120s)
                1000,   // Buffer for playback ms (1.0s for instant gapless transitions)
                2000    // Buffer for playback after rebuffer ms (2s)
            )
            .setTargetBufferBytes(50 * 1024 * 1024) // 50MB allocation for uncompressed FLAC / high-bitrate audio
            .setPrioritizeTimeOverSizeThresholds(true)
            .setBackBuffer(45000, true) // 45s back buffer for smooth previous track navigation
            .build()

        val dataSourceFactory = androidx.media3.datasource.DefaultDataSource.Factory(this)
        val mediaSourceFactory = DefaultMediaSourceFactory(this, extractorsFactory)
            .setDataSourceFactory(dataSourceFactory)

        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(false) // Use 16-bit PCM for 100% distortion-free hardware compatibility across all HALs/devices
                    .setEnableAudioTrackPlaybackParams(true)
                    .build()
            }
        }.setEnableAudioFloatOutput(false)

        val player = ExoPlayer.Builder(this, renderersFactory, mediaSourceFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, true) // Handles audio focus automatically
            .setHandleAudioBecomingNoisy(true)
            .build()

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                localLogger.log("PlaybackService", "Audio session ID changed: $audioSessionId")
                audioFxController.bindAudioSession(audioSessionId)
                visualizerController.attach(audioSessionId) { _ -> }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val stateName = when (playbackState) {
                    Player.STATE_IDLE -> "STATE_IDLE"
                    Player.STATE_BUFFERING -> "STATE_BUFFERING"
                    Player.STATE_READY -> "STATE_READY"
                    Player.STATE_ENDED -> "STATE_ENDED"
                    else -> "UNKNOWN($playbackState)"
                }
                val currentTitle = player.currentMediaItem?.mediaMetadata?.title ?: "Unknown"
                localLogger.log("PlaybackService", "Playback state changed: $stateName | Song: '$currentTitle'")
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                val currentItem = player.currentMediaItem
                val itemTitle = currentItem?.mediaMetadata?.title ?: "Unknown"
                val itemUri = currentItem?.localConfiguration?.uri?.toString() ?: "Unknown URI"
                localLogger.log(
                    "PlaybackService",
                    "Playback Error [${error.errorCodeName} / ${error.errorCode}]: ${error.message} | Song: '$itemTitle' | URI: $itemUri | Cause: ${error.cause?.message}"
                )
            }

            override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
                val title = mediaItem?.mediaMetadata?.title ?: "None"
                val uri = mediaItem?.localConfiguration?.uri?.toString() ?: "None"
                localLogger.log("PlaybackService", "Media item transition (reason=$reason): '$title' | URI: $uri")
            }
        })

        exoPlayer = player

        serviceScope.launch {
            userSettingsRepository.userSettingsFlow.collect { settings ->
                localLogger.log("PlaybackService", "UserSettings runtime update: highResOutput=${settings.highResOutput}")
            }
        }

        try {
            val filter = IntentFilter().apply {
                addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
                addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            }
            ContextCompat.registerReceiver(this, bluetoothReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
        } catch (_: Exception) {}

        val favoriteButton = CommandButton.Builder()
            .setDisplayName("Favorite")
            .setIconResId(android.R.drawable.btn_star_big_on)
            .setSessionCommand(SessionCommand(ACTION_FAVORITE, Bundle.EMPTY))
            .build()

        val librarySessionCallback = object : MediaLibrarySession.Callback {
            override fun onAddMediaItems(
                mediaSession: MediaSession,
                controller: MediaSession.ControllerInfo,
                mediaItems: List<MediaItem>
            ): ListenableFuture<List<MediaItem>> {
                val resolvedItems = runBlocking(Dispatchers.IO) {
                    mediaItems.map { mediaItem ->
                        if (mediaItem.localConfiguration?.uri != null) {
                            mediaItem
                        } else {
                            val mediaId = mediaItem.mediaId
                            val songId = mediaId.toLongOrNull()
                            val song = if (songId != null) songDao.getSongById(songId) else null
                            if (song != null) {
                                val songUri = try {
                                    Uri.parse(song.uri)
                                } catch (_: Exception) {
                                    Uri.fromFile(java.io.File(song.path))
                                }
                                MediaItem.Builder()
                                    .setMediaId(song.id.toString())
                                    .setUri(songUri)
                                    .setMediaMetadata(
                                        MediaMetadata.Builder()
                                            .setTitle(song.title)
                                            .setArtist(song.artist)
                                            .setAlbumTitle(song.album)
                                            .setIsPlayable(true)
                                            .setArtworkUri(if (!song.artworkUri.isNullOrEmpty()) Uri.parse(song.artworkUri) else null)
                                            .build()
                                    )
                                    .build()
                            } else {
                                mediaItem
                            }
                        }
                    }
                }
                return Futures.immediateFuture(resolvedItems)
            }

            override fun onGetLibraryRoot(
                session: MediaLibrarySession,
                browser: MediaSession.ControllerInfo,
                params: LibraryParams?
            ): ListenableFuture<LibraryResult<MediaItem>> {
                val rootItem = MediaItem.Builder()
                    .setMediaId("root")
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle("Sonixa Root")
                            .setIsPlayable(false)
                            .setFolderType(MediaMetadata.FOLDER_TYPE_TITLES)
                            .build()
                    )
                    .build()
                return Futures.immediateFuture(LibraryResult.ofItem(rootItem, params))
            }

            override fun onGetChildren(
                session: MediaLibrarySession,
                browser: MediaSession.ControllerInfo,
                parentId: String,
                page: Int,
                pageSize: Int,
                params: LibraryParams?
            ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
                val children = mutableListOf<MediaItem>()
                when (parentId) {
                    "root" -> {
                        children.add(
                            MediaItem.Builder()
                                .setMediaId("songs")
                                .setMediaMetadata(
                                    MediaMetadata.Builder()
                                        .setTitle("All Songs")
                                        .setIsPlayable(false)
                                        .setFolderType(MediaMetadata.FOLDER_TYPE_TITLES)
                                        .build()
                                )
                                .build()
                        )
                    }
                    "songs" -> {
                        val allSongs = runBlocking(Dispatchers.IO) {
                            try {
                                songDao.getAllSongsList()
                            } catch (_: Exception) {
                                emptyList()
                            }
                        }
                        val validPageSize = pageSize.coerceIn(1, 256)
                        val offset = page * validPageSize
                        if (offset < allSongs.size) {
                            val pagedSongs = allSongs.drop(offset).take(validPageSize)
                            pagedSongs.forEach { song ->
                                val songUri = try {
                                    Uri.parse(song.uri)
                                } catch (_: Exception) {
                                    Uri.fromFile(java.io.File(song.path))
                                }
                                children.add(
                                    MediaItem.Builder()
                                        .setMediaId(song.id.toString())
                                        .setUri(songUri)
                                        .setMediaMetadata(
                                            MediaMetadata.Builder()
                                                .setTitle(song.title)
                                                .setArtist(song.artist)
                                                .setAlbumTitle(song.album)
                                                .setIsPlayable(true)
                                                .setFolderType(MediaMetadata.FOLDER_TYPE_NONE)
                                                .setArtworkUri(if (!song.artworkUri.isNullOrEmpty()) Uri.parse(song.artworkUri) else null)
                                                .build()
                                        )
                                        .build()
                                )
                            }
                        }
                    }
                }
                return Futures.immediateFuture(LibraryResult.ofItemList(ImmutableList.copyOf(children), params))
            }

            override fun onPlayerCommandRequest(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                playerCommand: Int
            ): Int {
                if (playerCommand == Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM ||
                    playerCommand == Player.COMMAND_SEEK_TO_NEXT ||
                    playerCommand == Player.COMMAND_SEEK_TO_PREVIOUS ||
                    playerCommand == Player.COMMAND_SEEK_TO_MEDIA_ITEM) {
                    return SessionResult.RESULT_SUCCESS
                }

                if (playerCommand == Player.COMMAND_PLAY_PAUSE) {
                    val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                    val activePlayer = exoPlayer
                    val isInternalApp = controller.packageName == packageName
                    if (!isInternalApp && audioManager != null && activePlayer != null && !activePlayer.isPlaying) {
                        var shouldPrevent = false
                        runBlocking {
                            val settings = userSettingsRepository.userSettingsFlow.first()
                            if (settings.preventResumeIfAudioPlaying && audioManager.isMusicActive) {
                                shouldPrevent = true
                            }
                        }
                        if (shouldPrevent) {
                            return SessionResult.RESULT_INFO_SKIPPED
                        }
                    }
                }
                return SessionResult.RESULT_SUCCESS
            }

            override fun onCustomCommand(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                customCommand: SessionCommand,
                args: Bundle
            ): ListenableFuture<SessionResult> {
                if (customCommand.customAction == ACTION_FAVORITE) {
                    // Custom Favorite action handled
                }
                return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
            }
        }

        mediaLibrarySession = MediaLibrarySession.Builder(this, player, librarySessionCallback)
            .setCustomLayout(listOf(favoriteButton))
            .build()

        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .build()
        setMediaNotificationProvider(notificationProvider)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        return mediaLibrarySession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaLibrarySession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        try {
            unregisterReceiver(bluetoothReceiver)
        } catch (_: Exception) {}
        mediaLibrarySession?.run {
            player.release()
            release()
            mediaLibrarySession = null
        }
        audioFxController.release()
        visualizerController.release()
        MediaCacheManager.releaseCache()
        super.onDestroy()
    }
}
