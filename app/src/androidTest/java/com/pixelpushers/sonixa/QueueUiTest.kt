package com.pixelpushers.sonixa

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.ui.queue.QueueScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QueueUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testQueueScreenRendersItems() {
        val queue = listOf(
            SongEntity(
                id = 1L, mediaStoreId = 1L, title = "First Song", artist = "Artist A",
                album = "Album", albumId = 1L, duration = 150000L, path = "/music/1.flac",
                uri = "content://media/1", artworkUri = null, mimeType = "audio/flac", isFlac = true, folderPath = "/music"
            ),
            SongEntity(
                id = 2L, mediaStoreId = 2L, title = "Second Song", artist = "Artist B",
                album = "Album", albumId = 1L, duration = 180000L, path = "/music/2.flac",
                uri = "content://media/2", artworkUri = null, mimeType = "audio/flac", isFlac = true, folderPath = "/music"
            )
        )

        composeTestRule.setContent {
            QueueScreen(
                queue = queue,
                currentIndex = 0,
                onSongSelect = {},
                onRemoveFromQueue = {},
                onClearQueue = {},
                onReorderQueue = { _, _ -> },
                onBack = {}
            )
        }

        // Verify queue items rendered
        composeTestRule.onNodeWithText("First Song").assertExists()
        composeTestRule.onNodeWithText("Second Song").assertExists()
    }
}
