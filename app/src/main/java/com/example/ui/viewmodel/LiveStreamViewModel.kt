package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.LiveChatMessage
import com.example.data.model.LiveStreamItem
import com.example.data.model.VideoCategory
import com.example.data.repository.CreatorPaisaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LiveStreamFeedFilter {
    ALL,
    LIVE_NOW,
    REPLAYS
}

data class LiveStreamHubUiState(
    val isLoading: Boolean = true,
    val filter: LiveStreamFeedFilter = LiveStreamFeedFilter.ALL,
    val selectedCategory: VideoCategory = VideoCategory.ALL,
    val liveNow: List<LiveStreamItem> = emptyList(),
    val replays: List<LiveStreamItem> = emptyList()
) {
    val activeCount: Int get() = liveNow.size
}

class LiveStreamHubViewModel(
    private val repository: CreatorPaisaRepository
) : ViewModel() {

    private val filterFlow = MutableStateFlow(LiveStreamFeedFilter.ALL)
    private val categoryFlow = MutableStateFlow(VideoCategory.ALL)

    val allStreams: StateFlow<List<LiveStreamItem>> = repository.observeLiveStreams()
        .catchFirestoreErrors("LiveStreamHubVM", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<LiveStreamHubUiState> = combine(
        repository.observeLiveStreams().catchFirestoreErrors("LiveStreamHubVM", emptyList()),
        filterFlow,
        categoryFlow
    ) { streams, filter, category ->
        val categoryFiltered = if (category == VideoCategory.ALL) {
            streams
        } else {
            streams.filter { it.category == category }
        }
        val live = when (filter) {
            LiveStreamFeedFilter.REPLAYS -> emptyList()
            else -> categoryFiltered.filter { it.isLive }
        }
        val replays = when (filter) {
            LiveStreamFeedFilter.LIVE_NOW -> emptyList()
            else -> categoryFiltered.filter { !it.isLive }
        }
        LiveStreamHubUiState(
            isLoading = false,
            filter = filter,
            selectedCategory = category,
            liveNow = live,
            replays = replays
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LiveStreamHubUiState())

    fun setFilter(filter: LiveStreamFeedFilter) {
        filterFlow.value = filter
    }

    fun setCategory(category: VideoCategory) {
        categoryFlow.value = category
    }

    class Factory(
        private val repository: CreatorPaisaRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LiveStreamHubViewModel(repository) as T
        }
    }
}

data class GoLiveUiState(
    val activeStreamId: String? = null,
    val activeStream: LiveStreamItem? = null,
    val chatMessages: List<LiveChatMessage> = emptyList(),
    val isStarting: Boolean = false,
    val isEnding: Boolean = false,
    val endedStreamId: String? = null,
    val errorMessage: String? = null
)

class GoLiveViewModel(
    private val hostId: String,
    private val repository: CreatorPaisaRepository
) : ViewModel() {

    private val activeStreamIdFlow = MutableStateFlow<String?>(null)
    private val isStartingFlow = MutableStateFlow(false)
    private val isEndingFlow = MutableStateFlow(false)
    private val endedStreamIdFlow = MutableStateFlow<String?>(null)
    private val errorMessageFlow = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val activeStreamFlow: Flow<LiveStreamItem?> = activeStreamIdFlow.flatMapLatest { id ->
        if (id.isNullOrBlank()) flowOf(null) else {
            repository.observeLiveStreamById(id).catchFirestoreErrors("GoLiveVM", null)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val chatFlow: Flow<List<LiveChatMessage>> = activeStreamIdFlow.flatMapLatest { id ->
        if (id.isNullOrBlank()) flowOf(emptyList()) else {
            repository.observeLiveChat(id).catchFirestoreErrors("GoLiveVM", emptyList())
        }
    }

    private val metaStateFlow = combine(
        isStartingFlow,
        isEndingFlow,
        endedStreamIdFlow,
        errorMessageFlow
    ) { starting, ending, endedId, err ->
        MetaFlags(starting, ending, endedId, err)
    }

    val uiState: StateFlow<GoLiveUiState> = combine(
        activeStreamIdFlow,
        activeStreamFlow,
        chatFlow,
        metaStateFlow
    ) { streamId, stream, chat, flags ->
        GoLiveUiState(
            activeStreamId = streamId,
            activeStream = stream,
            chatMessages = chat,
            isStarting = flags.isStarting,
            isEnding = flags.isEnding,
            endedStreamId = flags.endedStreamId,
            errorMessage = flags.errorMessage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoLiveUiState())

    fun startBroadcast(
        title: String,
        description: String,
        category: VideoCategory,
        thumbnailUri: String,
        streamUrl: String,
        useCameraPreview: Boolean
    ) {
        if (isStartingFlow.value) return
        viewModelScope.launch {
            isStartingFlow.value = true
            errorMessageFlow.value = null
            val res = repository.startLiveStream(
                hostId = hostId,
                title = title,
                description = description,
                category = category,
                thumbnailUri = thumbnailUri,
                streamUrl = streamUrl,
                useCameraPreview = useCameraPreview
            )
            res.onSuccess { streamId ->
                activeStreamIdFlow.value = streamId
            }.onFailure { err ->
                errorMessageFlow.value = err.message ?: "Unable to start live stream."
            }
            isStartingFlow.value = false
        }
    }

    fun sendHostChatMessage(text: String, onSent: () -> Unit = {}) {
        val streamId = activeStreamIdFlow.value ?: return
        viewModelScope.launch {
            val res = repository.sendLiveChatMessage(streamId, hostId, text)
            res.onSuccess { onSent() }
                .onFailure { err ->
                    errorMessageFlow.value = err.message ?: "Could not send live chat message."
                }
        }
    }

    fun endBroadcast() {
        val streamId = activeStreamIdFlow.value ?: return
        if (isEndingFlow.value) return
        viewModelScope.launch {
            isEndingFlow.value = true
            val res = repository.endLiveStream(hostId, streamId)
            res.onSuccess {
                endedStreamIdFlow.value = streamId
                activeStreamIdFlow.value = null
            }.onFailure { err ->
                errorMessageFlow.value = err.message ?: "Could not end live stream."
            }
            isEndingFlow.value = false
        }
    }

    fun clearError() {
        errorMessageFlow.value = null
    }

    fun clearEndedFlag() {
        endedStreamIdFlow.value = null
    }

    private data class MetaFlags(
        val isStarting: Boolean,
        val isEnding: Boolean,
        val endedStreamId: String?,
        val errorMessage: String?
    )

    class Factory(
        private val hostId: String,
        private val repository: CreatorPaisaRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GoLiveViewModel(hostId, repository) as T
        }
    }
}

data class LiveRoomUiState(
    val isLoading: Boolean = true,
    val stream: LiveStreamItem? = null,
    val chatMessages: List<LiveChatMessage> = emptyList(),
    val isFollowingHost: Boolean = false
)

class LiveRoomViewModel(
    private val streamId: String,
    private val currentUserId: String,
    private val repository: CreatorPaisaRepository
) : ViewModel() {

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()

    private val streamFlow: Flow<LiveStreamItem?> = repository.observeLiveStreamById(streamId)
        .catchFirestoreErrors("LiveRoomVM", null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val isFollowingHostFlow: Flow<Boolean> = streamFlow.flatMapLatest { stream ->
        val hostId = stream?.hostId
        if (hostId.isNullOrBlank() || hostId == currentUserId) {
            flowOf(false)
        } else {
            repository.observeIsSubscribed(hostId, currentUserId)
                .catchFirestoreErrors("LiveRoomVM", false)
        }
    }

    val uiState: StateFlow<LiveRoomUiState> = combine(
        streamFlow,
        repository.observeLiveChat(streamId).catchFirestoreErrors("LiveRoomVM", emptyList()),
        isFollowingHostFlow
    ) { stream, chat, following ->
        LiveRoomUiState(
            isLoading = false,
            stream = stream,
            chatMessages = chat,
            isFollowingHost = following
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LiveRoomUiState())

    fun joinRoom() {
        viewModelScope.launch {
            repository.joinLiveStream(streamId, currentUserId)
        }
    }

    fun leaveRoom() {
        viewModelScope.launch {
            repository.leaveLiveStream(streamId, currentUserId)
        }
    }

    fun sendLike() {
        viewModelScope.launch {
            repository.sendLiveLike(streamId, currentUserId).onFailure { err ->
                _feedback.value = err.message ?: "Unable to react."
            }
        }
    }

    fun sendChatMessage(text: String, onSent: () -> Unit = {}) {
        viewModelScope.launch {
            repository.sendLiveChatMessage(streamId, currentUserId, text)
                .onSuccess { onSent() }
                .onFailure { err ->
                    _feedback.value = err.message ?: "Unable to send message."
                }
        }
    }

    fun toggleFollowHost() {
        val hostId = uiState.value.stream?.hostId ?: return
        if (hostId == currentUserId) return
        viewModelScope.launch {
            repository.toggleSubscription(hostId, currentUserId).onFailure { err ->
                _feedback.value = err.message ?: "Could not update follow status."
            }
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    class Factory(
        private val streamId: String,
        private val currentUserId: String,
        private val repository: CreatorPaisaRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LiveRoomViewModel(streamId, currentUserId, repository) as T
        }
    }
}
