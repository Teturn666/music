package com.example.music.data

data class Playlist(
    val id: Long,
    val name: String,
    val musicIds: List<Long> = emptyList(),
    val coverPath: String? = null
)
