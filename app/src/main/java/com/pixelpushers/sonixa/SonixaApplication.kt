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
import javax.inject.Inject

@HiltAndroidApp
class SonixaApplication : Application(), ImageLoaderFactory {

    @Inject
    lateinit var localLogger: LocalLogger

    @Inject
    lateinit var notificationRepository: NotificationRepository

    override fun onCreate() {
        super.onCreate()
        localLogger.log("App", "Sonixa Application created & local crash logger initialized.")

        if (localLogger.hasCrashedOnLastRun()) {
            val logPath = localLogger.getLogDirectoryPath()
            notificationRepository.addNotification(
                title = "⚠️ App Recovered from Previous Crash",
                message = "Sonixa encountered an unexpected error during the last session. Debug log stored at:\n$logPath/Sonixa_Debug_Log.txt",
                category = NotificationCategory.SYSTEM
            )
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(512L * 1024 * 1024) // 512MB disk cache
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
    }
}
