package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.AppNotification
import com.example.data.model.NotificationType
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VideoCategory
import com.example.data.model.VideoComment
import com.example.data.model.VideoFormat
import com.example.data.model.VideoItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ShowcaseInteractionSnapshot(
    val likedVideoIds: Set<String> = emptySet(),
    val dislikedVideoIds: Set<String> = emptySet(),
    val subscribedCreatorIds: Set<String> = emptySet(),
    val shareCountDeltas: Map<String, Long> = emptyMap(),
    val viewCountDeltas: Map<String, Long> = emptyMap(),
    val commentsByVideoId: Map<String, List<VideoComment>> = emptyMap(),
    val readNotificationIds: Set<String> = setOf("demo_notif_5"),
    val deletedNotificationIds: Set<String> = emptySet()
)

object SampleShowcaseStore {
    private const val PREFS_NAME = "cp_showcase_store_v1"
    private const val KEY_STATE_JSON = "state_json"

    private const val CREATOR_RIYA_ID = "demo_creator_riya"
    private const val CREATOR_STUDIO_VOICES_ID = "demo_creator_voices"
    private const val CREATOR_KARAN_ID = "demo_creator_karan"

    private var prefs: SharedPreferences? = null
    private val baseNowMs: Long = System.currentTimeMillis()

    private val _state = MutableStateFlow(ShowcaseInteractionSnapshot())
    val state: StateFlow<ShowcaseInteractionSnapshot> = _state.asStateFlow()

    private val demoCreatorsById: Map<String, UserProfile> by lazy {
        listOf(
            UserProfile(
                id = CREATOR_RIYA_ID,
                username = "riya_melodies",
                displayName = "Riya Melodies",
                bio = "Late night indie acoustic sessions, lo-fi guitar loops, and live studio covers.",
                channelDescription = "Original indie music, acoustic sessions, and late-night lo-fi beats.",
                avatarUri = "drawable://img_avatar_priya",
                bannerUri = "drawable://img_thumb_live_stream",
                role = UserRole.CREATOR,
                isApprovedUploader = true,
                isSuspended = false,
                subscriberCount = 48_200L,
                createdAt = baseNowMs - 86_400_000L * 120
            ),
            UserProfile(
                id = CREATOR_STUDIO_VOICES_ID,
                username = "studio_voices",
                displayName = "Studio Voices",
                bio = "Weekly creator podcasts covering growth, storytelling, gear, and monetization.",
                channelDescription = "Conversations with India's top independent creators and filmmakers.",
                avatarUri = "drawable://img_avatar_admin",
                bannerUri = "drawable://img_banner_studio",
                role = UserRole.CREATOR,
                isApprovedUploader = true,
                isSuspended = false,
                subscriberCount = 31_600L,
                createdAt = baseNowMs - 86_400_000L * 95
            ),
            UserProfile(
                id = SeedData.CREATOR_AARAV_ID,
                username = "aarav_tech",
                displayName = "Aarav Tech Studio",
                bio = "Smartphone filmmaking, lighting guides, and budget creator desk setups.",
                channelDescription = "Weekly deep dives into lighting, crisp mic setups, and mobile video editing.",
                avatarUri = "drawable://img_avatar_aarav",
                bannerUri = "drawable://img_banner_studio",
                role = UserRole.CREATOR,
                isApprovedUploader = true,
                isSuspended = false,
                subscriberCount = 24_800L,
                createdAt = baseNowMs - 86_400_000L * 200
            ),
            UserProfile(
                id = CREATOR_KARAN_ID,
                username = "karan_plays",
                displayName = "Karan Plays",
                bio = "Competitive mobile gaming, 90FPS settings guides, and ranked clutch highlights.",
                channelDescription = "Daily gaming streams, tips, sensitivity settings, and tournament breakdowns.",
                avatarUri = "drawable://img_avatar_rohan",
                bannerUri = "drawable://img_banner_upload_hub",
                role = UserRole.CREATOR,
                isApprovedUploader = true,
                isSuspended = false,
                subscriberCount = 67_500L,
                createdAt = baseNowMs - 86_400_000L * 160
            ),
            UserProfile(
                id = SeedData.CREATOR_PRIYA_ID,
                username = "priya_rasoi",
                displayName = "Priya Rasoi & Travel",
                bio = "Mumbai street food stories, Jaipur sunrise reels, and regional recipes.",
                channelDescription = "Exploring vibrant food streets, traditional recipes, and golden hour travel stories.",
                avatarUri = "drawable://img_avatar_priya",
                bannerUri = "drawable://img_banner_travel_food",
                role = UserRole.CREATOR,
                isApprovedUploader = true,
                isSuspended = false,
                subscriberCount = 39_100L,
                createdAt = baseNowMs - 86_400_000L * 180
            )
        ).associateBy { it.id }
    }

