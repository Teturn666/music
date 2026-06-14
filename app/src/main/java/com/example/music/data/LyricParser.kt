package com.example.music.data

import android.content.Context
import android.util.Log
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.util.regex.Pattern

object LyricParser {
    private val TAG = "LyricParser"
    
    fun parse(context: Context, filePath: String): Lyric {
        if (filePath.startsWith("file:///android_asset/")) {
            val assetPath = filePath.substring("file:///android_asset/".length)
            return parseFromAsset(context, assetPath)
        }
        
        val lines = mutableListOf<LyricLine>()
        val file = File(filePath)
        
        if (!file.exists()) {
            return Lyric(emptyList(), false)
        }
        
        try {
            BufferedReader(FileReader(file)).use { reader ->
                return parseFromReader(reader)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing lyric file: $e")
            return Lyric(emptyList(), false)
        }
    }

    private fun parseFromAsset(context: Context, assetPath: String): Lyric {
        return try {
            context.assets.open(assetPath).bufferedReader().use { reader ->
                parseFromReader(reader)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing lyric from asset: $e")
            Lyric(emptyList(), false)
        }
    }

    private fun parseFromReader(reader: BufferedReader): Lyric {
        val lines = mutableListOf<LyricLine>()
        val pattern = Pattern.compile("\\[(\\d{2}):(\\d{2})\\.(\\d{2,3})\\]")
        var line: String?
        
        while (reader.readLine().also { line = it } != null) {
            line?.let { l ->
                val matcher = pattern.matcher(l)
                val matches = mutableListOf<Long>()
                var lastEnd = 0
                
                while (matcher.find()) {
                    val minutes = matcher.group(1)?.toInt() ?: 0
                    val seconds = matcher.group(2)?.toInt() ?: 0
                    val millis = matcher.group(3)?.toInt() ?: 0
                    
                    val time = (minutes * 60 + seconds) * 1000L + 
                        if (matcher.group(3)!!.length == 3) millis.toLong() else millis * 10L
                    matches.add(time)
                    lastEnd = matcher.end()
                }
                
                val text = l.substring(lastEnd).trim()
                if (matches.isNotEmpty() && text.isNotBlank()) {
                    matches.forEach { time ->
                        lines.add(LyricLine(time, text))
                    }
                }
            }
        }
        
        lines.sortBy { it.time }
        return Lyric(lines, lines.isNotEmpty())
    }
    
    fun parseFromText(text: String?): Lyric {
        if (text.isNullOrEmpty()) {
            return Lyric(emptyList(), false)
        }
        
        val lines = mutableListOf<LyricLine>()
        val pattern = Pattern.compile("\\[(\\d{2}):(\\d{2})\\.(\\d{2,3})\\]")
        
        text.split("\n").forEach { line ->
            val matcher = pattern.matcher(line)
            val matches = mutableListOf<Long>()
            var lastEnd = 0
            
            while (matcher.find()) {
                val minutes = matcher.group(1)?.toInt() ?: 0
                val seconds = matcher.group(2)?.toInt() ?: 0
                val millis = matcher.group(3)?.toInt() ?: 0
                
                val time = (minutes * 60 + seconds) * 1000L + 
                    if (matcher.group(3)!!.length == 3) millis.toLong() else millis * 10L
                matches.add(time)
                lastEnd = matcher.end()
            }
            
            val content = line.substring(lastEnd).trim()
            if (matches.isNotEmpty() && content.isNotBlank()) {
                matches.forEach { time ->
                    lines.add(LyricLine(time, content))
                }
            }
        }
        
        lines.sortBy { it.time }
        return Lyric(lines, lines.isNotEmpty())
    }
}