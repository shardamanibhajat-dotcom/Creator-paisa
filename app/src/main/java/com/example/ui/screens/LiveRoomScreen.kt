package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import com.example.data.model.formatCompactCount
import com.example.localization.LocalAppStrings
import com.example.media.ActivePlaybackCoordinator
import com.example.media.ExoPlayerFactory
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.FloatingHeartBurstOverlay
import com.example.ui.components.LiveChatComposer
import com.example.ui.components.LiveChatMessageRow
import com.example.ui.components.LivePulsingBadge
import com.example.ui.components.LiveViewerCountPill
import com.example.ui.components.MediaImage
import com.example.ui.components.shareLiveStream
import com.example.ui.viewmodel.LiveRoomUiState

@Composable
fun LiveRoomScreen(
    currentUserId: String,
    uiState: LiveRoomUiState,
    onBack: () -> Unit,
    onHostClick: (String) -> Unit,
    onToggleFollowHost: () -> Unit,
    onJoinRoom: () -> Unit,
    onLeaveRoom: () -> Unit,
    onSendLike: () -> Unit,
    onSendChatMessage: (String, onSent: () -> Unit) -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val stream = uiState.stream

    var chatInput by rememberSaveable { mutableStateOf("") }
    var isMuted by rememberSaveable { mutableStateOf(false) }
    var heartBurstCounter by remember { mutableIntStateOf(0) }
    var hasRenderedFirstFrame by remember(stream?.id) { mutableStateOf(false) }
    var isBuffering by remember(stream?.id) { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(false) }
    val chatListState = rememberLazyListState()

    val activeStreamId = stream?.id
    val isStreamLive = stream?.isLive == true
    DisposableEffect(activeStreamId, isStreamLive) {
        if (activeStreamId != null && isStreamLive) {
            onJoinRoom()
        }
        onDispose {
            if (activeStreamId != null && isStreamLive) {
                onLeaveRoom()
            }
        }
    }

    val exoPlayer = remember {
        ExoPlayerFactory.create(context, isShortLoop = false).apply {
            repeatMode = Player.REPEAT_MODE_ONE
        }
    }

    LaunchedEffect(isMuted) {
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    LaunchedEffect(stream?.id, stream?.streamUrl) {
        val url = stream?.streamUrl
        if (url.isNullOrBlank()) return@LaunchedEffect
        val resolved = ExoPlayerFactory.resolvePlayableUri(url).getOrNull() ?: return@LaunchedEffect
        hasRenderedFirstFrame = false
        isBuffering = true
        exoPlayer.setMediaItem(ExoPlayerFactory.buildMediaItem(resolved), true)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        exoPlayer.play()
    }

    DisposableEffect(exoPlayer, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) {
                    ActivePlaybackCoordinator.onPlaybackStarted(exoPlayer)
                }
            }

            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
                isBuffering = false
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    exoPlayer.playWhenReady = false
                    exoPlayer.pause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (stream != null) {
                        exoPlayer.playWhenReady = true
                        exoPlayer.play()
                    }
                }
                else -> Unit
            }
        }
        exoPlayer.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.removeListener(listener)
            ActivePlaybackCoordinator.onPlayerReleased(exoPlayer)
            exoPlayer.release()
        }
    }

    LaunchedEffect(uiState.chatMessages.size) {
        if (uiState.chatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(uiState.chatMessages.lastIndex)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (stream == null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Text(
                    text = "Live stream is unavailable.",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Button(onClick = onBack) {
                    Text("Go Back")
                }
            }
        } else {
            ExoPlayerSurface(
                exoPlayer = exoPlayer,
                keepScreenOn = isPlaying,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("live_room_exoplayer_view")
            )

            if (!hasRenderedFirstFrame && stream.thumbnailUri.isNotBlank()) {
                MediaImage(
                    uri = stream.thumbnailUri,
                    contentDescription = stream.title,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top and bottom readability gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.72f),
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.86f)
                            )
                        )
                    )
            )

            if (isBuffering && !hasRenderedFirstFrame) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(40.dp)
                )
            }

            // Top overlay bar
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("live_room_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.58f),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable { onHostClick(stream.hostId) }
                                    .padding(start = 6.dp, top = 4.dp, bottom = 4.dp, end = 10.dp)
                            ) {
                                CreatorAvatar(
                                    uri = stream.hostAvatarUri,
                                    contentDescription = stream.hostName,
                                    size = 32.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stream.hostName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (stream.hostId != currentUserId) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                onClick = onToggleFollowHost,
                                shape = RoundedCornerShape(50),
                                color = if (uiState.isFollowingHost) {
                                    Color.White.copy(alpha = 0.22f)
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.testTag("live_room_follow_button")
                            ) {
                                Text(
                                    text = if (uiState.isFollowingHost) strings.following else strings.follow,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LivePulsingBadge(isLive = stream.isLive)
                        if (stream.isLive) {
                            LiveViewerCountPill(
                                viewerCount = stream.viewerCount,
                                modifier = Modifier.testTag("live_room_viewer_count")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("live_room_mute_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted) {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                },
                                contentDescription = if (isMuted) "Unmute live stream" else "Mute live stream",
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        IconButton(
                            onClick = { shareLiveStream(context, stream) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("live_room_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = strings.share,
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Bottom chat + engagement overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                if (!stream.isLive) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .testTag("live_room_ended_banner")
                    ) {
                        Text(
                            text = strings.liveEndedBanner,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Text(
                    text = stream.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("live_room_title")
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LazyColumn(
                        state = chatListState,
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(max = 220.dp)
                            .testTag("live_room_chat_list")
                    ) {
                        if (uiState.chatMessages.isEmpty()) {
                            item(key = "empty_chat") {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.Black.copy(alpha = 0.5f)
                                ) {
                                    Text(
                                        text = strings.liveChatEmptyHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        } else {
                            items(uiState.chatMessages, key = { it.id }) { msg ->
                                LiveChatMessageRow(message = msg, darkOverlayStyle = true)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier.width(58.dp)
                    ) {
                        FloatingHeartBurstOverlay(
                            burstTrigger = heartBurstCounter,
                            modifier = Modifier
                                .height(160.dp)
                                .fillMaxWidth()
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.6f)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (stream.isLive) {
                                            heartBurstCounter++
                                            onSendLike()
                                        }
                                    },
                                    enabled = stream.isLive,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("live_room_like_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = strings.like,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatCompactCount(stream.likeCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("live_room_like_count")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                LiveChatComposer(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    onSend = {
                        val payload = chatInput.trim()
                        if (payload.isNotEmpty()) {
                            onSendChatMessage(payload) { chatInput = "" }
                        }
                    },
                    enabled = stream.isLive,
                    inputTestTag = "live_room_chat_input",
                    sendButtonTestTag = "live_room_chat_send_button",
                    darkOverlayStyle = true
                )
            }
        }
    }
}
