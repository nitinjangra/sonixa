package com.pixelpushers.sonixa.ui.settings

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpushers.sonixa.data.local.dao.PlaylistDao
import com.pixelpushers.sonixa.data.local.dao.SongDao
import com.pixelpushers.sonixa.data.preferences.AppTheme
import com.pixelpushers.sonixa.data.preferences.SongClickBehavior
import com.pixelpushers.sonixa.data.preferences.UserSettings
import com.pixelpushers.sonixa.data.preferences.UserSettingsRepository
import com.pixelpushers.sonixa.data.repository.NotificationCategory
import com.pixelpushers.sonixa.data.repository.NotificationRepository
import com.pixelpushers.sonixa.data.scanner.MediaStoreScanner
import com.pixelpushers.sonixa.service.MusicPlayerManager
import com.pixelpushers.sonixa.util.BackupManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: UserSettingsRepository,
    private val scanner: MediaStoreScanner,
    private val backupManager: BackupManager,
    private val musicPlayerManager: MusicPlayerManager,
    private val notificationRepository: NotificationRepository,
    private val playlistDao: PlaylistDao,
    private val songDao: SongDao
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.userSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            settingsRepository.setTheme(theme)
            notificationRepository.showOsd("🎨 Theme updated")
        }
    }

    fun setHandOrientation(orientation: com.pixelpushers.sonixa.data.preferences.HandOrientation) {
        viewModelScope.launch { settingsRepository.setHandOrientation(orientation) }
    }

    fun setHasScanned(hasScanned: Boolean) {
        viewModelScope.launch { settingsRepository.setHasScanned(hasScanned) }
    }

    fun setLastSeenVersionCode(code: Int) {
        viewModelScope.launch { settingsRepository.setLastSeenVersionCode(code) }
    }

    fun addRecentAlbumThumbnail(uri: String) {
        viewModelScope.launch { settingsRepository.addRecentAlbumThumbnail(uri) }
    }

    fun addRecentArtistThumbnail(uri: String) {
        viewModelScope.launch { settingsRepository.addRecentArtistThumbnail(uri) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setVibrationEnabled(enabled)
            notificationRepository.showOsd(if (enabled) "📳 Haptic feedback enabled" else "📳 Haptic feedback disabled")
        }
    }

    fun setHighRefreshRate120HzEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHighRefreshRate120HzEnabled(enabled) }
    }

    fun setPreventResumeIfAudioPlaying(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setPreventResumeIfAudioPlaying(enabled) }
    }

    fun setCreatePlaylistsFromM3u(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setCreatePlaylistsFromM3u(enabled) }
    }

    fun setShowAlbumsView(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowAlbumsView(enabled) }
    }

    fun setShowHomePillLabels(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowHomePillLabels(enabled) }
    }

    fun setSliderStyle(style: com.pixelpushers.sonixa.data.preferences.SliderStyle) {
        viewModelScope.launch { settingsRepository.setSliderStyle(style) }
    }

    fun setShowArtistsView(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowArtistsView(enabled) }
    }

    fun setShowFoldersView(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowFoldersView(enabled) }
    }

    fun setMiniPlayerSwipeGesturesEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setMiniPlayerSwipeGesturesEnabled(enabled) }
    }

    fun setVolumeGesturesEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setVolumeGesturesEnabled(enabled) }
    }

    fun setVolumeNormalizationEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setVolumeNormalizationEnabled(enabled) }
    }

    fun setReplayGainMode(mode: com.pixelpushers.sonixa.util.ReplayGainMode) {
        viewModelScope.launch { settingsRepository.setReplayGainMode(mode) }
    }

    fun setPauseOnZeroVolume(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setPauseOnZeroVolume(enabled) }
    }

    fun setMaterialDesignEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setMaterialDesignEnabled(enabled) }
    }

    fun skipSetup() {
        viewModelScope.launch {
            settingsRepository.setIsSetupCompleted(false)
            settingsRepository.setHasScanned(true)
        }
    }

    fun completeSetup() {
        viewModelScope.launch {
            settingsRepository.setIsSetupCompleted(true)
            settingsRepository.setHasScanned(true)
        }
    }

    fun resumeSetup() {
        viewModelScope.launch {
            settingsRepository.setIsSetupCompleted(false)
            settingsRepository.setHasScanned(false)
        }
    }

    fun setMaterialYouEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setMaterialYouEnabled(enabled) }
    }

    fun togglePinFolder(folderPath: String) {
        viewModelScope.launch { settingsRepository.togglePinFolder(folderPath) }
    }

    fun togglePinArtist(artistName: String) {
        viewModelScope.launch { settingsRepository.togglePinArtist(artistName) }
    }

    fun togglePinAlbum(albumName: String) {
        viewModelScope.launch { settingsRepository.togglePinAlbum(albumName) }
    }

    fun setLibraryViewType(type: com.pixelpushers.sonixa.ui.library.LibraryViewType) {
        viewModelScope.launch { settingsRepository.setLibraryViewType(type.name) }
    }

    fun setPlaylistViewType(type: com.pixelpushers.sonixa.ui.library.LibraryViewType) {
        viewModelScope.launch { settingsRepository.setPlaylistViewType(type.name) }
    }

    fun exportBackup(uri: android.net.Uri) {
        viewModelScope.launch { backupManager.exportBackup(uri) }
    }

    fun restoreBackup(uri: android.net.Uri) {
        viewModelScope.launch { backupManager.restoreBackup(uri) }
    }

    fun setGlassmorphicLevel(level: Int) {
        viewModelScope.launch { settingsRepository.setGlassmorphicLevel(level) }
    }

    fun setDefaultSleepTimerMinutes(minutes: Int) {
        viewModelScope.launch { settingsRepository.setDefaultSleepTimerMinutes(minutes) }
    }

    fun setStartDefaultTimerOnPlayback(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setStartDefaultTimerOnPlayback(enabled) }
    }

    fun setMatchAlbumColors(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setMatchAlbumColors(enabled) }
    }

    fun setCustomSongThumbnailUri(uri: String?) {
        viewModelScope.launch { settingsRepository.setCustomSongThumbnailUri(uri) }
    }

    fun setCustomAlbumThumbnailUri(uri: String?) {
        viewModelScope.launch { settingsRepository.setCustomAlbumThumbnailUri(uri) }
    }

    fun setCustomArtistThumbnailUri(uri: String?) {
        viewModelScope.launch { settingsRepository.setCustomArtistThumbnailUri(uri) }
    }

    fun setGaplessPlayback(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setGaplessPlayback(enabled) }
    }

    fun setGaplessSeconds(seconds: Int) {
        viewModelScope.launch { settingsRepository.setGaplessSeconds(seconds) }
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoBackupEnabled(enabled) }
    }

    fun setAutoBackupFrequency(frequency: com.pixelpushers.sonixa.data.preferences.AutoBackupFrequency) {
        viewModelScope.launch { settingsRepository.setAutoBackupFrequency(frequency) }
    }

    fun setAutoBackupIncludePlaylists(include: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoBackupIncludePlaylists(include) }
    }

    fun setAutoBackupIncludeSettings(include: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoBackupIncludeSettings(include) }
    }

    fun setAutoBackupIncludePinned(include: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoBackupIncludePinned(include) }
    }

    fun setUpdateNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setUpdateNotificationsEnabled(enabled) }
    }

    fun setUpdateCheckFrequency(frequency: com.pixelpushers.sonixa.data.preferences.UpdateCheckFrequency) {
        viewModelScope.launch { settingsRepository.setUpdateCheckFrequency(frequency) }
    }

    fun setHighContrastTextEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHighContrastTextEnabled(enabled)
            notificationRepository.showOsd(if (enabled) "👁️ High contrast text enabled" else "👁️ High contrast text disabled")
        }
    }

    fun setSongSortOption(option: com.pixelpushers.sonixa.data.preferences.SongSortOption) {
        viewModelScope.launch {
            settingsRepository.setSongSortOption(option)
            notificationRepository.showOsd("🔤 Sort order: ${option.title}")
        }
    }

    fun setCustomGradientColors(primary: Long?, secondary: Long?) {
        viewModelScope.launch {
            settingsRepository.setCustomPrimaryColor(primary)
            settingsRepository.setCustomSecondaryColor(secondary)
            notificationRepository.showOsd("🎨 Custom gradient applied")
        }
    }

    fun resetSettingsToDefaults() {
        viewModelScope.launch {
            settingsRepository.resetToDefaults()
            notificationRepository.showOsd("🔄 Settings reset to defaults")
        }
    }

    fun purgeLibraryAndPlaylists(onResult: (Int) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                playlistDao.deleteOrphanedPlaylistSongCrossRefs()
                val existingSongs = songDao.getAllSongsList()
                val allPlaylists = playlistDao.getAllPlaylists().first()
                val missingSongIds = mutableListOf<Long>()

                for (song in existingSongs) {
                    val file = java.io.File(song.path)
                    if (!file.exists()) {
                        missingSongIds.add(song.id)
                        for (playlist in allPlaylists) {
                            playlistDao.removeSongFromPlaylist(playlist.id, song.id)
                        }
                        songDao.deleteSongById(song.id)
                    }
                }

                musicPlayerManager.purgeMissingSongs(missingSongIds)
                playlistDao.deleteOrphanedPlaylistSongCrossRefs()

                withContext(Dispatchers.Main) {
                    notificationRepository.addNotification(
                        title = "Library Purge Complete 🧹",
                        message = "Removed ${missingSongIds.size} missing/deleted tracks from database, playlists, and playback queue.",
                        category = NotificationCategory.SYSTEM
                    )
                    notificationRepository.showOsd("🧹 Purged ${missingSongIds.size} missing tracks")
                    onResult(missingSongIds.size)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    notificationRepository.addNotification(
                        title = "⚠️ Library Purge Error",
                        message = "Failed to complete library purge: ${e.message}",
                        category = NotificationCategory.PLAYBACK_ISSUES
                    )
                    notificationRepository.showOsd("⚠️ Library purge failed")
                    onResult(0)
                }
            }
        }
    }

    fun setCrossfadeSeconds(seconds: Int) {
        viewModelScope.launch { settingsRepository.setCrossfadeSeconds(seconds) }
    }

    fun setHighResOutput(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHighResOutput(enabled)
            notificationRepository.showOsd(if (enabled) "🎧 Hi-Res audio output enabled" else "🎧 Standard audio output")
        }
    }

    fun setShowFormatBadges(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowFormatBadges(enabled) }
    }

    fun setFilterShortTracks(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setFilterShortTracks(enabled) }
    }

    fun setExcludeHiddenFolders(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setExcludeHiddenFolders(enabled) }
    }

    fun setIgnoreTracksSmallerThan1Mb(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setIgnoreTracksSmallerThan1Mb(enabled) }
    }

    fun setSongClickBehavior(behavior: SongClickBehavior) {
        viewModelScope.launch {
            settingsRepository.setSongClickBehavior(behavior)
        }
    }

    fun setDefaultThumbnailIndex(index: Int) {
        viewModelScope.launch {
            settingsRepository.setDefaultThumbnailIndex(index)
        }
    }

    fun setDefaultSongThumbnailIndex(index: Int) {
        viewModelScope.launch { settingsRepository.setDefaultSongThumbnailIndex(index) }
    }

    fun setDefaultAlbumThumbnailIndex(index: Int) {
        viewModelScope.launch { settingsRepository.setDefaultAlbumThumbnailIndex(index) }
    }

    fun setDefaultArtistThumbnailIndex(index: Int) {
        viewModelScope.launch { settingsRepository.setDefaultArtistThumbnailIndex(index) }
    }

    fun setResumePlaybackOnStart(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setResumePlaybackOnStart(enabled)
        }
    }

    fun setPauseOnAudioDisconnect(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setPauseOnAudioDisconnect(enabled)
        }
    }

    fun generateRandomVectorTheme() {
        viewModelScope.launch {
            val random = Random(System.currentTimeMillis())
            val color = Color(
                red = random.nextFloat() * 0.7f + 0.3f,
                green = random.nextFloat() * 0.7f + 0.3f,
                blue = random.nextFloat() * 0.7f + 0.3f,
                alpha = 1f
            )
            settingsRepository.setCustomPrimaryColor(null)
            settingsRepository.setCustomSecondaryColor(null)
            settingsRepository.setCustomThemeColor(color.value.toLong())
            settingsRepository.setMatchAlbumColors(false)
        }
    }

    fun addIncludedFolder(path: String) {
        viewModelScope.launch {
            settingsRepository.addIncludedFolder(path)
            rescanLibrary()
        }
    }

    fun removeIncludedFolder(path: String) {
        viewModelScope.launch {
            settingsRepository.removeIncludedFolder(path)
            rescanLibrary()
        }
    }

    fun addSkippedFolder(path: String) {
        viewModelScope.launch {
            settingsRepository.addSkippedFolder(path)
            rescanLibrary()
        }
    }

    fun removeSkippedFolder(path: String) {
        viewModelScope.launch {
            settingsRepository.removeSkippedFolder(path)
            rescanLibrary()
        }
    }

    fun rescanLibrary(scanType: com.pixelpushers.sonixa.data.scanner.ScanType = com.pixelpushers.sonixa.data.scanner.ScanType.FULL) {
        viewModelScope.launch {
            notificationRepository.addNotification(
                title = "Library Scan Started 🔄",
                message = "Scanning music library in the background (${scanType.name.lowercase()} scan)...",
                category = NotificationCategory.SYSTEM
            )
            val s = settings.value
            val controller = musicPlayerManager.mediaController
            val wasPlaying = controller?.isPlaying == true
            if (wasPlaying) {
                controller?.pause()
            }

            scanner.scanMusic(
                minDurationMs = if (s.filterShortTracks) 30000L else 0L,
                excludeHiddenFolders = s.excludeHiddenFolders,
                skippedFolderPaths = s.skippedFolderPaths,
                includedFolderPaths = s.includedFolderPaths,
                ignoreTracksSmallerThan1Mb = s.ignoreTracksSmallerThan1Mb,
                scanType = scanType
            )

            if (wasPlaying) {
                controller?.play()
            }
        }
    }
}
