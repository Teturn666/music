package com.example.music.data

data class LyricLine(
    val time: Long,
    val text: String
)

data class Lyric(
    val lines: List<LyricLine>,
    val hasLyric: Boolean = lines.isNotEmpty()
) {
    fun getCurrentLineIndex(currentTime: Long): Int {
        if (lines.isEmpty() || currentTime < lines[0].time) {
            return -1
        }
        for (i in lines.indices) {
            if (i == lines.size - 1) {
                return i
            }
            if (currentTime >= lines[i].time && currentTime < lines[i + 1].time) {
                return i
            }
        }
        return -1
    }

    fun getLineAtTime(currentTime: Long): LyricLine? {
        val index = getCurrentLineIndex(currentTime)
        return if (index >= 0) lines[index] else null
    }
}