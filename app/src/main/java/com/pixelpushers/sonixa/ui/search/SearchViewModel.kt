package com.pixelpushers.sonixa.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpushers.sonixa.data.local.dao.SongDao
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.data.preferences.UserSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.pixelpushers.sonixa.data.repository.LyricsRepository
import com.pixelpushers.sonixa.data.local.entity.LyricsEntity

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val songDao: SongDao,
    private val settingsRepository: UserSettingsRepository,
    private val lyricsRepository: LyricsRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _lyricSnippetMap = MutableStateFlow<Map<Long, String>>(emptyMap())
    val lyricSnippetMap: StateFlow<Map<Long, String>> = _lyricSnippetMap.asStateFlow()

    val searchResults: StateFlow<List<SongEntity>> = _query.flatMapLatest { q ->
        val trimmed = q.trim()
        if (trimmed.isBlank()) {
            _lyricSnippetMap.value = emptyMap()
            flowOf(emptyList())
        } else {
            songDao.searchSongs(trimmed).map { directSongs ->
                val matchingLyrics = try {
                    lyricsRepository.searchLyrics(trimmed)
                } catch (_: Exception) {
                    emptyList()
                }

                val snippets = mutableMapOf<Long, String>()
                val extraSongs = mutableListOf<SongEntity>()

                matchingLyrics.forEach { entity ->
                    val rawText = entity.syncedLyrics ?: entity.plainLyrics ?: ""
                    val matchingLine = rawText.split("\n")
                        .map { it.replace(Regex("\\[\\d+:\\d+(?:\\.\\d+)?\\]"), "").trim() }
                        .firstOrNull { it.contains(trimmed, ignoreCase = true) }

                    if (!matchingLine.isNullOrBlank()) {
                        snippets[entity.songId] = matchingLine
                        if (directSongs.none { it.id == entity.songId }) {
                            val extraSong = songDao.getSongById(entity.songId)
                            if (extraSong != null) {
                                extraSongs.add(extraSong)
                            }
                        }
                    }
                }

                _lyricSnippetMap.value = snippets
                (directSongs + extraSongs).distinctBy { it.id }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentSearches: StateFlow<List<String>> = settingsRepository.userSettingsFlow
        .map { it.recentSearches }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateQuery(newQuery: String) {
        _query.value = newQuery
    }

    fun clearQuery() {
        _query.value = ""
    }

    fun addRecentSearch(query: String) {
        if (query.isNotBlank()) {
            viewModelScope.launch {
                settingsRepository.addRecentSearch(query.trim())
            }
        }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch {
            settingsRepository.removeRecentSearch(query)
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            settingsRepository.clearRecentSearches()
        }
    }

    fun deleteSong(song: SongEntity) {
        viewModelScope.launch {
            songDao.deleteSongById(song.id)
        }
    }
}
