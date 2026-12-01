package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.data.local.entity.SongEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class M3uParserTest {

    @Test
    fun testM3uLineParsingAndMatching() {
        val sampleSongs = listOf(
            SongEntity(
                id = 1L,
                mediaStoreId = 1L,
                title = "Song One",
                artist = "Artist A",
                album = "Album A",
                albumId = 10L,
                duration = 180000L,
                path = "/storage/emulated/0/Music/song1.flac",
                uri = "content://media/audio/1",
                artworkUri = null,
                mimeType = "audio/flac",
                isFlac = true,
                folderPath = "/storage/emulated/0/Music"
            ),
            SongEntity(
                id = 2L,
                mediaStoreId = 2L,
                title = "Song Two",
                artist = "Artist B",
                album = "Album B",
                albumId = 20L,
                duration = 200000L,
                path = "/storage/emulated/0/Music/song2.mp3",
                uri = "content://media/audio/2",
                artworkUri = null,
                mimeType = "audio/mpeg",
                isFlac = false,
                folderPath = "/storage/emulated/0/Music"
            )
        )

        val m3uContent = """
            #EXTM3U
            #EXTINF:180,Artist A - Song One
            /storage/emulated/0/Music/song1.flac
            # Comment line to ignore
            invalid_line_without_match.wav
            song2.mp3
        """.trimIndent()

        val lines = m3uContent.lines()
        val matchedSongs = mutableListOf<SongEntity>()

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue
            val match = sampleSongs.find { song ->
                song.path.equals(trimmed, ignoreCase = true) ||
                song.path.endsWith(trimmed, ignoreCase = true) ||
                File(song.path).name.equals(File(trimmed).name, ignoreCase = true)
            }
            if (match != null && !matchedSongs.contains(match)) {
                matchedSongs.add(match)
            }
        }

        assertEquals(2, matchedSongs.size)
        assertEquals("Song One", matchedSongs[0].title)
        assertEquals("Song Two", matchedSongs[1].title)
    }
}
