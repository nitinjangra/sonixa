package com.pixelpushers.sonixa.ui.playlists

import com.pixelpushers.sonixa.data.preferences.HandOrientation
import java.util.ArrayList

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelpushers.sonixa.data.local.entity.PlaylistEntity
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.ui.components.DefaultAlbumArtPlaceholder
import com.pixelpushers.sonixa.ui.library.LibraryViewType
import com.pixelpushers.sonixa.ui.library.SongRowItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun PlaylistsScreen(
    playlists: List<PlaylistEntity>,
    favorites: List<SongEntity>,
    recentlyPlayed: List<SongEntity>,
    mostPlayed: List<SongEntity>,
    recentlyAdded: List<SongEntity> = emptyList(),
    allSongs: List<SongEntity> = emptyList(),
    currentPlayingSongId: Long? = null,
    onCreatePlaylist: (String) -> Unit,
    onAddSongToPlaylist: (playlistId: Long, songId: Long) -> Unit = { _, _ -> },
    onDeletePlaylist: (playlistId: Long) -> Unit = {},
    getSongsForPlaylist: (playlistId: Long) -> Flow<List<SongEntity>> = { emptyFlow() },
    getSongCountForPlaylist: (playlistId: Long) -> Flow<Int> = { emptyFlow() },
    onSongClick: (SongEntity, List<SongEntity>) -> Unit = { _, _ -> },
    onPlayAll: (List<SongEntity>) -> Unit = {},
    onShuffleAll: (List<SongEntity>) -> Unit = {},
    viewType: LibraryViewType = LibraryViewType.LIST,
    onViewTypeChange: (LibraryViewType) -> Unit = {},
    materialDesignEnabled: Boolean = true,
    handOrientation: HandOrientation = HandOrientation.RIGHT,
    isNowPlayingPillPresent: Boolean = false,
    defaultSongThumbnailIndex: Int = 0,
    customSongThumbnailUri: String? = null,
    defaultAlbumThumbnailIndex: Int = 0,
    customAlbumThumbnailUri: String? = null,
    onReorderPlaylistSongs: (Long, List<SongEntity>) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var showNewPlaylistDialog by remember { mutableStateOf(false) }
    var playlistNameInput by remember { mutableStateOf("") }
    val viewType = viewType

    var selectedPlaylistEntity by remember { mutableStateOf<PlaylistEntity?>(null) }
    var selectedAutoPlaylistTitle by remember { mutableStateOf<String?>(null) }
    var selectedAutoPlaylistSongs by remember { mutableStateOf<List<SongEntity>>(emptyList()) }

    val customPlaylistSongs = selectedPlaylistEntity?.let { playlist ->
        remember(playlist.id) { getSongsForPlaylist(playlist.id) }.collectAsState(initial = emptyList()).value
    } ?: emptyList()

    selectedAutoPlaylistTitle?.let { _ ->
        BackHandler { selectedAutoPlaylistTitle = null }
    }
    selectedPlaylistEntity?.let { _ ->
        BackHandler { selectedPlaylistEntity = null }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Playlists",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // View Selector (List View vs Grid View) - LEFT
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (materialDesignEnabled) {
                    Row(
                        modifier = Modifier
                            .width(140.dp)
                            .height(38.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val listSelected = viewType == LibraryViewType.LIST
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, topEnd = 6.dp, bottomEnd = 6.dp))
                                .background(if (listSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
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

                        val gridSelected = viewType == LibraryViewType.GRID
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 16.dp, bottomEnd = 16.dp))
                                .background(if (gridSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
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
                                .background(if (viewType == LibraryViewType.LIST) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { onViewTypeChange(LibraryViewType.LIST) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ViewList,
                                contentDescription = "List View",
                                tint = if (viewType == LibraryViewType.LIST) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (viewType == LibraryViewType.GRID) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { onViewTypeChange(LibraryViewType.GRID) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = "Grid View",
                                tint = if (viewType == LibraryViewType.GRID) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (viewType == LibraryViewType.LIST) {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "AUTO PLAYLISTS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    item {
                        AutoPlaylistRow(
                            title = "Favorites",
                            songCount = favorites.size,
                            icon = Icons.Default.Favorite,
                            badgeColor = Color(0xFFF05365),
                            onClick = {
                                selectedAutoPlaylistTitle = "Favorites"
                                selectedAutoPlaylistSongs = favorites
                            }
                        )
                    }

                    item {
                        AutoPlaylistRow(
                            title = "Recently Played",
                            songCount = recentlyPlayed.size,
                            icon = Icons.Default.History,
                            badgeColor = Color(0xFF6C7B95),
                            onClick = {
                                selectedAutoPlaylistTitle = "Recently Played"
                                selectedAutoPlaylistSongs = recentlyPlayed
                            }
                        )
                    }

                    item {
                        AutoPlaylistRow(
                            title = "Most Played",
                            songCount = mostPlayed.size,
                            icon = Icons.Default.Whatshot,
                            badgeColor = Color(0xFF10B981),
                            onClick = {
                                selectedAutoPlaylistTitle = "Most Played"
                                selectedAutoPlaylistSongs = mostPlayed
                            }
                        )
                    }

                    item {
                        AutoPlaylistRow(
                            title = "Recently Added",
                            songCount = recentlyAdded.size,
                            icon = Icons.Default.NewReleases,
                            badgeColor = Color(0xFF8B5CF6),
                            onClick = {
                                selectedAutoPlaylistTitle = "Recently Added"
                                selectedAutoPlaylistSongs = recentlyAdded
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Your playlists",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (playlists.size == 1) "1 playlist" else "${playlists.size} playlists",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (playlists.isEmpty()) {
                        item {
                            Text(
                                text = "No custom playlists created yet",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(playlists, key = { it.id }) { playlist ->
                            CustomPlaylistRow(
                                playlist = playlist,
                                getSongsForPlaylist = getSongsForPlaylist,
                                getSongCount = getSongCountForPlaylist,
                                materialDesignEnabled = materialDesignEnabled,
                                onShufflePlaylist = onShuffleAll,
                                onClick = { selectedPlaylistEntity = playlist }
                            )
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 160.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        AutoPlaylistCard(
                            title = "Liked\nSongs",
                            subtitle = if (favorites.isEmpty()) "Nothing yet" else "${favorites.size} songs",
                            icon = Icons.Default.Favorite,
                            badgeColor = Color(0xFFF05365),
                            backgroundColor = Color(0xFF331825),
                            borderColor = Color(0xFF4A2033),
                            onClick = {
                                selectedAutoPlaylistTitle = "Favorites"
                                selectedAutoPlaylistSongs = favorites
                            }
                        )
                    }

                    item {
                        AutoPlaylistCard(
                            title = "Recently\nplayed",
                            subtitle = if (recentlyPlayed.isEmpty()) "Nothing yet" else "${recentlyPlayed.size} songs",
                            icon = Icons.Default.History,
                            badgeColor = Color(0xFF6C7B95),
                            backgroundColor = Color(0xFF22262B),
                            borderColor = Color(0xFF313740),
                            onClick = {
                                selectedAutoPlaylistTitle = "Recently Played"
                                selectedAutoPlaylistSongs = recentlyPlayed
                            }
                        )
                    }

                    item {
                        AutoPlaylistCard(
                            title = "Most\nplayed",
                            subtitle = if (mostPlayed.isEmpty()) "Nothing yet" else "${mostPlayed.size} songs",
                            icon = Icons.Default.Whatshot,
                            badgeColor = Color(0xFF10B981),
                            backgroundColor = Color(0xFF142C23),
                            borderColor = Color(0xFF1E4235),
                            onClick = {
                                selectedAutoPlaylistTitle = "Most Played"
                                selectedAutoPlaylistSongs = mostPlayed
                            }
                        )
                    }

                    item {
                        AutoPlaylistCard(
                            title = "Recently\nadded",
                            subtitle = if (recentlyAdded.isEmpty()) "Nothing yet" else "${recentlyAdded.size} songs",
                            icon = Icons.Default.NewReleases,
                            badgeColor = Color(0xFF8B5CF6),
                            backgroundColor = Color(0xFF231E3D),
                            borderColor = Color(0xFF342E59),
                            onClick = {
                                selectedAutoPlaylistTitle = "Recently Added"
                                selectedAutoPlaylistSongs = recentlyAdded
                            }
                        )
                    }

                    item(span = { GridItemSpan(2) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp, bottom = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Your playlists",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (playlists.size == 1) "1 playlist" else "${playlists.size} playlists",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (playlists.isEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            Text(
                                text = "No custom playlists created yet",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(playlists, key = { it.id }) { playlist ->
                            CustomPlaylistCard(
                                playlist = playlist,
                                getSongsForPlaylist = getSongsForPlaylist,
                                getSongCount = getSongCountForPlaylist,
                                materialDesignEnabled = materialDesignEnabled,
                                onClick = { selectedPlaylistEntity = playlist }
                            )
                        }
                    }
                }
            }
        }

        val hasNowPlayingPill = currentPlayingSongId != null
        val plusButtonBottomPadding = if (hasNowPlayingPill) 168.dp else 88.dp
        val plusButtonAlignment = if (handOrientation == HandOrientation.LEFT) Alignment.BottomStart else Alignment.BottomEnd
        val plusButtonPadding = if (handOrientation == HandOrientation.LEFT) Modifier.padding(start = 20.dp, bottom = plusButtonBottomPadding) else Modifier.padding(end = 20.dp, bottom = plusButtonBottomPadding)

        // Floating plus button aligned based on thumb/hand orientation
        Box(
            modifier = Modifier
                .align(plusButtonAlignment)
                .then(plusButtonPadding)
                .size(56.dp)
                .shadow(elevation = 10.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable { showNewPlaylistDialog = true },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "New Playlist",
                tint = Color.Black,
                modifier = Modifier.size(28.dp)
            )
        }

        if (showNewPlaylistDialog) {
            AlertDialog(
                onDismissRequest = {
                    showNewPlaylistDialog = false
                    playlistNameInput = ""
                },
                title = { Text("New Playlist") },
                text = {
                    OutlinedTextField(
                        value = playlistNameInput,
                        onValueChange = { playlistNameInput = it },
                        label = { Text("Playlist Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val trimmedName = playlistNameInput.trim()
                            if (trimmedName.isNotEmpty()) {
                                onCreatePlaylist(trimmedName)
                                playlistNameInput = ""
                                showNewPlaylistDialog = false
                            }
                        },
                        enabled = playlistNameInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        )
                    ) {
                        Text(
                            text = "Create",
                            color = if (playlistNameInput.isNotBlank()) Color.Black else Color.Black.copy(alpha = 0.5f)
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showNewPlaylistDialog = false
                            playlistNameInput = ""
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Selected Auto Playlist Overlay
        selectedAutoPlaylistTitle?.let { title ->
            PlaylistDetailOverlay(
                title = title,
                songs = selectedAutoPlaylistSongs,
                playlistEntity = null,
                allSongs = allSongs,
                currentPlayingSongId = currentPlayingSongId,
                onBack = { selectedAutoPlaylistTitle = null },
                onDeletePlaylist = {},
                onAddSongToPlaylist = { _, _ -> },
                onSongClick = { song, list -> onSongClick(song, list) },
                onPlayAll = onPlayAll,
                onShuffleAll = onShuffleAll,
                isNowPlayingPillPresent = isNowPlayingPillPresent,
                handOrientation = handOrientation,
                materialDesignEnabled = materialDesignEnabled,
                defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                customSongThumbnailUri = customSongThumbnailUri,
                defaultAlbumThumbnailIndex = defaultAlbumThumbnailIndex,
                customAlbumThumbnailUri = customAlbumThumbnailUri,
                onReorderPlaylistSongs = onReorderPlaylistSongs
            )
        }

        // Selected Custom Playlist Overlay
        selectedPlaylistEntity?.let { playlist ->
            PlaylistDetailOverlay(
                title = playlist.name,
                songs = customPlaylistSongs,
                playlistEntity = playlist,
                allSongs = allSongs,
                currentPlayingSongId = currentPlayingSongId,
                onBack = { selectedPlaylistEntity = null },
                onDeletePlaylist = onDeletePlaylist,
                onAddSongToPlaylist = onAddSongToPlaylist,
                onSongClick = { song, list -> onSongClick(song, list) },
                onPlayAll = onPlayAll,
                onShuffleAll = onShuffleAll,
                isNowPlayingPillPresent = isNowPlayingPillPresent,
                handOrientation = handOrientation,
                materialDesignEnabled = materialDesignEnabled,
                defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                customSongThumbnailUri = customSongThumbnailUri,
                defaultAlbumThumbnailIndex = defaultAlbumThumbnailIndex,
                customAlbumThumbnailUri = customAlbumThumbnailUri,
                onReorderPlaylistSongs = onReorderPlaylistSongs
            )
        }
    }
}

@Composable
fun PlaylistArtworkCollage(
    songs: List<SongEntity>,
    playlistName: String = "Playlist",
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val artworkUris = remember(songs) {
        songs.mapNotNull { it.artworkUri }.distinct().take(4)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (artworkUris.size >= 4) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    AsyncImage(model = artworkUris[0], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                    AsyncImage(model = artworkUris[1], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                }
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    AsyncImage(model = artworkUris[2], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                    AsyncImage(model = artworkUris[3], contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else if (artworkUris.isNotEmpty()) {
            AsyncImage(
                model = artworkUris.first(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

@Composable
fun CustomPlaylistRow(
    playlist: PlaylistEntity,
    getSongsForPlaylist: (Long) -> Flow<List<SongEntity>>,
    getSongCount: (Long) -> Flow<Int>,
    materialDesignEnabled: Boolean = true,
    onShufflePlaylist: (List<SongEntity>) -> Unit = {},
    onClick: () -> Unit
) {
    val songs by getSongsForPlaylist(playlist.id).collectAsState(initial = emptyList())
    val count by getSongCount(playlist.id).collectAsState(initial = 0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlaylistArtworkCollage(songs = songs, playlistName = playlist.name, size = 56.dp)

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (count == 1) "1 song" else "$count songs",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(
            onClick = {
                val shuffled = songs.shuffled()
                if (shuffled.isNotEmpty()) {
                    onShufflePlaylist(shuffled)
                }
            },
            enabled = songs.isNotEmpty()
        ) {
            Icon(
                imageVector = Icons.Default.Shuffle,
                contentDescription = "Play All Shuffled",
                tint = if (songs.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun CustomPlaylistCard(
    playlist: PlaylistEntity,
    getSongsForPlaylist: (Long) -> Flow<List<SongEntity>>,
    getSongCount: (Long) -> Flow<Int>,
    materialDesignEnabled: Boolean = true,
    onClick: () -> Unit
) {
    val songs by getSongsForPlaylist(playlist.id).collectAsState(initial = emptyList())
    val count by getSongCount(playlist.id).collectAsState(initial = 0)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            PlaylistArtworkCollage(songs = songs, size = 56.dp)

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = playlist.name,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (count == 1) "1 song" else "$count songs",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PlaylistDetailOverlay(
    title: String,
    songs: List<SongEntity>,
    playlistEntity: PlaylistEntity?,
    allSongs: List<SongEntity>,
    currentPlayingSongId: Long?,
    onBack: () -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onAddSongToPlaylist: (Long, Long) -> Unit,
    onSongClick: (SongEntity, List<SongEntity>) -> Unit,
    onPlayAll: (List<SongEntity>) -> Unit,
    onShuffleAll: (List<SongEntity>) -> Unit,
    onReorderPlaylistSongs: (Long, List<SongEntity>) -> Unit = { _, _ -> },
    isNowPlayingPillPresent: Boolean = false,
    handOrientation: HandOrientation = HandOrientation.RIGHT,
    materialDesignEnabled: Boolean = true,
    defaultSongThumbnailIndex: Int = 0,
    customSongThumbnailUri: String? = null,
    defaultAlbumThumbnailIndex: Int = 0,
    customAlbumThumbnailUri: String? = null
) {
    var showAddSongsSheet by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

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
            Spacer(modifier = Modifier.height(16.dp))

            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (playlistEntity != null) {
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Playlist options",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Delete Playlist", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showMenu = false
                                    onDeletePlaylist(playlistEntity.id)
                                    onBack()
                                }
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Playlist Info Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (playlistEntity == null) {
                    val autoIcon = when {
                        title.contains("Favorite", true) -> Icons.Default.Favorite
                        title.contains("Recent", true) -> Icons.Default.History
                        else -> Icons.Default.Whatshot
                    }
                    val autoColor = when {
                        title.contains("Favorite", true) -> Color(0xFFE11D48)
                        title.contains("Recent", true) -> Color(0xFF3B82F6)
                        else -> Color(0xFF10B981)
                    }
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(autoColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = autoIcon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                } else {
                    val firstArtworkUri = songs.firstOrNull { !it.artworkUri.isNullOrEmpty() }?.artworkUri
                    var isError by remember(firstArtworkUri) { mutableStateOf(false) }
                    if (!firstArtworkUri.isNullOrEmpty() && !isError) {
                        AsyncImage(
                            model = firstArtworkUri,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            onError = { isError = true },
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                    } else {
                        DefaultAlbumArtPlaceholder(
                            styleIndex = defaultAlbumThumbnailIndex,
                            customUri = customAlbumThumbnailUri,
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(20.dp)),
                            initial = title,
                            iconSize = 36.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = title,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${songs.size} songs",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (songs.isEmpty()) {
                val isFavoritesOrAuto = playlistEntity == null
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 60.dp)
                ) {
                    // Overlapping cards illustration
                    EmptyPlaylistIllustration(
                        onAddClick = { if (playlistEntity != null) showAddSongsSheet = true }
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = if (isFavoritesOrAuto) "No favorite tracks yet" else "Your playlist is waiting for its first song",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        lineHeight = 28.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isFavoritesOrAuto) "Tap the heart icon on any song to add it to your Favorites." else "Add tracks from your library or batch-select from your favorites to get started.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    if (playlistEntity != null) {
                        Spacer(modifier = Modifier.height(28.dp))

                        Button(
                            onClick = { showAddSongsSheet = true },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = "Add songs",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }
            } else {
                // Non-empty playlist: Play button + Song list
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (handOrientation == HandOrientation.LEFT) Arrangement.Start else Arrangement.End
                ) {
                    Button(
                        onClick = { onPlayAll(songs) },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.width(160.dp).height(48.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Play", color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(bottom = 160.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                SongRowItem(
                                    song = song,
                                    isPlaying = song.id == currentPlayingSongId,
                                    defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                                    customSongThumbnailUri = customSongThumbnailUri,
                                    onClick = { onSongClick(song, songs) }
                                )
                            }
                            if (playlistEntity != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (index > 0) {
                                        IconButton(
                                            onClick = {
                                                val mutable = ArrayList(songs)
                                                val moved = mutable.removeAt(index)
                                                mutable.add(index - 1, moved)
                                                onReorderPlaylistSongs(playlistEntity.id, mutable)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowUpward,
                                                contentDescription = "Move Up",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    if (index < songs.size - 1) {
                                        IconButton(
                                            onClick = {
                                                val mutable = ArrayList(songs)
                                                val moved = mutable.removeAt(index)
                                                mutable.add(index + 1, moved)
                                                onReorderPlaylistSongs(playlistEntity.id, mutable)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowDownward,
                                                contentDescription = "Move Down",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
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

        val fabAlignment = if (handOrientation == HandOrientation.LEFT) Alignment.BottomStart else Alignment.BottomEnd
        val fabBottomPadding = if (isNowPlayingPillPresent) 176.dp else 104.dp

        val isFabExpanded by remember {
            derivedStateOf {
                listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 100
            }
        }

        val isScrolled by remember {
            derivedStateOf {
                listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 30
            }
        }

        AnimatedVisibility(
            visible = songs.isNotEmpty(),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(fabAlignment)
                .padding(
                    start = if (handOrientation == HandOrientation.LEFT) 20.dp else 0.dp,
                    end = if (handOrientation == HandOrientation.RIGHT) 20.dp else 0.dp,
                    bottom = fabBottomPadding
                )
        ) {
            val onClickShuffle = {
                val shuffled = songs.shuffled()
                if (shuffled.isNotEmpty()) {
                    onShuffleAll(shuffled)
                }
            }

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
        }

        val scrollTopBottomPadding = fabBottomPadding + 68.dp
        val scrollTopPadding = if (handOrientation == HandOrientation.LEFT) Modifier.padding(start = 20.dp, bottom = scrollTopBottomPadding) else Modifier.padding(end = 20.dp, bottom = scrollTopBottomPadding)

        AnimatedVisibility(
            visible = isScrolled && songs.isNotEmpty(),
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
                        listState.animateScrollToItem(0)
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

        // Add Songs Sheet
        if (showAddSongsSheet && playlistEntity != null) {
            AddSongsToPlaylistSheet(
                allSongs = allSongs,
                playlistSongs = songs,
                onToggleSong = { songId, isAdded ->
                    if (isAdded) {
                        onAddSongToPlaylist(playlistEntity.id, songId)
                    }
                },
                onDismiss = { showAddSongsSheet = false }
            )
        }
    }
}

@Composable
fun EmptyPlaylistIllustration(
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            val pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)

            // Card 1: Red/Orange dashed outline
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .offset(x = 24.dp)
                    .drawWithContent {
                        drawContent()
                        drawRoundRect(
                            color = Color(0xFFE94057),
                            style = Stroke(width = 2.dp.toPx(), pathEffect = pathEffect),
                            cornerRadius = CornerRadius(20.dp.toPx())
                        )
                    }
            )

            // Card 2: Blue dashed outline
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .offset(x = 12.dp)
                    .drawWithContent {
                        drawContent()
                        drawRoundRect(
                            color = Color(0xFF42A5F5),
                            style = Stroke(width = 2.dp.toPx(), pathEffect = pathEffect),
                            cornerRadius = CornerRadius(20.dp.toPx())
                        )
                    }
            )

            // Card 3: Yellow dashed outline
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .drawWithContent {
                        drawContent()
                        drawRoundRect(
                            color = Color(0xFFFBC02D),
                            style = Stroke(width = 2.dp.toPx(), pathEffect = pathEffect),
                            cornerRadius = CornerRadius(20.dp.toPx())
                        )
                    }
            )

            // Card 4: Solid Mint Green Card with + Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .offset(x = (-12).dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable { onAddClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add songs",
                    tint = Color.Black,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSongsToPlaylistSheet(
    allSongs: List<SongEntity>,
    playlistSongs: List<SongEntity>,
    onToggleSong: (songId: Long, isAdded: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    val playlistSongIds = remember(playlistSongs) { playlistSongs.map { it.id }.toSet() }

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
            Text(
                text = "Add Songs to Playlist",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (allSongs.isEmpty()) {
                Text(
                    text = "No songs in library.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                ) {
                    items(allSongs, key = { it.id }) { song ->
                        var isAdded by remember(playlistSongIds) { mutableStateOf(playlistSongIds.contains(song.id)) }

                        androidx.compose.material3.ListItem(
                            headlineContent = {
                                Text(
                                    text = song.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            supportingContent = {
                                Text(
                                    text = song.artist,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            trailingContent = {
                                Checkbox(
                                    checked = isAdded,
                                    onCheckedChange = {
                                        isAdded = it
                                        onToggleSong(song.id, it)
                                    }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isAdded = !isAdded
                                    onToggleSong(song.id, isAdded)
                                }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Done",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AutoPlaylistRow(
    title: String,
    songCount: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (songCount == 1) "1 song" else "$songCount songs",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AutoPlaylistCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeColor: Color,
    backgroundColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.height(150.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    lineHeight = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
