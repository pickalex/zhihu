package com.example.zhihu.ui.screens

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage

data class VideoItem(
    val id: String,
    val title: String,
    val coverUrl: String,
    val videoUrl: String,
    val duration: String,
    val authorName: String
)

// Mock Data
val mockVideos = List(20) { index ->
    VideoItem(
        id = "video_$index",
        title = "这是一个非常精彩的视频标题 $index #Zhihu #Video",
        coverUrl = "https://picsum.photos/300/${if (index % 2 == 0) 400 else 200}?random=$index",
        videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", // Test URL
        duration = "03:2${index % 10}",
        authorName = "创作者 $index"
    )
}

@OptIn(UnstableApi::class)
@Composable
fun VideoFeedPage() {
    val context = LocalContext.current
    
    // Global Player for the screen
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
        }
    }
    
    // Cleanup
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }
    
    // State
    var currentPlayingId by remember { mutableStateOf<String?>(null) }
    var isFullScreen by remember { mutableStateOf(false) }
    
    // 监听播放器状态
    var isPlayerPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                isPlayerPlaying = isPlaying
            }
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }
    
    // Grid state for tracking visible items
    val gridState = rememberLazyStaggeredGridState()
    
    // Track visible video ids
    val visibleVideoIds by remember {
        derivedStateOf {
            gridState.layoutInfo.visibleItemsInfo.mapNotNull { itemInfo ->
                mockVideos.getOrNull(itemInfo.index)?.id
            }.toSet()
        }
    }
    
    // Stop video when scrolled out of view (save bandwidth)
    LaunchedEffect(visibleVideoIds, currentPlayingId) {
        if (currentPlayingId != null && currentPlayingId !in visibleVideoIds && !isFullScreen) {
            exoPlayer.pause()
            currentPlayingId = null
        }
    }
    
    // Force recomposition key when exiting fullscreen
    var refreshKey by remember { mutableIntStateOf(0) }
    
    // Simulate Initial Loading
    var isLoading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        // Mock network delay
        kotlinx.coroutines.delay(1000) 
        isLoading = false
    }
    
    // Pause on lifecycle events
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                exoPlayer.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Fullscreen dialog
    if (isFullScreen && currentPlayingId != null) {
        FullScreenVideoPlayer(
            player = exoPlayer,
            onDismiss = { 
                isFullScreen = false
                // Force refresh to reattach player to grid
                refreshKey++
            }
        )
    }

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            com.example.zhihu.ui.components.CupertinoProgressIndicator(
                size = 28.dp
            )
        }
    } else {
        // Use key to force grid refresh when exiting fullscreen
        key(refreshKey) {
            LazyVerticalStaggeredGrid(
                state = gridState,
                columns = StaggeredGridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                verticalItemSpacing = 8.dp,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            ) {
                items(mockVideos, key = { it.id }) { video ->
                    VideoCard(
                        video = video,
                        isPlaying = currentPlayingId == video.id && !isFullScreen,
                        isPaused = currentPlayingId == video.id && !isPlayerPlaying && !isBuffering && !isFullScreen,
                        isBuffering = currentPlayingId == video.id && isBuffering && !isFullScreen,
                        exoPlayer = exoPlayer,
                        onPlayClick = {
                            if (currentPlayingId == video.id) {
                                // 同一个视频 - 恢复播放
                                exoPlayer.play()
                            } else {
                                // 切换视频
                                currentPlayingId = video.id
                                exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(video.videoUrl)))
                                exoPlayer.prepare()
                                exoPlayer.play()
                            }
                        },
                        onPauseClick = {
                            exoPlayer.pause()
                        },
                        onFullscreenClick = { isFullScreen = true }
                    )
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun VideoCard(
    video: VideoItem,
    isPlaying: Boolean,
    isPaused: Boolean,
    isBuffering: Boolean,
    exoPlayer: ExoPlayer,
    onPlayClick: () -> Unit,
    onPauseClick: () -> Unit,
    onFullscreenClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (video.id.hashCode() % 2 == 0) 0.75f else 1f)
        ) {
            // Always show cover image as background (prevents black flash)
            AsyncImage(
                model = video.coverUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            
            if (isPlaying) {
                // Small Window Player - overlay on top of cover
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                        }
                    },
                    update = { playerView ->
                        playerView.player = exoPlayer
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            
            // 半透明遮罩（未播放、暂停或加载中时显示）
            if (!isPlaying || isPaused || isBuffering) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                )
            }
            
            // 中心按钮区域
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    // 加载中 - 显示loading指示器
                    isBuffering -> {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(Color.Black.copy(alpha = 0.6f), androidx.compose.foundation.shape.CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            com.example.zhihu.ui.components.CupertinoProgressIndicator(
                                size = 24.dp,
                                color = Color.White
                            )
                        }
                    }
                    // 未播放或暂停 - 显示播放按钮
                    !isPlaying || isPaused -> {
                        IconButton(
                            onClick = onPlayClick,
                            modifier = Modifier
                                .size(52.dp)
                                .background(Color.Black.copy(alpha = 0.6f), androidx.compose.foundation.shape.CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "播放",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    // 正在播放 - 显示暂停按钮
                    else -> {
                        IconButton(
                            onClick = onPauseClick,
                            modifier = Modifier
                                .size(52.dp)
                                .background(Color.Black.copy(alpha = 0.6f), androidx.compose.foundation.shape.CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Pause,
                                contentDescription = "暂停",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
            
            // 右下角全屏按钮 - 只有正在播放时显示
            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    IconButton(
                        onClick = onFullscreenClick,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "全屏播放",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
        
        // Info
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = video.authorName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@UnstableApi
@kotlin.OptIn(UnstableApi::class)
@Composable
fun FullScreenVideoPlayer(
    player: ExoPlayer,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = true
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                    }
                },
                update = { playerView ->
                    // Attach player in update to avoid recreation delays
                    playerView.player = player
                },
                modifier = Modifier.fillMaxSize()
            )
            
            // Close Button
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .statusBarsPadding()
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }
        }
    }
}
