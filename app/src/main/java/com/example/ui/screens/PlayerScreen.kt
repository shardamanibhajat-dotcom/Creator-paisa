package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import com.example.ads.AdBreakType
import com.example.ads.AdMobMonetizationManager
import com.example.ads.AdMobPlacementType
import com.example.ads.AdOverlayRequest
import com.example.ads.CreatorPaisaAdMob
import com.example.data.model.CreatorPlaylist
import com.example.data.model.UploadLimits
import com.example.data.model.UserProfile
import com.example.data.model.VideoComment
import com.example.data.model.VideoFormat
import com.example.data.model.VideoItem
import com.example.data.model.formatCompactCount
import com.example.data.model.formatDuration
import com.example.data.model.formatUploadDate
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.localization.categoryLabel
import com.example.media.ActivePlaybackCoordinator
import com.example.media.ExoPlayerFactory
import com.example.media.PlaybackTrackInfo
import com.example.media.VideoQualityOption
import com.example.ui.components.AdMobVideoAdOverlayDialog
import com.example.ui.components.AnimatedHeartIcon
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.MediaImage
import com.example.ui.components.MonetizationUnavailableBanner
import com.example.ui.components.SaveToPlaylistDialog
import com.example.ui.components.VideoCommentsBottomSheet
import com.example.ui.components.shareVideo
import com.example.ui.viewmodel.PlayerUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private tailrec fun Context.findPlayerHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findPlayerHostActivity()
    else -> null
}

@androidx.annotation.OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    currentUserId: String,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    uiState: PlayerUiState,
    targetCommentId: String? = null,
    ownPlaylists: List<CreatorPlaylist> = emptyList(),
    onAddToPlaylist: (playlistId: String) -> Unit = {},
    onCreatePlaylistAndAdd: (title: String) -> Unit = {},
    onBack: () -> Unit,
    onVideoClick: (String) -> Unit = {},
    onCreatorClick: (String) -> Unit,
    onGenuinePlaybackReached: () -> Unit,
    onSaveWatchHistory: (Long) -> Unit = {},
    onPlaybackError: (String) -> Unit,
    onClearPlaybackError: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onBlockCreator: () -> Unit,
    onPostComment: (String, String?, () -> Unit) -> Unit,
    onReportVideo: (String) -> Unit,
    onShareVideo: () -> Unit = {},
    enableVideoAds: Boolean = AdMobMonetizationManager.state.value.isSdkInitialized,
    midRollIntervalMs: Long = CreatorPaisaAdMob.MID_ROLL_INTERVAL_MS,
    isDisliked: Boolean? = null,
    dislikeCount: Long? = null,
    onToggleDislike: (() -> Unit)? = null
) {
    val video = uiState.video
    if (video == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Player", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("player_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Text("Video unavailable or removed.")
            }
        }
        return
    }

    LoadedPlayerScreen(
        video = video,
        currentUserId = currentUserId,
        currentLanguage = currentLanguage,
        uiState = uiState,
        targetCommentId = targetCommentId,
        ownPlaylists = ownPlaylists,
        onAddToPlaylist = onAddToPlaylist,
        onCreatePlaylistAndAdd = onCreatePlaylistAndAdd,
        onBack = onBack,
        onVideoClick = onVideoClick,
        onCreatorClick = onCreatorClick,
        onGenuinePlaybackReached = onGenuinePlaybackReached,
        onSaveWatchHistory = onSaveWatchHistory,
        onPlaybackError = onPlaybackError,
        onClearPlaybackError = onClearPlaybackError,
        onToggleLike = onToggleLike,
        onToggleSubscribe = onToggleSubscribe,
        onBlockCreator = onBlockCreator,
        onPostComment = onPostComment,
        onReportVideo = onReportVideo,
        onShareVideo = onShareVideo,
        enableVideoAds = enableVideoAds,
        midRollIntervalMs = midRollIntervalMs,
        isDisliked = isDisliked,
        dislikeCount = dislikeCount,
        onToggleDislike = onToggleDislike
    )
}

