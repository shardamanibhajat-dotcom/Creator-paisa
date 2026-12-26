package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.ads.AdBreakType
import com.example.ads.AdMobMonetizationManager
import com.example.ads.AdOverlayRequest
import com.example.ads.CreatorPaisaAdMob
import com.example.data.model.UploadLimits
import com.example.data.model.VideoComment
import com.example.data.model.VideoItem
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.media.ActivePlaybackCoordinator
import com.example.media.ExoPlayerFactory
import com.example.ui.components.AdMobVideoAdOverlayDialog
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.MediaImage
import com.example.ui.components.ShortsActionRail
import com.example.ui.components.ShortsBottomMetadataOverlay
import com.example.ui.components.ShortsDoubleTapHeartBurst
import com.example.ui.components.ShortsFeedTab
import com.example.ui.components.ShortsTopFeedOverlay
import com.example.ui.components.shareVideo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

private tailrec fun Context.findShortsHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findShortsHostActivity()
    else -> null
}

private val ShortsTopScrim = Brush.verticalGradient(
    listOf(
        Color.Black.copy(alpha = 0.62f),
        Color.Black.copy(alpha = 0.18f),
        Color.Transparent
    )
)

private val ShortsBottomScrim = Brush.verticalGradient(
    listOf(
        Color.Transparent,
        Color.Black.copy(alpha = 0.45f),
        Color.Black.copy(alpha = 0.90f)
    )
)

