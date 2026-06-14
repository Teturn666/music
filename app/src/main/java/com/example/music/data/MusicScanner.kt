package com.example.music.data

import android.content.Context
import android.content.res.AssetManager

class MusicScanner(private val context: Context) {
    
    fun scanMusic(): List<Music> {
        val musicList = mutableListOf<Music>()
        
        try {
            val assetManager: AssetManager = context.assets
            val files = assetManager.list("music") ?: emptyArray()
            
            var idCounter = 1L
            for (file in files) {
                if (file.endsWith(".mp3") || file.endsWith(".flac") || file.endsWith(".wav") || file.endsWith(".m4a")) {
                    val baseName = file.substringBeforeLast('.')
                    val assetPath = "file:///android_asset/music/$file"
                    
                    // Try to find a matching image file
                    val imageExtensions = listOf(".jpg", ".jpeg", ".png", ".webp")
                    var albumArtPath: String? = null
                    
                    for (ext in imageExtensions) {
                        val imageFileName = "$baseName$ext"
                        try {
                            // Check if image exists in the same folder
                            context.assets.open("music/$imageFileName").close()
                            albumArtPath = "file:///android_asset/music/$imageFileName"
                            break
                        } catch (e: Exception) {
                            // Image doesn't exist, continue
                        }
                    }

                    musicList.add(
                        Music(
                            id = idCounter++,
                            title = baseName,
                            artist = "本地音乐",
                            album = "我的音乐",
                            duration = 180000L,
                            path = assetPath,
                            albumArtPath = albumArtPath
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        return musicList
    }
}