package com.example.ui.screens.creation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.model.UploadProgressState
import com.example.data.model.UserProfile
import com.example.data.model.VideoCategory
import com.example.data.model.VideoFormat
import com.example.data.model.formatDuration
import com.example.data.model.parseTagsInput
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.MediaImage

@Composable
fun AddDetailsScreen(
    currentUser: UserProfile,
    draft: CreationDraft,
    progressState: UploadProgressState,
    onUpdateDraft: (CreationDraft) -> Unit,
    onBack: () -> Unit,
    onStepClick: (CreationStep) -> Unit = {},
    onOpenThumbnail: (() -> Unit)? = null,
    onSaveDraft: (CreationDraft) -> Unit,
    onPublish: (CreationDraft) -> Unit
) {
    var activeDialog by remember { mutableStateOf<DetailDialogType?>(null) }
    var audienceExpanded by remember { mutableStateOf(false) }

    val thumbPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateDraft(draft.copy(thumbnailUri = uri.toString()))
        }
    }

    val isUploading = progressState is UploadProgressState.Uploading
    val uploadButtonText = "Review & Publish"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("add_details_screen")
    ) {
        // Top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("add_details_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column {
                Text(
                    text = "Add details",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Step 4 of 5 · Title & settings",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        CreationStageStepper(
            currentStep = CreationStep.DETAILS,
            darkSurface = false,
            onStepClick = onStepClick
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // Thumbnail preview + Caption / Title input
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(if (draft.format == VideoFormat.SHORT) 94.dp else 132.dp)
                        .height(if (draft.format == VideoFormat.SHORT) 132.dp else 82.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            if (onOpenThumbnail != null) {
                                onOpenThumbnail()
                            } else {
                                thumbPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        }
                        .testTag("add_details_thumbnail_box")
                ) {
                    MediaImage(
                        uri = draft.thumbnailUri,
                        contentDescription = "Thumbnail preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit thumbnail",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(5.dp)
                                .size(14.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color.Black.copy(alpha = 0.78f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = formatDuration(draft.durationSeconds.coerceAtLeast(1L)),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = draft.title,
                    onValueChange = { onUpdateDraft(draft.copy(title = it.take(100))) },
                    placeholder = {
                        Text(
                            if (draft.format == VideoFormat.SHORT) "Caption your Short" else "Video title"
                        )
                    },
                    minLines = 3,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_details_title_input")
                )
            }

            // Channel row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                CreatorAvatar(
                    uri = currentUser.avatarUri,
                    contentDescription = currentUser.displayName,
                    size = 42.dp
                )
                Column {
                    Text(
                        text = currentUser.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "@${currentUser.username}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Format / Category / Tags controls (supports both Short vertical and Long horizontal)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                listOf(
                    VideoFormat.SHORT to "Short (9:16)",
                    VideoFormat.LONG to "Long Video (16:9)"
                ).forEach { (fmt, label) ->
                    val selected = draft.format == fmt
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateDraft(draft.copy(format = fmt)) },
                        label = { Text(label) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                            selectedLabelColor = MaterialTheme.colorScheme.background
                        ),
                        modifier = Modifier.testTag("add_details_format_${fmt.name}")
                    )
                }
            }

            if (draft.format == VideoFormat.LONG) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    val categories = listOf(
                        VideoCategory.TECH,
                        VideoCategory.FOOD,
                        VideoCategory.TRAVEL,
                        VideoCategory.EDUCATION,
                        VideoCategory.ENTERTAINMENT,
                        VideoCategory.MUSIC
                    )
                    items(categories) { category ->
                        FilterChip(
                            selected = draft.category == category,
                            onClick = { onUpdateDraft(draft.copy(category = category)) },
                            label = { Text(category.displayEn) },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("add_details_category_${category.name}")
                        )
                    }
                }
                OutlinedTextField(
                    value = draft.tagsInput,
                    onValueChange = { onUpdateDraft(draft.copy(tagsInput = it)) },
                    label = { Text("Tags (comma-separated)") },
                    placeholder = { Text("tech, tutorial, vlog") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("add_details_tags_input")
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // Settings list with chevrons
            DetailSettingRow(
                icon = Icons.Default.Public,
                title = "Visibility",
                subtitle = draft.visibility.label,
                onClick = { activeDialog = DetailDialogType.VISIBILITY },
                tag = "detail_row_visibility"
            )

            // Select audience with inline COPPA notice + Show less toggle
            Column(modifier = Modifier.fillMaxWidth()) {
                DetailSettingRow(
                    icon = Icons.Default.ChildCare,
                    title = "Select audience",
                    subtitle = draft.audience.label,
                    onClick = { activeDialog = DetailDialogType.AUDIENCE },
                    tag = "detail_row_audience"
                )
                AnimatedVisibility(visible = audienceExpanded) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "COPPA notice: Regardless of your location, you're legally required to comply with the Children's Online Privacy Protection Act (COPPA) and tell us whether your videos are made for kids.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                TextButton(
                    onClick = { audienceExpanded = !audienceExpanded },
                    modifier = Modifier
                        .padding(start = 52.dp)
                        .testTag("detail_audience_show_toggle")
                ) {
                    Text(if (audienceExpanded) "Show less" else "Show more")
                }
            }

            DetailSettingRow(
                icon = Icons.Default.Description,
                title = "Add description",
                subtitle = draft.description.ifBlank { "Tell viewers about your video" },
                onClick = { activeDialog = DetailDialogType.DESCRIPTION },
                tag = "detail_row_description"
            )
            DetailSettingRow(
                icon = Icons.Default.LocationOn,
                title = "Location",
                subtitle = draft.location.ifBlank { "Add a location" },
                onClick = { activeDialog = DetailDialogType.LOCATION },
                tag = "detail_row_location"
            )
            DetailSettingRow(
                icon = Icons.Default.Link,
                title = "Related video",
                subtitle = draft.relatedVideoTitle.ifBlank { "Link another video" },
                onClick = { activeDialog = DetailDialogType.RELATED },
                tag = "detail_row_related"
            )
            DetailSettingRow(
                icon = Icons.Default.PlaylistAdd,
                title = "Add to playlists",
                subtitle = if (draft.selectedPlaylists.isEmpty()) "None selected" else draft.selectedPlaylists.joinToString(", "),
                trailingIcon = Icons.Default.Add,
                onClick = { activeDialog = DetailDialogType.PLAYLISTS },
                tag = "detail_row_playlists"
            )
            DetailSettingRow(
                icon = Icons.Default.Paid,
                title = "Paid promotion and brands",
                subtitle = if (draft.paidPromotion) "Includes paid promotion" else "No paid promotion",
                onClick = { activeDialog = DetailDialogType.PROMOTION },
                tag = "detail_row_promotion"
            )
            DetailSettingRow(
                icon = Icons.Default.Groups,
                title = "Community",
                subtitle = buildString {
                    append(if (draft.allowComments) "Comments On" else "Comments Off")
                    append(" · ")
                    append(if (draft.allowRemixing) "Remix On" else "Remix Off")
                    if (draft.allowCollaborations) append(" · Collabs On")
                },
                onClick = { activeDialog = DetailDialogType.COMMUNITY },
                tag = "detail_row_community"
            )
            DetailSettingRow(
                icon = Icons.Default.AutoAwesome,
                title = "Attributes",
                subtitle = buildString {
                    append(if (draft.aiUseDisclosed) "AI altered content" else "No AI disclosure")
                    val tags = parseTagsInput(draft.tagsInput)
                    if (tags.isNotEmpty()) append(" · ${tags.size} tags")
                },
                onClick = { activeDialog = DetailDialogType.ATTRIBUTES },
                tag = "detail_row_attributes"
            )

            if (progressState is UploadProgressState.Failure) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = progressState.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Sticky bottom bar: Save draft & Upload Short / Upload & Publish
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
                    onClick = { onSaveDraft(draft) },
                    enabled = !isUploading,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_details_save_draft_button")
                ) {
                    Text("Save draft", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { onPublish(draft) },
                    enabled = !isUploading,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF0000)),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("add_details_upload_button")
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Uploading...", color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Text(uploadButtonText, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    when (activeDialog) {
        DetailDialogType.VISIBILITY -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                title = { Text("Visibility") },
                text = {
                    Column {
                        VideoVisibility.entries.forEach { vis ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        onUpdateDraft(draft.copy(visibility = vis))
                                        activeDialog = null
                                    }
                                    .padding(vertical = 6.dp)
                            ) {
                                RadioButton(selected = draft.visibility == vis, onClick = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(vis.label, fontWeight = FontWeight.SemiBold)
                                    Text(vis.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeDialog = null }) { Text("Done") } }
            )
        }
        DetailDialogType.AUDIENCE -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                title = { Text("Select audience") },
                text = {
                    Column {
                        AudienceOption.entries.forEach { opt ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        onUpdateDraft(draft.copy(audience = opt))
                                        activeDialog = null
                                    }
                                    .padding(vertical = 6.dp)
                            ) {
                                RadioButton(selected = draft.audience == opt, onClick = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(opt.label, fontWeight = FontWeight.SemiBold)
                                    Text(opt.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeDialog = null }) { Text("Done") } }
            )
        }
        DetailDialogType.DESCRIPTION -> {
            var desc by remember { mutableStateOf(draft.description) }
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                title = { Text("Add description") },
                text = {
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it.take(500) },
                        minLines = 3,
                        placeholder = { Text("Describe your video...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        onUpdateDraft(draft.copy(description = desc.trim()))
                        activeDialog = null
                    }) { Text("Save") }
                },
                dismissButton = { TextButton(onClick = { activeDialog = null }) { Text("Cancel") } }
            )
        }
        DetailDialogType.LOCATION -> {
            var loc by remember { mutableStateOf(draft.location) }
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                title = { Text("Location") },
                text = {
                    OutlinedTextField(
                        value = loc,
                        onValueChange = { loc = it.take(80) },
                        singleLine = true,
                        placeholder = { Text("City or place") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        onUpdateDraft(draft.copy(location = loc.trim()))
                        activeDialog = null
                    }) { Text("Save") }
                },
                dismissButton = { TextButton(onClick = { activeDialog = null }) { Text("Cancel") } }
            )
        }
        DetailDialogType.RELATED -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                title = { Text("Related video") },
                text = {
                    Column {
                        CreationCatalog.relatedVideos.forEach { vid ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        onUpdateDraft(draft.copy(relatedVideoTitle = vid))
                                        activeDialog = null
                                    }
                                    .padding(vertical = 8.dp)
                            ) {
                                RadioButton(selected = draft.relatedVideoTitle == vid, onClick = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(vid, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeDialog = null }) { Text("Done") } }
            )
        }
        DetailDialogType.PLAYLISTS -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                title = { Text("Add to playlists") },
                text = {
                    Column {
                        CreationCatalog.defaultPlaylists.forEach { pl ->
                            val checked = draft.selectedPlaylists.contains(pl)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        val next = if (checked) draft.selectedPlaylists - pl else draft.selectedPlaylists + pl
                                        onUpdateDraft(draft.copy(selectedPlaylists = next))
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Checkbox(checked = checked, onCheckedChange = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(pl)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeDialog = null }) { Text("Done") } }
            )
        }
        DetailDialogType.PROMOTION -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                title = { Text("Paid promotion and brands") },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Contains paid promotion", modifier = Modifier.weight(1f))
                        Switch(
                            checked = draft.paidPromotion,
                            onCheckedChange = { onUpdateDraft(draft.copy(paidPromotion = it)) }
                        )
                    }
                },
                confirmButton = { TextButton(onClick = { activeDialog = null }) { Text("Done") } }
            )
        }
        DetailDialogType.COMMUNITY -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                title = { Text("Community") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToggleRow("Allow collaborations", draft.allowCollaborations) {
                            onUpdateDraft(draft.copy(allowCollaborations = it))
                        }
                        ToggleRow("Allow comments", draft.allowComments) {
                            onUpdateDraft(draft.copy(allowComments = it))
                        }
                        ToggleRow("Allow remixing", draft.allowRemixing) {
                            onUpdateDraft(draft.copy(allowRemixing = it))
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeDialog = null }) { Text("Done") } }
            )
        }
        DetailDialogType.ATTRIBUTES -> {
            var tags by remember { mutableStateOf(draft.tagsInput) }
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                title = { Text("Attributes") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ToggleRow("AI altered or synthetic content", draft.aiUseDisclosed) {
                            onUpdateDraft(draft.copy(aiUseDisclosed = it))
                        }
                        OutlinedTextField(
                            value = tags,
                            onValueChange = { tags = it },
                            label = { Text("Tags (comma-separated)") },
                            placeholder = { Text("shorts, travel, guide") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        onUpdateDraft(draft.copy(tagsInput = tags))
                        activeDialog = null
                    }) { Text("Save") }
                }
            )
        }
        null -> Unit
    }
}

private enum class DetailDialogType {
    VISIBILITY, AUDIENCE, DESCRIPTION, LOCATION, RELATED, PLAYLISTS, PROMOTION, COMMUNITY, ATTRIBUTES
}

@Composable
private fun DetailSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingIcon: ImageVector = Icons.Default.ChevronRight,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = trailingIcon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
