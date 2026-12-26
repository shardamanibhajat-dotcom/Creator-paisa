package com.example.ui.screens.creation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MediaImage
import kotlin.math.roundToLong

@Composable
fun VideoEditorScreen(
    draft: CreationDraft,
    isComposeStage: Boolean,
    onUpdateDraft: (CreationDraft) -> Unit,
    onBack: () -> Unit,
    onTrimDone: (CreationDraft) -> Unit,
    onOpenTrim: () -> Unit,
    onStepClick: (CreationStep) -> Unit = {},
    onNextToDetails: (CreationDraft) -> Unit
) {
    var trimStart by remember(draft.trimStartSeconds) { mutableStateOf(draft.trimStartSeconds.coerceIn(0f, 14f)) }
    var trimEnd by remember(draft.trimEndSeconds) {
        mutableStateOf(draft.trimEndSeconds.coerceIn(trimStart + 1f, draft.durationSeconds.toFloat().coerceAtLeast(15f)))
    }
    val maxSliderSeconds = draft.durationSeconds.toFloat().coerceAtLeast(15f)
    val selectedTrimWindow = (trimEnd - trimStart).coerceAtLeast(1f)

    var showTextDialog by remember { mutableStateOf(false) }
    var tempText by remember(draft.overlayText) { mutableStateOf(draft.overlayText) }
    var showSoundDialog by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var showEffectDialog by remember { mutableStateOf(false) }
    var showStickerDialog by remember { mutableStateOf(false) }

    val filterOverlay = when (draft.selectedFilter) {
        "Vivid" -> Color(0x28FF3B30)
        "Cinema" -> Color(0x301A237E)
        "Noir" -> Color(0x70000000)
        "Warm" -> Color(0x2AFF9800)
        "Cool" -> Color(0x2A00BCD4)
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag(if (isComposeStage) "editor_compose_screen" else "editor_trim_screen")
    ) {
        // Preview canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (isComposeStage) 90.dp else 185.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF141414))
        ) {
            MediaImage(
                uri = draft.mediaUri,
                contentDescription = "Video editor preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(filterOverlay)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.5f),
                            0.25f to Color.Transparent,
                            0.75f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.65f)
                        )
                    )
            )

            // Live overlay text, sticker, and captions
            if (draft.overlayText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.62f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = draft.overlayText,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
            if (draft.stickerLabel.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 138.dp, start = 16.dp)
                ) {
                    Text(
                        text = draft.stickerLabel,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            if (draft.captionsEnabled) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 26.dp, start = 20.dp, end = 20.dp)
                ) {
                    Text(
                        text = "[Auto Captions] ${draft.title.ifBlank { "Captured moment playing in HD" }}",
                        color = Color.Yellow,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("editor_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            if (!isComposeStage) {
                Surface(
                    onClick = {
                        onUpdateDraft(draft.copy(selectedEffect = "Zoom Pulse"))
                    },
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.62f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("editor_photo_to_video_pill")
                ) {
                    Text(
                        text = "Photo to video",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.62f)
                ) {
                    Text(
                        text = "${maxSliderSeconds.roundToLong()} s",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            } else {
                Surface(
                    onClick = { showSoundDialog = true },
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.62f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("editor_add_sound_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (draft.soundName == "Original Sound") "Add sound" else draft.soundName.take(18),
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        CreationStageStepper(
            currentStep = CreationStep.EDIT,
            darkSurface = true,
            onStepClick = onStepClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 60.dp, start = 12.dp, end = 12.dp)
        )

        if (!isComposeStage) {
            // Stage 4A: Timeline scrubber & trim window
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color(0xFF0A0A0A))
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Drag to adjust video",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFF0000).copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = String.format("%.1fs", selectedTrimWindow),
                            color = Color(0xFFFF6961),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Clip strip representation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(2.dp, Color(0xFFFF0000), RoundedCornerShape(8.dp))
                ) {
                    repeat(6) {
                        MediaImage(
                            uri = draft.mediaUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        )
                    }
                }

                RangeSlider(
                    value = trimStart..trimEnd,
                    onValueChange = { range ->
                        if (range.endInclusive - range.start >= 1f) {
                            trimStart = range.start
                            trimEnd = range.endInclusive
                        }
                    },
                    valueRange = 0f..maxSliderSeconds,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color(0xFFFF0000),
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_trim_slider")
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${String.format("%.1f", trimStart)}s – ${String.format("%.1f", trimEnd)}s",
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = {
                            onTrimDone(
                                draft.copy(
                                    trimStartSeconds = trimStart,
                                    trimEndSeconds = trimEnd,
                                    durationSeconds = selectedTrimWindow.roundToLong().coerceAtLeast(1L)
                                )
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        modifier = Modifier.testTag("editor_trim_done_button")
                    ) {
                        Text(
                            text = "Done",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            // Stage 4B: Right-side vertical tools
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
            ) {
                EditorToolButton(Icons.Default.TextFields, "Text Aa", draft.overlayText.isNotBlank(), { showTextDialog = true }, "editor_tool_text")
                EditorToolButton(Icons.Default.AutoFixHigh, "Effects", draft.selectedEffect != "None", { showEffectDialog = true }, "editor_tool_effects")
                EditorToolButton(Icons.Default.FilterVintage, "Filters", draft.selectedFilter != "Natural", { showFilterDialog = true }, "editor_tool_filters")
                EditorToolButton(Icons.Default.SentimentSatisfied, "Stickers", draft.stickerLabel.isNotBlank(), { showStickerDialog = true }, "editor_tool_stickers")
                EditorToolButton(
                    icon = Icons.Default.ClosedCaption,
                    label = "Captions",
                    active = draft.captionsEnabled,
                    onClick = { onUpdateDraft(draft.copy(captionsEnabled = !draft.captionsEnabled)) },
                    tag = "editor_tool_captions"
                )
                EditorToolButton(Icons.Default.MoreHoriz, "More", false, onOpenTrim, "editor_tool_more")
            }

            // Bottom compose bar: "Swipe up to edit", magic wand, Edit, Next
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clickable { onOpenTrim() }
                        .padding(bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Swipe up to edit",
                        color = Color.White.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = {
                            onUpdateDraft(
                                draft.copy(
                                    selectedFilter = "Vivid",
                                    selectedEffect = "Glow"
                                )
                            )
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .testTag("editor_magic_wand_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Auto enhance",
                            tint = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenTrim,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_edit_trim_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCut,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { onNextToDetails(draft) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("editor_next_button")
                    ) {
                        Text("Next: Cover", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showTextDialog) {
        AlertDialog(
            onDismissRequest = { showTextDialog = false },
            title = { Text("Add Text Overlay") },
            text = {
                OutlinedTextField(
                    value = tempText,
                    onValueChange = { tempText = it.take(40) },
                    placeholder = { Text("Type caption overlay...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateDraft(draft.copy(overlayText = tempText.trim()))
                        showTextDialog = false
                    }
                ) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showTextDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showSoundDialog) {
        OptionPickerDialog("Add sound", CreationCatalog.sounds, draft.soundName, { showSoundDialog = false }) {
            onUpdateDraft(draft.copy(soundName = it))
            showSoundDialog = false
        }
    }
    if (showFilterDialog) {
        OptionPickerDialog("Filters", CreationCatalog.filters, draft.selectedFilter, { showFilterDialog = false }) {
            onUpdateDraft(draft.copy(selectedFilter = it))
            showFilterDialog = false
        }
    }
    if (showEffectDialog) {
        OptionPickerDialog("Effects", CreationCatalog.effects, draft.selectedEffect, { showEffectDialog = false }) {
            onUpdateDraft(draft.copy(selectedEffect = it))
            showEffectDialog = false
        }
    }
    if (showStickerDialog) {
        OptionPickerDialog("Stickers", CreationCatalog.stickers, draft.stickerLabel, { showStickerDialog = false }) {
            onUpdateDraft(draft.copy(stickerLabel = it))
            showStickerDialog = false
        }
    }
}

@Composable
private fun EditorToolButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (active) Color(0xFFFF0000) else Color.Black.copy(alpha = 0.48f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun OptionPickerDialog(
    title: String,
    options: List<String>,
    selected: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                options.forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(option) }
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Text(option, style = MaterialTheme.typography.bodyMedium)
                        if (selected == option) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFFFF0000))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
