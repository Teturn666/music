package com.example.music.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.music.data.Lyric
import com.example.music.data.Music
import com.example.music.player.PlayMode
import com.example.music.ui.components.LyricView

@Composable
fun PlayScreen(
    currentMusic: Music?,
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    lyric: Lyric,
    currentLyricIndex: Int,
    playMode: PlayMode,
    onBackClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onPlayModeClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "discRotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Disc rotation animation: only rotate when playing
    val discRotation by animateFloatAsState(
        targetValue = if (isPlaying) rotation else 0f,
        animationSpec = tween(0), // Instant update to follow infinite rotation
        label = "discRotationUpdate"
    )
    
    // Tonearm animation
    val tonearmRotation by animateFloatAsState(
        targetValue = if (isPlaying) 0f else -25f,
        animationSpec = tween(800),
        label = "tonearmRotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Background Blur
        val painter = if (currentMusic?.albumArtPath != null) {
            rememberAsyncImagePainter(
                ImageRequest.Builder(LocalContext.current)
                    .data(currentMusic.albumArtPath)
                    .build()
            )
        } else {
            // Default online background if no local image
            rememberAsyncImagePainter(
                ImageRequest.Builder(LocalContext.current)
                    .data("https://images.unsplash.com/photo-1470225620780-dba8ba36b745?q=80&w=2070&auto=format&fit=crop")
                    .build()
            )
        }

        Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(80.dp)
                .graphicsLayer(alpha = 0.35f),
            contentScale = ContentScale.Crop
        )

        // Dark gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.8f),
                            Color.Black
                        )
                    )
                )
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = currentMusic?.title ?: "未知歌曲",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = currentMusic?.artist ?: "未知歌手",
                        fontSize = 14.sp,
                        color = Color.White.copy(0.6f),
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
                IconButton(onClick = { /* Share */ }) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Disc and Tonearm Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentAlignment = Alignment.Center
            ) {
                // Vinyl Disc
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .rotate(if (isPlaying) rotation else discRotation) // Continuous rotation
                        .clip(CircleShape)
                        .background(Color(0xFF0A0A0A))
                        .border(4.dp, Color(0xFF1A1A1A), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2
                        for (i in 1..30) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.04f),
                                radius = radius * (i / 30f),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.5f)
                            )
                        }
                    }

                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(currentMusic?.albumArtPath ?: "https://images.unsplash.com/photo-1514525253361-bee8a4874a73?q=80&w=1964&auto=format&fit=crop")
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        modifier = Modifier
                            .size(150.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color.Black, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                // Custom Tonearm (Stylus)
                Canvas(
                    modifier = Modifier
                        .size(100.dp, 160.dp)
                        .offset(x = 60.dp, y = (-50).dp)
                        .graphicsLayer {
                            rotationZ = tonearmRotation
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.1f)
                        }
                ) {
                    val armColor = Color(0xFFDDDDDD)
                    val headColor = Color(0xFFBBBBBB)
                    
                    // Arm
                    drawLine(
                        color = armColor,
                        start = androidx.compose.ui.geometry.Offset(size.width / 2, 10f),
                        end = androidx.compose.ui.geometry.Offset(size.width / 2, size.height * 0.8f),
                        strokeWidth = 8f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    
                    // Headshell
                    drawRoundRect(
                        color = headColor,
                        topLeft = androidx.compose.ui.geometry.Offset(size.width / 2 - 15f, size.height * 0.8f),
                        size = androidx.compose.ui.geometry.Size(30f, 40f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
                    )
                    
                    // Pivot base
                    drawCircle(
                        color = Color.Gray,
                        radius = 12f,
                        center = androidx.compose.ui.geometry.Offset(size.width / 2, 10f)
                    )
                }
            }

            // Lyrics Area (Always Visible)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                LyricView(
                    lyric = lyric,
                    currentLineIndex = currentLyricIndex,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 32.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector = if (currentMusic?.isFavorite == true) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (currentMusic?.isFavorite == true) Color.Red else Color.White.copy(0.8f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(onClick = { /* Download */ }) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download",
                            tint = Color.White.copy(0.8f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(onClick = { /* Comment */ }) {
                        Icon(
                            imageVector = Icons.Default.Comment,
                            contentDescription = "Comment",
                            tint = Color.White.copy(0.8f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(onClick = { /* More */ }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More",
                            tint = Color.White.copy(0.8f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Progress
                val progress = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f
                Slider(
                    value = progress,
                    onValueChange = { onSeek((it * duration).toLong()) },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = formatTime(currentPosition), color = Color.White.copy(0.5f), fontSize = 11.sp)
                    Text(text = formatTime(duration), color = Color.White.copy(0.5f), fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Playback Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPlayModeClick) {
                        Icon(
                            imageVector = when (playMode) {
                                PlayMode.SEQUENCE -> Icons.Default.Repeat
                                PlayMode.REPEAT_ONE -> Icons.Default.RepeatOne
                                PlayMode.SHUFFLE -> Icons.Default.Shuffle
                            },
                            contentDescription = "Mode",
                            tint = Color.White.copy(0.7f),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(28.dp)
                    ) {
                        IconButton(onClick = onPreviousClick) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Prev",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .size(64.dp)
                                .clickable { onPlayPauseClick() },
                            shape = CircleShape,
                            color = Color.White
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    tint = Color.Black,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        IconButton(onClick = onNextClick) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    IconButton(onClick = { /* List */ }) {
                        Icon(
                            imageVector = Icons.Default.PlaylistPlay,
                            contentDescription = "List",
                            tint = Color.White.copy(0.7f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

fun formatTime(time: Long): String {
    val minutes = time / 60000
    val seconds = (time % 60000) / 1000
    return String.format("%02d:%02d", minutes, seconds)
}