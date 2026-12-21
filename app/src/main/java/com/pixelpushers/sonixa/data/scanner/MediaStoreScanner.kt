package com.pixelpushers.sonixa.data.scanner

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import java.io.FileOutputStream
import android.os.Environment
import androidx.compose.runtime.Immutable
import com.pixelpushers.sonixa.data.local.dao.PlaylistDao
import com.pixelpushers.sonixa.data.local.dao.SongDao
import com.pixelpushers.sonixa.data.local.entity.PlaylistEntity
import com.pixelpushers.sonixa.data.local.entity.PlaylistSongCrossRef
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.data.preferences.UserSettingsRepository
import com.pixelpushers.sonixa.data.repository.NotificationCategory
import com.pixelpushers.sonixa.data.repository.NotificationRepository
import com.pixelpushers.sonixa.util.LocalLogger
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

fun normalizePath(path: String): String {
    return path.replace("/tree/primary:", "/storage/emulated/0/")
        .replace("/tree/primary%3A", "/storage/emulated/0/")
        .replace("/tree/raw:", "")
        .replace("/tree/", "/")
        .replace("primary%3A", "/storage/emulated/0/")
        .replace("primary:", "/storage/emulated/0/")
        .replace("Internal Storage", "/storage/emulated/0")
        .trimEnd('/')
}

fun matchesFolder(folderPath: String, includedFolderPaths: Set<String>): Boolean {
    if (includedFolderPaths.isEmpty()) return true
    val normalizedFolderPath = normalizePath(folderPath)
    return includedFolderPaths.any { inc ->
        val normalizedInc = normalizePath(inc)
        normalizedFolderPath.equals(normalizedInc, ignoreCase = true) ||
        normalizedFolderPath.startsWith("$normalizedInc/", ignoreCase = true)
    }
}

enum class ScanType {
    FULL,
    INCREMENTAL
}

@Immutable
data class ScanProgress(
    val isScanning: Boolean = false,
    val scannedCount: Int = 0,
    val currentFolder: String = ""
)

