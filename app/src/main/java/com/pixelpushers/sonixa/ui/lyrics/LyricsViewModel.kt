package com.pixelpushers.sonixa.ui.lyrics

import android.media.MediaMetadataRetriever
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpushers.sonixa.data.local.dao.LyricsDao
import com.pixelpushers.sonixa.data.local.entity.LyricsEntity
import com.pixelpushers.sonixa.domain.model.LrcParser
import com.pixelpushers.sonixa.domain.model.LyricsLine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LyricsUiState(
    val songId: Long = -1L,
    val lyricsLines: List<LyricsLine> = emptyList(),
    val plainText: String = "",
    val isSynced: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class LyricsViewModel @Inject constructor(
    private val lyricsDao: LyricsDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(LyricsUiState())
    val uiState: StateFlow<LyricsUiState> = _uiState.asStateFlow()

    fun loadLyricsForSong(songId: Long, filePath: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, songId = songId)

            val cached = lyricsDao.getLyricsForSongOnce(songId)
            if (cached != null) {
                val lines = if (cached.isSynced && cached.syncedLyrics != null) {
                    LrcParser.parse(cached.syncedLyrics)
                } else emptyList()

                _uiState.value = LyricsUiState(
                    songId = songId,
                    lyricsLines = lines,
                    plainText = cached.plainLyrics ?: "",
                    isSynced = cached.isSynced,
                    isLoading = false
                )
                return@launch
            }

            var embedded: String? = null
            if (!filePath.isNullOrEmpty()) {
                try {
                    val retriever = MediaMetadataRetriever()
                    retriever.setDataSource(filePath)
                    embedded = retriever.extractMetadata(36) // METADATA_KEY_LYRICS
                    retriever.release()
                } catch (_: Exception) {}
            }

            if (!embedded.isNullOrBlank()) {
                val isSynced = embedded.contains("[") && embedded.contains("]")
                val lines = if (isSynced) LrcParser.parse(embedded) else emptyList()
                val entity = LyricsEntity(
                    songId = songId,
                    syncedLyrics = if (isSynced) embedded else null,
                    plainLyrics = if (!isSynced) embedded else null,
                    isSynced = isSynced
                )
                lyricsDao.insertLyrics(entity)

                _uiState.value = LyricsUiState(
                    songId = songId,
                    lyricsLines = lines,
                    plainText = if (!isSynced) embedded else "",
                    isSynced = isSynced,
                    isLoading = false
                )
            } else {
                _uiState.value = LyricsUiState(songId = songId, isLoading = false)
            }
        }
    }

    fun saveLyrics(songId: Long, text: String) {
        viewModelScope.launch {
            val isSynced = text.contains("[") && text.contains("]")
            val lines = if (isSynced) LrcParser.parse(text) else emptyList()

            val entity = LyricsEntity(
                songId = songId,
                syncedLyrics = if (isSynced) text else null,
                plainLyrics = if (!isSynced) text else null,
                isSynced = isSynced
            )
            lyricsDao.insertLyrics(entity)

            _uiState.value = LyricsUiState(
                songId = songId,
                lyricsLines = lines,
                plainText = if (!isSynced) text else "",
                isSynced = isSynced,
                isLoading = false
            )
        }
    }
}