@androidx.annotation.OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortsFeedScreen(
    currentUserId: String,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    shorts: List<VideoItem>,
    followedCreatorIds: Set<String> = emptySet(),
    isLoading: Boolean = false,
    observeComments: (String) -> Flow<List<VideoComment>>,
    observeIsSubscribed: (creatorId: String) -> Flow<Boolean> = { flowOf(false) },
    onPlayShort: (String) -> Unit,
    onCreatorClick: (String) -> Unit,
    onSubscribeClick: (creatorId: String) -> Unit = {},
    onLikeClick: (String) -> Unit,
    onPostComment: (videoId: String, text: String, onDone: () -> Unit) -> Unit,
    onPostReply: ((videoId: String, text: String, parentCommentId: String, onDone: () -> Unit) -> Unit)? = null,
    onReportVideo: (videoId: String, reason: String) -> Unit,
    onBlockCreator: (creatorId: String) -> Unit,
    onGenuineViewReached: (videoId: String) -> Unit,
    onPlaybackError: (videoId: String, message: String) -> Unit,
    onOpenUpload: () -> Unit = {},
    onShareVideo: (String) -> Unit = {},
    enableShortsAds: Boolean = AdMobMonetizationManager.state.value.isSdkInitialized,
    shortsAdInterval: Int = CreatorPaisaAdMob.SHORTS_SWIPE_AD_INTERVAL,
    shortsAdUnitId: String = CreatorPaisaAdMob.SHORTS_INTERSTITIAL_AD_UNIT_ID,
    isShortDisliked: ((String) -> Boolean)? = null,
    shortDislikeCount: ((String) -> Long)? = null,
    onDislikeClick: ((String) -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val hostActivity = remember(context) { context.findShortsHostActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current

    var activeFeedTab by remember { mutableStateOf(ShortsFeedTab.FOR_YOU) }
    var isMuted by remember { mutableStateOf(false) }
    var activeCommentVideoId by remember { mutableStateOf<String?>(null) }
    var commentDraft by remember { mutableStateOf("") }
    var replyingToComment by remember { mutableStateOf<VideoComment?>(null) }
    var reportTarget by remember { mutableStateOf<VideoItem?>(null) }
    var reportReason by remember { mutableStateOf("") }
    var blockTargetCreator by remember { mutableStateOf<Pair<String, String>?>(null) }
    var lastTrackedPage by remember { mutableIntStateOf(-1) }
    var swipedVideosCount by remember { mutableIntStateOf(0) }
    var isShortsAdPlaying by remember { mutableStateOf(false) }
    var activeShortsAdOverlay by remember { mutableStateOf<AdOverlayRequest?>(null) }

    if (shorts.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .testTag("shorts_empty_or_loading")
        ) {
            if (isLoading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Loading vertical video feed from Firestore...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFF141414),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.14f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 380.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.34f),
                            modifier = Modifier.size(92.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = strings.noVideosFound,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onOpenUpload,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("shorts_empty_upload_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.LiveTv,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.uploadNewVideo,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val displayedShorts = remember(shorts, activeFeedTab, followedCreatorIds) {
        when (activeFeedTab) {
            ShortsFeedTab.FOR_YOU -> shorts
            ShortsFeedTab.FOLLOWING -> shorts.filter { it.creatorId in followedCreatorIds }
        }
    }

    // Reuse ONE pooled ExoPlayer across all Shorts swipes to prevent MediaCodec decoder thrashing
    val sharedPlayer = remember {
        ExoPlayerFactory.create(context, isShortLoop = true).apply {
            repeatMode = Player.REPEAT_MODE_ONE
        }
    }

    val pagerState = rememberPagerState(pageCount = { displayedShorts.size })
    val settledShort = if (displayedShorts.isNotEmpty()) {
        displayedShorts[pagerState.settledPage.coerceIn(0, displayedShorts.lastIndex)]
    } else {
        null
    }
    val settledIndex = if (displayedShorts.isNotEmpty()) {
        pagerState.settledPage.coerceIn(0, displayedShorts.lastIndex)
    } else {
        0
    }

    var isPlaying by remember { mutableStateOf(false) }
    var isPausedByUser by remember(settledShort?.id) { mutableStateOf(false) }
    var playbackState by remember { mutableIntStateOf(Player.STATE_IDLE) }
    var hasRenderedFirstFrame by remember(settledShort?.id) { mutableStateOf(false) }
    var playbackProgress by remember(settledShort?.id) { mutableFloatStateOf(0f) }
    var errorMessage by remember(settledShort?.id) { mutableStateOf<String?>(null) }
    var loadedMediaKey by remember { mutableStateOf<Pair<String, String>?>(null) }
    var viewRecordedForId by remember(settledShort?.id) { mutableStateOf(false) }

    val isSubscribedFlow = remember(settledShort?.creatorId, currentUserId) {
        val cid = settledShort?.creatorId
        if (cid != null) observeIsSubscribed(cid) else flowOf(false)
    }
    val isSubscribedToCreator by isSubscribedFlow.collectAsStateWithLifecycle(initialValue = false)
    val effectiveIsSubscribed = isSubscribedToCreator || (settledShort?.creatorId?.let { followedCreatorIds.contains(it) } == true)

    LaunchedEffect(isMuted) {
        sharedPlayer.volume = if (isMuted) 0f else 1f
    }

    LaunchedEffect(activeFeedTab) {
        lastTrackedPage = -1
        if (displayedShorts.isEmpty()) {
            sharedPlayer.playWhenReady = false
            sharedPlayer.pause()
        }
    }

    // Switch media only when the settled Short's ID or URI actually changes (ignores like/comment count updates)
    LaunchedEffect(settledShort?.id, settledShort?.videoUri, isShortsAdPlaying) {
        if (settledShort == null) {
            sharedPlayer.playWhenReady = false
            sharedPlayer.pause()
            return@LaunchedEffect
        }
        val targetKey = settledShort.id to settledShort.videoUri
        if (loadedMediaKey != targetKey) {
            loadedMediaKey = targetKey
            hasRenderedFirstFrame = false
            errorMessage = null
            if (settledShort.videoUri.isNotBlank()) {
                val playableUri = ExoPlayerFactory.resolvePlayableUri(settledShort.videoUri)
                    .getOrElse { err ->
                        playbackState = Player.STATE_IDLE
                        sharedPlayer.stop()
                        sharedPlayer.clearMediaItems()
                        errorMessage = err.message ?: "Short video source is unavailable."
                        return@LaunchedEffect
                    }
                playbackState = Player.STATE_BUFFERING
                sharedPlayer.setMediaItem(ExoPlayerFactory.buildMediaItem(playableUri), true)
                sharedPlayer.prepare()
                sharedPlayer.playWhenReady = !isPausedByUser && !isShortsAdPlaying && activeShortsAdOverlay == null
            } else {
                playbackState = Player.STATE_IDLE
                sharedPlayer.stop()
                sharedPlayer.clearMediaItems()
                errorMessage = "Short video source is unavailable."
            }
        }
    }

    // Trigger full-screen AdMob ad every 10 swiped Shorts videos and pause playback during ad
    LaunchedEffect(settledIndex, displayedShorts.size, enableShortsAds, shortsAdInterval) {
        if (displayedShorts.isEmpty()) return@LaunchedEffect
        if (lastTrackedPage == -1) {
            lastTrackedPage = settledIndex
        } else if (settledIndex != lastTrackedPage) {
            lastTrackedPage = settledIndex
            swipedVideosCount += 1
            if (enableShortsAds && shortsAdInterval > 0 && swipedVideosCount % shortsAdInterval == 0) {
                isShortsAdPlaying = true
                sharedPlayer.playWhenReady = false
                sharedPlayer.pause()
                AdMobMonetizationManager.showAdBreak(
                    activity = hostActivity,
                    placement = AdBreakType.SHORTS_FEED,
                    adUnitId = shortsAdUnitId,
                    onAdOpened = {
                        isShortsAdPlaying = true
                        sharedPlayer.playWhenReady = false
                        sharedPlayer.pause()
                    },
                    onAdClosed = {
                        isShortsAdPlaying = false
                        activeShortsAdOverlay = null
                        val activeVideo = settledShort
                        if (!isPausedByUser && errorMessage == null && activeVideo != null && activeVideo.videoUri.isNotBlank()) {
                            sharedPlayer.playWhenReady = true
                            sharedPlayer.play()
                        }
                    },
                    onFallbackToMockOverlay = { request ->
                        activeShortsAdOverlay = request
                    }
                )
            }
        }
    }

    // Preload next & previous Short segments into disk cache on Dispatchers.IO without extra players
    LaunchedEffect(settledIndex, displayedShorts) {
        val nextUri = displayedShorts.getOrNull(settledIndex + 1)?.videoUri
        val prevUri = displayedShorts.getOrNull(settledIndex - 1)?.videoUri
        if (!nextUri.isNullOrBlank()) {
            launch { ExoPlayerFactory.prefetchToCache(context, nextUri) }
        }
        if (!prevUri.isNullOrBlank()) {
            launch { ExoPlayerFactory.prefetchToCache(context, prevUri, maxBytes = 750_000L) }
        }
    }

    val currentShortId by rememberUpdatedState(settledShort?.id.orEmpty())
    val currentPausedByUser by rememberUpdatedState(isPausedByUser)
    val currentIsShortsAdPlaying by rememberUpdatedState(isShortsAdPlaying)
    val currentHasDisplayedShorts by rememberUpdatedState(displayedShorts.isNotEmpty())

    DisposableEffect(sharedPlayer, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                playbackState = state
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) {
                    ActivePlaybackCoordinator.onPlaybackStarted(sharedPlayer)
                }
            }

            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
            }

            override fun onPlayerError(error: PlaybackException) {
                val msg = error.message ?: "Short playback error (${error.errorCodeName})"
                errorMessage = msg
                if (currentShortId.isNotBlank()) {
                    onPlaybackError(currentShortId, msg)
                }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> sharedPlayer.pause()
                Lifecycle.Event.ON_RESUME -> if (currentHasDisplayedShorts && !currentPausedByUser && !currentIsShortsAdPlaying) {
                    sharedPlayer.play()
                }
                else -> Unit
            }
        }
        sharedPlayer.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sharedPlayer.removeListener(listener)
            ActivePlaybackCoordinator.onPlayerReleased(sharedPlayer)
            sharedPlayer.release()
        }
    }

    // Genuine 3-second view timer using local variable (only runs while real video frames are actively playing)
    LaunchedEffect(settledShort?.id, isPlaying, hasRenderedFirstFrame, viewRecordedForId, isShortsAdPlaying) {
        val activeId = settledShort?.id ?: return@LaunchedEffect
        if (!isPlaying || !hasRenderedFirstFrame || viewRecordedForId || isShortsAdPlaying) return@LaunchedEffect
        var activePlayMs = 0L
        while (isPlaying && hasRenderedFirstFrame && !viewRecordedForId && !isShortsAdPlaying) {
            delay(500L)
            activePlayMs += 500L
            if (activePlayMs >= UploadLimits.GENUINE_VIEW_MIN_PLAYBACK_MS) {
                viewRecordedForId = true
                onGenuineViewReached(activeId)
                break
            }
        }
    }

    // Update subtle bottom progress bar smoothly while actively playing
    LaunchedEffect(settledShort?.id, isPlaying) {
        while (isPlaying) {
            val dur = sharedPlayer.duration.coerceAtLeast(0L)
            val pos = sharedPlayer.currentPosition.coerceAtLeast(0L)
            playbackProgress = if (dur > 0L) (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f
            delay(200L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (displayedShorts.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(28.dp)
                    .testTag("shorts_following_empty_state")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Text(
                        text = strings.noFollowingShortsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.noFollowingShortsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { activeFeedTab = ShortsFeedTab.FOR_YOU },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("shorts_explore_for_you_button")
                    ) {
                        Text(strings.exploreForYouCta)
                    }
                }
            }
        } else {
            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                key = { index -> displayedShorts[index].id },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("shorts_vertical_pager")
            ) { index ->
                val shortVideo = displayedShorts[index]
                val isActivePage = settledIndex == index

                ShortSwipePage(
                    shortVideo = shortVideo,
                    isActivePage = isActivePage,
                    sharedPlayer = if (isActivePage) sharedPlayer else null,
                    isPlaying = if (isActivePage) isPlaying else false,
                    isPausedByUser = if (isActivePage) isPausedByUser else false,
                    isBuffering = isActivePage && playbackState == Player.STATE_BUFFERING && errorMessage == null,
                    hasRenderedFirstFrame = if (isActivePage) hasRenderedFirstFrame else false,
                    playbackProgress = if (isActivePage) playbackProgress else 0f,
                    errorMessage = if (isActivePage) errorMessage else null,
                    isMuted = isMuted,
                    isSubscribed = if (isActivePage) effectiveIsSubscribed else followedCreatorIds.contains(shortVideo.creatorId),
                    currentUserId = currentUserId,
                    currentLanguage = currentLanguage,
                    onTogglePlayPause = {
                        if (isActivePage) {
                            if (sharedPlayer.isPlaying || (!isPausedByUser && sharedPlayer.playWhenReady)) {
                                isPausedByUser = true
                                sharedPlayer.playWhenReady = false
                                sharedPlayer.pause()
                            } else {
                                isPausedByUser = false
                                sharedPlayer.playWhenReady = true
                                sharedPlayer.play()
                            }
                        }
                    },
                    onRetryPlayback = {
                        if (isActivePage && shortVideo.videoUri.isNotBlank()) {
                            errorMessage = null
                            hasRenderedFirstFrame = false
                            isPausedByUser = false
                            playbackState = Player.STATE_BUFFERING
                            sharedPlayer.setMediaItem(ExoPlayerFactory.buildMediaItem(shortVideo.videoUri), true)
                            sharedPlayer.prepare()
                            sharedPlayer.playWhenReady = true
                        }
                    },
                    onToggleMute = { isMuted = !isMuted },
                    onOpenFullPlayer = { onPlayShort(shortVideo.id) },
                    onCreatorClick = { onCreatorClick(shortVideo.creatorId) },
                    onSubscribeClick = { onSubscribeClick(shortVideo.creatorId) },
                    onLikeClick = { onLikeClick(shortVideo.id) },
                    onOpenComments = { activeCommentVideoId = shortVideo.id },
                    onShareClick = {
                        shareVideo(context, shortVideo)
                        onShareVideo(shortVideo.id)
                    },
                    onReportClick = {
                        reportTarget = shortVideo
                        reportReason = ""
                    },
                    onBlockCreatorClick = {
                        blockTargetCreator = shortVideo.creatorId to shortVideo.creatorName
                    },
                    onRemixClick = onOpenUpload,
                    isDislikedExternal = isShortDisliked?.invoke(shortVideo.id),
                    dislikeCountExternal = shortDislikeCount?.invoke(shortVideo.id),
                    onDislikeClick = onDislikeClick?.let { handler -> { handler(shortVideo.id) } }
                )
            }
        }

        // Pinned modern short-form top feed toggle ("Following" | "For You") + monetization status
        ShortsTopFeedOverlay(
            activeTab = activeFeedTab,
            onTabSelected = { activeFeedTab = it },
            showMonetizationBanner = true,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }

    activeShortsAdOverlay?.let { request ->
        AdMobVideoAdOverlayDialog(
            request = request,
            onAdCompleted = {
                isShortsAdPlaying = false
                activeShortsAdOverlay = null
                val activeVideo = settledShort
                if (!isPausedByUser && errorMessage == null && activeVideo != null && activeVideo.videoUri.isNotBlank()) {
                    sharedPlayer.playWhenReady = true
                    sharedPlayer.play()
                }
            }
        )
    }

    activeCommentVideoId?.let { vid ->
        val commentsFlow = remember(vid) { observeComments(vid) }
        val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
        val topComments = remember(comments) { comments.filter { it.parentCommentId == null } }
        val repliesByParent = remember(comments) {
            comments.filter { it.parentCommentId != null }.groupBy { it.parentCommentId!! }
        }
        val isOverLimit = commentDraft.length > UploadLimits.MAX_COMMENT_LENGTH
        ModalBottomSheet(
            onDismissRequest = {
                activeCommentVideoId = null
                replyingToComment = null
            },
            modifier = Modifier.testTag("shorts_comments_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${strings.commentsLabel} (${comments.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            activeCommentVideoId = null
                            replyingToComment = null
                        },
                        modifier = Modifier.testTag("shorts_comments_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.cancel
                        )
                    }
                }
                replyingToComment?.let { parent ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${strings.replyingTo} @${parent.username}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        TextButton(onClick = { replyingToComment = null }) {
                            Text(strings.cancel)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        placeholder = { Text(strings.addCommentHint) },
                        singleLine = true,
                        isError = isOverLimit,
                        supportingText = if (commentDraft.isNotEmpty()) {
                            {
                                Text(
                                    text = if (isOverLimit) {
                                        strings.commentTooLongError
                                    } else {
                                        "${commentDraft.length}/${UploadLimits.MAX_COMMENT_LENGTH}"
                                    },
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        } else null,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shorts_comment_input")
                    )
                    Button(
                        enabled = commentDraft.isNotBlank() && !isOverLimit,
                        onClick = {
                            val parent = replyingToComment
                            if (parent != null && onPostReply != null) {
                                onPostReply(vid, commentDraft, parent.id) {
                                    commentDraft = ""
                                    replyingToComment = null
                                }
                            } else {
                                onPostComment(vid, commentDraft) {
                                    commentDraft = ""
                                    replyingToComment = null
                                }
                            }
                        },
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("shorts_comment_send")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.postComment)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (topComments.isEmpty()) {
                    Text(
                        text = strings.noCommentsYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(topComments, key = { it.id }) { comment ->
                            Column {
                                Row(verticalAlignment = Alignment.Top) {
                                    CreatorAvatar(
                                        uri = comment.avatarUri,
                                        contentDescription = comment.username,
                                        size = 32.dp,
                                        modifier = Modifier.clickable {
                                            activeCommentVideoId = null
                                            onCreatorClick(comment.userId)
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(comment.username, style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            text = comment.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (onPostReply != null) {
                                        TextButton(onClick = { replyingToComment = comment }) {
                                            Text(strings.reply)
                                        }
                                    }
                                }
                                repliesByParent[comment.id].orEmpty().forEach { replyItem ->
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        modifier = Modifier.padding(start = 36.dp, top = 6.dp)
                                    ) {
                                        CreatorAvatar(
                                            uri = replyItem.avatarUri,
                                            contentDescription = replyItem.username,
                                            size = 24.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(replyItem.username, style = MaterialTheme.typography.labelMedium)
                                            Text(
                                                text = replyItem.text,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    reportTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text(strings.reportDialogTitle) },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text("Reason") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onReportVideo(target.id, reportReason)
                    reportTarget = null
                }) {
                    Text(strings.reportSubmit)
                }
            },
            dismissButton = {
                TextButton(onClick = { reportTarget = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    blockTargetCreator?.let { (creatorId, creatorName) ->
        AlertDialog(
            onDismissRequest = { blockTargetCreator = null },
            title = { Text(strings.blockUser) },
            text = { Text("Hide all Shorts and videos from $creatorName?") },
            confirmButton = {
                Button(
                    onClick = {
                        onBlockCreator(creatorId)
                        blockTargetCreator = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.blockUser)
                }
            },
            dismissButton = {
                TextButton(onClick = { blockTargetCreator = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShortSwipePage(
    shortVideo: VideoItem,
    isActivePage: Boolean,
    sharedPlayer: ExoPlayer?,
    isPlaying: Boolean,
    isPausedByUser: Boolean,
    isBuffering: Boolean,
    hasRenderedFirstFrame: Boolean,
    playbackProgress: Float,
    errorMessage: String?,
    isMuted: Boolean,
    isSubscribed: Boolean,
    currentUserId: String,
    currentLanguage: AppLanguage,
    onTogglePlayPause: () -> Unit,
    onRetryPlayback: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    onCreatorClick: () -> Unit,
    onSubscribeClick: () -> Unit,
    onLikeClick: () -> Unit,
    onOpenComments: () -> Unit,
    onShareClick: () -> Unit,
    onReportClick: () -> Unit,
    onBlockCreatorClick: () -> Unit,
    onRemixClick: () -> Unit = {},
    isDislikedExternal: Boolean? = null,
    dislikeCountExternal: Long? = null,
    onDislikeClick: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    var isDescriptionExpanded by remember(shortVideo.id) { mutableStateOf(false) }
    var doubleTapHeartTrigger by remember(shortVideo.id) { mutableIntStateOf(0) }
    var doubleTapOffset by remember(shortVideo.id) { mutableStateOf(Offset.Unspecified) }
    var lastTapOffset by remember(shortVideo.id) { mutableStateOf(Offset.Unspecified) }

    val latestIsLiked by rememberUpdatedState(shortVideo.isLikedByCurrentUser)
    val latestOnLikeClick by rememberUpdatedState(onLikeClick)

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("short_page_${shortVideo.id}")
    ) {
        val isWideViewport = maxHeight > 0.dp && (maxWidth / maxHeight) > (9f / 16f) + 0.08f
        val stageModifier = if (isWideViewport) {
            Modifier
                .fillMaxHeight()
                .aspectRatio(9f / 16f)
        } else {
            Modifier.fillMaxSize()
        }

        Box(
            modifier = stageModifier
                .background(Color.Black)
        ) {
            if (isActivePage && sharedPlayer != null) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            player = sharedPlayer
                        }
                    },
                    update = { pv ->
                        if (pv.player !== sharedPlayer) pv.player = sharedPlayer
                    },
                    onRelease = { pv ->
                        pv.player = null
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Keep crisp thumbnail visible until the first video frame renders (never flashes back during mid-play rebuffering)
            if (!isActivePage || !hasRenderedFirstFrame) {
                MediaImage(
                    uri = shortVideo.thumbnailUri,
                    contentDescription = shortVideo.title,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Interactive video stage with single-tap play/pause & double-tap heart burst to like
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(shortVideo.id) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull()
                                if (change != null && change.pressed) {
                                    lastTapOffset = change.position
                                }
                            }
                        }
                    }
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onTogglePlayPause,
                        onDoubleClick = {
                            doubleTapOffset = lastTapOffset
                            doubleTapHeartTrigger += 1
                            if (!latestIsLiked) {
                                latestOnLikeClick()
                            }
                        }
                    )
                    .testTag("shorts_video_stage_${shortVideo.id}")
            ) {
                // Top scrim for clean top tab readability
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .align(Alignment.TopCenter)
                        .background(ShortsTopScrim)
                )

                // Bottom scrim for high-contrast caption & action rail readability
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                        .align(Alignment.BottomCenter)
                        .background(ShortsBottomScrim)
                )
            }

            // Spring-animated floating heart burst on double tap
            ShortsDoubleTapHeartBurst(
                triggerId = doubleTapHeartTrigger,
                tapOffset = doubleTapOffset,
                videoId = shortVideo.id
            )

            // Buffering spinner when stream is loading or rebuffering (non-touch-blocking so stage taps pass through)
            if (isBuffering) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                        .testTag("shorts_buffering_${shortVideo.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(strings.bufferingVideo, color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Subtle pause indicator when paused by user
            AnimatedVisibility(
                visible = isActivePage && isPausedByUser && errorMessage == null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag("shorts_center_pause_badge_${shortVideo.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .background(Color.Black.copy(alpha = 0.62f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Resume Short",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            // Playback error + Retry overlay
            if (errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                        .testTag("shorts_error_overlay_${shortVideo.id}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onRetryPlayback,
                            modifier = Modifier.testTag("shorts_retry_button_${shortVideo.id}")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.retry)
                        }
                    }
                }
            }

            // Modern frosted-glass right-side engagement rail (Creator avatar, Like, Comment, Share, Play/Pause, Sound, More, Audio Disc)
            ShortsActionRail(
                shortVideo = shortVideo,
                currentUserId = currentUserId,
                isPlaying = isPlaying,
                isPausedByUser = isPausedByUser,
                isMuted = isMuted,
                isSubscribed = isSubscribed,
                onCreatorClick = onCreatorClick,
                onSubscribeClick = onSubscribeClick,
                onLikeClick = onLikeClick,
                onOpenComments = onOpenComments,
                onShareClick = onShareClick,
                onTogglePlayPause = onTogglePlayPause,
                onToggleMute = onToggleMute,
                onReportClick = onReportClick,
                onBlockCreatorClick = onBlockCreatorClick,
                onRemixClick = onRemixClick,
                isDislikedExternal = isDislikedExternal,
                dislikeCountExternal = dislikeCountExternal,
                onDislikeClick = onDislikeClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 22.dp)
            )

            // Bottom creator profile badge, title, expandable description + tags, audio ticker, views & full player
            ShortsBottomMetadataOverlay(
                shortVideo = shortVideo,
                currentUserId = currentUserId,
                isSubscribed = isSubscribed,
                isDescriptionExpanded = isDescriptionExpanded,
                currentLanguage = currentLanguage,
                onToggleDescription = { isDescriptionExpanded = !isDescriptionExpanded },
                onCreatorClick = onCreatorClick,
                onSubscribeClick = onSubscribeClick,
                onOpenFullPlayer = onOpenFullPlayer,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, end = 84.dp, bottom = 18.dp)
            )

            if (isActivePage && playbackProgress > 0f) {
                LinearProgressIndicator(
                    progress = { playbackProgress.coerceIn(0f, 1f) },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.White.copy(alpha = 0.24f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                        .testTag("shorts_progress_bar_${shortVideo.id}")
                )
            }
        }
    }
}
