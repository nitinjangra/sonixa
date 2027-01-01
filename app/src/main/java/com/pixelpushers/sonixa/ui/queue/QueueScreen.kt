package com.pixelpushers.sonixa.ui.queue

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.offset
import coil.compose.AsyncImage
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.data.preferences.HandOrientation
import com.pixelpushers.sonixa.ui.components.DefaultSongPlaceholder
import com.pixelpushers.sonixa.ui.library.SongRowItem

@Composable
fun QueueScreen(
    queue: List<SongEntity>,
    currentIndex: Int,
    onSongSelect: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onClearQueue: () -> Unit,
    onReorderQueue: (Int, Int) -> Unit = { _, _ -> },
    onBack: () -> Unit,
    onBrowseLibrary: () -> Unit = onBack,
    onSaveQueueAsPlaylist: (String) -> Unit = {},
    handOrientation: HandOrientation = HandOrientation.RIGHT,
    defaultSongThumbnailIndex: Int = 0,
    customSongThumbnailUri: String? = null,
    modifier: Modifier = Modifier
) {
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    BackHandler {
        onBack()
    }
    Box(
        modifier = modifier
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

            // Header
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

                Text(
                    text = "Play Queue",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (queue.isNotEmpty()) {
                        TextButton(onClick = {
                            newPlaylistName = "Queue ${java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault()).format(java.util.Date())}"
                            showCreatePlaylistDialog = true
                        }) {
                            Text("Save", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                    TextButton(onClick = onClearQueue) {
                        Text("Clear", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (queue.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = "Empty Queue",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your queue is empty",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Play songs from your library or playlists to build your listening queue.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onBrowseLibrary,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Browse Library", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 120.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (currentIndex > 0) {
                        item {
                            Text(
                                text = "PREVIOUSLY PLAYED ($currentIndex)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        itemsIndexed(queue) { index, song ->
                            if (index < currentIndex) {
                                QueueRowItem(
                                    song = song,
                                    index = index,
                                    queueSize = queue.size,
                                    isHistory = true,
                                    handOrientation = handOrientation,
                                    defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                                    customSongThumbnailUri = customSongThumbnailUri,
                                    onSongSelect = onSongSelect,
                                    onRemoveFromQueue = onRemoveFromQueue
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    item {
                        Text(
                            text = "NOW PLAYING",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        queue.getOrNull(currentIndex)?.let { currentSong ->
                            SongRowItem(
                                song = currentSong,
                                isPlaying = true,
                                onClick = { }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val upNextCount = (queue.size - currentIndex - 1).coerceAtLeast(0)
                        Text(
                            text = "UP NEXT ($upNextCount)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    itemsIndexed(queue) { index, song ->
                        if (index > currentIndex) {
                            QueueRowItem(
                                song = song,
                                index = index,
                                queueSize = queue.size,
                                isHistory = false,
                                handOrientation = handOrientation,
                                defaultSongThumbnailIndex = defaultSongThumbnailIndex,
                                customSongThumbnailUri = customSongThumbnailUri,
                                onSongSelect = onSongSelect,
                                onRemoveFromQueue = onRemoveFromQueue,
                                onReorderQueue = onReorderQueue
                            )
                        }
                    }
                }
            }
        }

        if (showCreatePlaylistDialog) {
            AlertDialog(
                onDismissRequest = { showCreatePlaylistDialog = false },
                title = { Text("Save Queue as Playlist") },
                text = {
                    OutlinedTextField(
                        value = newPlaylistName,
                        onValueChange = { newPlaylistName = it },
                        label = { Text("Playlist Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        if (newPlaylistName.isNotBlank()) {
                            onSaveQueueAsPlaylist(newPlaylistName.trim())
                            showCreatePlaylistDialog = false
                        }
                    }) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreatePlaylistDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun QueueRowItem(
    song: SongEntity,
    index: Int,
    queueSize: Int = 0,
    isHistory: Boolean = false,
    handOrientation: HandOrientation = HandOrientation.RIGHT,
    defaultSongThumbnailIndex: Int = 0,
    customSongThumbnailUri: String? = null,
    onSongSelect: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onReorderQueue: (Int, Int) -> Unit = { _, _ -> }
) {
    val isLeft = handOrientation == HandOrientation.LEFT
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    var itemDragX by remember { mutableFloatStateOf(0f) }
    var handleDragY by remember { mutableFloatStateOf(0f) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(itemDragX.toInt(), 0) }
            .pointerInput(song) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (itemDragX > 150f || itemDragX < -150f) {
                            onRemoveFromQueue(index)
                        }
                        itemDragX = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        itemDragX += dragAmount
                    }
                )
            }
            .clickable { onSongSelect(index) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val dragHandle = @Composable {
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = "Reorder",
                tint = if (isHistory) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .pointerInput(index, queueSize) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                handleDragY += dragAmount
                                if (handleDragY > 50f && index < queueSize - 1) {
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    onReorderQueue(index, index + 1)
                                    handleDragY = 0f
                                } else if (handleDragY < -50f && index > 0) {
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    onReorderQueue(index, index - 1)
                                    handleDragY = 0f
                                }
                            },
                            onDragEnd = { handleDragY = 0f },
                            onDragCancel = { handleDragY = 0f }
                        )
                    }
            )
        }

        val removeButton = @Composable {
            IconButton(onClick = { onRemoveFromQueue(index) }) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        val artworkView = @Composable {
            if (!song.artworkUri.isNullOrBlank()) {
                AsyncImage(
                    model = song.artworkUri,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            } else {
                DefaultSongPlaceholder(
                    styleIndex = defaultSongThumbnailIndex,
                    customUri = customSongThumbnailUri,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    iconSize = 20.dp
                )
            }
        }

        val detailsView = @Composable {
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(
                    text = song.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isHistory) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artist,
                    fontSize = 13.sp,
                    color = if (isHistory) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (isLeft) {
            removeButton()
            artworkView()
            detailsView()
            dragHandle()
        } else {
            dragHandle()
            Spacer(modifier = Modifier.width(12.dp))
            artworkView()
            Spacer(modifier = Modifier.width(12.dp))
            detailsView()
            removeButton()
        }
    }
}
