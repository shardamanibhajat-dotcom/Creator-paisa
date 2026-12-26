package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.AdMobMonetizationState
import com.example.data.model.formatCompactCount
import com.example.ui.analytics.AnalyticsRange
import com.example.ui.analytics.CreatorAnalyticsBuilder
import com.example.ui.analytics.formatInr
import com.example.ui.components.EarningsAreaChartCard
import com.example.ui.components.MediaImage
import com.example.ui.components.SubscribersLineChartCard
import com.example.ui.components.ViewsBarChartCard
import com.example.ui.viewmodel.CreatorStudioUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorDashboardScreen(
    uiState: CreatorStudioUiState,
    adMobState: AdMobMonetizationState = AdMobMonetizationState(),
    onBack: () -> Unit,
    onOpenUpload: () -> Unit,
    onOpenVideo: (String) -> Unit
) {
    var selectedRange by remember { mutableStateOf(AnalyticsRange.DAYS_30) }

    val snapshot = remember(
        uiState.videos,
        uiState.subscriberCount,
        uiState.totalLikes,
        uiState.totalComments,
        adMobState.videoAdsServed,
        adMobState.shortsAdsServed,
        adMobState.rewardedBoostsEarned,
        selectedRange
    ) {
        CreatorAnalyticsBuilder.build(
            videos = uiState.videos,
            subscriberCount = uiState.subscriberCount,
            totalLikes = uiState.totalLikes,
            totalComments = uiState.totalComments,
            adMobState = adMobState,
            range = selectedRange
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Creator Dashboard",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Earnings, views & subscriber analytics",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("dashboard_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!uiState.isAuthorized) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Sign in to view your Creator Dashboard analytics.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            return@Scaffold
        }

        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("creator_dashboard_screen")
            ) {
                item(key = "dashboard_hero_banner") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp)
                            .testTag("dashboard_hero_banner")
                    ) {
                        MediaImage(
                            uri = "drawable://img_banner_upload_hub",
                            contentDescription = "Creator analytics studio banner",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                item(key = "dashboard_range_selector") {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Channel Overview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AnalyticsRange.entries.forEach { range ->
                                FilterChip(
                                    selected = selectedRange == range,
                                    onClick = { selectedRange = range },
                                    label = { Text(range.label) },
                                    modifier = Modifier.testTag("dashboard_range_${range.label.lowercase()}")
                                )
                            }
                        }
                    }
                }

                item(key = "dashboard_kpi_row_1") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DashboardMetricCard(
                            icon = Icons.Default.AccountBalanceWallet,
                            iconTint = MaterialTheme.colorScheme.tertiary,
                            label = "Est. Earnings",
                            value = formatInr(snapshot.totalEarningsInr),
                            subtext = "RPM ${formatInr(snapshot.effectiveRpmInr)}",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_kpi_earnings")
                        )
                        DashboardMetricCard(
                            icon = Icons.Default.Visibility,
                            iconTint = MaterialTheme.colorScheme.primary,
                            label = "Total Views",
                            value = formatCompactCount(snapshot.totalViews),
                            subtext = "${formatCompactCount(snapshot.longViews)} L · ${formatCompactCount(snapshot.shortViews)} S",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_kpi_views")
                        )
                    }
                }

                item(key = "dashboard_kpi_row_2") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DashboardMetricCard(
                            icon = Icons.Default.People,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            label = "Subscribers",
                            value = formatCompactCount(snapshot.subscriberCount),
                            subtext = "+${formatCompactCount(snapshot.estimatedNetSubscriberGain)} in ${selectedRange.label}",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_kpi_subscribers")
                        )
                        DashboardMetricCard(
                            icon = Icons.Default.TrendingUp,
                            iconTint = MaterialTheme.colorScheme.primary,
                            label = "Engagement",
                            value = String.format(java.util.Locale.ENGLISH, "%.1f%%", snapshot.engagementRatePercent),
                            subtext = "${formatCompactCount(uiState.totalLikes)} likes · ${formatCompactCount(uiState.totalComments)} comments",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_kpi_engagement")
                        )
                    }
                }

                item(key = "dashboard_estimate_note") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Earnings and historical chart trends are estimated from live views, subscribers, and ad impressions. Tap any chart point to inspect details.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item(key = "dashboard_earnings_chart") {
                    EarningsAreaChartCard(
                        data = snapshot.earningsSeries,
                        totalEarningsInr = snapshot.totalEarningsInr,
                        effectiveRpmInr = snapshot.effectiveRpmInr
                    )
                }

                item(key = "dashboard_revenue_breakdown") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_revenue_breakdown")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Estimated Revenue Breakdown",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            RevenueSourceRow(
                                label = "Long-Form Videos (₹48 RPM)",
                                amount = formatInr(snapshot.longVideoEarningsInr),
                                fraction = if (snapshot.totalEarningsInr > 0f) snapshot.longVideoEarningsInr / snapshot.totalEarningsInr else 0f,
                                barColor = MaterialTheme.colorScheme.primary
                            )
                            RevenueSourceRow(
                                label = "Shorts Feed (₹9.50 RPM)",
                                amount = formatInr(snapshot.shortsEarningsInr),
                                fraction = if (snapshot.totalEarningsInr > 0f) snapshot.shortsEarningsInr / snapshot.totalEarningsInr else 0f,
                                barColor = MaterialTheme.colorScheme.secondary
                            )
                            RevenueSourceRow(
                                label = "AdMob Bonus (${adMobState.videoAdsServed + adMobState.shortsAdsServed + adMobState.rewardedBoostsEarned} events)",
                                amount = formatInr(snapshot.adBoostEarningsInr),
                                fraction = if (snapshot.totalEarningsInr > 0f) snapshot.adBoostEarningsInr / snapshot.totalEarningsInr else 0f,
                                barColor = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }

                item(key = "dashboard_views_chart") {
                    ViewsBarChartCard(
                        data = snapshot.viewsSeries,
                        totalViews = snapshot.totalViews,
                        longViews = snapshot.longViews,
                        shortViews = snapshot.shortViews
                    )
                }

                item(key = "dashboard_subscribers_chart") {
                    SubscribersLineChartCard(
                        data = snapshot.subscriberSeries,
                        subscriberCount = snapshot.subscriberCount,
                        netGain = snapshot.estimatedNetSubscriberGain
                    )
                }

                if (snapshot.topVideos.isNotEmpty()) {
                    item(key = "dashboard_top_videos_header") {
                        Text(
                            text = "Top Performing Videos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(
                        items = snapshot.topVideos,
                        key = { "top_${it.video.id}" }
                    ) { entry ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenVideo(entry.video.id) }
                                .testTag("dashboard_top_video_${entry.video.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    MediaImage(
                                        uri = entry.video.thumbnailUri,
                                        contentDescription = entry.video.title,
                                        modifier = Modifier
                                            .width(88.dp)
                                            .height(52.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.video.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${entry.video.format.name} · ${formatCompactCount(entry.video.viewCount)} views · ${String.format(java.util.Locale.ENGLISH, "%.0f%%", entry.shareOfViewsPercent)} share",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = formatInr(entry.estimatedEarningsInr),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (entry.shareOfViewsPercent / 100f).coerceIn(0.03f, 1f) },
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                } else {
                    item(key = "dashboard_empty_videos") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = "Upload your first video to unlock detailed analytics breakdowns.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = onOpenUpload,
                                    modifier = Modifier.testTag("dashboard_upload_cta_button")
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Upload Video")
                                }
                            }
                        }
                    }
                }

                item(key = "dashboard_bottom_spacer") {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun DashboardMetricCard(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    subtext: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .background(iconTint.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = subtext,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RevenueSourceRow(
    label: String,
    amount: String,
    fraction: Float,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            Text(
                text = amount,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}
