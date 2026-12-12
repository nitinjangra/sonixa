package com.pixelpushers.sonixa.ui.settings

import com.pixelpushers.sonixa.ui.components.formatFolderNameAndPath
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.util.ReplayGainMode
import com.pixelpushers.sonixa.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import android.os.Environment
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.activity.compose.BackHandler
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.pixelpushers.sonixa.ui.components.DefaultSongPlaceholder
import com.pixelpushers.sonixa.ui.components.DefaultSongThumbnailStyle
import com.pixelpushers.sonixa.ui.components.DefaultAlbumArtPlaceholder
import com.pixelpushers.sonixa.ui.components.DefaultArtistPlaceholder
import com.pixelpushers.sonixa.ui.components.DefaultArtistThumbnailStyle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import com.pixelpushers.sonixa.ui.components.materialPressScale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelpushers.sonixa.data.preferences.AppTheme
import com.pixelpushers.sonixa.data.preferences.HandOrientation
import com.pixelpushers.sonixa.data.preferences.SongClickBehavior
import com.pixelpushers.sonixa.data.preferences.UserSettings
import com.pixelpushers.sonixa.ui.components.DefaultAlbumArtPlaceholder
import androidx.compose.ui.text.style.TextOverflow
import com.pixelpushers.sonixa.ui.components.DefaultThumbnailStyle

