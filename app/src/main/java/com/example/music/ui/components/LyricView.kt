package com.example.music.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.music.data.Lyric

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy

@Composable
fun LyricView(
    lyric: Lyric,
    currentLineIndex: Int,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val constraintsScope = this
        val viewHeightPx = with(density) { constraintsScope.maxHeight.toPx() }
        
        // Scroll to the current line whenever it changes
        LaunchedEffect(currentLineIndex) {
            if (currentLineIndex >= 0 && currentLineIndex < lyric.lines.size) {
                // IMPORTANT: scrollOffset is the pixels to scroll PAST the item start.
                // To move item DOWN to middle, we need a NEGATIVE offset.
                val middlePx = viewHeightPx / 2
                val halfItemHeightPx = with(density) { 35.dp.toPx() }
                val extraOffsetUp = with(density) { 40.dp.toPx() }
                
                listState.animateScrollToItem(
                    index = currentLineIndex,
                    scrollOffset = (-(middlePx - halfItemHeightPx - extraOffsetUp)).toInt()
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    // Add fade effect at top and bottom
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.1f to Color.Black,
                            0.9f to Color.Black,
                            1f to Color.Transparent
                        ),
                        blendMode = BlendMode.DstIn
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (!lyric.hasLyric) {
                Text(
                    text = "暂无歌词",
                    color = Color.White.copy(0.4f),
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(vertical = constraintsScope.maxHeight / 2),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    userScrollEnabled = true
                ) {
                    itemsIndexed(
                        items = lyric.lines,
                        key = { index, line -> "${line.time}_${index}" }
                    ) { index, line ->
                        val isCurrent = index == currentLineIndex
                        val alpha by animateFloatAsState(
                            targetValue = if (isCurrent) 1f else 0.25f,
                            animationSpec = tween(500),
                            label = "lyricAlpha"
                        )
                        val scale by animateFloatAsState(
                            targetValue = if (isCurrent) 1.45f else 1f,
                            animationSpec = tween(500),
                            label = "lyricScale"
                        )

                        Text(
                            text = line.text,
                            fontSize = 18.sp,
                            fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Normal,
                            color = if (isCurrent) Color(0xFFFFFF00) else Color.White.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 22.dp, horizontal = 40.dp)
                                .graphicsLayer {
                                    this.alpha = alpha
                                    this.scaleX = scale
                                    this.scaleY = scale
                                }
                        )
                    }
                }
            }
        }
    }
}
