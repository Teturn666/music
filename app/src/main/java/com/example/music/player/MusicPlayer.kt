package com.example.music.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import com.example.music.data.Lyric
import com.example.music.data.LyricParser
import com.example.music.data.Music
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class PlayMode {
    SEQUENCE,
    REPEAT_ONE,
    SHUFFLE
}

class MusicPlayer(private val context: Context) {
    
    private lateinit var exoPlayer: ExoPlayer
    private val _currentMusic = MutableLiveData<Music?>()
    private val _isPlaying = MutableLiveData(false)
    private val _currentPosition = MutableLiveData(0L)
    private val _duration = MutableLiveData(0L)
    private val _currentLyricIndex = MutableLiveData(-1)
    private val _currentLyric = MutableLiveData<Lyric>(Lyric(emptyList(), false))
    private val _playMode = MutableLiveData(PlayMode.SEQUENCE)
    
    var currentPlaylist = mutableListOf<Music>()
    var currentIndex = 0
    
    val currentMusic: LiveData<Music?> = _currentMusic
    val isPlaying: LiveData<Boolean> = _isPlaying
    val currentPosition: LiveData<Long> = _currentPosition
    val duration: LiveData<Long> = _duration
    val currentLyricIndex: LiveData<Int> = _currentLyricIndex
    val currentLyric: LiveData<Lyric> = _currentLyric
    val playMode: LiveData<PlayMode> = _playMode
    
    private var updateJob: Job? = null
    
    init {
        initPlayer()
    }
    
