package com.pixelpushers.sonixa.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.pixelpushers.sonixa.data.local.dao.SongDao
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.data.preferences.UserSettingsRepository
import com.pixelpushers.sonixa.data.repository.AppNotification
import com.pixelpushers.sonixa.data.repository.NotificationRepository
import com.pixelpushers.sonixa.data.scanner.MediaStoreScanner
import com.pixelpushers.sonixa.di.IoDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LibrarySection {
    SONGS, ARTISTS, ALBUMS, FOLDERS
}

data class AlbumItem(
    val albumName: String,
    val artistName: String,
    val albumId: Long,
    val artworkUri: String?,
    val songCount: Int
)

data class ArtistItem(
    val artistName: String,
    val songCount: Int,
    val albumCount: Int
)

data class FolderItem(
    val folderPath: String,
    val folderName: String,
    val songCount: Int,
    val rawPath: String = folderPath
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val songDao: SongDao,
    private val scanner: MediaStoreScanner,
    private val notificationRepository: NotificationRepository,
    private val userSettingsRepository: UserSettingsRepository,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    val songs: StateFlow<List<SongEntity>> = songDao.getAllSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val pagedSongs: Flow<PagingData<SongEntity>> = userSettingsRepository.userSettingsFlow
        .map { it.songSortOption.name }
        .distinctUntilChanged()
        .flatMapLatest { sortOptionName ->
            Pager(
                config = PagingConfig(
                    pageSize = 50,
                    enablePlaceholders = false,
                    maxSize = 200
                ),
                pagingSourceFactory = { songDao.getPagedSongs(sortOptionName) }
            ).flow
        }
        .cachedIn(viewModelScope)

    val scanProgress = scanner.scanProgress
    val notifications: StateFlow<List<AppNotification>> = notificationRepository.notifications
    val osdEvent = notificationRepository.osdEvent

    fun scanMusicOnFirstRunIfEmpty() {
        viewModelScope.launch(ioDispatcher) {
            val dbSongs = songDao.getAllSongs().first()
            if (dbSongs.isEmpty()) {
                scanner.scanMusic()
            }
        }
    }

    fun scanMusic() {
        viewModelScope.launch(ioDispatcher) {
            scanner.scanMusic()
        }
    }

    fun cancelScan() {
        scanner.cancelScan()
    }

    fun toggleFavorite(song: SongEntity) {
        viewModelScope.launch(ioDispatcher) {
            songDao.setFavorite(song.id, !song.isFavorite)
        }
    }

    fun clearNotifications() {
        viewModelScope.launch(ioDispatcher) {
            notificationRepository.clearNotifications()
        }
    }

    fun replaceReleaseNotesNotification(title: String, message: String) {
        notificationRepository.replaceReleaseNotesNotification(title, message)
    }

    fun deleteSongs(songIds: List<Long>) {
        viewModelScope.launch(ioDispatcher) {
            songDao.deleteSongsByIds(songIds)
        }
    }
}
