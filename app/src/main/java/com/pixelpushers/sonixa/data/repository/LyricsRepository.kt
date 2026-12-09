package com.pixelpushers.sonixa.data.repository

import com.pixelpushers.sonixa.data.local.dao.LyricsDao
import com.pixelpushers.sonixa.data.local.entity.LyricsEntity
import javax.inject.Inject

interface LyricsRepository {
    suspend fun getLyricsForSongOnce(songId: Long): LyricsEntity?
    suspend fun searchLyrics(query: String): List<LyricsEntity>
    suspend fun insertLyrics(lyrics: LyricsEntity)
}

class LyricsRepositoryImpl @Inject constructor(
    private val lyricsDao: LyricsDao
) : LyricsRepository {
    override suspend fun getLyricsForSongOnce(songId: Long): LyricsEntity? = lyricsDao.getLyricsForSongOnce(songId)
    override suspend fun searchLyrics(query: String): List<LyricsEntity> = lyricsDao.searchLyrics(query)
    override suspend fun insertLyrics(lyrics: LyricsEntity) = lyricsDao.insertLyrics(lyrics)
}
