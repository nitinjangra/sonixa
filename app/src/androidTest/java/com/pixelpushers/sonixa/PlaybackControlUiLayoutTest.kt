package com.pixelpushers.sonixa

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.ui.nowplaying.PlayerAction
import com.pixelpushers.sonixa.ui.nowplaying.PlayerState
import com.pixelpushers.sonixa.ui.nowplaying.playerStateReducer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaybackControlUiLayoutTest {

    @Test
    fun testPlaybackControlPackageContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.pixelpushers.sonixa", appContext.packageName)
    }

    @Test
    fun testPlaybackControlStateLayoutParity() {
        val sampleSong = SongEntity(
            id = 200L,
            mediaStoreId = 200L,
            title = "Claire de Lune",
            artist = "Debussy",
            album = "Piano Classics",
            albumId = 20L,
            duration = 300000L,
            path = "/music/debussy.flac",
            uri = "content://media/200",
            artworkUri = null,
            mimeType = "audio/flac",
            isFlac = true,
            folderPath = "/music"
        )

        var state = PlayerState()
        state = playerStateReducer(state, PlayerAction.PlaySong(sampleSong, listOf(sampleSong)))

        assertNotNull(state.currentSong)
        assertEquals("Claire de Lune", state.currentSong?.title)
        assertEquals("Debussy", state.currentSong?.artist)
    }
}