    private val rawHomeVideos: List<VideoItem> by lazy {
        listOf(
            VideoItem(
                id = "demo_vid_1",
                creatorId = CREATOR_RIYA_ID,
                creatorName = "Riya Melodies",
                creatorAvatarUri = "drawable://img_avatar_priya",
                title = "Midnight Acoustic Session — Indie Guitar Live",
                description = "Warm candlelit guitar session recorded live in one take. Wear headphones for the full acoustic ambience and soft rain background.",
                format = VideoFormat.LONG,
                category = VideoCategory.MUSIC,
                durationSeconds = 258L,
                fileSizeBytes = 64_000_000L,
                thumbnailUri = "drawable://img_thumb_live_stream",
                videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                viewCount = 42_300L,
                likeCount = 3_420L,
                commentCount = 2L,
                reportCount = 0L,
                isRemoved = false,
                removalReason = null,
                createdAt = baseNowMs - 3_600_000L * 2,
                tags = listOf("music", "acoustic", "indie", "live"),
                shareCount = 312L
            ),
            VideoItem(
                id = "demo_vid_2",
                creatorId = CREATOR_STUDIO_VOICES_ID,
                creatorName = "Studio Voices",
                creatorAvatarUri = "drawable://img_avatar_admin",
                title = "Creator Talks Podcast #14: Growing From 0 to 100K",
                description = "Honest breakdown of consistency, thumbnail storytelling, retention hooks, and how small channels build loyal communities.",
                format = VideoFormat.LONG,
                category = VideoCategory.PODCASTS,
                durationSeconds = 1_720L,
                fileSizeBytes = 142_000_000L,
                thumbnailUri = "drawable://img_banner_studio",
                videoUri = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
                viewCount = 18_400L,
                likeCount = 1_290L,
                commentCount = 2L,
                reportCount = 0L,
                isRemoved = false,
                removalReason = null,
                createdAt = baseNowMs - 3_600_000L * 5,
                tags = listOf("podcast", "podcasts", "creator", "growth"),
                shareCount = 198L
            ),
            VideoItem(
                id = "demo_vid_3",
                creatorId = SeedData.CREATOR_AARAV_ID,
                creatorName = "Aarav Tech Studio",
                creatorAvatarUri = "drawable://img_avatar_aarav",
                title = "Complete Creator Desk Tour & Lighting Guide",
                description = "Step-by-step look at our dual-key warm/teal desk setup, mic routing, and budget gear recommendations for crisp video quality.",
                format = VideoFormat.LONG,
                category = VideoCategory.TECH,
                durationSeconds = 540L,
                fileSizeBytes = 94_000_000L,
                thumbnailUri = "drawable://img_thumb_tech",
                videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                viewCount = 14_320L,
                likeCount = 1_120L,
                commentCount = 2L,
                reportCount = 0L,
                isRemoved = false,
                removalReason = null,
                createdAt = baseNowMs - 3_600_000L * 18,
                tags = listOf("tech", "lighting", "studio", "gear"),
                shareCount = 145L
            ),
            VideoItem(
                id = "demo_vid_4",
                creatorId = CREATOR_KARAN_ID,
                creatorName = "Karan Plays",
                creatorAvatarUri = "drawable://img_avatar_rohan",
                title = "BGMI Ranked Clutch Highlights & 90FPS Settings",
                description = "Top 10 final-zone clutches from Conqueror lobbies plus my exact sensitivity, gyroscope, and graphics settings.",
                format = VideoFormat.LONG,
                category = VideoCategory.GAMING,
                durationSeconds = 735L,
                fileSizeBytes = 118_000_000L,
                thumbnailUri = "drawable://img_banner_upload_hub",
                videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                viewCount = 63_800L,
                likeCount = 5_180L,
                commentCount = 2L,
                reportCount = 0L,
                isRemoved = false,
                removalReason = null,
                createdAt = baseNowMs - 3_600_000L * 24,
                tags = listOf("gaming", "bgmi", "highlights", "90fps"),
                shareCount = 420L
            ),
            VideoItem(
                id = "demo_vid_5",
                creatorId = SeedData.CREATOR_AARAV_ID,
                creatorName = "Aarav Tech Studio",
                creatorAvatarUri = "drawable://img_avatar_aarav",
                title = "Mobile Storytelling & Video Editing Masterclass",
                description = "Learn pacing, jump cuts, sound design layers, and subtitle rhythm to keep viewers watching until the end using only your phone.",
                format = VideoFormat.LONG,
                category = VideoCategory.EDUCATION,
                durationSeconds = 420L,
                fileSizeBytes = 76_000_000L,
                thumbnailUri = "drawable://img_thumb_food",
                videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4",
                viewCount = 9_250L,
                likeCount = 870L,
                commentCount = 1L,
                reportCount = 0L,
                isRemoved = false,
                removalReason = null,
                createdAt = baseNowMs - 3_600_000L * 48,
                tags = listOf("education", "editing", "storytelling", "tutorial"),
                shareCount = 94L
            ),
            VideoItem(
                id = "demo_vid_6",
                creatorId = SeedData.CREATOR_PRIYA_ID,
                creatorName = "Priya Rasoi & Travel",
                creatorAvatarUri = "drawable://img_avatar_priya",
                title = "Mumbai Street Tawa Masala & Crispy Paratha Guide",
                description = "Evening food walk through iconic Mumbai lanes capturing sizzling tawa masala, spice blends, and travel tips for food lovers.",
                format = VideoFormat.LONG,
                category = VideoCategory.FOOD,
                durationSeconds = 785L,
                fileSizeBytes = 128_000_000L,
                thumbnailUri = "drawable://img_banner_travel_food",
                videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
                viewCount = 21_600L,
                likeCount = 1_940L,
                commentCount = 1L,
                reportCount = 0L,
                isRemoved = false,
                removalReason = null,
                createdAt = baseNowMs - 3_600_000L * 72,
                tags = listOf("food", "travel", "mumbai", "streetfood"),
                shareCount = 210L
            )
        )
    }

