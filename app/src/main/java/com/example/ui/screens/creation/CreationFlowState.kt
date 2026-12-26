package com.example.ui.screens.creation

import android.content.Context
import com.example.data.model.VideoCategory
import com.example.data.model.VideoFormat
import org.json.JSONArray
import org.json.JSONObject

/**
 * The 5 guided stages shown in the progress stepper across the creation flow.
 */
enum class CreationStep(val number: Int, val label: String, val subtitle: String) {
    CAPTURE(1, "Capture", "Record or select media"),
    EDIT(2, "Edit", "Trim, audio & effects"),
    THUMBNAIL(3, "Cover", "Choose thumbnail"),
    DETAILS(4, "Details", "Title & settings"),
    PUBLISH(5, "Publish", "Review & go live")
}

enum class CreationStage(val step: CreationStep) {
    RECORDER(CreationStep.CAPTURE),
    GALLERY(CreationStep.CAPTURE),
    EDITOR_TRIM(CreationStep.EDIT),
    EDITOR_COMPOSE(CreationStep.EDIT),
    THUMBNAIL(CreationStep.THUMBNAIL),
    ADD_DETAILS(CreationStep.DETAILS),
    PUBLISH(CreationStep.PUBLISH);

    val stepNumber: Int get() = step.number
}

enum class RecorderMode(val label: String) {
    VIDEO("Video"),
    SHORT("Short"),
    LIVE("Live"),
    POST("Post")
}

enum class VideoVisibility(val label: String, val subtitle: String, val isPublic: Boolean) {
    UNLISTED("Unlisted", "Anyone with the link can watch", false),
    PUBLIC("Public", "Anyone can search for and view", true),
    PRIVATE("Private", "Only you can watch", false)
}

enum class AudienceOption(val label: String, val subtitle: String) {
    NOT_MADE_FOR_KIDS("No, it's not made for kids", "Standard comments, notifications, and community features"),
    MADE_FOR_KIDS("Yes, it's made for kids", "Required by COPPA. Some features like comments may be limited.")
}

data class GalleryMediaItem(
    val id: String,
    val title: String,
    val uri: String,
    val thumbnailUri: String,
    val durationSeconds: Long,
    val isVideo: Boolean,
    val isDraft: Boolean = false
)

data class ThumbnailTemplate(
    val id: String,
    val label: String,
    val uri: String
)

data class CreationDraft(
    val id: String = "draft_${System.currentTimeMillis()}",
    val title: String = "",
    val description: String = "",
    val format: VideoFormat = VideoFormat.SHORT,
    val category: VideoCategory = VideoCategory.ENTERTAINMENT,
    val durationSeconds: Long = 7L,
    val trimStartSeconds: Float = 0f,
    val trimEndSeconds: Float = 7f,
    val mediaUri: String = "drawable://img_short_travel",
    val thumbnailUri: String = "drawable://img_short_travel",
    val thumbnailFrameIndex: Int = 0,
    val thumbnailStylePreset: String = "Clean",
    val thumbnailBadgeText: String = "",
    val soundName: String = "Original Sound",
    val speedMultiplier: String = "1x",
    val selectedFilter: String = "Natural",
    val selectedEffect: String = "None",
    val overlayText: String = "",
    val stickerLabel: String = "",
    val captionsEnabled: Boolean = false,
    val visibility: VideoVisibility = VideoVisibility.PUBLIC,
    val audience: AudienceOption = AudienceOption.NOT_MADE_FOR_KIDS,
    val location: String = "",
    val relatedVideoTitle: String = "",
    val selectedPlaylists: List<String> = emptyList(),
    val paidPromotion: Boolean = false,
    val allowCollaborations: Boolean = true,
    val allowComments: Boolean = true,
    val allowRemixing: Boolean = true,
    val aiUseDisclosed: Boolean = false,
    val tagsInput: String = "",
    val selectedGalleryIds: List<String> = emptyList(),
    val savedAtMillis: Long = System.currentTimeMillis()
)

object CreationCatalog {
    val sounds = listOf(
        "Original Sound",
        "Midnight Drive · Lo-Fi Beats",
        "Sunrise Acoustic · Indie Folk",
        "Neon Pulse · Synthwave",
        "Urban Tempo · Chill Hip-Hop",
        "Golden Hour · Piano"
    )

    val filters = listOf("Natural", "Vivid", "Cinema", "Noir", "Warm", "Cool")
    val effects = listOf("None", "Glow", "Film Grain", "VHS", "Zoom Pulse", "Dreamy")
    val stickers = listOf("🔥 Hot", "✨ New", "📍 Vlog", "🎵 Vibe", "💯 Epic", "🎬 BTS")
    val thumbnailStyles = listOf("Clean", "Bold Frame", "Cinema Bar", "Creator Gold", "Spotlight")
    val thumbnailBadges = listOf("", "NEW", "MUST WATCH", "TUTORIAL", "TOP 5", "BTS")
    val durations = listOf(15, 60, 180)
    val speeds = listOf("0.5x", "1x", "1.5x", "2x", "3x")
    val timers = listOf("Off", "3s", "10s", "20s")
    val defaultPlaylists = listOf("Watch Later", "Favorites", "Travel Vlogs", "Tech Tips", "Music Mix")
    val relatedVideos = listOf(
        "Behind the scenes: editing on mobile",
        "Best camera settings for night shots",
        "Quick 60-second creator guide"
    )

