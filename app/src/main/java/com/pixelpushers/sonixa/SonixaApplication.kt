package com.pixelpushers.sonixa

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.pixelpushers.sonixa.data.repository.NotificationCategory
import com.pixelpushers.sonixa.data.repository.NotificationRepository
import com.pixelpushers.sonixa.util.LocalLogger
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class SonixaApplication : Application(), ImageLoaderFactory {

    @Inject
    lateinit var localLogger: LocalLogger

    @Inject
    lateinit var notificationRepository: NotificationRepository

    @Inject
    lateinit var backupManager: com.pixelpushers.sonixa.util.BackupManager

    @Inject
    lateinit var userSettingsRepository: com.pixelpushers.sonixa.data.preferences.UserSettingsRepository

    @Inject
    lateinit var songDao: com.pixelpushers.sonixa.data.local.dao.SongDao

    @Inject
    lateinit var analyticsEngine: com.pixelpushers.sonixa.util.AnalyticsEngine

    override fun onCreate() {
        super.onCreate()
        localLogger.log("App", "Sonixa Application created & local crash logger initialized.")
        analyticsEngine.logEvent("AppStarted", "Sonixa v2.7.0 application initialized.")

        // Automatically prune app cache on startup if it exceeds 100MB
        com.pixelpushers.sonixa.util.CacheManager.autoPruneIfNeeded(this, 100L * 1024 * 1024)

        // Pre-warm Room database queries and perform background tasks asynchronously with hourly periodic checks
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                songDao.getAllSongs().firstOrNull()
            } catch (_: Exception) {}
            backupManager.performAutoBackupIfNeeded()
            com.pixelpushers.sonixa.util.UpdateChecker.performAutoUpdateCheckIfNeeded(
                currentVersionName = "2.7.0",
                userSettingsRepository = userSettingsRepository,
                notificationRepository = notificationRepository
            )
            while (true) {
                kotlinx.coroutines.delay(60 * 60 * 1000L)
                try {
                    backupManager.performAutoBackupIfNeeded()
                } catch (_: Exception) {}
            }
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(100L * 1024 * 1024) // 100MB disk cache
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
    }
}