    @OptIn(UnstableApi::class)
    private fun initPlayer() {
        val dataSourceFactory = DefaultDataSource.Factory(context)
        exoPlayer = ExoPlayer.Builder(context)
            .setMediaSourceFactory(ProgressiveMediaSource.Factory(dataSourceFactory))
            .build()
        
        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.postValue(isPlaying)
                if (isPlaying) {
                    startPositionUpdate()
                } else {
                    stopPositionUpdate()
                }
            }
            
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_ENDED) {
                    playNext()
                }
            }
            
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (mediaItem != null) {
                    val music = currentPlaylist.getOrNull(currentIndex)
                    _currentMusic.postValue(music)
                    loadLyric(music)
                }
            }
        })
    }
    
    fun setPlaylist(musicList: List<Music>, startIndex: Int = 0) {
        currentPlaylist = musicList.toMutableList()
        currentIndex = startIndex
        playMusic(startIndex)
    }
    
    fun playMusic(index: Int) {
        if (index >= 0 && index < currentPlaylist.size) {
            currentIndex = index
            val music = currentPlaylist[index]
            _currentMusic.postValue(music)
            _duration.postValue(music.duration)
            
            if (music.path.isNotEmpty()) {
                try {
                    val mediaItem = MediaItem.fromUri(Uri.parse(music.path))
                    exoPlayer.setMediaItem(mediaItem)
                    exoPlayer.prepare()
                    exoPlayer.play()
                } catch (e: Exception) {
                    e.printStackTrace()
                    _isPlaying.postValue(false)
                }
            } else {
                _isPlaying.postValue(false)
            }
            loadLyric(music)
        }
    }
    
    fun play() {
        try {
            exoPlayer.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun pause() {
        exoPlayer.pause()
    }
    
    fun togglePlayPause() {
        if (exoPlayer.isPlaying) {
            pause()
        } else {
            play()
        }
    }
    
    fun togglePlayMode() {
        val nextMode = when (_playMode.value) {
            PlayMode.SEQUENCE -> PlayMode.REPEAT_ONE
            PlayMode.REPEAT_ONE -> PlayMode.SHUFFLE
            PlayMode.SHUFFLE -> PlayMode.SEQUENCE
            null -> PlayMode.SEQUENCE
        }
        _playMode.postValue(nextMode)
    }
    
    fun playNext() {
        if (currentPlaylist.isEmpty()) return
        
        when (_playMode.value) {
            PlayMode.SEQUENCE -> {
                currentIndex = (currentIndex + 1) % currentPlaylist.size
            }
            PlayMode.REPEAT_ONE -> {
                // Keep currentIndex the same
            }
            PlayMode.SHUFFLE -> {
                currentIndex = (0 until currentPlaylist.size).random()
            }
            null -> {
                currentIndex = (currentIndex + 1) % currentPlaylist.size
            }
        }
        playMusic(currentIndex)
    }
    
    fun playPrevious() {
        if (currentPlaylist.isEmpty()) return
        
        when (_playMode.value) {
            PlayMode.SEQUENCE -> {
                currentIndex = if (currentIndex == 0) currentPlaylist.size - 1 else currentIndex - 1
            }
            PlayMode.REPEAT_ONE -> {
                // Keep currentIndex the same
            }
            PlayMode.SHUFFLE -> {
                currentIndex = (0 until currentPlaylist.size).random()
            }
            null -> {
                currentIndex = if (currentIndex == 0) currentPlaylist.size - 1 else currentIndex - 1
            }
        }
        playMusic(currentIndex)
    }
    
    fun seekTo(position: Long) {
        exoPlayer.seekTo(position)
        _currentPosition.postValue(position)
    }
    
    fun setVolume(volume: Float) {
        exoPlayer.volume = volume
    }
    
    private fun loadLyric(music: Music?) {
        if (music == null) {
            _currentLyric.postValue(Lyric(emptyList(), false))
            return
        }
        
        if (music.isLocal) {
            val lyricPath = music.path.replace(".mp3", ".lrc").replace(".flac", ".lrc")
                .replace(".wav", ".lrc").replace(".m4a", ".lrc")
            val lyric = LyricParser.parse(context, lyricPath)
            _currentLyric.postValue(lyric)
        } else {
            // Simulated online lyric loading
            CoroutineScope(Dispatchers.IO).launch {
                // In a real app, you would fetch from music.lyricUrl
                // For now, we simulate a delay and some mock lyrics
                delay(500)
                val mockLyric = Lyric(
                    lines = listOf(
                        com.example.music.data.LyricLine(0, "正在播放在线测试曲目"),
                        com.example.music.data.LyricLine(3000, "这首歌来自 SoundHelix 在线库"),
                        com.example.music.data.LyricLine(6000, "歌词正在实时跟随进度滚动"),
                        com.example.music.data.LyricLine(9000, "看到高亮放大的效果了吗"),
                        com.example.music.data.LyricLine(12000, "这是为您准备的沉浸式播放体验"),
                        com.example.music.data.LyricLine(15000, "就像真正的网易云音乐一样"),
                        com.example.music.data.LyricLine(18000, "您可以点击进度条进行跳转"),
                        com.example.music.data.LyricLine(21000, "歌词会自动重新定位到当前行"),
                        com.example.music.data.LyricLine(24000, "享受这段美妙的旋律吧"),
                        com.example.music.data.LyricLine(27000, "Music Player By Gemini"),
                        com.example.music.data.LyricLine(30000, "—— 间奏中 ——"),
                        com.example.music.data.LyricLine(40000, "继续感受流畅的歌词滚动")
                    ),
                    hasLyric = true
                )
                _currentLyric.postValue(mockLyric)
            }
        }
    }
    
    private fun startPositionUpdate() {
        updateJob?.cancel()
        updateJob = CoroutineScope(Dispatchers.Main).launch {
            while (true) {
                if (exoPlayer.isPlaying) {
                    val position = exoPlayer.currentPosition
                    val duration = exoPlayer.duration
                    
                    if (duration > 0) {
                        _duration.postValue(duration)
                    }
                    _currentPosition.postValue(position)
                    
                    _currentLyric.value?.let { lyric ->
                        val index = lyric.getCurrentLineIndex(position)
                        if (_currentLyricIndex.value != index) {
                            _currentLyricIndex.postValue(index)
                        }
                    }
                }
                delay(100)
            }
        }
    }
    
    private fun stopPositionUpdate() {
        updateJob?.cancel()
    }
    
    fun release() {
        stopPositionUpdate()
        exoPlayer.release()
    }
}