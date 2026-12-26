package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.model.VideoItem
import com.example.data.model.formatCompactCount
import com.example.data.model.formatDuration
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.localization.categoryLabel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

enum class ShortsFeedTab {
    FOR_YOU,
    FOLLOWING
}

private val OverlayTextShadow = Shadow(
    color = Color.Black.copy(alpha = 0.78f),
    offset = Offset(0f, 2f),
    blurRadius = 6f
)

@Composable
fun ShortsTopFeedOverlay(
    activeTab: ShortsFeedTab,
    onTabSelected: (ShortsFeedTab) -> Unit,
    showMonetizationBanner: Boolean = true,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, start = 14.dp, end = 14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.46f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(4.dp)
            ) {
                ShortsTabPill(
                    label = strings.followingTab,
                    selected = activeTab == ShortsFeedTab.FOLLOWING,
                    onClick = { onTabSelected(ShortsFeedTab.FOLLOWING) },
                    testTag = "shorts_tab_following"
                )
                ShortsTabPill(
                    label = strings.forYouTab,
                    selected = activeTab == ShortsFeedTab.FOR_YOU,
                    onClick = { onTabSelected(ShortsFeedTab.FOR_YOU) },
                    testTag = "shorts_tab_for_you"
                )
            }
        }
        if (showMonetizationBanner) {
            Spacer(modifier = Modifier.height(8.dp))
            MonetizationUnavailableBanner()
        }
    }
}

@Composable
private fun ShortsTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(durationMillis = 180),
        label = "shorts_tab_container"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.76f),
        animationSpec = tween(durationMillis = 180),
        label = "shorts_tab_content"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun ShortsDoubleTapHeartBurst(
    triggerId: Int,
    tapOffset: Offset,
    videoId: String,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    val scale = remember { Animatable(0.4f) }
    val alpha = remember { Animatable(0f) }
    val density = LocalDensity.current
    val halfHeartPx = with(density) { 48.dp.toPx() }

    LaunchedEffect(triggerId) {
        if (triggerId <= 0) return@LaunchedEffect
        visible = true
        scale.snapTo(0.45f)
        alpha.snapTo(1f)
        scale.animateTo(
            targetValue = 1.25f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        delay(480L)
        alpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
        )
        visible = false
    }

    if (visible) {
        Box(modifier = modifier.fillMaxSize()) {
            val iconModifier = if (tapOffset != Offset.Unspecified) {
                Modifier
                    .offset {
                        IntOffset(
                            x = (tapOffset.x - halfHeartPx).roundToInt(),
                            y = (tapOffset.y - halfHeartPx).roundToInt()
                        )
                    }
            } else {
                Modifier.align(Alignment.Center)
            }
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = iconModifier
                    .size(96.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        this.alpha = alpha.value
                        rotationZ = -10f
                    }
                    .testTag("shorts_double_tap_heart_$videoId")
            )
        }
    }
}

