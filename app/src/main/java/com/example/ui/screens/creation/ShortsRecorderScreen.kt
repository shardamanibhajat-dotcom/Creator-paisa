package com.example.ui.screens.creation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.VideoFormat
import com.example.ui.components.MediaImage
import kotlinx.coroutines.delay

@Composable
fun ShortsRecorderScreen(
    draft: CreationDraft,
    onUpdateDraft: (CreationDraft) -> Unit,
    onClose: () -> Unit,
    onOpenGallery: () -> Unit,
    onRecordedProceedToEditor: (CreationDraft) -> Unit,
    onSwitchToLive: () -> Unit,
    onCreatePost: () -> Unit
) {
    var mode by remember { mutableStateOf(RecorderMode.SHORT) }
    var isFrontCamera by remember { mutableStateOf(false) }
    var isExpandedTools by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recordedMillis by remember { mutableIntStateOf(0) }
    var timerIndex by remember { mutableIntStateOf(0) }
    var durationIndex by remember { mutableIntStateOf(0) }
    var speedIndex by remember { mutableIntStateOf(1) }
    var cutoutActive by remember { mutableStateOf(false) }
    var showSoundPicker by remember { mutableStateOf(false) }
    var showEffectsPicker by remember { mutableStateOf(false) }
    var activeFilterPreset by remember { mutableStateOf(draft.selectedFilter) }

    val selectedMaxDuration = CreationCatalog.durations[durationIndex]
    val progress by animateFloatAsState(
        targetValue = (recordedMillis / (selectedMaxDuration * 1000f)).coerceIn(0f, 1f),
        animationSpec = tween(100),
        label = "record_progress"
    )

    LaunchedEffect(isRecording, selectedMaxDuration) {
        while (isRecording) {
            delay(100L)
            recordedMillis += 100
            if (recordedMillis >= selectedMaxDuration * 1000) {
                isRecording = false
                val durSec = (recordedMillis / 1000L).coerceAtLeast(3L)
                onRecordedProceedToEditor(
                    draft.copy(
                        format = if (mode == RecorderMode.VIDEO) VideoFormat.LONG else VideoFormat.SHORT,
                        durationSeconds = durSec,
                        trimEndSeconds = durSec.toFloat(),
                        selectedFilter = activeFilterPreset,
                        speedMultiplier = CreationCatalog.speeds[speedIndex]
                    )
                )
            }
        }
    }

    val previewTint = when (activeFilterPreset) {
        "Vivid" -> Color(0x28FF5252)
        "Cinema" -> Color(0x301A237E)
        "Noir" -> Color(0x66000000)
        "Warm" -> Color(0x28FF9800)
        "Cool" -> Color(0x2800BCD4)
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("recorder_screen")
    ) {
        // Full-screen simulated camera viewfinder surface
        MediaImage(
            uri = if (isFrontCamera) "drawable://img_short_gear" else "drawable://img_short_travel",
            contentDescription = "Camera viewfinder preview",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(previewTint)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.62f),
                        0.22f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.85f)
                    )
                )
        )

        // Subtle framing cutout outline
        if (cutoutActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 36.dp, vertical = 110.dp)
                    .border(2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            )
        }

        // Top recording progress bar + close / Add sound / sparkles
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            LinearProgressIndicator(
                progress = { progress },
                color = Color(0xFFFF0000),
                trackColor = Color.White.copy(alpha = 0.25f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("recorder_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close camera",
                        tint = Color.White
                    )
                }

                Surface(
                    onClick = { showSoundPicker = true },
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.58f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("recorder_add_sound_pill")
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
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = { showEffectsPicker = true },
                    modifier = Modifier.testTag("recorder_sparkles_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Effects",
                        tint = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            CreationStageStepper(
                currentStep = CreationStep.CAPTURE,
                darkSurface = true
            )
        }

        // Right-side vertical tool rail
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
        ) {
            RecorderRailButton(
                icon = Icons.Default.Cameraswitch,
                label = if (isFrontCamera) "Front" else "Flip",
                onClick = { isFrontCamera = !isFrontCamera },
                tag = "recorder_flip_button"
            )
            RecorderRailButton(
                icon = Icons.Default.Timer,
                label = CreationCatalog.timers[timerIndex],
                onClick = { timerIndex = (timerIndex + 1) % CreationCatalog.timers.size },
                tag = "recorder_timer_button"
            )
            Surface(
                onClick = { durationIndex = (durationIndex + 1) % CreationCatalog.durations.size },
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("recorder_duration_button")
            ) {
                Text(
                    text = if (selectedMaxDuration >= 180) "3 m" else "$selectedMaxDuration s",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            RecorderRailButton(
                icon = Icons.Default.AutoFixHigh,
                label = "Effects",
                onClick = { showEffectsPicker = true },
                tag = "recorder_effects_button"
            )
            RecorderRailButton(
                icon = Icons.Default.Speed,
                label = CreationCatalog.speeds[speedIndex],
                onClick = { speedIndex = (speedIndex + 1) % CreationCatalog.speeds.size },
                tag = "recorder_speed_button"
            )
            RecorderRailButton(
                icon = Icons.Default.CropFree,
                label = "Frame",
                active = cutoutActive,
                onClick = { cutoutActive = !cutoutActive },
                tag = "recorder_cutout_button"
            )
            AnimatedVisibility(visible = isExpandedTools) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RecorderRailButton(
                        icon = Icons.Default.Wallpaper,
                        label = "Green",
                        onClick = { cutoutActive = true },
                        tag = "recorder_green_screen_button"
                    )
                    RecorderRailButton(
                        icon = Icons.Default.GraphicEq,
                        label = "Audio",
                        onClick = { showSoundPicker = true },
                        tag = "recorder_audio_button"
                    )
                }
            }
            IconButton(
                onClick = { isExpandedTools = !isExpandedTools },
                modifier = Modifier.testTag("recorder_expand_tools_button")
            ) {
                Icon(
                    imageVector = if (isExpandedTools) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "More tools",
                    tint = Color.White
                )
            }
        }

        // Bottom controls: filter presets, shutter row, mode switcher
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 14.dp)
        ) {
            if (isRecording) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFF0000),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    val secs = recordedMillis / 1000
                    val tenths = (recordedMillis % 1000) / 100
                    Text(
                        text = "REC  ${secs}.${tenths}s / ${selectedMaxDuration}s",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            // Face/filter preset strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 18.dp),
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                items(CreationCatalog.filters) { filter ->
                    val selected = activeFilterPreset == filter
                    Surface(
                        onClick = {
                            activeFilterPreset = filter
                            onUpdateDraft(draft.copy(selectedFilter = filter))
                        },
                        shape = RoundedCornerShape(50),
                        color = if (selected) Color.White else Color.Black.copy(alpha = 0.50f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) Color.White else Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("recorder_filter_$filter")
                    ) {
                        Text(
                            text = filter,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.Black else Color.White,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Gallery Add | Record Shutter | Face presets trigger
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onOpenGallery() }
                        .testTag("recorder_gallery_add_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(2.dp, Color.White, RoundedCornerShape(10.dp))
                    ) {
                        MediaImage(
                            uri = "drawable://img_thumb_food",
                            contentDescription = "Open gallery",
                            modifier = Modifier.fillMaxSize()
                        )
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(2.dp)
                                .size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Circular shutter button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(82.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color.White, CircleShape)
                        .clickable {
                            if (isRecording) {
                                isRecording = false
                                val durSec = (recordedMillis / 1000L).coerceAtLeast(7L)
                                onRecordedProceedToEditor(
                                    draft.copy(
                                        format = if (mode == RecorderMode.VIDEO) VideoFormat.LONG else VideoFormat.SHORT,
                                        durationSeconds = durSec,
                                        trimEndSeconds = durSec.toFloat(),
                                        selectedFilter = activeFilterPreset,
                                        speedMultiplier = CreationCatalog.speeds[speedIndex]
                                    )
                                )
                            } else if (recordedMillis > 0) {
                                val durSec = (recordedMillis / 1000L).coerceAtLeast(7L)
                                onRecordedProceedToEditor(
                                    draft.copy(
                                        format = if (mode == RecorderMode.VIDEO) VideoFormat.LONG else VideoFormat.SHORT,
                                        durationSeconds = durSec,
                                        trimEndSeconds = durSec.toFloat(),
                                        selectedFilter = activeFilterPreset,
                                        speedMultiplier = CreationCatalog.speeds[speedIndex]
                                    )
                                )
                            } else {
                                isRecording = true
                            }
                        }
                        .testTag("recorder_shutter_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isRecording) 34.dp else 66.dp)
                            .clip(if (isRecording) RoundedCornerShape(8.dp) else CircleShape)
                            .background(Color(0xFFFF0000))
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { showEffectsPicker = true }
                        .testTag("recorder_face_presets_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FaceRetouchingNatural,
                            contentDescription = "Face filters",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Retouch",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mode switcher: Video, Short, Live, Post
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RecorderMode.entries.forEach { item ->
                    val selected = mode == item
                    Surface(
                        onClick = {
                            mode = item
                            when (item) {
                                RecorderMode.LIVE -> onSwitchToLive()
                                RecorderMode.POST -> onCreatePost()
                                RecorderMode.VIDEO -> onUpdateDraft(draft.copy(format = VideoFormat.LONG))
                                RecorderMode.SHORT -> onUpdateDraft(draft.copy(format = VideoFormat.SHORT))
                            }
                        },
                        shape = RoundedCornerShape(50),
                        color = if (selected) Color.White.copy(alpha = 0.22f) else Color.Transparent,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("recorder_mode_${item.name.lowercase()}")
                    ) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }

    if (showSoundPicker) {
        AlertDialog(
            onDismissRequest = { showSoundPicker = false },
            title = { Text("Add sound") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CreationCatalog.sounds.forEach { sound ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onUpdateDraft(draft.copy(soundName = sound))
                                    showSoundPicker = false
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(sound, style = MaterialTheme.typography.bodyMedium)
                            if (draft.soundName == sound) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFFFF0000))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSoundPicker = false }) { Text("Done") }
            }
        )
    }

    if (showEffectsPicker) {
        AlertDialog(
            onDismissRequest = { showEffectsPicker = false },
            title = { Text("Camera Effects") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CreationCatalog.effects.forEach { eff ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onUpdateDraft(draft.copy(selectedEffect = eff))
                                    showEffectsPicker = false
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(eff, style = MaterialTheme.typography.bodyMedium)
                            if (draft.selectedEffect == eff) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFFFF0000))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEffectsPicker = false }) { Text("Done") }
            }
        )
    }
}

@Composable
private fun RecorderRailButton(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    onClick: () -> Unit,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (active) Color(0xFFFF0000) else Color.Black.copy(alpha = 0.42f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium
        )
    }
}
