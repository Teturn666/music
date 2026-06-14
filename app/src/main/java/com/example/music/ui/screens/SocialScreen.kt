package com.example.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush

@Composable
fun SocialScreen() {
    Scaffold(
        containerColor = Color(0xFF121212),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Post dynamic */ },
                containerColor = Color(0xFFDD001B),
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item {
                SocialHeader()
            }
            items(5) { index ->
                SocialFeedItem(index)
            }
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun SocialHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "发现动态",
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        IconButton(onClick = { /* Search social */ }) {
            Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
        }
    }
}

@Composable
fun SocialFeedItem(index: Int) {
    val userAvatars = listOf(
        "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?q=80&w=1780&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?q=80&w=1887&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1599566150163-29194dcaad36?q=80&w=1887&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1527980965255-d3b416303d12?q=80&w=1887&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1580489944761-15a19d654956?q=80&w=1961&auto=format&fit=crop"
    )
    
    val feedImages = listOf(
        "https://images.unsplash.com/photo-1459749411177-042180ceea72?q=80&w=2070&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1514525253361-bee8a4874a73?q=80&w=1964&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1493225255756-d9584f8606e9?q=80&w=2070&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?q=80&w=2070&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?q=80&w=2070&auto=format&fit=crop"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(userAvatars[index % userAvatars.size])
                    .crossfade(true)
                    .build(),
                contentDescription = "User Avatar",
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = "音乐合伙人 ${index + 1}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                Text(text = "${index + 1}小时前", fontSize = 11.sp, color = Color.White.copy(alpha = 0.4f))
            }
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { /* Follow */ }) {
                Text("+ 关注", color = Color(0xFFDD001B), fontSize = 13.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = "分享这首最近单曲循环的歌，旋律真的太治愈了，强烈推荐大家听听看！",
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = Color.White.copy(alpha = 0.9f)
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(feedImages[index % feedImages.size])
                .crossfade(true)
                .build(),
            contentDescription = "Feed Image",
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FavoriteBorder, contentDescription = "Like", modifier = Modifier.size(18.dp), tint = Color.White.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "${(index + 1) * 23}", fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Comment", modifier = Modifier.size(18.dp), tint = Color.White.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "${(index + 1) * 7}", fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(18.dp), tint = Color.White.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "分享", fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
            }
        }
    }
}
