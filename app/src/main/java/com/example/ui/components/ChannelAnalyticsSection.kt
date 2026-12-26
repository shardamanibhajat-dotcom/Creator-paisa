package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.AdMobMonetizationState
import com.example.data.model.VideoFormat
import com.example.data.model.VideoItem
import com.example.data.model.formatCompactCount
import com.example.ui.analytics.AnalyticsRange
import com.example.ui.analytics.CreatorAnalyticsBuilder
import java.util.Locale

@Composable
fun ChannelAnalyticsPreviewCard(
    totalViews: Long,
    totalLikes: Long,
    subscriberCount: Long,
    hideSubscriberCount: Boolean,
    videoCount: Int,
    onOpenAnalyticsTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenAnalyticsTab)
            .testTag("channel_analytics_preview_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Channel Analytics",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Live Firestore metrics · $videoCount uploads",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(
                    onClick = onOpenAnalyticsTab,
                    modifier = Modifier.testTag("channel_analytics_view_all_button")
                ) {
                    Text("View charts", fontWeight = FontWeight.SemiBold)
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PreviewMetricChip(
                    label = "Views",
                    value = formatCompactCount(totalViews),
                    modifier = Modifier.weight(1f)
                )
                PreviewMetricChip(
                    label = "Likes",
                    value = formatCompactCount(totalLikes),
                    modifier = Modifier.weight(1f)
                )
                PreviewMetricChip(
                    label = "Subs",
                    value = if (hideSubscriberCount) "Hidden" else formatCompactCount(subscriberCount),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PreviewMetricChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ChannelAnalyticsDashboardContent(
    videos: List<VideoItem>,
    subscriberCount: Long,
    hideSubscriberCount: Boolean,
    isOwnChannel: Boolean,
    onVideoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedRange by remember { mutableStateOf(AnalyticsRange.DAYS_30) }
    val totalLikes = remember(videos) { videos.sumOf { it.likeCount } }
    val totalComments = remember(videos) { videos.sumOf { it.commentCount } }

    val snapshot = remember(videos, subscriberCount, totalLikes, totalComments, selectedRange) {
        CreatorAnalyticsBuilder.build(
            videos = videos,
            subscriberCount = subscriberCount,
            totalLikes = totalLikes,
            totalComments = totalComments,
            adMobState = AdMobMonetizationState(),
            range = selectedRange
        )
    }

    val showSubscribers = isOwnChannel || !hideSubscriberCount

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("channel_analytics_dashboard")
    ) {
        // Header + Range switcher
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Creator Analytics Dashboard",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Views, likes, and subscriber growth trends",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            AnalyticsRange.entries.forEach { range ->
                val selected = selectedRange == range
                FilterChip(
                    selected = selected,
                    onClick = { selectedRange = range },
                    label = {
                        Text(
                            text = range.label,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                        selectedLabelColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier.testTag("channel_analytics_range_${range.name}")
                )
            }
        }

        // 2x2 KPI Summary Grid
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            DashboardKpiCard(
                icon = Icons.Default.Visibility,
                iconTint = MaterialTheme.colorScheme.primary,
                label = "Video Views",
                value = formatCompactCount(snapshot.totalViews),
                caption = "${formatCompactCount(snapshot.longViews)} long · ${formatCompactCount(snapshot.shortViews)} shorts",
                modifier = Modifier
                    .weight(1f)
                    .testTag("channel_kpi_views")
            )
            DashboardKpiCard(
                icon = Icons.Default.Favorite,
                iconTint = Color(0xFFE11D48),
                label = "Total Likes",
                value = formatCompactCount(snapshot.totalLikes),
                caption = "${formatCompactCount(snapshot.totalComments)} comments",
                modifier = Modifier
                    .weight(1f)
                    .testTag("channel_kpi_likes")
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            DashboardKpiCard(
                icon = Icons.Default.Groups,
                iconTint = MaterialTheme.colorScheme.secondary,
                label = "Subscribers",
                value = if (showSubscribers) formatCompactCount(snapshot.subscriberCount) else "Hidden",
                caption = if (showSubscribers) {
                    "+${formatCompactCount(snapshot.estimatedNetSubscriberGain)} in ${selectedRange.label}"
                } else {
                    "Hidden by creator"
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("channel_kpi_subscribers")
            )
            DashboardKpiCard(
                icon = Icons.Default.TrendingUp,
                iconTint = MaterialTheme.colorScheme.tertiary,
                label = "Engagement",
                value = String.format(Locale.ENGLISH, "%.1f%%", snapshot.engagementRatePercent),
                caption = "(Likes + comments) / views",
                modifier = Modifier
                    .weight(1f)
                    .testTag("channel_kpi_engagement")
            )
        }

        // Visual Charts
        ViewsBarChartCard(
            data = snapshot.viewsSeries,
            totalViews = snapshot.totalViews,
            longViews = snapshot.longViews,
            shortViews = snapshot.shortViews
        )

        LikesAreaChartCard(
            data = snapshot.likesSeries,
            totalLikes = snapshot.totalLikes,
            totalComments = snapshot.totalComments
        )

        if (showSubscribers) {
            SubscribersLineChartCard(
                data = snapshot.subscriberSeries,
                subscriberCount = snapshot.subscriberCount,
                netGain = snapshot.estimatedNetSubscriberGain
            )
        }

        // Top Performing Videos Breakdown
        if (snapshot.topVideos.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("channel_analytics_top_videos")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Top Videos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    snapshot.topVideos.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onVideoClick(item.video.id) }
                                .padding(vertical = 4.dp)
                        ) {
                            MediaImage(
                                uri = item.video.thumbnailUri,
                                contentDescription = item.video.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(68.dp)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.video.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${formatCompactCount(item.video.viewCount)} views · ${formatCompactCount(item.video.likeCount)} likes · ${if (item.video.format == VideoFormat.SHORT) "Short" else "Video"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (item.shareOfViewsPercent / 100f).coerceIn(0f, 1f) },
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Totals reflect live Firestore channel data (views, likes, comments, and subscribers). Period trend curves are distributed proportionally from video upload timestamps.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
private fun DashboardKpiCard(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
