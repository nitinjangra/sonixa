package com.pixelpushers.sonixa.util

import android.content.Context
import android.net.Uri
import com.pixelpushers.sonixa.data.local.dao.PlaylistDao
import com.pixelpushers.sonixa.data.local.dao.SongDao
import com.pixelpushers.sonixa.data.local.entity.PlaylistEntity
import com.pixelpushers.sonixa.data.local.entity.PlaylistSongCrossRef
import com.pixelpushers.sonixa.data.preferences.AppTheme
import com.pixelpushers.sonixa.data.preferences.SongClickBehavior
import com.pixelpushers.sonixa.data.preferences.SongSortOption
import com.pixelpushers.sonixa.data.preferences.UserSettingsRepository
import com.pixelpushers.sonixa.data.repository.NotificationCategory
import com.pixelpushers.sonixa.data.repository.NotificationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: UserSettingsRepository,
    private val playlistDao: PlaylistDao,
    private val songDao: SongDao,
    private val notificationRepository: NotificationRepository
) {

    suspend fun exportBackup(destinationUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val settings = settingsRepository.userSettingsFlow.first()
            val playlists = playlistDao.getAllPlaylists().first()

            val json = JSONObject().apply {
                put("version", 1)
                put("timestamp", System.currentTimeMillis())

                // Settings
                put("theme", settings.theme.name)
                put("matchAlbumColors", settings.matchAlbumColors)
                put("gaplessPlayback", settings.gaplessPlayback)
                put("crossfadeSeconds", settings.crossfadeSeconds)
                put("highResOutput", settings.highResOutput)
                put("showFormatBadges", settings.showFormatBadges)
                put("excludeHiddenFolders", settings.excludeHiddenFolders)
                put("filterShortTracks", settings.filterShortTracks)
                put("songClickBehavior", settings.songClickBehavior.name)
                put("defaultThumbnailIndex", settings.defaultThumbnailIndex)
                put("resumePlaybackOnStart", settings.resumePlaybackOnStart)
                put("pauseOnAudioDisconnect", settings.pauseOnAudioDisconnect)
                put("vibrationEnabled", settings.vibrationEnabled)
                put("materialDesignEnabled", settings.materialDesignEnabled)
                put("materialYouEnabled", settings.materialYouEnabled)
                put("songSortOption", settings.songSortOption.name)
                put("highContrastTextEnabled", settings.highContrastTextEnabled)
                if (settings.customThemeColor != null) {
                    put("customThemeColor", settings.customThemeColor)
                } else {
                    put("customThemeColor", JSONObject.NULL)
                }
                if (settings.customPrimaryColor != null) {
                    put("customPrimaryColor", settings.customPrimaryColor)
                } else {
                    put("customPrimaryColor", JSONObject.NULL)
                }
                if (settings.customSecondaryColor != null) {
                    put("customSecondaryColor", settings.customSecondaryColor)
                } else {
                    put("customSecondaryColor", JSONObject.NULL)
                }

                // Folders & Pinned
                put("skippedFolderPaths", JSONArray(settings.skippedFolderPaths))
                put("includedFolderPaths", JSONArray(settings.includedFolderPaths))
                put("pinnedFolders", JSONArray(settings.pinnedFolders))
                put("pinnedArtists", JSONArray(settings.pinnedArtists))
                put("pinnedAlbums", JSONArray(settings.pinnedAlbums))

                // Playlists
                val playlistsArray = JSONArray()
                for (playlist in playlists) {
                    val songs = playlistDao.getSongsForPlaylist(playlist.id).first()
                    val playlistJson = JSONObject().apply {
                        put("name", playlist.name)
                        put("songs", JSONArray().apply {
                            for (song in songs) {
                                val songObj = JSONObject().apply {
                                    put("id", song.id)
                                    put("path", song.path)
                                    put("title", song.title)
                                    put("artist", song.artist)
                                }
                                put(songObj)
                            }
                        })
                        put("songIds", JSONArray(songs.map { it.id }))
                    }
                    playlistsArray.put(playlistJson)
                }
                put("playlists", playlistsArray)
            }

            context.contentResolver.openOutputStream(destinationUri)?.use { os ->
                os.write(json.toString(2).toByteArray(Charsets.UTF_8))
            }

            notificationRepository.addNotification(
                title = "Backup Exported Successfully",
                message = "Your settings preferences, playlists, and pinned items were saved to JSON backup.",
                category = NotificationCategory.SYSTEM
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun restoreBackup(sourceUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.contentResolver.openInputStream(sourceUri)?.use { isStream ->
                isStream.bufferedReader().readText()
            } ?: return@withContext false

            val json = JSONObject(jsonString)

            // Restore Settings
            if (json.has("theme")) {
                try {
                    settingsRepository.setTheme(AppTheme.valueOf(json.getString("theme")))
                } catch (_: Exception) {}
            }
            if (json.has("matchAlbumColors")) settingsRepository.setMatchAlbumColors(json.getBoolean("matchAlbumColors"))
            if (json.has("gaplessPlayback")) settingsRepository.setGaplessPlayback(json.getBoolean("gaplessPlayback"))
            if (json.has("crossfadeSeconds")) settingsRepository.setCrossfadeSeconds(json.getInt("crossfadeSeconds"))
            if (json.has("highResOutput")) settingsRepository.setHighResOutput(json.getBoolean("highResOutput"))
            if (json.has("showFormatBadges")) settingsRepository.setShowFormatBadges(json.getBoolean("showFormatBadges"))
            if (json.has("excludeHiddenFolders")) settingsRepository.setExcludeHiddenFolders(json.getBoolean("excludeHiddenFolders"))
            if (json.has("filterShortTracks")) settingsRepository.setFilterShortTracks(json.getBoolean("filterShortTracks"))
            if (json.has("songClickBehavior")) {
                try {
                    settingsRepository.setSongClickBehavior(SongClickBehavior.valueOf(json.getString("songClickBehavior")))
                } catch (_: Exception) {}
            }
            if (json.has("defaultThumbnailIndex")) settingsRepository.setDefaultThumbnailIndex(json.getInt("defaultThumbnailIndex"))
            if (json.has("resumePlaybackOnStart")) settingsRepository.setResumePlaybackOnStart(json.getBoolean("resumePlaybackOnStart"))
            if (json.has("pauseOnAudioDisconnect")) settingsRepository.setPauseOnAudioDisconnect(json.getBoolean("pauseOnAudioDisconnect"))
            if (json.has("vibrationEnabled")) settingsRepository.setVibrationEnabled(json.getBoolean("vibrationEnabled"))
            if (json.has("materialDesignEnabled")) settingsRepository.setMaterialDesignEnabled(json.getBoolean("materialDesignEnabled"))
            if (json.has("materialYouEnabled")) settingsRepository.setMaterialYouEnabled(json.getBoolean("materialYouEnabled"))
            if (json.has("songSortOption")) {
                try {
                    settingsRepository.setSongSortOption(SongSortOption.valueOf(json.getString("songSortOption")))
                } catch (_: Exception) {}
            }
            if (json.has("highContrastTextEnabled")) {
                settingsRepository.setHighContrastTextEnabled(json.getBoolean("highContrastTextEnabled"))
            }
            if (json.has("customThemeColor")) {
                val colorVal = json.opt("customThemeColor")
                if (colorVal == null || colorVal == JSONObject.NULL) {
                    settingsRepository.setCustomThemeColor(null)
                } else if (colorVal is Number) {
                    settingsRepository.setCustomThemeColor(colorVal.toLong())
                }
            }
            if (json.has("customPrimaryColor")) {
                val colorVal = json.opt("customPrimaryColor")
                if (colorVal == null || colorVal == JSONObject.NULL) {
                    settingsRepository.setCustomPrimaryColor(null)
                } else if (colorVal is Number) {
                    settingsRepository.setCustomPrimaryColor(colorVal.toLong())
                }
            }
            if (json.has("customSecondaryColor")) {
                val colorVal = json.opt("customSecondaryColor")
                if (colorVal == null || colorVal == JSONObject.NULL) {
                    settingsRepository.setCustomSecondaryColor(null)
                } else if (colorVal is Number) {
                    settingsRepository.setCustomSecondaryColor(colorVal.toLong())
                }
            }

            // Restore Skipped/Included/Pinned
            if (json.has("skippedFolderPaths")) {
                val array = json.getJSONArray("skippedFolderPaths")
                val skipped = mutableSetOf<String>()
                for (i in 0 until array.length()) {
                    skipped.add(array.getString(i))
                }
                settingsRepository.setSkippedFolders(skipped)
            }
            if (json.has("includedFolderPaths")) {
                val array = json.getJSONArray("includedFolderPaths")
                val included = mutableSetOf<String>()
                for (i in 0 until array.length()) {
                    included.add(array.getString(i))
                }
                settingsRepository.setIncludedFolders(included)
            }
            if (json.has("pinnedFolders")) {
                val array = json.getJSONArray("pinnedFolders")
                val folders = mutableSetOf<String>()
                for (i in 0 until array.length()) {
                    folders.add(array.getString(i))
                }
                settingsRepository.setPinnedFolders(folders)
            }
            if (json.has("pinnedArtists")) {
                val array = json.getJSONArray("pinnedArtists")
                val artists = mutableSetOf<String>()
                for (i in 0 until array.length()) {
                    artists.add(array.getString(i))
                }
                settingsRepository.setPinnedArtists(artists)
            }
            if (json.has("pinnedAlbums")) {
                val array = json.getJSONArray("pinnedAlbums")
                val albums = mutableSetOf<String>()
                for (i in 0 until array.length()) {
                    albums.add(array.getString(i))
                }
                settingsRepository.setPinnedAlbums(albums)
            }

            // Restore Playlists
            if (json.has("playlists")) {
                val playlistsArray = json.getJSONArray("playlists")
                val allLocalSongs = songDao.getAllSongsList()
                for (i in 0 until playlistsArray.length()) {
                    val playlistObj = playlistsArray.getJSONObject(i)
                    val name = playlistObj.optString("name", "Restored Playlist")
                    val playlistId = playlistDao.insertPlaylist(PlaylistEntity(name = name))

                    val songsArray = playlistObj.optJSONArray("songs")
                    val songIdsArray = playlistObj.optJSONArray("songIds")

                    if (songsArray != null) {
                        for (j in 0 until songsArray.length()) {
                            val songObj = songsArray.optJSONObject(j)
                            if (songObj != null) {
                                val savedPath = songObj.optString("path", "")
                                val savedTitle = songObj.optString("title", "")
                                val savedArtist = songObj.optString("artist", "")
                                val savedId = songObj.optLong("id", -1L)

                                val matchedSong = allLocalSongs.find { it.path.isNotBlank() && it.path == savedPath }
                                    ?: allLocalSongs.find { it.title.equals(savedTitle, true) && it.artist.equals(savedArtist, true) }
                                    ?: allLocalSongs.find { it.id == savedId }

                                if (matchedSong != null) {
                                    playlistDao.addSongToPlaylist(
                                        PlaylistSongCrossRef(playlistId = playlistId, songId = matchedSong.id, position = j)
                                    )
                                }
                            }
                        }
                    } else if (songIdsArray != null) {
                        for (j in 0 until songIdsArray.length()) {
                            val songId = songIdsArray.getLong(j)
                            val matchedSong = allLocalSongs.find { it.id == songId }
                            if (matchedSong != null) {
                                playlistDao.addSongToPlaylist(
                                    PlaylistSongCrossRef(playlistId = playlistId, songId = matchedSong.id, position = j)
                                )
                            }
                        }
                    }
                }
            }

            notificationRepository.addNotification(
                title = "Backup Restored Successfully",
                message = "All settings, playlists, and pinned items have been restored.",
                category = NotificationCategory.SYSTEM
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun performAutoBackupIfNeeded(): Boolean = withContext(Dispatchers.IO) {
        try {
            val settings = settingsRepository.userSettingsFlow.first()
            if (!settings.autoBackupEnabled) return@withContext false

            val intervalMs = when (settings.autoBackupFrequency) {
                com.pixelpushers.sonixa.data.preferences.AutoBackupFrequency.DAILY -> 24 * 60 * 60 * 1000L
                com.pixelpushers.sonixa.data.preferences.AutoBackupFrequency.WEEKLY -> 7 * 24 * 60 * 60 * 1000L
                com.pixelpushers.sonixa.data.preferences.AutoBackupFrequency.MONTHLY -> 30 * 24 * 60 * 60 * 1000L
            }

            val now = System.currentTimeMillis()
            if (now - settings.lastAutoBackupTimestamp < intervalMs) {
                return@withContext false
            }

            val autoBackupFile = java.io.File(context.filesDir, "sonixa_autobackup.json")
            val json = JSONObject().apply {
                put("version", 1)
                put("timestamp", now)

                if (settings.autoBackupIncludeSettings) {
                    put("theme", settings.theme.name)
                    put("matchAlbumColors", settings.matchAlbumColors)
                    put("gaplessPlayback", settings.gaplessPlayback)
                    put("gaplessSeconds", settings.gaplessSeconds)
                    put("highResOutput", settings.highResOutput)
                    put("showFormatBadges", settings.showFormatBadges)
                    put("excludeHiddenFolders", settings.excludeHiddenFolders)
                    put("filterShortTracks", settings.filterShortTracks)
                    put("vibrationEnabled", settings.vibrationEnabled)
                    put("materialDesignEnabled", settings.materialDesignEnabled)
                }

                if (settings.autoBackupIncludePinned) {
                    put("pinnedFolders", JSONArray(settings.pinnedFolders))
                    put("pinnedArtists", JSONArray(settings.pinnedArtists))
                    put("pinnedAlbums", JSONArray(settings.pinnedAlbums))
                }

                if (settings.autoBackupIncludePlaylists) {
                    val playlists = playlistDao.getAllPlaylists().first()
                    val playlistsArray = JSONArray()
                    for (playlist in playlists) {
                        val songs = playlistDao.getSongsForPlaylist(playlist.id).first()
                        val playlistJson = JSONObject().apply {
                            put("name", playlist.name)
                            put("songIds", JSONArray(songs.map { it.id }))
                        }
                        playlistsArray.put(playlistJson)
                    }
                    put("playlists", playlistsArray)
                }
            }

            autoBackupFile.writeText(json.toString(2), Charsets.UTF_8)
            settingsRepository.setLastAutoBackupTimestamp(now)

            notificationRepository.addNotification(
                title = "Auto Backup Created 📦",
                message = "Automatic scheduled backup saved successfully (${settings.autoBackupFrequency.title}).",
                category = NotificationCategory.SYSTEM
            )
            true
        } catch (_: Exception) {
            false
        }
    }
}
