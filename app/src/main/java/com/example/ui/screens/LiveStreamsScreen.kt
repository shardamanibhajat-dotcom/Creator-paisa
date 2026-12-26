package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.VideoCategory
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.localization.categoryLabel
import com.example.ui.components.LivePulsingBadge
import com.example.ui.components.LiveStreamCard
import com.example.ui.viewmodel.LiveStreamFeedFilter
import com.example.ui.viewmodel.LiveStreamHubUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveStreamsScreen(
    uiState: LiveStreamHubUiState,
    currentLanguage: AppLanguage,
    canGoLive: Boolean,
    onBack: () -> Unit,
    onFilterChange: (LiveStreamFeedFilter) -> Unit,
    onCategoryChange: (VideoCategory) -> Unit,
    onStreamClick: (String) -> Unit,
    onHostClick: (String) -> Unit,
    onOpenGoLive: () -> Unit
) {
    val strings = LocalAppStrings.current

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strings.liveStreamsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (uiState.activeCount > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            LivePulsingBadge(isLive = true, compact = true)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("live_hub_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = onOpenGoLive,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("go_live_cta_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RadioButtonChecked,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.goLiveAction)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
                    .testTag("live_streams_list")
            ) {
                item(key = "filter_row") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = uiState.filter == LiveStreamFeedFilter.ALL,
                            onClick = { onFilterChange(LiveStreamFeedFilter.ALL) },
                            label = { Text(strings.filterAll) },
                            modifier = Modifier.testTag("live_filter_all")
                        )
                        FilterChip(
                            selected = uiState.filter == LiveStreamFeedFilter.LIVE_NOW,
                            onClick = { onFilterChange(LiveStreamFeedFilter.LIVE_NOW) },
                            label = { Text(strings.liveNowLabel) },
                            modifier = Modifier.testTag("live_filter_live_now")
                        )
                        FilterChip(
                            selected = uiState.filter == LiveStreamFeedFilter.REPLAYS,
                            onClick = { onFilterChange(LiveStreamFeedFilter.REPLAYS) },
                            label = { Text(strings.liveReplaysLabel) },
                            modifier = Modifier.testTag("live_filter_replays")
                        )
                    }
                }

                item(key = "category_row") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(VideoCategory.entries, key = { it.name }) { category ->
                            FilterChip(
                                selected = uiState.selectedCategory == category,
                                onClick = { onCategoryChange(category) },
                                label = { Text(categoryLabel(category, currentLanguage)) },
                                modifier = Modifier.testTag("live_category_${category.name}")
                            )
                        }
                    }
                }

                if (uiState.isLoading) {
                    item(key = "loading") {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp)
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (uiState.liveNow.isEmpty() && uiState.replays.isEmpty()) {
                    item(key = "empty_live") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp)
                                .testTag("live_streams_empty_state")
                        ) {
                            Icon(
                                imageVector = Icons.Default.LiveTv,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = strings.noLiveStreamsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = strings.noLiveStreamsSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (canGoLive) {
                                Button(onClick = onOpenGoLive) {
                                    Text(strings.goLiveAction)
                                }
                            }
                        }
                    }
                } else {
                    if (uiState.liveNow.isNotEmpty()) {
                        item(key = "live_now_header") {
                            Text(
                                text = strings.liveNowLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        items(uiState.liveNow, key = { it.id }) { stream ->
                            LiveStreamCard(
                                stream = stream,
                                currentLanguage = currentLanguage,
                                onClick = { onStreamClick(stream.id) },
                                onHostClick = { onHostClick(stream.hostId) }
                            )
                        }
                    }

                    if (uiState.replays.isNotEmpty()) {
                        item(key = "replays_header") {
                            Text(
                                text = strings.liveReplaysLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        items(uiState.replays, key = { it.id }) { stream ->
                            LiveStreamCard(
                                stream = stream,
                                currentLanguage = currentLanguage,
                                onClick = { onStreamClick(stream.id) },
                                onHostClick = { onHostClick(stream.hostId) }
                            )
                        }
                    }
                }
            }
        }
    }
}
