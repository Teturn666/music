package com.example.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.music.player.PlayerViewModel
import com.example.music.ui.components.PlaybackBar
import com.example.music.ui.screens.*
import com.example.music.ui.theme.MusicTheme

enum class NavigationItem(val label: String, val icon: ImageVector) {
    DISCOVERY("发现", Icons.Default.Explore),
    MINE("我的", Icons.Default.MusicNote),
    SOCIAL("动态", Icons.Default.People),
    PROFILE("个人", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: PlayerViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = PlayerViewModel(applicationContext)

        setContent {
            MusicTheme {
                MusicMainScreen(viewModel)
            }
        }
    }
}

@Composable
fun MusicMainScreen(viewModel: PlayerViewModel) {
    val musicList by viewModel.musicList.collectAsState(emptyList())
    val isScanning by viewModel.isScanning.collectAsState(false)
    val currentMusic by viewModel.currentMusicFlow.collectAsState(null)
    val isPlaying by viewModel.isPlayingFlow.collectAsState(false)
    val currentPosition by viewModel.currentPositionFlow.collectAsState(0L)
    val duration by viewModel.durationFlow.collectAsState(0L)
    val currentLyric by viewModel.currentLyricFlow.collectAsState(com.example.music.data.Lyric(emptyList(), false))
    val currentLyricIndex by viewModel.currentLyricIndexFlow.collectAsState(-1)
    val playMode by viewModel.playModeFlow.collectAsState(com.example.music.player.PlayMode.SEQUENCE)
    val playlists by viewModel.playlists.collectAsState()

    // Get the latest current music state with favorite info
    val currentMusicWithState = musicList.find { it.id == currentMusic?.id } ?: currentMusic

    var showPlayScreen by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf(NavigationItem.MINE) }
    var isLoggedIn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.scanMusic()
    }

    if (!isLoggedIn) {
        LoginScreen(onLoginSuccess = { isLoggedIn = true })
        return
    }

    if (musicList.isEmpty() && !isScanning) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("暂无音乐")
        }
        return
    }

    Scaffold(
        bottomBar = {
            Column {
                if (currentMusic != null && !showPlayScreen) {
                    PlaybackBar(
                        currentMusic = currentMusic,
                        isPlaying = isPlaying,
                        currentPosition = currentPosition,
                        duration = duration,
                        onPlayPauseClick = { viewModel.togglePlayPause() },
                        onSeek = { viewModel.seekTo(it) },
                        onBarClick = { showPlayScreen = true }
                    )
                }
                if (!showPlayScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        NavigationItem.values().forEach { item ->
                            NavigationBarItem(
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                                selected = selectedItem == item,
                                onClick = { selectedItem = item },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedContent(
                targetState = showPlayScreen && currentMusicWithState != null,
                transitionSpec = {
                    if (targetState) {
                        slideInVertically(initialOffsetY = { it }, animationSpec = tween(500)) togetherWith
                                fadeOut(animationSpec = tween(300))
                    } else {
                        fadeIn(animationSpec = tween(300)) togetherWith
                                slideOutVertically(targetOffsetY = { it }, animationSpec = tween(500))
                    }
                },
                label = "screenTransition"
            ) { isPlayScreen ->
                if (isPlayScreen && currentMusicWithState != null) {
                    PlayScreen(
                        currentMusic = currentMusicWithState,
                        isPlaying = isPlaying,
                        currentPosition = currentPosition,
                        duration = duration,
                        lyric = currentLyric,
                        currentLyricIndex = currentLyricIndex,
                        playMode = playMode,
                        onBackClick = { showPlayScreen = false },
                        onPlayPauseClick = { viewModel.togglePlayPause() },
                        onNextClick = { viewModel.playNext() },
                        onPreviousClick = { viewModel.playPrevious() },
                        onSeek = { viewModel.seekTo(it) },
                        onPlayModeClick = { viewModel.togglePlayMode() },
                        onFavoriteClick = { viewModel.toggleFavorite(currentMusicWithState.id) }
                    )
                } else {
                    AnimatedContent(
                        targetState = selectedItem,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(300)) togetherWith
                                    fadeOut(animationSpec = tween(300))
                        },
                        label = "tabTransition"
                    ) { item ->
                        when (item) {
                            NavigationItem.DISCOVERY -> DiscoveryScreen(
                                musicList = musicList,
                                onMusicClick = { music ->
                                    viewModel.playSingleMusic(music)
                                    showPlayScreen = true
                                }
                            )
                            NavigationItem.MINE -> HomeScreen(
                                musicList = musicList,
                                playlists = playlists,
                                isScanning = isScanning,
                                currentPlayingId = currentMusic?.id,
                                onMusicClick = { index ->
                                    viewModel.playMusic(index)
                                    showPlayScreen = true
                                },
                                onCreatePlaylist = { name ->
                                    viewModel.createPlaylist(name)
                                }
                            )
                            NavigationItem.SOCIAL -> SocialScreen()
                            NavigationItem.PROFILE -> ProfileScreen()
                        }
                    }
                }
            }
        }
    }
}