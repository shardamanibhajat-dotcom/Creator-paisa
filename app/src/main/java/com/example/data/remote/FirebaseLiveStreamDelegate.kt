package com.example.data.remote

import com.example.data.local.MediaStorage
import com.example.data.model.LiveChatMessage
import com.example.data.model.LiveStreamItem
import com.example.data.model.LiveStreamStatus
import com.example.data.model.UploadLimits
import com.example.data.model.VideoCategory
import com.example.data.remote.FirestoreMappers.toLiveChatMessage
import com.example.data.remote.FirestoreMappers.toLiveStreamItem
import com.example.data.remote.FirestoreMappers.toUserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

internal class FirebaseLiveStreamDelegate(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val mediaStorage: MediaStorage,
    private val observeBlockedIds: (String) -> Flow<Set<String>>
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User must be signed in with Google.")

    fun observeLiveStreams(): Flow<List<LiveStreamItem>> = flow {
        val currentUid = auth.currentUser?.uid
        if (currentUid == null) {
            emit(emptyList())
            return@flow
        }
        val path = "liveStreams"
        val rawFlow = db.collection("liveStreams")
            .whereIn("status", listOf(LiveStreamStatus.LIVE.name, LiveStreamStatus.ENDED.name))
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { toLiveStreamItem(it) }
                    .sortedWith(
                        compareBy<LiveStreamItem> { if (it.isLive) 0 else 1 }
                            .thenByDescending { it.startedAt }
                    )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                emit(emptyList())
            }

        emitAll(
            combine(rawFlow, observeBlockedIds(currentUid)) { list, blocked ->
                if (blocked.isEmpty()) list else list.filterNot { blocked.contains(it.hostId) }
            }
        )
    }

    fun observeLiveStreamById(streamId: String): Flow<LiveStreamItem?> = flow {
        if (streamId.isBlank() || auth.currentUser == null) {
            emit(null)
            return@flow
        }
        val path = "liveStreams/$streamId"
        val docFlow = db.document(path)
            .snapshots()
            .map { toLiveStreamItem(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                }
                emit(null)
            }
        emitAll(docFlow)
    }

    fun observeLiveChat(streamId: String): Flow<List<LiveChatMessage>> {
        if (streamId.isBlank() || auth.currentUser == null) return flowOf(emptyList())
        val path = "liveStreams/$streamId/chat"
        return db.collection("liveStreams").document(streamId)
            .collection("chat")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limitToLast(150)
            .snapshots()
            .map { snap -> snap.documents.mapNotNull { toLiveChatMessage(it) } }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                emit(emptyList())
            }
    }

    suspend fun startLiveStream(
        hostId: String,
        title: String,
        description: String,
        category: VideoCategory,
        thumbnailUri: String,
        streamUrl: String,
        useCameraPreview: Boolean
    ): Result<String> {
        val streamId = "live_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val streamRef = db.collection("liveStreams").document(streamId)
        return try {
            val uid = requireUid()
            if (uid != hostId) return Result.failure(SecurityException("Sign in mismatch."))
            val cleanTitle = title.trim()
            if (cleanTitle.length < 3 || cleanTitle.length > 120) {
                return Result.failure(IllegalArgumentException("Live stream title must be 3-120 characters."))
            }
            val cleanStreamUrl = streamUrl.trim().ifBlank { DEFAULT_LIVE_STREAM_URL }.take(1000)
            val userSnap = db.collection("users").document(uid).get().await()
            val host = toUserProfile(userSnap)
                ?: return Result.failure(IllegalStateException("Creator profile not found."))
            if (host.isSuspended) {
                return Result.failure(IllegalStateException("Suspended accounts cannot broadcast live."))
            }
            if (!host.isApprovedUploader) {
                return Result.failure(SecurityException("Only approved creators can start a live stream."))
            }

            val resolvedThumb = if (thumbnailUri.isBlank() || thumbnailUri.startsWith("drawable://")) {
                thumbnailUri.ifBlank { host.avatarUri.ifBlank { "drawable://img_banner_studio" } }
            } else {
                mediaStorage.storeImageMedia(thumbnailUri).getOrElse {
                    "drawable://img_banner_studio"
                }
            }

            val payload = mapOf(
                "hostId" to uid,
                "hostName" to host.displayName.ifBlank { host.username }.take(80),
                "hostAvatarUri" to host.avatarUri.take(1000),
                "title" to cleanTitle,
                "description" to description.trim().take(1000),
                "category" to category.name,
                "thumbnailUri" to resolvedThumb.take(1000),
                "streamUrl" to cleanStreamUrl,
                "status" to LiveStreamStatus.LIVE.name,
                "viewerCount" to 0L,
                "likeCount" to 0L,
                "chatCount" to 0L,
                "useCameraPreview" to useCameraPreview,
                "startedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            streamRef.set(payload).await()
            Result.success(streamId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, streamRef.path)
            Result.failure(e)
        }
    }

    suspend fun endLiveStream(hostId: String, streamId: String): Result<Unit> {
        val streamRef = db.collection("liveStreams").document(streamId)
        return try {
            val uid = requireUid()
            if (uid != hostId) return Result.failure(SecurityException("Only the host can end this stream."))
            val snap = streamRef.get().await()
            val stream = toLiveStreamItem(snap)
                ?: return Result.failure(IllegalArgumentException("Live stream not found."))
            if (stream.hostId != uid) {
                return Result.failure(SecurityException("Only the broadcast host can end this live stream."))
            }
            if (!stream.isLive) {
                return Result.success(Unit)
            }
            streamRef.update(
                mapOf(
                    "status" to LiveStreamStatus.ENDED.name,
                    "viewerCount" to 0L,
                    "endedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, streamRef.path)
            Result.failure(e)
        }
    }

    suspend fun joinLiveStream(streamId: String, userId: String): Result<Unit> {
        val streamRef = db.collection("liveStreams").document(streamId)
        return try {
            val uid = requireUid()
            if (uid != userId) return Result.failure(SecurityException("Sign in mismatch."))
            val viewerRef = streamRef.collection("viewers").document(uid)
            db.runTransaction { tx ->
                val sSnap = tx.get(streamRef)
                val vSnap = tx.get(viewerRef)
                if (!sSnap.exists() || sSnap.getString("status") != LiveStreamStatus.LIVE.name) {
                    return@runTransaction
                }
                if (vSnap.exists()) return@runTransaction
                val currentViewers = (sSnap.getLong("viewerCount") ?: 0L).coerceAtLeast(0L)
                tx.set(
                    viewerRef,
                    mapOf(
                        "streamId" to streamId,
                        "userId" to uid,
                        "joinedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    streamRef,
                    mapOf(
                        "viewerCount" to currentViewers + 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, streamRef.path)
            Result.failure(e)
        }
    }

    suspend fun leaveLiveStream(streamId: String, userId: String): Result<Unit> {
        val streamRef = db.collection("liveStreams").document(streamId)
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            if (uid != userId) return Result.success(Unit)
            val viewerRef = streamRef.collection("viewers").document(uid)
            db.runTransaction { tx ->
                val sSnap = tx.get(streamRef)
                val vSnap = tx.get(viewerRef)
                if (!vSnap.exists()) return@runTransaction
                tx.delete(viewerRef)
                if (sSnap.exists() && sSnap.getString("status") == LiveStreamStatus.LIVE.name) {
                    val currentViewers = (sSnap.getLong("viewerCount") ?: 0L).coerceAtLeast(1L)
                    tx.update(
                        streamRef,
                        mapOf(
                            "viewerCount" to (currentViewers - 1L).coerceAtLeast(0L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    suspend fun sendLiveLike(streamId: String, userId: String): Result<Unit> {
        val streamRef = db.collection("liveStreams").document(streamId)
        return try {
            val uid = requireUid()
            if (uid != userId) return Result.failure(SecurityException("Sign in mismatch."))
            db.runTransaction { tx ->
                val sSnap = tx.get(streamRef)
                if (!sSnap.exists() || sSnap.getString("status") != LiveStreamStatus.LIVE.name) {
                    throw IllegalStateException("This live stream has ended.")
                }
                val currentLikes = (sSnap.getLong("likeCount") ?: 0L).coerceAtLeast(0L)
                tx.update(
                    streamRef,
                    mapOf(
                        "likeCount" to currentLikes + 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, streamRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendLiveChatMessage(streamId: String, userId: String, text: String): Result<Unit> {
        val cleanText = text.trim()
        if (cleanText.isBlank()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty."))
        }
        if (cleanText.length > UploadLimits.MAX_LIVE_CHAT_LENGTH) {
            return Result.failure(
                IllegalArgumentException("Live chat messages cannot exceed ${UploadLimits.MAX_LIVE_CHAT_LENGTH} characters.")
            )
        }
        val streamRef = db.collection("liveStreams").document(streamId)
        val msgId = "lmsg_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val msgRef = streamRef.collection("chat").document(msgId)
        return try {
            val uid = requireUid()
            if (uid != userId) return Result.failure(SecurityException("Sign in mismatch."))
            val userSnap = db.collection("users").document(uid).get().await()
            val sender = toUserProfile(userSnap)
                ?: return Result.failure(IllegalStateException("User profile not found."))
            if (sender.isSuspended) {
                return Result.failure(IllegalStateException("Suspended accounts cannot chat."))
            }

            db.runTransaction { tx ->
                val sSnap = tx.get(streamRef)
                if (!sSnap.exists() || sSnap.getString("status") != LiveStreamStatus.LIVE.name) {
                    throw IllegalStateException("Live chat is closed because the stream ended.")
                }
                val hostId = sSnap.getString("hostId").orEmpty()
                val currentCount = (sSnap.getLong("chatCount") ?: 0L).coerceAtLeast(0L)
                tx.set(
                    msgRef,
                    mapOf(
                        "streamId" to streamId,
                        "userId" to uid,
                        "username" to sender.displayName.ifBlank { sender.username }.take(80),
                        "avatarUri" to sender.avatarUri.take(1000),
                        "text" to cleanText,
                        "isHostMessage" to (hostId == uid),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    streamRef,
                    mapOf(
                        "chatCount" to currentCount + 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, msgRef.path)
            Result.failure(e)
        }
    }

    companion object {
        const val DEFAULT_LIVE_STREAM_URL =
            "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8"
    }
}