@Composable
fun SettingsScreen(
    settings: UserSettings,
    initialShowMusicScanPage: Boolean = false,
    onSetTheme: (AppTheme) -> Unit,
    onSetMatchAlbumColors: (Boolean) -> Unit,
    onSetGaplessPlayback: (Boolean) -> Unit,
    onSetGaplessSeconds: (Int) -> Unit = {},
    onSetHighResOutput: (Boolean) -> Unit,
    onSetShowFormatBadges: (Boolean) -> Unit,
    onSetExcludeHiddenFolders: (Boolean) -> Unit,
    onSetSongClickBehavior: (SongClickBehavior) -> Unit,
    onSetDefaultThumbnailIndex: (Int) -> Unit,
    onSetResumePlaybackOnStart: (Boolean) -> Unit,
    onSetPauseOnAudioDisconnect: (Boolean) -> Unit,
    onGenerateRandomTheme: () -> Unit,
    onAddSkippedFolder: (String) -> Unit,
    onRemoveSkippedFolder: (String) -> Unit,
    onRemoveIncludedFolder: (String) -> Unit = {},
    onOpenEqualizer: () -> Unit,
    onRescanMusic: () -> Unit,
    onSetFilterShortTracks: (Boolean) -> Unit,
    onSetVibrationEnabled: (Boolean) -> Unit,
    onSetPauseOnZeroVolume: (Boolean) -> Unit = {},
    onChooseScanFolder: () -> Unit,
    onChooseSkippedFolder: () -> Unit = {},
    onSetMaterialDesignEnabled: (Boolean) -> Unit,
    onSetMaterialYouEnabled: (Boolean) -> Unit,
    onExportBackup: () -> Unit = {},
    onRestoreBackup: () -> Unit = {},
    onRestoreAutoBackup: () -> Unit = {},
    onSetAutoBackupEnabled: (Boolean) -> Unit = {},
    onSetAutoBackupFrequency: (com.pixelpushers.sonixa.data.preferences.AutoBackupFrequency) -> Unit = {},
    onSetAutoBackupIncludePlaylists: (Boolean) -> Unit = {},
    onSetAutoBackupIncludeSettings: (Boolean) -> Unit = {},
    onSetAutoBackupIncludePinned: (Boolean) -> Unit = {},
    onSetUpdateNotificationsEnabled: (Boolean) -> Unit = {},
    onSetUpdateCheckFrequency: (com.pixelpushers.sonixa.data.preferences.UpdateCheckFrequency) -> Unit = {},
    onSetHapticIntensity: (com.pixelpushers.sonixa.data.preferences.HapticIntensity) -> Unit = {},
    onSetHandOrientation: (HandOrientation) -> Unit = {},
    onSetGlassmorphicLevel: (Int) -> Unit = {},
    onSetIgnoreTracksSmallerThan1Mb: (Boolean) -> Unit = {},
    onSetDefaultSleepTimerMinutes: (Int) -> Unit = {},
    onSetStartDefaultTimerOnPlayback: (Boolean) -> Unit = {},
    onSetCustomSongThumbnailUri: (String?) -> Unit = {},
    onSetCustomAlbumThumbnailUri: (String?) -> Unit = {},
    onSetCustomArtistThumbnailUri: (String?) -> Unit = {},
    onSetHighRefreshRate120HzEnabled: (Boolean) -> Unit = {},
    onSetPreventResumeIfAudioPlaying: (Boolean) -> Unit = {},
    onSetCreatePlaylistsFromM3u: (Boolean) -> Unit = {},
    onSetShowAlbumsView: (Boolean) -> Unit = {},
    onSetShowArtistsView: (Boolean) -> Unit = {},
    onSetShowFoldersView: (Boolean) -> Unit = {},
    onSetShowHomePillLabels: (Boolean) -> Unit = {},
    onSetSliderStyle: (com.pixelpushers.sonixa.data.preferences.SliderStyle) -> Unit = {},
    onSetMiniPlayerSwipeGesturesEnabled: (Boolean) -> Unit = {},
    onSetVolumeGesturesEnabled: (Boolean) -> Unit = {},
    onSetVolumeNormalizationEnabled: (Boolean) -> Unit = {},
    onSetReplayGainMode: (ReplayGainMode) -> Unit = {},
    onAddRecentAlbumThumbnail: (String) -> Unit = {},
    onAddRecentArtistThumbnail: (String) -> Unit = {},
    onSetDefaultArtistThumbnailIndex: (Int) -> Unit = {},
    onSetDefaultSongThumbnailIndex: (Int) -> Unit = {},
    songs: List<SongEntity> = emptyList(),
    onDeleteSongs: (List<Long>) -> Unit = {},
    isMiniPlayerVisible: Boolean = false,
    modifier: Modifier = Modifier
) {
    var showThemeSheet by rememberSaveable { mutableStateOf(false) }
    var showSongClickSheet by rememberSaveable { mutableStateOf(false) }
    var showSkippedFoldersSheet by rememberSaveable { mutableStateOf(false) }
    var showThumbnailSheet by rememberSaveable { mutableStateOf(false) }
    var showSliderStyleSheet by rememberSaveable { mutableStateOf(false) }
    var showGlassmorphicSheet by rememberSaveable { mutableStateOf(false) }
    var showMusicScanPage by rememberSaveable { mutableStateOf(initialShowMusicScanPage) }
    var showLibraryViewSettingsPage by rememberSaveable { mutableStateOf(false) }
    var showThumbnailSettingsPage by rememberSaveable { mutableStateOf(false) }
    var showDefaultSleepTimerSheet by rememberSaveable { mutableStateOf(false) }
    var showGaplessSecondsSheet by rememberSaveable { mutableStateOf(false) }
    var showDiagnosticsDialog by rememberSaveable { mutableStateOf(false) }
    var showLogDiagnosticsDialog by rememberSaveable { mutableStateOf(false) }
    var showDuplicateFilesDialog by rememberSaveable { mutableStateOf(false) }
    var showVersionHistorySheet by rememberSaveable { mutableStateOf(false) }
    var showUpdateCheckDialog by rememberSaveable { mutableStateOf(false) }
    var showUpdateFrequencySheet by rememberSaveable { mutableStateOf(false) }
    var showAutoBackupFrequencySheet by rememberSaveable { mutableStateOf(false) }
    var showAutoBackupContentsSheet by rememberSaveable { mutableStateOf(false) }
    var showHandOrientationSheet by rememberSaveable { mutableStateOf(false) }
    var showHapticIntensitySheet by rememberSaveable { mutableStateOf(false) }
    var showAdvancedAudioAccordion by rememberSaveable { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (showThumbnailSettingsPage) {
            ThumbnailSettingsPage(
                settings = settings,
                onSetCustomSongThumbnailUri = onSetCustomSongThumbnailUri,
                onSetCustomAlbumThumbnailUri = onSetCustomAlbumThumbnailUri,
                onSetCustomArtistThumbnailUri = onSetCustomArtistThumbnailUri,
                onSetDefaultThumbnailIndex = onSetDefaultThumbnailIndex,
                onSetDefaultArtistThumbnailIndex = onSetDefaultArtistThumbnailIndex,
                onSetDefaultSongThumbnailIndex = onSetDefaultSongThumbnailIndex,
                onAddRecentAlbumThumbnail = onAddRecentAlbumThumbnail,
                onAddRecentArtistThumbnail = onAddRecentArtistThumbnail,
                onBack = { showThumbnailSettingsPage = false }
            )
            return@Box
        }
        if (showLibraryViewSettingsPage) {
            MusicLibraryViewSettingsPage(
                settings = settings,
                onSetShowAlbumsView = onSetShowAlbumsView,
                onSetShowArtistsView = onSetShowArtistsView,
                onSetShowFoldersView = onSetShowFoldersView,
                onSetShowHomePillLabels = onSetShowHomePillLabels,
                onBack = { showLibraryViewSettingsPage = false }
            )
            return@Box
        }
        if (showMusicScanPage) {
            MusicScanSettingsPage(
                settings = settings,
                isMiniPlayerVisible = isMiniPlayerVisible,
                onSetFilterShortTracks = onSetFilterShortTracks,
                onSetExcludeHiddenFolders = onSetExcludeHiddenFolders,
                onSetIgnoreTracksSmallerThan1Mb = onSetIgnoreTracksSmallerThan1Mb,
                onChooseScanFolder = onChooseScanFolder,
                onRemoveIncludedFolder = onRemoveIncludedFolder,
                onChooseSkippedFolder = onChooseSkippedFolder,
                onRemoveSkippedFolder = onRemoveSkippedFolder,
                onOpenDiagnostics = { showDiagnosticsDialog = true },
                onOpenLogDiagnostics = { showLogDiagnosticsDialog = true },
                onScanNow = {
                    onRescanMusic()
                    showMusicScanPage = false
                },
                onBack = { showMusicScanPage = false }
            )
            if (showDiagnosticsDialog) {
                MusicLibraryDiagnosticsDialog(
                    songs = songs,
                    onDismiss = { showDiagnosticsDialog = false }
                )
            }
            if (showLogDiagnosticsDialog) {
                LogDiagnosticsDialog(
                    onDismiss = { showLogDiagnosticsDialog = false }
                )
            }
            return@Box
        }

        if (showLogDiagnosticsDialog) {
            LogDiagnosticsDialog(
                onDismiss = { showLogDiagnosticsDialog = false }
            )
        }

        if (showDuplicateFilesDialog) {
            DuplicateFilesDialog(
                songs = songs,
                materialDesignEnabled = settings.materialDesignEnabled,
                onDeleteSongs = onDeleteSongs,
                onDismiss = { showDuplicateFilesDialog = false }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Settings",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search settings...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            val context = androidx.compose.ui.platform.LocalContext.current
            val supports120Hz = remember(context) { is120HzDisplaySupported(context) }

            val query = searchQuery.trim().lowercase()
            val matches: (String, String) -> Boolean = { title, sub ->
                query.isEmpty() || title.lowercase().contains(query) || sub.lowercase().contains(query)
            }

            val themeSub = when (settings.theme) {
                AppTheme.SYSTEM -> "System Default"
                AppTheme.LIGHT -> "Light Theme"
                AppTheme.DARK -> "Dark Theme"
                AppTheme.BLACK -> "OLED Pure Black"
                AppTheme.DAY_NIGHT_AUTO -> "Day & Night Auto (Light Day / Dark Night)"
            }
            val songClickSub = if (settings.songClickBehavior == SongClickBehavior.OPEN_NOW_PLAYING) "Open Now Playing" else "Play in background"
            val glassLevelSub = when (settings.glassmorphicLevel) {
                0 -> "Off (Solid Surfaces)"
                1 -> "Level 1 (Subtle)"
                2 -> "Level 2 (Light)"
                3 -> "Level 3 (Balanced)"
                4 -> "Level 4 (Heavy)"
                else -> "Level 5 (Ultra-Dense)"
            }
            val sleepTimerSub = when (settings.defaultSleepTimerMinutes) {
                0 -> "Off"
                -1 -> "End of Track"
                else -> "${settings.defaultSleepTimerMinutes} minutes"
            }

            val showTheme = matches("Theme", themeSub)
            val showRandomTheme = matches("Generate random vector theme", "Create and save a unique random accent color")
            val showThumbnailSection = matches("Thumbnail section", "Select custom song, album, and artist thumbnails")
            val sliderStyleSub = "${settings.sliderStyle.title} - ${settings.sliderStyle.subtitle}"
            val showSliderStyle = matches("Progress scrubber & slider style", sliderStyleSub)
            val showMatchAlbum = matches("Match album artwork colors", "Adapt accent color to current playing track")
            val showMaterialDesign = matches("Material Design system", "Enable Material 3 components across the app")
            val showMaterialYou = matches("Material You dynamic color", "Use wallpaper-based dynamic theming")
            val showGlassmorphic = matches("Glassmorphic effect level", glassLevelSub)
            val show120Hz = supports120Hz && matches("120Hz High Refresh Rate Mode", "Force ultra-smooth 120Hz display refresh rate (Default: Off)")
            val showHomePillLabelsSetting = matches("Show home pill text labels", "Display text labels alongside icons on Music Library section pills")
            val handOrientationSub = if (settings.handOrientation == HandOrientation.LEFT) "Left-Handed (Ambidextrous)" else "Right-Handed (Default)"
            val showHandOrientation = matches("Hand orientation", handOrientationSub)

            val showAppearanceSection = showTheme || showRandomTheme || showThumbnailSection || showSliderStyle || showHandOrientation || showMatchAlbum || showMaterialDesign || showMaterialYou || showGlassmorphic || show120Hz || showHomePillLabelsSetting

            val showEqualizer = matches("Equalizer", "Adjust frequency bands and bass boost")
            val showSongClick = matches("On song click behavior", songClickSub)
            val showResumePlayback = matches("Enhanced resume playback on app opening", "Automatically resume last played song on startup with a smooth 10-second gradual volume fade-in")
            val showPreventResume = matches("Prevent auto-resume if other audio is playing", "Do not resume music if another app is playing audio")
            val showPauseDisconnect = matches("Pause on headset/Bluetooth disconnect", "Pause playback when headphones or Bluetooth disconnect")
            val showPauseZeroVol = matches("Pause when media volume is zero", "Automatically pause playback when device volume is muted")
            val showGapless = matches("Gapless playback", "Seamless transition between tracks")
            val showHaptic = matches("Haptic feedback on playback controls", "Vibrate on play, pause, previous, and next taps")
            val showSleepTimer = matches("Default sleep timer duration", sleepTimerSub)
            val showStartTimer = matches("Start default timer on playback", "Automatically start default sleep timer when music starts playing")
            val showMiniSwipe = matches("Mini player swipe gestures", "Swipe left or right on the mini player to skip tracks")
            val showVolumeGestures = matches("Vertical volume gestures", "Swipe vertically on Now Playing screen to adjust media volume")

            val showPlaybackSection = showEqualizer || showSongClick || showResumePlayback || showPreventResume || showPauseDisconnect || showPauseZeroVol || showGapless || showHaptic || showSleepTimer || showStartTimer || showMiniSwipe || showVolumeGestures

            val showHighRes = matches("High-res output", "Enable 24-bit / 96 kHz direct output when available")
            val showFormatBadges = matches("Show format badges", "Display FLAC badge on lossless tracks")
            val showVolNorm = matches("Volume normalization", "Normalize playback volume across tracks to prevent sudden volume spikes")
            val showReplayGain = matches("ReplayGain Mode", "Current: ${settings.replayGainMode.name} (Tap to toggle Track / Album)")

            val showAudioSection = showHighRes || showFormatBadges || showVolNorm || showReplayGain

            val showMusicScan = matches("Music scan", "Configure scan folders, filters, and scan library")
            val showM3uPlaylists = matches("Create playlists from M3U files", "Automatically import .m3u and .m3u8 playlist files during music scan")
            val showDuplicateScanner = matches("Duplicate files scanner", "Find and clean up duplicate tracks in your music library")
            val showLibraryViews = matches("Music library view settings", "Configure visibility for Albums, Artists, and Folders tabs")

            val showLibrarySection = showMusicScan || showM3uPlaylists || showDuplicateScanner || showLibraryViews

            val showCache = matches("Clear App Cache", "Images, thumbnails, and temporary files")

            val showStorageSection = showCache

            val showExport = matches("Export Backup", "Save playlists, settings, and pinned items to a JSON file")
            val showImport = matches("Import / Restore Backup", "Restore playlists, settings, and pinned items from a backup file")
            val showAutoBackup = matches("Automatic scheduled backup", "Automatically create background JSON backups")

            val showBackupSection = showExport || showImport || showAutoBackup

            val showSonixaAbout = matches("Sonixa", "Hi-Res Music Player v2.7.0")
            val showCheckUpdates = matches("Check for updates", "Connect to internet & check GitHub for latest release")
            val showUpdateNotifications = matches("Update notifications", "Receive notifications when new app releases are found")
            val showUpdateFrequency = matches("Update check frequency", "Frequency: ${settings.updateCheckFrequency.title}")
            val showVersionHistory = matches("Version History & Release Notes", "View changelogs and release notes for all versions")
            val showPrivacy = matches("Privacy in mind, no ads, no bloatware", "100% offline & private — Just pure audio experience")
            val showMadeWithLove = matches("Made with ❤️ in Bharat for Audiophiles", "Crafted for high-resolution offline music enjoyment")

            val showAboutSection = showSonixaAbout || showCheckUpdates || showUpdateNotifications || showUpdateFrequency || showVersionHistory || showPrivacy || showMadeWithLove

            val showFeedback = matches("Send Feedback", "Share your thoughts, suggestions, or report bugs")
            val showStarRepo = matches("Star the repo", "Show your support by starring Sonixa on GitHub")
            val showCoffee = matches("Buy Me a Coffee ☕", "Support development and fuel future updates")
            val showSupportSection = showStarRepo || showCoffee || showFeedback

            LazyColumn(
                contentPadding = PaddingValues(bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (query.isNotEmpty() && !(showAppearanceSection || showPlaybackSection || showAudioSection || showLibrarySection || showStorageSection || showBackupSection || showAboutSection || showSupportSection)) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp)
                        ) {
                            Text(
                                text = "No settings found matching \"$searchQuery\"",
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (query.isEmpty()) {
                    item {
                        var cacheSizeFormatted by remember { mutableStateOf("0 MB") }
                        LaunchedEffect(Unit) {
                            withContext(Dispatchers.IO) {
                                val size = com.pixelpushers.sonixa.util.CacheManager.getCacheSize(context)
                                cacheSizeFormatted = com.pixelpushers.sonixa.util.CacheManager.formatSize(size)
                            }
                        }
                        SettingsHeroCard(
                            songsCount = songs.size,
                            settings = settings,
                            cacheSizeStr = cacheSizeFormatted,
                            materialDesignEnabled = settings.materialDesignEnabled
                        )
                    }
                }

                // Appearance Section
                if (showAppearanceSection) {
                    item {
                        SettingsSectionHeader("APPEARANCE & THEME")
                    }
                    item {
                        SettingsCard(materialDesignEnabled = settings.materialDesignEnabled) {
                            if (showTheme) {
                                SettingsRowClickable(
                                    title = "Theme",
                                    subtitle = themeSub,
                                    trailingContent = {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                                        )
                                    },
                                    onClick = { showThemeSheet = true }
                                )
                            }
                            if (showRandomTheme) {
                                SettingsRowClickable(
                                    title = "Generate random vector theme",
                                    subtitle = "Create and save a unique random accent color",
                                    onClick = onGenerateRandomTheme
                                )
                            }
                            if (showThumbnailSection) {
                                SettingsRowClickable(
                                    title = "Thumbnail section",
                                    subtitle = "Select custom song, album, and artist thumbnails",
                                    onClick = { showThumbnailSettingsPage = true }
                                )
                            }
                            if (showSliderStyle) {
                                SettingsRowClickable(
                                    title = "Progress scrubber & slider style",
                                    subtitle = sliderStyleSub,
                                    trailingContent = {
                                        SliderStylePreviewCanvas(
                                            style = settings.sliderStyle,
                                            progress = 0.65f,
                                            modifier = Modifier
                                                .width(80.dp)
                                                .height(24.dp)
                                        )
                                    },
                                    onClick = { showSliderStyleSheet = true }
                                )
                            }
                            if (showHandOrientation) {
                                SettingsRowClickable(
                                    title = "Hand orientation",
                                    subtitle = handOrientationSub,
                                    onClick = { showHandOrientationSheet = true }
                                )
                            }
                            if (showMatchAlbum) {
                                SettingsRowSwitch(
                                    title = "Match album artwork colors",
                                    subtitle = "Adapt accent color to current playing track",
                                    checked = settings.matchAlbumColors,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetMatchAlbumColors
                                )
                            }
                            if (showMaterialDesign) {
                                SettingsRowSwitch(
                                    title = "Material Design system",
                                    subtitle = "Enable Material 3 components across the app",
                                    checked = settings.materialDesignEnabled,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetMaterialDesignEnabled
                                )
                            }
                            if (showMaterialYou) {
                                SettingsRowSwitch(
                                    title = "Material You dynamic color",
                                    subtitle = "Use wallpaper-based dynamic theming",
                                    checked = settings.materialYouEnabled && settings.materialDesignEnabled,
                                    enabled = settings.materialDesignEnabled,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = {
                                        if (settings.materialDesignEnabled) {
                                            onSetMaterialYouEnabled(it)
                                        }
                                    }
                                )
                            }
                            if (showGlassmorphic) {
                                SettingsRowClickable(
                                    title = "Glassmorphic effect level",
                                    subtitle = glassLevelSub,
                                    onClick = { showGlassmorphicSheet = true }
                                )
                            }

                            if (show120Hz) {
                                SettingsRowSwitch(
                                    title = "120Hz High Refresh Rate Mode",
                                    subtitle = "Force ultra-smooth 120Hz display refresh rate (Default: Off)",
                                    checked = settings.highRefreshRate120HzEnabled,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetHighRefreshRate120HzEnabled
                                )
                            }

                            if (showHomePillLabelsSetting) {
                                SettingsRowSwitch(
                                    title = "Show home pill text labels",
                                    subtitle = "Display text labels alongside icons on Music Library section pills",
                                    checked = settings.showHomePillLabels,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetShowHomePillLabels
                                )
                            }

                            ResetSectionButton(title = "Appearance") {
                                onSetTheme(AppTheme.SYSTEM)
                                onSetMatchAlbumColors(true)
                                onSetMaterialDesignEnabled(true)
                                onSetMaterialYouEnabled(true)
                                onSetGlassmorphicLevel(3)
                                onSetShowHomePillLabels(true)
                                onSetHandOrientation(HandOrientation.RIGHT)
                            }
                        }
                    }
                }

                // Playback Section
                if (showPlaybackSection) {
                    item {
                        SettingsSectionHeader("PLAYBACK & CONTROLS")
                    }
                    item {
                        SettingsCard(materialDesignEnabled = settings.materialDesignEnabled) {
                            if (showEqualizer) {
                                SettingsRowClickable(
                                    title = "Equalizer",
                                    subtitle = "Adjust frequency bands and bass boost",
                                    onClick = onOpenEqualizer
                                )
                            }
                            if (showSongClick) {
                                SettingsRowClickable(
                                    title = "On song click behavior",
                                    subtitle = songClickSub,
                                    onClick = { showSongClickSheet = true }
                                )
                            }
                            if (showResumePlayback) {
                                SettingsRowSwitch(
                                    title = "Enhanced resume playback on app opening",
                                    subtitle = "Automatically resume last played song on startup with a smooth 10-second gradual volume fade-in",
                                    checked = settings.resumePlaybackOnStart,
                                    onCheckedChange = onSetResumePlaybackOnStart
                                )
                            }
                            if (showPreventResume) {
                                SettingsRowSwitch(
                                    title = "Prevent auto-resume if other audio is playing",
                                    subtitle = "Do not resume music if another app is playing audio",
                                    checked = settings.preventResumeIfAudioPlaying && settings.resumePlaybackOnStart,
                                    enabled = settings.resumePlaybackOnStart,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetPreventResumeIfAudioPlaying
                                )
                            }
                            if (showPauseDisconnect) {
                                SettingsRowSwitch(
                                    title = "Pause on headset/Bluetooth disconnect",
                                    subtitle = "Pause playback when headphones or Bluetooth disconnect",
                                    checked = settings.pauseOnAudioDisconnect,
                                    onCheckedChange = onSetPauseOnAudioDisconnect
                                )
                            }
                            if (showPauseZeroVol) {
                                SettingsRowSwitch(
                                    title = "Pause when media volume is zero",
                                    subtitle = "Automatically pause playback when device volume is muted",
                                    checked = settings.pauseOnZeroVolume,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetPauseOnZeroVolume
                                )
                            }
                            if (showGapless) {
                                SettingsRowSwitch(
                                    title = "Gapless playback",
                                    subtitle = "Seamless transition between tracks",
                                    checked = settings.gaplessPlayback,
                                    onCheckedChange = onSetGaplessPlayback
                                )
                                SettingsRowClickable(
                                    title = "Gapless transition duration",
                                    subtitle = "${settings.gaplessSeconds} seconds transition overlap",
                                    enabled = settings.gaplessPlayback,
                                    onClick = { showGaplessSecondsSheet = true }
                                )
                            }
                            if (showHaptic) {
                                SettingsRowSwitch(
                                    title = "Haptic feedback on playback controls",
                                    subtitle = "Vibrate on play, pause, previous, and next taps",
                                    checked = settings.vibrationEnabled,
                                    onCheckedChange = onSetVibrationEnabled
                                )
                                if (settings.vibrationEnabled) {
                                    SettingsRowClickable(
                                        title = "Haptic intensity",
                                        subtitle = settings.hapticIntensity.title,
                                        enabled = settings.vibrationEnabled,
                                        onClick = { showHapticIntensitySheet = true }
                                    )
                                }
                            }
                            if (showSleepTimer) {
                                SettingsRowClickable(
                                    title = "Default sleep timer duration",
                                    subtitle = sleepTimerSub,
                                    onClick = { showDefaultSleepTimerSheet = true }
                                )
                            }
                            if (showStartTimer) {
                                SettingsRowSwitch(
                                    title = "Start default timer on playback",
                                    subtitle = "Automatically start default sleep timer when music starts playing",
                                    checked = settings.startDefaultTimerOnPlayback && settings.defaultSleepTimerMinutes != 0,
                                    enabled = settings.defaultSleepTimerMinutes != 0,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetStartDefaultTimerOnPlayback
                                )
                            }
                            if (showMiniSwipe) {
                                SettingsRowSwitch(
                                    title = "Mini player swipe gestures",
                                    subtitle = "Swipe left or right on the mini player to skip tracks",
                                    checked = settings.miniPlayerSwipeGesturesEnabled,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetMiniPlayerSwipeGesturesEnabled
                                )
                            }
                            if (showVolumeGestures) {
                                SettingsRowSwitch(
                                    title = "Vertical volume gestures",
                                    subtitle = "Swipe vertically on Now Playing screen to adjust media volume",
                                    checked = settings.volumeGesturesEnabled,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetVolumeGesturesEnabled
                                )
                            }
                        }
                    }
                }

                // Audio Section
                if (showAudioSection) {
                    item {
                        SettingsSectionHeader("AUDIO & ENGINE")
                    }
                    item {
                        SettingsCard(materialDesignEnabled = settings.materialDesignEnabled) {
                            if (showHighRes) {
                                SettingsRowSwitch(
                                    title = "High-res output",
                                    subtitle = "Enable 24-bit / 96 kHz direct output when available",
                                    checked = settings.highResOutput,
                                    onCheckedChange = onSetHighResOutput
                                )
                            }
                            if (showFormatBadges) {
                                SettingsRowSwitch(
                                    title = "Show format badges",
                                    subtitle = "Display FLAC badge on lossless tracks",
                                    checked = settings.showFormatBadges,
                                    onCheckedChange = onSetShowFormatBadges
                                )
                            }
                            if (showVolNorm || showReplayGain) {
                                Spacer(modifier = Modifier.height(4.dp))
                                SettingsExpandableAccordion(
                                    title = "Advanced ReplayGain & DSP Tuning",
                                    subtitle = "Configure loudness normalization mode and advanced curves",
                                    expanded = showAdvancedAudioAccordion,
                                    onToggle = { showAdvancedAudioAccordion = !showAdvancedAudioAccordion }
                                ) {
                                    if (showVolNorm) {
                                        SettingsRowSwitch(
                                            title = "Volume normalization",
                                            subtitle = "Normalize playback volume across tracks to prevent sudden volume spikes",
                                            checked = settings.volumeNormalizationEnabled,
                                            vibrationEnabled = settings.vibrationEnabled,
                                            onCheckedChange = onSetVolumeNormalizationEnabled
                                        )
                                    }
                                    if (showReplayGain) {
                                        val isNormEnabled = settings.volumeNormalizationEnabled
                                        SettingsRowClickable(
                                            title = "ReplayGain Mode",
                                            subtitle = if (isNormEnabled) "Current: ${settings.replayGainMode.name} (Tap to toggle Track / Album)" else "Enable volume normalization to activate ReplayGain mode",
                                            enabled = isNormEnabled,
                                            onClick = {
                                                if (isNormEnabled) {
                                                    val nextMode = if (settings.replayGainMode == ReplayGainMode.TRACK) ReplayGainMode.ALBUM else ReplayGainMode.TRACK
                                                    onSetReplayGainMode(nextMode)
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            ResetSectionButton(title = "Audio") {
                                onSetHighResOutput(true)
                                onSetShowFormatBadges(true)
                                onSetVolumeNormalizationEnabled(false)
                                onSetReplayGainMode(ReplayGainMode.TRACK)
                            }
                        }
                    }
                }

                // Library Section
                if (showLibrarySection) {
                    item {
                        SettingsSectionHeader("LIBRARY & SCANNING")
                    }
                    item {
                        SettingsCard(materialDesignEnabled = settings.materialDesignEnabled) {
                            if (showMusicScan) {
                                SettingsRowClickable(
                                    title = "Music scan",
                                    subtitle = "Configure scan folders, filters, and scan library",
                                    onClick = { showMusicScanPage = true }
                                )
                            }
                            if (showM3uPlaylists) {
                                SettingsRowSwitch(
                                    title = "Create playlists from M3U files",
                                    subtitle = "Automatically import .m3u and .m3u8 playlist files during music scan",
                                    checked = settings.createPlaylistsFromM3u,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetCreatePlaylistsFromM3u
                                )
                            }
                            if (showDuplicateScanner) {
                                SettingsRowClickable(
                                    title = "Duplicate files scanner",
                                    subtitle = "Find and clean up duplicate tracks in your music library",
                                    onClick = { showDuplicateFilesDialog = true }
                                )
                            }
                            if (showLibraryViews) {
                                SettingsRowClickable(
                                    title = "Music library view settings",
                                    subtitle = "Configure visibility for Albums, Artists, and Folders tabs",
                                    onClick = { showLibraryViewSettingsPage = true }
                                )
                            }
                        }
                    }
                }

                // Storage & Cache Section
                if (showStorageSection) {
                    item {
                        SettingsSectionHeader("STORAGE & CACHE")
                    }
                    item {
                        SettingsCard(materialDesignEnabled = settings.materialDesignEnabled) {
                            if (showCache) {
                                val context = androidx.compose.ui.platform.LocalContext.current
                                val coroutineScope = rememberCoroutineScope()
                                var cacheSizeBytes by remember { mutableStateOf(0L) }
                                var cacheClearCount by remember { mutableStateOf(0) }
                                var storageSnapshot by remember { mutableStateOf(StorageSnapshot()) }

                                LaunchedEffect(context, songs, cacheClearCount) {
                                    val snapshot = withContext(Dispatchers.IO) {
                                        StorageSnapshot(
                                            flacSize = com.pixelpushers.sonixa.util.CacheManager.getFlacAudioSize(songs),
                                            compSize = com.pixelpushers.sonixa.util.CacheManager.getCompressedAudioSize(songs),
                                            dbSize = com.pixelpushers.sonixa.util.CacheManager.getDatabaseSize(context),
                                            artSize = com.pixelpushers.sonixa.util.CacheManager.getArtworkCacheSize(context)
                                        )
                                    }
                                    val size = withContext(Dispatchers.IO) {
                                        com.pixelpushers.sonixa.util.CacheManager.getCacheSize(context)
                                    }
                                    storageSnapshot = snapshot
                                    cacheSizeBytes = size
                                }

                                val formattedCacheSize = remember(cacheSizeBytes) { com.pixelpushers.sonixa.util.CacheManager.formatSize(cacheSizeBytes) }

                                val flacSize = storageSnapshot.flacSize
                                val compSize = storageSnapshot.compSize
                                val dbSize = storageSnapshot.dbSize
                                val artSize = storageSnapshot.artSize

                                val totalStorage = (flacSize + compSize + dbSize + artSize).coerceAtLeast(1L)
                                val flacFraction = (flacSize.toFloat() / totalStorage).coerceIn(0f, 1f)
                                val compFraction = (compSize.toFloat() / totalStorage).coerceIn(0f, 1f)
                                val artFraction = (artSize.toFloat() / totalStorage).coerceIn(0f, 1f)
                                val dbFraction = (dbSize.toFloat() / totalStorage).coerceIn(0f, 1f)

                                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                    Text("Storage Distribution", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(14.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                    ) {
                                        if (flacFraction > 0f) Box(modifier = Modifier.weight(flacFraction).fillMaxHeight().background(Color(0xFF5BE0B3)))
                                        if (compFraction > 0f) Box(modifier = Modifier.weight(compFraction).fillMaxHeight().background(Color(0xFF3B82F6)))
                                        if (artFraction > 0f) Box(modifier = Modifier.weight(artFraction).fillMaxHeight().background(Color(0xFFF59E0B)))
                                        if (dbFraction > 0f) Box(modifier = Modifier.weight(dbFraction).fillMaxHeight().background(Color(0xFFEF4444)))
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StorageLegendRow(color = Color(0xFF5BE0B3), label = "FLAC Lossless Audio", sizeStr = com.pixelpushers.sonixa.util.CacheManager.formatSize(flacSize))
                                        StorageLegendRow(color = Color(0xFF3B82F6), label = "Other Audio (MP3/AAC/WAV)", sizeStr = com.pixelpushers.sonixa.util.CacheManager.formatSize(compSize))
                                        StorageLegendRow(color = Color(0xFFF59E0B), label = "Artwork & Thumbnail Cache", sizeStr = com.pixelpushers.sonixa.util.CacheManager.formatSize(artSize))
                                        StorageLegendRow(color = Color(0xFFEF4444), label = "Database & Logs", sizeStr = com.pixelpushers.sonixa.util.CacheManager.formatSize(dbSize))
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    SettingsRowClickable(
                                        title = "Clear App Cache",
                                        subtitle = "Current cache size: $formattedCacheSize (Images, thumbnails, and temporary files)",
                                        onClick = {
                                            coroutineScope.launch(Dispatchers.IO) {
                                                com.pixelpushers.sonixa.util.CacheManager.clearCache(context)
                                                withContext(Dispatchers.Main) {
                                                    cacheClearCount++
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Backup & Restore Section
                if (showBackupSection) {
                    item {
                        SettingsSectionHeader("BACKUP & RESTORE")
                    }
                    item {
                        SettingsCard(materialDesignEnabled = settings.materialDesignEnabled) {
                            if (showExport) {
                                SettingsRowClickable(
                                    title = "Export Backup",
                                    subtitle = "Save playlists, settings, and pinned items to a JSON file",
                                    onClick = onExportBackup
                                )
                            }
                            if (showImport) {
                                SettingsRowClickable(
                                    title = "Import / Restore Backup",
                                    subtitle = "Restore playlists, settings, and pinned items from a backup file",
                                    onClick = onRestoreBackup
                                )
                                SettingsRowClickable(
                                    title = "Restore Latest Auto Backup",
                                    subtitle = "Quickly restore from the background scheduled auto-backup file",
                                    onClick = onRestoreAutoBackup
                                )
                            }
                            if (showAutoBackup) {
                                SettingsRowSwitch(
                                    title = "Automatic scheduled backup",
                                    subtitle = if (settings.autoBackupEnabled) "Enabled (${settings.autoBackupFrequency.title})" else "Automatically create background JSON backups",
                                    checked = settings.autoBackupEnabled,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetAutoBackupEnabled
                                )
                                if (settings.autoBackupEnabled) {
                                    SettingsRowClickable(
                                        title = "Auto backup frequency",
                                        subtitle = "Current: ${settings.autoBackupFrequency.title}",
                                        onClick = { showAutoBackupFrequencySheet = true }
                                    )
                                    SettingsRowClickable(
                                        title = "Auto backup contents",
                                        subtitle = "Select items to include in automatic backup",
                                        onClick = { showAutoBackupContentsSheet = true }
                                    )
                                }
                            }
                        }
                    }
                }

                // About Section
                if (showAboutSection) {
                    item {
                        SettingsSectionHeader("ABOUT")
                    }
                    item {
                        SettingsCard(materialDesignEnabled = settings.materialDesignEnabled) {
                            if (showSonixaAbout) {
                                SettingsRowClickable(
                                    title = "Sonixa",
                                    subtitle = "Hi-Res Music Player\nv2.7.0",
                                    onClick = { }
                                )
                            }
                            if (showCheckUpdates) {
                                SettingsRowClickable(
                                    title = "Check for updates 🔄",
                                    subtitle = "Connect to internet & check GitHub for latest release",
                                    onClick = { showUpdateCheckDialog = true }
                                )
                            }
                            if (showUpdateNotifications) {
                                SettingsRowSwitch(
                                    title = "Update notifications",
                                    subtitle = "Receive notifications when new app releases are found",
                                    checked = settings.updateNotificationsEnabled,
                                    vibrationEnabled = settings.vibrationEnabled,
                                    onCheckedChange = onSetUpdateNotificationsEnabled
                                )
                            }
                            if (showUpdateFrequency) {
                                SettingsRowClickable(
                                    title = "Update check frequency",
                                    subtitle = "Frequency: ${settings.updateCheckFrequency.title}",
                                    onClick = { showUpdateFrequencySheet = true }
                                )
                            }
                            if (showVersionHistory) {
                                SettingsRowClickable(
                                    title = "Version History & Release Notes 📜",
                                    subtitle = "View changelogs and release notes for all versions",
                                    onClick = { showVersionHistorySheet = true }
                                )
                            }
                            if (showPrivacy) {
                                SettingsRowClickable(
                                    title = "Privacy in mind, no ads, no bloatware",
                                    subtitle = "100% offline & private — Just pure audio experience",
                                    onClick = { }
                                )
                            }
                            if (showMadeWithLove) {
                                SettingsRowClickable(
                                    title = "Made with ❤️ in Bharat for Audiophiles",
                                    subtitle = "Crafted for high-resolution offline music enjoyment",
                                    onClick = { }
                                )
                            }
                        }
                    }
                }

                // Support Section
                if (showSupportSection) {
                    item {
                        SettingsSectionHeader("❤️ SUPPORT")
                    }
                    item {
                        SettingsCard(materialDesignEnabled = settings.materialDesignEnabled) {
                            if (showFeedback) {
                                val context = androidx.compose.ui.platform.LocalContext.current
                                SettingsRowClickable(
                                    title = "Send Feedback 💬",
                                    subtitle = "Share your thoughts, suggestions, or report bugs",
                                    onClick = {
                                        try {
                                            val intent = android.content.Intent(
                                                android.content.Intent.ACTION_SENDTO,
                                                android.net.Uri.parse("mailto:pixelpushers76@gmail.com")
                                            ).apply {
                                                putExtra(android.content.Intent.EXTRA_SUBJECT, "Sonixa Feedback & Support")
                                                putExtra(
                                                    android.content.Intent.EXTRA_TEXT,
                                                    "--- Device Info ---\nApp Version: v2.7.0\nAndroid: ${android.os.Build.VERSION.RELEASE} (${android.os.Build.MODEL})\n\n--- Your Feedback ---\n"
                                                )
                                            }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            try {
                                                val fallbackIntent = android.content.Intent(
                                                    android.content.Intent.ACTION_VIEW,
                                                    android.net.Uri.parse("https://github.com/nitinjangra/sonixa/issues")
                                                )
                                                context.startActivity(fallbackIntent)
                                            } catch (_: Exception) {
                                                android.widget.Toast.makeText(context, "Could not open email app", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                )
                            }
                            if (showStarRepo) {
                                val context = androidx.compose.ui.platform.LocalContext.current
                                SettingsRowClickable(
                                    title = "Star the repo ⭐",
                                    subtitle = "Show your support by starring Sonixa on GitHub",
                                    onClick = {
                                        try {
                                            val intent = android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse("https://github.com/nitinjangra/sonixa#sonixa-")
                                            )
                                            context.startActivity(intent)
                                        } catch (_: Exception) {}
                                    }
                                )
                            }
                            if (showCoffee) {
                                val context = androidx.compose.ui.platform.LocalContext.current
                                SettingsRowClickable(
                                    title = "Buy Me a Coffee ☕",
                                    subtitle = "Support development and fuel future updates",
                                    onClick = {
                                        try {
                                            val intent = android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse("https://buymeacoffee.com/pixelpushers7")
                                            )
                                            context.startActivity(intent)
                                        } catch (_: Exception) {}
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showThemeSheet) {
            ThemeSelectionSheet(
                currentTheme = settings.theme,
                onSelectTheme = {
                    onSetTheme(it)
                    showThemeSheet = false
                },
                onDismiss = { showThemeSheet = false }
            )
        }

        if (showHapticIntensitySheet) {
            HapticIntensitySelectionSheet(
                currentIntensity = settings.hapticIntensity,
                onSelectIntensity = {
                    onSetHapticIntensity(it)
                    showHapticIntensitySheet = false
                },
                onDismiss = { showHapticIntensitySheet = false }
            )
        }

        if (showUpdateCheckDialog) {
            UpdateCheckDialog(
                onDismiss = { showUpdateCheckDialog = false }
            )
        }

        if (showUpdateFrequencySheet) {
            UpdateCheckFrequencySheet(
                currentFrequency = settings.updateCheckFrequency,
                onSelectFrequency = {
                    onSetUpdateCheckFrequency(it)
                    showUpdateFrequencySheet = false
                },
                onDismiss = { showUpdateFrequencySheet = false }
            )
        }

        if (showHandOrientationSheet) {
            HandOrientationSelectionSheet(
                currentOrientation = settings.handOrientation,
                onSelectOrientation = {
                    onSetHandOrientation(it)
                    showHandOrientationSheet = false
                },
                onDismiss = { showHandOrientationSheet = false }
            )
        }

        if (showGaplessSecondsSheet) {
            GaplessSecondsSelectionSheet(
                currentSeconds = settings.gaplessSeconds,
                onSelectSeconds = {
                    onSetGaplessSeconds(it)
                    showGaplessSecondsSheet = false
                },
                onDismiss = { showGaplessSecondsSheet = false }
            )
        }

        if (showAutoBackupFrequencySheet) {
            AutoBackupFrequencySheet(
                currentFrequency = settings.autoBackupFrequency,
                onSelectFrequency = {
                    onSetAutoBackupFrequency(it)
                    showAutoBackupFrequencySheet = false
                },
                onDismiss = { showAutoBackupFrequencySheet = false }
            )
        }

        if (showAutoBackupContentsSheet) {
            AutoBackupContentsSheet(
                includePlaylists = settings.autoBackupIncludePlaylists,
                includeSettings = settings.autoBackupIncludeSettings,
                includePinned = settings.autoBackupIncludePinned,
                onTogglePlaylists = onSetAutoBackupIncludePlaylists,
                onToggleSettings = onSetAutoBackupIncludeSettings,
                onTogglePinned = onSetAutoBackupIncludePinned,
                onDismiss = { showAutoBackupContentsSheet = false }
            )
        }

        if (showSongClickSheet) {
            SongClickBehaviorSelectionSheet(
                currentBehavior = settings.songClickBehavior,
                onSelectBehavior = {
                    onSetSongClickBehavior(it)
                    showSongClickSheet = false
                },
                onDismiss = { showSongClickSheet = false }
            )
        }

        if (showSkippedFoldersSheet) {
            SkippedFoldersSheet(
                skippedFolders = settings.skippedFolderPaths,
                onChooseFolderToSkip = {
                    showSkippedFoldersSheet = false
                    onChooseSkippedFolder()
                },
                onRemoveFolder = onRemoveSkippedFolder,
                onDismiss = { showSkippedFoldersSheet = false }
            )
        }

        if (showThumbnailSheet) {
            DefaultThumbnailSelectionSheet(
                currentIndex = settings.defaultThumbnailIndex,
                onSelectIndex = {
                    onSetDefaultThumbnailIndex(it)
                    showThumbnailSheet = false
                },
                onDismiss = { showThumbnailSheet = false }
            )
        }

        if (showGlassmorphicSheet) {
            GlassmorphicLevelSelectionSheet(
                currentLevel = settings.glassmorphicLevel,
                onSelectLevel = {
                    onSetGlassmorphicLevel(it)
                    showGlassmorphicSheet = false
                },
                onDismiss = { showGlassmorphicSheet = false }
            )
        }

        if (showDefaultSleepTimerSheet) {
            DefaultSleepTimerSelectionSheet(
                currentMinutes = settings.defaultSleepTimerMinutes,
                onSelectMinutes = {
                    onSetDefaultSleepTimerMinutes(it)
                    showDefaultSleepTimerSheet = false
                },
                onDismiss = { showDefaultSleepTimerSheet = false }
            )
        }

        if (showSliderStyleSheet) {
            SliderStyleSheet(
                currentStyle = settings.sliderStyle,
                onSelectStyle = {
                    onSetSliderStyle(it)
                    showSliderStyleSheet = false
                },
                onDismiss = { showSliderStyleSheet = false }
            )
        }

        if (showVersionHistorySheet) {
            com.pixelpushers.sonixa.ui.components.ChangelogSheet(
                onDismiss = { showVersionHistorySheet = false },
                glassmorphicLevel = settings.glassmorphicLevel,
                materialDesignEnabled = settings.materialDesignEnabled
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefaultSleepTimerSelectionSheet(
    currentMinutes: Int,
    onSelectMinutes: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Default Sleep Timer Duration",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            val options = listOf(
                0 to "Off",
                15 to "15 minutes",
                30 to "30 minutes",
                45 to "45 minutes",
                60 to "60 minutes",
                90 to "90 minutes",
                120 to "120 minutes",
                -1 to "End of Track"
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(options) { (min, label) ->
                    val isSelected = currentMinutes == min
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .clickable { onSelectMinutes(min) }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassmorphicLevelSelectionSheet(
    currentLevel: Int,
    onSelectLevel: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Glassmorphic Effect Level",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            val levels = listOf(
                0 to "Off (Solid Surfaces)",
                1 to "Level 1 (Subtle Glass)",
                2 to "Level 2 (Light Frosted)",
                3 to "Level 3 (Balanced Crystal - Default)",
                4 to "Level 4 (Heavy Frost)",
                5 to "Level 5 (Ultra-Dense Opaque Glass)"
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(levels) { (level, label) ->
                    val isSelected = currentLevel == level
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .clickable { onSelectLevel(level) }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun StorageLegendRow(color: Color, label: String, sizeStr: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(sizeStr, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    val upper = title.uppercase()
    val icon = when {
        upper.contains("APPEARANCE") -> Icons.Default.Palette
        upper.contains("PLAYBACK") -> Icons.Default.PlayArrow
        upper.contains("AUDIO") -> Icons.Default.GraphicEq
        upper.contains("LIBRARY") -> Icons.Default.LibraryMusic
        upper.contains("STORAGE") -> Icons.Default.Storage
        upper.contains("BACKUP") -> Icons.Default.Backup
        upper.contains("ABOUT") -> Icons.Default.Info
        upper.contains("SUPPORT") -> Icons.Default.Favorite
        else -> null
    }

    val badgeColor = when {
        upper.contains("APPEARANCE") -> MaterialTheme.colorScheme.primary
        upper.contains("PLAYBACK") -> Color(0xFF3B82F6)
        upper.contains("AUDIO") -> Color(0xFF10B981)
        upper.contains("LIBRARY") -> Color(0xFFF59E0B)
        upper.contains("STORAGE") -> Color(0xFF8B5CF6)
        upper.contains("BACKUP") -> Color(0xFFEC4899)
        upper.contains("ABOUT") -> Color(0xFF6366F1)
        upper.contains("SUPPORT") -> Color(0xFFEF4444)
        else -> MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(14.dp)
                )
            }

@Composable
fun SettingsHeroCard(
    songsCount: Int,
    settings: UserSettings,
    cacheSizeStr: String,
    materialDesignEnabled: Boolean = true
) {
    com.pixelpushers.sonixa.ui.components.GlassCard(
        cornerRadius = 24.dp,
        materialDesignEnabled = materialDesignEnabled,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Sonixa Music Library",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$songsCount tracks indexed",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (settings.highResOutput) "24-bit Hi-Res" else "16-bit Standard",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = settings.theme.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = cacheSizeStr,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
        }

@Composable
fun SettingsHeroCard(
    songsCount: Int,
    settings: UserSettings,
    cacheSizeStr: String,
    materialDesignEnabled: Boolean = true
) {
    com.pixelpushers.sonixa.ui.components.GlassCard(
        cornerRadius = 24.dp,
        materialDesignEnabled = materialDesignEnabled,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Sonixa Music Library",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$songsCount tracks indexed",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (settings.highResOutput) "24-bit Hi-Res" else "16-bit Standard",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = settings.theme.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = cacheSizeStr,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

@Composable
fun SettingsHeroCard(
    songsCount: Int,
    settings: UserSettings,
    cacheSizeStr: String,
    materialDesignEnabled: Boolean = true
) {
    com.pixelpushers.sonixa.ui.components.GlassCard(
        cornerRadius = 24.dp,
        materialDesignEnabled = materialDesignEnabled,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Sonixa Music Library",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$songsCount tracks indexed",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (settings.highResOutput) "24-bit Hi-Res" else "16-bit Standard",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = settings.theme.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = cacheSizeStr,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
}

@Composable
fun SettingsHeroCard(
    songsCount: Int,
    settings: UserSettings,
    cacheSizeStr: String,
    materialDesignEnabled: Boolean = true
) {
    com.pixelpushers.sonixa.ui.components.GlassCard(
        cornerRadius = 24.dp,
        materialDesignEnabled = materialDesignEnabled,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Sonixa Music Library",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$songsCount tracks indexed",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (settings.highResOutput) "24-bit Hi-Res" else "16-bit Standard",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = settings.theme.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = cacheSizeStr,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsCard(materialDesignEnabled: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    com.pixelpushers.sonixa.ui.components.GlassCard(
        cornerRadius = 24.dp,
        materialDesignEnabled = materialDesignEnabled,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            content = content
        )
    }
}

@Composable
fun SettingsRowClickable(
    title: String,
    subtitle: String,
    searchQuery: String = "",
    materialDesignEnabled: Boolean = true,
    enabled: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressModifier = if (materialDesignEnabled && enabled) {
        Modifier.materialPressScale(interactionSource)
    } else {
        Modifier
    }

    val alpha = if (enabled) 1.0f else 0.4f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(pressModifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = if (enabled) androidx.compose.material3.ripple() else null
            ) { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            HighlightedText(
                text = title,
                query = searchQuery,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = alpha)
            )
            HighlightedText(
                text = subtitle,
                query = searchQuery,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)
            )
        }
        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingContent()
        }
    }
}

@Composable
fun SettingsRowSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    searchQuery: String = "",
    enabled: Boolean = true,
    materialDesignEnabled: Boolean = true,
    vibrationEnabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val alpha = if (enabled) 1.0f else 0.4f
    val interactionSource = remember { MutableInteractionSource() }
    val pressModifier = if (materialDesignEnabled && enabled) {
        Modifier.materialPressScale(interactionSource)
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(pressModifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple()
            ) {
                if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onCheckedChange(!checked)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .graphicsLayer { this.alpha = alpha },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            HighlightedText(
                text = title,
                query = searchQuery,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = alpha)
            )
            HighlightedText(
                text = subtitle,
                query = searchQuery,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = {
                if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onCheckedChange(it)
            },
            thumbContent = if (checked) {
                {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            } else {
                null
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectionSheet(
    currentTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Choose Theme",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(20.dp))

            AppTheme.entries.forEach { theme ->
                val isSelected = currentTheme == theme
                val label = when (theme) {
                    AppTheme.SYSTEM -> "System Default"
                    AppTheme.LIGHT -> "Light Theme"
                    AppTheme.DARK -> "Dark Theme"
                    AppTheme.BLACK -> "OLED Pure Black"
                    AppTheme.DAY_NIGHT_AUTO -> "Day & Night Auto (Light Day / Dark Night)"
                }

                val swatchColor = when (theme) {
                    AppTheme.SYSTEM -> Color.Gray
                    AppTheme.LIGHT -> Color(0xFFF4F6F8)
                    AppTheme.DARK -> Color(0xFF0F1115)
                    AppTheme.BLACK -> Color(0xFF000000)
                    AppTheme.DAY_NIGHT_AUTO -> Color(0xFF3B82F6)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTheme(theme) }
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = label,
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongClickBehaviorSelectionSheet(
    currentBehavior: SongClickBehavior,
    onSelectBehavior: (SongClickBehavior) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "On Song Click Behavior",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(20.dp))

            SongClickBehavior.entries.forEach { behavior ->
                val isSelected = currentBehavior == behavior
                val label = if (behavior == SongClickBehavior.OPEN_NOW_PLAYING) "Open Now Playing" else "Play in background"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectBehavior(behavior) }
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefaultThumbnailSelectionSheet(
    currentIndex: Int,
    onSelectIndex: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Default Album Thumbnail",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                items(DefaultThumbnailStyle.entries.size) { index ->
                    val isSelected = currentIndex == index

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectIndex(index) }
                    ) {
                        DefaultAlbumArtPlaceholder(
                            styleIndex = index,
                            modifier = Modifier.fillMaxSize(),
                            iconSize = 28.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MusicScanSettingsPage(
    settings: UserSettings,
    isMiniPlayerVisible: Boolean = false,
    onSetFilterShortTracks: (Boolean) -> Unit,
    onSetExcludeHiddenFolders: (Boolean) -> Unit,
    onSetIgnoreTracksSmallerThan1Mb: (Boolean) -> Unit,
    onChooseScanFolder: () -> Unit,
    onRemoveIncludedFolder: (String) -> Unit = {},
    onChooseSkippedFolder: () -> Unit = {},
    onRemoveSkippedFolder: (String) -> Unit = {},
    onOpenDiagnostics: () -> Unit = {},
    onOpenLogDiagnostics: () -> Unit = {},
    onScanNow: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var showIncludedFoldersSheet by rememberSaveable { mutableStateOf(false) }
    var showSkippedFoldersSheet by rememberSaveable { mutableStateOf(false) }
    val fabBottomPadding = if (isMiniPlayerVisible) 152.dp else 84.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Music Scan",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    SettingsCard {
                        SettingsRowSwitch(
                            title = "Filter tracks under 30 seconds",
                            subtitle = "Exclude ringtones and audio clips shorter than 30 seconds",
                            checked = settings.filterShortTracks,
                            vibrationEnabled = settings.vibrationEnabled,
                            onCheckedChange = onSetFilterShortTracks
                        )
                        SettingsRowSwitch(
                            title = "Exclude hidden folders",
                            subtitle = "Ignore audio files in hidden folders (starting with .)",
                            checked = settings.excludeHiddenFolders,
                            vibrationEnabled = settings.vibrationEnabled,
                            onCheckedChange = onSetExcludeHiddenFolders
                        )
                        SettingsRowSwitch(
                            title = "Ignore tracks smaller than 1MB",
                            subtitle = "Exclude audio files with file size under 1 megabyte",
                            checked = settings.ignoreTracksSmallerThan1Mb,
                            vibrationEnabled = settings.vibrationEnabled,
                            onCheckedChange = onSetIgnoreTracksSmallerThan1Mb
                        )
                        SettingsRowClickable(
                            title = "Choose folders to scan",
                            subtitle = if (settings.includedFolderPaths.isEmpty()) "All storage (Default)" else "${settings.includedFolderPaths.size} custom folders selected",
                            onClick = { showIncludedFoldersSheet = true }
                        )
                        SettingsRowClickable(
                            title = "Manage skipped folders",
                            subtitle = "${settings.skippedFolderPaths.size} folders explicitly skipped",
                            onClick = { showSkippedFoldersSheet = true }
                        )
                        SettingsRowClickable(
                            title = "Music library format diagnostics",
                            subtitle = "Analyze audio formats and check for file health",
                            onClick = onOpenDiagnostics
                        )
                        SettingsRowClickable(
                            title = "Diagnose Log & Playback Issues",
                            subtitle = "Analyze local logs to check for file, decoder, or crash issues",
                            onClick = onOpenLogDiagnostics
                        )
                    }
                }
            }
        }

        val scanInteractionSource = remember { MutableInteractionSource() }
        ExtendedFloatingActionButton(
            onClick = onScanNow,
            interactionSource = scanInteractionSource,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.Black,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = fabBottomPadding)
                .materialPressScale(scanInteractionSource),
            icon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            },
            text = {
                Text(
                    text = "Scan Now",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        )

        if (showIncludedFoldersSheet) {
            IncludedFoldersSheet(
                includedFolders = settings.includedFolderPaths,
                onChooseFolderToAdd = {
                    showIncludedFoldersSheet = false
                    onChooseScanFolder()
                },
                onRemoveFolder = onRemoveIncludedFolder,
                onDismiss = { showIncludedFoldersSheet = false }
            )
        }

        if (showSkippedFoldersSheet) {
            SkippedFoldersSheet(
                skippedFolders = settings.skippedFolderPaths,
                onChooseFolderToSkip = {
                    showSkippedFoldersSheet = false
                    onChooseSkippedFolder()
                },
                onRemoveFolder = onRemoveSkippedFolder,
                onDismiss = { showSkippedFoldersSheet = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkippedFoldersSheet(
    skippedFolders: Set<String>,
    onChooseFolderToSkip: () -> Unit,
    onRemoveFolder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Skipped Folders",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onChooseFolderToSkip,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Select Folder to Skip",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (skippedFolders.isEmpty()) {
                Text(
                    text = "No folders explicitly skipped.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    items(skippedFolders.toList()) { path ->
                        val (name, displayPath) = formatFolderNameAndPath(path)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = displayPath,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { onRemoveFolder(path) }) {
                                Text("Remove", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncludedFoldersSheet(
    includedFolders: Set<String>,
    onChooseFolderToAdd: () -> Unit,
    onRemoveFolder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Included Scan Folders",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onChooseFolderToAdd,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Add Folder to Scan",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (includedFolders.isEmpty()) {
                Text(
                    text = "No custom folders selected. Scanning entire device storage.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    items(includedFolders.toList()) { path ->
                        val (name, displayPath) = formatFolderNameAndPath(path)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = displayPath,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { onRemoveFolder(path) }) {
                                Text("Remove", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MusicLibraryDiagnosticsDialog(
    songs: List<SongEntity>,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val totalSongs = songs.size
    val formatGroups = songs.groupBy { 
        if (it.isFlac) "FLAC Lossless" else it.mimeType.substringAfter("/").uppercase() 
    }
    val issueSongs = songs.filter { it.path.isNotEmpty() && !java.io.File(it.path).exists() }
    val lowBitrateSongs = songs.filter { !it.isFlac && it.bitRate < 192 && it.bitRate > 0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Library Format Diagnostics",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Total Track Count: $totalSongs",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Audio Formats Breakdown:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                formatGroups.forEach { (format, list) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "• $format", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = "${list.size} tracks", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tagged Issue Music Files (${issueSongs.size}):",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (issueSongs.isEmpty()) Color(0xFF10B981) else Color(0xFFEF4444)
                )

                if (issueSongs.isEmpty()) {
                    Text(
                        text = "✓ All track file paths exist and are accessible on storage.",
                        fontSize = 13.sp,
                        color = Color(0xFF10B981)
                    )
                } else {
                    issueSongs.forEach { song ->
                        val file = java.io.File(song.path)
                        val sizeBytes = if (file.exists()) file.length() else 0L
                        val sizeStr = if (file.exists()) String.format(java.util.Locale.US, "%.2f MB", sizeBytes / (1024.0 * 1024.0)) else "Missing / Inaccessible"
                        
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(10.dp)
                        ) {
                            Text(text = "Name: ${song.title}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = "Location: ${song.path}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "Size: $sizeStr", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Format Health & Issues Analysis:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                if (lowBitrateSongs.isNotEmpty()) {
                    Text(
                        text = "ℹ ${lowBitrateSongs.size} lossy tracks detected under 192 kbps.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "✓ Excellent audio quality profile across library tracks.",
                        fontSize = 13.sp,
                        color = Color(0xFF10B981)
                    )
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (issueSongs.isNotEmpty()) {
                    OutlinedButton(
                        onClick = {
                            try {
                                val dateFormat = SimpleDateFormat("yyyy_MM_dd_HH_mm_ss", Locale.getDefault())
                                val timestamp = dateFormat.format(Date())
                                val fileName = "Sonexa_tagged_music_file_$timestamp.txt"

                                val reportContent = buildString {
                                    appendLine("==========================================")
                                    appendLine("SONEXA TAGGED MUSIC FILES DIAGNOSTIC REPORT")
                                    appendLine("Generated: ${Date()}")
                                    appendLine("Total Tagged Issue Files: ${issueSongs.size}")
                                    appendLine("==========================================")
                                    appendLine()
                                    issueSongs.forEachIndexed { index, song ->
                                        val file = java.io.File(song.path)
                                        val sizeBytes = if (file.exists()) file.length() else 0L
                                        appendLine("${index + 1}. Name: ${song.title}")
                                        appendLine("   Artist: ${song.artist}")
                                        appendLine("   Location: ${song.path}")
                                        appendLine("   Size: ${if (file.exists()) String.format(Locale.getDefault(), "%.2f MB", sizeBytes / (1024.0 * 1024.0)) else "Missing / Inaccessible"}")
                                        appendLine("------------------------------------------")
                                    }
                                }

                                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                                val reportFile = java.io.File(downloadsDir, fileName)
                                reportFile.writeText(reportContent, Charsets.UTF_8)

                                Toast.makeText(context, "Report saved to Downloads:\n$fileName", Toast.LENGTH_LONG).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Failed to save report: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Download Report")
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Close", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}

fun copyThumbnailToAppStorage(context: android.content.Context, uri: android.net.Uri, fileNamePrefix: String): String? {
    val result = com.pixelpushers.sonixa.util.ResourceResult.runCatchingSafely("Failed to copy image") {
        val thumbDir = java.io.File(context.filesDir, "custom_thumbnails").apply { if (!exists()) mkdirs() }
        val destFile = java.io.File(thumbDir, "${fileNamePrefix}_${System.currentTimeMillis()}.jpg")

        val tempFile = java.io.File.createTempFile("upload_", ".tmp", thumbDir)
        val success = context.contentResolver.openInputStream(uri)?.use { inputStream ->
            tempFile.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
                true
            }
        } ?: false

        if (success && tempFile.exists() && tempFile.length() > 0 && tempFile.renameTo(destFile)) {
            val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeFile(destFile.absolutePath, options)
            if (options.outWidth > 0 && options.outHeight > 0) {
                return@runCatchingSafely destFile.absolutePath
            }
            destFile.delete()
        }

        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
            if (bitmap != null) {
                try {
                    destFile.outputStream().use { out ->
                        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, out)
                    }
                } finally {
                    bitmap.recycle()
                }
                if (destFile.exists() && destFile.length() > 0) {
                    return@runCatchingSafely destFile.absolutePath
                }
            }
        }

        throw java.io.IOException("Unable to process or copy thumbnail image file")
    }

    return result.getOrNull()
}

@Composable
fun ThumbnailSettingsPage(
    settings: UserSettings,
    onSetCustomSongThumbnailUri: (String?) -> Unit,
    onSetCustomAlbumThumbnailUri: (String?) -> Unit,
    onSetCustomArtistThumbnailUri: (String?) -> Unit,
    onSetDefaultThumbnailIndex: (Int) -> Unit = {},
    onSetDefaultArtistThumbnailIndex: (Int) -> Unit = {},
    onSetDefaultSongThumbnailIndex: (Int) -> Unit = {},
    onAddRecentAlbumThumbnail: (String) -> Unit = {},
    onAddRecentArtistThumbnail: (String) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = androidx.compose.ui.platform.LocalContext.current

    val songImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val path = copyThumbnailToAppStorage(context, it, "song_thumbnail")
            if (path != null) onSetCustomSongThumbnailUri(path)
        }
    }
    val albumImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val path = copyThumbnailToAppStorage(context, it, "album_thumbnail")
            if (path != null) {
                onSetCustomAlbumThumbnailUri(path)
                onAddRecentAlbumThumbnail(path)
            }
        }
    }
    val artistImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val path = copyThumbnailToAppStorage(context, it, "artist_thumbnail")
            if (path != null) {
                onSetCustomArtistThumbnailUri(path)
                onAddRecentArtistThumbnail(path)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Thumbnail Section",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    SettingsCard {
                        // Song Thumbnail
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("Song Thumbnail Image", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    DefaultSongPlaceholder(
                                        styleIndex = settings.defaultSongThumbnailIndex,
                                        customUri = settings.customSongThumbnailUri,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Button(
                                        onClick = { songImagePicker.launch("image/*") },
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text("Select Image")
                                    }
                                    if (settings.customSongThumbnailUri != null) {
                                        TextButton(onClick = { onSetCustomSongThumbnailUri(null) }) {
                                            Text("Reset to Default", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Sample Song Thumbnail Styles (Includes Instruments)", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))

                            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(4),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            ) {
                                items(DefaultSongThumbnailStyle.entries.size) { index ->
                                    val isSelected = settings.defaultSongThumbnailIndex == index && settings.customSongThumbnailUri == null
                                    Box(
                                        modifier = Modifier
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                onSetDefaultSongThumbnailIndex(index)
                                                onSetCustomSongThumbnailUri(null)
                                            }
                                    ) {
                                        DefaultSongPlaceholder(
                                            styleIndex = index,
                                            modifier = Modifier.fillMaxSize(),
                                            iconSize = 20.dp
                                        )
                                    }
                                }
                            }
                        }

                        // Album Thumbnail
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("Album Thumbnail Image", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    DefaultAlbumArtPlaceholder(
                                        styleIndex = settings.defaultAlbumThumbnailIndex,
                                        customUri = settings.customAlbumThumbnailUri,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Button(
                                        onClick = { albumImagePicker.launch("image/*") },
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text("Select Image")
                                    }
                                    if (settings.customAlbumThumbnailUri != null) {
                                        TextButton(onClick = { onSetCustomAlbumThumbnailUri(null) }) {
                                            Text("Reset to Default", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Sample Thumbnail Styles (Includes Classic CD)", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))

                            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(4),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            ) {
                                items(DefaultThumbnailStyle.entries.size) { index ->
                                    val isSelected = settings.defaultAlbumThumbnailIndex == index && settings.customAlbumThumbnailUri == null
                                    Box(
                                        modifier = Modifier
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                onSetDefaultThumbnailIndex(index)
                                                onSetCustomAlbumThumbnailUri(null)
                                            }
                                    ) {
                                        DefaultAlbumArtPlaceholder(
                                            styleIndex = index,
                                            modifier = Modifier.fillMaxSize(),
                                            iconSize = 20.dp
                                        )
                                    }
                                }
                            }

                            if (settings.recentAlbumThumbnails.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Previous Album Uploads", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))
                                androidx.compose.foundation.lazy.LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(settings.recentAlbumThumbnails.size) { idx ->
                                        val uriStr = settings.recentAlbumThumbnails[idx]
                                        val isSelected = settings.customAlbumThumbnailUri == uriStr
                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable { onSetCustomAlbumThumbnailUri(uriStr) }
                                        ) {
                                            AsyncImage(
                                                model = com.pixelpushers.sonixa.util.CoilOptimizer.rememberOptimizedModel(uriStr),
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Artist Thumbnail
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("Artist Thumbnail Image", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    DefaultArtistPlaceholder(
                                        styleIndex = settings.defaultArtistThumbnailIndex,
                                        customUri = settings.customArtistThumbnailUri,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Button(
                                        onClick = { artistImagePicker.launch("image/*") },
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text("Select Image")
                                    }
                                    if (settings.customArtistThumbnailUri != null) {
                                        TextButton(onClick = { onSetCustomArtistThumbnailUri(null) }) {
                                            Text("Reset to Default", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Sample Artist Thumbnail Styles (Includes Concert Stage)", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))

                            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(5),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp)
                            ) {
                                items(DefaultArtistThumbnailStyle.entries.size) { index ->
                                    val isSelected = settings.defaultArtistThumbnailIndex == index && settings.customArtistThumbnailUri == null
                                    Box(
                                        modifier = Modifier
                                            .aspectRatio(1f)
                                            .clip(CircleShape)
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                onSetDefaultArtistThumbnailIndex(index)
                                                onSetCustomArtistThumbnailUri(null)
                                            }
                                    ) {
                                        DefaultArtistPlaceholder(
                                            styleIndex = index,
                                            modifier = Modifier.fillMaxSize(),
                                            iconSize = 18.dp
                                        )
                                    }
                                }
                            }

                            if (settings.recentArtistThumbnails.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Previous Artist Uploads", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))
                                androidx.compose.foundation.lazy.LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(settings.recentArtistThumbnails.size) { idx ->
                                        val uriStr = settings.recentArtistThumbnails[idx]
                                        val isSelected = settings.customArtistThumbnailUri == uriStr
                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(CircleShape)
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    shape = CircleShape
                                                )
                                                .clickable { onSetCustomArtistThumbnailUri(uriStr) }
                                        ) {
                                            AsyncImage(
                                                model = com.pixelpushers.sonixa.util.CoilOptimizer.rememberOptimizedModel(uriStr),
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun is120HzDisplaySupported(context: android.content.Context): Boolean {
    return try {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            val display = context.display ?: return false
            display.supportedModes.any { it.refreshRate >= 119f }
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            val windowManager = context.getSystemService(android.content.Context.WINDOW_SERVICE) as? android.view.WindowManager
            val display = windowManager?.defaultDisplay
            display?.supportedModes?.any { it.refreshRate >= 119f } ?: false
        } else {
            false
        }
    } catch (_: Exception) {
        false
    }
}

@Composable
fun MusicLibraryViewSettingsPage(
    settings: UserSettings,
    onSetShowAlbumsView: (Boolean) -> Unit,
    onSetShowArtistsView: (Boolean) -> Unit,
    onSetShowFoldersView: (Boolean) -> Unit,
    onSetShowHomePillLabels: (Boolean) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Music Library Views",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSectionHeader("LIBRARY TAB VISIBILITY")
            }

            item {
                SettingsCard(materialDesignEnabled = settings.materialDesignEnabled) {
                    SettingsRowSwitch(
                        title = "Show Albums View",
                        subtitle = "Display Albums tab and grouping in Music Library",
                        checked = settings.showAlbumsView,
                        vibrationEnabled = settings.vibrationEnabled,
                        onCheckedChange = onSetShowAlbumsView
                    )
                    SettingsRowSwitch(
                        title = "Show Artists View",
                        subtitle = "Display Artists tab and grouping in Music Library",
                        checked = settings.showArtistsView,
                        vibrationEnabled = settings.vibrationEnabled,
                        onCheckedChange = onSetShowArtistsView
                    )
                    SettingsRowSwitch(
                        title = "Show Folders View",
                        subtitle = "Display Folders tab and directory browser in Music Library",
                        checked = settings.showFoldersView,
                        vibrationEnabled = settings.vibrationEnabled,
                        onCheckedChange = onSetShowFoldersView
                    )
                    SettingsRowSwitch(
                        title = "Show home pill text labels",
                        subtitle = "Display text labels alongside icons on Music Library section pills",
                        checked = settings.showHomePillLabels,
                        vibrationEnabled = settings.vibrationEnabled,
                        onCheckedChange = onSetShowHomePillLabels
                    )
                }
            }
        }
    }
}

@Composable
fun DuplicateFilesDialog(
    songs: List<SongEntity>,
    materialDesignEnabled: Boolean = true,
    onDeleteSongs: (List<Long>) -> Unit,
    onDismiss: () -> Unit
) {
    val duplicateGroups = remember(songs) {
        songs.groupBy { "${it.title.trim().lowercase()}_${it.artist.trim().lowercase()}" }
            .filter { it.value.size > 1 }
    }

    var selectedForDeletion by remember { mutableStateOf(setOf<Long>()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Duplicate Files Scanner",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (duplicateGroups.isEmpty()) {
                    Text(
                        text = "✓ No duplicate tracks found in your library.",
                        fontSize = 14.sp,
                        color = Color(0xFF10B981)
                    )
                } else {
                    Text(
                        text = "Found ${duplicateGroups.size} groups of duplicate tracks:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    duplicateGroups.forEach { (_, groupSongs) ->
                        val original = groupSongs.first()
                        val duplicates = groupSongs.drop(1)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "• ${original.title} by ${original.artist}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Original: ${original.path}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            duplicates.forEach { dup ->
                                val isSelected = selectedForDeletion.contains(dup.id)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedForDeletion = if (isSelected) selectedForDeletion - dup.id else selectedForDeletion + dup.id
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = "Duplicate: ${dup.path}", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                    }
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { checked ->
                                            selectedForDeletion = if (checked) selectedForDeletion + dup.id else selectedForDeletion - dup.id
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = MaterialTheme.colorScheme.primary,
                                            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            checkmarkColor = if (materialDesignEnabled) Color.Black else Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (duplicateGroups.isNotEmpty()) {
                    Button(
                        onClick = {
                            if (selectedForDeletion.isNotEmpty()) {
                                onDeleteSongs(selectedForDeletion.toList())
                                onDismiss()
                            }
                        },
                        enabled = selectedForDeletion.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Delete Selected (${selectedForDeletion.size})", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Close", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}

@Composable
fun LogDiagnosticsDialog(
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val localLogger = (context.applicationContext as? com.pixelpushers.sonixa.SonixaApplication)?.localLogger
    val diagnostic = remember(localLogger) {
        localLogger?.analyzeLogs() ?: com.pixelpushers.sonixa.util.LogDiagnosticResult(
            category = com.pixelpushers.sonixa.util.IssueCategory.ALL_SYSTEMS_NORMAL,
            headline = "No Logs Available",
            summary = "Unable to read local log file.",
            userActionRecommendation = "No action required.",
            developerShareRecommendation = "Not necessary to share.",
            errorCount = 0,
            crashCount = 0,
            recentErrorDetails = emptyList()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val badgeColor = when (diagnostic.category) {
                    com.pixelpushers.sonixa.util.IssueCategory.ALL_SYSTEMS_NORMAL -> Color(0xFF10B981)
                    com.pixelpushers.sonixa.util.IssueCategory.NEEDS_USER_ATTENTION -> Color(0xFFF59E0B)
                    com.pixelpushers.sonixa.util.IssueCategory.NEEDS_DEVELOPER_ATTENTION -> Color(0xFFEF4444)
                }
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(badgeColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Issue Diagnostics",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = diagnostic.headline,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = diagnostic.summary,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // User Recommendation
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "👤 USER ATTENTION REQUIRED?",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = diagnostic.userActionRecommendation,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Developer Recommendation
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "🛠️ SHARE WITH DEVELOPER?",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (diagnostic.category == com.pixelpushers.sonixa.util.IssueCategory.NEEDS_DEVELOPER_ATTENTION) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = diagnostic.developerShareRecommendation,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (diagnostic.recentErrorDetails.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Text(
                        text = "Recent Log Error Entries:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.2f))
                            .padding(8.dp)
                    ) {
                        diagnostic.recentErrorDetails.forEach { line ->
                            Text(
                                text = line,
                                fontSize = 11.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val rawLogs = localLogger?.getLogs() ?: "No logs"
                    val boundedLogs = if (rawLogs.length > 64_000) rawLogs.takeLast(64_000) else rawLogs
                    val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_SUBJECT, "Sonixa Log Diagnostic Report")
                        putExtra(
                            android.content.Intent.EXTRA_TEXT,
                            "--- Diagnostic Summary ---\n${diagnostic.headline}\n${diagnostic.summary}\n\nUser Action: ${diagnostic.userActionRecommendation}\nDeveloper Share Recommendation: ${diagnostic.developerShareRecommendation}\n\n--- Logs ---\n$boundedLogs"
                        )
                    }
                    val shareIntent = android.content.Intent.createChooser(sendIntent, "Share Log Report")
                    try {
                        context.startActivity(shareIntent)
                    } catch (_: Exception) {}
                }
            ) {
                Text("Share Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

private data class StorageSnapshot(
    val flacSize: Long = 0L,
    val compSize: Long = 0L,
    val dbSize: Long = 0L,
    val artSize: Long = 0L
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SliderStyleSheet(
    currentStyle: com.pixelpushers.sonixa.data.preferences.SliderStyle,
    onSelectStyle: (com.pixelpushers.sonixa.data.preferences.SliderStyle) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Progress Scrubber & Slider Style",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            com.pixelpushers.sonixa.data.preferences.SliderStyle.entries.forEach { style ->
                val isSelected = currentStyle == style
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .clickable {
                            onSelectStyle(style)
                            onDismiss()
                        }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = style.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = style.subtitle,
                                fontSize = 12.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Visual Preview Canvas of the Slider Style
                    SliderStylePreviewCanvas(
                        style = style,
                        progress = 0.62f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
fun SliderStylePreviewCanvas(
    style: com.pixelpushers.sonixa.data.preferences.SliderStyle,
    progress: Float = 0.60f,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)

    androidx.compose.foundation.Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp)
    ) {
        when (style) {
            com.pixelpushers.sonixa.data.preferences.SliderStyle.WAVEFORM_AMPLITUDE -> {
                val barCount = 26
                val widthPerBar = size.width / barCount
                val barWidth = widthPerBar * 0.65f
                val maxBarHeight = size.height * 0.80f
                val pseudoAmplitudes = listOf(
                    0.4f, 0.7f, 0.5f, 0.9f, 0.3f, 0.8f, 0.6f, 1.0f,
                    0.4f, 0.7f, 0.9f, 0.5f, 0.8f, 0.3f, 0.6f, 0.9f,
                    0.5f, 0.8f, 0.4f, 0.7f, 0.3f, 0.6f, 0.5f, 0.8f,
                    0.6f, 0.9f
                )

                pseudoAmplitudes.forEachIndexed { index, amp ->
                    val barFraction = (index + 1).toFloat() / barCount
                    val isPlayed = barFraction <= progress
                    val color = if (isPlayed) primaryColor else inactiveColor

                    val barHeight = maxBarHeight * amp
                    val left = index * widthPerBar + (widthPerBar - barWidth) / 2f
                    val top = (size.height - barHeight) / 2f

                    drawRoundRect(
                        color = color,
                        topLeft = androidx.compose.ui.geometry.Offset(left, top),
                        size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
            }

            com.pixelpushers.sonixa.data.preferences.SliderStyle.MODERN_PULSE_LINE -> {
                val trackHeight = 4.dp.toPx()
                val activeHeight = 7.dp.toPx()
                val centerY = size.height / 2f
                val playedWidth = size.width * progress

                drawRoundRect(
                    color = inactiveColor,
                    topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                    size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f, trackHeight / 2f)
                )

                if (playedWidth > 0f) {
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - activeHeight / 2f),
                        size = androidx.compose.ui.geometry.Size(playedWidth, activeHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(activeHeight / 2f, activeHeight / 2f)
                    )
                }

                drawCircle(
                    color = primaryColor,
                    radius = 6.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(playedWidth.coerceIn(6.dp.toPx(), size.width - 6.dp.toPx()), centerY)
                )
            }

            com.pixelpushers.sonixa.data.preferences.SliderStyle.NEON_GLOW_CAPSULE -> {
                val trackHeight = 10.dp.toPx()
                val centerY = size.height / 2f
                val playedWidth = size.width * progress

                drawRoundRect(
                    color = inactiveColor,
                    topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                    size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f, trackHeight / 2f)
                )

                if (playedWidth > 0f) {
                    drawRoundRect(
                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(primaryColor.copy(alpha = 0.7f), primaryColor)
                        ),
                        topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                        size = androidx.compose.ui.geometry.Size(playedWidth, trackHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f, trackHeight / 2f)
                    )
                }

                drawRoundRect(
                    color = Color.White,
                    topLeft = androidx.compose.ui.geometry.Offset((playedWidth - 6.dp.toPx()).coerceIn(0f, size.width - 12.dp.toPx()), centerY - 7.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(12.dp.toPx(), 14.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }

            com.pixelpushers.sonixa.data.preferences.SliderStyle.CLASSIC_DOT_LINE -> {
                val trackHeight = 3.dp.toPx()
                val centerY = size.height / 2f
                val playedWidth = size.width * progress

                drawRoundRect(
                    color = inactiveColor,
                    topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                    size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f, trackHeight / 2f)
                )

                if (playedWidth > 0f) {
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                        size = androidx.compose.ui.geometry.Size(playedWidth, trackHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f, trackHeight / 2f)
                    )
                }

                drawCircle(
                    color = primaryColor,
                    radius = 5.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(playedWidth.coerceIn(5.dp.toPx(), size.width - 5.dp.toPx()), centerY)
                )
            }
        }
    }
}

@Composable
fun UpdateCheckDialog(
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var resultState by remember { mutableStateOf<com.pixelpushers.sonixa.util.UpdateCheckResult?>(null) }
    var isChecking by remember { mutableStateOf(true) }
    var checkCount by remember { mutableStateOf(0) }

    LaunchedEffect(checkCount) {
        isChecking = true
        resultState = com.pixelpushers.sonixa.util.UpdateChecker.checkForUpdates("2.7.0")
        isChecking = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CloudDownload,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Check for Updates",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isChecking) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Triggering internet connection...\nChecking GitHub for the latest release",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                } else {
                    when (val res = resultState) {
                        is com.pixelpushers.sonixa.util.UpdateCheckResult.UpdateAvailable -> {
                            Text(
                                text = "New Version Available: v${res.latestVersionName} 🚀",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Release Notes:\n${res.releaseNotes}",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .heightIn(max = 200.dp)
                                    .verticalScroll(rememberScrollState())
                            )
                        }

                        is com.pixelpushers.sonixa.util.UpdateCheckResult.UpToDate -> {
                            Text(
                                text = "You're on the Latest Version! ✨",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Sonixa v${res.currentVersionName} is up to date. No new releases found on GitHub.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }

                        is com.pixelpushers.sonixa.util.UpdateCheckResult.Error -> {
                            Text(
                                text = "Connection Failed ⚠️",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = res.message,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }

                        null -> {}
                    }
                }
            }
        },
        confirmButton = {
            if (!isChecking) {
                when (val res = resultState) {
                    is com.pixelpushers.sonixa.util.UpdateCheckResult.UpdateAvailable -> {
                        Button(
                            onClick = {
                                try {
                                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(res.downloadUrl))
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Download Update", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }

                    is com.pixelpushers.sonixa.util.UpdateCheckResult.Error -> {
                        Button(
                            onClick = { checkCount++ },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Retry", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }

                    is com.pixelpushers.sonixa.util.UpdateCheckResult.UpToDate -> {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("OK", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }

                    null -> {}
                }
            }
        },
        dismissButton = {
            if (!isChecking && (resultState is com.pixelpushers.sonixa.util.UpdateCheckResult.UpdateAvailable || resultState is com.pixelpushers.sonixa.util.UpdateCheckResult.Error)) {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GaplessSecondsSelectionSheet(
    currentSeconds: Int,
    onSelectSeconds: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var sliderValue by remember(currentSeconds) { mutableFloatStateOf(currentSeconds.toFloat().coerceIn(2f, 10f)) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Gapless Transition Duration",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "${sliderValue.toInt()} seconds",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = {
                    onSelectSeconds(sliderValue.toInt())
                },
                valueRange = 2f..10f,
                steps = 7, // 2, 3, 4, 5, 6, 7, 8, 9, 10
                colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    onSelectSeconds(sliderValue.toInt())
                    onDismiss()
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Confirm", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoBackupFrequencySheet(
    currentFrequency: com.pixelpushers.sonixa.data.preferences.AutoBackupFrequency,
    onSelectFrequency: (com.pixelpushers.sonixa.data.preferences.AutoBackupFrequency) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Auto Backup Frequency",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            com.pixelpushers.sonixa.data.preferences.AutoBackupFrequency.entries.forEach { freq ->
                val isSelected = currentFrequency == freq
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable {
                            onSelectFrequency(freq)
                            onDismiss()
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = freq.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandOrientationSelectionSheet(
    currentOrientation: HandOrientation,
    onSelectOrientation: (HandOrientation) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Hand Orientation",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            HandOrientationPreviewBox(orientation = currentOrientation)

            Spacer(modifier = Modifier.height(20.dp))

            HandOrientation.entries.forEach { orientation ->
                val isSelected = currentOrientation == orientation
                val label = if (orientation == HandOrientation.RIGHT) "Right-Handed (Default - FABs & Fast Scroller on right)" else "Left-Handed (Ambidextrous - FABs & Fast Scroller on left)"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable {
                            onSelectOrientation(orientation)
                            onDismiss()
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (orientation == HandOrientation.RIGHT) "Right-Handed" else "Left-Handed",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun HandOrientationPreviewBox(
    orientation: HandOrientation,
    modifier: Modifier = Modifier
) {
    val isLeft = orientation == HandOrientation.LEFT

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        // Mini Device Frame
        Box(
            modifier = Modifier
                .width(72.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.background)
                .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .padding(6.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth(0.7f).height(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)))
                Box(modifier = Modifier.fillMaxWidth(0.9f).height(3.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)))
                Box(modifier = Modifier.fillMaxWidth(0.5f).height(3.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)))
            }

            // Fast Scroller Strip
            Box(
                modifier = Modifier
                    .align(if (isLeft) Alignment.CenterStart else Alignment.CenterEnd)
                    .width(4.dp)
                    .fillMaxHeight(0.55f)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            )

            // Floating Action Button / Search Button
            Box(
                modifier = Modifier
                    .align(if (isLeft) Alignment.BottomStart else Alignment.BottomEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoBackupContentsSheet(
    includePlaylists: Boolean,
    includeSettings: Boolean,
    includePinned: Boolean,
    onTogglePlaylists: (Boolean) -> Unit,
    onToggleSettings: (Boolean) -> Unit,
    onTogglePinned: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Auto Backup Contents",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            SettingsRowSwitch(
                title = "Playlists & Tracks",
                subtitle = "Include custom playlists and song entries",
                checked = includePlaylists,
                onCheckedChange = onTogglePlaylists
            )
            SettingsRowSwitch(
                title = "App Settings & Theme",
                subtitle = "Include app preferences, custom colors, and audio options",
                checked = includeSettings,
                onCheckedChange = onToggleSettings
            )
            SettingsRowSwitch(
                title = "Pinned Items & Folders",
                subtitle = "Include pinned artists, albums, and folder paths",
                checked = includePinned,
                onCheckedChange = onTogglePinned
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Done", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateCheckFrequencySheet(
    currentFrequency: com.pixelpushers.sonixa.data.preferences.UpdateCheckFrequency,
    onSelectFrequency: (com.pixelpushers.sonixa.data.preferences.UpdateCheckFrequency) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Update Check Frequency",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            com.pixelpushers.sonixa.data.preferences.UpdateCheckFrequency.entries.forEach { freq ->
                val isSelected = currentFrequency == freq
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable {
                            onSelectFrequency(freq)
                            onDismiss()
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = freq.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun HighlightedText(
    text: String,
    query: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight = FontWeight.Normal,
    color: Color,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    val annotatedString = remember(text, query, primaryColor) {
        if (query.isBlank()) {
            AnnotatedString(text)
        } else {
            buildAnnotatedString {
                val lowerText = text.lowercase()
                val lowerQuery = query.lowercase().trim()
                var startIndex = 0
                var index = lowerText.indexOf(lowerQuery, startIndex)

                if (index == -1) {
                    append(text)
                } else {
                    while (index != -1) {
                        if (index > startIndex) {
                            append(text.substring(startIndex, index))
                        }
                        pushStyle(
                            androidx.compose.ui.text.SpanStyle(
                                color = primaryColor,
                                fontWeight = FontWeight.Bold,
                                background = primaryColor.copy(alpha = 0.15f)
                            )
                        )
                        append(text.substring(index, index + lowerQuery.length))
                        pop()
                        startIndex = index + lowerQuery.length
                        index = lowerText.indexOf(lowerQuery, startIndex)
                    }
                    if (startIndex < text.length) {
                        append(text.substring(startIndex))
                    }
                }
            }
        }
    }

    Text(
        text = annotatedString,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color,
        maxLines = maxLines,
        overflow = overflow
    )
}

@Composable
fun SettingsExpandableAccordion(
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .clickable { onToggle() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(12.dp))
                content()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HapticIntensitySelectionSheet(
    currentIntensity: com.pixelpushers.sonixa.data.preferences.HapticIntensity,
    onSelectIntensity: (com.pixelpushers.sonixa.data.preferences.HapticIntensity) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Haptic Intensity",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            com.pixelpushers.sonixa.data.preferences.HapticIntensity.entries.forEach { intensity ->
                val isSelected = currentIntensity == intensity
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable {
                            onSelectIntensity(intensity)
                            onDismiss()
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = intensity.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun ResetSectionButton(
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        TextButton(onClick = onClick) {
            Text(
                text = "Reset $title to defaults",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}


