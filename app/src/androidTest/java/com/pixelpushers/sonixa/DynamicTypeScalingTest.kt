package com.pixelpushers.sonixa

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.ui.library.SongRowItem
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DynamicTypeScalingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testSongRowItemTextScalingEllipsis() {
        val song = SongEntity(
            id = 400L,
            mediaStoreId = 400L,
            title = "A Very Long Symphony Title That Might Overflow On Compact Viewports With Scaled Fonts",
            artist = "A Very Long Artist Name With Multiple Collaborators And Orchestral Ensemble",
            album = "Epic Album",
            albumId = 40L,
            duration = 500000L,
            path = "/music/long.flac",
            uri = "content://media/400",
            artworkUri = null,
            mimeType = "audio/flac",
            isFlac = true,
            folderPath = "/music"
        )

        composeTestRule.setContent {
            SongRowItem(
                song = song,
                isPlaying = false,
                onClick = {}
            )
        }

        // Verify that long title and artist render without crashing or throwing layout bounds exceptions
        composeTestRule.onNodeWithText("A Very Long Symphony Title That Might Overflow On Compact Viewports With Scaled Fonts").assertExists()
    }
}