@androidx.annotation.OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoadedPlayerScreen(
    video: VideoItem,
    currentUserId: String,
    currentLanguage: AppLanguage,
    uiState: PlayerUiState,
    targetCommentId: String?,
    ownPlaylists: List<CreatorPlaylist>,
    onAddToPlaylist: (playlistId: String) -> Unit,
    onCreatePlaylistAndAdd: (title: String) -> Unit,
    onBack: () -> Unit,
    onVideoClick: (String) -> Unit,
    onCreatorClick: (String) -> Unit,
    onGenuinePlaybackReached: () -> Unit,
    onSaveWatchHistory: (Long) -> Unit,
    onPlaybackError: (String) -> Unit,
    onClearPlaybackError: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onBlockCreator: () -> Unit,
    onPostComment: (String, String?, () -> Unit) -> Unit,
    onReportVideo: (String) -> Unit,
    onShareVideo: () -> Unit,
    enableVideoAds: Boolean,
    midRollIntervalMs: Long,
    isDisliked: Boolean? = null,
    dislikeCount: Long? = null,
    onToggleDislike: (() -> Unit)? = null
) {
    var localDisliked by remember(video.id) { mutableStateOf(false) }
    val effectiveIsDisliked = isDisliked ?: localDisliked
    val effectiveDislikeCount = dislikeCount ?: ((if (localDisliked) 1L else 0L))
    val handleDislikeClick: () -> Unit = {
        if (onToggleDislike != null) {
            onToggleDislike()
        } else {
            localDisliked = !localDisliked
            if (localDisliked && video.isLikedByCurrentUser) {
                onToggleLike()
            }
        }
    }
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val hostActivity = remember(context) { context.findPlayerHostActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val isLongFormAdEligible = enableVideoAds && video.format == VideoFormat.LONG

    var isFullscreen by remember { mutableStateOf(false) }
    var showControls by remember(video.id) { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(false) }
    var isPausedByUser by remember(video.id) { mutableStateOf(false) }
    var playbackState by remember { mutableIntStateOf(Player.STATE_IDLE) }
    var hasRenderedFirstFrame by remember(video.id) { mutableStateOf(false) }
    var currentPositionMs by remember(video.id) { mutableLongStateOf(0L) }
    var totalDurationMs by remember(video.id) { mutableLongStateOf(0L) }
    var restoredSavedPosition by remember(video.id) { mutableStateOf(false) }
    var playbackSpeed by remember(video.id) { mutableFloatStateOf(1.0f) }
    var volumeLevel by remember(video.id) { mutableFloatStateOf(1.0f) }
    var isMuted by remember { mutableStateOf(false) }
    var selectedQuality by remember(video.id) { mutableStateOf(VideoQualityOption.AUTO) }
    var trackInfo by remember(video.id) { mutableStateOf(PlaybackTrackInfo()) }
    var commentText by remember { mutableStateOf("") }
    var replyingToComment by remember(video.id) { mutableStateOf<VideoComment?>(null) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }
    var showBlockConfirm by remember { mutableStateOf(false) }
    var showPlaylistPicker by remember { mutableStateOf(false) }
    var showCommentsSheet by remember(video.id) { mutableStateOf(false) }
    var preRollCompleted by remember(video.id, isLongFormAdEligible) {
        mutableStateOf(!isLongFormAdEligible)
    }
    var isAdPlaying by remember(video.id) { mutableStateOf(false) }
    var activeAdOverlay by remember(video.id) { mutableStateOf<AdOverlayRequest?>(null) }
    var resumePlaybackAfterAd by remember(video.id) { mutableStateOf(true) }
    var activeMidRollPlaybackMs by remember(video.id) { mutableLongStateOf(0L) }
    var postRollTriggered by remember(video.id) { mutableStateOf(false) }
    val latestComments by rememberUpdatedState(uiState.comments)
    val commentsSheetFlow = remember(video.id) { snapshotFlow { latestComments } }

    var isResolvingStorageUri by remember(video.id, video.videoUri) { mutableStateOf(false) }
    var retryNonce by remember(video.id) { mutableIntStateOf(0) }
    var preparedStreamKey by remember(video.id) { mutableStateOf<String?>(null) }

    val exoPlayer = remember(video.id) {
        ExoPlayerFactory.create(context, isShortLoop = false)
    }

    LaunchedEffect(selectedQuality, exoPlayer) {
        ExoPlayerFactory.applyQuality(exoPlayer, selectedQuality)
    }

    LaunchedEffect(playbackSpeed, exoPlayer) {
        exoPlayer.setPlaybackSpeed(playbackSpeed)
    }

    LaunchedEffect(volumeLevel, isMuted, exoPlayer) {
        exoPlayer.volume = if (isMuted) 0f else volumeLevel.coerceIn(0f, 1f)
    }

    val currentPausedByUser by rememberUpdatedState(isPausedByUser)
    val currentPlaybackError by rememberUpdatedState(uiState.playbackError)
    val latestSaveWatchHistory by rememberUpdatedState(onSaveWatchHistory)
    val currentIsAdPlaying by rememberUpdatedState(isAdPlaying)
    val currentPreRollCompleted by rememberUpdatedState(preRollCompleted)

    LaunchedEffect(video.id, video.videoUri, retryNonce, exoPlayer) {
        val rawUri = video.videoUri.trim()
        if (rawUri.isBlank()) {
            isResolvingStorageUri = false
            preparedStreamKey = null
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            return@LaunchedEffect
        }
        val key = "$rawUri#$retryNonce"
        if (preparedStreamKey == key) return@LaunchedEffect

        val playableUri = if (rawUri.startsWith("gs://", ignoreCase = true)) {
            isResolvingStorageUri = true
            val resolved = ExoPlayerFactory.resolvePlayableUri(rawUri)
            isResolvingStorageUri = false
            resolved.getOrElse { err ->
                onPlaybackError(err.message ?: "Unable to stream video from Firebase Storage.")
                return@LaunchedEffect
            }
        } else {
            rawUri
        }

        preparedStreamKey = key
        hasRenderedFirstFrame = false
        exoPlayer.setMediaItem(ExoPlayerFactory.buildMediaItem(playableUri), true)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = !isLongFormAdEligible && !currentPausedByUser && !currentIsAdPlaying
    }

    val completeAdBreak: (AdBreakType) -> Unit = { finishedType ->
        isAdPlaying = false
        activeAdOverlay = null
        if (finishedType == AdBreakType.PRE_ROLL) {
            preRollCompleted = true
        }
        if (resumePlaybackAfterAd && !currentPausedByUser && currentPlaybackError == null) {
            exoPlayer.playWhenReady = true
            exoPlayer.play()
        }
    }

    val launchAdBreak: (AdBreakType, Boolean) -> Unit = { placement, shouldResume ->
        resumePlaybackAfterAd = shouldResume
        isAdPlaying = true
        exoPlayer.playWhenReady = false
        exoPlayer.pause()
        AdMobMonetizationManager.showAdBreak(
            activity = hostActivity,
            placement = placement,
            adUnitId = AdMobMonetizationManager.resolveAdUnitId(
                context,
                AdMobPlacementType.INTERSTITIAL
            ),
            onAdOpened = {
                isAdPlaying = true
                exoPlayer.playWhenReady = false
                exoPlayer.pause()
            },
            onAdClosed = {
                completeAdBreak(placement)
            },
            onFallbackToMockOverlay = { request ->
                activeAdOverlay = request
            }
        )
    }

    LaunchedEffect(video.id, isLongFormAdEligible, preRollCompleted) {
        if (isLongFormAdEligible && !preRollCompleted && !isAdPlaying && activeAdOverlay == null) {
            launchAdBreak(AdBreakType.PRE_ROLL, true)
        }
    }

    LaunchedEffect(video.id, isLongFormAdEligible, preRollCompleted, isPlaying, isAdPlaying, midRollIntervalMs) {
        if (!isLongFormAdEligible || !preRollCompleted || !isPlaying || isAdPlaying || activeAdOverlay != null) {
            return@LaunchedEffect
        }
        val safeInterval = midRollIntervalMs.coerceAtLeast(1_000L)
        while (isPlaying && !isAdPlaying && activeAdOverlay == null) {
            delay(250L)
            activeMidRollPlaybackMs += 250L
            if (activeMidRollPlaybackMs >= safeInterval) {
                activeMidRollPlaybackMs = 0L
                launchAdBreak(AdBreakType.MID_ROLL, true)
                break
            }
        }
    }

    LaunchedEffect(video.id, isLongFormAdEligible, playbackState, postRollTriggered, isAdPlaying) {
        if (isLongFormAdEligible &&
            playbackState == Player.STATE_ENDED &&
            !postRollTriggered &&
            !isAdPlaying &&
            activeAdOverlay == null
        ) {
            postRollTriggered = true
            launchAdBreak(AdBreakType.POST_ROLL, false)
        }
    }

    DisposableEffect(exoPlayer, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                playbackState = state
                if (exoPlayer.duration > 0L) {
                    totalDurationMs = exoPlayer.duration
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) {
                    ActivePlaybackCoordinator.onPlaybackStarted(exoPlayer)
                }
            }

            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
            }

            override fun onTracksChanged(tracks: Tracks) {
                trackInfo = ExoPlayerFactory.inspectTracks(tracks)
            }

            override fun onPlayerError(error: PlaybackException) {
                onPlaybackError(error.message ?: "Playback error (${error.errorCodeName})")
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    latestSaveWatchHistory(exoPlayer.currentPosition.coerceAtLeast(0L))
                    exoPlayer.pause()
                }
                Lifecycle.Event.ON_RESUME -> if (
                    !currentPausedByUser &&
                    currentPlaybackError == null &&
                    !currentIsAdPlaying &&
                    currentPreRollCompleted
                ) {
                    exoPlayer.play()
                }
                else -> Unit
            }
        }
        exoPlayer.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            latestSaveWatchHistory(exoPlayer.currentPosition.coerceAtLeast(0L))
            exoPlayer.pause()
            exoPlayer.removeListener(listener)
            ActivePlaybackCoordinator.onPlayerReleased(exoPlayer)
            exoPlayer.release()
        }
    }

    LaunchedEffect(video.id, playbackState, uiState.savedPositionMs) {
        if (restoredSavedPosition) return@LaunchedEffect
        if (playbackState == Player.STATE_READY && uiState.savedPositionMs > 1_500L) {
            val dur = exoPlayer.duration
            if (dur <= 0L || uiState.savedPositionMs < dur - 3_000L) {
                exoPlayer.seekTo(uiState.savedPositionMs)
                currentPositionMs = uiState.savedPositionMs
            }
            restoredSavedPosition = true
        }
    }

    LaunchedEffect(exoPlayer, video.id, isPlaying) {
        var ticksSinceSave = 0
        if (isPlaying) {
            latestSaveWatchHistory(exoPlayer.currentPosition.coerceAtLeast(0L))
        }
        while (true) {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration
            currentPositionMs = pos
            if (dur > 0L) {
                totalDurationMs = dur
            }
            if (isPlaying) {
                ticksSinceSave++
                if (ticksSinceSave >= 20) {
                    ticksSinceSave = 0
                    latestSaveWatchHistory(pos)
                }
            }
            delay(250L)
        }
    }

    LaunchedEffect(video.id, isPlaying, uiState.isViewRecordedThisSession) {
        if (!isPlaying || uiState.isViewRecordedThisSession) return@LaunchedEffect
        var activePlaybackMillis = 0L
        while (isPlaying && !uiState.isViewRecordedThisSession) {
            delay(500L)
            activePlaybackMillis += 500L
            if (activePlaybackMillis >= UploadLimits.GENUINE_VIEW_MIN_PLAYBACK_MS) {
                onGenuinePlaybackReached()
                break
            }
        }
    }

    val isBuffering = (isResolvingStorageUri || playbackState == Player.STATE_BUFFERING || playbackState == Player.STATE_IDLE) &&
        video.videoUri.isNotBlank() &&
        uiState.playbackError == null

    val onTogglePlayPause = {
        if (exoPlayer.isPlaying) {
            isPausedByUser = true
            latestSaveWatchHistory(exoPlayer.currentPosition.coerceAtLeast(0L))
            exoPlayer.pause()
        } else if (!isAdPlaying && activeAdOverlay == null) {
            isPausedByUser = false
            if (playbackState == Player.STATE_ENDED) {
                postRollTriggered = false
                exoPlayer.seekTo(0L)
                currentPositionMs = 0L
            }
            exoPlayer.play()
        }
    }

    val onSeekTo: (Long) -> Unit = { targetMs ->
        val maxDur = if (totalDurationMs > 0L) {
            totalDurationMs
        } else {
            (video.durationSeconds.coerceAtLeast(1L)) * 1000L
        }
        val clamped = targetMs.coerceIn(0L, maxDur)
        exoPlayer.seekTo(clamped)
        currentPositionMs = clamped
        latestSaveWatchHistory(clamped)
    }

    val onSeekBy: (Long) -> Unit = { deltaMs ->
        val basePos = exoPlayer.currentPosition.coerceAtLeast(0L)
        onSeekTo(basePos + deltaMs)
    }

    val onRetryPlayback = {
        onClearPlaybackError()
        isPausedByUser = false
        if (video.videoUri.isNotBlank()) {
            retryNonce++
        }
    }

    val topLevelComments = remember(uiState.comments) {
        val commentIds = uiState.comments.map { it.id }.toHashSet()
        uiState.comments.filter { it.parentCommentId == null || !commentIds.contains(it.parentCommentId) }
    }
    val repliesByParent = remember(uiState.comments) {
        uiState.comments
            .filter { it.parentCommentId != null }
            .groupBy { it.parentCommentId!! }
            .mapValues { (_, list) -> list.sortedBy { it.createdAt } }
    }

    val listState = rememberLazyListState()
    var hasScrolledToTargetComment by remember(video.id, targetCommentId) { mutableStateOf(false) }

    LaunchedEffect(targetCommentId, topLevelComments.size, repliesByParent.size) {
        val target = targetCommentId ?: return@LaunchedEffect
        if (hasScrolledToTargetComment || topLevelComments.isEmpty()) return@LaunchedEffect
        val matchedIndex = topLevelComments.indexOfFirst { top ->
            top.id == target || repliesByParent[top.id].orEmpty().any { it.id == target }
        }
        if (matchedIndex >= 0) {
            hasScrolledToTargetComment = true
            listState.animateScrollToItem(index = 3 + matchedIndex)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(video.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("player_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = 28.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .testTag("player_screen")
            ) {
                item(key = "player_viewport", contentType = "player") {
                    PlayerViewportBox(
                        video = video,
                        exoPlayer = exoPlayer,
                        isFullscreen = isFullscreen,
                        isPlaying = isPlaying,
                        isBuffering = isBuffering,
                        hasRenderedFirstFrame = hasRenderedFirstFrame,
                        playbackError = uiState.playbackError,
                        currentPositionMs = currentPositionMs,
                        totalDurationMs = totalDurationMs,
                        playbackSpeed = playbackSpeed,
                        volumeLevel = volumeLevel,
                        isMuted = isMuted,
                        selectedQuality = selectedQuality,
                        trackInfo = trackInfo,
                        showControls = showControls,
                        onToggleControls = { showControls = !showControls },
                        onTogglePlayPause = onTogglePlayPause,
                        onSeekTo = onSeekTo,
                        onSeekBy = onSeekBy,
                        onChangeSpeed = { speed ->
                            playbackSpeed = speed
                            exoPlayer.setPlaybackSpeed(speed)
                        },
                        onChangeVolume = { vol ->
                            volumeLevel = vol.coerceIn(0f, 1f)
                            if (vol > 0.01f && isMuted) {
                                isMuted = false
                            } else if (vol <= 0.01f) {
                                isMuted = true
                            }
                        },
                        onToggleMute = { isMuted = !isMuted },
                        onSelectQuality = { option ->
                            selectedQuality = option
                            ExoPlayerFactory.applyQuality(exoPlayer, option)
                        },
                        onEnterFullscreen = { isFullscreen = true },
                        onRetryPlayback = onRetryPlayback,
                        isFollowingCreator = uiState.isSubscribed,
                        showFollowButton = video.creatorId != currentUserId,
                        onCreatorClick = { onCreatorClick(video.creatorId) },
                        onFollowClick = onToggleSubscribe,
                        onToggleLike = onToggleLike,
                        onOpenComments = { showCommentsSheet = true }
                    )
                }

                item(key = "player_details", contentType = "details") {
                    PlayerDetailsSection(
                        video = video,
                        creator = uiState.creator,
                        commentsCount = uiState.comments.size,
                        currentUserId = currentUserId,
                        currentLanguage = currentLanguage,
                        isAdaptiveStream = trackInfo.isAdaptiveStream,
                        isViewRecordedThisSession = uiState.isViewRecordedThisSession,
                        isSubscribed = uiState.isSubscribed,
                        isDisliked = effectiveIsDisliked,
                        dislikeCount = effectiveDislikeCount,
                        onToggleLike = onToggleLike,
                        onToggleDislike = handleDislikeClick,
                        onOpenComments = { showCommentsSheet = true },
                        onShare = {
                            shareVideo(context, video)
                            onShareVideo()
                        },
                        onOpenPlaylists = { showPlaylistPicker = true },
                        onOpenReport = {
                            reportReason = ""
                            showReportDialog = true
                        },
                        onOpenBlock = { showBlockConfirm = true },
                        onCreatorClick = { onCreatorClick(video.creatorId) },
                        onToggleSubscribe = onToggleSubscribe
                    )
                }

                item(key = "comment_composer", contentType = "composer") {
                    PlayerCommentComposer(
                        totalHeaderComments = uiState.comments.size.coerceAtLeast(video.commentCount.toInt()),
                        commentText = commentText,
                        onCommentTextChange = { commentText = it },
                        replyingToComment = replyingToComment,
                        onCancelReply = { replyingToComment = null },
                        onPost = {
                            val parentId = replyingToComment?.id
                            onPostComment(commentText, parentId) {
                                commentText = ""
                                replyingToComment = null
                            }
                        }
                    )
                }

                items(topLevelComments, key = { it.id }, contentType = { "comment" }) { comment ->
                    val replies = repliesByParent[comment.id].orEmpty()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        CommentItemRow(
                            comment = comment,
                            currentLanguage = currentLanguage,
                            replyLabel = strings.reply,
                            onReplyClick = { replyingToComment = comment },
                            isReply = false,
                            isHighlighted = targetCommentId == comment.id
                        )
                        replies.forEach { reply ->
                            CommentItemRow(
                                comment = reply,
                                currentLanguage = currentLanguage,
                                replyLabel = strings.reply,
                                onReplyClick = { replyingToComment = comment },
                                isReply = true,
                                isHighlighted = targetCommentId == reply.id
                            )
                        }
                    }
                }

                if (uiState.relatedVideos.isNotEmpty()) {
                    item(key = "related_videos_header", contentType = "section_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = strings.relatedVideosTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("related_videos_section_header")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    items(uiState.relatedVideos, key = { "rel_${it.id}" }, contentType = { "related_video" }) { related ->
                        RelatedVideoRow(
                            video = related,
                            currentLanguage = currentLanguage,
                            onClick = { onVideoClick(related.id) }
                        )
                    }
                }
            }
        }
    }

    if (isFullscreen) {
        FullscreenPlayerDialog(
            video = video,
            exoPlayer = exoPlayer,
            isPlaying = isPlaying,
            isBuffering = isBuffering,
            playbackError = uiState.playbackError,
            currentPositionMs = currentPositionMs,
            totalDurationMs = totalDurationMs,
            playbackSpeed = playbackSpeed,
            volumeLevel = volumeLevel,
            isMuted = isMuted,
            selectedQuality = selectedQuality,
            trackInfo = trackInfo,
            showControls = showControls,
            onToggleControls = { showControls = !showControls },
            onTogglePlayPause = onTogglePlayPause,
            onSeekTo = onSeekTo,
            onSeekBy = onSeekBy,
            onChangeSpeed = { speed ->
                playbackSpeed = speed
                exoPlayer.setPlaybackSpeed(speed)
            },
            onChangeVolume = { vol ->
                volumeLevel = vol.coerceIn(0f, 1f)
                if (vol > 0.01f && isMuted) {
                    isMuted = false
                } else if (vol <= 0.01f) {
                    isMuted = true
                }
            },
            onToggleMute = { isMuted = !isMuted },
            onSelectQuality = { option ->
                selectedQuality = option
                ExoPlayerFactory.applyQuality(exoPlayer, option)
            },
            onExitFullscreen = { isFullscreen = false },
            onRetryPlayback = onRetryPlayback,
            isFollowingCreator = uiState.isSubscribed,
            showFollowButton = video.creatorId != currentUserId,
            onCreatorClick = {
                isFullscreen = false
                onCreatorClick(video.creatorId)
            },
            onFollowClick = onToggleSubscribe,
            onToggleLike = onToggleLike,
            onOpenComments = {
                isFullscreen = false
                showCommentsSheet = true
            }
        )
    }

    PlayerModalsAndOverlays(
        video = video,
        currentLanguage = currentLanguage,
        ownPlaylists = ownPlaylists,
        commentsSheetFlow = commentsSheetFlow,
        showReportDialog = showReportDialog,
        reportReason = reportReason,
        onReportReasonChange = { reportReason = it },
        onDismissReport = { showReportDialog = false },
        onConfirmReport = {
            onReportVideo(reportReason)
            showReportDialog = false
        },
        showBlockConfirm = showBlockConfirm,
        onDismissBlock = { showBlockConfirm = false },
        onConfirmBlock = {
            showBlockConfirm = false
            onBlockCreator()
        },
        showPlaylistPicker = showPlaylistPicker,
        onDismissPlaylistPicker = { showPlaylistPicker = false },
        onAddToPlaylist = { pid ->
            onAddToPlaylist(pid)
            showPlaylistPicker = false
        },
        onCreatePlaylistAndAdd = { title ->
            onCreatePlaylistAndAdd(title)
            showPlaylistPicker = false
        },
        showCommentsSheet = showCommentsSheet,
        onDismissCommentsSheet = { showCommentsSheet = false },
        onPostComment = onPostComment,
        onCreatorClickFromComments = { cid ->
            showCommentsSheet = false
            onCreatorClick(cid)
        },
        activeAdOverlay = activeAdOverlay,
        onCompleteAdBreak = completeAdBreak
    )
}