    private val rawShorts: List<VideoItem> by lazy {
        listOf(
            VideoItem(
                id = "demo_short_1",
                creatorId = SeedData.CREATOR_PRIYA_ID,
                creatorName = "priya_rasoi",
                creatorAvatarUri = "drawable://img_avatar_priya",
                title = "Jaipur sunrise walk at Hawa Mahal #Travel #Shorts",
                description = "Pink-hour magic before the city wakes up. Morning Flute Loop — Original Audio.",
                format = VideoFormat.SHORT,
                category = VideoCategory.TRAVEL,
                durationSeconds = 45L,
                fileSizeBytes = 12_400_000L,
                thumbnailUri = "drawable://img_short_travel",
                videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                viewCount = 28_400L,
                likeCount = 2_480L,
                commentCount = 2L,
                reportCount = 0L,
                isRemoved = false,
                removalReason = null,
                createdAt = baseNowMs - 3_600_000L * 3,
                tags = listOf("travel", "jaipur", "shorts"),
                shareCount = 186L
            ),
            VideoItem(
                id = "demo_short_2",
                creatorId = SeedData.CREATOR_AARAV_ID,
                creatorName = "aarav_tech",
                creatorAvatarUri = "drawable://img_avatar_aarav",
                title = "1-minute mic placement trick for crisp audio #Tech",
                description = "Stop room echo fast on any budget desk setup. Studio Beat Drop — Aarav Tech.",
                format = VideoFormat.SHORT,
                category = VideoCategory.TECH,
                durationSeconds = 58L,
                fileSizeBytes = 16_800_000L,
                thumbnailUri = "drawable://img_short_gear",
                videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                viewCount = 19_200L,
                likeCount = 1_610L,
                commentCount = 1L,
                reportCount = 0L,
                isRemoved = false,
                removalReason = null,
                createdAt = baseNowMs - 3_600_000L * 6,
                tags = listOf("tech", "audio", "shorts"),
                shareCount = 132L
            ),
            VideoItem(
                id = "demo_short_3",
                creatorId = CREATOR_RIYA_ID,
                creatorName = "riya_melodies",
                creatorAvatarUri = "drawable://img_avatar_priya",
                title = "Late night lo-fi guitar chord loop #Music #Shorts",
                description = "Save this dreamy progression for your next late night reel. Indie Rain Lo-Fi — Riya Melodies.",
                format = VideoFormat.SHORT,
                category = VideoCategory.MUSIC,
                durationSeconds = 36L,
                fileSizeBytes = 9_800_000L,
                thumbnailUri = "drawable://img_thumb_live_stream",
                videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                viewCount = 34_700L,
                likeCount = 3_910L,
                commentCount = 2L,
                reportCount = 0L,
                isRemoved = false,
                removalReason = null,
                createdAt = baseNowMs - 3_600_000L * 11,
                tags = listOf("music", "lofi", "shorts"),
                shareCount = 264L
            ),
            VideoItem(
                id = "demo_short_4",
                creatorId = CREATOR_STUDIO_VOICES_ID,
                creatorName = "studio_voices",
                creatorAvatarUri = "drawable://img_avatar_admin",
                title = "The 3-second podcast hook formula #Podcasts #Shorts",
                description = "Cut the intro fluff and double audience retention on your very next clip.",
                format = VideoFormat.SHORT,
                category = VideoCategory.PODCASTS,
                durationSeconds = 42L,
                fileSizeBytes = 11_200_000L,
                thumbnailUri = "drawable://img_banner_studio",
                videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4",
                viewCount = 15_600L,
                likeCount = 1_190L,
                commentCount = 1L,
                reportCount = 0L,
                isRemoved = false,
                removalReason = null,
                createdAt = baseNowMs - 3_600_000L * 16,
                tags = listOf("podcast", "tips", "shorts"),
                shareCount = 97L
            )
        )
    }

