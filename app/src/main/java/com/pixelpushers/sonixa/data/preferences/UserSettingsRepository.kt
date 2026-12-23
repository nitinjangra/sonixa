package com.pixelpushers.sonixa.data.preferences

import androidx.compose.runtime.Immutable
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pixelpushers.sonixa.data.repository.NotificationCategory
import com.pixelpushers.sonixa.data.repository.NotificationRepository
import com.pixelpushers.sonixa.util.ReplayGainMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

enum class AppTheme {
    SYSTEM, LIGHT, DARK, BLACK, DAY_NIGHT_AUTO
}

enum class SongClickBehavior {
    OPEN_NOW_PLAYING,
    PLAY_IN_BACKGROUND
}

enum class HandOrientation {
    RIGHT,
    LEFT
}

enum class SliderStyle(val title: String, val subtitle: String) {
    WAVEFORM_AMPLITUDE("Waveform Bars", "Audiophile amplitude bars with interactive scrubber"),
    MODERN_PULSE_LINE("Modern Pulse Line", "Sleek continuous line with glowing track indicator"),
    NEON_GLOW_CAPSULE("Neon Capsule Pill", "Thick capsule pill bar with vibrant neon accent"),
    CLASSIC_DOT_LINE("Classic Material Line", "Standard Material 3 progress bar with thumb dot")
}

