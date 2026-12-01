package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.util.CacheManager
import org.junit.Assert.assertEquals
import org.junit.Test

class CacheManagerTest {

    @Test
    fun testFormatSizeZeroBytes() {
        assertEquals("0 KB", CacheManager.formatSize(0L))
        assertEquals("0 KB", CacheManager.formatSize(-100L))
    }

    @Test
    fun testFormatSizeKilobytes() {
        val bytes = 512L * 1024L
        assertEquals("512 KB", CacheManager.formatSize(bytes))
    }

    @Test
    fun testFormatSizeMegabytes() {
        val bytes = 45L * 1024L * 1024L
        assertEquals("45.0 MB", CacheManager.formatSize(bytes))
    }

    @Test
    fun testFormatSizeGigabytes() {
        val bytes = 2L * 1024L * 1024L * 1024L
        assertEquals("2.00 GB", CacheManager.formatSize(bytes))
    }
}