    private val rawVideosById: Map<String, VideoItem> by lazy {
        (rawHomeVideos + rawShorts).associateBy { it.id }
    }

    private val baseCommentsByVideoId: Map<String, List<VideoComment>> by lazy {
        mapOf(
            "demo_vid_1" to listOf(
                VideoComment("dcmt_1", "demo_vid_1", CREATOR_STUDIO_VOICES_ID, "Studio Voices", "drawable://img_avatar_admin", "Pure midnight vibes — those guitar harmonics sound studio-grade!", baseNowMs - 3_600_000L),
                VideoComment("dcmt_2", "demo_vid_1", SeedData.CREATOR_AARAV_ID, "Aarav Tech Studio", "drawable://img_avatar_aarav", "Mic clarity on the acoustic strings is unreal.", baseNowMs - 1_800_000L)
            ),
            "demo_vid_2" to listOf(
                VideoComment("dcmt_3", "demo_vid_2", SeedData.CREATOR_PRIYA_ID, "Priya Rasoi & Travel", "drawable://img_avatar_priya", "The retention breakdown around minute 12 helped my latest vlog so much!", baseNowMs - 7_200_000L),
                VideoComment("dcmt_4", "demo_vid_2", CREATOR_KARAN_ID, "Karan Plays", "drawable://img_avatar_rohan", "Best podcast episode on creator growth this year.", baseNowMs - 4_000_000L)
            ),
            "demo_vid_3" to listOf(
                VideoComment("dcmt_5", "demo_vid_3", CREATOR_RIYA_ID, "Riya Melodies", "drawable://img_avatar_priya", "Ordered that key light after watching this!", baseNowMs - 5_400_000L),
                VideoComment("dcmt_6", "demo_vid_3", CREATOR_STUDIO_VOICES_ID, "Studio Voices", "drawable://img_avatar_admin", "Love the warm vs teal color separation.", baseNowMs - 2_400_000L)
            ),
            "demo_vid_4" to listOf(
                VideoComment("dcmt_7", "demo_vid_4", SeedData.CREATOR_AARAV_ID, "Aarav Tech Studio", "drawable://img_avatar_aarav", "That 1v4 at 6:45 was insane!", baseNowMs - 10_000_000L),
                VideoComment("dcmt_8", "demo_vid_4", CREATOR_RIYA_ID, "Riya Melodies", "drawable://img_avatar_priya", "Tried the gyro sensitivity settings and aim feels way smoother.", baseNowMs - 6_400_000L)
            ),
            "demo_vid_5" to listOf(
                VideoComment("dcmt_9", "demo_vid_5", SeedData.CREATOR_PRIYA_ID, "Priya Rasoi & Travel", "drawable://img_avatar_priya", "Super clear editing pacing tips — bookmarked!", baseNowMs - 8_200_000L)
            ),
            "demo_vid_6" to listOf(
                VideoComment("dcmt_10", "demo_vid_6", CREATOR_KARAN_ID, "Karan Plays", "drawable://img_avatar_rohan", "Watching this at midnight made me hungry instantly!", baseNowMs - 14_000_000L)
            ),
            "demo_short_1" to listOf(
                VideoComment("dscmt_1", "demo_short_1", SeedData.CREATOR_AARAV_ID, "Aarav Tech Studio", "drawable://img_avatar_aarav", "Golden hour at Hawa Mahal never misses!", baseNowMs - 1_500_000L),
                VideoComment("dscmt_2", "demo_short_1", CREATOR_RIYA_ID, "Riya Melodies", "drawable://img_avatar_priya", "Adding Jaipur to my travel list right now.", baseNowMs - 900_000L)
            ),
            "demo_short_2" to listOf(
                VideoComment("dscmt_3", "demo_short_2", CREATOR_KARAN_ID, "Karan Plays", "drawable://img_avatar_rohan", "Echo disappeared immediately on my setup. Huge tip!", baseNowMs - 2_700_000L)
            ),
            "demo_short_3" to listOf(
                VideoComment("dscmt_4", "demo_short_3", CREATOR_STUDIO_VOICES_ID, "Studio Voices", "drawable://img_avatar_admin", "Instant calm vibes on repeat!", baseNowMs - 3_600_000L),
                VideoComment("dscmt_5", "demo_short_3", SeedData.CREATOR_PRIYA_ID, "Priya Rasoi & Travel", "drawable://img_avatar_priya", "Need a full 10-minute version of this loop!", baseNowMs - 1_900_000L)
            ),
            "demo_short_4" to listOf(
                VideoComment("dscmt_6", "demo_short_4", SeedData.CREATOR_AARAV_ID, "Aarav Tech Studio", "drawable://img_avatar_aarav", "Cutting the 15-second intro literally doubled my views.", baseNowMs - 4_800_000L)
            )
        )
    }

