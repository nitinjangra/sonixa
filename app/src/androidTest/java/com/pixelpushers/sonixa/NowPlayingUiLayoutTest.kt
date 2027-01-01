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
class NowPlayingUiLayoutTest {

    @Test
    fun testNowPlayingLayoutPackageContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.pixelpushers.sonixa", appContext.packageName)
    }

    @Test
    fun testNowPlayingLayoutStateRenderingParity() {
        val sampleSong = SongEntity(
            id = 100L,
            mediaStoreId = 100L,
            title = "Symphony No. 5",
            artist = "Beethoven",
            album = "Masterpieces",
            albumId = 10L,
            duration = 240000L,
            path = "/music/symphony5.flac",
            uri = "content://media/100",
            artworkUri = null,
            mimeType = "audio/flac",
            isFlac = true,
            folderPath = "/music"
        )

        var state = PlayerState()
        state = playerStateReducer(state, PlayerAction.PlaySong(sampleSong, listOf(sampleSong)))

        assertNotNull(state.currentSong)
        assertEquals("Symphony No. 5", state.currentSong?.title)
        assertEquals("Beethoven", state.currentSong?.artist)
        assertEquals(240000L, state.totalDurationMs)
    }
}
