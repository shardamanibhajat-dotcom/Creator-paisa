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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LibraryAddCheck
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.model.VideoFormat
import com.example.data.model.formatDuration
import com.example.ui.components.MediaImage

@Composable
fun MediaGalleryPickerScreen(
    draft: CreationDraft,
    onClose: () -> Unit,
    onProceedToEditor: (CreationDraft) -> Unit
) {
    val context = LocalContext.current
    var selectedAlbum by remember { mutableStateOf("Recent") }
    var showAlbumMenu by remember { mutableStateOf(false) }
    var multiSelectEnabled by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<String>().apply { addAll(draft.selectedGalleryIds) } }
    val savedDraftItems = remember {
        CreationDraftStore.loadDrafts(context).mapIndexed { index, saved ->
            GalleryMediaItem(
                id = "saved_draft_${saved.id}_$index",
                title = saved.title.ifBlank { "Saved Draft" },
                uri = saved.mediaUri,
                thumbnailUri = saved.thumbnailUri,
                durationSeconds = saved.durationSeconds.coerceAtLeast(1L),
                isVideo = true,
                isDraft = true
            )
        }
    }
    var pickedDeviceMedia by remember { mutableStateOf<List<GalleryMediaItem>>(emptyList()) }

    val devicePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val item = GalleryMediaItem(
                id = "device_${System.currentTimeMillis()}",
                title = "Device Media",
                uri = uri.toString(),
                thumbnailUri = uri.toString(),
                durationSeconds = 15L,
                isVideo = true
            )
            pickedDeviceMedia = listOf(item) + pickedDeviceMedia
            if (!multiSelectEnabled) {
                onProceedToEditor(
                    draft.copy(
                        mediaUri = item.uri,
                        thumbnailUri = item.thumbnailUri,
                        durationSeconds = item.durationSeconds,
                        trimEndSeconds = item.durationSeconds.coerceAtMost(15L).toFloat(),
                        selectedGalleryIds = listOf(item.id)
                    )
                )
            } else {
                selectedIds.add(item.id)
            }
        }
    }

    val allMedia = remember(pickedDeviceMedia, savedDraftItems) {
        pickedDeviceMedia + savedDraftItems + CreationCatalog.sampleGalleryMedia
    }
    val filteredMedia = remember(allMedia, selectedAlbum) {
        when (selectedAlbum) {
            "Videos" -> allMedia.filter { it.isVideo && !it.isDraft }
            "Photos" -> allMedia.filter { !it.isVideo }
            "Drafts" -> allMedia.filter { it.isDraft }
            else -> allMedia
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("gallery_picker_screen")
    ) {
        // Top bar: X close button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("gallery_close_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close gallery",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Select media",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        CreationStageStepper(
            currentStep = CreationStep.CAPTURE,
            darkSurface = false
        )

        // Large "Create video" card button
        Surface(
            onClick = {
                devicePickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                )
            },
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("gallery_create_video_card")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFFF0000).copy(alpha = 0.14f),
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFF0000))
                        ) {
                            Icon(
                                imageVector = Icons.Default.VideoCall,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Create video",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Pick clips or photos from your device",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // "Recent v" dropdown and "Select multiple" toggle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Box {
                Surface(
                    onClick = { showAlbumMenu = true },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("gallery_album_dropdown")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = selectedAlbum,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                DropdownMenu(
                    expanded = showAlbumMenu,
                    onDismissRequest = { showAlbumMenu = false }
                ) {
                    listOf("Recent", "Videos", "Photos", "Drafts").forEach { album ->
                        DropdownMenuItem(
                            text = { Text(album) },
                            trailingIcon = {
                                if (selectedAlbum == album) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                }
                            },
                            onClick = {
                                selectedAlbum = album
                                showAlbumMenu = false
                            },
                            modifier = Modifier.testTag("gallery_album_$album")
                        )
                    }
                }
            }

            Surface(
                onClick = {
                    multiSelectEnabled = !multiSelectEnabled
                    if (!multiSelectEnabled) selectedIds.clear()
                },
                shape = RoundedCornerShape(50),
                color = if (multiSelectEnabled) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant,
                border = if (multiSelectEnabled) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("gallery_select_multiple_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LibraryAddCheck,
                        contentDescription = null,
                        tint = if (multiSelectEnabled) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (multiSelectEnabled && selectedIds.isNotEmpty()) {
                            "Selected (${selectedIds.size})"
                        } else {
                            "Select multiple"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (multiSelectEnabled) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 3-column media grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(start = 2.dp, end = 2.dp, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("gallery_media_grid")
        ) {
            items(filteredMedia, key = { it.id }) { item ->
                val selectionOrder = selectedIds.indexOf(item.id)
                val isSelected = selectionOrder >= 0
                Box(
                    modifier = Modifier
                        .aspectRatio(0.75f)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .then(
                            if (isSelected) Modifier.border(3.dp, Color(0xFFFF0000)) else Modifier
                        )
                        .clickable {
                            if (multiSelectEnabled) {
                                if (isSelected) selectedIds.remove(item.id) else selectedIds.add(item.id)
                            } else {
                                onProceedToEditor(
                                    draft.copy(
                                        mediaUri = item.uri,
                                        thumbnailUri = item.thumbnailUri,
                                        format = if (item.durationSeconds > 180L) VideoFormat.LONG else VideoFormat.SHORT,
                                        durationSeconds = item.durationSeconds.coerceAtLeast(3L),
                                        trimEndSeconds = item.durationSeconds.coerceIn(3L, 15L).toFloat(),
                                        selectedGalleryIds = listOf(item.id)
                                    )
                                )
                            }
                        }
                        .testTag("gallery_item_${item.id}")
                ) {
                    MediaImage(
                        uri = item.thumbnailUri,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (item.isDraft) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color.Black.copy(alpha = 0.72f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                        ) {
                            Text(
                                text = "DRAFT",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (multiSelectEnabled) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color(0xFFFF0000) else Color.Black.copy(alpha = 0.45f))
                                .border(1.5.dp, Color.White, CircleShape)
                        ) {
                            if (isSelected) {
                                Text(
                                    text = "${selectionOrder + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                                )
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (item.isVideo) formatDuration(item.durationSeconds) else "Photo",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                    }
                }
            }
        }

        // Sticky Next CTA for multi-select mode
        if (multiSelectEnabled && selectedIds.isNotEmpty()) {
            Surface(
                tonalElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    val totalDur = selectedIds.sumOf { id ->
                        allMedia.firstOrNull { it.id == id }?.durationSeconds ?: 5L
                    }.coerceAtLeast(3L)
                    Text(
                        text = "${selectedIds.size} selected · ${formatDuration(totalDur)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Button(
                        onClick = {
                            val first = allMedia.firstOrNull { it.id == selectedIds.first() }
                                ?: CreationCatalog.sampleGalleryMedia.first()
                            onProceedToEditor(
                                draft.copy(
                                    mediaUri = first.uri,
                                    thumbnailUri = first.thumbnailUri,
                                    durationSeconds = totalDur,
                                    trimEndSeconds = totalDur.coerceAtMost(15L).toFloat(),
                                    selectedGalleryIds = selectedIds.toList()
                                )
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onBackground),
                        modifier = Modifier.testTag("gallery_next_button")
                    ) {
                        Text(
                            text = "Next",
                            color = MaterialTheme.colorScheme.background,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