    private val rawNotifications: List<AppNotification> by lazy {
        listOf(
            AppNotification(
                id = "demo_notif_1",
                recipientUserId = "demo_local",
                actorId = SeedData.CREATOR_AARAV_ID,
                actorName = "Aarav Tech Studio",
                actorAvatarUri = "drawable://img_avatar_aarav",
                type = NotificationType.VIDEO_UPLOAD,
                videoId = "demo_vid_3",
                videoThumbnailUri = "drawable://img_thumb_tech",
                commentId = null,
                message = "Uploaded a new video: \"Complete Creator Desk Tour & Lighting Guide\"",
                isRead = false,
                createdAt = baseNowMs - 60_000L * 12
            ),
            AppNotification(
                id = "demo_notif_2",
                recipientUserId = "demo_local",
                actorId = SeedData.CREATOR_PRIYA_ID,
                actorName = "Priya Rasoi & Travel",
                actorAvatarUri = "drawable://img_avatar_priya",
                type = NotificationType.REPLY,
                videoId = "demo_short_1",
                videoThumbnailUri = "drawable://img_short_travel",
                commentId = "dscmt_2",
                message = "Replied to your comment: \"So glad you loved the Jaipur sunrise shot!\"",
                isRead = false,
                createdAt = baseNowMs - 60_000L * 45
            ),
            AppNotification(
                id = "demo_notif_3",
                recipientUserId = "demo_local",
                actorId = CREATOR_RIYA_ID,
                actorName = "Riya Melodies",
                actorAvatarUri = "drawable://img_avatar_priya",
                type = NotificationType.LIKE,
                videoId = "demo_vid_1",
                videoThumbnailUri = "drawable://img_thumb_live_stream",
                commentId = null,
                message = "Like milestone! Your liked session crossed 3,400 likes on Creator Paisa.",
                isRead = false,
                createdAt = baseNowMs - 3_600_000L * 2
            ),
            AppNotification(
                id = "demo_notif_4",
                recipientUserId = "demo_local",
                actorId = CREATOR_KARAN_ID,
                actorName = "Karan Plays",
                actorAvatarUri = "drawable://img_avatar_rohan",
                type = NotificationType.SUBSCRIPTION,
                videoId = "demo_vid_4",
                videoThumbnailUri = "drawable://img_banner_upload_hub",
                commentId = null,
                message = "Started following your channel updates and community posts.",
                isRead = false,
                createdAt = baseNowMs - 3_600_000L * 5
            ),
            AppNotification(
                id = "demo_notif_5",
                recipientUserId = "demo_local",
                actorId = CREATOR_STUDIO_VOICES_ID,
                actorName = "Creator Paisa",
                actorAvatarUri = "drawable://img_creator_paisa_logo",
                type = NotificationType.VIDEO_UPLOAD,
                videoId = "demo_vid_2",
                videoThumbnailUri = "drawable://img_banner_studio",
                commentId = null,
                message = "System update: Faster Home search, interactive Shorts player & analytics are live.",
                isRead = true,
                createdAt = baseNowMs - 3_600_000L * 24
            )
        )
    }

