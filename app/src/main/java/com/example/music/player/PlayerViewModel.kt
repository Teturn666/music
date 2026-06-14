package com.example.music.player

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.example.music.data.Lyric
import com.example.music.data.Music
import com.example.music.data.MusicScanner
import com.example.music.data.Playlist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlayerViewModel(context: Context) : ViewModel() {
    
    private val musicPlayer: MusicPlayer = MusicPlayer(context)
    private val appContext = context.applicationContext
    
    private val _musicList = MutableStateFlow<List<Music>>(emptyList())
    private val _isScanning = MutableStateFlow(false)
    private val _playlists = MutableStateFlow<List<Playlist>>(listOf(
        Playlist(1, "我喜欢的音乐"),
        Playlist(2, "最近播放")
    ))
    
    val musicList: StateFlow<List<Music>> = _musicList.asStateFlow()
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()
    
    fun scanMusic() {
        _isScanning.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val scanner = MusicScanner(appContext)
            val musics = scanner.scanMusic()
            _musicList.value = musics
            _isScanning.value = false
        }
    }
    
    fun createPlaylist(name: String) {
        val newPlaylist = Playlist(System.currentTimeMillis(), name)
        _playlists.value = _playlists.value + newPlaylist
    }
    
    fun addToPlaylist(playlistId: Long, musicId: Long) {
        _playlists.value = _playlists.value.map { playlist ->
            if (playlist.id == playlistId) {
                if (!playlist.musicIds.contains(musicId)) {
                    playlist.copy(musicIds = playlist.musicIds + musicId)
                } else {
                    playlist
                }
            } else {
                playlist
            }
        }
    }
    
    fun toggleFavorite(musicId: Long) {
        _musicList.value = _musicList.value.map {
            if (it.id == musicId) it.copy(isFavorite = !it.isFavorite) else it
        }
        
        // Update favorite playlist
        val music = _musicList.value.find { it.id == musicId }
        if (music != null) {
            if (music.isFavorite) {
                addToPlaylist(1, musicId) // 1 is "I like"
            } else {
                removeFromPlaylist(1, musicId)
            }
        }
    }

    fun removeFromPlaylist(playlistId: Long, musicId: Long) {
        _playlists.value = _playlists.value.map { playlist ->
            if (playlist.id == playlistId) {
                playlist.copy(musicIds = playlist.musicIds - musicId)
            } else {
                playlist
            }
        }
    }

    fun playMusic(index: Int) {
        musicPlayer.setPlaylist(musicList.value, index)
    }
    
    fun playSingleMusic(music: Music) {
        musicPlayer.setPlaylist(listOf(music), 0)
    }
    
    fun play() {
        musicPlayer.play()
    }
    
    fun pause() {
        musicPlayer.pause()
    }
    
    fun togglePlayPause() {
        musicPlayer.togglePlayPause()
    }
    
    fun playNext() {
        musicPlayer.playNext()
    }
    
    fun playPrevious() {
        musicPlayer.playPrevious()
    }
    
    fun togglePlayMode() {
        musicPlayer.togglePlayMode()
    }
    
    fun seekTo(position: Long) {
        musicPlayer.seekTo(position)
    }
    
    fun setVolume(volume: Float) {
        musicPlayer.setVolume(volume)
    }
    
    val currentMusic: LiveData<Music?> = musicPlayer.currentMusic
    val isPlaying: LiveData<Boolean> = musicPlayer.isPlaying
    val currentPosition: LiveData<Long> = musicPlayer.currentPosition
    val duration: LiveData<Long> = musicPlayer.duration
    val currentLyricIndex: LiveData<Int> = musicPlayer.currentLyricIndex
    val currentLyric: LiveData<Lyric> = musicPlayer.currentLyric
    val playMode: LiveData<PlayMode> = musicPlayer.playMode
    
    val currentMusicFlow = currentMusic.asFlow()
    val isPlayingFlow = isPlaying.asFlow()
    val currentPositionFlow = currentPosition.asFlow()
    val durationFlow = duration.asFlow()
    val currentLyricIndexFlow = currentLyricIndex.asFlow()
    val currentLyricFlow = currentLyric.asFlow()
    val playModeFlow = playMode.asFlow()
    
    override fun onCleared() {
        super.onCleared()
        musicPlayer.release()
    }
}