package com.pixelpushers.sonixa.util

import android.content.Context
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import java.io.File
import java.util.Locale

object CacheManager {

    fun getCacheSize(context: Context): Long {
        var totalSize = 0L
        try {
            val internalCache = context.cacheDir
            if (internalCache != null && internalCache.exists()) {
                totalSize += getFolderSize(internalCache)
            }
            val externalCache = context.externalCacheDir
            if (externalCache != null && externalCache.exists()) {
                totalSize += getFolderSize(externalCache)
            }
        } catch (_: Exception) {}
        return totalSize
    }

    private fun getFolderSize(file: File): Long {
        var size = 0L
        if (file.isDirectory) {
            file.listFiles()?.forEach { child ->
                size += getFolderSize(child)
            }
        } else if (file.isFile) {
            size += file.length()
        }
        return size
    }

    fun formatSize(bytes: Long): String {
        if (bytes <= 0) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format(Locale.getDefault(), "%.2f GB", gb)
            mb >= 1.0 -> String.format(Locale.getDefault(), "%.1f MB", mb)
            else -> String.format(Locale.getDefault(), "%.0f KB", kb)
        }
    }

    fun clearCache(context: Context): Boolean {
        return try {
            val internalCache = context.cacheDir
            if (internalCache != null && internalCache.exists()) {
                deleteDirContents(internalCache)
            }
            val externalCache = context.externalCacheDir
            if (externalCache != null && externalCache.exists()) {
                deleteDirContents(externalCache)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun deleteDirContents(dir: File) {
        dir.listFiles()?.forEach { file ->
            if (file.isDirectory) {
                deleteDirContents(file)
            }
            file.delete()
        }
    }

    fun autoPruneIfNeeded(context: Context, maxSizeBytes: Long = 250L * 1024 * 1024) {
        val currentSize = getCacheSizeExcludingCoil(context)
        if (currentSize > maxSizeBytes) {
            clearCacheExcludingCoil(context)
        }
    }

    private fun getCacheSizeExcludingCoil(context: Context): Long {
        var totalSize = 0L
        try {
            val internalCache = context.cacheDir
            if (internalCache != null && internalCache.exists()) {
                totalSize += getFolderSizeExcluding(internalCache, setOf("image_cache"))
            }
            val externalCache = context.externalCacheDir
            if (externalCache != null && externalCache.exists()) {
                totalSize += getFolderSizeExcluding(externalCache, setOf("image_cache"))
            }
        } catch (_: Exception) {}
        return totalSize
    }

    private fun getFolderSizeExcluding(file: File, excludeDirNames: Set<String>): Long {
        var size = 0L
        if (file.isDirectory) {
            if (!excludeDirNames.contains(file.name)) {
                file.listFiles()?.forEach { child ->
                    size += getFolderSizeExcluding(child, excludeDirNames)
                }
            }
        } else if (file.isFile) {
            size += file.length()
        }
        return size
    }

    private fun clearCacheExcludingCoil(context: Context) {
        try {
            val internalCache = context.cacheDir
            if (internalCache != null && internalCache.exists()) {
                deleteDirContentsExcluding(internalCache, setOf("image_cache"))
            }
            val externalCache = context.externalCacheDir
            if (externalCache != null && externalCache.exists()) {
                deleteDirContentsExcluding(externalCache, setOf("image_cache"))
            }
        } catch (_: Exception) {}
    }

    private fun deleteDirContentsExcluding(dir: File, excludeDirNames: Set<String>) {
        dir.listFiles()?.forEach { file ->
            if (file.isDirectory) {
                if (!excludeDirNames.contains(file.name)) {
                    deleteDirContents(file)
                    file.delete()
                }
            } else {
                file.delete()
            }
        }
    }

    fun getFlacAudioSize(songs: List<SongEntity>): Long {
        var size = 0L
        songs.filter { it.isFlac }.forEach { song ->
            try {
                val f = File(song.path)
                if (f.exists()) size += f.length()
            } catch (_: Exception) {}
        }
        return size
    }

    fun getCompressedAudioSize(songs: List<SongEntity>): Long {
        var size = 0L
        songs.filter { !it.isFlac }.forEach { song ->
            try {
                val f = File(song.path)
                if (f.exists()) size += f.length()
            } catch (_: Exception) {}
        }
        return size
    }

    fun getDatabaseSize(context: Context): Long {
        return try {
            val dbFile = context.getDatabasePath("sonic_canvas.db")
            if (dbFile.exists()) dbFile.length() else 0L
        } catch (_: Exception) {
            0L
        }
    }

    fun getArtworkCacheSize(context: Context): Long {
        return try {
            val thumbDir = File(context.filesDir, "custom_thumbnails")
            if (thumbDir.exists()) getFolderSize(thumbDir) else getCacheSize(context)
        } catch (_: Exception) {
            0L
        }
    }
}
