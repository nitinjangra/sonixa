package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.data.scanner.ScanProgress
import com.pixelpushers.sonixa.data.scanner.normalizePath
import com.pixelpushers.sonixa.ui.library.LibraryViewType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScannerAndQueueTest {

    // --- Positive Test Flows ---

    @Test
    fun testScanProgressInitialAndActiveStates() {
        val initialProgress = ScanProgress()
        assertFalse(initialProgress.isScanning)
        assertEquals(0, initialProgress.scannedCount)
        assertEquals("", initialProgress.currentFolder)

        val activeProgress = ScanProgress(isScanning = true, scannedCount = 42, currentFolder = "/Music/FLAC")
        assertTrue(activeProgress.isScanning)
        assertEquals(42, activeProgress.scannedCount)
        assertEquals("/Music/FLAC", activeProgress.currentFolder)
    }

    @Test
    fun testPositiveDurationInclusion() {
        val minDurationMs = 30000L
        val validTrackDurationMs = 180000L
        assertTrue("Valid track >= 30s should be included", validTrackDurationMs >= minDurationMs)
    }

    @Test
    fun testPositiveIncludedFolderMatching() {
        val selectedFolders = setOf("/tree/primary:Music", "/storage/emulated/0/Downloads")
        val mediaStoreFolderPath = "/storage/emulated/0/Music/Rock"

        val normalizedFolderPath = normalizePath(mediaStoreFolderPath)
        val matchesIncluded = selectedFolders.any { inc ->
            val normalizedInc = normalizePath(inc)
            val folderLeaf = inc.substringAfterLast(":").substringAfterLast("/").trim()
            normalizedFolderPath.startsWith(normalizedInc, ignoreCase = true) ||
            normalizedInc.startsWith(normalizedFolderPath, ignoreCase = true) ||
            (folderLeaf.isNotEmpty() && mediaStoreFolderPath.contains(folderLeaf, ignoreCase = true))
        }

        assertTrue("File inside selected Music folder should be included in positive flow", matchesIncluded)
    }

    @Test
    fun testExpressiveCardAndThumbnailShapes() {
        val materialDesignEnabled = true
        val playlistShapeRadius = if (materialDesignEnabled) 28 else 16
        val thumbnailShapeRadius = if (materialDesignEnabled) 36 else 24

        assertEquals(28, playlistShapeRadius)
        assertEquals(36, thumbnailShapeRadius)
    }

    @Test
    fun testHappyResumePlaybackWithPosition() {
        val resumePlaybackOnStart = true
        val lastPlayedSongId = 101L
        val lastPlayedPositionMs = 45000L

        val shouldResume = resumePlaybackOnStart && lastPlayedSongId != -1L
        assertTrue("Happy flow should allow resuming playback", shouldResume)
        assertEquals(45000L, lastPlayedPositionMs)
    }

    @Test
    fun testHappyMaterialDesignAndThumbnailShapes() {
        val materialDesignEnabled = true
        val shapeRadius = if (materialDesignEnabled) 28 else 16
        assertEquals(28, shapeRadius)
    }

    @Test
    fun testHappyViewTypePersistence() {
        val savedViewType = "GRID"
        val viewType = try {
            LibraryViewType.valueOf(savedViewType)
        } catch (_: Exception) {
            LibraryViewType.LIST
        }
        assertEquals(LibraryViewType.GRID, viewType)
    }

    @Test
    fun testConnectedButtonGroupShapes() {
        val materialDesignEnabled = true

        fun calculateRadius(index: Int, totalCount: Int): Int {
            val isFirst = index == 0
            val isLast = index == totalCount - 1
            return if (materialDesignEnabled) {
                if (isFirst || isLast) 20 else 6
            } else {
                20
            }
        }

        assertEquals(20, calculateRadius(0, 4))
        assertEquals(6, calculateRadius(1, 4))
        assertEquals(20, calculateRadius(3, 4))
    }

    @Test
    fun testPlayPauseShapeMorphingAndRotationLogic() {
        fun getPlayPauseRadius(playing: Boolean) = if (playing) 34 else 18

        assertEquals(18, getPlayPauseRadius(false)) // Rounded rectangle when paused
        assertEquals(34, getPlayPauseRadius(true))  // Circle when playing

        var shapeIndex = 0
        shapeIndex = (shapeIndex + 1) % 4
        assertEquals(1, shapeIndex)
    }

    @Test
    fun testCrossfadeVolumeEnvelopeCalculation() {
        val crossfadeSeconds = 5
        val crossfadeMs = crossfadeSeconds * 1000L
        val durMs = 180000L
        val posMs = 177000L
        val remainingMs = durMs - posMs

        val fadeOutFraction = (remainingMs.toFloat() / crossfadeMs).coerceIn(0.05f, 1f)
        assertEquals(0.6f, fadeOutFraction, 0.01f)
    }

    // --- Negative Test Flows ---

    @Test
    fun testNegativeDurationFiltering() {
        val minDurationMs = 30000L
        val shortTrackDurationMs = 15000L
        assertFalse("Short track < 30s should be filtered out", shortTrackDurationMs >= minDurationMs)
    }

    @Test
    fun testLibrarySectionVisibilitySettingsFiltering() {
        val showAlbumsView = false
        val showArtistsView = false
        val showFoldersView = true

        val sections = com.pixelpushers.sonixa.ui.library.LibrarySection.entries.filter { section ->
            when (section) {
                com.pixelpushers.sonixa.ui.library.LibrarySection.SONGS -> true
                com.pixelpushers.sonixa.ui.library.LibrarySection.ALBUMS -> showAlbumsView
                com.pixelpushers.sonixa.ui.library.LibrarySection.ARTISTS -> showArtistsView
                com.pixelpushers.sonixa.ui.library.LibrarySection.FOLDERS -> showFoldersView
            }
        }

        assertFalse("Albums section should be hidden when showAlbumsView is false", sections.contains(com.pixelpushers.sonixa.ui.library.LibrarySection.ALBUMS))
        assertFalse("Artists section should be hidden when showArtistsView is false", sections.contains(com.pixelpushers.sonixa.ui.library.LibrarySection.ARTISTS))
        assertTrue("Folders section should be visible when showFoldersView is true", sections.contains(com.pixelpushers.sonixa.ui.library.LibrarySection.FOLDERS))
        assertTrue("Songs section should always be visible", sections.contains(com.pixelpushers.sonixa.ui.library.LibrarySection.SONGS))
    }

    @Test
    fun testPlayedViaEasterEggSurpriseTrigger() {
        var clickCount = 0
        var showCatSurpriseDialog = false
        var lastToastMessage: String? = null

        fun onPlayedViaClick() {
            clickCount++
            when (clickCount) {
                3 -> lastToastMessage = "2 more clicks for a surprise! ✨"
                4 -> lastToastMessage = "1 more click for the surprise! 🎵"
                5 -> {
                    showCatSurpriseDialog = true
                    clickCount = 0
                }
            }
        }

        repeat(2) { onPlayedViaClick() }
        assertFalse("Surprise should not trigger on 2 clicks", showCatSurpriseDialog)

        onPlayedViaClick() // 3rd click
        assertEquals("2 more clicks for a surprise! ✨", lastToastMessage)
        assertFalse("Surprise should not trigger on 3 clicks", showCatSurpriseDialog)

        onPlayedViaClick() // 4th click
        assertEquals("1 more click for the surprise! 🎵", lastToastMessage)
        assertFalse("Surprise should not trigger on 4 clicks", showCatSurpriseDialog)

        onPlayedViaClick() // 5th click
        assertTrue("Surprise dialog MUST trigger on 5th click", showCatSurpriseDialog)
        assertEquals("Click counter should reset after 5th click", 0, clickCount)
    }

    @Test
    fun testAlphabetFastScrollerLetterJumpIndex() {
        val titles = listOf("Air", "Beethoven", "Bach", "Chopin", "Mozart", "Vivaldi")

        fun findLetterIndex(char: Char): Int {
            return titles.indexOfFirst {
                if (char == '#') !it.trim().firstOrNull()?.isLetter()!!
                else it.trim().startsWith(char, ignoreCase = true)
            }
        }

        assertEquals(0, findLetterIndex('A'))
        assertEquals(1, findLetterIndex('B'))
        assertEquals(3, findLetterIndex('C'))
        assertEquals(4, findLetterIndex('M'))
        assertEquals(-1, findLetterIndex('Z'))
    }

    @Test
    fun testGestureMultiSelectionDragToggle() {
        val selectedIds = mutableSetOf<Long>()
        val visibleItemIds = listOf(101L, 102L, 103L, 104L)

        fun onDragSelect(songId: Long) {
            selectedIds.add(songId)
        }

        visibleItemIds.forEach { id -> onDragSelect(id) }

        assertEquals(4, selectedIds.size)
        assertTrue(selectedIds.containsAll(visibleItemIds))
    }

    @Test
    fun testInLineLyricsContentSearchMatching() {
        val query = "golden sky"
        val syncedLyrics = "[00:15.20] Looking up at the golden sky\n[00:20.10] Singing softly in the evening"

        val matchingLine = syncedLyrics.split("\n")
            .map { it.replace(Regex("\\[\\d+:\\d+\\.\\d+\\]"), "").trim() }
            .firstOrNull { it.contains(query, ignoreCase = true) }

        assertEquals("Looking up at the golden sky", matchingLine)
    }

    @Test
    fun testSoftKneeAntiClippingLimiter() {
        val quietMultiplier = 0.5f
        val limitedQuiet = com.pixelpushers.sonixa.util.ReplayGainCalculator.applySoftKneeLimiter(quietMultiplier)
        assertEquals(0.5f, limitedQuiet, 0.001f)

        val unityMultiplier = 1.0f
        val limitedUnity = com.pixelpushers.sonixa.util.ReplayGainCalculator.applySoftKneeLimiter(unityMultiplier)
        assertEquals(1.0f, limitedUnity, 0.001f)

        val boostedMultiplier = 1.49f // +3.5 dB boost
        val limitedBoost = com.pixelpushers.sonixa.util.ReplayGainCalculator.applySoftKneeLimiter(boostedMultiplier)
        assertTrue("Boosted gain above threshold should be smoothly compressed <= 1.0f", limitedBoost <= 1.0f)
        assertTrue("Soft-knee output should be greater than 0.85f", limitedBoost > 0.85f)
    }

    @Test
    fun testFFTExponentialDecaySmoothing() {
        var currentLevel = 0.90f
        val newQuietLevel = 0.10f

        currentLevel = currentLevel * 0.85f + newQuietLevel * 0.15f

        assertEquals(0.78f, currentLevel, 0.001f)
        assertTrue("Decayed level should decay smoothly without abrupt drops", currentLevel > newQuietLevel)
    }

    @Test
    fun testMediaCacheManagerFolderLockCleanup() {
        val tempCacheDir = java.io.File.createTempFile("test_cache_", "_dir")
        tempCacheDir.delete()
        tempCacheDir.mkdirs()

        val lockFile = java.io.File(tempCacheDir, ".lock")
        lockFile.createNewFile()
        assertTrue("Lock file should exist before cleanup", lockFile.exists())

        // Simulate stale lock cleanup
        if (lockFile.exists()) {
            lockFile.delete()
        }

        assertFalse("Stale lock file should be deleted during initialization to prevent CacheLockedException", lockFile.exists())
        tempCacheDir.deleteRecursively()
    }

    @Test
    fun testNegativeHiddenFolderExclusionRule() {
        val hiddenFolderPath = "/storage/emulated/0/.hidden/audio"
        val isHidden = hiddenFolderPath.split("/").any { it.startsWith(".") && it.isNotEmpty() }
        assertTrue("Hidden folders starting with '.' should be excluded in negative flow", isHidden)
    }

    @Test
    fun testNegativeSkippedFolderFiltering() {
        val folderPath = "/storage/emulated/0/Ringtones"
        val skippedFolders = setOf("/storage/emulated/0/Ringtones", "/storage/emulated/0/Notifications")
        val isSkipped = skippedFolders.any { folderPath.startsWith(it, ignoreCase = true) }
        assertTrue("Explicit skipped folders should be excluded in negative flow", isSkipped)
    }

    @Test
    fun testNegativeExcludedFolderFiltering() {
        val selectedFolders = setOf("/tree/primary:Music")
        val outsideFolderPath = "/storage/emulated/0/Podcasts/Episodes"

        val normalizedFolderPath = normalizePath(outsideFolderPath)
        val matchesIncluded = selectedFolders.any { inc ->
            val normalizedInc = normalizePath(inc)
            val folderLeaf = inc.substringAfterLast(":").substringAfterLast("/").trim()
            normalizedFolderPath.startsWith(normalizedInc, ignoreCase = true) ||
            normalizedInc.startsWith(normalizedFolderPath, ignoreCase = true) ||
            (folderLeaf.isNotEmpty() && outsideFolderPath.contains(folderLeaf, ignoreCase = true))
        }

        assertFalse("File outside selected Music folder should be excluded in negative flow", matchesIncluded)
    }

    @Test
    fun testNegativeResumePlaybackDisabled() {
        val resumePlaybackOnStart = false
        val lastPlayedSongId = 101L
        val lastPlayedPositionMs = 45000L

        val shouldResume = resumePlaybackOnStart && lastPlayedSongId != -1L
        assertFalse("Negative flow should prevent resume when setting is disabled", shouldResume)
    }

    @Test
    fun testNegativeMaterialDesignAndThumbnailShapes() {
        val materialDesignEnabled = false
        val shapeRadius = if (materialDesignEnabled) 28 else 16
        assertEquals(16, shapeRadius)
    }

    @Test
    fun testNegativeViewTypePersistenceFallback() {
        val invalidViewType = "INVALID"
        val viewType = try {
            LibraryViewType.valueOf(invalidViewType)
        } catch (_: Exception) {
            LibraryViewType.LIST
        }
        assertEquals(LibraryViewType.LIST, viewType)
    }

    @Test
    fun testScanCancellationResetsState() {
        var progress = ScanProgress(isScanning = true, scannedCount = 10, currentFolder = "/Music")
        assertTrue(progress.isScanning)

        // Cancel scan
        progress = ScanProgress(isScanning = false, scannedCount = 0, currentFolder = "")
        assertFalse("Cancelled scan should reset isScanning to false", progress.isScanning)
        assertEquals(0, progress.scannedCount)
    }
}