    fun init(context: Context) {
        if (prefs != null) return
        val appPrefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = appPrefs
        val saved = appPrefs.getString(KEY_STATE_JSON, null)
        if (!saved.isNullOrBlank()) {
            runCatching { decodeState(saved) }.onSuccess { _state.value = it }
        }
    }

    fun isDemoVideo(videoId: String): Boolean = rawVideosById.containsKey(videoId)

    fun isDemoNotification(notificationId: String): Boolean =
        rawNotifications.any { it.id == notificationId }

    fun getCreatorProfile(creatorId: String): UserProfile? = demoCreatorsById[creatorId]

    fun getHomeVideos(snapshot: ShowcaseInteractionSnapshot = _state.value): List<VideoItem> =
        rawHomeVideos.map { decorateVideo(it, snapshot) }

    fun getShorts(snapshot: ShowcaseInteractionSnapshot = _state.value): List<VideoItem> =
        rawShorts.map { decorateVideo(it, snapshot) }

    fun getAllVideos(snapshot: ShowcaseInteractionSnapshot = _state.value): List<VideoItem> =
        (rawHomeVideos + rawShorts).map { decorateVideo(it, snapshot) }

    fun getVideoById(videoId: String, snapshot: ShowcaseInteractionSnapshot = _state.value): VideoItem? =
        rawVideosById[videoId]?.let { decorateVideo(it, snapshot) }

    fun getComments(videoId: String, snapshot: ShowcaseInteractionSnapshot = _state.value): List<VideoComment> {
        val base = baseCommentsByVideoId[videoId].orEmpty()
        val added = snapshot.commentsByVideoId[videoId].orEmpty()
        return (added + base).sortedByDescending { it.createdAt }
    }

    fun observeComments(videoId: String): Flow<List<VideoComment>> =
        state.map { snap -> getComments(videoId, snap) }

    fun getNotifications(snapshot: ShowcaseInteractionSnapshot = _state.value): List<AppNotification> =
        rawNotifications
            .filterNot { snapshot.deletedNotificationIds.contains(it.id) }
            .map { notif ->
                notif.copy(isRead = notif.isRead || snapshot.readNotificationIds.contains(notif.id))
            }

    fun getUnreadNotificationCount(snapshot: ShowcaseInteractionSnapshot = _state.value): Int =
        getNotifications(snapshot).count { !it.isRead }

    fun isDisliked(videoId: String, snapshot: ShowcaseInteractionSnapshot = _state.value): Boolean =
        snapshot.dislikedVideoIds.contains(videoId)

