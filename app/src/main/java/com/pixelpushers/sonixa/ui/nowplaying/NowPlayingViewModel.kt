package com.pixelpushers.sonixa.ui.nowplaying

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpushers.sonixa.data.local.dao.SongDao
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.data.preferences.UserSettingsRepository
import com.pixelpushers.sonixa.data.repository.NotificationRepository
import com.pixelpushers.sonixa.service.MusicPlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.compose.runtime.Immutable

sealed interface NowPlayingUiEvent {
    data class ShowToast(val message: String) : NowPlayingUiEvent
    object ShowSurpriseDialog : NowPlayingUiEvent
}

enum class RepeatMode {
    OFF, ALL, ONE
}

@Immutable
data class PlayerState(
    val currentSong: SongEntity? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val isShuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.ALL,
    val isRepeatEnabled: Boolean = true,
    val isSleepTimerActive: Boolean = false,
    val sleepTimerRemainingMs: Long = 0L,
    val queue: List<SongEntity> = emptyList(),
    val currentIndex: Int = 0
)

sealed interface PlayerAction {
    data class PlaySong(val song: SongEntity, val playlist: List<SongEntity>) : PlayerAction
    data class SeekTo(val positionMs: Long) : PlayerAction
    object ToggleShuffle : PlayerAction
    object ToggleRepeat : PlayerAction
    data class StartSleepTimer(val minutes: Int) : PlayerAction
    object StopSleepTimer : PlayerAction
    data class TickSleepTimer(val remainingMs: Long) : PlayerAction
    data class ToggleFavorite(val songId: Long) : PlayerAction
    data class AddToQueue(val song: SongEntity) : PlayerAction
    data class RemoveFromQueue(val index: Int) : PlayerAction
    data class ReorderQueue(val from: Int, val to: Int) : PlayerAction
    object ClearQueue : PlayerAction
    data class UpdatePlaybackState(val isPlaying: Boolean, val positionMs: Long, val durationMs: Long) : PlayerAction
    data class UpdateQueueIndex(val mediaIndex: Int) : PlayerAction
    data class SyncDatabaseSongs(
        val allSongs: List<SongEntity>,
        val isFirstSync: Boolean,
        val hasActiveSession: Boolean,
        val activeQueue: List<SongEntity> = emptyList(),
        val activeIndex: Int = 0,
        val isPlaying: Boolean = false,
        val resumePlaybackOnStart: Boolean,
        val lastPlayedSongId: Long,
        val lastPlayedPositionMs: Long
    ) : PlayerAction
}

