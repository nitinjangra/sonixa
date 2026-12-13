package com.pixelpushers.sonixa.ui.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpushers.sonixa.data.local.dao.PlaylistDao
import com.pixelpushers.sonixa.data.local.dao.SongDao
import com.pixelpushers.sonixa.data.local.entity.PlaylistEntity
import com.pixelpushers.sonixa.data.local.entity.PlaylistSongCrossRef
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.data.repository.NotificationRepository
import com.pixelpushers.sonixa.di.IoDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistsViewModel @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val songDao: SongDao,
    private val notificationRepository: NotificationRepository,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    val playlists: StateFlow<List<PlaylistEntity>> = playlistDao.getAllPlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<SongEntity>> = songDao.getFavoriteSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayed: StateFlow<List<SongEntity>> = songDao.getRecentlyPlayedSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mostPlayed: StateFlow<List<SongEntity>> = songDao.getMostPlayedSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyAdded: StateFlow<List<SongEntity>> = songDao.getRecentlyAddedSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createPlaylist(name: String) {
        viewModelScope.launch(ioDispatcher) {
            if (name.isNotBlank()) {
                playlistDao.insertPlaylist(PlaylistEntity(name = name.trim()))
                notificationRepository.showOsd("📁 Playlist created: ${name.trim()}")
            }
        }
    }

    fun createPlaylistWithSongs(name: String, songIds: List<Long>) {
        viewModelScope.launch(ioDispatcher) {
            if (name.isNotBlank()) {
                val playlistId = playlistDao.insertPlaylist(PlaylistEntity(name = name.trim()))
                songIds.forEachIndexed { index, songId ->
                    playlistDao.addSongToPlaylist(PlaylistSongCrossRef(playlistId = playlistId, songId = songId, position = index))
                }
                notificationRepository.showOsd("📁 Playlist created: ${name.trim()}")
            }
        }
    }

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch(ioDispatcher) {
            playlistDao.addSongToPlaylist(PlaylistSongCrossRef(playlistId = playlistId, songId = songId))
            notificationRepository.showOsd("📁 Added to playlist")
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch(ioDispatcher) {
            playlistDao.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch(ioDispatcher) {
            playlistDao.deletePlaylist(playlistId)
            notificationRepository.showOsd("🗑️ Playlist deleted")
        }
    }

    fun getSongsForPlaylist(playlistId: Long) = playlistDao.getSongsForPlaylist(playlistId)

    fun getSongCountForPlaylist(playlistId: Long) = playlistDao.getSongCountForPlaylist(playlistId)

    fun reorderPlaylistSongs(playlistId: Long, songs: List<SongEntity>) {
        viewModelScope.launch(ioDispatcher) {
            songs.forEachIndexed { index, song ->
                playlistDao.addSongToPlaylist(PlaylistSongCrossRef(playlistId = playlistId, songId = song.id, position = index))
            }
        }
    }
}
