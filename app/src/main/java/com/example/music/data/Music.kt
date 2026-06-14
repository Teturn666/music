package com.example.music.data

data class Music(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val path: String,
    val albumArtPath: String? = null,
    val isLocal: Boolean = true,
    val lyricUrl: String? = null,
    val isFavorite: Boolean = false
) {
    fun durationToString(): String {
        val minutes = duration / 60000
        val seconds = (duration % 60000) / 1000
        return String.format("%02d:%02d", minutes, seconds)
    }
}
