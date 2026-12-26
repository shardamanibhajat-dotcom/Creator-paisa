package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.CreatorPlaylist
import com.example.data.model.VideoCategory
import com.example.data.model.VideoFormat
import com.example.data.model.VideoItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Persistent local store for user-created custom video playlists and saved videos.
 * Works seamlessly with both Firebase Firestore videos and showcase demo videos.
 */
object UserPlaylistStore {
    private const val PREFS_NAME = "cp_user_playlists_v1"
    private const val KEY_PREFIX = "playlists_"
    private const val DEFAULT_COVER = "drawable://img_banner_studio"

    private var prefs: SharedPreferences? = null
    private var activeUserId: String = ""

    private val _playlists = MutableStateFlow<List<CreatorPlaylist>>(emptyList())
    val playlists: StateFlow<List<CreatorPlaylist>> = _playlists.asStateFlow()

    fun init(context: Context, userId: String = "") {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
        val target = userId.ifBlank { activeUserId }
        if (target.isNotBlank()) {
            activeUserId = target
            loadForUser(target)
        }
    }

    fun setActiveUser(userId: String) {
        if (userId.isBlank() || userId == activeUserId) return
        activeUserId = userId
        loadForUser(userId)
    }

    fun observePlaylists(userId: String): Flow<List<CreatorPlaylist>> {
        if (userId.isNotBlank() && userId != activeUserId) {
            setActiveUser(userId)
        }
        return _playlists.map { list -> list.filter { it.creatorId == userId || it.creatorId.isBlank() } }
    }

    fun playlistIdsContainingVideo(videoId: String, current: List<CreatorPlaylist> = _playlists.value): Set<String> =
        current.filter { pl -> pl.videos.any { it.id == videoId } }.map { it.id }.toSet()

    fun createPlaylist(
        userId: String,
        title: String,
        description: String = "",
        thumbnailUri: String = DEFAULT_COVER,
        isPublic: Boolean = true
    ): Result<CreatorPlaylist> {
        val cleanTitle = title.trim()
        if (cleanTitle.length < 2) {
            return Result.failure(IllegalArgumentException("Playlist name must be at least 2 characters."))
        }
        val targetUser = userId.ifBlank { activeUserId.ifBlank { "default_user" } }
        activeUserId = targetUser
        val now = System.currentTimeMillis()
        val created = CreatorPlaylist(
            id = "pl_${UUID.randomUUID().toString().take(8)}",
            creatorId = targetUser,
            title = cleanTitle.take(60),
            description = description.trim().take(200),
            thumbnailUri = thumbnailUri.ifBlank { DEFAULT_COVER },
            isPublic = isPublic,
            videoCount = 0,
            videos = emptyList(),
            createdAt = now,
            updatedAt = now
        )
        val updated = listOf(created) + _playlists.value
        save(targetUser, updated)
        return Result.success(created)
    }

