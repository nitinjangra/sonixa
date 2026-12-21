package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.ui.nowplaying.PlayerAction
import com.pixelpushers.sonixa.ui.nowplaying.PlayerState
import com.pixelpushers.sonixa.ui.nowplaying.RepeatMode
import com.pixelpushers.sonixa.ui.nowplaying.playerStateReducer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NowPlayingReducerTest {

    private fun createSampleSong(id: Long, title: String = "Track $id"): SongEntity {
        return SongEntity(
            id = id,
            mediaStoreId = id,
            title = title,
            artist = "Artist $id",
            album = "Album",
            albumId = 1L,
            duration = 180000L,
            path = "/music/track$id.flac",
            uri = "content://media/$id",
            artworkUri = null,
            mimeType = "audio/flac",
            isFlac = true,
            folderPath = "/music"
        )
    }

    @Test
    fun testPlaySongAction() {
        val song1 = createSampleSong(1)
        val song2 = createSampleSong(2)
        val playlist = listOf(song1, song2)

        val initialState = PlayerState()
        val newState = playerStateReducer(initialState, PlayerAction.PlaySong(song2, playlist))

        assertEquals(song2, newState.currentSong)
        assertTrue(newState.isPlaying)
        assertEquals(0L, newState.currentPositionMs)
        assertEquals(180000L, newState.totalDurationMs)
        assertEquals(playlist, newState.queue)
        assertEquals(1, newState.currentIndex)
    }

    @Test
    fun testSeekToAction() {
        val initialState = PlayerState(currentPositionMs = 1000L)
        val newState = playerStateReducer(initialState, PlayerAction.SeekTo(5000L))

        assertEquals(5000L, newState.currentPositionMs)
    }

    @Test
    fun testToggleShuffleAction() {
        val songs = (1L..5L).map { createSampleSong(it) }
        val initialState = PlayerState(
            currentSong = songs[2],
            queue = songs,
            currentIndex = 2,
            isShuffleEnabled = false
        )

        val newState = playerStateReducer(initialState, PlayerAction.ToggleShuffle)

        assertTrue(newState.isShuffleEnabled)
        assertEquals(5, newState.queue.size)
        assertEquals(songs[2], newState.queue[0]) // Current song pinned at top when shuffling
        assertEquals(0, newState.currentIndex)
    }

    @Test
    fun testToggleRepeatActionCycle() {
        var state = PlayerState(repeatMode = RepeatMode.OFF)

        state = playerStateReducer(state, PlayerAction.ToggleRepeat)
        assertEquals(RepeatMode.ALL, state.repeatMode)
        assertTrue(state.isRepeatEnabled)

        state = playerStateReducer(state, PlayerAction.ToggleRepeat)
        assertEquals(RepeatMode.ONE, state.repeatMode)
        assertTrue(state.isRepeatEnabled)

        state = playerStateReducer(state, PlayerAction.ToggleRepeat)
        assertEquals(RepeatMode.OFF, state.repeatMode)
        assertFalse(state.isRepeatEnabled)
    }

    @Test
    fun testSleepTimerActions() {
        var state = PlayerState()

        state = playerStateReducer(state, PlayerAction.StartSleepTimer(15))
        assertTrue(state.isSleepTimerActive)
        assertEquals(15 * 60 * 1000L, state.sleepTimerRemainingMs)

        state = playerStateReducer(state, PlayerAction.TickSleepTimer(10000L))
        assertEquals(10000L, state.sleepTimerRemainingMs)

        state = playerStateReducer(state, PlayerAction.TickSleepTimer(0L))
        assertFalse(state.isPlaying)
        assertFalse(state.isSleepTimerActive)
        assertEquals(0L, state.sleepTimerRemainingMs)

        state = playerStateReducer(state, PlayerAction.StopSleepTimer)
        assertFalse(state.isSleepTimerActive)
    }

    @Test
    fun testToggleFavoriteAction() {
        val song = createSampleSong(10).copy(isFavorite = false)
        val state = PlayerState(currentSong = song, queue = listOf(song))

        val newState = playerStateReducer(state, PlayerAction.ToggleFavorite(10L))

        assertTrue(newState.currentSong?.isFavorite == true)
        assertTrue(newState.queue[0].isFavorite)
    }

    @Test
    fun testAddToQueueAction() {
        val song1 = createSampleSong(1)
        val song2 = createSampleSong(2)
        val state = PlayerState(currentSong = song1, queue = listOf(song1))

        val newState = playerStateReducer(state, PlayerAction.AddToQueue(song2))

        assertEquals(2, newState.queue.size)
        assertEquals(song2, newState.queue[1])

        // Adding duplicate song should be a no-op
        val noOpState = playerStateReducer(newState, PlayerAction.AddToQueue(song2))
        assertEquals(2, noOpState.queue.size)
    }

    @Test
    fun testRemoveFromQueueAction() {
        val songs = (1L..4L).map { createSampleSong(it) }
        val state = PlayerState(
            currentSong = songs[2], // Index 2
            queue = songs,
            currentIndex = 2
        )

        // Remove item at index 0 (before current index)
        val newState = playerStateReducer(state, PlayerAction.RemoveFromQueue(0))

        assertEquals(3, newState.queue.size)
        assertEquals(1, newState.currentIndex) // Index shifts back from 2 to 1
        assertEquals(songs[2], newState.currentSong)
    }

    @Test
    fun testReorderQueueAction() {
        val songs = (1L..4L).map { createSampleSong(it) }
        val state = PlayerState(
            currentSong = songs[0], // Index 0
            queue = songs,
            currentIndex = 0
        )

        // Move index 0 to index 2
        val newState = playerStateReducer(state, PlayerAction.ReorderQueue(0, 2))

        assertEquals(2, newState.currentIndex)
        assertEquals(songs[0], newState.queue[2])
        assertEquals(songs[0], newState.currentSong)
    }

    @Test
    fun testClearQueueAction() {
        val songs = listOf(createSampleSong(1))
        val state = PlayerState(currentSong = songs[0], queue = songs, isPlaying = true)

        val newState = playerStateReducer(state, PlayerAction.ClearQueue)

        assertTrue(newState.queue.isEmpty())
        assertNull(newState.currentSong)
        assertEquals(0, newState.currentIndex)
        assertFalse(newState.isPlaying)
    }

    @Test
    fun testUpdatePlaybackStateAction() {
        val state = PlayerState(totalDurationMs = 200000L)
        val newState = playerStateReducer(state, PlayerAction.UpdatePlaybackState(isPlaying = true, positionMs = 12000L, durationMs = 200000L))

        assertTrue(newState.isPlaying)
        assertEquals(12000L, newState.currentPositionMs)
        assertEquals(200000L, newState.totalDurationMs)
    }

    @Test
    fun testUpdateQueueIndexAction() {
        val songs = (1L..3L).map { createSampleSong(it) }
        val state = PlayerState(
            currentSong = songs[0],
            queue = songs,
            currentIndex = 0
        )

        val newState = playerStateReducer(state, PlayerAction.UpdateQueueIndex(1))

        assertEquals(1, newState.currentIndex)
        assertEquals(songs[1], newState.currentSong)
        assertEquals(0L, newState.currentPositionMs)
    }
}
