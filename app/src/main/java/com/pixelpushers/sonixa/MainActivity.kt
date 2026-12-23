package com.pixelpushers.sonixa

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.pixelpushers.sonixa.data.preferences.SongClickBehavior
import com.pixelpushers.sonixa.util.ChangelogProvider
import com.pixelpushers.sonixa.data.preferences.UserSettings
import com.pixelpushers.sonixa.ui.components.CongratulationBanner
import com.pixelpushers.sonixa.ui.components.GlassNavigationBar
import com.pixelpushers.sonixa.ui.components.MainTab
import com.pixelpushers.sonixa.ui.components.MiniPlayerPill
import com.pixelpushers.sonixa.ui.equalizer.EqualizerScreen
import com.pixelpushers.sonixa.ui.equalizer.EqualizerViewModel
import com.pixelpushers.sonixa.ui.library.LibraryScreen
import com.pixelpushers.sonixa.ui.library.LibraryViewType
import com.pixelpushers.sonixa.ui.library.LibraryViewModel
import com.pixelpushers.sonixa.ui.lyrics.LyricsScreen
import com.pixelpushers.sonixa.ui.lyrics.LyricsViewModel
import com.pixelpushers.sonixa.ui.nowplaying.NowPlayingScreen
import com.pixelpushers.sonixa.ui.nowplaying.NowPlayingViewModel
import com.pixelpushers.sonixa.ui.permission.PermissionAndScanScreen
import com.pixelpushers.sonixa.ui.permission.SetupWizardScreen
import com.pixelpushers.sonixa.ui.playlists.AddToPlaylistSheet
import com.pixelpushers.sonixa.ui.playlists.PlaylistsScreen
import com.pixelpushers.sonixa.ui.playlists.PlaylistsViewModel
import com.pixelpushers.sonixa.ui.queue.QueueScreen
import com.pixelpushers.sonixa.ui.search.SearchScreen
import com.pixelpushers.sonixa.ui.search.SearchViewModel
import com.pixelpushers.sonixa.ui.settings.SettingsScreen
import com.pixelpushers.sonixa.ui.settings.SettingsViewModel
import com.pixelpushers.sonixa.ui.splash.SplashScreen
import com.pixelpushers.sonixa.ui.sleeptimer.SleepTimerSheet
import com.pixelpushers.sonixa.ui.theme.SonixaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val libraryViewModel: LibraryViewModel by viewModels()
    private val nowPlayingViewModel: NowPlayingViewModel by viewModels()
    private val equalizerViewModel: EqualizerViewModel by viewModels()
    private val lyricsViewModel: LyricsViewModel by viewModels()
    private val playlistsViewModel: PlaylistsViewModel by viewModels()
    private val searchViewModel: SearchViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    private var hasAudioPermissionState = mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val audioGranted = permissions.values.any { it }
        hasAudioPermissionState.value = audioGranted
    }

    private var folderPickerLauncher: androidx.activity.result.ActivityResultLauncher<Uri?>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val folderPickerLauncher = registerForActivityResult(
            ActivityResultContracts.OpenDocumentTree()
        ) { uri ->
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    val path = uri.path ?: uri.toString()
                    settingsViewModel.addIncludedFolder(path)

                    // Lightweight pre-scan file count estimate
                    kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                        try {
                            var count = 0
                            val docFile = androidx.documentfile.provider.DocumentFile.fromTreeUri(applicationContext, uri)
                            if (docFile != null && docFile.isDirectory) {
                                fun traverse(dir: androidx.documentfile.provider.DocumentFile) {
                                    for (file in dir.listFiles()) {
                                        if (file.isDirectory) {
                                            traverse(file)
                                        } else if (file.isFile) {
                                            val name = file.name?.lowercase() ?: ""
                                            if (name.endsWith(".flac") || name.endsWith(".mp3") || name.endsWith(".m4a") || name.endsWith(".wav") || name.endsWith(".aac") || name.endsWith(".ogg")) {
                                                count++
                                            }
                                        }
                                    }
                                }
                                traverse(docFile)
                            }
                            kotlinx.coroutines.withContext(Dispatchers.Main) {
                                android.widget.Toast.makeText(
                                    applicationContext,
                                    "Found ~$count audio tracks in selected folder!",
                                    android.widget.Toast.LENGTH_LONG
                                ).show()
                            }
                        } catch (_: Exception) {}
                    }
                } catch (_: Exception) {}
            }
        }

        val exportBackupLauncher = registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/json")
        ) { uri ->
            if (uri != null) {
                settingsViewModel.exportBackup(uri)
            }
        }

        val restoreBackupLauncher = registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                settingsViewModel.restoreBackup(uri)
            }
        }

        val skippedFolderPickerLauncher = registerForActivityResult(
            ActivityResultContracts.OpenDocumentTree()
        ) { uri ->
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    val path = uri.path ?: uri.toString()
                    settingsViewModel.addSkippedFolder(path)
                } catch (_: Exception) {}
            }
        }

        checkAudioPermission()

        setContent {
            val settings by settingsViewModel.settings.collectAsState()

            LaunchedEffect(hasAudioPermissionState.value) {
                if (hasAudioPermissionState.value) {
                    libraryViewModel.scanMusicOnFirstRunIfEmpty()
                }
            }

            SonixaTheme(
                appTheme = settings.theme,
                materialDesignEnabled = settings.materialDesignEnabled,
                materialYouEnabled = settings.materialYouEnabled,
                highContrastTextEnabled = settings.highContrastTextEnabled,
                dynamicAccentColor = settings.customPrimaryColor?.let { Color(it.toULong()) } ?: settings.customThemeColor?.let { Color(it.toULong()) },
                secondaryAccentColor = settings.customSecondaryColor?.let { Color(it.toULong()) }
            ) {
                MainAppContent(
                    hasPermission = hasAudioPermissionState.value,
                    onRequestPermission = { requestAudioPermissions() },
                    libraryViewModel = libraryViewModel,
                    nowPlayingViewModel = nowPlayingViewModel,
                    equalizerViewModel = equalizerViewModel,
                    lyricsViewModel = lyricsViewModel,
                    playlistsViewModel = playlistsViewModel,
                    searchViewModel = searchViewModel,
                    settingsViewModel = settingsViewModel,
                    settings = settings,
                    onChooseFolder = { folderPickerLauncher.launch(null) },
                    onChooseSkippedFolder = { skippedFolderPickerLauncher.launch(null) },
                    onExportBackup = {
                        val dateFormat = java.text.SimpleDateFormat("dd_MM_yyyy_HHmmss", java.util.Locale.getDefault())
                        val timestamp = dateFormat.format(java.util.Date())
                        exportBackupLauncher.launch("Sonixa_Backup_$timestamp.json")
                    },
                    onRestoreBackup = { restoreBackupLauncher.launch(arrayOf("application/json", "*/*")) }
                )
            }
        }
    }

    private fun checkAudioPermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        val isGranted = ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        hasAudioPermissionState.value = isGranted
    }

    private fun requestAudioPermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.READ_MEDIA_AUDIO)
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }
}