    fun getDislikeCount(videoId: String, snapshot: ShowcaseInteractionSnapshot = _state.value): Long {
        val base = when (videoId) {
            "demo_vid_1" -> 42L
            "demo_vid_2" -> 19L
            "demo_vid_3" -> 24L
            "demo_vid_4" -> 88L
            "demo_vid_5" -> 14L
            "demo_vid_6" -> 31L
            "demo_short_1" -> 27L
            "demo_short_2" -> 18L
            "demo_short_3" -> 33L
            "demo_short_4" -> 12L
            else -> 0L
        }
        return base + if (snapshot.dislikedVideoIds.contains(videoId)) 1L else 0L
    }

    fun isSubscribed(creatorId: String, snapshot: ShowcaseInteractionSnapshot = _state.value): Boolean =
        snapshot.subscribedCreatorIds.contains(creatorId)

    fun toggleLike(videoId: String) {
        updateState { current ->
            val liked = current.likedVideoIds.toMutableSet()
            val disliked = current.dislikedVideoIds.toMutableSet()
            if (liked.contains(videoId)) {
                liked.remove(videoId)
            } else {
                liked.add(videoId)
                disliked.remove(videoId)
            }
            current.copy(likedVideoIds = liked, dislikedVideoIds = disliked)
        }
    }

    fun toggleDislike(videoId: String) {
        updateState { current ->
            val liked = current.likedVideoIds.toMutableSet()
            val disliked = current.dislikedVideoIds.toMutableSet()
            if (disliked.contains(videoId)) {
                disliked.remove(videoId)
            } else {
                disliked.add(videoId)
                liked.remove(videoId)
            }
            current.copy(likedVideoIds = liked, dislikedVideoIds = disliked)
        }
    }

    fun toggleSubscribe(creatorId: String) {
        updateState { current ->
            val subs = current.subscribedCreatorIds.toMutableSet()
            if (subs.contains(creatorId)) subs.remove(creatorId) else subs.add(creatorId)
            current.copy(subscribedCreatorIds = subs)
        }
    }

    fun addComment(
        videoId: String,
        userId: String,
        username: String,
        avatarUri: String,
        text: String,
        parentCommentId: String? = null
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val comment = VideoComment(
            id = "ucmt_${UUID.randomUUID()}",
            videoId = videoId,
            userId = userId,
            username = username.ifBlank { "Creator" },
            avatarUri = avatarUri.ifBlank { "drawable://img_avatar_admin" },
            text = clean,
            createdAt = System.currentTimeMillis(),
            parentCommentId = parentCommentId
        )
        updateState { current ->
            val map = current.commentsByVideoId.toMutableMap()
            val existing = map[videoId].orEmpty()
            map[videoId] = listOf(comment) + existing
            current.copy(commentsByVideoId = map)
        }
    }

    fun recordShare(videoId: String) {
        updateState { current ->
            val map = current.shareCountDeltas.toMutableMap()
            map[videoId] = (map[videoId] ?: 0L) + 1L
            current.copy(shareCountDeltas = map)
        }
    }

    fun recordView(videoId: String) {
        updateState { current ->
            val map = current.viewCountDeltas.toMutableMap()
            map[videoId] = (map[videoId] ?: 0L) + 1L
            current.copy(viewCountDeltas = map)
        }
    }

    fun markNotificationRead(notificationId: String) {
        updateState { current ->
            current.copy(readNotificationIds = current.readNotificationIds + notificationId)
        }
    }

    fun markAllNotificationsRead() {
        updateState { current ->
            current.copy(
                readNotificationIds = current.readNotificationIds + rawNotifications.map { it.id }
            )
        }
    }

    fun deleteNotification(notificationId: String) {
        updateState { current ->
            current.copy(
                deletedNotificationIds = current.deletedNotificationIds + notificationId,
                readNotificationIds = current.readNotificationIds + notificationId
            )
        }
    }

    private fun decorateVideo(base: VideoItem, snapshot: ShowcaseInteractionSnapshot): VideoItem {
        val isLiked = snapshot.likedVideoIds.contains(base.id)
        val addedComments = snapshot.commentsByVideoId[base.id]?.size ?: 0
        val shareDelta = snapshot.shareCountDeltas[base.id] ?: 0L
        val viewDelta = snapshot.viewCountDeltas[base.id] ?: 0L
        return base.copy(
            viewCount = base.viewCount + viewDelta,
            likeCount = base.likeCount + if (isLiked) 1L else 0L,
            commentCount = base.commentCount + addedComments,
            shareCount = base.shareCount + shareDelta,
            isLikedByCurrentUser = isLiked
        )
    }

