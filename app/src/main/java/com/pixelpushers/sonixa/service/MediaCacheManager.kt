package com.pixelpushers.sonixa.service

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

@OptIn(UnstableApi::class)
object MediaCacheManager {

    @Volatile
    private var simpleCacheInstance: SimpleCache? = null

    @Synchronized
    fun getCache(context: Context): SimpleCache {
        return simpleCacheInstance ?: synchronized(this) {
            simpleCacheInstance ?: run {
                val cacheDir = File(context.cacheDir, "media_cache").apply { if (!exists()) mkdirs() }
                val evictor = LeastRecentlyUsedCacheEvictor(100L * 1024 * 1024) // 100MB cache limit
                val databaseProvider = StandaloneDatabaseProvider(context)

                // Prevent CacheLockedException across rapid service restarts
                if (SimpleCache.isCacheFolderLocked(cacheDir)) {
                    try {
                        val lockFile = File(cacheDir, ".lock")
                        if (lockFile.exists()) {
                            lockFile.delete()
                        }
                    } catch (_: Exception) {}
                }

                SimpleCache(cacheDir, evictor, databaseProvider).also {
                    simpleCacheInstance = it
                }
            }
        }
    }

    @Synchronized
    fun getCacheDataSourceFactory(context: Context): CacheDataSource.Factory {
        val cache = getCache(context)
        val upstreamFactory = DefaultDataSource.Factory(context)
        return CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    @Synchronized
    fun releaseCache() {
        try {
            simpleCacheInstance?.release()
            simpleCacheInstance = null
        } catch (_: Exception) {}
    }
}
