package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom crisp YouTube-style Shorts lightning-play icon for nav bar and Create sheet.
 */
@Composable
fun YouTubeShortsVectorIcon(
    tint: Color,
    filled: Boolean,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.085f

        val boltPath = Path().apply {
            moveTo(w * 0.63f, h * 0.14f)
            lineTo(w * 0.30f, h * 0.31f)
            quadraticTo(w * 0.16f, h * 0.39f, w * 0.24f, h * 0.51f)
            lineTo(w * 0.34f, h * 0.56f)
            lineTo(w * 0.24f, h * 0.63f)
            quadraticTo(w * 0.16f, h * 0.72f, w * 0.25f, h * 0.82f)
            quadraticTo(w * 0.32f, h * 0.90f, w * 0.44f, h * 0.84f)
            lineTo(w * 0.71f, h * 0.68f)
            quadraticTo(w * 0.85f, h * 0.59f, w * 0.75f, h * 0.46f)
            lineTo(w * 0.66f, h * 0.42f)
            lineTo(w * 0.75f, h * 0.35f)
            quadraticTo(w * 0.84f, h * 0.27f, w * 0.75f, h * 0.17f)
            quadraticTo(w * 0.70f, h * 0.11f, w * 0.63f, h * 0.14f)
            close()
        }

        if (filled) {
            drawPath(path = boltPath, color = tint)
            val playTriangle = Path().apply {
                moveTo(w * 0.44f, h * 0.41f)
                lineTo(w * 0.44f, h * 0.59f)
                lineTo(w * 0.60f, h * 0.50f)
                close()
            }
            drawPath(path = playTriangle, color = Color.White)
        } else {
            drawPath(
                path = boltPath,
                color = tint,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            val playTriangle = Path().apply {
                moveTo(w * 0.45f, h * 0.42f)
                lineTo(w * 0.45f, h * 0.58f)
                lineTo(w * 0.58f, h * 0.50f)
                close()
            }
            drawPath(path = playTriangle, color = tint)
        }
    }
}

/**
 * In-window YouTube-style "Create" sheet overlay anchored directly above the bottom navigation bar.
 * Keeps the bottom bar visible beneath the sheet and avoids spawning a separate Dialog window.
 */
@Composable
fun YouTubeCreateSheetOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    onCreateShort: () -> Unit,
    onUploadVideo: () -> Unit,
    onGoLive: () -> Unit,
    onLiveTogether: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCreatePostDialog by remember { mutableStateOf(false) }
    var postDraft by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.46f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                    .testTag("create_sheet_scrim")
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("youtube_create_sheet")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 8.dp, bottom = 6.dp)
                    ) {
                        Text(
                            text = "Create",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("create_sheet_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Create menu",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    CreateSheetRow(
                        label = "Create a Short",
                        testTag = "create_sheet_short",
                        onClick = onCreateShort,
                        leadingContent = {
                            YouTubeShortsVectorIcon(
                                tint = MaterialTheme.colorScheme.primary,
                                filled = true,
                                size = 24.dp
                            )
                        }
                    )

                    CreateSheetIconRow(
                        icon = Icons.Default.FileUpload,
                        label = "Upload a video",
                        testTag = "create_sheet_video",
                        onClick = onUploadVideo
                    )

                    CreateSheetIconRow(
                        icon = Icons.Default.Podcasts,
                        label = "Go live",
                        testTag = "create_sheet_go_live",
                        onClick = onGoLive
                    )

                    CreateSheetIconRow(
                        icon = Icons.Outlined.ChatBubbleOutline,
                        label = "Create a post",
                        testTag = "create_sheet_post",
                        onClick = { showCreatePostDialog = true }
                    )

                    CreateSheetIconRow(
                        icon = Icons.Default.Group,
                        label = "Live together",
                        testTag = "create_sheet_live_together",
                        onClick = onLiveTogether
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }

    if (showCreatePostDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePostDialog = false },
            title = { Text("Create a post") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Share an update or video announcement with your audience.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = postDraft,
                        onValueChange = { if (it.length <= 280) postDraft = it },
                        placeholder = { Text("Write your creator update...") },
                        minLines = 3,
                        maxLines = 5,
                        supportingText = { Text("${postDraft.trim().length}/280") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_post_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = postDraft.isNotBlank(),
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, postDraft.trim())
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(sendIntent, "Share creator post"))
                        }
                        postDraft = ""
                        showCreatePostDialog = false
                        onDismiss()
                    },
                    modifier = Modifier.testTag("create_post_share_button")
                ) {
                    Text("Share Post")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePostDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun CreateSheetIconRow(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    CreateSheetRow(
        label = label,
        testTag = testTag,
        onClick = onClick,
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }
    )
}

@Composable
private fun CreateSheetRow(
    label: String,
    testTag: String,
    onClick: () -> Unit,
    leadingContent: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            leadingContent()
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
