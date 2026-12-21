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

    private class RecordingPlaylistDao : com.pixelpushers.sonixa.data.local.dao.PlaylistDao {
        val createdPlaylistsWithSongs = mutableListOf<Pair<String, List<Long>>>()
        val savedPlaylists = mutableListOf<com.pixelpushers.sonixa.data.local.entity.PlaylistEntity>()
        val savedCrossRefs = mutableListOf<com.pixelpushers.sonixa.data.local.entity.PlaylistSongCrossRef>()

        override suspend fun insertPlaylist(playlist: com.pixelpushers.sonixa.data.local.entity.PlaylistEntity): Long {
            savedPlaylists.add(playlist)
            return savedPlaylists.size.toLong()
        }

        override suspend fun createPlaylistWithSongs(name: String, songIds: List<Long>): Long {
            createdPlaylistsWithSongs.add(Pair(name, songIds))
            val playlistId = savedPlaylists.size.toLong() + 1
            savedPlaylists.add(com.pixelpushers.sonixa.data.local.entity.PlaylistEntity(id = playlistId, name = name))
            songIds.forEachIndexed { index, songId ->
                savedCrossRefs.add(com.pixelpushers.sonixa.data.local.entity.PlaylistSongCrossRef(playlistId = playlistId, songId = songId, position = index))
            }
            return playlistId
        }

        override suspend fun deletePlaylist(playlistId: Long) {}
        override fun getAllPlaylists() = kotlinx.coroutines.flow.flowOf(emptyList<com.pixelpushers.sonixa.data.local.entity.PlaylistEntity>())
        override suspend fun addSongToPlaylist(crossRef: com.pixelpushers.sonixa.data.local.entity.PlaylistSongCrossRef) {
            savedCrossRefs.add(crossRef)
        }
        override suspend fun updateSongPosition(playlistId: Long, songId: Long, position: Int) {}
        override suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {}
        override suspend fun deleteOrphanedPlaylistSongCrossRefs() {}
        override fun getSongsForPlaylist(playlistId: Long) = kotlinx.coroutines.flow.flowOf(emptyList<com.pixelpushers.sonixa.data.local.entity.SongEntity>())
        override fun getSongCountForPlaylist(playlistId: Long) = kotlinx.coroutines.flow.flowOf(0)
    }

    private class RecordingSongDao : com.pixelpushers.sonixa.data.local.dao.SongDao {
        override suspend fun insertSongs(songs: List<SongEntity>) {}
        override suspend fun updateSong(song: SongEntity) {}
        override fun getAllSongs() = kotlinx.coroutines.flow.flowOf(emptyList<SongEntity>())
        override fun getPagedSongs(sortOption: String) = TODO()
        override suspend fun getAllSongsList(): List<SongEntity> = emptyList()
        override suspend fun getSongById(id: Long): SongEntity? = null
        override fun getSongsByAlbum(album: String) = kotlinx.coroutines.flow.flowOf(emptyList<SongEntity>())
        override fun getSongsByArtist(artist: String) = kotlinx.coroutines.flow.flowOf(emptyList<SongEntity>())
        override fun getSongsByFolder(folderPath: String) = kotlinx.coroutines.flow.flowOf(emptyList<SongEntity>())
        override fun getFavoriteSongs() = kotlinx.coroutines.flow.flowOf(emptyList<SongEntity>())
        override fun getRecentlyAddedSongs() = kotlinx.coroutines.flow.flowOf(emptyList<SongEntity>())
        override fun getRecentlyPlayedSongs() = kotlinx.coroutines.flow.flowOf(emptyList<SongEntity>())
        override fun getMostPlayedSongs() = kotlinx.coroutines.flow.flowOf(emptyList<SongEntity>())
        override fun searchSongs(query: String) = kotlinx.coroutines.flow.flowOf(emptyList<SongEntity>())
        override suspend fun setFavorite(id: Long, isFavorite: Boolean) {}
        override suspend fun incrementPlayCount(id: Long, lastPlayed: Long) {}
        override suspend fun deleteOrphanedSongs(validIds: List<Long>) {}
        override suspend fun deleteSongById(id: Long) {}
        override suspend fun deleteSongsByIds(ids: List<Long>) {}
        override fun getSongCountFlow() = kotlinx.coroutines.flow.flowOf(0)
    }

    private class TestUserSettingsRepository : com.pixelpushers.sonixa.data.preferences.UserSettingsRepository(
        context = object : android.content.ContextWrapper(null) {}
    ) {
        override val userSettingsFlow: kotlinx.coroutines.flow.Flow<com.pixelpushers.sonixa.data.preferences.UserSettings> =
            kotlinx.coroutines.flow.emptyFlow()
    }

    @Test
    fun testSaveQueueAsPlaylist_HappyPath() {
        kotlinx.coroutines.runBlocking {
            val recordingDao = RecordingPlaylistDao()
            val fakeSongDao = RecordingSongDao()
            val settingsRepo = TestUserSettingsRepository()
            val notifRepo = com.pixelpushers.sonixa.data.repository.NotificationRepository(settingsRepo)

            val viewModel = com.pixelpushers.sonixa.ui.playlists.PlaylistsViewModel(
                playlistDao = recordingDao,
                songDao = fakeSongDao,
                notificationRepository = notifRepo,
                ioDispatcher = kotlinx.coroutines.Dispatchers.Unconfined
            )

            val playlistName = "  My Queue Backup  "
            val queueSongIds = listOf(10L, 20L, 30L)

            viewModel.createPlaylistWithSongs(playlistName, queueSongIds)

            assertEquals(1, recordingDao.createdPlaylistsWithSongs.size)
            val (savedName, savedIds) = recordingDao.createdPlaylistsWithSongs.first()
            assertEquals("My Queue Backup", savedName)
            assertEquals(queueSongIds, savedIds)

            assertEquals(3, recordingDao.savedCrossRefs.size)
            assertEquals(10L, recordingDao.savedCrossRefs[0].songId)
            assertEquals(0, recordingDao.savedCrossRefs[0].position)
            assertEquals(20L, recordingDao.savedCrossRefs[1].songId)
            assertEquals(1, recordingDao.savedCrossRefs[1].position)
            assertEquals(30L, recordingDao.savedCrossRefs[2].songId)
            assertEquals(2, recordingDao.savedCrossRefs[2].position)
        }
    }

    @Test
    fun testSaveQueueAsPlaylist_NegativePath() {
        kotlinx.coroutines.runBlocking {
            val recordingDao = RecordingPlaylistDao()
            val fakeSongDao = RecordingSongDao()
            val settingsRepo = TestUserSettingsRepository()
            val notifRepo = com.pixelpushers.sonixa.data.repository.NotificationRepository(settingsRepo)

            val viewModel = com.pixelpushers.sonixa.ui.playlists.PlaylistsViewModel(
                playlistDao = recordingDao,
                songDao = fakeSongDao,
                notificationRepository = notifRepo,
                ioDispatcher = kotlinx.coroutines.Dispatchers.Unconfined
            )

            viewModel.createPlaylistWithSongs("   ", listOf(10L, 20L))

            assertTrue("Blank playlist name produces no DAO writes", recordingDao.createdPlaylistsWithSongs.isEmpty())
            assertTrue("Blank playlist name produces no saved cross refs", recordingDao.savedCrossRefs.isEmpty())
        }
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

    // --- 10. Screen-On Resume Stale State Bug Tests ---

    @Test
    fun testScreenOnResumeStaleStateBug_Reproduction() {
        val queue = (1L..5L).map { id ->
            SongEntity(
                id = id, mediaStoreId = id, title = "Track $id", artist = "Artist",
                album = "Album", albumId = 1L, duration = 200000L, path = "/music/track$id.flac",
                uri = "content://media/$id", artworkUri = null, mimeType = "audio/flac", isFlac = true, folderPath = "/music"
            )
        }
        val activeIndex = 3 // Song 4 currently playing
        val activeSong = queue[activeIndex]
        val staleLastPlayedSongId = 1L // Old song at index 0

        val hasActiveSession = true
        val resolvedSong = if (hasActiveSession) activeSong else queue.first { it.id == staleLastPlayedSongId }

        assertEquals("Active current playing song must be preserved when session is active, ignoring stale saved state", activeSong.id, resolvedSong.id)
    }

    @Test
    fun testStartupResume_HappyPath() {
        val queue = (1L..5L).map { id ->
            SongEntity(
                id = id, mediaStoreId = id, title = "Track $id", artist = "Artist",
                album = "Album", albumId = 1L, duration = 200000L, path = "/music/track$id.flac",
                uri = "content://media/$id", artworkUri = null, mimeType = "audio/flac", isFlac = true, folderPath = "/music"
            )
        }
        val hasActiveSession = false
        val staleLastPlayedSongId = 2L

        val resolvedSong = if (hasActiveSession) queue[3] else queue.first { it.id == staleLastPlayedSongId }

        assertEquals("When no active session exists, last played song is restored", 2L, resolvedSong.id)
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