    fun updatePlaylist(
        userId: String,
        playlistId: String,
        title: String,
        description: String,
        thumbnailUri: String,
        isPublic: Boolean
    ): Result<Unit> {
        val cleanTitle = title.trim()
        if (cleanTitle.length < 2) {
            return Result.failure(IllegalArgumentException("Playlist name must be at least 2 characters."))
        }
        val targetUser = userId.ifBlank { activeUserId }
        val updated = _playlists.value.map { pl ->
            if (pl.id == playlistId) {
                pl.copy(
                    title = cleanTitle.take(60),
                    description = description.trim().take(200),
                    thumbnailUri = thumbnailUri.ifBlank { pl.thumbnailUri },
                    isPublic = isPublic,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                pl
            }
        }
        save(targetUser, updated)
        return Result.success(Unit)
    }

    fun deletePlaylist(userId: String, playlistId: String) {
        val targetUser = userId.ifBlank { activeUserId }
        val updated = _playlists.value.filterNot { it.id == playlistId }
        save(targetUser, updated)
    }

    fun toggleVideoInPlaylist(userId: String, playlistId: String, video: VideoItem): Boolean {
        val targetUser = userId.ifBlank { activeUserId }
        var added = false
        val updated = _playlists.value.map { pl ->
            if (pl.id != playlistId) return@map pl
            val exists = pl.videos.any { it.id == video.id }
            val nextVideos = if (exists) {
                added = false
                pl.videos.filterNot { it.id == video.id }
            } else {
                added = true
                listOf(video) + pl.videos
            }
            val nextCover = if (pl.thumbnailUri == DEFAULT_COVER && nextVideos.isNotEmpty()) {
                nextVideos.first().thumbnailUri.ifBlank { DEFAULT_COVER }
            } else {
                pl.thumbnailUri
            }
            pl.copy(
                videos = nextVideos,
                videoCount = nextVideos.size,
                thumbnailUri = nextCover,
                updatedAt = System.currentTimeMillis()
            )
        }
        save(targetUser, updated)
        return added
    }

    fun addVideoToPlaylist(userId: String, playlistId: String, video: VideoItem) {
        val targetUser = userId.ifBlank { activeUserId }
        val updated = _playlists.value.map { pl ->
            if (pl.id != playlistId) return@map pl
            if (pl.videos.any { it.id == video.id }) return@map pl
            val nextVideos = listOf(video) + pl.videos
            val nextCover = if (pl.thumbnailUri == DEFAULT_COVER && video.thumbnailUri.isNotBlank()) {
                video.thumbnailUri
            } else {
                pl.thumbnailUri
            }
            pl.copy(
                videos = nextVideos,
                videoCount = nextVideos.size,
                thumbnailUri = nextCover,
                updatedAt = System.currentTimeMillis()
            )
        }
        save(targetUser, updated)
    }

    fun removeVideoFromPlaylist(userId: String, playlistId: String, videoId: String) {
        val targetUser = userId.ifBlank { activeUserId }
        val updated = _playlists.value.map { pl ->
            if (pl.id != playlistId) return@map pl
            val nextVideos = pl.videos.filterNot { it.id == videoId }
            pl.copy(
                videos = nextVideos,
                videoCount = nextVideos.size,
                updatedAt = System.currentTimeMillis()
            )
        }
        save(targetUser, updated)
    }

    fun createPlaylistAndAddVideo(
        userId: String,
        title: String,
        video: VideoItem,
        description: String = "",
        isPublic: Boolean = true
    ): Result<CreatorPlaylist> {
        val res = createPlaylist(
            userId = userId,
            title = title,
            description = description,
            thumbnailUri = video.thumbnailUri.ifBlank { DEFAULT_COVER },
            isPublic = isPublic
        )
        res.onSuccess { pl ->
            addVideoToPlaylist(userId, pl.id, video)
        }
        return res
    }

    fun resetForTests() {
        prefs?.edit()?.clear()?.commit()
        prefs = null
        activeUserId = ""
        _playlists.value = emptyList()
    }

    private fun loadForUser(userId: String) {
        val raw = prefs?.getString("$KEY_PREFIX$userId", null)
        if (raw.isNullOrBlank()) {
            val now = System.currentTimeMillis()
            val starter = listOf(
                CreatorPlaylist(
                    id = "pl_watch_later",
                    creatorId = userId,
                    title = "Watch Later",
                    description = "Videos saved to watch anytime.",
                    thumbnailUri = DEFAULT_COVER,
                    isPublic = false,
                    videoCount = 0,
                    videos = emptyList(),
                    createdAt = now,
                    updatedAt = now
                )
            )
            save(userId, starter)
            return
        }
        val parsed = runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val vidsArr = obj.optJSONArray("videos") ?: JSONArray()
                val vids = (0 until vidsArr.length()).mapNotNull { j ->
                    vidsArr.optJSONObject(j)?.toVideoItem()
                }
                CreatorPlaylist(
                    id = obj.optString("id", "pl_$i"),
                    creatorId = obj.optString("creatorId", userId),
                    title = obj.optString("title", "Playlist"),
                    description = obj.optString("description"),
                    thumbnailUri = obj.optString("thumbnailUri", DEFAULT_COVER),
                    isPublic = obj.optBoolean("isPublic", true),
                    videoCount = vids.size,
                    videos = vids,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList())
        _playlists.value = parsed
    }

    private fun save(userId: String, list: List<CreatorPlaylist>) {
        _playlists.value = list
        val arr = JSONArray()
        list.forEach { pl ->
            val vidsArr = JSONArray()
            pl.videos.forEach { v -> vidsArr.put(v.toJson()) }
            arr.put(
                JSONObject().apply {
                    put("id", pl.id)
                    put("creatorId", pl.creatorId)
                    put("title", pl.title)
                    put("description", pl.description)
                    put("thumbnailUri", pl.thumbnailUri)
                    put("isPublic", pl.isPublic)
                    put("createdAt", pl.createdAt)
                    put("updatedAt", pl.updatedAt)
                    put("videos", vidsArr)
                }
            )
        }
        prefs?.edit()?.putString("$KEY_PREFIX$userId", arr.toString())?.apply()
    }

    private fun VideoItem.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("creatorId", creatorId)
        put("creatorName", creatorName)
        put("creatorAvatarUri", creatorAvatarUri)
        put("title", title)
        put("description", description)
        put("format", format.name)
        put("category", category.name)
        put("durationSeconds", durationSeconds)
        put("thumbnailUri", thumbnailUri)
        put("videoUri", videoUri)
        put("viewCount", viewCount)
        put("likeCount", likeCount)
        put("commentCount", commentCount)
        put("createdAt", createdAt)
    }

    private fun JSONObject.toVideoItem(): VideoItem = VideoItem(
        id = optString("id"),
        creatorId = optString("creatorId"),
        creatorName = optString("creatorName", "Creator"),
        creatorAvatarUri = optString("creatorAvatarUri", "drawable://img_avatar_aarav"),
        title = optString("title", "Saved Video"),
        description = optString("description"),
        format = runCatching { VideoFormat.valueOf(optString("format", "LONG")) }.getOrDefault(VideoFormat.LONG),
        category = runCatching { VideoCategory.valueOf(optString("category", "ENTERTAINMENT")) }.getOrDefault(VideoCategory.ENTERTAINMENT),
        durationSeconds = optLong("durationSeconds", 0L),
        fileSizeBytes = 0L,
        thumbnailUri = optString("thumbnailUri", DEFAULT_COVER),
        videoUri = optString("videoUri"),
        viewCount = optLong("viewCount", 0L),
        likeCount = optLong("likeCount", 0L),
        commentCount = optLong("commentCount", 0L),
        reportCount = 0L,
        isRemoved = false,
        removalReason = null,
        createdAt = optLong("createdAt", System.currentTimeMillis())
    )
}
