package com.pixelpushers.sonixa.domain.model

data class LyricsLine(
    val timestampMs: Long,
    val text: String,
    val translation: String? = null
)

object LrcParser {
    // Regex matches LRC timestamps like [01:23.45] or [01:23.456]
    private val LRC_LINE_REGEX = Regex("""\[(\d{2}):(\d{2})(?:\.(\d{2,3}))?\](.*)""")

    fun parse(lrcText: String): List<LyricsLine> {
        if (lrcText.isBlank()) return emptyList()

        val rawLines = mutableListOf<Pair<Long, String>>()

        lrcText.lines().forEach { line ->
            val trimmed = line.trim()
            val matches = LRC_LINE_REGEX.findAll(trimmed)

            for (match in matches) {
                val min = match.groupValues[1].toLongOrNull() ?: 0L
                val sec = match.groupValues[2].toLongOrNull() ?: 0L
                val msString = match.groupValues[3]
                val ms = when {
                    msString.length == 2 -> msString.toLongOrNull()?.times(10) ?: 0L
                    msString.length == 3 -> msString.toLongOrNull() ?: 0L
                    else -> 0L
                }

                val totalMs = (min * 60 * 1000) + (sec * 1000) + ms
                val textContent = match.groupValues[4].trim()
                if (textContent.isNotEmpty()) {
                    rawLines.add(Pair(totalMs, textContent))
                }
            }
        }

        val sorted = rawLines.sortedBy { it.first }
        val merged = mutableListOf<LyricsLine>()

        // Merge adjacent lines with the exact same or very close timestamp into dual-line lyrics
        for (item in sorted) {
            val last = merged.lastOrNull()
            if (last != null && last.timestampMs == item.first && last.translation == null) {
                merged[merged.size - 1] = last.copy(translation = item.second)
            } else {
                merged.add(LyricsLine(timestampMs = item.first, text = item.second))
            }
        }

        return merged
    }
}
