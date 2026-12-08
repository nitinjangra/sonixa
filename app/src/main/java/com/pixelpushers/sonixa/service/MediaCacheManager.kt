package com.pixelpushers.sonixa.service

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.cache.CacheKeyFactory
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

                // Safely instantiate SimpleCache, handling lock/database exceptions without force-deleting .lock
                val cache = try {
                    SimpleCache(cacheDir, evictor, databaseProvider)
                } catch (_: Exception) {
                    // Fallback to a secondary unique cache directory if primary is locked or inaccessible
                    val fallbackDir = File(context.cacheDir, "media_cache_fallback_${System.currentTimeMillis()}").apply { if (!exists()) mkdirs() }
                    SimpleCache(fallbackDir, evictor, databaseProvider)
                }

                cache.also {
                    simpleCacheInstance = it
                }
            }
        }
    }

    @Synchronized
    fun getCacheDataSourceFactory(context: Context): CacheDataSource.Factory {
        val cache = getCache(context)
        val upstreamFactory = DefaultDataSource.Factory(context)
        val cacheKeyFactory = CacheKeyFactory { dataSpec ->
            if (dataSpec.key != null) return@CacheKeyFactory dataSpec.key!!
            val uri = dataSpec.uri
            val scheme = uri.scheme
            if (scheme == "file" || scheme == "content") {
                try {
                    if (scheme == "file" && uri.path != null) {
                        val f = File(uri.path!!)
                        if (f.exists()) {
                            return@CacheKeyFactory "${uri}_${f.lastModified()}_${f.length()}"
                        }
                    }
                } catch (_: Exception) {}
            }
            CacheKeyFactory.DEFAULT.buildCacheKey(dataSpec)
        }
        return CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setCacheKeyFactory(cacheKeyFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    @Synchronized
    fun releaseCache() {
        try {
            simpleCacheInstance?.release()
            simpleCacheInstance = null
        } catch (_: Exception) {}
    }

    @Synchronized
    fun clearMediaCache(context: Context) {
        try {
            releaseCache()
            val cacheDir = File(context.cacheDir, "media_cache")
            val databaseProvider = StandaloneDatabaseProvider(context)
            if (cacheDir.exists()) {
                SimpleCache.delete(cacheDir, databaseProvider)
            }
        } catch (_: Exception) {}
    }
}
