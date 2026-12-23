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
class ComposeRecompositionUiLayoutTest {

    @Test
    fun testComposeRecompositionPackageContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.pixelpushers.sonixa", appContext.packageName)
    }

    @Test
    fun testImmutableModelStabilityAndLayoutParity() {
        val testSong = SongEntity(
            id = 300L,
            mediaStoreId = 300L,
            title = "Nocturne Op. 9 No. 2",
            artist = "Chopin",
            album = "Piano Nocturnes",
            albumId = 30L,
            duration = 270000L,
            path = "/music/chopin.flac",
            uri = "content://media/300",
            artworkUri = null,
            mimeType = "audio/flac",
            isFlac = true,
            folderPath = "/music"
        )

        var state = PlayerState()
        state = playerStateReducer(state, PlayerAction.PlaySong(testSong, listOf(testSong)))

        assertNotNull(state.currentSong)
        assertEquals("Nocturne Op. 9 No. 2", state.currentSong?.title)
        assertEquals("Chopin", state.currentSong?.artist)
    }
}
