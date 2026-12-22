package com.pixelpushers.sonixa.ui.library

import androidx.activity.compose.BackHandler
import androidx.compose.ui.draw.alpha
import com.pixelpushers.sonixa.ui.components.DefaultSongPlaceholder
import com.pixelpushers.sonixa.ui.components.DefaultAlbumArtPlaceholder
import com.pixelpushers.sonixa.ui.components.DefaultArtistPlaceholder
import java.util.HashSet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pixelpushers.sonixa.R
import com.pixelpushers.sonixa.data.preferences.HandOrientation
import com.pixelpushers.sonixa.data.local.entity.PlaylistEntity
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.data.repository.AppNotification
import com.pixelpushers.sonixa.data.repository.NotificationCategory
import com.pixelpushers.sonixa.ui.components.formatFolderNameAndPath
import com.pixelpushers.sonixa.ui.playlists.AddToPlaylistSheet
import com.pixelpushers.sonixa.ui.theme.SonixaTheme
import java.io.File

enum class LibraryViewType {
    LIST, GRID
}

@Composable
fun LibraryScreen(
    songs: List<SongEntity>,
    currentPlayingSongId: Long?,
    notifications: List<AppNotification>,
    playlists: List<PlaylistEntity> = emptyList(),
    onSongClick: (SongEntity, List<SongEntity>) -> Unit,
    onPlayAll: (List<SongEntity>) -> Unit,
    onShuffleAll: (List<SongEntity>) -> Unit,
    onClearNotifications: () -> Unit,
    modifier: Modifier = Modifier,
    onBulkDeleteSongs: (List<SongEntity>) -> Unit = {},
    onBulkAddToPlaylist: (playlistId: Long, songIds: List<Long>) -> Unit = { _, _ -> },
    onCreatePlaylist: (String) -> Unit = {},
    isNowPlayingPillPresent: Boolean = false,
    onRescanMusic: () -> Unit = {},
    onChooseFolders: () -> Unit = {},
    pinnedAlbums: Set<String> = emptySet(),
    pinnedArtists: Set<String> = emptySet(),
    pinnedFolders: Set<String> = emptySet(),
    onTogglePinAlbum: (String) -> Unit = {},
    onTogglePinArtist: (String) -> Unit = {},
    onTogglePinFolder: (String) -> Unit = {},
    viewType: LibraryViewType = LibraryViewType.LIST,
    onViewTypeChange: (LibraryViewType) -> Unit = {},
    materialDesignEnabled: Boolean = true,
    handOrientation: HandOrientation = HandOrientation.RIGHT,
    isSetupCompleted: Boolean = true,
    onResumeSetup: () -> Unit = {},
    showAlbumsView: Boolean = true,
    showArtistsView: Boolean = true,
    showFoldersView: Boolean = true,
    showHomePillLabels: Boolean = true,
    songSortOption: com.pixelpushers.sonixa.data.preferences.SongSortOption = com.pixelpushers.sonixa.data.preferences.SongSortOption.TITLE_ASC,
    onSetSongSortOption: (com.pixelpushers.sonixa.data.preferences.SongSortOption) -> Unit = {},
    defaultSongThumbnailIndex: Int = 0,
    customSongThumbnailUri: String? = null,
    defaultAlbumThumbnailIndex: Int = 0,
    customAlbumThumbnailUri: String? = null,
    defaultArtistThumbnailIndex: Int = 0,
    customArtistThumbnailUri: String? = null,
    pagedSongsFlow: Flow<PagingData<SongEntity>> = emptyFlow(),
    onOpenChangelog: (() -> Unit)? = null
) {
    val visibleSections = remember(showAlbumsView, showArtistsView, showFoldersView) {
        LibrarySection.entries.filter { section ->
            when (section) {
                LibrarySection.SONGS -> true
                LibrarySection.ALBUMS -> showAlbumsView
                LibrarySection.ARTISTS -> showArtistsView
                LibrarySection.FOLDERS -> showFoldersView
            }
        }
    }

    var selectedSection by remember { mutableStateOf(visibleSections.firstOrNull() ?: LibrarySection.SONGS) }

    LaunchedEffect(visibleSections) {
        if (selectedSection !in visibleSections) {
            selectedSection = visibleSections.firstOrNull() ?: LibrarySection.SONGS
        }
    }

    var selectedAlbumName by remember { mutableStateOf<String?>(null) }
    var selectedArtistName by remember { mutableStateOf<String?>(null) }
    var selectedFolderPath by remember { mutableStateOf<String?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    if (selectedAlbumName != null) {
        BackHandler { selectedAlbumName = null }
    }
    if (selectedArtistName != null) {
        BackHandler { selectedArtistName = null }
    }
    if (selectedFolderPath != null) {
        BackHandler { selectedFolderPath = null }
    }

    var showSortOptionSheet by rememberSaveable { mutableStateOf(false) }

    val sortedSongs = remember(songs, songSortOption) {
        when (songSortOption) {
            com.pixelpushers.sonixa.data.preferences.SongSortOption.TITLE_ASC -> songs.sortedBy { it.title.lowercase() }
            com.pixelpushers.sonixa.data.preferences.SongSortOption.ARTIST_ASC -> songs.sortedBy { it.artist.lowercase() }
            com.pixelpushers.sonixa.data.preferences.SongSortOption.ALBUM_ASC -> songs.sortedBy { it.album.lowercase() }
            com.pixelpushers.sonixa.data.preferences.SongSortOption.DATE_ADDED_DESC -> songs.sortedByDescending { it.id }
        }
    }

    val libraryViewType = viewType
    val songsListState = rememberLazyListState()
    val songsGridState = rememberLazyGridState()
    val albumsListState = rememberLazyListState()
    val albumsGridState = rememberLazyGridState()
    val artistsListState = rememberLazyListState()
    val artistsGridState = rememberLazyGridState()
    val foldersListState = rememberLazyListState()
    val foldersGridState = rememberLazyGridState()

    val albums = remember(songs, pinnedAlbums) {
        songs.groupBy { it.album }
            .map { (albumName, list) ->
                AlbumItem(
                    albumName = albumName,
                    artistName = list.firstOrNull()?.artist ?: "Unknown Artist",
                    albumId = list.firstOrNull()?.albumId ?: 0L,
                    artworkUri = list.firstOrNull()?.artworkUri,
                    songCount = list.size
                )
            }
            .sortedWith(
                compareByDescending<AlbumItem> { pinnedAlbums.contains(it.albumName) }
                    .thenBy { it.albumName }
            )
    }

    val artists = remember(songs, pinnedArtists) {
        songs.groupBy { it.artist }
            .map { (artistName, list) ->
                ArtistItem(
                    artistName = artistName,
                    songCount = list.size,
                    albumCount = list.map { it.album }.distinct().size
                )
            }
            .sortedWith(
                compareByDescending<ArtistItem> { pinnedArtists.contains(it.artistName) }
                    .thenBy { it.artistName }
            )
    }

    val isScrolled by remember(selectedSection, libraryViewType) {
        derivedStateOf {
            when (selectedSection) {
                LibrarySection.SONGS -> if (libraryViewType == LibraryViewType.LIST) songsListState.firstVisibleItemIndex > 0 || songsListState.firstVisibleItemScrollOffset > 30 else songsGridState.firstVisibleItemIndex > 0 || songsGridState.firstVisibleItemScrollOffset > 30
                LibrarySection.ALBUMS -> if (libraryViewType == LibraryViewType.LIST) albumsListState.firstVisibleItemIndex > 0 || albumsListState.firstVisibleItemScrollOffset > 30 else albumsGridState.firstVisibleItemIndex > 0 || albumsGridState.firstVisibleItemScrollOffset > 30
                LibrarySection.ARTISTS -> if (libraryViewType == LibraryViewType.LIST) artistsListState.firstVisibleItemIndex > 0 || artistsListState.firstVisibleItemScrollOffset > 30 else artistsGridState.firstVisibleItemIndex > 0 || artistsGridState.firstVisibleItemScrollOffset > 30
                LibrarySection.FOLDERS -> if (libraryViewType == LibraryViewType.LIST) foldersListState.firstVisibleItemIndex > 0 || foldersListState.firstVisibleItemScrollOffset > 30 else foldersGridState.firstVisibleItemIndex > 0 || foldersGridState.firstVisibleItemScrollOffset > 30
            }
        }
    }

    var isBulkSelectActive by remember { mutableStateOf(false) }
    var selectedSongIds by remember { mutableStateOf(setOf<Long>()) }

    var showBulkPlaylistSheet by remember { mutableStateOf(false) }
    var showBulkDeleteDialog by remember { mutableStateOf(false) }

    val toggleSelectSong: (Long) -> Unit = { id ->
        selectedSongIds = if (selectedSongIds.contains(id)) {
            selectedSongIds - id
        } else {
            selectedSongIds + id
        }
    }

    var dragOffset by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(selectedSection) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, dragAmount ->
                        dragOffset += dragAmount
                    },
                    onDragEnd = {
                        val threshold = 40f
                        val currentIdx = visibleSections.indexOf(selectedSection)
                        if (currentIdx != -1) {
                            if (dragOffset < -threshold) {
                                // Swipe Left -> next section
                                val nextIdx = (currentIdx + 1).coerceAtMost(visibleSections.size - 1)
                                selectedSection = visibleSections[nextIdx]
                                selectedAlbumName = null
                                selectedArtistName = null
                                selectedFolderPath = null
                            } else if (dragOffset > threshold) {
                                // Swipe Right -> previous section
                                val prevIdx = (currentIdx - 1).coerceAtLeast(0)
                                selectedSection = visibleSections[prevIdx]
                                selectedAlbumName = null
                                selectedArtistName = null
                                selectedFolderPath = null
                            }
                        }
                        dragOffset = 0f
                    },
                    onDragCancel = {
                        dragOffset = 0f
                    }
                )
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Music Library",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = true,
                        onClick = { showSortOptionSheet = true },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${songSortOption.badge} ${songSortOption.title}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Change Sort Order",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )

                    NotificationBell(
                        unreadCount = notifications.size,
                        onClick = { showNotificationsSheet = true }
                    )
                }
            }

            if (!isSetupCompleted) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Setup is incomplete",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Complete setup to enable custom scan filters and folders.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = onResumeSetup,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Resume", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (isSetupCompleted) {
                // Section Filter Row / Connected Button Group
                if (materialDesignEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        visibleSections.forEachIndexed { index, section ->
                            val isSelected = selectedSection == section
                            val pillBgColor by animateColorAsState(
                                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                                label = "pill_bg_color"
                            )
                            val pillTextColor by animateColorAsState(
                                targetValue = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                label = "pill_text_color"
                            )
                            val shape = when (index) {
                                0 -> RoundedCornerShape(topStart = 19.dp, bottomStart = 19.dp, topEnd = 6.dp, bottomEnd = 6.dp)
                                visibleSections.size - 1 -> RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 19.dp, bottomEnd = 19.dp)
                                else -> RoundedCornerShape(6.dp)
                            }

                            val sectionIcon = when (section) {
                                LibrarySection.SONGS -> Icons.Default.LibraryMusic
                                LibrarySection.ARTISTS -> Icons.Default.Person
                                LibrarySection.ALBUMS -> Icons.Default.Album
                                LibrarySection.FOLDERS -> Icons.Default.Folder
                            }

                            val sectionName = when (section) {
                                LibrarySection.SONGS -> "Songs"
                                LibrarySection.ARTISTS -> "Artists"
                                LibrarySection.ALBUMS -> "Albums"
                                LibrarySection.FOLDERS -> "Folders"
                            }

                            val isSingleChip = visibleSections.size <= 1
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .fillMaxHeight()
                                    .clip(shape)
                                    .background(pillBgColor)
                                    .alpha(if (isSingleChip) 0.6f else 1f)
                                    .semantics {
                                        if (!showHomePillLabels) {
                                            contentDescription = sectionName
                                        }
                                    }
                                    .then(
                                        if (!isSingleChip) {
                                            Modifier.clickable {
                                                selectedSection = section
                                                selectedAlbumName = null
                                                selectedArtistName = null
                                                selectedFolderPath = null
                                                if (section != LibrarySection.SONGS) {
                                                    isBulkSelectActive = false
                                                    selectedSongIds = emptySet()
                                                }
                                            }
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    val iconSize = if (showHomePillLabels) 14.dp else 20.dp
                                    val context = LocalContext.current
                                    Icon(
                                        imageVector = sectionIcon,
                                        contentDescription = sectionName,
                                        tint = pillTextColor,
                                        modifier = Modifier
                                            .size(iconSize)
                                            .pointerInput(sectionName, isSingleChip) {
                                                if (!isSingleChip) {
                                                    detectTapGestures(
                                                        onTap = {
                                                            selectedSection = section
                                                            selectedAlbumName = null
                                                            selectedArtistName = null
                                                            selectedFolderPath = null
                                                            if (section != LibrarySection.SONGS) {
                                                                isBulkSelectActive = false
                                                                selectedSongIds = emptySet()
                                                            }
                                                        },
                                                        onLongPress = {
                                                            android.widget.Toast.makeText(context, sectionName, android.widget.Toast.LENGTH_SHORT).show()
                                                        }
                                                    )
                                                }
                                            }
                                    )
                                    if (showHomePillLabels) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = sectionName,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = pillTextColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        visibleSections.forEach { section ->
                            val isSelected = selectedSection == section
                            val sectionName = when (section) {
                                LibrarySection.SONGS -> "Songs"
                                LibrarySection.ARTISTS -> "Artists"
                                LibrarySection.ALBUMS -> "Albums"
                                LibrarySection.FOLDERS -> "Folders"
                            }
                            val sectionIcon = when (section) {
                                LibrarySection.SONGS -> Icons.Default.LibraryMusic
                                LibrarySection.ARTISTS -> Icons.Default.Person
                                LibrarySection.ALBUMS -> Icons.Default.Album
                                LibrarySection.FOLDERS -> Icons.Default.Folder
                            }
                            FilterChip(
                                selected = isSelected,
                                enabled = visibleSections.size > 1,
                                onClick = {
                                    if (visibleSections.size > 1) {
                                        selectedSection = section
                                        selectedAlbumName = null
                                        selectedArtistName = null
                                        selectedFolderPath = null
                                        if (section != LibrarySection.SONGS) {
                                            isBulkSelectActive = false
                                            selectedSongIds = emptySet()
                                        }
                                    }
                                },
                                label = {
                                    if (showHomePillLabels) {
                                        Text(sectionName)
                                    } else {
                                        val context = LocalContext.current
                                        Icon(
                                            imageVector = sectionIcon,
                                            contentDescription = sectionName,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .pointerInput(sectionName) {
                                                    detectTapGestures(
                                                        onTap = {
                                                            if (visibleSections.size > 1) {
                                                                selectedSection = section
                                                                selectedAlbumName = null
                                                                selectedArtistName = null
                                                                selectedFolderPath = null
                                                                if (section != LibrarySection.SONGS) {
                                                                    isBulkSelectActive = false
                                                                    selectedSongIds = emptySet()
                                                                }
                                                            }
                                                        },
                                                        onLongPress = {
                                                            android.widget.Toast.makeText(context, sectionName, android.widget.Toast.LENGTH_SHORT).show()
                                                        }
                                                    )
                                                }
                                        )
                                    }
                                },
                                modifier = Modifier.semantics {
                                    if (!showHomePillLabels) {
                                        contentDescription = sectionName
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.Black,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Control Bar beneath the pills (View Type on Left, Count in Middle, Bulk Select on Right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // View Type Options (List View vs Grid View) - LEFT
                    if (materialDesignEnabled) {
                        Box(
                            modifier = Modifier
                                .width(134.dp)
                                .height(38.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                .padding(3.dp)
                        ) {
                            val isGrid = libraryViewType == LibraryViewType.GRID
                            val indicatorOffset by animateDpAsState(
                                targetValue = if (isGrid) 64.dp else 0.dp,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "view_selector_offset"
                            )

                            // Sliding Animated Pill Indicator Background
                            Box(
                                modifier = Modifier
                                    .offset(x = indicatorOffset)
                                    .width(64.dp)
                                    .fillMaxHeight()
                                    .clip(
                                        if (isGrid) RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 16.dp, bottomEnd = 16.dp)
                                        else RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, topEnd = 6.dp, bottomEnd = 6.dp)
                                    )
                                    .background(MaterialTheme.colorScheme.primary)
                            )

                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val listSelected = libraryViewType == LibraryViewType.LIST
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, topEnd = 6.dp, bottomEnd = 6.dp))
                                        .clickable { onViewTypeChange(LibraryViewType.LIST) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ViewList,
                                        contentDescription = "List View",
                                        tint = if (listSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                val gridSelected = libraryViewType == LibraryViewType.GRID
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 16.dp, bottomEnd = 16.dp))
                                        .clickable { onViewTypeChange(LibraryViewType.GRID) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.GridView,
                                        contentDescription = "Grid View",
                                        tint = if (gridSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (libraryViewType == LibraryViewType.LIST) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable { onViewTypeChange(LibraryViewType.LIST) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ViewList,
                                    contentDescription = "List View",
                                    tint = if (libraryViewType == LibraryViewType.LIST) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (libraryViewType == LibraryViewType.GRID) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable { onViewTypeChange(LibraryViewType.GRID) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GridView,
                                    contentDescription = "Grid View",
                                    tint = if (libraryViewType == LibraryViewType.GRID) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Middle: Count / Number
                    val itemCount = remember(selectedSection, songs) {
                        when (selectedSection) {
                            LibrarySection.SONGS -> songs.size
                            LibrarySection.ALBUMS -> songs.groupBy { it.album }.size
                            LibrarySection.ARTISTS -> songs.groupBy { it.artist }.size
                            LibrarySection.FOLDERS -> songs.groupBy { it.folderPath }.size
                        }
                    }
                    val itemLabel = remember(selectedSection, itemCount) {
                        when (selectedSection) {
                            LibrarySection.SONGS -> if (itemCount == 1) "1 song" else "$itemCount songs"
                            LibrarySection.ALBUMS -> if (itemCount == 1) "1 album" else "$itemCount albums"
                            LibrarySection.ARTISTS -> if (itemCount == 1) "1 artist" else "$itemCount artists"
                            LibrarySection.FOLDERS -> if (itemCount == 1) "1 folder" else "$itemCount folders"
                        }
                    }

                    Text(
                        text = itemLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    // Bulk Select / Select All Trigger - RIGHT (Songs section only)
                    if (selectedSection == LibrarySection.SONGS) {
                        val allSelected = songs.isNotEmpty() && selectedSongIds.size == songs.size
                        val buttonText = if (!isBulkSelectActive) "Bulk Select" else if (allSelected) "Deselect All" else "Select All"

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isBulkSelectActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable {
                                    if (!isBulkSelectActive) {
                                        isBulkSelectActive = true
                                    } else {
                                        if (allSelected) {
                                            selectedSongIds = emptySet()
                                        } else {
                                            selectedSongIds = songs.map { it.id }.toSet()
                                        }
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isBulkSelectActive) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.PlaylistAddCheck,
                                contentDescription = buttonText,
                                tint = if (isBulkSelectActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = buttonText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isBulkSelectActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(100.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Main Content by Section & View Type
            when (selectedSection) {
                LibrarySection.SONGS -> {
                    if (libraryViewType == LibraryViewType.LIST) {
                        val pagedSongsItems = pagedSongsFlow.collectAsLazyPagingItems()
                        SongsListPaging(
                            pagedSongs = pagedSongsItems,
                            currentPlayingSongId = currentPlayingSongId,
                            isSelectable = isBulkSelectActive,
                            selectedSongIds = selectedSongIds,
                            onSelectToggle = toggleSelectSong,
                            onSongClick = { song -> onSongClick(song, sortedSongs) },
                            onRescanMusic = onRescanMusic,
                            onChooseFolders = onChooseFolders,
                            defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                            customSongThumbnailUri = customSongThumbnailUri,
                            listState = songsListState
                        )
                    } else {
                        SongsGrid(
                            songs = sortedSongs,
                            currentPlayingSongId = currentPlayingSongId,
                            isSelectable = isBulkSelectActive,
                            selectedSongIds = selectedSongIds,
                            onSelectToggle = toggleSelectSong,
                            onSongClick = { song -> onSongClick(song, sortedSongs) },
                            onRescanMusic = onRescanMusic,
                            onChooseFolders = onChooseFolders,
                            defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                            customSongThumbnailUri = customSongThumbnailUri,
                            gridState = songsGridState
                        )
                    }
                }

                LibrarySection.ALBUMS -> {
                    if (libraryViewType == LibraryViewType.GRID) {
                        AlbumsGrid(
                            songs = songs,
                            pinnedAlbums = pinnedAlbums,
                            onTogglePin = onTogglePinAlbum,
                            onAlbumClick = { albumName -> selectedAlbumName = albumName },
                            defaultAlbumThumbnailIndex = defaultAlbumThumbnailIndex,
                            customAlbumThumbnailUri = customAlbumThumbnailUri,
                            gridState = albumsGridState,
                            albums = albums
                        )
                    } else {
                        AlbumsList(
                            songs = songs,
                            pinnedAlbums = pinnedAlbums,
                            onTogglePin = onTogglePinAlbum,
                            onAlbumClick = { albumName -> selectedAlbumName = albumName },
                            defaultAlbumThumbnailIndex = defaultAlbumThumbnailIndex,
                            customAlbumThumbnailUri = customAlbumThumbnailUri,
                            listState = albumsListState,
                            albums = albums
                        )
                    }
                }

                LibrarySection.ARTISTS -> {
                    if (libraryViewType == LibraryViewType.LIST) {
                        ArtistsList(
                            songs = songs,
                            pinnedArtists = pinnedArtists,
                            onTogglePin = onTogglePinArtist,
                            onArtistClick = { selectedArtistName = it },
                            materialDesignEnabled = materialDesignEnabled,
                            defaultArtistThumbnailIndex = defaultArtistThumbnailIndex,
                            customArtistThumbnailUri = customArtistThumbnailUri,
                            listState = artistsListState,
                            artists = artists
                        )
                    } else {
                        ArtistsGrid(
                            songs = songs,
                            pinnedArtists = pinnedArtists,
                            onTogglePin = onTogglePinArtist,
                            onArtistClick = { selectedArtistName = it },
                            materialDesignEnabled = materialDesignEnabled,
                            defaultArtistThumbnailIndex = defaultArtistThumbnailIndex,
                            customArtistThumbnailUri = customArtistThumbnailUri,
                            gridState = artistsGridState,
                            artists = artists
                        )
                    }
                }

                LibrarySection.FOLDERS -> {
                    if (libraryViewType == LibraryViewType.LIST) {
                        FoldersList(
                            songs = songs,
                            pinnedFolders = pinnedFolders,
                            onTogglePin = onTogglePinFolder,
                            onFolderClick = { selectedFolderPath = it },
                            listState = foldersListState
                        )
                    } else {
                        FoldersGrid(
                            songs = songs,
                            pinnedFolders = pinnedFolders,
                            onTogglePin = onTogglePinFolder,
                            onFolderClick = { selectedFolderPath = it },
                            gridState = foldersGridState
                        )
                    }
                }
            }
        }

        val hasNowPlayingPill = isNowPlayingPillPresent || currentPlayingSongId != null
        val bulkActionBottomPadding = if (hasNowPlayingPill) 168.dp else 90.dp

        // Floating Bulk Options Side/Bottom Footer
        AnimatedVisibility(
            visible = isBulkSelectActive && selectedSection == LibrarySection.SONGS,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bulkActionBottomPadding, start = 16.dp, end = 16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${selectedSongIds.size} Selected",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (selectedSongIds.isEmpty()) "Tap songs to select" else "Choose action",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (selectedSongIds.isNotEmpty()) {
                                    showBulkPlaylistSheet = true
                                }
                            },
                            enabled = selectedSongIds.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                                contentDescription = "Add to playlist",
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add to Playlist", fontSize = 13.sp, color = Color.Black)
                        }

                        IconButton(
                            onClick = {
                                if (selectedSongIds.isNotEmpty()) {
                                    showBulkDeleteDialog = true
                                }
                            },
                            enabled = selectedSongIds.isNotEmpty()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete selected",
                                tint = if (selectedSongIds.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = {
                                isBulkSelectActive = false
                                selectedSongIds = emptySet()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancel bulk select",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Album Detail View overlay
        AnimatedContent(
            targetState = selectedAlbumName,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()).togetherWith(slideOutHorizontally { it } + fadeOut())
            },
            label = "album_detail_transition"
        ) { albumName ->
            if (albumName != null) {
                val albumSongs = remember(albumName, songs) { songs.filter { it.album == albumName } }
                val firstSong = albumSongs.firstOrNull()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .clickable { }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                    ) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "← Back",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { selectedAlbumName = null }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            var isError by remember(firstSong?.artworkUri) { mutableStateOf(false) }
                            if (!firstSong?.artworkUri.isNullOrBlank() && !isError) {
                                AsyncImage(
                                    model = firstSong?.artworkUri,
                                    contentDescription = albumName,
                                    contentScale = ContentScale.Crop,
                                    onError = { isError = true },
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                )
                            } else {
                                DefaultAlbumArtPlaceholder(
                                    styleIndex = defaultAlbumThumbnailIndex,
                                    customUri = customAlbumThumbnailUri,
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(RoundedCornerShape(16.dp)),
                                    iconSize = 40.dp
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = albumName,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = firstSong?.artist ?: "Unknown Artist",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${albumSongs.size} songs",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { onPlayAll(albumSongs) },
                                enabled = albumSongs.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Black)
                                Spacer(Modifier.width(8.dp))
                                Text("Play", color = Color.Black)
                            }

                            Button(
                                onClick = { onShuffleAll(albumSongs) },
                                enabled = albumSongs.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Shuffle, contentDescription = "Shuffle", tint = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.width(8.dp))
                                Text("Shuffle", color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 140.dp)
                        ) {
                            items(albumSongs, key = { it.id }) { song ->
                                SongRowItem(
                                    song = song,
                                    isPlaying = song.id == currentPlayingSongId,
                                    defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                                    customSongThumbnailUri = customSongThumbnailUri,
                                    onClick = { onSongClick(song, albumSongs) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Artist Detail View overlay
        AnimatedContent(
            targetState = selectedArtistName,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()).togetherWith(slideOutHorizontally { it } + fadeOut())
            },
            label = "artist_detail_transition"
        ) { artistName ->
            if (artistName != null) {
                val artistSongs = remember(artistName, songs) { songs.filter { it.artist == artistName } }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .clickable { }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                    ) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "← Back",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { selectedArtistName = null }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val artistSong = artistSongs.firstOrNull { !it.artworkUri.isNullOrBlank() } ?: artistSongs.firstOrNull()
                            var isError by remember(artistSong?.artworkUri) { mutableStateOf(false) }
                            if (!artistSong?.artworkUri.isNullOrBlank() && !isError) {
                                AsyncImage(
                                    model = artistSong?.artworkUri,
                                    contentDescription = artistName,
                                    contentScale = ContentScale.Crop,
                                    onError = { isError = true },
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                )
                            } else {
                                DefaultArtistPlaceholder(
                                    styleIndex = defaultArtistThumbnailIndex,
                                    customUri = customArtistThumbnailUri,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape),
                                    iconSize = 36.dp
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = artistName,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${artistSongs.size} songs",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { onPlayAll(artistSongs) },
                                enabled = artistSongs.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Black)
                                Spacer(Modifier.width(8.dp))
                                Text("Play", color = Color.Black)
                            }

                            Button(
                                onClick = { onShuffleAll(artistSongs) },
                                enabled = artistSongs.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Shuffle, contentDescription = "Shuffle", tint = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.width(8.dp))
                                Text("Shuffle", color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 140.dp)
                        ) {
                            items(artistSongs, key = { it.id }) { song ->
                                SongRowItem(
                                    song = song,
                                    isPlaying = song.id == currentPlayingSongId,
                                    defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                                    customSongThumbnailUri = customSongThumbnailUri,
                                    onClick = { onSongClick(song, artistSongs) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Folder Detail View overlay
        AnimatedContent(
            targetState = selectedFolderPath,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()).togetherWith(slideOutHorizontally { it } + fadeOut())
            },
            label = "folder_detail_transition"
        ) { folderPath ->
            if (folderPath != null) {
                val folderSongs = remember(folderPath, songs) { songs.filter { it.folderPath == folderPath } }
                val (folderName, displayPath) = remember(folderPath) { formatFolderNameAndPath(folderPath) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .clickable { }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                    ) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "← Back",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { selectedFolderPath = null }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = folderName,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(40.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = folderName,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = displayPath,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${folderSongs.size} songs",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { onPlayAll(folderSongs) },
                                enabled = folderSongs.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Black)
                                Spacer(Modifier.width(8.dp))
                                Text("Play", color = Color.Black)
                            }

                            Button(
                                onClick = { onShuffleAll(folderSongs) },
                                enabled = folderSongs.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Shuffle, contentDescription = "Shuffle", tint = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.width(8.dp))
                                Text("Shuffle", color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 140.dp)
                        ) {
                            items(folderSongs, key = { it.id }) { song ->
                                SongRowItem(
                                    song = song,
                                    isPlaying = song.id == currentPlayingSongId,
                                    onClick = { onSongClick(song, folderSongs) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bulk Add to Playlist Sheet
        if (showBulkPlaylistSheet) {
            AddToPlaylistSheet(
                playlists = playlists,
                onTogglePlaylist = { playlistId, isChecked ->
                    if (isChecked) {
                        onBulkAddToPlaylist(playlistId, selectedSongIds.toList())
                    }
                },
                onCreateNewPlaylist = { name -> onCreatePlaylist(name) },
                onDismiss = {
                    showBulkPlaylistSheet = false
                    isBulkSelectActive = false
                    selectedSongIds = emptySet()
                }
            )
        }

        // Bulk Delete Dialog
        if (showBulkDeleteDialog) {
            val selectedSongsList = remember(selectedSongIds, songs) {
                songs.filter { selectedSongIds.contains(it.id) }
            }
            DeleteBulkSongsDialog(
                count = selectedSongIds.size,
                onConfirm = {
                    onBulkDeleteSongs(selectedSongsList)
                    showBulkDeleteDialog = false
                    isBulkSelectActive = false
                    selectedSongIds = emptySet()
                },
                onDismiss = { showBulkDeleteDialog = false }
            )
        }

        // Notifications Sheet
        if (showNotificationsSheet) {
            NotificationsSheet(
                notifications = notifications,
                onClear = onClearNotifications,
                onOpenChangelog = {
                    showNotificationsSheet = false
                    onOpenChangelog?.invoke()
                },
                onDismiss = { showNotificationsSheet = false },
                materialDesignEnabled = materialDesignEnabled
            )
        }

        // Floating "Shuffle All" FAB for Songs List
        val fabAlignment = if (handOrientation == HandOrientation.LEFT) Alignment.BottomStart else Alignment.BottomEnd
        val isSongsSection = selectedSection == LibrarySection.SONGS && songs.isNotEmpty() && selectedAlbumName == null && selectedArtistName == null && selectedFolderPath == null && !isBulkSelectActive
        val fabBottomPadding = if (isNowPlayingPillPresent) 176.dp else 104.dp
        val fabPadding = if (handOrientation == HandOrientation.LEFT) Modifier.padding(start = 20.dp, bottom = fabBottomPadding) else Modifier.padding(end = 20.dp, bottom = fabBottomPadding)

        val isFabExpanded by remember {
            derivedStateOf {
                if (libraryViewType == LibraryViewType.LIST) {
                    songsListState.firstVisibleItemIndex == 0 && songsListState.firstVisibleItemScrollOffset < 100
                } else {
                    songsGridState.firstVisibleItemIndex == 0 && songsGridState.firstVisibleItemScrollOffset < 100
                }
            }
        }

        AnimatedVisibility(
            visible = isSongsSection,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(fabAlignment)
                .then(fabPadding)
        ) {
            val onClickShuffle = {
                val shuffled = songs.shuffled()
                if (shuffled.isNotEmpty()) {
                    onShuffleAll(shuffled)
                }
            }

            if (materialDesignEnabled) {
                FloatingActionButton(
                    onClick = onClickShuffle,
                    shape = RoundedCornerShape(24.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.Black,
                    elevation = FloatingActionButtonDefaults.elevation(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = if (isFabExpanded) 16.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = "Shuffle All",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                        AnimatedVisibility(visible = isFabExpanded) {
                            Row {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Shuffle All",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .shadow(8.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable { onClickShuffle() }
                        .padding(horizontal = if (isFabExpanded) 16.dp else 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = "Shuffle All",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                        AnimatedVisibility(visible = isFabExpanded) {
                            Row {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Shuffle All",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            }
        }

        // Scroll-to-Top Button for Song, Album, Artist, and Folder lists when scrolled down, positioned above thumb action button
        val scrollTopBottomPadding = fabBottomPadding + 68.dp
        val scrollTopPadding = if (handOrientation == HandOrientation.LEFT) Modifier.padding(start = 20.dp, bottom = scrollTopBottomPadding) else Modifier.padding(end = 20.dp, bottom = scrollTopBottomPadding)

        AnimatedVisibility(
            visible = isScrolled && selectedAlbumName == null && selectedArtistName == null && selectedFolderPath == null && !isBulkSelectActive,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(fabAlignment)
                .then(scrollTopPadding)
        ) {
            val coroutineScope = rememberCoroutineScope()
            FloatingActionButton(
                onClick = {
                    coroutineScope.launch {
                        when (selectedSection) {
                            LibrarySection.SONGS -> if (libraryViewType == LibraryViewType.LIST) songsListState.animateScrollToItem(0) else songsGridState.animateScrollToItem(0)
                            LibrarySection.ALBUMS -> if (libraryViewType == LibraryViewType.LIST) albumsListState.animateScrollToItem(0) else albumsGridState.animateScrollToItem(0)
                            LibrarySection.ARTISTS -> if (libraryViewType == LibraryViewType.LIST) artistsListState.animateScrollToItem(0) else artistsGridState.animateScrollToItem(0)
                            LibrarySection.FOLDERS -> if (libraryViewType == LibraryViewType.LIST) foldersListState.animateScrollToItem(0) else foldersGridState.animateScrollToItem(0)
                        }
                    }
                },
                shape = RoundedCornerShape(24.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.Black,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Scroll to top",
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Vertical Alphabet Fast-Scroller (A-Z) for fast library navigation
        val showAlphabetScroller = songs.size > 12 && selectedAlbumName == null && selectedArtistName == null && selectedFolderPath == null && !isBulkSelectActive
        if (showAlphabetScroller) {
            val coroutineScope = rememberCoroutineScope()
            val alphabetAlignment = if (handOrientation == HandOrientation.LEFT) Alignment.CenterStart else Alignment.CenterEnd
            AlphabetFastScroller(
                handOrientation = handOrientation,
                onLetterSelected = { char ->
                    val targetIndex = when (selectedSection) {
                        LibrarySection.SONGS -> songs.indexOfFirst {
                            if (char == '#') {
                                val firstChar = it.title.trim().firstOrNull()
                                firstChar == null || !firstChar.isLetter()
                            } else {
                                it.title.trim().startsWith(char, ignoreCase = true)
                            }
                        }
                        LibrarySection.ALBUMS -> {
                            albums.indexOfFirst {
                                val name = it.albumName
                                if (char == '#') {
                                    val firstChar = name.trim().firstOrNull()
                                    firstChar == null || !firstChar.isLetter()
                                } else {
                                    name.trim().startsWith(char, ignoreCase = true)
                                }
                            }
                        }
                        LibrarySection.ARTISTS -> {
                            artists.indexOfFirst {
                                val name = it.artistName
                                if (char == '#') {
                                    val firstChar = name.trim().firstOrNull()
                                    firstChar == null || !firstChar.isLetter()
                                } else {
                                    name.trim().startsWith(char, ignoreCase = true)
                                }
                            }
                        }
                        LibrarySection.FOLDERS -> -1
                    }
                    if (targetIndex >= 0) {
                        coroutineScope.launch {
                            when (selectedSection) {
                                LibrarySection.SONGS -> if (libraryViewType == LibraryViewType.LIST) songsListState.scrollToItem(targetIndex) else songsGridState.scrollToItem(targetIndex)
                                LibrarySection.ALBUMS -> if (libraryViewType == LibraryViewType.LIST) albumsListState.scrollToItem(targetIndex) else albumsGridState.scrollToItem(targetIndex)
                                LibrarySection.ARTISTS -> if (libraryViewType == LibraryViewType.LIST) artistsListState.scrollToItem(targetIndex) else artistsGridState.scrollToItem(targetIndex)
                                LibrarySection.FOLDERS -> {}
                            }
                        }
                    }
                },
                modifier = Modifier.align(alphabetAlignment)
            )
        }

        if (showSortOptionSheet) {
            SongSortSelectionSheet(
                currentOption = songSortOption,
                onSelectOption = {
                    onSetSongSortOption(it)
                    showSortOptionSheet = false
                },
                onDismiss = { showSortOptionSheet = false }
            )
        }
    }
}

@Composable
fun SongsListPaging(
    pagedSongs: androidx.paging.compose.LazyPagingItems<SongEntity>,
    currentPlayingSongId: Long?,
    isSelectable: Boolean = false,
    selectedSongIds: Set<Long> = emptySet(),
    onSelectToggle: (Long) -> Unit = {},
    onSongClick: (SongEntity) -> Unit,
    onRescanMusic: () -> Unit = {},
    onChooseFolders: () -> Unit = {},
    defaultSongThumbnailIndex: Int = 0,
    customSongThumbnailUri: String? = null,
    listState: LazyListState = rememberLazyListState()
) {
    if (pagedSongs.itemCount == 0 && pagedSongs.loadState.refresh is androidx.paging.LoadState.NotLoading) {
        EmptyLibraryState(
            onRescanMusic = onRescanMusic,
            onChooseFolders = onChooseFolders
        )
    } else {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 160.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                count = pagedSongs.itemCount,
                key = { index -> pagedSongs[index]?.id ?: index.toLong() }
            ) { index ->
                val song = pagedSongs[index]
                if (song != null) {
                    SongRowItem(
                        song = song,
                        isPlaying = song.id == currentPlayingSongId,
                        isSelectable = isSelectable,
                        isSelected = selectedSongIds.contains(song.id),
                        onSelectToggle = { onSelectToggle(song.id) },
                        defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                        customSongThumbnailUri = customSongThumbnailUri,
                        onClick = { onSongClick(song) }
                    )
                }
            }
        }
    }
}

@Composable
fun SongsList(
    songs: List<SongEntity>,
    currentPlayingSongId: Long?,
    isSelectable: Boolean = false,
    selectedSongIds: Set<Long> = emptySet(),
    onSelectToggle: (Long) -> Unit = {},
    onSongClick: (SongEntity) -> Unit,
    onRescanMusic: () -> Unit = {},
    onChooseFolders: () -> Unit = {},
    defaultSongThumbnailIndex: Int = 0,
    customSongThumbnailUri: String? = null,
    listState: LazyListState = rememberLazyListState()
) {
    if (songs.isEmpty()) {
        EmptyLibraryState(
            onRescanMusic = onRescanMusic,
            onChooseFolders = onChooseFolders
        )
    } else {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 160.dp),
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isSelectable, songs) {
                    if (isSelectable) {
                        val visitedSongIds = HashSet<Long>()
                        detectDragGesturesAfterLongPress(
                            onDragStart = { offset ->
                                visitedSongIds.clear()
                                val y = offset.y
                                val visibleItems = listState.layoutInfo.visibleItemsInfo
                                val itemAtY = visibleItems.firstOrNull { y >= it.offset && y <= it.offset + it.size }
                                if (itemAtY != null && itemAtY.index in songs.indices) {
                                    val targetSongId = songs[itemAtY.index].id
                                    visitedSongIds.add(targetSongId)
                                    onSelectToggle(targetSongId)
                                }
                            },
                            onDrag = { change, _ ->
                                val y = change.position.y
                                val visibleItems = listState.layoutInfo.visibleItemsInfo
                                val itemAtY = visibleItems.firstOrNull { y >= it.offset && y <= it.offset + it.size }
                                if (itemAtY != null && itemAtY.index in songs.indices) {
                                    val targetSongId = songs[itemAtY.index].id
                                    if (!visitedSongIds.contains(targetSongId)) {
                                        visitedSongIds.add(targetSongId)
                                        onSelectToggle(targetSongId)
                                    }
                                }
                            },
                            onDragEnd = {
                                visitedSongIds.clear()
                            },
                            onDragCancel = {
                                visitedSongIds.clear()
                            }
                        )
                    }
                }
        ) {
            items(songs, key = { it.id }) { song ->
                SongRowItem(
                    song = song,
                    isPlaying = song.id == currentPlayingSongId,
                    isSelectable = isSelectable,
                    isSelected = selectedSongIds.contains(song.id),
                    onSelectToggle = { onSelectToggle(song.id) },
                    defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                    customSongThumbnailUri = customSongThumbnailUri,
                    onClick = { onSongClick(song) }
                )
            }
        }
    }
}

@Composable
fun SongsGrid(
    songs: List<SongEntity>,
    currentPlayingSongId: Long?,
    isSelectable: Boolean,
    selectedSongIds: Set<Long>,
    onSelectToggle: (Long) -> Unit,
    onSongClick: (SongEntity) -> Unit,
    onRescanMusic: () -> Unit = {},
    onChooseFolders: () -> Unit = {},
    defaultSongThumbnailIndex: Int = 0,
    customSongThumbnailUri: String? = null,
    gridState: LazyGridState = rememberLazyGridState()
) {
    if (songs.isEmpty()) {
        EmptyLibraryState(
            onRescanMusic = onRescanMusic,
            onChooseFolders = onChooseFolders
        )
    } else {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 160.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(songs, key = { it.id }) { song ->
                val isSelected = selectedSongIds.contains(song.id)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .clickable {
                            if (isSelectable) onSelectToggle(song.id)
                            else onSongClick(song)
                        }
                        .padding(12.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            var isError by remember(song.artworkUri) { mutableStateOf(false) }
                            if (!song.artworkUri.isNullOrBlank() && !isError) {
                                AsyncImage(
                                    model = song.artworkUri,
                                    contentDescription = song.title,
                                    contentScale = ContentScale.Crop,
                                    onError = { isError = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                )
                            } else {
                                DefaultSongPlaceholder(
                                    styleIndex = defaultSongThumbnailIndex,
                                    customUri = customSongThumbnailUri,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp)),
                                    iconSize = 36.dp
                                )
                            }

                            if (isSelectable) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { onSelectToggle(song.id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = song.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (song.id == currentPlayingSongId) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = song.artist,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (song.isFlac) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "FLAC",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            val bitDepthText = "${if (song.bitDepth > 0) song.bitDepth else 16}bit"
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = bitDepthText,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            Text(
                                text = formatDuration(song.duration),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

    }
}

@Composable
fun EmptyLibraryState(
    onRescanMusic: () -> Unit,
    onChooseFolders: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Equalizer & Music notes graphic illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentAlignment = Alignment.Center
            ) {
                // Floating notes
                Text(
                    text = "♪",
                    color = Color(0xFFF06CA6),
                    fontSize = 20.sp,
                    modifier = Modifier.align(Alignment.TopStart).offset(x = 60.dp, y = 10.dp)
                )
                Text(
                    text = "♫",
                    color = Color(0xFF4CD19C),
                    fontSize = 22.sp,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = (-70).dp, y = 20.dp)
                )
                Text(
                    text = "♪",
                    color = Color(0xFFF6C445),
                    fontSize = 18.sp,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = (-40).dp, y = 50.dp)
                )
                Text(
                    text = "♫",
                    color = Color(0xFF6380F9),
                    fontSize = 20.sp,
                    modifier = Modifier.align(Alignment.TopStart).offset(x = 40.dp, y = 40.dp)
                )

                // Equalizer Bars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.height(120.dp)
                ) {
                    val barColors = listOf(
                        Color(0xFFF2783F), // Orange
                        Color(0xFFF6C445), // Yellow
                        Color(0xFF4CD19C), // Mint Green
                        Color(0xFF6380F9), // Blue/Purple
                        Color(0xFFB174F5), // Light Purple
                        Color(0xFFF06CA6), // Pink
                        Color(0xFF42CDC9)  // Cyan
                    )
                    val barHeights = listOf(35.dp, 65.dp, 95.dp, 120.dp, 80.dp, 50.dp, 30.dp)

                    barHeights.forEachIndexed { index, height ->
                        Box(
                            modifier = Modifier
                                .width(16.dp)
                                .height(height)
                                .clip(RoundedCornerShape(8.dp))
                                .background(barColors[index])
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Let's fill this place with music!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Add songs to your phone or point us to your music folders, and we'll do the rest. If music files are on your device, ensure folder inclusion filters haven't excluded them.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRescanMusic,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Scan my music",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onChooseFolders,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Choose folders",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Format badges at the bottom
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("FLAC", "MP3", "AAC", "WAV").forEach { format ->
                    Box(
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = format,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun SongRowItem(
    song: SongEntity,
    isPlaying: Boolean,
    isSelectable: Boolean = false,
    isSelected: Boolean = false,
    onSelectToggle: () -> Unit = {},
    defaultSongThumbnailIndex: Int = 0,
    customSongThumbnailUri: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (isSelectable) onSelectToggle()
                else onClick()
            }
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelectable) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onSelectToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (!song.artworkUri.isNullOrBlank()) {
            AsyncImage(
                model = song.artworkUri,
                fallback = painterResource(com.pixelpushers.sonixa.R.drawable.placeholder),
                error = painterResource(com.pixelpushers.sonixa.R.drawable.placeholder),
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        } else {
            DefaultSongPlaceholder(
                styleIndex = defaultSongThumbnailIndex,
                customUri = customSongThumbnailUri,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp)),
                iconSize = 20.dp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = song.artist,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Standardized Right Aligned Audio Quality Pills + Duration
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.padding(start = 8.dp)
        ) {
            val bitDepthText = "${if (song.bitDepth > 0) song.bitDepth else 16}bit"

            if (song.isFlac) {
                Box(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "FLAC",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))
            }

            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = bitDepthText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = formatDuration(song.duration),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(min = 36.dp),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun AlbumsList(
    songs: List<SongEntity>,
    pinnedAlbums: Set<String> = emptySet(),
    onTogglePin: (String) -> Unit = {},
    onAlbumClick: (String) -> Unit,
    defaultAlbumThumbnailIndex: Int = 0,
    customAlbumThumbnailUri: String? = null,
    listState: LazyListState = rememberLazyListState(),
    albums: List<AlbumItem>? = null
) {
    val displayedAlbums = albums ?: remember(songs, pinnedAlbums) {
        songs.groupBy { it.album }
            .map { (albumName, list) ->
                AlbumItem(
                    albumName = albumName,
                    artistName = list.firstOrNull()?.artist ?: "Unknown Artist",
                    albumId = list.firstOrNull()?.albumId ?: 0L,
                    artworkUri = list.firstOrNull()?.artworkUri,
                    songCount = list.size
                )
            }
            .sortedWith(
                compareByDescending<AlbumItem> { pinnedAlbums.contains(it.albumName) }
                    .thenBy { it.albumName }
            )
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = 160.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(displayedAlbums, key = { it.albumName }) { album ->
            val isPinned = pinnedAlbums.contains(album.albumName)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAlbumClick(album.albumName) }
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val thumbShape = if (isPinned) RoundedCornerShape(topStart = 32.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 32.dp) else RoundedCornerShape(12.dp)
                var isError by remember(album.artworkUri) { mutableStateOf(false) }
                if (!album.artworkUri.isNullOrBlank() && !isError) {
                    AsyncImage(
                        model = album.artworkUri,
                        contentDescription = album.albumName,
                        contentScale = ContentScale.Crop,
                        onError = { isError = true },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(thumbShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                } else {
                    DefaultAlbumArtPlaceholder(
                        styleIndex = defaultAlbumThumbnailIndex,
                        customUri = customAlbumThumbnailUri,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(thumbShape),
                        iconSize = 20.dp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = album.albumName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isPinned) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = "${album.artistName} • ${album.songCount} songs",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = { onTogglePin(album.albumName) }) {
                    Icon(
                        imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                        contentDescription = "Pin Album",
                        tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AlbumsGrid(
    songs: List<SongEntity>,
    pinnedAlbums: Set<String> = emptySet(),
    onTogglePin: (String) -> Unit = {},
    onAlbumClick: (String) -> Unit,
    defaultAlbumThumbnailIndex: Int = 0,
    customAlbumThumbnailUri: String? = null,
    gridState: LazyGridState = rememberLazyGridState(),
    albums: List<AlbumItem>? = null
) {
    val displayedAlbums = albums ?: remember(songs, pinnedAlbums) {
        songs.groupBy { it.album }
            .map { (albumName, list) ->
                AlbumItem(
                    albumName = albumName,
                    artistName = list.firstOrNull()?.artist ?: "Unknown Artist",
                    albumId = list.firstOrNull()?.albumId ?: 0L,
                    artworkUri = list.firstOrNull()?.artworkUri,
                    songCount = list.size
                )
            }
            .sortedWith(
                compareByDescending<AlbumItem> { pinnedAlbums.contains(it.albumName) }
                    .thenBy { it.albumName }
            )
    }

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 140.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(displayedAlbums, key = { it.albumName }) { album ->
            val isPinned = pinnedAlbums.contains(album.albumName)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAlbumClick(album.albumName) }
            ) {
                val thumbShape = if (isPinned) RoundedCornerShape(topStart = 36.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 36.dp) else RoundedCornerShape(16.dp)
                Box {
                    var isError by remember(album.artworkUri) { mutableStateOf(false) }
                    if (!album.artworkUri.isNullOrBlank() && !isError) {
                        AsyncImage(
                            model = album.artworkUri,
                            contentDescription = album.albumName,
                            contentScale = ContentScale.Crop,
                            onError = { isError = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(thumbShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                    } else {
                        DefaultAlbumArtPlaceholder(
                            styleIndex = defaultAlbumThumbnailIndex,
                            customUri = customAlbumThumbnailUri,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(thumbShape),
                            iconSize = 36.dp
                        )
                    }

                    IconButton(
                        onClick = { onTogglePin(album.albumName) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(32.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin Album",
                            tint = if (isPinned) MaterialTheme.colorScheme.primary else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = album.albumName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = album.artistName,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ArtistsList(
    songs: List<SongEntity>,
    pinnedArtists: Set<String> = emptySet(),
    onTogglePin: (String) -> Unit = {},
    onArtistClick: (String) -> Unit,
    materialDesignEnabled: Boolean = true,
    defaultArtistThumbnailIndex: Int = 0,
    customArtistThumbnailUri: String? = null,
    listState: LazyListState = rememberLazyListState(),
    artists: List<ArtistItem>? = null
) {
    val displayedArtists = artists ?: remember(songs, pinnedArtists) {
        songs.groupBy { it.artist }
            .map { (artistName, list) ->
                ArtistItem(
                    artistName = artistName,
                    songCount = list.size,
                    albumCount = list.map { it.album }.distinct().size
                )
            }
            .sortedWith(
                compareByDescending<ArtistItem> { pinnedArtists.contains(it.artistName) }
                    .thenBy { it.artistName }
            )
    }

    val shape = if (materialDesignEnabled) {
        RoundedCornerShape(topStart = 28.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 28.dp)
    } else {
        RoundedCornerShape(16.dp)
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        items(displayedArtists, key = { it.artistName }) { artist ->
            val isPinned = pinnedArtists.contains(artist.artistName)
            ElevatedCard(
                onClick = { onArtistClick(artist.artistName) },
                shape = shape,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (materialDesignEnabled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (materialDesignEnabled) 4.dp else 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val thumbShape = if (isPinned) RoundedCornerShape(topStart = 32.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 32.dp) else CircleShape
                    val artistSong = songs.firstOrNull { it.artist.equals(artist.artistName, ignoreCase = true) }
                    var isError by remember(artistSong?.artworkUri) { mutableStateOf(false) }
                    if (!artistSong?.artworkUri.isNullOrBlank() && !isError) {
                        AsyncImage(
                            model = artistSong?.artworkUri,
                            contentDescription = artist.artistName,
                            contentScale = ContentScale.Crop,
                            onError = { isError = true },
                            modifier = Modifier
                                .size(52.dp)
                                .clip(thumbShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                    } else {
                        DefaultArtistPlaceholder(
                            styleIndex = defaultArtistThumbnailIndex,
                            customUri = customArtistThumbnailUri,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(thumbShape),
                            iconSize = 22.dp
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = artist.artistName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isPinned) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = "Pinned",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Text(
                            text = "${artist.songCount} songs • ${artist.albumCount} albums",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = { onTogglePin(artist.artistName) }) {
                        Icon(
                            imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin Artist",
                            tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

    }
}

@Composable
fun ArtistsGrid(
    songs: List<SongEntity>,
    pinnedArtists: Set<String> = emptySet(),
    onTogglePin: (String) -> Unit = {},
    onArtistClick: (String) -> Unit,
    materialDesignEnabled: Boolean = true,
    defaultArtistThumbnailIndex: Int = 0,
    customArtistThumbnailUri: String? = null,
    gridState: LazyGridState = rememberLazyGridState(),
    artists: List<ArtistItem>? = null
) {
    val displayedArtists = artists ?: remember(songs, pinnedArtists) {
        songs.groupBy { it.artist }
            .map { (artistName, list) ->
                ArtistItem(
                    artistName = artistName,
                    songCount = list.size,
                    albumCount = list.map { it.album }.distinct().size
                )
            }
            .sortedWith(
                compareByDescending<ArtistItem> { pinnedArtists.contains(it.artistName) }
                    .thenBy { it.artistName }
            )
    }

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 160.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(displayedArtists, key = { it.artistName }) { artist ->
            val isPinned = pinnedArtists.contains(artist.artistName)
            val firstSong = songs.firstOrNull { it.artist.equals(artist.artistName, ignoreCase = true) }

            val cardShape = if (materialDesignEnabled) {
                if (isPinned) RoundedCornerShape(topStart = 36.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 36.dp)
                else RoundedCornerShape(topStart = 32.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 32.dp)
            } else {
                RoundedCornerShape(16.dp)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onArtistClick(artist.artistName) }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(cardShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    var isError by remember(firstSong?.artworkUri) { mutableStateOf(false) }
                    if (!firstSong?.artworkUri.isNullOrBlank() && !isError) {
                        AsyncImage(
                            model = firstSong?.artworkUri,
                            contentDescription = artist.artistName,
                            contentScale = ContentScale.Crop,
                            onError = { isError = true },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        DefaultArtistPlaceholder(
                            styleIndex = defaultArtistThumbnailIndex,
                            customUri = customArtistThumbnailUri,
                            modifier = Modifier.fillMaxSize(),
                            iconSize = 36.dp
                        )
                    }

                    IconButton(
                        onClick = { onTogglePin(artist.artistName) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(32.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin Artist",
                            tint = if (isPinned) MaterialTheme.colorScheme.primary else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = artist.artistName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${artist.songCount} songs • ${artist.albumCount} albums",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun FoldersList(
    songs: List<SongEntity>,
    pinnedFolders: Set<String> = emptySet(),
    onTogglePin: (String) -> Unit = {},
    onFolderClick: (String) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val folders = remember(songs, pinnedFolders) {
        songs.groupBy { it.folderPath }
            .map { (path, list) ->
                val (name, displayPath) = formatFolderNameAndPath(path)
                FolderItem(
                    folderPath = displayPath,
                    folderName = name,
                    songCount = list.size,
                    rawPath = path
                )
            }
            .sortedWith(
                compareByDescending<FolderItem> { pinnedFolders.contains(it.rawPath) }
                    .thenBy { it.folderName }
            )
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = 140.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(folders, key = { it.folderPath }) { folder ->
            val isPinned = pinnedFolders.contains(folder.rawPath)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onFolderClick(folder.rawPath) }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = folder.folderName,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = folder.folderName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                        if (isPinned) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "${folder.songCount} songs • ${folder.folderPath}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                IconButton(onClick = { onTogglePin(folder.rawPath) }) {
                    Icon(
                        imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                        contentDescription = "Pin Folder",
                        tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FoldersGrid(
    songs: List<SongEntity>,
    pinnedFolders: Set<String> = emptySet(),
    onTogglePin: (String) -> Unit = {},
    onFolderClick: (String) -> Unit,
    gridState: LazyGridState = rememberLazyGridState()
) {
    val folders = remember(songs, pinnedFolders) {
        songs.groupBy { it.folderPath }
            .map { (path, list) ->
                val (name, displayPath) = formatFolderNameAndPath(path)
                FolderItem(
                    folderPath = displayPath,
                    folderName = name,
                    songCount = list.size,
                    rawPath = path
                )
            }
            .sortedWith(
                compareByDescending<FolderItem> { pinnedFolders.contains(it.rawPath) }
                    .thenBy { it.folderName }
            )
    }

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 160.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(folders, key = { it.folderPath }) { folder ->
            val isPinned = pinnedFolders.contains(folder.rawPath)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .clickable { onFolderClick(folder.rawPath) }
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = folder.folderName,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = folder.folderName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                        if (isPinned) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Text(
                        text = "${folder.songCount} songs",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { onTogglePin(folder.rawPath) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                        contentDescription = "Pin Folder",
                        tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

data class CategoryBadgeColors(val containerColor: Color, val textColor: Color)

fun getCategoryBadgeColors(category: NotificationCategory): CategoryBadgeColors {
    return when (category) {
        NotificationCategory.PLAYBACK_ISSUES -> CategoryBadgeColors(
            containerColor = Color(0xFFFFEBEE),
            textColor = Color(0xFFD32F2F)
        )
        NotificationCategory.FUN_FACTS -> CategoryBadgeColors(
            containerColor = Color(0xFFFFF8E1),
            textColor = Color(0xFFF57F17)
        )
        NotificationCategory.REMINDERS -> CategoryBadgeColors(
            containerColor = Color(0xFFF3E5F5),
            textColor = Color(0xFF7B1FA2)
        )
        NotificationCategory.RELEASE_NOTES -> CategoryBadgeColors(
            containerColor = Color(0xFFE8F5E9),
            textColor = Color(0xFF2E7D32)
        )
        NotificationCategory.SYSTEM -> CategoryBadgeColors(
            containerColor = Color(0xFFE3F2FD),
            textColor = Color(0xFF1565C0)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NotificationsSheet(
    notifications: List<AppNotification>,
    onClear: () -> Unit,
    onOpenChangelog: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    materialDesignEnabled: Boolean = true
) {
    val sheetState = rememberModalBottomSheetState()
    var selectedCategory by remember { mutableStateOf<NotificationCategory?>(null) }

    val filteredNotifications = remember(notifications, selectedCategory) {
        if (selectedCategory == null) notifications
        else notifications.filter { it.category == selectedCategory }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notifications",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (notifications.isNotEmpty()) {
                    TextButton(onClick = onClear) {
                        Text("Clear All", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (materialDesignEnabled) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val isAllSelected = selectedCategory == null
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isAllSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .clickable { selectedCategory = null }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "All",
                            fontSize = 13.sp,
                            fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isAllSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    NotificationCategory.entries.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat.displayName,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.Black,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    NotificationCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.Black,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredNotifications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "No notifications",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "You're all caught up!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "No notifications in this category.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredNotifications, key = { it.id }) { notif ->
                        val isReleaseNote = notif.category == NotificationCategory.RELEASE_NOTES
                        val clickModifier = if (isReleaseNote && onOpenChangelog != null) {
                            Modifier.clickable { onOpenChangelog() }
                        } else {
                            Modifier
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .then(clickModifier)
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = notif.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f, fill = false)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                val badgeColors = getCategoryBadgeColors(notif.category)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(badgeColors.containerColor)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = notif.category.displayName,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColors.textColor
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = notif.message,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
fun DeleteBulkSongsDialog(
    count: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Delete Songs",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Text(
                text = "Are you sure you want to delete $count selected songs from your library?",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}

@Composable
fun NotificationBell(
    unreadCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accessibilityLabel = when (unreadCount) {
        0 -> "Notifications, no unread"
        1 -> "Notifications, 1 unread"
        else -> "Notifications, $unreadCount unread"
    }

    val bellScale = remember { Animatable(1f) }

    LaunchedEffect(unreadCount) {
        if (unreadCount > 0) {
            repeat(3) {
                bellScale.animateTo(
                    targetValue = 1.15f,
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                )
                bellScale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                )
            }
        } else {
            bellScale.snapTo(1f)
        }
    }

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(
                onClick = onClick,
                onClickLabel = accessibilityLabel
            )
            .semantics { contentDescription = accessibilityLabel },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.scale(bellScale.value),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = if (unreadCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )

            if (unreadCount == 1) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                )
            } else if (unreadCount > 1) {
                val badgeText = if (unreadCount > 99) "99+" else unreadCount.toString()
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                        .padding(horizontal = if (badgeText.length > 1) 4.dp else 2.dp, vertical = 1.dp)
                        .sizeIn(minWidth = 14.dp, minHeight = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 9.sp
                    )
                }
            }
        }
    }
}

@Preview(name = "Notification Bell - No Alerts", showBackground = true)
@Composable
fun NotificationBellNoAlertsPreview() {
    SonixaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            NotificationBell(unreadCount = 0, onClick = {})
        }
    }
}

@Preview(name = "Notification Bell - Unread Single", showBackground = true)
@Composable
fun NotificationBellUnreadPreview() {
    SonixaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            NotificationBell(unreadCount = 1, onClick = {})
        }
    }
}

@Preview(name = "Notification Bell - Multiple Unread", showBackground = true)
@Composable
fun NotificationBellMultiplePreview() {
    SonixaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            NotificationBell(unreadCount = 3, onClick = {})
        }
    }
}

@Composable
fun AlphabetFastScroller(
    handOrientation: HandOrientation = HandOrientation.RIGHT,
    onLetterSelected: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    val alphabetList = remember { ('A'..'Z').toList() + '#' }
    var activeLetter by remember { mutableStateOf<Char?>(null) }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(vertical = 100.dp, horizontal = 4.dp)
            .pointerInput(alphabetList) {
                detectTapGestures(
                    onPress = { offset ->
                        val itemHeight = size.height / alphabetList.size
                        val index = (offset.y / itemHeight).toInt().coerceIn(0, alphabetList.size - 1)
                        val letter = alphabetList[index]
                        activeLetter = letter
                        onLetterSelected(letter)
                        tryAwaitRelease()
                        activeLetter = null
                    }
                )
            }
            .pointerInput(alphabetList) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        val itemHeight = size.height / alphabetList.size
                        val index = (offset.y / itemHeight).toInt().coerceIn(0, alphabetList.size - 1)
                        val letter = alphabetList[index]
                        activeLetter = letter
                        onLetterSelected(letter)
                    },
                    onVerticalDrag = { change, _ ->
                        val itemHeight = size.height / alphabetList.size
                        val index = (change.position.y / itemHeight).toInt().coerceIn(0, alphabetList.size - 1)
                        val letter = alphabetList[index]
                        if (activeLetter != letter) {
                            activeLetter = letter
                            onLetterSelected(letter)
                        }
                    },
                    onDragEnd = { activeLetter = null },
                    onDragCancel = { activeLetter = null }
                )
            },
        contentAlignment = if (handOrientation == HandOrientation.LEFT) Alignment.CenterStart else Alignment.CenterEnd
    ) {
        // Track Background Container
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxHeight()
                .width(24.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    )
                )
                .border(
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                    RoundedCornerShape(12.dp)
                )
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            alphabetList.forEach { char ->
                val isActive = activeLetter == char
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (isActive) MaterialTheme.colorScheme.primary else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char.toString(),
                            fontSize = if (isActive) 11.sp else 9.sp,
                            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                            color = if (isActive) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Active Letter Floating Glass Bubble Overlay (Highlighter Popup)
        AnimatedVisibility(
            visible = activeLetter != null,
            enter = fadeIn(animationSpec = tween(150)) + scaleIn(initialScale = 0.7f, animationSpec = tween(150)),
            exit = fadeOut(animationSpec = tween(150)) + scaleOut(targetScale = 0.7f, animationSpec = tween(150)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            activeLetter?.let { char ->
                val bubbleOffset = if (handOrientation == HandOrientation.LEFT) 76.dp else (-76).dp
                Box(
                    modifier = Modifier
                        .offset(x = bubbleOffset)
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                )
                            )
                        )
                        .border(
                            BorderStroke(2.dp, Color.White.copy(alpha = 0.6f)),
                            CircleShape
                        )
                        .shadow(16.dp, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = char.toString(),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LibraryScreenPreview() {
    SonixaTheme {
        LibraryScreen(
            songs = listOf(
                SongEntity(
                    id = 1L,
                    mediaStoreId = 101L,
                    title = "Symphony No.6 (1st movement)",
                    artist = "Ludwig van Beethoven",
                    album = "Classical Masterpieces",
                    albumId = 201L,
                    duration = 728000L,
                    path = "Music/Beethoven.flac",
                    uri = "content://media/external/audio/media/101",
                    artworkUri = null,
                    mimeType = "audio/flac",
                    isFlac = true,
                    bitDepth = 24,
                    folderPath = "Music"
                ),
                SongEntity(
                    id = 2L,
                    mediaStoreId = 102L,
                    title = "sample1",
                    artist = "<unknown>",
                    album = "Unknown Album",
                    albumId = 202L,
                    duration = 122000L,
                    path = "Music/sample1.flac",
                    uri = "content://media/external/audio/media/102",
                    artworkUri = null,
                    mimeType = "audio/flac",
                    isFlac = true,
                    bitDepth = 16,
                    folderPath = "Music"
                )
            ),
            currentPlayingSongId = 1L,
            notifications = emptyList(),
            onSongClick = { _, _ -> },
            onPlayAll = {},
            onShuffleAll = {},
            onClearNotifications = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongSortSelectionSheet(
    currentOption: com.pixelpushers.sonixa.data.preferences.SongSortOption,
    onSelectOption: (com.pixelpushers.sonixa.data.preferences.SongSortOption) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Library Sort Order",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            com.pixelpushers.sonixa.data.preferences.SongSortOption.entries.forEach { option ->
                val isSelected = currentOption == option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable {
                            onSelectOption(option)
                            onDismiss()
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(option.badge, fontSize = 20.sp)
                        Column {
                            Text(
                                text = option.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = option.description,
                                fontSize = 12.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