@Singleton
class MediaStoreScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val songDao: SongDao,
    private val playlistDao: PlaylistDao,
    private val userSettingsRepository: UserSettingsRepository,
    private val localLogger: LocalLogger,
    private val notificationRepository: NotificationRepository
) {
    private val _scanProgress = MutableStateFlow(ScanProgress())
    val scanProgress: StateFlow<ScanProgress> = _scanProgress.asStateFlow()

    fun cancelScan() {
        _scanProgress.value = ScanProgress(isScanning = false, scannedCount = 0, currentFolder = "")
    }

    suspend fun scanMusic(
        minDurationMs: Long = 30000L,
        excludeHiddenFolders: Boolean = true,
        skippedFolderPaths: Set<String> = emptySet(),
        includedFolderPaths: Set<String> = emptySet(),
        ignoreTracksSmallerThan1Mb: Boolean = true,
        scanType: ScanType = ScanType.FULL
    ) = withContext(Dispatchers.IO) {
        _scanProgress.value = ScanProgress(isScanning = true, scannedCount = 0, currentFolder = "")
        notificationRepository.showOsd("🔄 Music Scan Started")

        val existingSongsMap = if (scanType == ScanType.INCREMENTAL) {
            try {
                songDao.getAllSongsList().associateBy { it.mediaStoreId }
            } catch (_: Exception) {
                emptyMap()
            }
        } else {
            emptyMap()
        }

        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.YEAR
        )

        val selection = """
            (${MediaStore.Audio.Media.IS_MUSIC} != 0 
             OR ${MediaStore.Audio.Media.MIME_TYPE} LIKE '%audio%' 
             OR ${MediaStore.Audio.Media.DATA} LIKE '%.m4a'
             OR ${MediaStore.Audio.Media.DATA} LIKE '%.mp4'
             OR ${MediaStore.Audio.Media.DATA} LIKE '%.flac'
             OR ${MediaStore.Audio.Media.DATA} LIKE '%.mp3'
             OR ${MediaStore.Audio.Media.DATA} LIKE '%.wav'
             OR ${MediaStore.Audio.Media.DATA} LIKE '%.aac'
             OR ${MediaStore.Audio.Media.DATA} LIKE '%.ogg')
            AND ${MediaStore.Audio.Media.DURATION} >= ?
        """.trimIndent()
        val selectionArgs = arrayOf(minDurationMs.toString())
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        val scannedSongs = mutableListOf<SongEntity>()
        val scannedIds = mutableListOf<Long>()

        try {
            context.contentResolver.query(
                collection,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val mimeTypeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
                val yearColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)

                while (cursor.moveToNext()) {
                    if (!_scanProgress.value.isScanning) {
                        break
                    }
                    val mediaStoreId = cursor.getLong(idColumn)
                    if (scanType == ScanType.INCREMENTAL && existingSongsMap.containsKey(mediaStoreId)) {
                        val existing = existingSongsMap[mediaStoreId]!!
                        scannedIds.add(mediaStoreId)
                        _scanProgress.value = ScanProgress(
                            isScanning = true,
                            scannedCount = scannedIds.size,
                            currentFolder = existing.folderPath
                        )
                        continue
                    }
                    val title = cursor.getString(titleColumn) ?: "Unknown Track"
                    val artist = cursor.getString(artistColumn) ?: "Unknown Artist"
                    val album = cursor.getString(albumColumn) ?: "Unknown Album"
                    val albumId = cursor.getLong(albumIdColumn)
                    val duration = cursor.getLong(durationColumn)
                    val path = cursor.getString(dataColumn) ?: ""
                    val mimeType = cursor.getString(mimeTypeColumn) ?: "audio/*"
                    val year = cursor.getInt(yearColumn)

                    val file = File(path)
                    val folderPath = file.parent ?: ""

                    // Check hidden folder exclusion
                    if (excludeHiddenFolders) {
                        val isHidden = folderPath.split(File.separatorChar).any { it.startsWith(".") }
                        if (isHidden) continue
                    }

                    // Check explicit skipped folder paths
                    if (skippedFolderPaths.any { folderPath.startsWith(it, ignoreCase = true) }) {
                        continue
                    }

                    // Check explicit included folder paths if specified
                    if (!matchesFolder(folderPath, includedFolderPaths)) {
                        continue
                    }

                    // Check file size (< 1MB)
                    if (ignoreTracksSmallerThan1Mb && file.exists() && file.length() < 1024 * 1024) {
                        continue
                    }

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        mediaStoreId
                    ).toString()

                    val albumArtUri = ContentUris.withAppendedId(
                        Uri.parse("content://media/external/audio/albumart"),
                        albumId
                    ).toString()

                    var finalArtworkUri = albumArtUri
                    val isFlac = mimeType.contains("flac", ignoreCase = true) || path.endsWith(".flac", ignoreCase = true)
                    val isM4a = mimeType.contains("mp4", ignoreCase = true) || mimeType.contains("aac", ignoreCase = true) || path.endsWith(".m4a", ignoreCase = true)
                    var sampleRate = 44100
                    var bitDepth = 16
                    var bitRate = 0
                    var trackGain = 0.0f
                    var albumGain = 0.0f

                    if (path.isNotEmpty() && file.exists()) {
                        val fileRetriever = MediaMetadataRetriever()
                        try {
                            fileRetriever.setDataSource(path)
                            val combinedMeta = listOfNotNull(
                                fileRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_WRITER),
                                fileRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_COMPILATION),
                                fileRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_AUTHOR),
                                fileRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST),
                                fileRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
                            ).joinToString(" ")

                            val trackMatch = Regex("REPLAYGAIN_TRACK_GAIN\\s*[:=]\\s*([+-]?\\d*\\.?\\d+)", RegexOption.IGNORE_CASE).find(combinedMeta)
                            if (trackMatch != null) {
                                trackGain = trackMatch.groupValues[1].toFloatOrNull() ?: 0.0f
                            }
                            val albumMatch = Regex("REPLAYGAIN_ALBUM_GAIN\\s*[:=]\\s*([+-]?\\d*\\.?\\d+)", RegexOption.IGNORE_CASE).find(combinedMeta)
                            if (albumMatch != null) {
                                albumGain = albumMatch.groupValues[1].toFloatOrNull() ?: 0.0f
                            }
                            val artBytes = fileRetriever.embeddedPicture
                            if (artBytes != null && artBytes.isNotEmpty()) {
                                val artDir = File(context.cacheDir, "album_art_cache").apply { if (!exists()) mkdirs() }
                                val artFile = File(artDir, "art_${mediaStoreId}.jpg")
                                if (!artFile.exists()) {
                                    try {
                                        val bitmap = BitmapFactory.decodeByteArray(artBytes, 0, artBytes.size)
                                        if (bitmap != null) {
                                            val maxDim = 600
                                            val scaledBitmap = if (bitmap.width > maxDim || bitmap.height > maxDim) {
                                                val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
                                                val targetW = if (aspect >= 1f) maxDim else (maxDim * aspect).toInt()
                                                val targetH = if (aspect >= 1f) (maxDim / aspect).toInt() else maxDim
                                                Bitmap.createScaledBitmap(bitmap, targetW.coerceAtLeast(1), targetH.coerceAtLeast(1), true)
                                            } else {
                                                bitmap
                                            }
                                            FileOutputStream(artFile).use { out ->
                                                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
                                            }
                                            if (scaledBitmap != bitmap) {
                                                scaledBitmap.recycle()
                                            }
                                            bitmap.recycle()
                                        } else {
                                            artFile.writeBytes(artBytes)
                                        }
                                    } catch (_: Exception) {
                                        artFile.writeBytes(artBytes)
                                    }
                                }
                                finalArtworkUri = artFile.absolutePath
                            }

                            if (isFlac || isM4a) {
                                val sr = fileRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)
                                val br = fileRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
                                if (sr != null) sampleRate = sr.toIntOrNull() ?: 44100
                                if (br != null) bitRate = (br.toIntOrNull() ?: 0) / 1000

                                if (sampleRate >= 88200 || bitRate > 1000) {
                                    bitDepth = 24
                                }
                            }
                        } catch (_: Exception) {
                            // Fallback defaults
                        } finally {
                            try { fileRetriever.release() } catch (_: Exception) {}
                        }
                    }

                    val normalizedMimeType = when {
                        path.endsWith(".m4a", ignoreCase = true) -> "audio/m4a"
                        path.endsWith(".mp3", ignoreCase = true) -> "audio/mpeg"
                        path.endsWith(".flac", ignoreCase = true) -> "audio/flac"
                        path.endsWith(".wav", ignoreCase = true) -> "audio/wav"
                        path.endsWith(".aac", ignoreCase = true) -> "audio/aac"
                        path.endsWith(".ogg", ignoreCase = true) -> "audio/ogg"
                        mimeType == "audio/mp4" -> "audio/m4a"
                        else -> mimeType
                    }

                    val song = SongEntity(
                        id = mediaStoreId,
                        mediaStoreId = mediaStoreId,
                        title = title,
                        artist = artist,
                        album = album,
                        albumId = albumId,
                        duration = duration,
                        path = path,
                        uri = contentUri,
                        artworkUri = finalArtworkUri,
                        mimeType = normalizedMimeType,
                        isFlac = isFlac,
                        sampleRate = sampleRate,
                        bitDepth = bitDepth,
                        bitRate = bitRate,
                        folderPath = folderPath,
                        year = year,
                        trackGain = trackGain,
                        albumGain = albumGain
                    )

                    scannedSongs.add(song)
                    scannedIds.add(mediaStoreId)

                    _scanProgress.value = ScanProgress(
                        isScanning = true,
                        scannedCount = scannedIds.size,
                        currentFolder = folderPath
                    )
                }
            }

            if (scannedSongs.isNotEmpty()) {
                songDao.insertSongs(scannedSongs)
            }
            if (scannedIds.isNotEmpty()) {
                songDao.deleteOrphanedSongs(scannedIds)
            }

            userSettingsRepository.setHasScanned(true)

            val settings = userSettingsRepository.userSettingsFlow.first()
            if (settings.createPlaylistsFromM3u) {
<<<<<<< HEAD
                val validSongsForM3u = try {
                    songDao.getAllSongsList()
                } catch (_: Exception) {
                    scannedSongs
                }
                if (validSongsForM3u.isNotEmpty()) {
                    scanAndImportM3uPlaylists(validSongsForM3u)
=======
                val allSongsForPlaylists = if (scanType == ScanType.INCREMENTAL) {
                    (existingSongsMap.values + scannedSongs).distinctBy { it.id }
                } else {
                    scannedSongs
                }
                if (allSongsForPlaylists.isNotEmpty()) {
                    scanAndImportM3uPlaylists(allSongsForPlaylists)
>>>>>>> 1345120 (fix(library, scanner): order paged songs dynamically, align grid click order with sorted list, and preserve edits in incremental scan)
                }
            }

            if (scannedSongs.isNotEmpty()) {
                val songCountText = if (scannedSongs.size == 1) "1 new track" else "${scannedSongs.size} new tracks"
                notificationRepository.addNotification(
                    title = "Library Scan Complete 🎧",
                    message = "Successfully scanned $songCountText into your music library.",
                    category = NotificationCategory.SYSTEM
                )
                notificationRepository.showOsd("✅ Library Scan Complete ($songCountText)")
            } else if (scanType == ScanType.INCREMENTAL) {
                notificationRepository.addNotification(
                    title = "Library Scan Complete 🎧",
                    message = "Incremental scan complete. Library is up to date.",
                    category = NotificationCategory.SYSTEM
                )
                notificationRepository.showOsd("✅ Library Scan Complete (Up to date)")
            }
        } catch (e: Exception) {
            if (_scanProgress.value.isScanning) {
                localLogger.log("MediaStoreScanner", "Scan failed: ${e.message}")
                notificationRepository.addNotification(
                    title = "⚠️ Library Scan Notice",
                    message = "Initial music scan encountered an issue. You can rescan or send a diagnostic report to the developer via Settings / Local Logs.",
                    category = NotificationCategory.PLAYBACK_ISSUES
                )
            }
        } finally {
            _scanProgress.value = ScanProgress(
                isScanning = false,
                scannedCount = scannedSongs.size,
                currentFolder = ""
            )
        }
    }

    private suspend fun scanAndImportM3uPlaylists(allSongs: List<SongEntity>) {
        try {
            val rootDirs = listOfNotNull(
                Environment.getExternalStorageDirectory(),
                File("/storage/emulated/0/Music"),
                File("/storage/emulated/0/Download"),
                context.getExternalFilesDir(null)
            ).filter { it.exists() && it.isDirectory }

            val m3uFiles = mutableListOf<File>()
            for (dir in rootDirs) {
                walkForM3u(dir, m3uFiles)
            }

            for (m3uFile in m3uFiles) {
                val playlistName = m3uFile.nameWithoutExtension.ifBlank { "Imported Playlist" }
                val matchedSongs = mutableListOf<SongEntity>()
                try {
                    val lines = m3uFile.readLines(Charsets.UTF_8)
                    for (line in lines) {
                        val trimmed = line.trim()
                        if (trimmed.isEmpty() || trimmed.startsWith("#")) continue
                        val match = allSongs.find { song ->
                            song.path.equals(trimmed, ignoreCase = true) ||
                            song.path.endsWith(trimmed, ignoreCase = true) ||
                            File(song.path).name.equals(File(trimmed).name, ignoreCase = true)
                        }
                        if (match != null && !matchedSongs.contains(match)) {
                            matchedSongs.add(match)
                        }
                    }
                } catch (_: Exception) {}

                if (matchedSongs.isNotEmpty()) {
                    val existingPlaylists = playlistDao.getAllPlaylists().first()
                    var playlistEntity = existingPlaylists.find { it.name.equals(playlistName, ignoreCase = true) }
                    if (playlistEntity == null) {
                        val newId = playlistDao.insertPlaylist(PlaylistEntity(name = playlistName))
                        playlistEntity = PlaylistEntity(id = newId, name = playlistName)
                    }

                    for (song in matchedSongs) {
                        playlistDao.addSongToPlaylist(PlaylistSongCrossRef(playlistId = playlistEntity.id, songId = song.id))
                    }
                }
            }
        } catch (_: Exception) {}
    }

    private fun walkForM3u(dir: File?, result: MutableList<File>) {
        if (dir == null) return
        try {
            val files = dir.listFiles() ?: return
            for (file in files) {
                if (file.isDirectory) {
                    walkForM3u(file, result)
                } else if (file.isFile) {
                    val name = file.name.lowercase()
                    if (name.endsWith(".m3u") || name.endsWith(".m3u8")) {
                        result.add(file)
                    }
                }
            }
        } catch (_: Exception) {}
    }
}