    val thumbnailTemplates: List<ThumbnailTemplate> = listOf(
        ThumbnailTemplate("tpl_travel", "Travel", "drawable://img_short_travel"),
        ThumbnailTemplate("tpl_gear", "Studio Gear", "drawable://img_short_gear"),
        ThumbnailTemplate("tpl_tech", "Tech", "drawable://img_thumb_tech"),
        ThumbnailTemplate("tpl_food", "Food", "drawable://img_thumb_food"),
        ThumbnailTemplate("tpl_live", "Highlight", "drawable://img_thumb_live_stream"),
        ThumbnailTemplate("tpl_studio", "Lighting", "drawable://img_banner_studio")
    )

    val sampleGalleryMedia: List<GalleryMediaItem> = listOf(
        GalleryMediaItem("gal_1", "Sunrise Mountain Clip", "drawable://img_short_travel", "drawable://img_short_travel", 15L, true),
        GalleryMediaItem("gal_2", "Creator Gear Desk", "drawable://img_short_gear", "drawable://img_short_gear", 7L, true),
        GalleryMediaItem("gal_3", "Tech Studio Review", "drawable://img_thumb_tech", "drawable://img_thumb_tech", 185L, true),
        GalleryMediaItem("gal_4", "Street Food Reels", "drawable://img_thumb_food", "drawable://img_thumb_food", 42L, true),
        GalleryMediaItem("gal_5", "Live Stream Highlight", "drawable://img_thumb_live_stream", "drawable://img_thumb_live_stream", 60L, true),
        GalleryMediaItem("gal_6", "Studio Lighting Shot", "drawable://img_banner_studio", "drawable://img_banner_studio", 12L, false),
        GalleryMediaItem("gal_7", "Food & Travel Still", "drawable://img_banner_travel_food", "drawable://img_banner_travel_food", 9L, false),
        GalleryMediaItem("gal_8", "Upload Hub Cover", "drawable://img_banner_upload_hub", "drawable://img_banner_upload_hub", 15L, false),
        GalleryMediaItem("gal_9", "Draft · Quick Vlog", "drawable://img_short_travel", "drawable://img_short_travel", 11L, true, isDraft = true)
    )
}

/**
 * Local SharedPreferences-backed persistence for saved Short/Video drafts so they survive app restarts.
 */
object CreationDraftStore {
    private const val PREFS_NAME = "youtube_creation_drafts_v1"
    private const val KEY_DRAFTS = "drafts_json"

    fun loadDrafts(context: Context): List<CreationDraft> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_DRAFTS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                CreationDraft(
                    id = obj.optString("id", "draft_$i"),
                    title = obj.optString("title"),
                    description = obj.optString("description"),
                    format = runCatching { VideoFormat.valueOf(obj.optString("format", "SHORT")) }.getOrDefault(VideoFormat.SHORT),
                    category = runCatching { VideoCategory.valueOf(obj.optString("category", "ENTERTAINMENT")) }.getOrDefault(VideoCategory.ENTERTAINMENT),
                    durationSeconds = obj.optLong("durationSeconds", 7L),
                    mediaUri = obj.optString("mediaUri", "drawable://img_short_travel"),
                    thumbnailUri = obj.optString("thumbnailUri", "drawable://img_short_travel"),
                    thumbnailFrameIndex = obj.optInt("thumbnailFrameIndex", 0),
                    thumbnailStylePreset = obj.optString("thumbnailStylePreset", "Clean"),
                    thumbnailBadgeText = obj.optString("thumbnailBadgeText"),
                    soundName = obj.optString("soundName", "Original Sound"),
                    selectedFilter = obj.optString("selectedFilter", "Natural"),
                    overlayText = obj.optString("overlayText"),
                    visibility = runCatching { VideoVisibility.valueOf(obj.optString("visibility", "PUBLIC")) }.getOrDefault(VideoVisibility.PUBLIC),
                    location = obj.optString("location"),
                    tagsInput = obj.optString("tagsInput"),
                    paidPromotion = obj.optBoolean("paidPromotion", false),
                    aiUseDisclosed = obj.optBoolean("aiUseDisclosed", false),
                    savedAtMillis = obj.optLong("savedAtMillis", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveDraft(context: Context, draft: CreationDraft) {
        val current = loadDrafts(context).filterNot { it.id == draft.id }.toMutableList()
        current.add(0, draft.copy(savedAtMillis = System.currentTimeMillis()))
        val arr = JSONArray()
        current.take(20).forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("title", d.title)
                    put("description", d.description)
                    put("format", d.format.name)
                    put("category", d.category.name)
                    put("durationSeconds", d.durationSeconds)
                    put("mediaUri", d.mediaUri)
                    put("thumbnailUri", d.thumbnailUri)
                    put("thumbnailFrameIndex", d.thumbnailFrameIndex)
                    put("thumbnailStylePreset", d.thumbnailStylePreset)
                    put("thumbnailBadgeText", d.thumbnailBadgeText)
                    put("soundName", d.soundName)
                    put("selectedFilter", d.selectedFilter)
                    put("overlayText", d.overlayText)
                    put("visibility", d.visibility.name)
                    put("location", d.location)
                    put("tagsInput", d.tagsInput)
                    put("paidPromotion", d.paidPromotion)
                    put("aiUseDisclosed", d.aiUseDisclosed)
                    put("savedAtMillis", d.savedAtMillis)
                }
            )
        }
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DRAFTS, arr.toString())
            .apply()
    }
}