enum class ScreenOverlay {
    NONE, NOW_PLAYING, LYRICS, EQUALIZER, QUEUE
}

@Composable
fun MainAppContent(
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    libraryViewModel: LibraryViewModel,
    nowPlayingViewModel: NowPlayingViewModel,
    equalizerViewModel: EqualizerViewModel,
    lyricsViewModel: LyricsViewModel,
    playlistsViewModel: PlaylistsViewModel,
    searchViewModel: SearchViewModel,
    settingsViewModel: SettingsViewModel,
    settings: UserSettings,
    onChooseFolder: () -> Unit,
    onChooseSkippedFolder: () -> Unit = {},
    onExportBackup: () -> Unit = {},
    onRestoreBackup: () -> Unit = {}
) {
    val songs by libraryViewModel.songs.collectAsState()
    val scanProgress by libraryViewModel.scanProgress.collectAsState()
    val notifications by libraryViewModel.notifications.collectAsState()

    val playerState by nowPlayingViewModel.playerState.collectAsState()
    val eqState by equalizerViewModel.state.collectAsState()
    val lyricsState by lyricsViewModel.uiState.collectAsState()

    val playlists by playlistsViewModel.playlists.collectAsState()
    val favorites by playlistsViewModel.favorites.collectAsState()
    val recentlyPlayed by playlistsViewModel.recentlyPlayed.collectAsState()
    val mostPlayed by playlistsViewModel.mostPlayed.collectAsState()
    val recentlyAdded by playlistsViewModel.recentlyAdded.collectAsState()

    val searchQuery by searchViewModel.query.collectAsState()
    val searchResults by searchViewModel.searchResults.collectAsState()
    val lyricSnippetMap by searchViewModel.lyricSnippetMap.collectAsState()

    var selectedTab by remember { mutableStateOf(MainTab.LIBRARY) }
    var activeOverlay by remember { mutableStateOf(ScreenOverlay.NONE) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var showAddToPlaylistSheet by remember { mutableStateOf(false) }

    var osdMessage by remember { mutableStateOf<String?>(null) }
    var osdJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val coroutineScope = rememberCoroutineScope()

    val showOsd: (String) -> Unit = { msg ->
        osdMessage = msg
        osdJob?.cancel()
        osdJob = coroutineScope.launch {
            kotlinx.coroutines.delay(1200L)
            osdMessage = null
        }
    }

    LaunchedEffect(Unit) {
        libraryViewModel.osdEvent.collect { msg ->
            showOsd(msg)
        }
    }

    var isPillVisibleByScroll by remember { mutableStateOf(true) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val delta = consumed.y
                if (delta < -8f) {
                    isPillVisibleByScroll = false
                } else if (delta > 8f) {
                    isPillVisibleByScroll = true
                }
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(playerState.currentSong?.id) {
        playerState.currentSong?.let { song ->
            lyricsViewModel.loadLyricsForSong(song.id, song.path)
        }
    }

    val activityContext = androidx.compose.ui.platform.LocalContext.current

    var backPressedTime by remember { mutableStateOf(0L) }
    BackHandler(enabled = activeOverlay == ScreenOverlay.NONE) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - backPressedTime < 2000) {
            (activityContext as? android.app.Activity)?.finish()
        } else {
            backPressedTime = currentTime
            android.widget.Toast.makeText(
                activityContext,
                "Press back again to exit ✨",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    val powerManager = remember(activityContext) {
        activityContext.getSystemService(android.content.Context.POWER_SERVICE) as? android.os.PowerManager
    }

    var isPowerSaveMode by remember {
        mutableStateOf(powerManager?.isPowerSaveMode == true)
    }

    DisposableEffect(activityContext) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: android.content.Context, intent: android.content.Intent) {
                isPowerSaveMode = powerManager?.isPowerSaveMode == true
            }
        }
        val filter = android.content.IntentFilter(android.os.PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        try {
            activityContext.registerReceiver(receiver, filter)
        } catch (_: Exception) {}
        onDispose {
            try {
                activityContext.unregisterReceiver(receiver)
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(settings.highRefreshRate120HzEnabled, isPowerSaveMode) {
        val window = (activityContext as? android.app.Activity)?.window
        if (window != null) {
            val shouldEnable120Hz = settings.highRefreshRate120HzEnabled && !isPowerSaveMode
            apply120HzMode(window, shouldEnable120Hz)
        }
    }

    val playSongWithBehavior: (com.pixelpushers.sonixa.data.local.entity.SongEntity, List<com.pixelpushers.sonixa.data.local.entity.SongEntity>) -> Unit = { song, list ->
        nowPlayingViewModel.playSong(song, list)
        if (settings.songClickBehavior == SongClickBehavior.OPEN_NOW_PLAYING) {
            activeOverlay = ScreenOverlay.NOW_PLAYING
        }
    }

    var showSplashScreen by remember { mutableStateOf(true) }
    var showCongratulationBanner by remember { mutableStateOf(false) }
    var isSetupBypassed by remember { mutableStateOf(false) }
    var initialShowMusicScanPage by remember { mutableStateOf(false) }
    var showChangelogSheet by remember { mutableStateOf(false) }

    val currentVersionCode = remember(activityContext) {
        try {
            val pInfo = activityContext.packageManager.getPackageInfo(activityContext.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
        } catch (_: Exception) {
            6
        }
    }

    LaunchedEffect(currentVersionCode, settings.lastSeenVersionCode, showSplashScreen) {
        if (!showSplashScreen && settings.lastSeenVersionCode > 0 && currentVersionCode > settings.lastSeenVersionCode) {
            showChangelogSheet = true
            val versionName = ChangelogProvider.getLatest().versionName
            libraryViewModel.replaceReleaseNotesNotification(
                "Sonixa v$versionName is updated successfully",
                "Enjoy the new features and improvements"
            )
            settingsViewModel.setLastSeenVersionCode(currentVersionCode)
        } else if (settings.lastSeenVersionCode == 0) {
            settingsViewModel.setLastSeenVersionCode(currentVersionCode)
        }
    }

    if (showSplashScreen) {
        SplashScreen(
            appTheme = settings.theme,
            onSplashFinished = { showSplashScreen = false }
        )
    } else if (!isSetupBypassed && !settings.hasScanned) {
        SetupWizardScreen(
            hasPermission = hasPermission,
            onRequestPermission = onRequestPermission,
            scanProgress = scanProgress,
            filterShortTracks = settings.filterShortTracks,
            ignoreTracksSmallerThan1Mb = settings.ignoreTracksSmallerThan1Mb,
            excludeHiddenFolders = settings.excludeHiddenFolders,
            skippedFolders = settings.skippedFolderPaths,
            onSetFilterShortTracks = { settingsViewModel.setFilterShortTracks(it) },
            onSetIgnoreTracksSmallerThan1Mb = { settingsViewModel.setIgnoreTracksSmallerThan1Mb(it) },
            onSetExcludeHiddenFolders = { settingsViewModel.setExcludeHiddenFolders(it) },
            onAddIncludedFolder = { settingsViewModel.addIncludedFolder(it) },
            onAddSkippedFolder = { settingsViewModel.addSkippedFolder(it) },
            onRemoveSkippedFolder = { settingsViewModel.removeSkippedFolder(it) },
            onStartScan = { scanType -> settingsViewModel.rescanLibrary(scanType) },
            onCancelScan = { libraryViewModel.cancelScan() },
            onCompleteSetup = {
                isSetupBypassed = true
                settingsViewModel.completeSetup()
                showCongratulationBanner = true
            },
            onDeferSetup = {
                isSetupBypassed = true
            }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .nestedScroll(nestedScrollConnection)
            ) {
                // Tab Content with Smooth Slide & Fade Transition
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing)) + slideInHorizontally(animationSpec = tween(300, easing = FastOutSlowInEasing)) { if (targetState.ordinal > initialState.ordinal) it / 3 else -it / 3 })
                            .togetherWith(
                                fadeOut(animationSpec = tween(300, easing = FastOutSlowInEasing)) + slideOutHorizontally(animationSpec = tween(300, easing = FastOutSlowInEasing)) { if (targetState.ordinal > initialState.ordinal) -it / 3 else it / 3 }
                            )
                    },
                    modifier = Modifier.fillMaxSize(),
                    label = "tab_transition"
                ) { tab ->
                    when (tab) {
                        MainTab.LIBRARY -> LibraryScreen(
                            songs = songs,
                            currentPlayingSongId = playerState.currentSong?.id,
                            isNowPlayingPillPresent = playerState.currentSong != null,
                            notifications = notifications,
                            playlists = playlists,
                            pinnedAlbums = settings.pinnedAlbums,
                            pinnedArtists = settings.pinnedArtists,
                            pinnedFolders = settings.pinnedFolders,
                            onTogglePinAlbum = { settingsViewModel.togglePinAlbum(it) },
                            onTogglePinArtist = { settingsViewModel.togglePinArtist(it) },
                            onTogglePinFolder = { settingsViewModel.togglePinFolder(it) },
                            onSongClick = { song, list -> playSongWithBehavior(song, list) },
                            onPlayAll = { playlist -> playSongWithBehavior(playlist.first(), playlist) },
                            onShuffleAll = { playlist ->
                                val shuffled = playlist.shuffled()
                                if (shuffled.isNotEmpty()) {
                                    playSongWithBehavior(shuffled.first(), shuffled)
                                }
                            },
                            onClearNotifications = { libraryViewModel.clearNotifications() },
                            onBulkDeleteSongs = { songsToDelete ->
                                libraryViewModel.deleteSongs(songsToDelete.map { it.id })
                            },
                            onBulkAddToPlaylist = { playlistId, songIds ->
                                songIds.forEach { songId ->
                                    playlistsViewModel.addSongToPlaylist(playlistId, songId)
                                }
                            },
                            onCreatePlaylist = { name -> playlistsViewModel.createPlaylist(name) },
                            onRescanMusic = { settingsViewModel.rescanLibrary() },
                            onChooseFolders = {
                                initialShowMusicScanPage = true
                                selectedTab = MainTab.SETTINGS
                            },
                            viewType = try {
                                LibraryViewType.valueOf(settings.libraryViewType)
                            } catch (_: Exception) {
                                LibraryViewType.LIST
                            },
                            onViewTypeChange = { settingsViewModel.setLibraryViewType(it) },
                            isSetupCompleted = settings.isSetupCompleted,
                            onResumeSetup = {
                                isSetupBypassed = false
                                settingsViewModel.resumeSetup()
                            },
                            materialDesignEnabled = settings.materialDesignEnabled,
                            showAlbumsView = settings.showAlbumsView,
                            showArtistsView = settings.showArtistsView,
                            showFoldersView = settings.showFoldersView,
                            showHomePillLabels = settings.showHomePillLabels,
                            songSortOption = settings.songSortOption,
                            onSetSongSortOption = { settingsViewModel.setSongSortOption(it) },
                            defaultSongThumbnailIndex = settings.defaultSongThumbnailIndex,
                            customSongThumbnailUri = settings.customSongThumbnailUri,
                            defaultAlbumThumbnailIndex = settings.defaultAlbumThumbnailIndex,
                            customAlbumThumbnailUri = settings.customAlbumThumbnailUri,
                            defaultArtistThumbnailIndex = settings.defaultArtistThumbnailIndex,
                            customArtistThumbnailUri = settings.customArtistThumbnailUri,
                            pagedSongsFlow = libraryViewModel.pagedSongs,
                            onOpenChangelog = { showChangelogSheet = true }
                        )

                        MainTab.SEARCH -> SearchScreen(
                            query = searchQuery,
                            searchResults = searchResults,
                            lyricSnippetMap = lyricSnippetMap,
                            currentPlayingSongId = playerState.currentSong?.id,
                            playlists = playlists,
                            onQueryChange = { searchViewModel.updateQuery(it) },
                            onClearQuery = { searchViewModel.clearQuery() },
                            onSongClick = { song, filteredList -> playSongWithBehavior(song, filteredList) },
                            onAddToQueue = { song -> nowPlayingViewModel.addToQueue(song) },
                            onTogglePlaylist = { playlistId, songId, isChecked ->
                                if (isChecked) {
                                    playlistsViewModel.addSongToPlaylist(playlistId, songId)
                                } else {
                                    playlistsViewModel.removeSongFromPlaylist(playlistId, songId)
                                }
                            },
                            onCreatePlaylist = { name -> playlistsViewModel.createPlaylist(name) },
                            onDeleteSong = { song -> searchViewModel.deleteSong(song) },
                            materialDesignEnabled = settings.materialDesignEnabled,
                            defaultSongThumbnailIndex = settings.defaultSongThumbnailIndex,
                            customSongThumbnailUri = settings.customSongThumbnailUri
                        )

                        MainTab.PLAYLISTS -> PlaylistsScreen(
                            playlists = playlists,
                            favorites = favorites,
                            recentlyPlayed = recentlyPlayed,
                            mostPlayed = mostPlayed,
                            recentlyAdded = recentlyAdded,
                            allSongs = songs,
                            currentPlayingSongId = playerState.currentSong?.id,
                            onCreatePlaylist = { playlistsViewModel.createPlaylist(it) },
                            onAddSongToPlaylist = { playlistId, songId ->
                                playlistsViewModel.addSongToPlaylist(playlistId, songId)
                            },
                            onDeletePlaylist = { playlistId ->
                                playlistsViewModel.deletePlaylist(playlistId)
                            },
                            getSongsForPlaylist = { playlistId ->
                                playlistsViewModel.getSongsForPlaylist(playlistId)
                            },
                            getSongCountForPlaylist = { playlistId ->
                                playlistsViewModel.getSongCountForPlaylist(playlistId)
                            },
                            onSongClick = { song, list -> playSongWithBehavior(song, list) },
                            onPlayAll = { list -> playSongWithBehavior(list.first(), list) },
                            onShuffleAll = { list ->
                                val shuffled = list.shuffled()
                                if (shuffled.isNotEmpty()) {
                                    playSongWithBehavior(shuffled.first(), shuffled)
                                }
                            },
                            onReorderPlaylistSongs = { playlistId, list -> playlistsViewModel.reorderPlaylistSongs(playlistId, list) },
                            viewType = try {
                                LibraryViewType.valueOf(settings.playlistViewType)
                            } catch (_: Exception) {
                                LibraryViewType.LIST
                            },
                            onViewTypeChange = { settingsViewModel.setPlaylistViewType(it) },
                            materialDesignEnabled = settings.materialDesignEnabled,
                            handOrientation = settings.handOrientation,
                            isNowPlayingPillPresent = playerState.currentSong != null,
                            defaultSongThumbnailIndex = settings.defaultSongThumbnailIndex,
                            customSongThumbnailUri = settings.customSongThumbnailUri,
                            defaultAlbumThumbnailIndex = settings.defaultAlbumThumbnailIndex,
                            customAlbumThumbnailUri = settings.customAlbumThumbnailUri
                        )

                        MainTab.SETTINGS -> SettingsScreen(
                            settings = settings,
                            initialShowMusicScanPage = initialShowMusicScanPage,
                            isMiniPlayerVisible = activeOverlay == ScreenOverlay.NONE && playerState.currentSong != null,
                            songs = songs,
                            onSetTheme = { settingsViewModel.setTheme(it) },
                            onSetMatchAlbumColors = { settingsViewModel.setMatchAlbumColors(it) },
                            onSetGaplessPlayback = { settingsViewModel.setGaplessPlayback(it) },
                            onSetGaplessSeconds = { settingsViewModel.setGaplessSeconds(it) },
                            onSetHighResOutput = { settingsViewModel.setHighResOutput(it) },
                            onSetShowFormatBadges = { settingsViewModel.setShowFormatBadges(it) },
                            onSetExcludeHiddenFolders = { settingsViewModel.setExcludeHiddenFolders(it) },
                            onSetSongClickBehavior = { settingsViewModel.setSongClickBehavior(it) },
                            onSetDefaultThumbnailIndex = { settingsViewModel.setDefaultThumbnailIndex(it) },
                            onSetDefaultSongThumbnailIndex = { settingsViewModel.setDefaultSongThumbnailIndex(it) },
                            onSetResumePlaybackOnStart = { settingsViewModel.setResumePlaybackOnStart(it) },
                            onSetPauseOnAudioDisconnect = { settingsViewModel.setPauseOnAudioDisconnect(it) },
                            onSetPauseOnZeroVolume = { settingsViewModel.setPauseOnZeroVolume(it) },
                            onGenerateRandomTheme = { settingsViewModel.generateRandomVectorTheme() },
                            onAddSkippedFolder = { settingsViewModel.addSkippedFolder(it) },
                            onRemoveSkippedFolder = { settingsViewModel.removeSkippedFolder(it) },
                            onRemoveIncludedFolder = { settingsViewModel.removeIncludedFolder(it) },
                            onOpenEqualizer = { activeOverlay = ScreenOverlay.EQUALIZER },
                            onRescanMusic = { scanType -> settingsViewModel.rescanLibrary(scanType) },
                            onSetFilterShortTracks = { settingsViewModel.setFilterShortTracks(it) },
                            onSetVibrationEnabled = { settingsViewModel.setVibrationEnabled(it) },
                            onChooseScanFolder = onChooseFolder,
                            onChooseSkippedFolder = onChooseSkippedFolder,
                            onSetMaterialDesignEnabled = { settingsViewModel.setMaterialDesignEnabled(it) },
                            onSetMaterialYouEnabled = { settingsViewModel.setMaterialYouEnabled(it) },
                            onSetHighContrastTextEnabled = { settingsViewModel.setHighContrastTextEnabled(it) },
                            onSetCustomGradientColors = { primary, secondary -> settingsViewModel.setCustomGradientColors(primary, secondary) },
                            onSetIgnoreTracksSmallerThan1Mb = { settingsViewModel.setIgnoreTracksSmallerThan1Mb(it) },
                            onExportBackup = onExportBackup,
                            onRestoreBackup = onRestoreBackup,
                            onSetAutoBackupEnabled = { settingsViewModel.setAutoBackupEnabled(it) },
                            onSetAutoBackupFrequency = { settingsViewModel.setAutoBackupFrequency(it) },
                            onSetAutoBackupIncludePlaylists = { settingsViewModel.setAutoBackupIncludePlaylists(it) },
                            onSetAutoBackupIncludeSettings = { settingsViewModel.setAutoBackupIncludeSettings(it) },
                            onSetAutoBackupIncludePinned = { settingsViewModel.setAutoBackupIncludePinned(it) },
                            onSetUpdateNotificationsEnabled = { settingsViewModel.setUpdateNotificationsEnabled(it) },
                            onSetUpdateCheckFrequency = { settingsViewModel.setUpdateCheckFrequency(it) },
                            onSetGlassmorphicLevel = { settingsViewModel.setGlassmorphicLevel(it) },
                            onSetDefaultSleepTimerMinutes = { settingsViewModel.setDefaultSleepTimerMinutes(it) },
                            onSetStartDefaultTimerOnPlayback = { settingsViewModel.setStartDefaultTimerOnPlayback(it) },
                            onSetCustomSongThumbnailUri = { settingsViewModel.setCustomSongThumbnailUri(it) },
                            onSetCustomAlbumThumbnailUri = { settingsViewModel.setCustomAlbumThumbnailUri(it) },
                            onAddRecentAlbumThumbnail = { settingsViewModel.addRecentAlbumThumbnail(it) },
                            onSetCustomArtistThumbnailUri = { settingsViewModel.setCustomArtistThumbnailUri(it) },
                            onSetDefaultArtistThumbnailIndex = { settingsViewModel.setDefaultArtistThumbnailIndex(it) },
                            onAddRecentArtistThumbnail = { settingsViewModel.addRecentArtistThumbnail(it) },
                            onSetHighRefreshRate120HzEnabled = { settingsViewModel.setHighRefreshRate120HzEnabled(it) },
                            onSetPreventResumeIfAudioPlaying = { settingsViewModel.setPreventResumeIfAudioPlaying(it) },
                            onSetCreatePlaylistsFromM3u = { settingsViewModel.setCreatePlaylistsFromM3u(it) },
                            onSetShowAlbumsView = { settingsViewModel.setShowAlbumsView(it) },
                            onSetShowArtistsView = { settingsViewModel.setShowArtistsView(it) },
                            onSetShowFoldersView = { settingsViewModel.setShowFoldersView(it) },
                            onSetShowHomePillLabels = { settingsViewModel.setShowHomePillLabels(it) },
                            onSetSliderStyle = { settingsViewModel.setSliderStyle(it) },
                            onSetMiniPlayerSwipeGesturesEnabled = { settingsViewModel.setMiniPlayerSwipeGesturesEnabled(it) },
                            onSetVolumeGesturesEnabled = { settingsViewModel.setVolumeGesturesEnabled(it) },
                            onSetVolumeNormalizationEnabled = { settingsViewModel.setVolumeNormalizationEnabled(it) },
                            onSetReplayGainMode = { settingsViewModel.setReplayGainMode(it) },
                            onDeleteSongs = { songsToDelete -> libraryViewModel.deleteSongs(songsToDelete) },
                            onResetSettingsToDefaults = { settingsViewModel.resetSettingsToDefaults() },
                            onPurgeLibrary = {
                                settingsViewModel.purgeLibraryAndPlaylists { count ->
                                    android.widget.Toast.makeText(activityContext, "Purged $count missing tracks", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }

                // Floating Glass Pills (Mini Player pinned, Navigation Bar scroll-hiding)
                val isMiniPlayerVisible = activeOverlay == ScreenOverlay.NONE && playerState.currentSong != null
                val isNavPillVisible = activeOverlay == ScreenOverlay.NONE && isPillVisibleByScroll

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp)
                ) {
                    AnimatedVisibility(
                        visible = isMiniPlayerVisible,
                        enter = slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        ) { it } + fadeIn(animationSpec = tween(250)),
                        exit = slideOutVertically { it } + fadeOut(animationSpec = tween(200))
                    ) {
                        MiniPlayerPill(
                            song = playerState.currentSong,
                            isPlaying = playerState.isPlaying,
                            vibrationEnabled = settings.vibrationEnabled,
                            materialDesignEnabled = settings.materialDesignEnabled,
                            glassmorphicLevel = settings.glassmorphicLevel,
                            currentPositionMs = playerState.currentPositionMs,
                            totalDurationMs = playerState.totalDurationMs,
                            swipeGesturesEnabled = settings.miniPlayerSwipeGesturesEnabled,
                            defaultSongThumbnailIndex = settings.defaultSongThumbnailIndex,
                            customSongThumbnailUri = settings.customSongThumbnailUri,
                            onTogglePlayPause = { nowPlayingViewModel.togglePlayPause() },
                            onNextTrack = { nowPlayingViewModel.skipToNext() },
                            onPreviousTrack = { nowPlayingViewModel.skipToPrevious() },
                            isSleepTimerActive = playerState.isSleepTimerActive,
                            sleepTimerRemainingMs = playerState.sleepTimerRemainingMs,
                            onClick = { activeOverlay = ScreenOverlay.NOW_PLAYING },
                            onToggleFavorite = { nowPlayingViewModel.toggleFavorite() }
                        )
                    }

                    if (isMiniPlayerVisible && isNavPillVisible) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    AnimatedVisibility(
                        visible = isNavPillVisible,
                        enter = slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        ) { it } + fadeIn(animationSpec = tween(250)),
                        exit = slideOutVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) { it } + fadeOut(animationSpec = tween(250))
                    ) {
                        GlassNavigationBar(
                            selectedTab = selectedTab,
                            onTabSelected = { selectedTab = it },
                            vibrationEnabled = settings.vibrationEnabled,
                            materialDesignEnabled = settings.materialDesignEnabled,
                            glassmorphicLevel = settings.glassmorphicLevel,
                            showHomePillLabels = settings.showHomePillLabels
                        )
                    }
                }

                // Fullscreen Congratulation Banner on Initial Scan Completion (2 seconds with glassmorphic settings)
                CongratulationBanner(
                    visible = showCongratulationBanner,
                    onDismiss = { showCongratulationBanner = false },
                    glassmorphicLevel = settings.glassmorphicLevel,
                    materialDesignEnabled = settings.materialDesignEnabled,
                    modifier = Modifier.fillMaxSize()
                )

                if (showChangelogSheet) {
                    com.pixelpushers.sonixa.ui.components.ChangelogSheet(
                        onDismiss = { showChangelogSheet = false },
                        glassmorphicLevel = settings.glassmorphicLevel,
                        materialDesignEnabled = settings.materialDesignEnabled
                    )
                }

                // Fullscreen Overlays with Fast & Fluid Spring Transition on Minimize (Metrolist style)
                AnimatedVisibility(
                    visible = activeOverlay != ScreenOverlay.NONE,
                    enter = slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) { it } + scaleIn(
                        initialScale = 0.92f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + fadeIn(animationSpec = tween(180)),
                    exit = slideOutVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) { it } + scaleOut(
                        targetScale = 0.88f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeOut(animationSpec = tween(150)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (activeOverlay) {
                        ScreenOverlay.NOW_PLAYING -> NowPlayingScreen(
                            queue = playerState.queue,
                            currentIndex = playerState.currentIndex,
                            isPlaying = playerState.isPlaying,
                            currentPositionMs = playerState.currentPositionMs,
                            totalDurationMs = playerState.totalDurationMs,
                            isShuffleEnabled = playerState.isShuffleEnabled,
                            isRepeatEnabled = playerState.isRepeatEnabled,
                            repeatMode = playerState.repeatMode,
                            isSleepTimerActive = playerState.isSleepTimerActive,
                            sleepTimerRemainingMs = playerState.sleepTimerRemainingMs,
                            isEqualizerEnabled = eqState.isEnabled,
                            lyricsState = lyricsState,
                            onSaveLyrics = { id, text -> lyricsViewModel.saveLyrics(id, text) },
                            onSeekToLyric = { pos -> nowPlayingViewModel.seekTo(pos) },
                            onTogglePlayPause = { nowPlayingViewModel.togglePlayPause() },
                            onSeekTo = { nowPlayingViewModel.seekTo(it) },
                            onSkipToNext = { nowPlayingViewModel.skipToNext() },
                            onSkipToPrevious = { nowPlayingViewModel.skipToPrevious() },
                            onToggleFavorite = {
                                nowPlayingViewModel.toggleFavorite()
                                showOsd(if (playerState.currentSong?.isFavorite == true) "🤍 Removed from Favorites" else "❤️ Added to Favorites")
                            },
                            onToggleShuffle = {
                                nowPlayingViewModel.toggleShuffle()
                                showOsd(if (playerState.isShuffleEnabled) "🔀 Shuffle Disabled" else "🔀 Shuffle Enabled")
                            },
                            onToggleRepeat = {
                                nowPlayingViewModel.toggleRepeat()
                                showOsd(
                                    when (playerState.repeatMode) {
                                        com.pixelpushers.sonixa.ui.nowplaying.RepeatMode.OFF -> "🔁 Repeat All"
                                        com.pixelpushers.sonixa.ui.nowplaying.RepeatMode.ALL -> "🔂 Repeat One"
                                        else -> "➡️ Repeat Off"
                                    }
                                )
                            },
                            onOpenAddToPlaylist = { showAddToPlaylistSheet = true },
                            onSongSelected = { index ->
                                if (index in playerState.queue.indices) {
                                    nowPlayingViewModel.playSong(playerState.queue[index], playerState.queue)
                                }
                            },
                            onDismiss = { activeOverlay = ScreenOverlay.NONE },
                            onOpenEqualizer = { activeOverlay = ScreenOverlay.EQUALIZER },
                            onOpenSleepTimer = {
                                if (settings.defaultSleepTimerMinutes != 0) {
                                    if (playerState.isSleepTimerActive) {
                                        nowPlayingViewModel.stopSleepTimer()
                                    } else {
                                        nowPlayingViewModel.startSleepTimer(settings.defaultSleepTimerMinutes)
                                    }
                                } else {
                                    showSleepTimerSheet = true
                                }
                            },
                            onOpenLyrics = {
                                playerState.currentSong?.let { lyricsViewModel.loadLyricsForSong(it.id) }
                                activeOverlay = ScreenOverlay.LYRICS
                            },
                            onOpenQueue = { activeOverlay = ScreenOverlay.QUEUE },
                            materialDesignEnabled = settings.materialDesignEnabled,
                            defaultSongThumbnailIndex = settings.defaultSongThumbnailIndex,
                            customSongThumbnailUri = settings.customSongThumbnailUri,
                            sliderStyle = settings.sliderStyle,
                            volumeGesturesEnabled = settings.volumeGesturesEnabled
                        )

                        ScreenOverlay.LYRICS -> LyricsScreen(
                            song = playerState.currentSong,
                            uiState = lyricsState,
                            currentPositionMs = playerState.currentPositionMs,
                            onSeekTo = { nowPlayingViewModel.seekTo(it) },
                            onSaveLyrics = { id, text -> lyricsViewModel.saveLyrics(id, text) },
                            onBack = { activeOverlay = ScreenOverlay.NOW_PLAYING }
                        )

                        ScreenOverlay.EQUALIZER -> EqualizerScreen(
                            state = eqState,
                            onToggleEnabled = { equalizerViewModel.toggleEnabled(it) },
                            onBandLevelChange = { b, l -> equalizerViewModel.setBandLevel(b, l) },
                            onPresetSelect = { equalizerViewModel.selectPreset(it) },
                            onBassBoostChange = { equalizerViewModel.setBassBoost(it) },
                            onVirtualizerChange = { equalizerViewModel.setVirtualizer(it) },
                            onTransientBypassChange = { equalizerViewModel.setTransientBypass(it) },
                            onBack = { activeOverlay = ScreenOverlay.NOW_PLAYING },
                            glassmorphicLevel = settings.glassmorphicLevel,
                            materialDesignEnabled = settings.materialDesignEnabled,
                            handOrientation = settings.handOrientation
                        )

                        ScreenOverlay.QUEUE -> QueueScreen(
                            queue = playerState.queue,
                            currentIndex = playerState.currentIndex,
                            onSongSelect = { index ->
                                if (index in playerState.queue.indices) {
                                    nowPlayingViewModel.playSong(playerState.queue[index], playerState.queue)
                                }
                            },
                            onRemoveFromQueue = { nowPlayingViewModel.removeFromQueue(it) },
                            onClearQueue = { nowPlayingViewModel.clearQueue() },
                            onReorderQueue = { from, to -> nowPlayingViewModel.reorderQueue(from, to) },
                            onSaveQueueAsPlaylist = { name ->
                                playlistsViewModel.createPlaylistWithSongs(name, playerState.queue.map { it.id })
                            },
                            onBack = { activeOverlay = ScreenOverlay.NOW_PLAYING },
                            onBrowseLibrary = {
                                activeOverlay = ScreenOverlay.NONE
                                selectedTab = MainTab.LIBRARY
                            },
                            defaultSongThumbnailIndex = settings.defaultSongThumbnailIndex,
                            customSongThumbnailUri = settings.customSongThumbnailUri,
                            handOrientation = settings.handOrientation
                        )

                        ScreenOverlay.NONE -> {}
                    }
                }

                // Sleep Timer Sheet
                if (showSleepTimerSheet) {
                    SleepTimerSheet(
                        isTimerActive = playerState.isSleepTimerActive,
                        sleepTimerRemainingMs = playerState.sleepTimerRemainingMs,
                        defaultMinutes = settings.defaultSleepTimerMinutes,
                        onDismiss = { showSleepTimerSheet = false },
                        onStartTimer = { minutes ->
                            nowPlayingViewModel.startSleepTimer(minutes)
                        },
                        onStopTimer = {
                            nowPlayingViewModel.stopSleepTimer()
                        },
                        onOpenSettings = {
                            activeOverlay = ScreenOverlay.NONE
                            selectedTab = MainTab.SETTINGS
                        },
                        materialDesignEnabled = settings.materialDesignEnabled
                    )
                }

                // Add to Playlist Sheet
                if (showAddToPlaylistSheet) {
                    AddToPlaylistSheet(
                        playlists = playlists,
                        onTogglePlaylist = { playlistId, isChecked ->
                            playerState.currentSong?.let { song ->
                                if (isChecked) {
                                    playlistsViewModel.addSongToPlaylist(playlistId, song.id)
                                }
                            }
                        },
                        onCreateNewPlaylist = { name ->
                            playlistsViewModel.createPlaylist(name)
                        },
                        onDismiss = { showAddToPlaylistSheet = false }
                    )
                }

                // Global Glassmorphic OSD HUD Pill
                androidx.compose.animation.AnimatedVisibility(
                    visible = osdMessage != null,
                    enter = fadeIn(animationSpec = tween(150)) + scaleIn(initialScale = 0.85f, animationSpec = tween(150)),
                    exit = fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 0.85f, animationSpec = tween(300)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 140.dp)
                ) {
                    osdMessage?.let { text ->
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = Color.Black.copy(alpha = 0.82f),
                            shadowElevation = 12.dp,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        text.contains("Favorite", true) -> Icons.Default.Favorite
                                        text.contains("Shuffle", true) -> Icons.Default.Shuffle
                                        text.contains("Repeat", true) -> Icons.Default.Repeat
                                        text.contains("Playlist", true) -> Icons.AutoMirrored.Filled.PlaylistAdd
                                        else -> Icons.Default.Info
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = text,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun apply120HzMode(window: android.view.Window, enabled: Boolean) {
    try {
        if (enabled) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                val display = window.context.display
                val mode120 = display?.supportedModes?.firstOrNull { it.refreshRate >= 119f }
                if (mode120 != null) {
                    val params = window.attributes
                    params.preferredDisplayModeId = mode120.modeId
                    window.attributes = params
                }
            } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                val params = window.attributes
                params.preferredRefreshRate = 120f
                window.attributes = params
            }
        } else {
            val params = window.attributes
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                params.preferredDisplayModeId = 0
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                params.preferredRefreshRate = 0f
            }
            window.attributes = params
        }
    } catch (_: Exception) {}
}