fun playerStateReducer(state: PlayerState, action: PlayerAction): PlayerState {
    return when (action) {
        is PlayerAction.PlaySong -> {
            val index = action.playlist.indexOf(action.song).coerceAtLeast(0)
            state.copy(
                currentSong = action.song,
                isPlaying = true,
                currentPositionMs = 0L,
                totalDurationMs = action.song.duration,
                queue = action.playlist,
                currentIndex = index
            )
        }
        is PlayerAction.SeekTo -> state.copy(currentPositionMs = action.positionMs)
        is PlayerAction.ToggleShuffle -> {
            val newShuffle = !state.isShuffleEnabled
            val newQueue = if (newShuffle && state.queue.isNotEmpty()) {
                val current = state.currentSong
                val shuffled = state.queue.shuffled().toMutableList()
                if (current != null) {
                    shuffled.remove(current)
                    shuffled.add(0, current)
                }
                shuffled
            } else {
                state.queue
            }
            val newIndex = if (newQueue.isNotEmpty() && state.currentSong != null) {
                newQueue.indexOf(state.currentSong).coerceAtLeast(0)
            } else 0
            state.copy(
                isShuffleEnabled = newShuffle,
                queue = newQueue,
                currentIndex = newIndex
            )
        }
        is PlayerAction.ToggleRepeat -> {
            val nextMode = when (state.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            state.copy(
                repeatMode = nextMode,
                isRepeatEnabled = nextMode != RepeatMode.OFF
            )
        }
        is PlayerAction.StartSleepTimer -> {
            if (action.minutes <= 0) {
                state.copy(
                    isSleepTimerActive = action.minutes == -1,
                    sleepTimerRemainingMs = if (action.minutes == -1) -1L else 0L
                )
            } else {
                state.copy(
                    isSleepTimerActive = true,
                    sleepTimerRemainingMs = action.minutes * 60 * 1000L
                )
            }
        }
        is PlayerAction.StopSleepTimer -> state.copy(
            isSleepTimerActive = false,
            sleepTimerRemainingMs = 0L
        )
        is PlayerAction.TickSleepTimer -> {
            if (action.remainingMs <= 0) {
                state.copy(
                    isPlaying = false,
                    isSleepTimerActive = false,
                    sleepTimerRemainingMs = 0L
                )
            } else {
                state.copy(sleepTimerRemainingMs = action.remainingMs)
            }
        }
        is PlayerAction.ToggleFavorite -> {
            val song = state.currentSong ?: return state
            if (song.id != action.songId) return state
            val updatedFavorite = !song.isFavorite
            val updatedSong = song.copy(isFavorite = updatedFavorite)
            val updatedQueue = state.queue.map { item ->
                if (item.id == song.id) item.copy(isFavorite = updatedFavorite) else item
            }
            state.copy(
                currentSong = updatedSong,
                queue = updatedQueue
            )
        }
        is PlayerAction.AddToQueue -> {
            val currentQueue = state.queue.toMutableList()
            if (!currentQueue.contains(action.song)) {
                currentQueue.add(action.song)
                state.copy(
                    queue = currentQueue,
                    currentSong = state.currentSong ?: action.song
                )
            } else state
        }
        is PlayerAction.RemoveFromQueue -> {
            if (action.index !in state.queue.indices) return state
            val updatedQueue = state.queue.toMutableList()
            updatedQueue.removeAt(action.index)
            val newIndex = when {
                action.index < state.currentIndex -> (state.currentIndex - 1).coerceAtLeast(0)
                action.index == state.currentIndex -> state.currentIndex.coerceAtMost(updatedQueue.size - 1)
                else -> state.currentIndex
            }
            val newCurrentSong = if (updatedQueue.isNotEmpty()) updatedQueue.getOrNull(newIndex) else null
            state.copy(
                queue = updatedQueue,
                currentIndex = newIndex,
                currentSong = newCurrentSong
            )
        }
        is PlayerAction.ReorderQueue -> {
            if (action.from !in state.queue.indices || action.to !in state.queue.indices) return state
            val updatedQueue = state.queue.toMutableList()
            val item = updatedQueue.removeAt(action.from)
            updatedQueue.add(action.to, item)
            val newCurrentIndex = when {
                state.currentIndex == action.from -> action.to
                state.currentIndex in (action.from + 1)..action.to -> state.currentIndex - 1
                state.currentIndex in action.to until action.from -> state.currentIndex + 1
                else -> state.currentIndex
            }.coerceIn(0, updatedQueue.size - 1)
            val newCurrentSong = updatedQueue.getOrNull(newCurrentIndex)
            state.copy(
                queue = updatedQueue,
                currentIndex = newCurrentIndex,
                currentSong = newCurrentSong
            )
        }
        is PlayerAction.ClearQueue -> state.copy(
            queue = emptyList(),
            currentIndex = 0,
            currentSong = null,
            isPlaying = false
        )
        is PlayerAction.UpdatePlaybackState -> state.copy(
            isPlaying = action.isPlaying,
            currentPositionMs = action.positionMs,
            totalDurationMs = if (action.durationMs > 0) action.durationMs else state.totalDurationMs
        )
        is PlayerAction.UpdateQueueIndex -> {
            if (state.queue.isNotEmpty() && action.mediaIndex in state.queue.indices && action.mediaIndex != state.currentIndex) {
                val nextSong = state.queue[action.mediaIndex]
                state.copy(
                    currentIndex = action.mediaIndex,
                    currentSong = nextSong,
                    totalDurationMs = nextSong.duration,
                    currentPositionMs = 0L
                )
            } else state
        }
        is PlayerAction.SyncDatabaseSongs -> {
            val songMap = action.allSongs.associateBy { it.id }
            val updatedCurrent = state.currentSong?.let { songMap[it.id] ?: it }
            val updatedQueue = state.queue.map { song -> songMap[song.id] ?: song }
            var newState = state.copy(
                currentSong = updatedCurrent,
                queue = updatedQueue
            )
            if (action.isFirstSync && action.allSongs.isNotEmpty()) {
                if (action.hasActiveSession) {
                    val activeSong = action.activeQueue.getOrNull(action.activeIndex)
                    if (activeSong != null) {
                        newState = newState.copy(
                            queue = action.activeQueue,
                            currentIndex = action.activeIndex,
                            currentSong = activeSong,
                            isPlaying = action.isPlaying
                        )
                    }
                } else if (action.resumePlaybackOnStart && action.lastPlayedSongId != -1L) {
                    val targetSong = songMap[action.lastPlayedSongId]
                    if (targetSong != null) {
                        val index = action.allSongs.indexOf(targetSong).coerceAtLeast(0)
                        newState = newState.copy(
                            currentSong = targetSong,
                            isPlaying = false,
                            currentPositionMs = action.lastPlayedPositionMs,
                            totalDurationMs = targetSong.duration,
                            queue = action.allSongs,
                            currentIndex = index
                        )
                    }
                }
            }
            newState
        }
    }
}

@HiltViewModel
class NowPlayingViewModel @Inject constructor(
    private val songDao: SongDao,
    private val notificationRepository: NotificationRepository,
    private val userSettingsRepository: UserSettingsRepository,
    private val musicPlayerManager: MusicPlayerManager
) : ViewModel() {

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<NowPlayingUiEvent>(replay = 0)
    val uiEvent: SharedFlow<NowPlayingUiEvent> = _uiEvent.asSharedFlow()

    fun emitUiEvent(event: NowPlayingUiEvent) {
        viewModelScope.launch {
            _uiEvent.emit(event)
        }
    }

    fun dispatch(action: PlayerAction) {
        _playerState.value = playerStateReducer(_playerState.value, action)
    }

    private var sleepTimerJob: Job? = null
    private var hasRestoredLastPlayed = false
    private var hasAutoStartedTimerOnSession = false

    init {
        // Observe database changes so queue and currentSong are always in sync with DB updates
        viewModelScope.launch {
            songDao.getAllSongs().collect { allSongs ->
                val settings = try { userSettingsRepository.userSettingsFlow.first() } catch (_: Exception) { null }
                val isFirstSync = !hasRestoredLastPlayed
                if (!hasRestoredLastPlayed) {
                    hasRestoredLastPlayed = true
                }

                val hasActiveSession = musicPlayerManager.currentQueue.isNotEmpty() || musicPlayerManager.mediaController?.currentMediaItem != null
                val activeQueue = musicPlayerManager.currentQueue
                val activeIndex = musicPlayerManager.mediaController?.currentMediaItemIndex?.coerceAtLeast(0) ?: 0
                val isPlaying = musicPlayerManager.mediaController?.isPlaying == true

                dispatch(
                    PlayerAction.SyncDatabaseSongs(
                        allSongs = allSongs,
                        isFirstSync = isFirstSync,
                        hasActiveSession = hasActiveSession,
                        activeQueue = activeQueue,
                        activeIndex = activeIndex,
                        isPlaying = isPlaying,
                        resumePlaybackOnStart = settings?.resumePlaybackOnStart ?: false,
                        lastPlayedSongId = settings?.lastPlayedSongId ?: -1L,
                        lastPlayedPositionMs = settings?.lastPlayedPositionMs ?: 0L
                    )
                )

                if (isFirstSync && !hasActiveSession && settings?.resumePlaybackOnStart == true && settings.lastPlayedSongId != -1L) {
                    val songMap = allSongs.associateBy { it.id }
                    val targetSong = songMap[settings.lastPlayedSongId]
                    if (targetSong != null) {
                        val index = allSongs.indexOf(targetSong).coerceAtLeast(0)
                        musicPlayerManager.playQueue(allSongs, index, settings.lastPlayedPositionMs, isStartupResume = true)
                    }
                }
            }
        }

        // Periodically save last played state
        viewModelScope.launch {
            while (true) {
                delay(3000)
                val state = _playerState.value
                val song = state.currentSong
                if (song != null) {
                    userSettingsRepository.saveLastPlayedState(song.id, state.currentPositionMs)
                }
            }
        }

        // Observe real ExoPlayer playback state from MusicPlayerManager
        viewModelScope.launch {
            musicPlayerManager.playbackState.collect { playbackState ->
                dispatch(
                    PlayerAction.UpdatePlaybackState(
                        isPlaying = playbackState.isPlaying,
                        positionMs = playbackState.currentPositionMs,
                        durationMs = playbackState.durationMs
                    )
                )
                if (playbackState.isPlaying) {
                    userSettingsRepository.recordListeningTime(500L, notificationRepository)
                }
            }
        }

        // Observe queue index transitions from MusicPlayerManager (ExoPlayer auto-advance)
        viewModelScope.launch {
            musicPlayerManager.currentMediaIndex.collect { mediaIndex ->
                val previousIndex = _playerState.value.currentIndex
                dispatch(PlayerAction.UpdateQueueIndex(mediaIndex))
                val state = _playerState.value
                val currentSong = state.currentSong
                if (currentSong != null && mediaIndex != previousIndex) {
                    songDao.incrementPlayCount(currentSong.id)
                }
            }
        }
    }

    fun playSong(song: SongEntity, playlist: List<SongEntity> = listOf(song)) {
        val index = playlist.indexOf(song).coerceAtLeast(0)
        dispatch(PlayerAction.PlaySong(song, playlist))
        musicPlayerManager.playQueue(playlist, index)

        viewModelScope.launch {
            songDao.incrementPlayCount(song.id)
            val settings = userSettingsRepository.userSettingsFlow.first()
            if (settings.startDefaultTimerOnPlayback && !hasAutoStartedTimerOnSession && !_playerState.value.isSleepTimerActive && settings.defaultSleepTimerMinutes != 0) {
                hasAutoStartedTimerOnSession = true
                startSleepTimer(settings.defaultSleepTimerMinutes)
            }
        }
    }

    fun togglePlayPause() {
        musicPlayerManager.togglePlayPause()
    }

    fun seekTo(positionMs: Long) {
        musicPlayerManager.seekTo(positionMs)
        dispatch(PlayerAction.SeekTo(positionMs))
    }

    fun skipToNext() {
        musicPlayerManager.skipToNext()
    }

    fun skipToPrevious() {
        musicPlayerManager.skipToPrevious()
    }

    fun toggleShuffle() {
        dispatch(PlayerAction.ToggleShuffle)
        val state = _playerState.value
        if (state.queue.isNotEmpty()) {
            musicPlayerManager.playQueue(state.queue, state.currentIndex, state.currentPositionMs, playWhenReady = state.isPlaying)
        }
    }

    fun toggleRepeat() {
        dispatch(PlayerAction.ToggleRepeat)
    }

    fun stopSleepTimer() {
        sleepTimerJob?.cancel()
        dispatch(PlayerAction.StopSleepTimer)
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        dispatch(PlayerAction.StartSleepTimer(minutes))
        if (minutes <= 0) return

        val totalMs = minutes * 60 * 1000L
        sleepTimerJob = viewModelScope.launch {
            var remaining = totalMs
            while (remaining > 0) {
                delay(1000)
                remaining -= 1000
                dispatch(PlayerAction.TickSleepTimer(remaining.coerceAtLeast(0L)))
            }
            dispatch(PlayerAction.TickSleepTimer(0L))
            musicPlayerManager.togglePlayPause()
        }
    }

    fun toggleFavorite() {
        val song = _playerState.value.currentSong ?: return
        viewModelScope.launch {
            val updatedFavorite = !song.isFavorite
            songDao.setFavorite(song.id, updatedFavorite)
            dispatch(PlayerAction.ToggleFavorite(song.id))
        }
    }

    fun addToQueue(song: SongEntity) {
        dispatch(PlayerAction.AddToQueue(song))
    }

    fun removeFromQueue(index: Int) {
        val state = _playerState.value
        if (index !in state.queue.indices) return
        dispatch(PlayerAction.RemoveFromQueue(index))
        musicPlayerManager.removeItemFromQueue(index, _playerState.value.queue)
    }

    fun reorderQueue(from: Int, to: Int) {
        val state = _playerState.value
        if (from !in state.queue.indices || to !in state.queue.indices) return
        dispatch(PlayerAction.ReorderQueue(from, to))
        musicPlayerManager.moveQueueItem(from, to, _playerState.value.queue)
        notificationRepository.showOsd("🔄 Queue reordered")
    }

    fun clearQueue() {
        dispatch(PlayerAction.ClearQueue)
        musicPlayerManager.mediaController?.stop()
        musicPlayerManager.mediaController?.clearMediaItems()
    }
}
