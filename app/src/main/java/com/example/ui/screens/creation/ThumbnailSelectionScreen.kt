package com.example.ui.screens.creation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.data.model.VideoFormat
import com.example.data.model.formatDuration
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.MediaImage

/**
 * Stage 3 of 5: Dedicated thumbnail / cover selection screen with video frame picking,
 * zero-permission Photo Picker upload, curated templates, frame styles, and hook badge text.
 */
@Composable
fun ThumbnailSelectionScreen(
    currentUser: UserProfile,
    draft: CreationDraft,
    onUpdateDraft: (CreationDraft) -> Unit,
    onBack: () -> Unit,
    onStepClick: (CreationStep) -> Unit,
    onNextToDetails: (CreationDraft) -> Unit
) {
    var previewAsFeedCard by remember { mutableStateOf(false) }

    val thumbPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateDraft(
                draft.copy(
                    thumbnailUri = uri.toString(),
                    thumbnailFrameIndex = -1
                )
            )
        }
    }

    val totalSeconds = draft.durationSeconds.coerceAtLeast(6L)
    val frameTimestamps = remember(totalSeconds) {
        (0..5).map { idx ->
            val sec = ((totalSeconds * idx) / 5L).coerceAtMost(totalSeconds)
            formatDuration(sec)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("thumbnail_selection_screen")
    ) {
        // Top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("thumbnail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to edit",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Select thumbnail",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Step 3 of 5 · Cover preview",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                onClick = { previewAsFeedCard = !previewAsFeedCard },
                shape = RoundedCornerShape(50),
                color = if (previewAsFeedCard) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .padding(end = 6.dp)
                    .testTag("thumbnail_preview_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "Toggle feed card preview",
                        tint = if (previewAsFeedCard) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (previewAsFeedCard) "Feed" else "Cover",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (previewAsFeedCard) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }

        CreationStageStepper(
            currentStep = CreationStep.THUMBNAIL,
            darkSurface = false,
            onStepClick = onStepClick
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                // Live cover preview card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        val isShort = draft.format == VideoFormat.SHORT
                        ThumbnailStyledPreview(
                            draft = draft,
                            modifier = if (isShort) {
                                Modifier
                                    .width(190.dp)
                                    .aspectRatio(9f / 16f)
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                            }
                        )

                        if (previewAsFeedCard) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CreatorAvatar(
                                    uri = currentUser.avatarUri,
                                    contentDescription = currentUser.displayName,
                                    size = 36.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = draft.title.ifBlank {
                                            if (isShort) "Your Short title appears here" else "Your video title appears here"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${currentUser.displayName} · ${draft.category.displayEn} · Just now",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Upload custom thumbnail via zero-permission Android Photo Picker
                OutlinedButton(
                    onClick = {
                        thumbPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("thumbnail_upload_custom_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Upload custom thumbnail from gallery",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Frame strip from the selected video
                Text(
                    text = "Choose a frame from your clip",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(frameTimestamps) { index, timestamp ->
                        val selected = draft.thumbnailFrameIndex == index && draft.thumbnailUri == draft.mediaUri
                        val frameTint = when (index) {
                            1 -> Color(0x1AFF9800)
                            2 -> Color(0x1A00BCD4)
                            3 -> Color(0x1AE91E63)
                            4 -> Color(0x26000000)
                            5 -> Color(0x1A4CAF50)
                            else -> Color.Transparent
                        }
                        Box(
                            modifier = Modifier
                                .width(78.dp)
                                .height(104.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    onUpdateDraft(
                                        draft.copy(
                                            thumbnailUri = draft.mediaUri,
                                            thumbnailFrameIndex = index
                                        )
                                    )
                                }
                                .testTag("thumbnail_frame_$index")
                        ) {
                            MediaImage(
                                uri = draft.mediaUri,
                                contentDescription = "Video frame at $timestamp",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(frameTint)
                            )
                            if (selected) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(5.dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected frame",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.Black.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 5.dp)
                            ) {
                                Text(
                                    text = timestamp,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Curated studio cover templates
                Text(
                    text = "Or pick a studio cover template",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(CreationCatalog.thumbnailTemplates, key = { it.id }) { tpl ->
                        val selected = draft.thumbnailUri == tpl.uri && draft.thumbnailFrameIndex == -2
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(104.dp)
                                .clickable {
                                    onUpdateDraft(
                                        draft.copy(
                                            thumbnailUri = tpl.uri,
                                            thumbnailFrameIndex = -2
                                        )
                                    )
                                }
                                .testTag("thumbnail_template_${tpl.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                            ) {
                                MediaImage(
                                    uri = tpl.uri,
                                    contentDescription = "${tpl.label} cover template",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                            .padding(2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tpl.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Cover style presets
                Text(
                    text = "Cover style",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CreationCatalog.thumbnailStyles) { style ->
                        val selected = draft.thumbnailStylePreset == style
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateDraft(draft.copy(thumbnailStylePreset = style)) },
                            label = { Text(style) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                selectedLabelColor = MaterialTheme.colorScheme.background
                            ),
                            modifier = Modifier.testTag("thumbnail_style_${style.replace(" ", "_").lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick hook badge label
                Text(
                    text = "Highlight badge (optional)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CreationCatalog.thumbnailBadges) { badge ->
                        val selected = draft.thumbnailBadgeText == badge
                        val label = badge.ifBlank { "None" }
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateDraft(draft.copy(thumbnailBadgeText = badge)) },
                            label = { Text(label) },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("thumbnail_badge_${label.replace(" ", "_").lowercase()}")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = draft.thumbnailBadgeText,
                    onValueChange = { onUpdateDraft(draft.copy(thumbnailBadgeText = it.take(18))) },
                    label = { Text("Custom badge text") },
                    placeholder = { Text("e.g. MUST WATCH, DAY 1") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("thumbnail_badge_input")
                )
            }
        }

        // Sticky bottom CTA
        Surface(
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("thumbnail_bottom_back_button")
                ) {
                    Text("Back", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { onNextToDetails(draft) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("thumbnail_next_button")
                ) {
                    Text(
                        text = "Next: Details",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Shared styled thumbnail preview reused on both Thumbnail Selection (Stage 3) and Publish Review (Stage 5).
 */
@Composable
fun ThumbnailStyledPreview(
    draft: CreationDraft,
    modifier: Modifier = Modifier
) {
    val borderStroke = when (draft.thumbnailStylePreset) {
        "Bold Frame" -> BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
        "Creator Gold" -> BorderStroke(3.dp, MaterialTheme.colorScheme.secondary)
        "Spotlight" -> BorderStroke(2.dp, Color.White)
        else -> null
    }
    val overlayTint = when (draft.thumbnailStylePreset) {
        "Spotlight" -> Brush.radialGradient(
            listOf(Color.Transparent, Color.Black.copy(alpha = 0.52f))
        )
        "Cinema Bar" -> Brush.verticalGradient(
            0f to Color.Black.copy(alpha = 0.7f),
            0.16f to Color.Transparent,
            0.84f to Color.Transparent,
            1f to Color.Black.copy(alpha = 0.75f)
        )
        else -> Brush.verticalGradient(
            0f to Color.Transparent,
            0.7f to Color.Transparent,
            1f to Color.Black.copy(alpha = 0.55f)
        )
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        border = borderStroke,
        shadowElevation = if (draft.thumbnailStylePreset == "Bold Frame" || draft.thumbnailStylePreset == "Creator Gold") 6.dp else 1.dp,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MediaImage(
                uri = draft.thumbnailUri,
                contentDescription = "Selected video thumbnail",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(overlayTint)
            )
            if (draft.thumbnailStylePreset == "Cinema Bar") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .background(Color.Black)
                        .align(Alignment.TopCenter)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .background(Color.Black)
                        .align(Alignment.BottomCenter)
                )
            }
            if (draft.thumbnailBadgeText.isNotBlank()) {
                val badgeBg = when (draft.thumbnailStylePreset) {
                    "Creator Gold" -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.primary
                }
                val badgeFg = when (draft.thumbnailStylePreset) {
                    "Creator Gold" -> Color(0xFF1F1600)
                    else -> Color.White
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeBg,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(
                            top = if (draft.thumbnailStylePreset == "Cinema Bar") 18.dp else 8.dp,
                            start = 8.dp
                        )
                ) {
                    Text(
                        text = draft.thumbnailBadgeText.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeFg,
                        letterSpacing = 0.6.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(5.dp),
                color = Color.Black.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        bottom = if (draft.thumbnailStylePreset == "Cinema Bar") 18.dp else 8.dp,
                        end = 8.dp
                    )
            ) {
                Text(
                    text = formatDuration(draft.durationSeconds.coerceAtLeast(1L)),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
