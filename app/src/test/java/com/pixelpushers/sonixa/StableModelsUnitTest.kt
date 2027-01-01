package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.data.local.entity.LyricsEntity
import com.pixelpushers.sonixa.data.local.entity.PlaylistEntity
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.data.repository.AppNotification
import com.pixelpushers.sonixa.service.EqualizerState
import com.pixelpushers.sonixa.service.PlaybackStateModel
import com.pixelpushers.sonixa.ui.nowplaying.PlayerState
import com.pixelpushers.sonixa.ui.nowplaying.RepeatMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StableModelsUnitTest {

    @Test
    fun testImmutableModelsInstantiation() {
        val song = SongEntity(
            id = 1L, mediaStoreId = 10L, title = "Test", artist = "Artist",
            album = "Album", albumId = 100L, duration = 120000L, path = "/path",
            uri = "uri", artworkUri = null, mimeType = "audio/flac", isFlac = true, folderPath = "/folder"
        )
        assertNotNull(song)

        val playlist = PlaylistEntity(id = 1L, name = "Favorites")
        assertNotNull(playlist)

        val lyrics = LyricsEntity(songId = 1L, syncedLyrics = null, plainLyrics = "Hello", isSynced = false)
        assertNotNull(lyrics)

        val notification = AppNotification(title = "Alert", message = "Msg", category = com.pixelpushers.sonixa.data.repository.NotificationCategory.SYSTEM)
        assertNotNull(notification)

        val eqState = EqualizerState(isEnabled = true)
        assertTrue(eqState.isEnabled)

        val playbackState = PlaybackStateModel(isPlaying = true)
        assertTrue(playbackState.isPlaying)

        val playerState = PlayerState(repeatMode = RepeatMode.ALL)
        assertEquals(RepeatMode.ALL, playerState.repeatMode)
    }
}