@Composable
private fun PlayerDetailsSection(
    video: VideoItem,
    creator: UserProfile?,
    commentsCount: Int,
    currentUserId: String,
    currentLanguage: AppLanguage,
    isAdaptiveStream: Boolean,
    isViewRecordedThisSession: Boolean,
    isSubscribed: Boolean,
    isDisliked: Boolean = false,
    dislikeCount: Long = 0L,
    onToggleLike: () -> Unit,
    onToggleDislike: () -> Unit = {},
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenReport: () -> Unit,
    onOpenBlock: () -> Unit,
    onCreatorClick: () -> Unit,
    onToggleSubscribe: () -> Unit
) {
    val strings = LocalAppStrings.current
    Column(modifier = Modifier.padding(16.dp)) {
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "${video.format.name} · ${formatDuration(video.durationSeconds)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = categoryLabel(video.category, currentLanguage),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            if (ExoPlayerFactory.isFirebaseStorageUri(video.videoUri)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .testTag("player_storage_source_badge")
                        .semantics(mergeDescendants = true) {}
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.firebaseStorageStreamBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            if (isAdaptiveStream || video.videoUri.contains(".m3u8", ignoreCase = true)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = strings.adaptiveStreamBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${formatCompactCount(video.viewCount)} ${strings.viewsLabel} · ${
                formatUploadDate(video.createdAt, currentLanguage == AppLanguage.HINDI)
            }",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("player_view_count")
        )

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = video.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (isViewRecordedThisSession) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isViewRecordedThisSession) {
                        strings.genuineViewCounted
                    } else {
                        strings.genuineViewPending
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (video.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = video.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        MonetizationUnavailableBanner()
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            Button(
                onClick = onToggleLike,
                colors = if (video.isLikedByCurrentUser) {
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                } else {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                },
                modifier = Modifier.testTag("player_like_button")
            ) {
                AnimatedHeartIcon(
                    isLiked = video.isLikedByCurrentUser,
                    animationKey = video.id,
                    iconSize = 18.dp,
                    likedTint = MaterialTheme.colorScheme.onPrimary,
                    unlikedTint = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatCompactCount(video.likeCount),
                    modifier = Modifier.testTag("player_like_count")
                )
            }

            OutlinedButton(
                onClick = onToggleDislike,
                colors = if (isDisliked) {
                    ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                } else {
                    ButtonDefaults.outlinedButtonColors()
                },
                modifier = Modifier.testTag("player_dislike_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ThumbDown,
                    contentDescription = "Dislike",
                    modifier = Modifier.size(18.dp)
                )
                if (dislikeCount > 0L) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatCompactCount(dislikeCount),
                        modifier = Modifier.testTag("player_dislike_count")
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenComments,
                modifier = Modifier.testTag("player_comment_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Comment,
                    contentDescription = strings.commentsLabel,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatCompactCount(video.commentCount.coerceAtLeast(commentsCount.toLong())),
                    modifier = Modifier.testTag("player_comment_count")
                )
            }

            OutlinedButton(
                onClick = onShare,
                modifier = Modifier.testTag("player_share_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.share)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = formatCompactCount(video.shareCount),
                    modifier = Modifier.testTag("player_share_count")
                )
            }

            OutlinedButton(
                onClick = onOpenPlaylists,
                modifier = Modifier.testTag("player_save_playlist_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = strings.saveToPlaylist, modifier = Modifier.size(18.dp))
            }

            OutlinedButton(
                onClick = onOpenReport,
                modifier = Modifier.testTag("player_report_button")
            ) {
                Icon(Icons.Default.Flag, contentDescription = strings.report, modifier = Modifier.size(18.dp))
            }

            if (video.creatorId != currentUserId) {
                OutlinedButton(
                    onClick = onOpenBlock,
                    modifier = Modifier.testTag("player_block_creator_button")
                ) {
                    Icon(Icons.Default.Block, contentDescription = strings.blockUser, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onCreatorClick)
                        .testTag("player_creator_link")
                ) {
                    CreatorAvatar(
                        uri = video.creatorAvatarUri,
                        contentDescription = video.creatorName,
                        size = 44.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = video.creatorName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        val subText = if (creator?.hideSubscriberCount == true && creator.id != currentUserId) {
                            strings.subscribersHidden
                        } else {
                            "${formatCompactCount(creator?.subscriberCount ?: 0L)} ${strings.subscribersLabel}"
                        }
                        Text(
                            text = subText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (video.creatorId != currentUserId) {
                    Button(
                        onClick = onToggleSubscribe,
                        colors = if (isSubscribed) {
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        modifier = Modifier.testTag("player_subscribe_button")
                    ) {
                        Text(if (isSubscribed) strings.subscribed else strings.subscribe)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerCommentComposer(
    totalHeaderComments: Int,
    commentText: String,
    onCommentTextChange: (String) -> Unit,
    replyingToComment: VideoComment?,
    onCancelReply: () -> Unit,
    onPost: () -> Unit
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        HorizontalDivider()
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "${strings.commentsLabel} ($totalHeaderComments)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("player_comments_header_count")
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (replyingToComment != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .testTag("replying_to_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${strings.replyingTo} @${replyingToComment.username}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onCancelReply,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("cancel_reply_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.cancel,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        val commentTrimLen = commentText.trim().length
        val commentOverLimit = commentTrimLen > 500
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            OutlinedTextField(
                value = commentText,
                onValueChange = onCommentTextChange,
                placeholder = {
                    Text(
                        if (replyingToComment != null) {
                            "${strings.replyingTo} @${replyingToComment.username}..."
                        } else {
                            strings.addCommentHint
                        }
                    )
                },
                isError = commentOverLimit,
                supportingText = if (commentText.isNotEmpty()) {
                    {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (commentOverLimit) strings.commentTooLongError else "",
                                color = MaterialTheme.colorScheme.error
                            )
                            Text("$commentTrimLen / 500")
                        }
                    }
                } else null,
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("comment_input")
            )
            Button(
                enabled = !commentOverLimit,
                onClick = onPost,
                modifier = Modifier
                    .height(54.dp)
                    .testTag("post_comment_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.postComment)
            }
        }
    }
}

@Composable
private fun PlayerModalsAndOverlays(
    video: VideoItem,
    currentLanguage: AppLanguage,
    ownPlaylists: List<CreatorPlaylist>,
    commentsSheetFlow: Flow<List<VideoComment>>,
    showReportDialog: Boolean,
    reportReason: String,
    onReportReasonChange: (String) -> Unit,
    onDismissReport: () -> Unit,
    onConfirmReport: () -> Unit,
    showBlockConfirm: Boolean,
    onDismissBlock: () -> Unit,
    onConfirmBlock: () -> Unit,
    showPlaylistPicker: Boolean,
    onDismissPlaylistPicker: () -> Unit,
    onAddToPlaylist: (String) -> Unit,
    onCreatePlaylistAndAdd: (String) -> Unit,
    showCommentsSheet: Boolean,
    onDismissCommentsSheet: () -> Unit,
    onPostComment: (String, String?, () -> Unit) -> Unit,
    onCreatorClickFromComments: (String) -> Unit,
    activeAdOverlay: AdOverlayRequest?,
    onCompleteAdBreak: (AdBreakType) -> Unit
) {
    val strings = LocalAppStrings.current
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = onDismissReport,
            title = { Text(strings.reportDialogTitle) },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = onReportReasonChange,
                    label = { Text("Reason") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = onConfirmReport) {
                    Text(strings.reportSubmit)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissReport) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showBlockConfirm) {
        AlertDialog(
            onDismissRequest = onDismissBlock,
            title = { Text(strings.blockUser) },
            text = { Text("Hide all videos and comments from ${video.creatorName}?") },
            confirmButton = {
                Button(
                    onClick = onConfirmBlock,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.blockUser)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissBlock) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showPlaylistPicker) {
        SaveToPlaylistDialog(
            playlists = ownPlaylists,
            onDismiss = onDismissPlaylistPicker,
            onSelectPlaylist = onAddToPlaylist,
            onCreateAndAdd = onCreatePlaylistAndAdd
        )
    }

    if (showCommentsSheet) {
        VideoCommentsBottomSheet(
            video = video,
            currentLanguage = currentLanguage,
            observeComments = { commentsSheetFlow },
            onPostComment = { _, text, parentCommentId, onSuccess ->
                onPostComment(text, parentCommentId, onSuccess)
            },
            onCreatorClick = onCreatorClickFromComments,
            onDismiss = onDismissCommentsSheet
        )
    }

    activeAdOverlay?.let { request ->
        AdMobVideoAdOverlayDialog(
            request = request,
            onAdCompleted = {
                onCompleteAdBreak(request.placement)
            }
        )
    }
}

@Composable
private fun CommentItemRow(
    comment: VideoComment,
    currentLanguage: AppLanguage,
    replyLabel: String,
    onReplyClick: () -> Unit,
    isReply: Boolean,
    isHighlighted: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isHighlighted) {
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("highlighted_comment_${comment.id}")
                } else {
                    Modifier
                }
            )
            .padding(
                start = if (isReply) 38.dp else 0.dp,
                top = if (isReply) 6.dp else 2.dp,
                bottom = 2.dp
            )
            .testTag("comment_item_${comment.id}")
    ) {
        CreatorAvatar(
            uri = comment.avatarUri,
            contentDescription = comment.username,
            size = if (isReply) 28.dp else 34.dp
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = comment.username,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = formatUploadDate(comment.createdAt, currentLanguage == AppLanguage.HINDI),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = comment.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = onReplyClick,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("reply_button_${comment.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Reply,
                    contentDescription = replyLabel,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(replyLabel, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun RelatedVideoRow(
    video: VideoItem,
    currentLanguage: AppLanguage,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("related_video_card_${video.id}")
    ) {
        Box(
            modifier = Modifier
                .width(140.dp)
                .height(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
        ) {
            MediaImage(
                uri = video.thumbnailUri,
                contentDescription = video.title,
                modifier = Modifier.fillMaxSize()
            )
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(26.dp)
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color.Black.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp)
            ) {
                Text(
                    text = formatDuration(video.durationSeconds),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = video.creatorName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${formatCompactCount(video.viewCount)} ${strings.viewsLabel} · ${
                    formatUploadDate(video.createdAt, currentLanguage == AppLanguage.HINDI)
                }",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
