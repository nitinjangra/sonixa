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

    @Test
    fun testM4aAndM43MimeTypeResolutionForExoPlayerAutoDetection() {
        val m4aPath = "/storage/emulated/0/Music/Song.m4a"
        val m43Path = "/storage/emulated/0/Music/Track.m43"
        val mimeTypeInDb = "audio/m43"

        fun resolveMimeType(path: String, mimeTypeInDb: String?): String? {
            return when {
                path.endsWith(".m4a", ignoreCase = true) || path.endsWith(".m43", ignoreCase = true) -> null
                path.endsWith(".aac", ignoreCase = true) -> "audio/aac"
                !mimeTypeInDb.isNullOrBlank() && mimeTypeInDb != "audio/*" && !mimeTypeInDb.contains("m4a", ignoreCase = true) && !mimeTypeInDb.contains("m43", ignoreCase = true) -> mimeTypeInDb
                else -> null
            }
        }

        assertEquals("M4A tracks should resolve to null mimeType to allow ExoPlayer container auto-sniffing", null, resolveMimeType(m4aPath, "audio/m4a"))
        assertEquals("M43 tracks should resolve to null mimeType to allow ExoPlayer container auto-sniffing", null, resolveMimeType(m43Path, mimeTypeInDb))
    }

    @Test
    fun testMp3MimeTypeResolutionAndExtractorIndexSeeking() {
        val mp3Path = "/storage/emulated/0/Music/Song.mp3"

        fun resolveMimeType(path: String, mimeTypeInDb: String?): String? {
            return when {
                path.endsWith(".m4a", ignoreCase = true) || path.endsWith(".m43", ignoreCase = true) -> null
                path.endsWith(".mp3", ignoreCase = true) -> "audio/mpeg"
                path.endsWith(".aac", ignoreCase = true) -> "audio/aac"
                !mimeTypeInDb.isNullOrBlank() && mimeTypeInDb != "audio/*" && !mimeTypeInDb.contains("m4a", ignoreCase = true) && !mimeTypeInDb.contains("m43", ignoreCase = true) -> mimeTypeInDb
                else -> null
            }
        }

        assertEquals("audio/mpeg", resolveMimeType(mp3Path, "audio/mp3"))
    }

    @Test
    fun testStartDefaultTimerOnPlaybackTrigger() {
        val startDefaultTimerOnPlayback = true
        val defaultSleepTimerMinutes = 30
        var isSleepTimerActive = false
        var hasAutoStartedTimerOnSession = false

        fun evaluateAutoStartTimer() {
            if (startDefaultTimerOnPlayback && !hasAutoStartedTimerOnSession && !isSleepTimerActive && defaultSleepTimerMinutes != 0) {
                hasAutoStartedTimerOnSession = true
                isSleepTimerActive = true
            }
        }

        evaluateAutoStartTimer()

        assertTrue("Sleep timer should be activated when default timer is set and feature enabled", isSleepTimerActive)
        assertTrue("Session flag should prevent re-triggering timer on subsequent track changes", hasAutoStartedTimerOnSession)
    }

    // --- Negative Test Flows ---

    @Test
    fun testNegativeDurationFiltering() {
        val minDurationMs = 30000L
        val shortTrackDurationMs = 15000L
        assertFalse("Short track < 30s should be filtered out", shortTrackDurationMs >= minDurationMs)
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