    private fun updateState(transform: (ShowcaseInteractionSnapshot) -> ShowcaseInteractionSnapshot) {
        var latest = _state.value
        _state.update { current ->
            transform(current).also { latest = it }
        }
        persist(latest)
    }

    private fun persist(snapshot: ShowcaseInteractionSnapshot) {
        val editor = prefs?.edit() ?: return
        runCatching {
            val root = JSONObject().apply {
                put("liked", JSONArray(snapshot.likedVideoIds.toList()))
                put("disliked", JSONArray(snapshot.dislikedVideoIds.toList()))
                put("subs", JSONArray(snapshot.subscribedCreatorIds.toList()))
                put("readNotifs", JSONArray(snapshot.readNotificationIds.toList()))
                put("deletedNotifs", JSONArray(snapshot.deletedNotificationIds.toList()))
                put("shares", JSONObject().apply {
                    snapshot.shareCountDeltas.forEach { (k, v) -> put(k, v) }
                })
                put("views", JSONObject().apply {
                    snapshot.viewCountDeltas.forEach { (k, v) -> put(k, v) }
                })
                put("comments", JSONObject().apply {
                    snapshot.commentsByVideoId.forEach { (vid, list) ->
                        val arr = JSONArray()
                        list.forEach { c ->
                            arr.put(
                                JSONObject().apply {
                                    put("id", c.id)
                                    put("videoId", c.videoId)
                                    put("userId", c.userId)
                                    put("username", c.username)
                                    put("avatarUri", c.avatarUri)
                                    put("text", c.text)
                                    put("createdAt", c.createdAt)
                                    if (c.parentCommentId != null) {
                                        put("parentCommentId", c.parentCommentId)
                                    }
                                }
                            )
                        }
                        put(vid, arr)
                    }
                })
            }
            editor.putString(KEY_STATE_JSON, root.toString()).apply()
        }
    }

    private fun decodeState(rawJson: String): ShowcaseInteractionSnapshot {
        val root = JSONObject(rawJson)
        fun jsonArrayToSet(key: String): Set<String> {
            val arr = root.optJSONArray(key) ?: return emptySet()
            return buildSet {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i)
                    if (value.isNotBlank()) add(value)
                }
            }
        }
        fun jsonObjectToLongMap(key: String): Map<String, Long> {
            val obj = root.optJSONObject(key) ?: return emptyMap()
            return buildMap {
                obj.keys().forEach { k -> put(k, obj.optLong(k, 0L)) }
            }
        }
        val commentsMap = buildMap<String, List<VideoComment>> {
            val obj = root.optJSONObject("comments") ?: return@buildMap
            obj.keys().forEach { vid ->
                val arr = obj.optJSONArray(vid) ?: return@forEach
                val list = buildList {
                    for (i in 0 until arr.length()) {
                        val c = arr.optJSONObject(i) ?: continue
                        add(
                            VideoComment(
                                id = c.optString("id"),
                                videoId = c.optString("videoId", vid),
                                userId = c.optString("userId"),
                                username = c.optString("username"),
                                avatarUri = c.optString("avatarUri"),
                                text = c.optString("text"),
                                createdAt = c.optLong("createdAt"),
                                parentCommentId = c.optString("parentCommentId").ifBlank { null }
                            )
                        )
                    }
                }
                put(vid, list)
            }
        }
        return ShowcaseInteractionSnapshot(
            likedVideoIds = jsonArrayToSet("liked"),
            dislikedVideoIds = jsonArrayToSet("disliked"),
            subscribedCreatorIds = jsonArrayToSet("subs"),
            shareCountDeltas = jsonObjectToLongMap("shares"),
            viewCountDeltas = jsonObjectToLongMap("views"),
            commentsByVideoId = commentsMap,
            readNotificationIds = jsonArrayToSet("readNotifs").ifEmpty { setOf("demo_notif_5") },
            deletedNotificationIds = jsonArrayToSet("deletedNotifs")
        )
    }
}