@Composable
fun ShortsActionRail(
    shortVideo: VideoItem,
    currentUserId: String,
    isPlaying: Boolean,
    isPausedByUser: Boolean,
    isMuted: Boolean,
    isSubscribed: Boolean,
    onCreatorClick: () -> Unit,
    onSubscribeClick: () -> Unit,
    onLikeClick: () -> Unit,
    onOpenComments: () -> Unit,
    onShareClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleMute: () -> Unit,
    onReportClick: () -> Unit,
    onBlockCreatorClick: () -> Unit,
    onRemixClick: () -> Unit = {},
    isDislikedExternal: Boolean? = null,
    dislikeCountExternal: Long? = null,
    onDislikeClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showMoreMenu by remember(shortVideo.id) { mutableStateOf(false) }
    var localDisliked by remember(shortVideo.id) { mutableStateOf(false) }
    val isDisliked = isDislikedExternal ?: localDisliked

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        // Creator avatar with quick "+" follow badge on the right rail
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onCreatorClick)
                    .testTag("shorts_rail_creator_${shortVideo.id}")
            ) {
                CreatorAvatar(
                    uri = shortVideo.creatorAvatarUri,
                    contentDescription = shortVideo.creatorName,
                    size = 42.dp
                )
            }
            if (shortVideo.creatorId != currentUserId) {
                Surface(
                    onClick = onSubscribeClick,
                    shape = CircleShape,
                    color = if (isSubscribed) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    border = BorderStroke(1.5.dp, Color.Black),
                    modifier = Modifier
                        .offset(y = 6.dp)
                        .size(20.dp)
                        .testTag("shorts_rail_follow_${shortVideo.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSubscribed) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = if (isSubscribed) strings.following else strings.follow,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        // Like overlay button + live count
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val likeBorderColor by animateColorAsState(
                targetValue = if (shortVideo.isLikedByCurrentUser) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                } else {
                    Color.White.copy(alpha = 0.22f)
                },
                animationSpec = tween(durationMillis = 180),
                label = "shorts_like_border"
            )
            val likeBgColor by animateColorAsState(
                targetValue = if (shortVideo.isLikedByCurrentUser) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                } else {
                    Color.Black.copy(alpha = 0.44f)
                },
                animationSpec = tween(durationMillis = 180),
                label = "shorts_like_bg"
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClickLabel = strings.like, onClick = onLikeClick)
                    .semantics(mergeDescendants = true) {}
                    .testTag("shorts_like_button_${shortVideo.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(likeBgColor)
                        .border(1.dp, likeBorderColor, CircleShape)
                ) {
                    AnimatedHeartIcon(
                        isLiked = shortVideo.isLikedByCurrentUser,
                        animationKey = shortVideo.id,
                        iconSize = 24.dp,
                        likedTint = MaterialTheme.colorScheme.primary,
                        unlikedTint = Color.White,
                        contentDescription = strings.like,
                        modifier = Modifier.testTag("shorts_like_icon_${shortVideo.id}")
                    )
                }
            }
            AnimatedRailCount(
                count = shortVideo.likeCount,
                testTag = "shorts_like_count_${shortVideo.id}"
            )
        }

        // Dislike toggle button (synced externally or local visual state)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClickLabel = "Dislike") {
                        if (onDislikeClick != null) {
                            onDislikeClick()
                        } else {
                            localDisliked = !localDisliked
                            if (localDisliked && shortVideo.isLikedByCurrentUser) {
                                onLikeClick()
                            }
                        }
                    }
                    .testTag("shorts_dislike_button_${shortVideo.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDisliked) Color.White.copy(alpha = 0.22f)
                            else Color.Black.copy(alpha = 0.44f)
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.ThumbDown,
                        contentDescription = "Dislike",
                        tint = if (isDisliked) MaterialTheme.colorScheme.primary else Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Text(
                text = if (dislikeCountExternal != null && dislikeCountExternal > 0L) {
                    formatCompactCount(dislikeCountExternal)
                } else {
                    "Dislike"
                },
                style = MaterialTheme.typography.labelSmall.copy(shadow = OverlayTextShadow),
                color = Color.White,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }

        // Comment overlay button + live count
        ShortsRailIconWithCount(
            icon = Icons.AutoMirrored.Filled.Comment,
            contentDescription = strings.commentsLabel,
            count = shortVideo.commentCount,
            onClick = onOpenComments,
            buttonTestTag = "shorts_comment_button_${shortVideo.id}",
            countTestTag = "shorts_comment_count_${shortVideo.id}"
        )

        // Share overlay button + label/count
        ShortsRailIconWithCount(
            icon = Icons.Default.Share,
            contentDescription = strings.share,
            count = shortVideo.shareCount,
            onClick = onShareClick,
            buttonTestTag = "shorts_share_button_${shortVideo.id}",
            countTestTag = "shorts_share_count_${shortVideo.id}"
        )

        // Remix button -> opens Create a Short upload flow
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ShortsRailCircleButton(
                icon = Icons.Default.Sync,
                contentDescription = "Remix",
                onClick = onRemixClick,
                testTag = "shorts_remix_button_${shortVideo.id}"
            )
            Text(
                text = "Remix",
                style = MaterialTheme.typography.labelSmall.copy(shadow = OverlayTextShadow),
                color = Color.White,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }

        // Play / Pause control
        ShortsRailCircleButton(
            icon = if (isPlaying && !isPausedByUser) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isPlaying && !isPausedByUser) "Pause" else "Play",
            onClick = onTogglePlayPause,
            testTag = "shorts_play_pause_button_${shortVideo.id}"
        )

        // Mute / Unmute control
        ShortsRailCircleButton(
            icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = if (isMuted) "Unmute" else "Mute",
            onClick = onToggleMute,
            testTag = "shorts_mute_button_${shortVideo.id}"
        )

        // Overflow menu for Report & Block (decluttered rail)
        Box {
            ShortsRailCircleButton(
                icon = Icons.Default.MoreHoriz,
                contentDescription = "More options",
                onClick = { showMoreMenu = true },
                testTag = "shorts_more_button_${shortVideo.id}"
            )
            DropdownMenu(
                expanded = showMoreMenu,
                onDismissRequest = { showMoreMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text(strings.report) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        showMoreMenu = false
                        onReportClick()
                    },
                    modifier = Modifier.testTag("shorts_report_button_${shortVideo.id}")
                )
                if (shortVideo.creatorId != currentUserId) {
                    DropdownMenuItem(
                        text = { Text(strings.blockUser) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Block,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            showMoreMenu = false
                            onBlockCreatorClick()
                        },
                        modifier = Modifier.testTag("shorts_block_button_${shortVideo.id}")
                    )
                }
            }
        }

        // Spinning vinyl original audio disc
        SpinningAudioDisc(
            avatarUri = shortVideo.creatorAvatarUri,
            creatorName = shortVideo.creatorName,
            isSpinning = isPlaying && !isPausedByUser,
            testTag = "shorts_audio_disc_${shortVideo.id}"
        )
    }
}

