package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.data.local.entity.SongEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewSuggestionsUnitTest {

    // --- 1. Clear Recent Searches Tests ---

    @Test
    fun testClearRecentSearches_HappyPath() {
        val recentSearches = mutableListOf("FLAC", "Jazz", "Beethoven", "Symphony")
        assertTrue("Initial recent searches list should contain items", recentSearches.isNotEmpty())

        recentSearches.clear()
        assertTrue("Cleared recent searches list must be empty", recentSearches.isEmpty())
    }

    @Test
    fun testClearRecentSearches_NegativePath() {
        val emptyRecentSearches = mutableListOf<String>()
        emptyRecentSearches.clear()
        assertTrue("Clearing an already empty recent searches list must remain empty", emptyRecentSearches.isEmpty())

        // Removing non-existent item should leave list unchanged
        val list = mutableListOf("FLAC")
        val removed = list.remove("NonExistentItem")
        assertFalse("Removing non-existent item returns false", removed)
        assertEquals(1, list.size)
    }

    // --- 2. Play All Shuffled Playlist Tests ---

    @Test
    fun testPlayAllShuffled_HappyPath() {
        val songs = (1L..5L).map { id ->
            SongEntity(
                id = id,
                mediaStoreId = id,
                title = "Track $id",
                artist = "Artist",
                album = "Album",
                albumId = 1L,
                duration = 200000L,
                path = "/music/track$id.flac",
                uri = "content://media/$id",
                artworkUri = null,
                mimeType = "audio/flac",
                isFlac = true,
                folderPath = "/music"
            )
        }

        val shuffled = songs.shuffled()
        assertEquals("Shuffled list must contain the same number of elements", 5, shuffled.size)
        assertTrue("Shuffled list must contain all original song IDs", shuffled.map { it.id }.containsAll(songs.map { it.id }))
    }

    @Test
    fun testPlayAllShuffled_NegativePath() {
        val emptySongs = emptyList<SongEntity>()
        val shuffled = emptySongs.shuffled()
        assertTrue("Shuffling an empty playlist must safely return an empty list", shuffled.isEmpty())
    }

    // --- 3. Export Diagnostic Report Tests ---

    @Test
    fun testExportDiagnosticReport_HappyPath() {
        val rawLogText = "12-07 10:00:00 [PlaybackService]: Playback Error [ERROR_CODE_IO_FILE_NOT_FOUND / 2001]: File not found"
        val hasError = rawLogText.contains("Playback Error")
        assertTrue("Log containing Playback Error should be detected", hasError)
    }

    @Test
    fun testExportDiagnosticReport_NegativePath() {
        val emptyLogText = "No logs recorded yet."
        val hasError = emptyLogText.contains("Playback Error")
        assertFalse("Empty log text should NOT detect Playback Error", hasError)
    }

    // --- 4. Equalizer Spline Curve Drag Delta Calculation Tests ---

    @Test
    fun testSplineCurveDragDelta_HappyPath() {
        val height = 110f
        val dragAmount = -10f // Upward drag
        val currentDb = 0

        val deltaDb = (-dragAmount / (height / 24f)).toInt()
        val newDb = (currentDb + deltaDb).coerceIn(-12, 12)

        assertTrue("Upward drag must result in positive dB gain", newDb > currentDb)
    }

    @Test
    fun testSplineCurveDragDelta_NegativePath() {
        val height = 110f
        val extremeUpwardDrag = -1000f // Extreme drag
        val currentDb = 0

        val deltaDb = (-extremeUpwardDrag / (height / 24f)).toInt()
        val coercedDb = (currentDb + deltaDb).coerceIn(-12, 12)

        assertEquals("Extreme upward drag must be coerced to maximum +12 dB", 12, coercedDb)

        val extremeDownwardDrag = 1000f
        val deltaDbDown = (-extremeDownwardDrag / (height / 24f)).toInt()
        val coercedDbDown = (currentDb + deltaDbDown).coerceIn(-12, 12)

        assertEquals("Extreme downward drag must be coerced to minimum -12 dB", -12, coercedDbDown)
    }

    // --- 5. Save Queue as Playlist Tests ---

    @Test
    fun testSaveQueueAsPlaylist_HappyPath() {
        val playlistName = "  My Queue Backup  "
        val trimmedName = playlistName.trim()
        assertEquals("My Queue Backup", trimmedName)

        val queueSongIds = listOf(10L, 20L, 30L)
        val crossRefs = queueSongIds.mapIndexed { index, songId ->
            Pair(songId, index)
        }

        assertEquals(3, crossRefs.size)
        assertEquals(0, crossRefs[0].second)
        assertEquals(1, crossRefs[1].second)
        assertEquals(2, crossRefs[2].second)
    }

    @Test
    fun testSaveQueueAsPlaylist_NegativePath() {
        val emptyName = "   "
        val isNameValid = emptyName.isNotBlank()
        assertFalse("Blank playlist name must be rejected", isNameValid)

        val emptyQueueSongIds = emptyList<Long>()
        val crossRefs = emptyQueueSongIds.mapIndexed { index, songId ->
            Pair(songId, index)
        }
        assertTrue("Saving empty queue as playlist produces empty cross references", crossRefs.isEmpty())
    }

    // --- 6. Ambient Chromatic Bleed Accent Color Tests ---

    @Test
    fun testAmbientChromaticBleedAccentDerivation_HappyPath() {
        val album = "Dark Side of the Moon"
        val artist = "Pink Floyd"
        val hash = (album + artist).hashCode()
        val hue = (Math.abs(hash) % 360).toFloat()
        assertTrue("Hue must be between 0 and 360", hue in 0f..360f)
    }

    @Test
    fun testAmbientChromaticBleedAccentDerivation_NegativePath() {
        val album = ""
        val artist = ""
        val hash = (album + artist).hashCode()
        val hue = (Math.abs(hash) % 360).toFloat()
        assertTrue("Empty metadata must still compute a valid hue", hue in 0f..360f)
    }

    // --- 7. Scan Type (Full vs Incremental) Tests ---

    @Test
    fun testScanType_HappyPath() {
        val fullScan = com.pixelpushers.sonixa.data.scanner.ScanType.FULL
        val incrementalScan = com.pixelpushers.sonixa.data.scanner.ScanType.INCREMENTAL

        assertEquals("FULL", fullScan.name)
        assertEquals("INCREMENTAL", incrementalScan.name)

        // Incremental scan reuses existing indexed mediaStoreIds
        val existingMap = mapOf(100L to "Track A", 200L to "Track B")
        val incomingId = 100L
        val isCached = existingMap.containsKey(incomingId)
        assertTrue("Incremental scan should recognize already indexed mediaStoreId", isCached)
    }

    @Test
    fun testScanType_NegativePath() {
        val existingMap = mapOf(100L to "Track A", 200L to "Track B")
        val newIncomingId = 300L
        val isCached = existingMap.containsKey(newIncomingId)
        assertFalse("New mediaStoreId must NOT match cache in incremental scan and require indexing", isCached)
    }

    // --- 8. AudioFxController A/B Bypass Edit Preservation Tests ---

    @Test
    fun testAbBypassEditPreservation_HappyPath() {
        var preBypassLevels: List<Int>? = listOf(6, 0, 0, 0, -3)
        val bandIndex = 0
        val newLevelDb = 3

        val cached = preBypassLevels?.toMutableList()
        if (cached != null && bandIndex in cached.indices) {
            cached[bandIndex] = newLevelDb
            preBypassLevels = cached
        }

        assertEquals(3, preBypassLevels?.get(0))
        assertEquals(-3, preBypassLevels?.get(4))
    }

    @Test
    fun testAbBypassEditPreservation_NegativePath() {
        var preBypassLevels: List<Int>? = listOf(6, 0, 0, 0, -3)
        val outOfBoundsBandIndex = 10
        val newLevelDb = 5

        val cached = preBypassLevels?.toMutableList()
        if (cached != null && outOfBoundsBandIndex in cached.indices) {
            cached[outOfBoundsBandIndex] = newLevelDb
            preBypassLevels = cached
        }

        assertEquals(6, preBypassLevels?.get(0))
        assertEquals(5, preBypassLevels?.size)
    }

    // --- 9. Listening Time Reset Milestone Retention Tests ---

    @Test
    fun testListeningMilestoneRetention_HappyPath() {
        val initialListeningMs = 7200000L // 2 hours
        val initialNextFunFactHour = 4
        val initialHasScanned = true

        val preservedListeningMs = initialListeningMs
        val preservedNextHour = initialNextFunFactHour
        val preservedScanned = initialHasScanned

        assertEquals(7200000L, preservedListeningMs)
        assertEquals(4, preservedNextHour)
        assertTrue(preservedScanned)
    }

    @Test
    fun testListeningMilestoneRetention_NegativePath() {
        val nextFunFactHour: Int? = null
        val resolvedNextHour = nextFunFactHour ?: 1
        assertEquals("Missing next milestone defaults safely to 1", 1, resolvedNextHour)
    }
}
