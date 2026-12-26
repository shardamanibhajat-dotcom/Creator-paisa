package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.AdMobMonetizationManager
import com.example.ads.AdMobPlacementType
import com.example.data.model.FeedSortOrder
import com.example.data.model.LiveStreamItem
import com.example.data.model.UserProfile
import com.example.data.model.VideoCategory
import com.example.data.model.VideoComment
import com.example.data.model.VideoFormat
import com.example.data.model.VideoItem
import com.example.data.model.formatCompactCount
import com.example.data.model.formatDuration
import com.example.data.model.formatUploadDate
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.localization.categoryLabel
import com.example.localization.sortLabel
import com.example.ui.components.AdMobInlineFeedCard
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.LiveNowHomeStrip
import com.example.ui.components.MediaImage
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.VideoCommentsBottomSheet
import com.example.ui.components.YouTubeBrandHeader
import com.example.ui.components.shareVideo
import com.example.ui.viewmodel.FeedFilter
import com.example.ui.viewmodel.FeedUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

private enum class HomeTopChip(val label: String) {
    HOME("Home"),
    MUSIC("Music"),
    PODCASTS("Podcasts"),
    SUBS("Subs"),
    POSTS("Posts"),
    MORE("More")
}

@Composable
fun HomeScreen(
    currentUser: UserProfile,
    uiState: FeedUiState,
    currentLanguage: AppLanguage,
    unreadNotificationCount: Int,
    onToggleLanguage: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (FeedFilter) -> Unit,
    onCategoryChange: (VideoCategory) -> Unit,
    onTagChange: (String?) -> Unit = {},
    onClearFilters: () -> Unit = {},
    onSortChange: (FeedSortOrder) -> Unit,
    onVideoClick: (String) -> Unit,
    onCreatorClick: (String) -> Unit,
    onLikeClick: (String) -> Unit,
    onReportVideo: (videoId: String, reason: String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenSetupGuide: () -> Unit,
    onOpenUpload: () -> Unit = {},
    onOpenVideoFeed: () -> Unit = {},
    followedCreatorIds: Set<String> = emptySet(),
    onFollowClick: (String) -> Unit = {},
    showHeader: Boolean = true,
    observeComments: (String) -> Flow<List<VideoComment>> = { flowOf(emptyList()) },
    onPostComment: (videoId: String, text: String, parentCommentId: String?, onSuccess: () -> Unit) -> Unit = { _, _, _, _ -> },
    onShareVideo: (String) -> Unit = {},
    liveStreams: List<LiveStreamItem> = emptyList(),
    onLiveStreamClick: (String) -> Unit = {},
    onOpenLiveStreams: () -> Unit = {},
    onOpenGoLive: () -> Unit = {},
    showSearchBar: Boolean = false,
    onCloseSearchBar: () -> Unit = {},
    onSaveToPlaylistClick: (VideoItem) -> Unit = {},
    adFreeActive: Boolean = false
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var reportTargetVideo by remember { mutableStateOf<VideoItem?>(null) }
    var reportReason by remember { mutableStateOf("") }
    var activeCommentVideoId by remember { mutableStateOf<String?>(null) }
    var showSortMenu by remember { mutableStateOf(false) }
    var selectedTopChip by rememberSaveable { mutableStateOf(HomeTopChip.HOME) }
    var showMoreFilters by rememberSaveable { mutableStateOf(false) }
    val hiddenVideoIds = remember { mutableStateListOf<String>() }

    val listState = rememberLazyListState()
    val inlineAdUnitId = remember(context) {
        AdMobMonetizationManager.resolveAdUnitId(context, AdMobPlacementType.INLINE_FEED)
    }

    var localSearchQuery by rememberSaveable { mutableStateOf(uiState.searchQuery) }
    LaunchedEffect(uiState.searchQuery) {
        if (uiState.searchQuery.isEmpty() && localSearchQuery.isNotEmpty()) {
            localSearchQuery = ""
        }
    }

    val combinedVideos = remember(
        uiState.allMatchingVideos,
        uiState.shorts,
        uiState.longVideos,
        uiState.filter,
        selectedTopChip,
        followedCreatorIds,
        hiddenVideoIds.size,
        localSearchQuery,
        uiState.selectedCategory
    ) {
        val base = when {
            uiState.filter == FeedFilter.SHORTS -> uiState.shorts
            uiState.filter == FeedFilter.LONG -> uiState.longVideos
            uiState.allMatchingVideos.isNotEmpty() -> uiState.allMatchingVideos
            else -> (uiState.shorts + uiState.longVideos).distinctBy { it.id }
        }
        val byCategory = if (uiState.selectedCategory == VideoCategory.ALL) {
            base
        } else {
            base.filter { it.category == uiState.selectedCategory }
        }
        val byChip = when (selectedTopChip) {
            HomeTopChip.MUSIC -> byCategory.filter {
                it.category == VideoCategory.MUSIC || it.tags.any { tag -> tag.contains("music", ignoreCase = true) }
            }
            HomeTopChip.PODCASTS -> byCategory.filter {
                it.category == VideoCategory.PODCASTS ||
                    it.title.contains("podcast", ignoreCase = true) ||
                    it.tags.any { tag -> tag.contains("podcast", ignoreCase = true) }
            }
            HomeTopChip.SUBS -> byCategory.filter { followedCreatorIds.contains(it.creatorId) }
            HomeTopChip.POSTS -> byCategory.filter { it.format == VideoFormat.SHORT }
            else -> byCategory
        }
        val q = localSearchQuery.trim().lowercase()
        val bySearch = if (q.isEmpty()) {
            byChip
        } else {
            byChip.filter { v ->
                v.title.lowercase().contains(q) ||
                    v.creatorName.lowercase().contains(q) ||
                    v.category.displayEn.lowercase().contains(q) ||
                    v.category.displayHi.lowercase().contains(q) ||
                    v.tags.any { tag -> tag.lowercase().contains(q.removePrefix("#")) }
            }
        }
        bySearch.filterNot { hiddenVideoIds.contains(it.id) }
    }

    val gridRows = remember(combinedVideos) {
        combinedVideos.chunked(2)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Horizontal YouTube-style filter bar with "+" quick-create button on the left
        Surface(
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (showHeader) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        YouTubeBrandHeader(iconWidth = 30.dp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NotificationBellButton(
                                unreadCount = unreadNotificationCount,
                                onClick = onOpenNotifications
                            )
                            IconButton(
                                onClick = onOpenStudio,
                                modifier = Modifier.testTag("open_studio_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = strings.searchVideosTitle,
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_top_filter_bar")
                ) {
                    item(key = "quick_create_plus") {
                        Surface(
                            onClick = onOpenUpload,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_quick_create_plus_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Create",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    items(HomeTopChip.entries, key = { it.name }) { chip ->
                        val isSelected = if (chip == HomeTopChip.MORE) showMoreFilters else selectedTopChip == chip
                        Surface(
                            onClick = {
                                if (chip == HomeTopChip.MORE) {
                                    showMoreFilters = !showMoreFilters
                                } else {
                                    selectedTopChip = chip
                                    when (chip) {
                                        HomeTopChip.HOME -> {
                                            onCategoryChange(VideoCategory.ALL)
                                            onFilterChange(FeedFilter.ALL)
                                        }
                                        HomeTopChip.MUSIC -> {
                                            onFilterChange(FeedFilter.ALL)
                                            onCategoryChange(VideoCategory.MUSIC)
                                        }
                                        HomeTopChip.PODCASTS -> {
                                            onFilterChange(FeedFilter.ALL)
                                            onCategoryChange(VideoCategory.ALL)
                                        }
                                        HomeTopChip.SUBS -> {
                                            onFilterChange(FeedFilter.ALL)
                                            onCategoryChange(VideoCategory.ALL)
                                        }
                                        HomeTopChip.POSTS -> {
                                            onCategoryChange(VideoCategory.ALL)
                                            onFilterChange(FeedFilter.SHORTS)
                                        }
                                        HomeTopChip.MORE -> Unit
                                    }
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onBackground
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_chip_${chip.name.lowercase()}")
                        ) {
                            Text(
                                text = chip.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.background
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Expandable extra filters & live search bar (top search icon OR "More" chip)
                AnimatedVisibility(visible = showSearchBar || showMoreFilters || localSearchQuery.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        OutlinedTextField(
                            value = localSearchQuery,
                            onValueChange = { next ->
                                localSearchQuery = next
                                onSearchChange(next)
                            },
                            placeholder = { Text(strings.searchPlaceholder) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (localSearchQuery.isNotEmpty() || showSearchBar) {
                                    IconButton(
                                        onClick = {
                                            if (localSearchQuery.isNotEmpty()) {
                                                localSearchQuery = ""
                                                onSearchChange("")
                                            } else {
                                                onCloseSearchBar()
                                            }
                                        },
                                        modifier = Modifier.testTag("home_search_clear_button")
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_input")
                        )

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = uiState.filter == FeedFilter.ALL,
                                    onClick = { onFilterChange(FeedFilter.ALL) },
                                    label = { Text(strings.filterAll) },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("filter_chip_all")
                                )
                                FilterChip(
                                    selected = uiState.filter == FeedFilter.SHORTS,
                                    onClick = { onFilterChange(FeedFilter.SHORTS) },
                                    label = { Text(strings.filterShorts) },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("filter_chip_shorts")
                                )
                                FilterChip(
                                    selected = uiState.filter == FeedFilter.LONG,
                                    onClick = { onFilterChange(FeedFilter.LONG) },
                                    label = { Text(strings.filterLongVideos) },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("filter_chip_long")
                                )
                            }

                            Box {
                                Surface(
                                    onClick = { showSortMenu = true },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("home_sort_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Sort,
                                            contentDescription = "Sort",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = sortLabel(uiState.sortOrder, strings),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = showSortMenu,
                                    onDismissRequest = { showSortMenu = false }
                                ) {
                                    FeedSortOrder.entries.forEach { order ->
                                        DropdownMenuItem(
                                            text = { Text(sortLabel(order, strings)) },
                                            trailingIcon = {
                                                if (uiState.sortOrder == order) {
                                                    Icon(Icons.Default.Check, contentDescription = null)
                                                }
                                            },
                                            onClick = {
                                                onSortChange(order)
                                                showSortMenu = false
                                            },
                                            modifier = Modifier.testTag("sort_option_${order.name}")
                                        )
                                    }
                                }
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_category_row")
                        ) {
                            items(VideoCategory.entries, key = { it.name }) { category ->
                                FilterChip(
                                    selected = uiState.selectedCategory == category,
                                    onClick = { onCategoryChange(category) },
                                    label = { Text(categoryLabel(category, currentLanguage)) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                        selectedLabelColor = MaterialTheme.colorScheme.background
                                    ),
                                    modifier = Modifier.testTag("category_chip_${category.name}")
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("home_feed_list")
            ) {
                if (liveStreams.isNotEmpty()) {
                    item(key = "live_now_home_strip", contentType = "live_strip") {
                        LiveNowHomeStrip(
                            liveStreams = liveStreams,
                            onStreamClick = onLiveStreamClick,
                            onOpenLiveHub = onOpenLiveStreams,
                            onOpenGoLive = onOpenGoLive
                        )
                    }
                }

                item(key = "grid_section_header", contentType = "section_header") {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when (selectedTopChip) {
                                HomeTopChip.MUSIC -> "Music"
                                HomeTopChip.PODCASTS -> "Podcasts"
                                HomeTopChip.SUBS -> "Subscriptions"
                                HomeTopChip.POSTS -> "Shorts & Posts"
                                else -> "Recommended"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        OutlinedButton(
                            onClick = onOpenVideoFeed,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_video_feed_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.videoFeedTitle, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (gridRows.isEmpty()) {
                    item(key = "empty_or_loading_feed", contentType = "empty") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 56.dp)
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(color = Color(0xFFFF0000))
                                Text(
                                    text = "Loading feed...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.VideoLibrary,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(56.dp)
                                )
                                Text(
                                    text = strings.noVideosFound,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (uiState.searchQuery.isBlank() &&
                                    uiState.selectedCategory == VideoCategory.ALL &&
                                    selectedTopChip == HomeTopChip.HOME
                                ) {
                                    Button(
                                        onClick = onOpenUpload,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFFF0000),
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("home_empty_upload_button")
                                    ) {
                                        Text(strings.uploadNewVideo, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            selectedTopChip = HomeTopChip.HOME
                                            onClearFilters()
                                        },
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.testTag("home_clear_filters_button")
                                    ) {
                                        Text(strings.clearFiltersLabel)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = gridRows,
                        key = { _, row -> row.joinToString("_") { it.id } },
                        contentType = { _, _ -> "grid_row" }
                    ) { rowIndex, rowVideos ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowVideos.forEach { video ->
                                YouTubeGridVideoCard(
                                    video = video,
                                    onVideoClick = { onVideoClick(video.id) },
                                    onCreatorClick = { onCreatorClick(video.creatorId) },
                                    onLikeClick = { onLikeClick(video.id) },
                                    onCommentClick = { activeCommentVideoId = video.id },
                                    onShareClick = {
                                        shareVideo(context, video)
                                        onShareVideo(video.id)
                                    },
                                    onReportClick = {
                                        reportTargetVideo = video
                                        reportReason = ""
                                    },
                                    onNotInterestedClick = { hiddenVideoIds.add(video.id) },
                                    onSaveToPlaylistClick = { onSaveToPlaylistClick(video) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowVideos.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        if (rowIndex == 1) {
                            Spacer(modifier = Modifier.height(6.dp))
                            AdMobInlineFeedCard(
                                adUnitId = inlineAdUnitId,
                                adFreeActive = adFreeActive
                            )
                        }
                    }
                }
            }
        }
    }

    val activeCommentVideo = remember(activeCommentVideoId, uiState.allMatchingVideos, uiState.longVideos, uiState.shorts) {
        val targetId = activeCommentVideoId ?: return@remember null
        uiState.allMatchingVideos.firstOrNull { it.id == targetId }
            ?: uiState.longVideos.firstOrNull { it.id == targetId }
            ?: uiState.shorts.firstOrNull { it.id == targetId }
    }
    activeCommentVideo?.let { commentTarget ->
        VideoCommentsBottomSheet(
            video = commentTarget,
            currentLanguage = currentLanguage,
            observeComments = observeComments,
            onPostComment = onPostComment,
            onCreatorClick = { cid ->
                activeCommentVideoId = null
                onCreatorClick(cid)
            },
            onDismiss = { activeCommentVideoId = null }
        )
    }

    reportTargetVideo?.let { target ->
        AlertDialog(
            onDismissRequest = { reportTargetVideo = null },
            title = { Text(strings.reportDialogTitle) },
            text = {
                Column {
                    Text(
                        text = target.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text("Reason (spam, misleading, inappropriate)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("report_reason_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportVideo(target.id, reportReason)
                        reportTargetVideo = null
                    },
                    modifier = Modifier.testTag("confirm_report_button")
                ) {
                    Text(strings.reportSubmit)
                }
            },
            dismissButton = {
                TextButton(onClick = { reportTargetVideo = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun YouTubeGridVideoCard(
    video: VideoItem,
    onVideoClick: () -> Unit,
    onCreatorClick: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onReportClick: () -> Unit,
    onNotInterestedClick: () -> Unit,
    onSaveToPlaylistClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showOverflowMenu by remember { mutableStateOf(false) }
    val isShort = video.format == VideoFormat.SHORT

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onVideoClick)
            .testTag("home_grid_card_${video.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (isShort) 0.78f else 1.45f)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            MediaImage(
                uri = video.thumbnailUri,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                        )
                    )
            )
            if (isShort) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFFF0000),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "SHORT",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .testTag("home_card_category_${video.id}")
                ) {
                    Text(
                        text = video.category.displayEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = Color.Black.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            ) {
                Text(
                    text = formatDuration(video.durationSeconds),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            CreatorAvatar(
                uri = video.creatorAvatarUri,
                contentDescription = video.creatorName,
                size = 28.dp,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clickable(onClick = onCreatorClick)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${video.creatorName} · ${formatCompactCount(video.viewCount)} views · ${formatUploadDate(video.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                IconButton(
                    onClick = { showOverflowMenu = true },
                    modifier = Modifier.testTag("home_card_overflow_${video.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                DropdownMenu(
                    expanded = showOverflowMenu,
                    onDismissRequest = { showOverflowMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(if (video.isLikedByCurrentUser) "Unlike" else "Like (${formatCompactCount(video.likeCount)})") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (video.isLikedByCurrentUser) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            showOverflowMenu = false
                            onLikeClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Comments (${formatCompactCount(video.commentCount)})") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = null) },
                        onClick = {
                            showOverflowMenu = false
                            onCommentClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Save to playlist") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null) },
                        onClick = {
                            showOverflowMenu = false
                            onSaveToPlaylistClick()
                        },
                        modifier = Modifier.testTag("home_card_save_playlist_${video.id}")
                    )
                    DropdownMenuItem(
                        text = { Text("Share") },
                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                        onClick = {
                            showOverflowMenu = false
                            onShareClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Not interested") },
                        leadingIcon = { Icon(Icons.Default.VisibilityOff, contentDescription = null) },
                        onClick = {
                            showOverflowMenu = false
                            onNotInterestedClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Report") },
                        leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) },
                        onClick = {
                            showOverflowMenu = false
                            onReportClick()
                        }
                    )
                }
            }
        }
    }
}
