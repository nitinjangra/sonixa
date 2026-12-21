package com.pixelpushers.sonixa.data.local.entity

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "lyrics")
data class LyricsEntity(
    @PrimaryKey val songId: Long,
    val syncedLyrics: String?,
    val plainLyrics: String?,
    val isSynced: Boolean
)