enum class AutoBackupFrequency(val title: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

enum class UpdateCheckFrequency(val title: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    MANUAL_ONLY("Manual Only")
}

enum class SongSortOption(val title: String, val badge: String, val description: String) {
    TITLE_ASC("Title A-Z", "🔤", "Alphabetical order by track title"),
    ARTIST_ASC("Artist A-Z", "👤", "Alphabetical order by artist name"),
    ALBUM_ASC("Album A-Z", "💿", "Alphabetical order by album title"),
    DATE_ADDED_DESC("Date Added", "📅", "Most recently imported tracks first")
}

@Immutable
data class UserSettings(
    val theme: AppTheme = AppTheme.SYSTEM,
    val matchAlbumColors: Boolean = true,
    val gaplessPlayback: Boolean = true,
    val gaplessSeconds: Int = 2,
    val crossfadeSeconds: Int = 0,
    val highResOutput: Boolean = true,
    val showFormatBadges: Boolean = true,
    val excludeHiddenFolders: Boolean = true,
    val songClickBehavior: SongClickBehavior = SongClickBehavior.OPEN_NOW_PLAYING,
    val skippedFolderPaths: Set<String> = emptySet(),
    val defaultThumbnailIndex: Int = 0,
    val defaultSongThumbnailIndex: Int = 0,
    val defaultAlbumThumbnailIndex: Int = 0,
    val defaultArtistThumbnailIndex: Int = 0,
    val customThemeColor: Long? = null,
    val resumePlaybackOnStart: Boolean = false,
    val pauseOnAudioDisconnect: Boolean = true,
    val lastPlayedSongId: Long = -1L,
    val lastPlayedPositionMs: Long = 0L,
    val minTrackLengthSec: Int = 30,
    val totalListeningMs: Long = 0L,
    val notifiedHours: Int = 0,
    val filterShortTracks: Boolean = true,
    val hasScanned: Boolean = false,
    val isSetupCompleted: Boolean = true,
    val nextFunFactHour: Int = 1,
    val vibrationEnabled: Boolean = true,
    val includedFolderPaths: Set<String> = emptySet(),
    val materialDesignEnabled: Boolean = true,
    val materialYouEnabled: Boolean = true,
    val pinnedFolders: Set<String> = emptySet(),
    val pinnedArtists: Set<String> = emptySet(),
    val pinnedAlbums: Set<String> = emptySet(),
    val pauseOnZeroVolume: Boolean = false,
    val libraryViewType: String = "LIST",
    val playlistViewType: String = "LIST",
    val glassmorphicLevel: Int = 3,
    val ignoreTracksSmallerThan1Mb: Boolean = true,
    val dismissedNotificationTitles: Set<String> = emptySet(),
    val defaultSleepTimerMinutes: Int = 0,
    val startDefaultTimerOnPlayback: Boolean = false,
    val recentSearches: List<String> = emptyList(),
    val handOrientation: HandOrientation = HandOrientation.RIGHT,
    val customSongThumbnailUri: String? = null,
    val customAlbumThumbnailUri: String? = null,
    val customArtistThumbnailUri: String? = null,
    val highRefreshRate120HzEnabled: Boolean = false,
    val preventResumeIfAudioPlaying: Boolean = false,
    val createPlaylistsFromM3u: Boolean = true,
    val showAlbumsView: Boolean = true,
    val showArtistsView: Boolean = true,
    val showFoldersView: Boolean = true,
    val miniPlayerSwipeGesturesEnabled: Boolean = true,
    val volumeNormalizationEnabled: Boolean = false,
    val replayGainMode: ReplayGainMode = ReplayGainMode.TRACK,
    val lastSeenVersionCode: Int = 0,
    val recentAlbumThumbnails: List<String> = emptyList(),
    val recentArtistThumbnails: List<String> = emptyList(),
    val showHomePillLabels: Boolean = true,
    val sliderStyle: SliderStyle = SliderStyle.WAVEFORM_AMPLITUDE,
    val volumeGesturesEnabled: Boolean = true,
    val autoBackupEnabled: Boolean = false,
    val autoBackupFrequency: AutoBackupFrequency = AutoBackupFrequency.WEEKLY,
    val autoBackupIncludePlaylists: Boolean = true,
    val autoBackupIncludeSettings: Boolean = true,
    val autoBackupIncludePinned: Boolean = true,
    val lastAutoBackupTimestamp: Long = 0L,
    val updateNotificationsEnabled: Boolean = true,
    val updateCheckFrequency: UpdateCheckFrequency = UpdateCheckFrequency.WEEKLY,
    val lastUpdateCheckTimestamp: Long = 0L,
    val highContrastTextEnabled: Boolean = false,
    val songSortOption: SongSortOption = SongSortOption.TITLE_ASC,
    val customPrimaryColor: Long? = null,
    val customSecondaryColor: Long? = null,
    val isLoaded: Boolean = false
)

@Singleton
open class UserSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val MATCH_ALBUM_COLORS = booleanPreferencesKey("match_album_colors")
        val GAPLESS_PLAYBACK = booleanPreferencesKey("gapless_playback")
        val CROSSFADE_SECONDS = intPreferencesKey("crossfade_seconds")
        val HIGH_RES_OUTPUT = booleanPreferencesKey("high_res_output")
        val SHOW_FORMAT_BADGES = booleanPreferencesKey("show_format_badges")
        val EXCLUDE_HIDDEN_FOLDERS = booleanPreferencesKey("exclude_hidden_folders")
        val SONG_CLICK_BEHAVIOR = stringPreferencesKey("song_click_behavior")
        val SKIPPED_FOLDER_PATHS = stringSetPreferencesKey("skipped_folder_paths")
        val DEFAULT_THUMBNAIL_INDEX = intPreferencesKey("default_thumbnail_index")
        val DEFAULT_SONG_THUMBNAIL_INDEX = intPreferencesKey("default_song_thumbnail_index")
        val DEFAULT_ALBUM_THUMBNAIL_INDEX = intPreferencesKey("default_album_thumbnail_index")
        val DEFAULT_ARTIST_THUMBNAIL_INDEX = intPreferencesKey("default_artist_thumbnail_index")
        val CUSTOM_THEME_COLOR = longPreferencesKey("custom_theme_color")
        val RESUME_PLAYBACK_ON_START = booleanPreferencesKey("resume_playback_on_start")
        val PAUSE_ON_AUDIO_DISCONNECT = booleanPreferencesKey("pause_on_audio_disconnect")
        val LAST_PLAYED_SONG_ID = longPreferencesKey("last_played_song_id")
        val LAST_PLAYED_POSITION_MS = longPreferencesKey("last_played_position_ms")
        val MIN_TRACK_LENGTH_SEC = intPreferencesKey("min_track_length_sec")
        val TOTAL_LISTENING_MS = longPreferencesKey("total_listening_ms")
        val NOTIFIED_HOURS = intPreferencesKey("notified_hours")
        val FILTER_SHORT_TRACKS = booleanPreferencesKey("filter_short_tracks")
        val HAS_SCANNED = booleanPreferencesKey("has_scanned")
        val NEXT_FUN_FACT_HOUR = intPreferencesKey("next_fun_fact_hour")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val INCLUDED_FOLDER_PATHS = stringSetPreferencesKey("included_folder_paths")
        val MATERIAL_DESIGN_ENABLED = booleanPreferencesKey("material_design_enabled")
        val MATERIAL_YOU_ENABLED = booleanPreferencesKey("material_you_enabled")
        val PINNED_FOLDERS = stringSetPreferencesKey("pinned_folders")
        val PINNED_ARTISTS = stringSetPreferencesKey("pinned_artists")
        val PINNED_ALBUMS = stringSetPreferencesKey("pinned_albums")
        val PAUSE_ON_ZERO_VOLUME = booleanPreferencesKey("pause_on_zero_volume")
        val LIBRARY_VIEW_TYPE = stringPreferencesKey("library_view_type")
        val PLAYLIST_VIEW_TYPE = stringPreferencesKey("playlist_view_type")
        val GLASSMORPHIC_LEVEL = intPreferencesKey("glassmorphic_level")
        val IGNORE_TRACKS_SMALLER_THAN_1MB = booleanPreferencesKey("ignore_tracks_smaller_than_1mb")
        val DISMISSED_NOTIFICATION_TITLES = stringSetPreferencesKey("dismissed_notification_titles")
        val DEFAULT_SLEEP_TIMER_MINUTES = intPreferencesKey("default_sleep_timer_minutes")
        val START_DEFAULT_TIMER_ON_PLAYBACK = booleanPreferencesKey("start_default_timer_on_playback")
        val RECENT_SEARCHES = stringPreferencesKey("recent_search_queries")
        val HAND_ORIENTATION = stringPreferencesKey("hand_orientation")
        val CUSTOM_SONG_THUMBNAIL_URI = stringPreferencesKey("custom_song_thumbnail_uri")
        val CUSTOM_ALBUM_THUMBNAIL_URI = stringPreferencesKey("custom_album_thumbnail_uri")
        val CUSTOM_ARTIST_THUMBNAIL_URI = stringPreferencesKey("custom_artist_thumbnail_uri")
        val IS_SETUP_COMPLETED = booleanPreferencesKey("is_setup_completed")
        val HIGH_REFRESH_RATE_120HZ_ENABLED = booleanPreferencesKey("high_refresh_rate_120hz_enabled")
        val PREVENT_RESUME_IF_AUDIO_PLAYING = booleanPreferencesKey("prevent_resume_if_audio_playing")
        val CREATE_PLAYLISTS_FROM_M3U = booleanPreferencesKey("create_playlists_from_m3u")
        val SHOW_ALBUMS_VIEW = booleanPreferencesKey("show_albums_view")
        val SHOW_ARTISTS_VIEW = booleanPreferencesKey("show_artists_view")
        val SHOW_FOLDERS_VIEW = booleanPreferencesKey("show_folders_view")
        val MINI_PLAYER_SWIPE_GESTURES_ENABLED = booleanPreferencesKey("mini_player_swipe_gestures_enabled")
        val VOLUME_NORMALIZATION_ENABLED = booleanPreferencesKey("volume_normalization_enabled")
        val REPLAYGAIN_MODE = stringPreferencesKey("replay_gain_mode")
        val LAST_SEEN_VERSION_CODE = intPreferencesKey("last_seen_version_code")
        val RECENT_ALBUM_THUMBNAILS = stringPreferencesKey("recent_album_thumbnails")
        val RECENT_ARTIST_THUMBNAILS = stringPreferencesKey("recent_artist_thumbnails")
        val SHOW_HOME_PILL_LABELS = booleanPreferencesKey("show_home_pill_labels")
        val SLIDER_STYLE = stringPreferencesKey("slider_style")
        val VOLUME_GESTURES_ENABLED = booleanPreferencesKey("volume_gestures_enabled")
        val GAPLESS_SECONDS = intPreferencesKey("gapless_seconds")
        val AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
        val AUTO_BACKUP_FREQUENCY = stringPreferencesKey("auto_backup_frequency")
        val AUTO_BACKUP_INCLUDE_PLAYLISTS = booleanPreferencesKey("auto_backup_include_playlists")
        val AUTO_BACKUP_INCLUDE_SETTINGS = booleanPreferencesKey("auto_backup_include_settings")
        val AUTO_BACKUP_INCLUDE_PINNED = booleanPreferencesKey("auto_backup_include_pinned")
        val LAST_AUTO_BACKUP_TIMESTAMP = longPreferencesKey("last_auto_backup_timestamp")
        val UPDATE_NOTIFICATIONS_ENABLED = booleanPreferencesKey("update_notifications_enabled")
        val UPDATE_CHECK_FREQUENCY = stringPreferencesKey("update_check_frequency")
        val LAST_UPDATE_CHECK_TIMESTAMP = longPreferencesKey("last_update_check_timestamp")
        val HIGH_CONTRAST_TEXT_ENABLED = booleanPreferencesKey("high_contrast_text_enabled")
        val SONG_SORT_OPTION = stringPreferencesKey("song_sort_option")
        val CUSTOM_PRIMARY_COLOR = longPreferencesKey("custom_primary_color")
        val CUSTOM_SECONDARY_COLOR = longPreferencesKey("custom_secondary_color")
    }

    open val userSettingsFlow: Flow<UserSettings> get() = context.dataStore.data.map { prefs ->
        UserSettings(
            theme = try {
                AppTheme.valueOf(prefs[Keys.THEME] ?: AppTheme.SYSTEM.name)
            } catch (_: Exception) {
                AppTheme.SYSTEM
            },
            matchAlbumColors = prefs[Keys.MATCH_ALBUM_COLORS] ?: true,
            gaplessPlayback = prefs[Keys.GAPLESS_PLAYBACK] ?: true,
            gaplessSeconds = prefs[Keys.GAPLESS_SECONDS] ?: 2,
            crossfadeSeconds = prefs[Keys.CROSSFADE_SECONDS] ?: 0,
            highResOutput = prefs[Keys.HIGH_RES_OUTPUT] ?: true,
            showFormatBadges = prefs[Keys.SHOW_FORMAT_BADGES] ?: true,
            excludeHiddenFolders = prefs[Keys.EXCLUDE_HIDDEN_FOLDERS] ?: true,
            songClickBehavior = try {
                SongClickBehavior.valueOf(prefs[Keys.SONG_CLICK_BEHAVIOR] ?: SongClickBehavior.OPEN_NOW_PLAYING.name)
            } catch (_: Exception) {
                SongClickBehavior.OPEN_NOW_PLAYING
            },
            skippedFolderPaths = prefs[Keys.SKIPPED_FOLDER_PATHS] ?: emptySet(),
            defaultThumbnailIndex = prefs[Keys.DEFAULT_THUMBNAIL_INDEX] ?: 0,
            defaultSongThumbnailIndex = prefs[Keys.DEFAULT_SONG_THUMBNAIL_INDEX] ?: 0,
            defaultAlbumThumbnailIndex = prefs[Keys.DEFAULT_ALBUM_THUMBNAIL_INDEX] ?: prefs[Keys.DEFAULT_THUMBNAIL_INDEX] ?: 0,
            defaultArtistThumbnailIndex = prefs[Keys.DEFAULT_ARTIST_THUMBNAIL_INDEX] ?: 0,
            customThemeColor = prefs[Keys.CUSTOM_THEME_COLOR].let { if (it == 0L) null else it },
            resumePlaybackOnStart = prefs[Keys.RESUME_PLAYBACK_ON_START] ?: false,
            pauseOnAudioDisconnect = prefs[Keys.PAUSE_ON_AUDIO_DISCONNECT] ?: true,
            lastPlayedSongId = prefs[Keys.LAST_PLAYED_SONG_ID] ?: -1L,
            lastPlayedPositionMs = prefs[Keys.LAST_PLAYED_POSITION_MS] ?: 0L,
            minTrackLengthSec = prefs[Keys.MIN_TRACK_LENGTH_SEC] ?: 30,
            totalListeningMs = prefs[Keys.TOTAL_LISTENING_MS] ?: 0L,
            notifiedHours = prefs[Keys.NOTIFIED_HOURS] ?: 0,
            filterShortTracks = prefs[Keys.FILTER_SHORT_TRACKS] ?: true,
            hasScanned = prefs[Keys.HAS_SCANNED] ?: false,
            isSetupCompleted = prefs[Keys.IS_SETUP_COMPLETED] ?: true,
            nextFunFactHour = prefs[Keys.NEXT_FUN_FACT_HOUR] ?: 1,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            includedFolderPaths = prefs[Keys.INCLUDED_FOLDER_PATHS] ?: emptySet(),
            materialDesignEnabled = prefs[Keys.MATERIAL_DESIGN_ENABLED] ?: true,
            materialYouEnabled = prefs[Keys.MATERIAL_YOU_ENABLED] ?: true,
            pinnedFolders = prefs[Keys.PINNED_FOLDERS] ?: emptySet(),
            pinnedArtists = prefs[Keys.PINNED_ARTISTS] ?: emptySet(),
            pinnedAlbums = prefs[Keys.PINNED_ALBUMS] ?: emptySet(),
            pauseOnZeroVolume = prefs[Keys.PAUSE_ON_ZERO_VOLUME] ?: false,
            libraryViewType = prefs[Keys.LIBRARY_VIEW_TYPE] ?: "LIST",
            playlistViewType = prefs[Keys.PLAYLIST_VIEW_TYPE] ?: "LIST",
            glassmorphicLevel = prefs[Keys.GLASSMORPHIC_LEVEL] ?: 3,
            ignoreTracksSmallerThan1Mb = prefs[Keys.IGNORE_TRACKS_SMALLER_THAN_1MB] ?: true,
            dismissedNotificationTitles = prefs[Keys.DISMISSED_NOTIFICATION_TITLES] ?: emptySet(),
            defaultSleepTimerMinutes = prefs[Keys.DEFAULT_SLEEP_TIMER_MINUTES] ?: 0,
            startDefaultTimerOnPlayback = prefs[Keys.START_DEFAULT_TIMER_ON_PLAYBACK] ?: false,
            recentSearches = prefs[Keys.RECENT_SEARCHES]?.takeIf { it.isNotBlank() }?.split(Regex("[|\\u001F]")) ?: emptyList(),
            handOrientation = try {
                HandOrientation.valueOf(prefs[Keys.HAND_ORIENTATION] ?: HandOrientation.RIGHT.name)
            } catch (_: Exception) {
                HandOrientation.RIGHT
            },
            customSongThumbnailUri = prefs[Keys.CUSTOM_SONG_THUMBNAIL_URI]?.takeIf { it.isNotBlank() },
            customAlbumThumbnailUri = prefs[Keys.CUSTOM_ALBUM_THUMBNAIL_URI]?.takeIf { it.isNotBlank() },
            customArtistThumbnailUri = prefs[Keys.CUSTOM_ARTIST_THUMBNAIL_URI]?.takeIf { it.isNotBlank() },
            highRefreshRate120HzEnabled = prefs[Keys.HIGH_REFRESH_RATE_120HZ_ENABLED] ?: false,
            preventResumeIfAudioPlaying = prefs[Keys.PREVENT_RESUME_IF_AUDIO_PLAYING] ?: false,
            createPlaylistsFromM3u = prefs[Keys.CREATE_PLAYLISTS_FROM_M3U] ?: true,
            showAlbumsView = prefs[Keys.SHOW_ALBUMS_VIEW] ?: true,
            showArtistsView = prefs[Keys.SHOW_ARTISTS_VIEW] ?: true,
            showFoldersView = prefs[Keys.SHOW_FOLDERS_VIEW] ?: true,
            miniPlayerSwipeGesturesEnabled = prefs[Keys.MINI_PLAYER_SWIPE_GESTURES_ENABLED] ?: true,
            volumeNormalizationEnabled = prefs[Keys.VOLUME_NORMALIZATION_ENABLED] ?: false,
            replayGainMode = try {
                ReplayGainMode.valueOf(prefs[Keys.REPLAYGAIN_MODE] ?: ReplayGainMode.TRACK.name)
            } catch (_: Exception) {
                ReplayGainMode.TRACK
            },
            lastSeenVersionCode = prefs[Keys.LAST_SEEN_VERSION_CODE] ?: 0,
            recentAlbumThumbnails = prefs[Keys.RECENT_ALBUM_THUMBNAILS]?.takeIf { it.isNotBlank() }?.split(Regex("[|\\u001F]")) ?: emptyList(),
            recentArtistThumbnails = prefs[Keys.RECENT_ARTIST_THUMBNAILS]?.takeIf { it.isNotBlank() }?.split(Regex("[|\\u001F]")) ?: emptyList(),
            showHomePillLabels = prefs[Keys.SHOW_HOME_PILL_LABELS] ?: true,
            sliderStyle = try {
                SliderStyle.valueOf(prefs[Keys.SLIDER_STYLE] ?: SliderStyle.WAVEFORM_AMPLITUDE.name)
            } catch (_: Exception) {
                SliderStyle.WAVEFORM_AMPLITUDE
            },
            volumeGesturesEnabled = prefs[Keys.VOLUME_GESTURES_ENABLED] ?: true,
            autoBackupEnabled = prefs[Keys.AUTO_BACKUP_ENABLED] ?: false,
            autoBackupFrequency = try {
                AutoBackupFrequency.valueOf(prefs[Keys.AUTO_BACKUP_FREQUENCY] ?: AutoBackupFrequency.WEEKLY.name)
            } catch (_: Exception) {
                AutoBackupFrequency.WEEKLY
            },
            autoBackupIncludePlaylists = prefs[Keys.AUTO_BACKUP_INCLUDE_PLAYLISTS] ?: true,
            autoBackupIncludeSettings = prefs[Keys.AUTO_BACKUP_INCLUDE_SETTINGS] ?: true,
            autoBackupIncludePinned = prefs[Keys.AUTO_BACKUP_INCLUDE_PINNED] ?: true,
            lastAutoBackupTimestamp = prefs[Keys.LAST_AUTO_BACKUP_TIMESTAMP] ?: 0L,
            updateNotificationsEnabled = prefs[Keys.UPDATE_NOTIFICATIONS_ENABLED] ?: true,
            updateCheckFrequency = try {
                UpdateCheckFrequency.valueOf(prefs[Keys.UPDATE_CHECK_FREQUENCY] ?: UpdateCheckFrequency.WEEKLY.name)
            } catch (_: Exception) {
                UpdateCheckFrequency.WEEKLY
            },
            lastUpdateCheckTimestamp = prefs[Keys.LAST_UPDATE_CHECK_TIMESTAMP] ?: 0L,
            highContrastTextEnabled = prefs[Keys.HIGH_CONTRAST_TEXT_ENABLED] ?: false,
            songSortOption = try {
                SongSortOption.valueOf(prefs[Keys.SONG_SORT_OPTION] ?: SongSortOption.TITLE_ASC.name)
            } catch (_: Exception) {
                SongSortOption.TITLE_ASC
            },
            customPrimaryColor = prefs[Keys.CUSTOM_PRIMARY_COLOR],
            customSecondaryColor = prefs[Keys.CUSTOM_SECONDARY_COLOR],
            isLoaded = true
        )
    }

    suspend fun setCustomPrimaryColor(colorLong: Long?) {
        context.dataStore.edit { prefs ->
            if (colorLong != null) {
                prefs[Keys.CUSTOM_PRIMARY_COLOR] = colorLong
            } else {
                prefs.remove(Keys.CUSTOM_PRIMARY_COLOR)
            }
        }
    }

    suspend fun setCustomSecondaryColor(colorLong: Long?) {
        context.dataStore.edit { prefs ->
            if (colorLong != null) {
                prefs[Keys.CUSTOM_SECONDARY_COLOR] = colorLong
            } else {
                prefs.remove(Keys.CUSTOM_SECONDARY_COLOR)
            }
        }
    }
    suspend fun setSongSortOption(option: SongSortOption) = updatePreference(Keys.SONG_SORT_OPTION, option.name)
    suspend fun setHighContrastTextEnabled(enabled: Boolean) = updatePreference(Keys.HIGH_CONTRAST_TEXT_ENABLED, enabled)
    suspend fun setUpdateNotificationsEnabled(enabled: Boolean) = updatePreference(Keys.UPDATE_NOTIFICATIONS_ENABLED, enabled)
    suspend fun setUpdateCheckFrequency(frequency: UpdateCheckFrequency) = updatePreference(Keys.UPDATE_CHECK_FREQUENCY, frequency.name)
    suspend fun setLastUpdateCheckTimestamp(timestamp: Long) = updatePreference(Keys.LAST_UPDATE_CHECK_TIMESTAMP, timestamp)

    suspend fun setAutoBackupEnabled(enabled: Boolean) = updatePreference(Keys.AUTO_BACKUP_ENABLED, enabled)
    suspend fun setAutoBackupFrequency(frequency: AutoBackupFrequency) = updatePreference(Keys.AUTO_BACKUP_FREQUENCY, frequency.name)
    suspend fun setAutoBackupIncludePlaylists(include: Boolean) = updatePreference(Keys.AUTO_BACKUP_INCLUDE_PLAYLISTS, include)
    suspend fun setAutoBackupIncludeSettings(include: Boolean) = updatePreference(Keys.AUTO_BACKUP_INCLUDE_SETTINGS, include)
    suspend fun setAutoBackupIncludePinned(include: Boolean) = updatePreference(Keys.AUTO_BACKUP_INCLUDE_PINNED, include)
    suspend fun setLastAutoBackupTimestamp(timestamp: Long) = updatePreference(Keys.LAST_AUTO_BACKUP_TIMESTAMP, timestamp)

    suspend fun setVolumeGesturesEnabled(enabled: Boolean) = updatePreference(Keys.VOLUME_GESTURES_ENABLED, enabled)

    suspend fun setSliderStyle(style: SliderStyle) = updatePreference(Keys.SLIDER_STYLE, style.name)

    suspend fun setShowHomePillLabels(enabled: Boolean) = updatePreference(Keys.SHOW_HOME_PILL_LABELS, enabled)

    suspend fun setLastSeenVersionCode(code: Int) = updatePreference(Keys.LAST_SEEN_VERSION_CODE, code)

    suspend fun addRecentAlbumThumbnail(uri: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_ALBUM_THUMBNAILS]?.takeIf { it.isNotBlank() }?.split(Regex("[|\\u001F]"))?.toMutableList() ?: mutableListOf()
            current.remove(uri)
            current.add(0, uri)
            if (current.size > 10) current.removeAt(current.size - 1)
            prefs[Keys.RECENT_ALBUM_THUMBNAILS] = current.joinToString("\u001F")
        }
    }

    suspend fun addRecentArtistThumbnail(uri: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_ARTIST_THUMBNAILS]?.takeIf { it.isNotBlank() }?.split(Regex("[|\\u001F]"))?.toMutableList() ?: mutableListOf()
            current.remove(uri)
            current.add(0, uri)
            if (current.size > 10) current.removeAt(current.size - 1)
            prefs[Keys.RECENT_ARTIST_THUMBNAILS] = current.joinToString("\u001F")
        }
    }

    suspend fun setShowAlbumsView(enabled: Boolean) = updatePreference(Keys.SHOW_ALBUMS_VIEW, enabled)
    suspend fun setShowArtistsView(enabled: Boolean) = updatePreference(Keys.SHOW_ARTISTS_VIEW, enabled)
    suspend fun setShowFoldersView(enabled: Boolean) = updatePreference(Keys.SHOW_FOLDERS_VIEW, enabled)
    suspend fun setMiniPlayerSwipeGesturesEnabled(enabled: Boolean) = updatePreference(Keys.MINI_PLAYER_SWIPE_GESTURES_ENABLED, enabled)
    suspend fun setVolumeNormalizationEnabled(enabled: Boolean) = updatePreference(Keys.VOLUME_NORMALIZATION_ENABLED, enabled)
    suspend fun setReplayGainMode(mode: ReplayGainMode) = updatePreference(Keys.REPLAYGAIN_MODE, mode.name)



    suspend fun setHandOrientation(orientation: HandOrientation) = updatePreference(Keys.HAND_ORIENTATION, orientation.name)
    suspend fun setCustomSongThumbnailUri(uri: String?) = updatePreference(Keys.CUSTOM_SONG_THUMBNAIL_URI, uri ?: "")
    suspend fun setCustomAlbumThumbnailUri(uri: String?) = updatePreference(Keys.CUSTOM_ALBUM_THUMBNAIL_URI, uri ?: "")
    suspend fun setCustomArtistThumbnailUri(uri: String?) = updatePreference(Keys.CUSTOM_ARTIST_THUMBNAIL_URI, uri ?: "")

    suspend fun addRecentSearch(query: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]?.takeIf { it.isNotBlank() }?.split(Regex("[|\\u001F]"))?.toMutableList() ?: mutableListOf()
            current.remove(query)
            current.add(0, query)
            if (current.size > 15) current.removeAt(current.size - 1)
            prefs[Keys.RECENT_SEARCHES] = current.joinToString("\u001F")
        }
    }

    suspend fun removeRecentSearch(query: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]?.takeIf { it.isNotBlank() }?.split(Regex("[|\\u001F]"))?.toMutableList() ?: mutableListOf()
            current.remove(query)
            prefs[Keys.RECENT_SEARCHES] = current.joinToString("\u001F")
        }
    }

    suspend fun clearRecentSearches() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.RECENT_SEARCHES)
        }
    }

    suspend fun dismissNotification(title: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.DISMISSED_NOTIFICATION_TITLES] ?: emptySet()
            prefs[Keys.DISMISSED_NOTIFICATION_TITLES] = current + title
        }
    }

    suspend fun dismissAllNotifications(titles: List<String>) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.DISMISSED_NOTIFICATION_TITLES] ?: emptySet()
            prefs[Keys.DISMISSED_NOTIFICATION_TITLES] = current + titles
        }
    }

    suspend fun undismissNotification(title: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.DISMISSED_NOTIFICATION_TITLES] ?: emptySet()
            prefs[Keys.DISMISSED_NOTIFICATION_TITLES] = current - title
        }
    }



    suspend fun togglePinFolder(folderPath: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_FOLDERS] ?: emptySet()
            if (current.contains(folderPath)) {
                prefs[Keys.PINNED_FOLDERS] = current - folderPath
            } else if (current.size < 3) {
                prefs[Keys.PINNED_FOLDERS] = current + folderPath
            }
        }
    }

    suspend fun togglePinArtist(artistName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_ARTISTS] ?: emptySet()
            if (current.contains(artistName)) {
                prefs[Keys.PINNED_ARTISTS] = current - artistName
            } else if (current.size < 3) {
                prefs[Keys.PINNED_ARTISTS] = current + artistName
            }
        }
    }

    suspend fun togglePinAlbum(albumName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_ALBUMS] ?: emptySet()
            if (current.contains(albumName)) {
                prefs[Keys.PINNED_ALBUMS] = current - albumName
            } else if (current.size < 3) {
                prefs[Keys.PINNED_ALBUMS] = current + albumName
            }
        }
    }

    suspend fun setPinnedFolders(folders: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PINNED_FOLDERS] = folders
        }
    }

    suspend fun setPinnedArtists(artists: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PINNED_ARTISTS] = artists
        }
    }

    suspend fun setPinnedAlbums(albums: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PINNED_ALBUMS] = albums
        }
    }

    private suspend fun <T> updatePreference(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { prefs ->
            prefs[key] = value
        }
    }

    suspend fun setMaterialDesignEnabled(enabled: Boolean) = updatePreference(Keys.MATERIAL_DESIGN_ENABLED, enabled)
    suspend fun setMaterialYouEnabled(enabled: Boolean) = updatePreference(Keys.MATERIAL_YOU_ENABLED, enabled)
    suspend fun setVibrationEnabled(enabled: Boolean) = updatePreference(Keys.VIBRATION_ENABLED, enabled)
    suspend fun setHighRefreshRate120HzEnabled(enabled: Boolean) = updatePreference(Keys.HIGH_REFRESH_RATE_120HZ_ENABLED, enabled)
    suspend fun setPreventResumeIfAudioPlaying(enabled: Boolean) = updatePreference(Keys.PREVENT_RESUME_IF_AUDIO_PLAYING, enabled)
    suspend fun setCreatePlaylistsFromM3u(enabled: Boolean) = updatePreference(Keys.CREATE_PLAYLISTS_FROM_M3U, enabled)
    suspend fun setHasScanned(hasScanned: Boolean) = updatePreference(Keys.HAS_SCANNED, hasScanned)
    suspend fun setIsSetupCompleted(completed: Boolean) = updatePreference(Keys.IS_SETUP_COMPLETED, completed)
    suspend fun setFilterShortTracks(enabled: Boolean) = updatePreference(Keys.FILTER_SHORT_TRACKS, enabled)
    suspend fun setTheme(theme: AppTheme) = updatePreference(Keys.THEME, theme.name)
    suspend fun setMatchAlbumColors(enabled: Boolean) = updatePreference(Keys.MATCH_ALBUM_COLORS, enabled)
    suspend fun setGaplessPlayback(enabled: Boolean) = updatePreference(Keys.GAPLESS_PLAYBACK, enabled)
    suspend fun setGaplessSeconds(seconds: Int) = updatePreference(Keys.GAPLESS_SECONDS, seconds)
    suspend fun setCrossfadeSeconds(seconds: Int) = updatePreference(Keys.CROSSFADE_SECONDS, seconds)
    suspend fun setHighResOutput(enabled: Boolean) = updatePreference(Keys.HIGH_RES_OUTPUT, enabled)
    suspend fun setShowFormatBadges(enabled: Boolean) = updatePreference(Keys.SHOW_FORMAT_BADGES, enabled)
    suspend fun setExcludeHiddenFolders(enabled: Boolean) = updatePreference(Keys.EXCLUDE_HIDDEN_FOLDERS, enabled)
    suspend fun setSongClickBehavior(behavior: SongClickBehavior) = updatePreference(Keys.SONG_CLICK_BEHAVIOR, behavior.name)
    suspend fun setDefaultThumbnailIndex(index: Int) = updatePreference(Keys.DEFAULT_THUMBNAIL_INDEX, index)
    suspend fun setDefaultSongThumbnailIndex(index: Int) = updatePreference(Keys.DEFAULT_SONG_THUMBNAIL_INDEX, index)
    suspend fun setDefaultAlbumThumbnailIndex(index: Int) = updatePreference(Keys.DEFAULT_ALBUM_THUMBNAIL_INDEX, index)
    suspend fun setDefaultArtistThumbnailIndex(index: Int) = updatePreference(Keys.DEFAULT_ARTIST_THUMBNAIL_INDEX, index)
    suspend fun addIncludedFolder(path: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.INCLUDED_FOLDER_PATHS] ?: emptySet()
            prefs[Keys.INCLUDED_FOLDER_PATHS] = current + path
        }
    }
    suspend fun removeIncludedFolder(path: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.INCLUDED_FOLDER_PATHS] ?: emptySet()
            prefs[Keys.INCLUDED_FOLDER_PATHS] = current - path
        }
    }
    suspend fun addSkippedFolder(path: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SKIPPED_FOLDER_PATHS] ?: emptySet()
            prefs[Keys.SKIPPED_FOLDER_PATHS] = current + path
        }
    }
    suspend fun removeSkippedFolder(path: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SKIPPED_FOLDER_PATHS] ?: emptySet()
            prefs[Keys.SKIPPED_FOLDER_PATHS] = current - path
        }
    }

    suspend fun setIncludedFolders(folders: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.INCLUDED_FOLDER_PATHS] = folders
        }
    }

    suspend fun setSkippedFolders(folders: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SKIPPED_FOLDER_PATHS] = folders
        }
    }
    suspend fun setResumePlaybackOnStart(enabled: Boolean) = updatePreference(Keys.RESUME_PLAYBACK_ON_START, enabled)
    suspend fun setPauseOnAudioDisconnect(enabled: Boolean) = updatePreference(Keys.PAUSE_ON_AUDIO_DISCONNECT, enabled)
    suspend fun setPauseOnZeroVolume(enabled: Boolean) = updatePreference(Keys.PAUSE_ON_ZERO_VOLUME, enabled)
    suspend fun setLibraryViewType(type: String) = updatePreference(Keys.LIBRARY_VIEW_TYPE, type)
    suspend fun setPlaylistViewType(type: String) = updatePreference(Keys.PLAYLIST_VIEW_TYPE, type)
    suspend fun setGlassmorphicLevel(level: Int) = updatePreference(Keys.GLASSMORPHIC_LEVEL, level.coerceIn(0, 5))
    suspend fun setIgnoreTracksSmallerThan1Mb(enabled: Boolean) = updatePreference(Keys.IGNORE_TRACKS_SMALLER_THAN_1MB, enabled)
    suspend fun setDefaultSleepTimerMinutes(minutes: Int) = updatePreference(Keys.DEFAULT_SLEEP_TIMER_MINUTES, minutes)
    suspend fun setStartDefaultTimerOnPlayback(enabled: Boolean) = updatePreference(Keys.START_DEFAULT_TIMER_ON_PLAYBACK, enabled)

    suspend fun setCustomThemeColor(colorLong: Long?) {
        context.dataStore.edit { prefs ->
            if (colorLong != null) {
                prefs[Keys.CUSTOM_THEME_COLOR] = colorLong
            } else {
                prefs.remove(Keys.CUSTOM_THEME_COLOR)
            }
        }
    }



    suspend fun saveLastPlayedState(songId: Long, positionMs: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_PLAYED_SONG_ID] = songId
            prefs[Keys.LAST_PLAYED_POSITION_MS] = positionMs
        }
    }

    suspend fun recordListeningTime(ms: Long, notificationRepository: NotificationRepository) {
        context.dataStore.edit { prefs ->
            val currentMs = prefs[Keys.TOTAL_LISTENING_MS] ?: 0L
            val newMs = currentMs + ms
            prefs[Keys.TOTAL_LISTENING_MS] = newMs

            val totalHours = (newMs / (1000 * 60 * 60)).toInt()
            val nextFunFactTarget = prefs[Keys.NEXT_FUN_FACT_HOUR] ?: 1

            if (totalHours >= nextFunFactTarget) {
                // Double target exponentially: 1, 2, 4, 8, 16, 32, 64...
                prefs[Keys.NEXT_FUN_FACT_HOUR] = if (nextFunFactTarget == 0) 1 else nextFunFactTarget * 2
                val fact = NotificationRepository.AUDIOPHILE_FUN_FACTS.random()
                notificationRepository.addNotification(
                    title = fact.first,
                    message = fact.second,
                    category = NotificationCategory.FUN_FACTS
                )
            }
        }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { prefs ->
            val listeningMs = prefs[Keys.TOTAL_LISTENING_MS] ?: 0L
            val nextFunFactHour = prefs[Keys.NEXT_FUN_FACT_HOUR] ?: 1
            val scanned = prefs[Keys.HAS_SCANNED] ?: false
            val setupCompleted = prefs[Keys.IS_SETUP_COMPLETED] ?: true
            val lastSongId = prefs[Keys.LAST_PLAYED_SONG_ID] ?: -1L
            val lastPos = prefs[Keys.LAST_PLAYED_POSITION_MS] ?: 0L

            prefs.clear()

            prefs[Keys.TOTAL_LISTENING_MS] = listeningMs
            prefs[Keys.NEXT_FUN_FACT_HOUR] = nextFunFactHour
            prefs[Keys.HAS_SCANNED] = scanned
            prefs[Keys.IS_SETUP_COMPLETED] = setupCompleted
            prefs[Keys.LAST_PLAYED_SONG_ID] = lastSongId
            prefs[Keys.LAST_PLAYED_POSITION_MS] = lastPos
        }
    }
}
