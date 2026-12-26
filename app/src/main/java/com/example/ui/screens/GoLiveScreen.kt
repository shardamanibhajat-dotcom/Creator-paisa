package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.LiveChatMessage
import com.example.data.model.LiveStreamItem
import com.example.data.model.UserProfile
import com.example.data.model.VideoCategory
import com.example.data.model.formatCompactCount
import com.example.data.model.formatLiveElapsed
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.localization.categoryLabel
import com.example.ui.components.LiveChatComposer
import com.example.ui.components.LiveChatMessageRow
import com.example.ui.components.LivePulsingBadge
import com.example.ui.components.LiveViewerCountPill
import com.example.ui.components.MediaImage
import com.example.ui.viewmodel.GoLiveUiState
import kotlinx.coroutines.delay

private val PresetLiveStreamUrls = listOf(
    "Adaptive HLS Studio Feed" to "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
    "Workshop MP4 Feed" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
    "Travel Live Feed" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoLiveScreen(
    currentUser: UserProfile,
    currentLanguage: AppLanguage,
    uiState: GoLiveUiState,
    onBack: () -> Unit,
    onStartBroadcast: (
        title: String,
        description: String,
        category: VideoCategory,
        thumbnailUri: String,
        streamUrl: String,
        useCameraPreview: Boolean
    ) -> Unit,
    onSendHostChat: (String, onSent: () -> Unit) -> Unit,
    onEndBroadcast: () -> Unit,
    onStreamEndedNavigate: (String) -> Unit,
    onClearError: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var showEndConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.endedStreamId) {
        val endedId = uiState.endedStreamId
        if (!endedId.isNullOrBlank()) {
            onStreamEndedNavigate(endedId)
        }
    }

    val activeStream = uiState.activeStream
    BackHandler(enabled = activeStream != null) {
        showEndConfirmDialog = true
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }
    var useFrontCamera by rememberSaveable { mutableStateOf(true) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strings.liveStudioTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (activeStream != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            LivePulsingBadge(isLive = true, compact = true)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (activeStream != null) showEndConfirmDialog = true else onBack()
                        },
                        modifier = Modifier.testTag("go_live_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            if (!currentUser.isApprovedUploader || currentUser.isSuspended) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .padding(16.dp)
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .testTag("go_live_not_approved_notice")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = strings.uploadNotApprovedNotice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            } else if (activeStream != null) {
                ActiveHostLiveStudio(
                    stream = activeStream,
                    chatMessages = uiState.chatMessages,
                    isEnding = uiState.isEnding,
                    hasCameraPermission = hasCameraPermission,
                    useFrontCamera = useFrontCamera,
                    onToggleCameraFacing = { useFrontCamera = !useFrontCamera },
                    onRequestCameraPermission = {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    onSendHostChat = onSendHostChat,
                    onRequestEndStream = { showEndConfirmDialog = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                )
            } else {
                GoLiveSetupForm(
                    currentUser = currentUser,
                    currentLanguage = currentLanguage,
                    isStarting = uiState.isStarting,
                    errorMessage = uiState.errorMessage,
                    hasCameraPermission = hasCameraPermission,
                    useFrontCamera = useFrontCamera,
                    onRequestCameraPermission = {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    onToggleCameraFacing = { useFrontCamera = !useFrontCamera },
                    onClearError = onClearError,
                    onStartBroadcast = onStartBroadcast,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                )
            }
        }
    }

    if (showEndConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showEndConfirmDialog = false },
            title = { Text(strings.confirmEndLiveTitle) },
            text = { Text(strings.confirmEndLiveMessage) },
            confirmButton = {
                Button(
                    onClick = {
                        showEndConfirmDialog = false
                        onEndBroadcast()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("confirm_end_live_button")
                ) {
                    Text(strings.endLiveStreamAction)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndConfirmDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun GoLiveSetupForm(
    currentUser: UserProfile,
    currentLanguage: AppLanguage,
    isStarting: Boolean,
    errorMessage: String?,
    hasCameraPermission: Boolean,
    useFrontCamera: Boolean,
    onRequestCameraPermission: () -> Unit,
    onToggleCameraFacing: () -> Unit,
    onClearError: () -> Unit,
    onStartBroadcast: (
        title: String,
        description: String,
        category: VideoCategory,
        thumbnailUri: String,
        streamUrl: String,
        useCameraPreview: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(VideoCategory.TECH) }
    var useCameraMode by rememberSaveable { mutableStateOf(false) }
    var streamUrl by rememberSaveable { mutableStateOf(PresetLiveStreamUrls.first().second) }
    var thumbnailUri by rememberSaveable { mutableStateOf(currentUser.avatarUri) }
    var localError by remember { mutableStateOf<String?>(null) }

    val thumbPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            thumbnailUri = uri.toString()
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !useCameraMode,
                onClick = { useCameraMode = false },
                label = { Text(strings.liveUrlModeLabel) },
                modifier = Modifier.testTag("go_live_mode_url")
            )
            FilterChip(
                selected = useCameraMode,
                onClick = {
                    useCameraMode = true
                    if (!hasCameraPermission) {
                        onRequestCameraPermission()
                    }
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (hasCameraPermission) Icons.Default.Videocam else Icons.Default.VideocamOff,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(strings.liveCameraModeLabel) },
                modifier = Modifier.testTag("go_live_mode_camera")
            )
        }

        if (useCameraMode) {
            HostCameraPreviewBox(
                hasCameraPermission = hasCameraPermission,
                useFrontCamera = useFrontCamera,
                fallbackThumbnailUri = thumbnailUri,
                onRequestCameraPermission = onRequestCameraPermission,
                onToggleCameraFacing = onToggleCameraFacing,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
            )
        }

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                localError = null
                onClearError()
            },
            label = { Text(strings.liveStreamTitleLabel) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("go_live_title_input")
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text(strings.liveStreamDescriptionLabel) },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("go_live_description_input")
        )

        Text(
            text = strings.videoCategoryLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(VideoCategory.entries.filter { it != VideoCategory.ALL }, key = { it.name }) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(categoryLabel(cat, currentLanguage)) },
                    modifier = Modifier.testTag("go_live_category_${cat.name}")
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(12.dp)
            ) {
                MediaImage(
                    uri = thumbnailUri,
                    contentDescription = "Live stream cover",
                    modifier = Modifier
                        .size(width = 88.dp, height = 54.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.thumbnailCardTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = strings.pickThumbnail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = {
                        thumbPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("go_live_pick_thumbnail_button")
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.browseImageFiles)
                }
            }
        }

        Text(
            text = strings.liveStreamUrlLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PresetLiveStreamUrls, key = { it.first }) { (label, url) ->
                FilterChip(
                    selected = streamUrl == url,
                    onClick = { streamUrl = url },
                    label = { Text(label) }
                )
            }
        }
        OutlinedTextField(
            value = streamUrl,
            onValueChange = { streamUrl = it },
            label = { Text(strings.liveStreamUrlLabel) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("go_live_stream_url_input")
        )

        val shownError = localError ?: errorMessage
        if (!shownError.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = shownError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Button(
            onClick = {
                val trimmedTitle = title.trim()
                if (trimmedTitle.length < 3) {
                    localError = strings.videoTitleTooShort
                } else {
                    onStartBroadcast(
                        trimmedTitle,
                        description.trim(),
                        selectedCategory,
                        thumbnailUri,
                        streamUrl.trim(),
                        useCameraMode && hasCameraPermission
                    )
                }
            },
            enabled = !isStarting,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("start_live_stream_button")
        ) {
            if (isStarting) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                Icon(Icons.Default.RadioButtonChecked, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = strings.startLiveStreamAction,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ActiveHostLiveStudio(
    stream: LiveStreamItem,
    chatMessages: List<LiveChatMessage>,
    isEnding: Boolean,
    hasCameraPermission: Boolean,
    useFrontCamera: Boolean,
    onToggleCameraFacing: () -> Unit,
    onRequestCameraPermission: () -> Unit,
    onSendHostChat: (String, onSent: () -> Unit) -> Unit,
    onRequestEndStream: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var chatInput by rememberSaveable { mutableStateOf("") }
    val chatListState = rememberLazyListState()
    var elapsedSeconds by remember(stream.id) {
        mutableLongStateOf(((System.currentTimeMillis() - stream.startedAt) / 1000L).coerceAtLeast(0L))
    }

    LaunchedEffect(stream.id, stream.isLive) {
        while (stream.isLive) {
            elapsedSeconds = ((System.currentTimeMillis() - stream.startedAt) / 1000L).coerceAtLeast(0L)
            delay(1000L)
        }
    }

    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(chatMessages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black)
                .testTag("go_live_active_viewport")
        ) {
            if (stream.useCameraPreview && hasCameraPermission) {
                HostCameraPreviewBox(
                    hasCameraPermission = true,
                    useFrontCamera = useFrontCamera,
                    fallbackThumbnailUri = stream.thumbnailUri,
                    onRequestCameraPermission = onRequestCameraPermission,
                    onToggleCameraFacing = onToggleCameraFacing,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                MediaImage(
                    uri = stream.thumbnailUri,
                    contentDescription = stream.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                LivePulsingBadge(isLive = true)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.68f)
                ) {
                    Text(
                        text = formatLiveElapsed(elapsedSeconds),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                            .testTag("go_live_elapsed_timer")
                    )
                }
                LiveViewerCountPill(
                    viewerCount = stream.viewerCount,
                    modifier = Modifier.testTag("go_live_viewer_count")
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.68f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatCompactCount(stream.likeCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            Button(
                onClick = onRequestEndStream,
                enabled = !isEnding,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .testTag("end_live_stream_button")
            ) {
                Icon(Icons.Default.StopCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(strings.endLiveStreamAction, style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stream.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("go_live_active_title")
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            state = chatListState,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("go_live_chat_list")
        ) {
            if (chatMessages.isEmpty()) {
                item(key = "empty_host_chat") {
                    Text(
                        text = strings.liveChatEmptyHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(chatMessages, key = { it.id }) { msg ->
                    LiveChatMessageRow(message = msg, darkOverlayStyle = false)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        LiveChatComposer(
            value = chatInput,
            onValueChange = { chatInput = it },
            onSend = {
                val payload = chatInput.trim()
                if (payload.isNotEmpty()) {
                    onSendHostChat(payload) { chatInput = "" }
                }
            },
            enabled = stream.isLive,
            inputTestTag = "go_live_chat_input",
            sendButtonTestTag = "go_live_chat_send_button",
            darkOverlayStyle = false
        )
    }
}

@Composable
private fun HostCameraPreviewBox(
    hasCameraPermission: Boolean,
    useFrontCamera: Boolean,
    fallbackThumbnailUri: String,
    onRequestCameraPermission: () -> Unit,
    onToggleCameraFacing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var cameraFailed by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.background(Color.Black)
    ) {
        if (!hasCameraPermission || cameraFailed) {
            MediaImage(
                uri = fallbackThumbnailUri,
                contentDescription = "Broadcast preview",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VideocamOff,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = strings.liveCameraUnavailableHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                )
                if (!hasCameraPermission) {
                    Button(onClick = onRequestCameraPermission) {
                        Text(strings.liveCameraPermissionCta)
                    }
                }
            }
        } else {
            val previewView = remember(context) {
                PreviewView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            }

            DisposableEffect(lifecycleOwner, useFrontCamera) {
                var cameraProvider: ProcessCameraProvider? = null
                val future = runCatching { ProcessCameraProvider.getInstance(context) }.getOrNull()
                if (future == null) {
                    cameraFailed = true
                } else {
                    val executor = ContextCompat.getMainExecutor(context)
                    future.addListener({
                        runCatching {
                            val provider = future.get()
                            cameraProvider = provider
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val selector = if (useFrontCamera) {
                                CameraSelector.DEFAULT_FRONT_CAMERA
                            } else {
                                CameraSelector.DEFAULT_BACK_CAMERA
                            }
                            provider.unbindAll()
                            provider.bindToLifecycle(lifecycleOwner, selector, preview)
                        }.onFailure {
                            cameraFailed = true
                        }
                    }, executor)
                }
                onDispose {
                    runCatching { cameraProvider?.unbindAll() }
                }
            }

            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                IconButton(
                    onClick = onToggleCameraFacing,
                    modifier = Modifier.testTag("go_live_flip_camera_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Cameraswitch,
                        contentDescription = "Switch camera",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