@Composable
private fun ShortsRailIconWithCount(
    icon: ImageVector,
    contentDescription: String,
    count: Long,
    onClick: () -> Unit,
    buttonTestTag: String,
    countTestTag: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ShortsRailCircleButton(
            icon = icon,
            contentDescription = contentDescription,
            onClick = onClick,
            testTag = buttonTestTag
        )
        AnimatedRailCount(
            count = count,
            testTag = countTestTag
        )
    }
}

@Composable
private fun ShortsRailCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClickLabel = contentDescription, onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.44f))
                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun AnimatedRailCount(
    count: Long,
    testTag: String
) {
    AnimatedContent(
        targetState = formatCompactCount(count),
        transitionSpec = {
            (fadeIn(tween(150)) + scaleIn(initialScale = 0.85f, animationSpec = tween(150))) togetherWith
                (fadeOut(tween(110)) + scaleOut(targetScale = 0.85f, animationSpec = tween(110)))
        },
        label = "shorts_rail_count"
    ) { formatted ->
        Text(
            text = formatted,
            style = MaterialTheme.typography.labelSmall.copy(shadow = OverlayTextShadow),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SpinningAudioDisc(
    avatarUri: String,
    creatorName: String,
    isSpinning: Boolean,
    testTag: String
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shorts_audio_disc_spin")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shorts_audio_disc_angle"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(42.dp)
            .graphicsLayer {
                rotationZ = if (isSpinning) angle else 0f
            }
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF34343B), Color(0xFF141418), Color.Black)
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            .testTag(testTag)
    ) {
        CreatorAvatar(
            uri = avatarUri,
            contentDescription = creatorName,
            size = 24.dp
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShortsBottomMetadataOverlay(
    shortVideo: VideoItem,
    currentUserId: String,
    isSubscribed: Boolean,
    isDescriptionExpanded: Boolean,
    currentLanguage: AppLanguage,
    onToggleDescription: () -> Unit,
    onCreatorClick: () -> Unit,
    onSubscribeClick: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Column(modifier = modifier) {
        // Creator badge + Verified check + Follow button
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.56f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
            modifier = Modifier.testTag("shorts_profile_badge_${shortVideo.id}")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onCreatorClick)
                        .padding(end = 4.dp)
                        .testTag("shorts_creator_profile_${shortVideo.id}")
                ) {
                    CreatorAvatar(
                        uri = shortVideo.creatorAvatarUri,
                        contentDescription = shortVideo.creatorName,
                        size = 32.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "@${shortVideo.creatorName}",
                        style = MaterialTheme.typography.titleSmall.copy(shadow = OverlayTextShadow),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                }

                if (shortVideo.creatorId != currentUserId) {
                    Button(
                        onClick = onSubscribeClick,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSubscribed) {
                                Color.White.copy(alpha = 0.24f)
                            } else {
                                Color.White
                            },
                            contentColor = if (isSubscribed) Color.White else Color.Black
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 36.dp)
                            .testTag("shorts_subscribe_button_${shortVideo.id}")
                    ) {
                        Text(
                            text = if (isSubscribed) strings.following else strings.follow,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = shortVideo.title,
            style = MaterialTheme.typography.titleMedium.copy(shadow = OverlayTextShadow),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("shorts_title_${shortVideo.id}")
        )

        if (shortVideo.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = shortVideo.description,
                style = MaterialTheme.typography.bodySmall.copy(shadow = OverlayTextShadow),
                color = Color.White.copy(alpha = 0.90f),
                maxLines = if (isDescriptionExpanded) 6 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clickable(onClick = onToggleDescription)
                    .testTag("shorts_description_${shortVideo.id}")
            )
        }

        if (shortVideo.tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                shortVideo.tags.take(3).forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "#${tag.removePrefix("#")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        // Original audio ticker row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.testTag("shorts_audio_ticker_${shortVideo.id}")
        ) {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "${strings.originalSoundLabel} · @${shortVideo.creatorName}",
                style = MaterialTheme.typography.labelMedium.copy(shadow = OverlayTextShadow),
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.44f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier.testTag("shorts_views_${shortVideo.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${formatCompactCount(shortVideo.viewCount)} ${strings.viewsLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.44f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Text(
                    text = "${categoryLabel(shortVideo.category, currentLanguage)} · ${formatDuration(shortVideo.durationSeconds)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Surface(
                onClick = onOpenFullPlayer,
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.52f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("shorts_full_player_button_${shortVideo.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = strings.fullscreen,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = strings.fullscreen,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }
    }
}
