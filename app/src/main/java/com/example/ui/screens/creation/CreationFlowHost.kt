package com.example.ui.screens.creation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.UploadProgressState
import com.example.data.model.UserProfile
import com.example.data.model.VideoFormat
import com.example.data.model.parseTagsInput

@Composable
fun CreationFlowHost(
    currentUser: UserProfile,
    initialFormat: VideoFormat = VideoFormat.SHORT,
    initialStage: CreationStage = CreationStage.RECORDER,
    progressState: UploadProgressState,
    onClose: () -> Unit,
    onSwitchToLive: () -> Unit,
    onDraftSavedMessage: (String) -> Unit,
    onPublishDraft: (CreationDraft) -> Unit,
    onPublishedSuccess: (videoId: String) -> Unit
) {
    val context = LocalContext.current
    var stage by remember(initialStage) { mutableStateOf(initialStage) }
    var draft by remember(initialFormat) {
        mutableStateOf(
            CreationDraft(
                format = initialFormat,
                durationSeconds = if (initialFormat == VideoFormat.SHORT) 7L else 120L,
                trimEndSeconds = if (initialFormat == VideoFormat.SHORT) 7f else 15f
            )
        )
    }

    LaunchedEffect(progressState) {
        if (progressState is UploadProgressState.Success) {
            onPublishedSuccess(progressState.videoId)
        }
    }

    fun jumpToStep(step: CreationStep) {
        stage = when (step) {
            CreationStep.CAPTURE -> CreationStage.RECORDER
            CreationStep.EDIT -> CreationStage.EDITOR_COMPOSE
            CreationStep.THUMBNAIL -> CreationStage.THUMBNAIL
            CreationStep.DETAILS -> CreationStage.ADD_DETAILS
            CreationStep.PUBLISH -> CreationStage.PUBLISH
        }
    }

    BackHandler {
        if (progressState is UploadProgressState.Uploading) return@BackHandler
        stage = when (stage) {
            CreationStage.RECORDER -> {
                onClose()
                return@BackHandler
            }
            CreationStage.GALLERY -> CreationStage.RECORDER
            CreationStage.EDITOR_TRIM -> CreationStage.GALLERY
            CreationStage.EDITOR_COMPOSE -> CreationStage.EDITOR_TRIM
            CreationStage.THUMBNAIL -> CreationStage.EDITOR_COMPOSE
            CreationStage.ADD_DETAILS -> CreationStage.THUMBNAIL
            CreationStage.PUBLISH -> CreationStage.ADD_DETAILS
        }
    }

    AnimatedContent(
        targetState = stage,
        transitionSpec = {
            val forward = targetState.ordinal >= initialState.ordinal
            if (forward) {
                (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 4 } + fadeOut())
            } else {
                (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                    (slideOutHorizontally { it / 4 } + fadeOut())
            }
        },
        label = "creation_stage_transition"
    ) { currentStage ->
        when (currentStage) {
            CreationStage.RECORDER -> {
                ShortsRecorderScreen(
                    draft = draft,
                    onUpdateDraft = { draft = it },
                    onClose = onClose,
                    onOpenGallery = { stage = CreationStage.GALLERY },
                    onRecordedProceedToEditor = { next ->
                        draft = next.copy(thumbnailUri = next.mediaUri, thumbnailFrameIndex = 0)
                        stage = CreationStage.EDITOR_TRIM
                    },
                    onSwitchToLive = onSwitchToLive,
                    onCreatePost = {
                        draft = draft.copy(
                            format = VideoFormat.SHORT,
                            title = "",
                            description = "New community post"
                        )
                        stage = CreationStage.ADD_DETAILS
                    }
                )
            }
            CreationStage.GALLERY -> {
                MediaGalleryPickerScreen(
                    draft = draft,
                    onClose = { stage = CreationStage.RECORDER },
                    onProceedToEditor = { next ->
                        draft = next.copy(thumbnailFrameIndex = 0)
                        stage = CreationStage.EDITOR_TRIM
                    }
                )
            }
            CreationStage.EDITOR_TRIM -> {
                VideoEditorScreen(
                    draft = draft,
                    isComposeStage = false,
                    onUpdateDraft = { draft = it },
                    onBack = { stage = CreationStage.GALLERY },
                    onTrimDone = { next ->
                        draft = next
                        stage = CreationStage.EDITOR_COMPOSE
                    },
                    onOpenTrim = { stage = CreationStage.EDITOR_TRIM },
                    onStepClick = ::jumpToStep,
                    onNextToDetails = { next ->
                        draft = next
                        stage = CreationStage.THUMBNAIL
                    }
                )
            }
            CreationStage.EDITOR_COMPOSE -> {
                VideoEditorScreen(
                    draft = draft,
                    isComposeStage = true,
                    onUpdateDraft = { draft = it },
                    onBack = { stage = CreationStage.EDITOR_TRIM },
                    onTrimDone = { next -> draft = next },
                    onOpenTrim = { stage = CreationStage.EDITOR_TRIM },
                    onStepClick = ::jumpToStep,
                    onNextToDetails = { next ->
                        draft = next
                        stage = CreationStage.THUMBNAIL
                    }
                )
            }
            CreationStage.THUMBNAIL -> {
                ThumbnailSelectionScreen(
                    currentUser = currentUser,
                    draft = draft,
                    onUpdateDraft = { draft = it },
                    onBack = { stage = CreationStage.EDITOR_COMPOSE },
                    onStepClick = ::jumpToStep,
                    onNextToDetails = { next ->
                        draft = next
                        stage = CreationStage.ADD_DETAILS
                    }
                )
            }
            CreationStage.ADD_DETAILS -> {
                AddDetailsScreen(
                    currentUser = currentUser,
                    draft = draft,
                    progressState = progressState,
                    onUpdateDraft = { draft = it },
                    onBack = { stage = CreationStage.THUMBNAIL },
                    onStepClick = ::jumpToStep,
                    onOpenThumbnail = { stage = CreationStage.THUMBNAIL },
                    onSaveDraft = { toSave ->
                        CreationDraftStore.saveDraft(context, toSave)
                        onDraftSavedMessage("Draft saved locally")
                        onClose()
                    },
                    onPublish = { next ->
                        draft = next
                        stage = CreationStage.PUBLISH
                    }
                )
            }
            CreationStage.PUBLISH -> {
                PublishReviewScreen(
                    currentUser = currentUser,
                    draft = draft,
                    progressState = progressState,
                    onBack = { stage = CreationStage.ADD_DETAILS },
                    onJumpToStep = ::jumpToStep,
                    onSaveDraft = { toSave ->
                        CreationDraftStore.saveDraft(context, toSave)
                        onDraftSavedMessage("Draft saved locally")
                        onClose()
                    },
                    onConfirmPublish = { toPublish ->
                        val cleanTitle = toPublish.title.trim().ifBlank {
                            if (toPublish.format == VideoFormat.SHORT) "New Short" else "New Video"
                        }
                        val tags = parseTagsInput(toPublish.tagsInput)
                        val enriched = toPublish.copy(
                            title = cleanTitle,
                            tagsInput = tags.joinToString(", ")
                        )
                        onPublishDraft(enriched)
                    }
                )
            }
        }
    }
}
