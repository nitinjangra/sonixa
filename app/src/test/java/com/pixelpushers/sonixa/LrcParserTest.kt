package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.domain.model.LrcParser
import org.junit.Assert.assertEquals
import org.junit.Test

class LrcParserTest {

    @Test
    fun testParseSyncedLyrics() {
        val lrc = """
            [00:12.34] First line of song
            [01:05.50] Second line of song
        """.trimIndent()

        val parsed = LrcParser.parse(lrc)
        assertEquals(2, parsed.size)
        assertEquals(12340L, parsed[0].timestampMs)
        assertEquals("First line of song", parsed[0].text)
        assertEquals(65500L, parsed[1].timestampMs)
        assertEquals("Second line of song", parsed[1].text)
    }

    @Test
    fun testParseDualLineLyrics() {
        val lrc = """
            [00:12.34] こんにちは世界
            [00:12.34] Konnichiwa sekai (Hello World)
        """.trimIndent()

        val parsed = LrcParser.parse(lrc)
        assertEquals(1, parsed.size)
        assertEquals(12340L, parsed[0].timestampMs)
        assertEquals("こんにちは世界", parsed[0].text)
        assertEquals("Konnichiwa sekai (Hello World)", parsed[0].translation)
    }
}
