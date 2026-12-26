package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VideoFormat
import com.example.data.model.VideoItem
import com.example.data.remote.FirebaseCreatorPaisaRepository
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.authStateFlow
import com.example.data.remote.signOutWithCredentialManager
import com.example.data.repository.CreatorPaisaRepository
import com.example.localization.LocalAppStrings
import com.example.localization.stringsFor
import com.example.ui.navigation.AdminRoute
import com.example.ui.navigation.ChannelRoute
import com.example.ui.navigation.CreatorDashboardRoute
import com.example.ui.navigation.CreatorStudioRoute
import com.example.ui.navigation.GoLiveRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.LibraryRoute
import com.example.ui.navigation.LiveRoomRoute
import com.example.ui.navigation.LiveStreamsRoute
import com.example.ui.navigation.NetworkRoute
import com.example.ui.navigation.NotificationsRoute
import com.example.ui.navigation.PlayerRoute
import com.example.ui.navigation.ProfileRoute
import com.example.ui.navigation.SearchRoute
import com.example.ui.navigation.SetupGuideRoute
import com.example.ui.navigation.ShortsRoute
import com.example.ui.navigation.UploadRoute
import com.example.ui.navigation.VideoFeedRoute
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChannelScreen
import com.example.ui.screens.CreatorDashboardScreen
import com.example.ui.screens.CreatorStudioScreen
import com.example.ui.screens.GoLiveScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.LiveStreamsScreen
import com.example.ui.screens.NetworkScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SetupGuideScreen
import com.example.ui.screens.ShortsFeedScreen
import com.example.ui.screens.VideoFeedScreen
import com.example.ui.screens.VideoUploadScreen
import com.example.ads.AdMobMonetizationManager
import com.example.ads.CreatorPaisaAdMob
import com.example.data.local.SampleShowcaseStore
import com.example.data.local.SubscriptionManager
import com.example.data.local.UserPlaylistStore
import com.example.media.ExoPlayerFactory
import com.example.data.model.parseTagsInput
import com.example.ui.screens.creation.CreationFlowHost
import com.example.ui.screens.creation.CreationStage
import com.example.ui.components.AdMobBannerSlot
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.NotificationCenterSheet
import com.example.ui.components.SaveToPlaylistDialog
import com.example.ui.components.SubscriptionPlansSheet
import com.example.ui.components.VideoUploadBottomSheet
import com.example.ui.components.YouTubeBrandHeader
import com.example.ui.components.YouTubeCreateSheetOverlay
import com.example.ui.components.YouTubeShortsVectorIcon
import com.example.ui.theme.CreatorPaisaTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.ChannelViewModel
import com.example.ui.viewmodel.CreatorStudioViewModel
import com.example.ui.viewmodel.FeedViewModel
import com.example.ui.viewmodel.GoLiveViewModel
import com.example.ui.viewmodel.LiveRoomViewModel
import com.example.ui.viewmodel.LiveStreamHubViewModel
import com.example.ui.viewmodel.NotificationsViewModel
import com.example.ui.viewmodel.PlayerViewModel
import com.example.ui.viewmodel.SearchViewModel
import com.example.ui.viewmodel.UploadViewModel
import com.example.ui.viewmodel.VideoFeedViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AdMobMonetizationManager.initialize(applicationContext)
        SampleShowcaseStore.init(applicationContext)
        SubscriptionManager.init(applicationContext)
        UserPlaylistStore.init(applicationContext)

        val repository = FirebaseCreatorPaisaRepository(applicationContext)

        setContent {
            CreatorPaisaApp(repository = repository)
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private data class BottomTabItem(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun CreatorPaisaApp(repository: CreatorPaisaRepository) {
    val isFirebaseCloudMode = repository is FirebaseCreatorPaisaRepository
    val appViewModel: AppViewModel = viewModel(factory = AppViewModel.Factory(repository))
    val currentUser by appViewModel.currentUser.collectAsStateWithLifecycle()
    val currentLanguage by appViewModel.appLanguage.collectAsStateWithLifecycle()
    val isDarkTheme by appViewModel.isDarkTheme.collectAsStateWithLifecycle()
    val authState by appViewModel.authState.collectAsStateWithLifecycle()
    val statusBanner by appViewModel.statusBanner.collectAsStateWithLifecycle()
    val unreadNotificationCount by appViewModel.unreadNotificationCount.collectAsStateWithLifecycle()

    val localizedStrings = remember(currentLanguage) { stringsFor(currentLanguage) }

    CompositionLocalProvider(LocalAppStrings provides localizedStrings) {
        CreatorPaisaTheme(darkTheme = isDarkTheme) {
            if (isFirebaseCloudMode) {
                val context = LocalContext.current
                val coroutineScope = rememberCoroutineScope()
                val credentialManager = remember(context) { CredentialManager.create(context) }
                val authFlow = remember { Firebase.auth.authStateFlow() }
                val firebaseUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
                var autoSignInAttempted by rememberSaveable { mutableStateOf(false) }

                LaunchedEffect(firebaseUser) {
                    if (firebaseUser == null && !autoSignInAttempted) {
                        autoSignInAttempted = true
                        attemptAutoSignIn(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = { appViewModel.clearAuthError() },
                            onUnauthenticated = {},
                            scope = coroutineScope
                        )
                    }
                }

                val fbUser = firebaseUser
                if (fbUser == null) {
                    AuthScreen(
                        authState = authState,
                        currentLanguage = currentLanguage,
                        onToggleLanguage = { appViewModel.toggleLanguage() },
                        onLogin = { email, password -> appViewModel.login(email, password) },
                        onSignUp = { email, username, password, bio, avatar ->
                            appViewModel.signUp(email, username, password, bio, avatar)
                        },
                        onClearError = { appViewModel.clearAuthError() },
                        isFirebaseCloudMode = true,
                        onGoogleSignInSuccess = { appViewModel.clearAuthError() },
                        onGoogleSignInError = { msg -> appViewModel.setAuthError(msg) },
                        onForgotPassword = { email, cb -> appViewModel.sendPasswordReset(email, cb) },
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { appViewModel.toggleTheme() }
                    )
                } else {
                    key(fbUser.uid) {
                        val user = currentUser
                        when {
                            user == null -> {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.background)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(14.dp),
                                        modifier = Modifier.padding(24.dp)
                                    ) {
                                        YouTubeBrandHeader(iconWidth = 42.dp)
                                        CircularProgressIndicator(color = Color(0xFFFF0000))
                                        Text(
                                            text = "Loading your channel...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            user.isSuspended -> {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.background)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.padding(24.dp)
                                    ) {
                                        Text(
                                            text = "Account Suspended",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        Text(
                                            text = "This account has been suspended by moderation.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = {
                                                signOutWithCredentialManager(
                                                    credentialManager = credentialManager,
                                                    scope = coroutineScope,
                                                    onSignOutComplete = { appViewModel.logout() }
                                                )
                                            }
                                        ) {
                                            Text(localizedStrings.logout)
                                        }
                                    }
                                }
                            }
                            else -> {
                                MainAuthenticatedShell(
                                    currentUser = user,
                                    unreadNotificationCount = unreadNotificationCount,
                                    repository = repository,
                                    appViewModel = appViewModel,
                                    statusBanner = statusBanner,
                                    onSignOut = {
                                        signOutWithCredentialManager(
                                            credentialManager = credentialManager,
                                            scope = coroutineScope,
                                            onSignOutComplete = { appViewModel.logout() }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                val user = currentUser
                if (user == null) {
                    AuthScreen(
                        authState = authState,
                        currentLanguage = currentLanguage,
                        onToggleLanguage = { appViewModel.toggleLanguage() },
                        onLogin = { email, password -> appViewModel.login(email, password) },
                        onSignUp = { email, username, password, bio, avatar ->
                            appViewModel.signUp(email, username, password, bio, avatar)
                        },
                        onClearError = { appViewModel.clearAuthError() },
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { appViewModel.toggleTheme() }
                    )
                } else {
                    key(user.id) {
                        MainAuthenticatedShell(
                            currentUser = user,
                            unreadNotificationCount = unreadNotificationCount,
                            repository = repository,
                            appViewModel = appViewModel,
                            statusBanner = statusBanner,
                            onSignOut = { appViewModel.logout() }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainAuthenticatedShell(
    currentUser: UserProfile,
    unreadNotificationCount: Int,
    repository: CreatorPaisaRepository,
    appViewModel: AppViewModel,
    statusBanner: String?,
    onSignOut: () -> Unit
) {
    val strings = LocalAppStrings.current
    val navController = rememberNavController()
    val currentLanguage by appViewModel.appLanguage.collectAsStateWithLifecycle()
    val isDarkTheme by appViewModel.isDarkTheme.collectAsStateWithLifecycle()

    val feedViewModel: FeedViewModel = viewModel(
        key = "feed_${currentUser.id}",
        factory = FeedViewModel.Factory(repository)
    )
    val feedState by feedViewModel.uiState.collectAsStateWithLifecycle()
    val creators by feedViewModel.creators.collectAsStateWithLifecycle()
    val feedMessage by feedViewModel.actionMessage.collectAsStateWithLifecycle()
    val subscribedCreators by appViewModel.subscribedCreators.collectAsStateWithLifecycle()
    val followedCreatorIds = remember(subscribedCreators) {
        subscribedCreators.map { it.id }.toSet()
    }
    val liveStreamHubViewModel: LiveStreamHubViewModel = viewModel(
        key = "live_hub_${currentUser.id}",
        factory = LiveStreamHubViewModel.Factory(repository)
    )
    val liveStreamHubState by liveStreamHubViewModel.uiState.collectAsStateWithLifecycle()
    val allLiveStreams by liveStreamHubViewModel.allStreams.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            snackbarHostState.showSnackbar(statusBanner)
            appViewModel.clearStatusBanner()
        }
    }
    LaunchedEffect(feedMessage) {
        if (feedMessage != null) {
            snackbarHostState.showSnackbar(feedMessage!!)
            feedViewModel.clearMessage()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val topLevelTabs = remember(strings) {
        listOf(
            BottomTabItem(HomeRoute, strings.tabHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            BottomTabItem(ShortsRoute, strings.tabShorts, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_shorts"),
            BottomTabItem(UploadRoute, "Create", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline, "nav_upload"),
            BottomTabItem(LibraryRoute, "Library", Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary, "nav_library"),
            BottomTabItem(ProfileRoute, "You", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    val showChrome = currentDestination?.let { dest ->
        dest.hasRoute<HomeRoute>() ||
            dest.hasRoute<ShortsRoute>() ||
            dest.hasRoute<UploadRoute>() ||
            dest.hasRoute<NetworkRoute>() ||
            dest.hasRoute<LibraryRoute>() ||
            dest.hasRoute<ProfileRoute>()
    } ?: true

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val uploadViewModel: UploadViewModel = viewModel(
        key = "upload_${currentUser.id}",
        factory = UploadViewModel.Factory(currentUser.id, repository)
    )
    val dailyUploadCount by uploadViewModel.dailyUploadCount.collectAsStateWithLifecycle()
    val uploadProgressState by uploadViewModel.progressState.collectAsStateWithLifecycle()
    val adMobBannerState by CreatorPaisaAdMob.controller.state.collectAsStateWithLifecycle()
    val adMobMonetizationState by AdMobMonetizationManager.state.collectAsStateWithLifecycle()
    val shellContext = LocalContext.current
    val hostActivity = remember(shellContext) { shellContext.findActivity() }
    val shellScope = rememberCoroutineScope()

    LaunchedEffect(shellContext, currentUser.id) {
        val appContext = shellContext.applicationContext
        AdMobMonetizationManager.initialize(appContext)
        SampleShowcaseStore.init(appContext)
        SubscriptionManager.init(appContext, currentUser.id)
        UserPlaylistStore.init(appContext, currentUser.id)
        ExoPlayerFactory.preWarmCache(appContext)
    }

    val subscriptionState by SubscriptionManager.state.collectAsStateWithLifecycle()
    val isAdFreeActive = subscriptionState.isAdFreeActive
    val userPlaylists by UserPlaylistStore.playlists.collectAsStateWithLifecycle()
    val isFirebaseCloudMode = repository is FirebaseCreatorPaisaRepository
    val showcaseSnapshot by SampleShowcaseStore.state.collectAsStateWithLifecycle()
    val cloudNotificationsFlow = remember(currentUser.id) {
        repository.observeNotificationsForUser(currentUser.id, currentUser.id)
    }
    val cloudNotifications by cloudNotificationsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val effectiveNotifications = remember(cloudNotifications, showcaseSnapshot, isFirebaseCloudMode) {
        if (isFirebaseCloudMode) {
            (cloudNotifications + SampleShowcaseStore.getNotifications(showcaseSnapshot))
                .distinctBy { it.id }
                .sortedByDescending { it.createdAt }
        } else {
            cloudNotifications
        }
    }
    val effectiveUnreadCount = remember(unreadNotificationCount, showcaseSnapshot, isFirebaseCloudMode) {
        unreadNotificationCount + if (isFirebaseCloudMode) {
            SampleShowcaseStore.getUnreadNotificationCount(showcaseSnapshot)
        } else {
            0
        }
    }
    val effectiveFollowedCreatorIds = remember(followedCreatorIds, showcaseSnapshot, isFirebaseCloudMode) {
        if (isFirebaseCloudMode) {
            followedCreatorIds + showcaseSnapshot.subscribedCreatorIds
        } else {
            followedCreatorIds
        }
    }
    val effectiveFeedState = remember(feedState, showcaseSnapshot, isFirebaseCloudMode) {
        if (!isFirebaseCloudMode) {
            feedState
        } else {
            val sampleHome = SampleShowcaseStore.getHomeVideos(showcaseSnapshot)
            val sampleShorts = SampleShowcaseStore.getShorts(showcaseSnapshot)
            val mergedLong = (feedState.longVideos + sampleHome).distinctBy { it.id }
            val mergedShorts = (feedState.shorts + sampleShorts).distinctBy { it.id }
            val mergedAll = (feedState.allMatchingVideos + sampleHome + sampleShorts).distinctBy { it.id }
            feedState.copy(
                isLoading = false,
                longVideos = mergedLong,
                shorts = mergedShorts,
                allMatchingVideos = mergedAll
            )
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 720.dp
        var showTopOverflowMenu by remember { mutableStateOf(false) }
        var showUploadBottomSheet by rememberSaveable { mutableStateOf(false) }
        var showYouTubeCreateSheet by rememberSaveable { mutableStateOf(false) }
        var showCreationFlow by rememberSaveable { mutableStateOf(false) }
        var creationInitialStage by rememberSaveable { mutableStateOf(CreationStage.RECORDER) }
        var showVoiceSearchDialog by rememberSaveable { mutableStateOf(false) }
        var showHomeInlineSearch by rememberSaveable { mutableStateOf(false) }
        var showNotificationCenter by rememberSaveable { mutableStateOf(false) }
        var showSubscriptionSheet by rememberSaveable { mutableStateOf(false) }
        var saveToPlaylistTargetVideo by remember { mutableStateOf<VideoItem?>(null) }
        var voiceQueryText by rememberSaveable { mutableStateOf("") }
        var preferredUploadFormat by rememberSaveable { mutableStateOf<VideoFormat?>(null) }

        BackHandler(enabled = showYouTubeCreateSheet) {
            showYouTubeCreateSheet = false
        }

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (showChrome && !showCreationFlow) {
                    TopAppBar(
                        title = {
                            YouTubeBrandHeader(iconWidth = 30.dp)
                        },
                        actions = {
                            // Green voice / mic pill button
                            Surface(
                                onClick = { showVoiceSearchDialog = true },
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF16A34A),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .padding(end = 4.dp)
                                    .testTag("voice_mic_pill_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Voice search",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Voice",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            NotificationBellButton(
                                unreadCount = effectiveUnreadCount,
                                onClick = {
                                    showNotificationCenter = true
                                    if (isFirebaseCloudMode) {
                                        SampleShowcaseStore.markAllNotificationsRead()
                                    }
                                    if (unreadNotificationCount > 0) {
                                        shellScope.launch {
                                            repository.markAllNotificationsRead(currentUser.id)
                                        }
                                    }
                                }
                            )
                            IconButton(
                                onClick = {
                                    val onHome = currentDestination?.hasRoute<HomeRoute>() == true
                                    if (onHome) {
                                        showHomeInlineSearch = !showHomeInlineSearch
                                    } else {
                                        showHomeInlineSearch = true
                                        navigateTopLevel(HomeRoute)
                                    }
                                },
                                modifier = Modifier.testTag("open_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = strings.searchVideosTitle,
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { showTopOverflowMenu = true },
                                    modifier = Modifier.testTag("top_bar_more_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "More options"
                                    )
                                }
                                DropdownMenu(
                                    expanded = showTopOverflowMenu,
                                    onDismissRequest = { showTopOverflowMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Analytics Dashboard") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Analytics,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        onClick = {
                                            showTopOverflowMenu = false
                                            navController.navigate(CreatorDashboardRoute)
                                        },
                                        modifier = Modifier.testTag("open_dashboard_menu_item")
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.liveStreamsTitle) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.LiveTv,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        },
                                        onClick = {
                                            showTopOverflowMenu = false
                                            navController.navigate(LiveStreamsRoute)
                                        },
                                        modifier = Modifier.testTag("open_live_streams_menu_item")
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.goLiveAction) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.RadioButtonChecked,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        },
                                        onClick = {
                                            showTopOverflowMenu = false
                                            navController.navigate(GoLiveRoute)
                                        },
                                        modifier = Modifier.testTag("go_live_menu_item")
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.videoFeedTitle) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.OndemandVideo,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        onClick = {
                                            showTopOverflowMenu = false
                                            navController.navigate(VideoFeedRoute)
                                        },
                                        modifier = Modifier.testTag("open_video_feed_menu_item")
                                    )
                                    if (currentUser.role == UserRole.ADMIN) {
                                        DropdownMenuItem(
                                            text = { Text(strings.adminPanelTitle) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.AdminPanelSettings,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.secondary
                                                )
                                            },
                                            onClick = {
                                                showTopOverflowMenu = false
                                                navController.navigate(AdminRoute)
                                            },
                                            modifier = Modifier.testTag("open_admin_button")
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (isDarkTheme) strings.lightModeLabel else strings.darkModeLabel
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                        },
                                        onClick = {
                                            showTopOverflowMenu = false
                                            appViewModel.toggleTheme()
                                        },
                                        modifier = Modifier.testTag("top_bar_theme_toggle_item")
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (isAdFreeActive) "Ad-Free Active" else "Ad-Free Plan (₹99/mo)"
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.WorkspacePremium,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                        },
                                        onClick = {
                                            showTopOverflowMenu = false
                                            showSubscriptionSheet = true
                                        },
                                        modifier = Modifier.testTag("top_bar_subscription_menu_item")
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.setupGuideTitle) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.SettingsSuggest,
                                                contentDescription = null
                                            )
                                        },
                                        onClick = {
                                            showTopOverflowMenu = false
                                            navController.navigate(SetupGuideRoute)
                                        },
                                        modifier = Modifier.testTag("open_setup_guide_button")
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        modifier = Modifier.testTag("main_top_app_bar")
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            },
            bottomBar = {
                if (showChrome && !showCreationFlow) {
                    val isShortsSelected = currentDestination?.hierarchy?.any {
                        it.hasRoute(ShortsRoute::class)
                    } == true
                    val navContainerColor = if (isShortsSelected && !showYouTubeCreateSheet) {
                        Color.Black
                    } else {
                        MaterialTheme.colorScheme.background
                    }
                    val navActiveContentColor = if (isShortsSelected && !showYouTubeCreateSheet) {
                        Color.White
                    } else {
                        MaterialTheme.colorScheme.onBackground
                    }
                    val navInactiveContentColor = if (isShortsSelected && !showYouTubeCreateSheet) {
                        Color.White.copy(alpha = 0.68f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (useNavigationRail) {
                                    Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        AdMobBannerSlot(
                            bannerState = adMobBannerState,
                            containerColor = navContainerColor,
                            adFreeActive = isAdFreeActive,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!useNavigationRail) {
                            HorizontalDivider(
                                color = if (isShortsSelected && !showYouTubeCreateSheet) {
                                    Color.White.copy(alpha = 0.14f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            )
                            NavigationBar(
                                containerColor = navContainerColor,
                                contentColor = navActiveContentColor,
                                tonalElevation = 0.dp
                            ) {
                                topLevelTabs.forEach { tab ->
                                    val selected = currentDestination?.hierarchy?.any {
                                        it.hasRoute(tab.route::class)
                                    } == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (tab.route == UploadRoute) {
                                                uploadViewModel.refreshQuota()
                                                uploadViewModel.resetState()
                                                preferredUploadFormat = VideoFormat.SHORT
                                                creationInitialStage = CreationStage.RECORDER
                                                showYouTubeCreateSheet = false
                                                showCreationFlow = true
                                            } else {
                                                showYouTubeCreateSheet = false
                                                navigateTopLevel(tab.route)
                                            }
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = navActiveContentColor,
                                            selectedTextColor = navActiveContentColor,
                                            unselectedIconColor = navInactiveContentColor,
                                            unselectedTextColor = navInactiveContentColor,
                                            indicatorColor = Color.Transparent
                                        ),
                                        icon = {
                                            when {
                                                tab.route == ShortsRoute -> {
                                                    YouTubeShortsVectorIcon(
                                                        tint = if (selected) navActiveContentColor else navInactiveContentColor,
                                                        filled = selected,
                                                        size = 24.dp
                                                    )
                                                }
                                                tab.route == UploadRoute -> {
                                                    Icon(
                                                        imageVector = Icons.Outlined.AddCircleOutline,
                                                        contentDescription = "Create"
                                                    )
                                                }
                                                tab.route == ProfileRoute -> {
                                                    if (unreadNotificationCount > 0) {
                                                        BadgedBox(
                                                            badge = {
                                                                Badge {
                                                                    Text(if (unreadNotificationCount > 99) "99+" else unreadNotificationCount.toString())
                                                                }
                                                            }
                                                        ) {
                                                            CreatorAvatar(
                                                                uri = currentUser.avatarUri,
                                                                contentDescription = currentUser.displayName,
                                                                size = 26.dp
                                                            )
                                                        }
                                                    } else {
                                                        CreatorAvatar(
                                                            uri = currentUser.avatarUri,
                                                            contentDescription = currentUser.displayName,
                                                            size = 26.dp
                                                        )
                                                    }
                                                }
                                                else -> {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label
                                                    )
                                                }
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                maxLines = 1,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.hasRoute(tab.route::class)
                            } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (tab.route == UploadRoute) {
                                        uploadViewModel.refreshQuota()
                                        uploadViewModel.resetState()
                                        preferredUploadFormat = VideoFormat.SHORT
                                        creationInitialStage = CreationStage.RECORDER
                                        showYouTubeCreateSheet = false
                                        showCreationFlow = true
                                    } else {
                                        showYouTubeCreateSheet = false
                                        navigateTopLevel(tab.route)
                                    }
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onBackground,
                                    selectedTextColor = MaterialTheme.colorScheme.onBackground,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = Color.Transparent
                                ),
                                icon = {
                                    when {
                                        tab.route == ShortsRoute -> {
                                            YouTubeShortsVectorIcon(
                                                tint = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                                filled = selected,
                                                size = 24.dp
                                            )
                                        }
                                        tab.route == ProfileRoute && unreadNotificationCount > 0 -> {
                                            BadgedBox(
                                                badge = {
                                                    Badge {
                                                        Text(if (unreadNotificationCount > 99) "99+" else unreadNotificationCount.toString())
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            }
                                        }
                                        else -> {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    }
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                currentUser = currentUser,
                                uiState = effectiveFeedState,
                                currentLanguage = currentLanguage,
                                unreadNotificationCount = effectiveUnreadCount,
                                onToggleLanguage = { appViewModel.toggleLanguage() },
                                onSearchChange = { feedViewModel.setSearchQuery(it) },
                                onFilterChange = { feedViewModel.setFilter(it) },
                                onCategoryChange = { feedViewModel.setCategory(it) },
                                onTagChange = { feedViewModel.setTag(it) },
                                onClearFilters = { feedViewModel.clearFilters() },
                                onSortChange = { feedViewModel.setSortOrder(it) },
                                onVideoClick = { videoId -> navController.navigate(PlayerRoute(videoId)) },
                                onCreatorClick = { creatorId -> navController.navigate(ChannelRoute(creatorId)) },
                                onLikeClick = { videoId ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(videoId)) {
                                        SampleShowcaseStore.toggleLike(videoId)
                                    } else {
                                        feedViewModel.toggleLike(videoId, currentUser.id)
                                    }
                                },
                                onReportVideo = { videoId, reason ->
                                    feedViewModel.reportVideo(videoId, currentUser.id, reason)
                                },
                                onOpenNotifications = {
                                    showNotificationCenter = true
                                    if (isFirebaseCloudMode) {
                                        SampleShowcaseStore.markAllNotificationsRead()
                                    }
                                },
                                onOpenStudio = { navController.navigate(CreatorStudioRoute) },
                                onOpenAdmin = { navController.navigate(AdminRoute) },
                                onOpenSetupGuide = { navController.navigate(SetupGuideRoute) },
                                onOpenUpload = {
                                    uploadViewModel.refreshQuota()
                                    uploadViewModel.resetState()
                                    preferredUploadFormat = VideoFormat.SHORT
                                    creationInitialStage = CreationStage.RECORDER
                                    showCreationFlow = true
                                },
                                onOpenVideoFeed = { navController.navigate(VideoFeedRoute) },
                                followedCreatorIds = effectiveFollowedCreatorIds,
                                onFollowClick = { cid ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.getCreatorProfile(cid) != null) {
                                        SampleShowcaseStore.toggleSubscribe(cid)
                                    } else {
                                        feedViewModel.toggleSubscription(cid, currentUser.id)
                                    }
                                },
                                showHeader = false,
                                observeComments = { vid ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(vid)) {
                                        SampleShowcaseStore.observeComments(vid)
                                    } else {
                                        feedViewModel.observeComments(vid)
                                    }
                                },
                                onPostComment = { vid, text, parentId, onDone ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(vid)) {
                                        SampleShowcaseStore.addComment(
                                            videoId = vid,
                                            userId = currentUser.id,
                                            username = currentUser.displayName,
                                            avatarUri = currentUser.avatarUri,
                                            text = text,
                                            parentCommentId = parentId
                                        )
                                        onDone()
                                    } else if (parentId != null) {
                                        feedViewModel.addReply(vid, currentUser.id, text, parentId, onDone)
                                    } else {
                                        feedViewModel.addComment(vid, currentUser.id, text, onDone)
                                    }
                                },
                                onShareVideo = { videoId ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(videoId)) {
                                        SampleShowcaseStore.recordShare(videoId)
                                    } else {
                                        feedViewModel.recordShare(videoId, currentUser.id, "home_feed")
                                    }
                                },
                                liveStreams = allLiveStreams,
                                onLiveStreamClick = { streamId ->
                                    navController.navigate(LiveRoomRoute(streamId))
                                },
                                onOpenLiveStreams = {
                                    navController.navigate(LiveStreamsRoute)
                                },
                                onOpenGoLive = {
                                    navController.navigate(GoLiveRoute)
                                },
                                showSearchBar = showHomeInlineSearch,
                                onCloseSearchBar = { showHomeInlineSearch = false },
                                onSaveToPlaylistClick = { vid -> saveToPlaylistTargetVideo = vid },
                                adFreeActive = isAdFreeActive
                            )
                        }

                        composable<ShortsRoute> {
                            ShortsFeedScreen(
                                currentUserId = currentUser.id,
                                currentLanguage = currentLanguage,
                                shorts = effectiveFeedState.shorts,
                                followedCreatorIds = effectiveFollowedCreatorIds,
                                isLoading = effectiveFeedState.isLoading,
                                observeComments = { vid ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(vid)) {
                                        SampleShowcaseStore.observeComments(vid)
                                    } else {
                                        feedViewModel.observeComments(vid)
                                    }
                                },
                                observeIsSubscribed = { cid ->
                                    feedViewModel.observeIsSubscribed(cid, currentUser.id)
                                },
                                onPlayShort = { videoId -> navController.navigate(PlayerRoute(videoId)) },
                                onCreatorClick = { creatorId -> navController.navigate(ChannelRoute(creatorId)) },
                                onSubscribeClick = { cid ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.getCreatorProfile(cid) != null) {
                                        SampleShowcaseStore.toggleSubscribe(cid)
                                    } else {
                                        feedViewModel.toggleSubscription(cid, currentUser.id)
                                    }
                                },
                                onLikeClick = { videoId ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(videoId)) {
                                        SampleShowcaseStore.toggleLike(videoId)
                                    } else {
                                        feedViewModel.toggleLike(videoId, currentUser.id)
                                    }
                                },
                                onPostComment = { vid, text, onDone ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(vid)) {
                                        SampleShowcaseStore.addComment(
                                            videoId = vid,
                                            userId = currentUser.id,
                                            username = currentUser.displayName,
                                            avatarUri = currentUser.avatarUri,
                                            text = text
                                        )
                                        onDone()
                                    } else {
                                        feedViewModel.addComment(vid, currentUser.id, text, onDone)
                                    }
                                },
                                onPostReply = { vid, text, parentId, onDone ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(vid)) {
                                        SampleShowcaseStore.addComment(
                                            videoId = vid,
                                            userId = currentUser.id,
                                            username = currentUser.displayName,
                                            avatarUri = currentUser.avatarUri,
                                            text = text,
                                            parentCommentId = parentId
                                        )
                                        onDone()
                                    } else {
                                        feedViewModel.addReply(vid, currentUser.id, text, parentId, onDone)
                                    }
                                },
                                onReportVideo = { vid, reason ->
                                    feedViewModel.reportVideo(vid, currentUser.id, reason)
                                },
                                onBlockCreator = { cid ->
                                    feedViewModel.blockUser(currentUser.id, cid)
                                },
                                onGenuineViewReached = { vid ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(vid)) {
                                        SampleShowcaseStore.recordView(vid)
                                    } else {
                                        feedViewModel.recordGenuineView(vid, currentUser.id)
                                    }
                                },
                                onPlaybackError = { vid, err ->
                                    feedViewModel.logPlaybackError(vid, currentUser.id, err)
                                },
                                onOpenUpload = {
                                    uploadViewModel.refreshQuota()
                                    uploadViewModel.resetState()
                                    preferredUploadFormat = VideoFormat.SHORT
                                    creationInitialStage = CreationStage.RECORDER
                                    showCreationFlow = true
                                },
                                onShareVideo = { videoId ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(videoId)) {
                                        SampleShowcaseStore.recordShare(videoId)
                                    } else {
                                        feedViewModel.recordShare(videoId, currentUser.id, "shorts_feed")
                                    }
                                },
                                enableShortsAds = !isAdFreeActive,
                                isShortDisliked = { vid ->
                                    isFirebaseCloudMode && SampleShowcaseStore.isDisliked(vid, showcaseSnapshot)
                                },
                                shortDislikeCount = { vid ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(vid)) {
                                        SampleShowcaseStore.getDislikeCount(vid, showcaseSnapshot)
                                    } else {
                                        0L
                                    }
                                },
                                onDislikeClick = { vid ->
                                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(vid)) {
                                        SampleShowcaseStore.toggleDislike(vid)
                                    }
                                }
                            )
                        }

                        composable<UploadRoute> {
                            VideoUploadScreen(
                                currentUser = currentUser,
                                currentLanguage = currentLanguage,
                                dailyUploadCount = dailyUploadCount,
                                progressState = uploadProgressState,
                                initialFormat = preferredUploadFormat,
                                onPublish = { title, desc, format, category, duration, sizeBytes, thumb, vidUri, tags ->
                                    uploadViewModel.publishVideo(
                                        title = title,
                                        description = desc,
                                        format = format,
                                        category = category,
                                        durationSeconds = duration,
                                        fileSizeBytes = sizeBytes,
                                        thumbnailUri = thumb,
                                        videoUri = vidUri,
                                        tags = tags
                                    )
                                },
                                onCancelUpload = { uploadViewModel.cancelUpload() },
                                onRetryUpload = { uploadViewModel.retryUpload() },
                                onResetState = { uploadViewModel.resetState() },
                                onVideoPublishedNavigate = { videoId ->
                                    uploadViewModel.resetState()
                                    AdMobMonetizationManager.showInterstitialIfReady(hostActivity) {
                                        navController.navigate(PlayerRoute(videoId))
                                    }
                                },
                                onPublishWithVisibility = { title, desc, format, category, duration, sizeBytes, thumb, vidUri, tags, isPublic ->
                                    uploadViewModel.publishVideo(
                                        title = title,
                                        description = desc,
                                        format = format,
                                        category = category,
                                        durationSeconds = duration,
                                        fileSizeBytes = sizeBytes,
                                        thumbnailUri = thumb,
                                        videoUri = vidUri,
                                        tags = tags,
                                        isPublic = isPublic
                                    )
                                }
                            )
                        }

                        composable<NetworkRoute> {
                            NetworkScreen(
                                currentUserId = currentUser.id,
                                creators = creators,
                                subscribedCreators = subscribedCreators,
                                onCreatorClick = { creatorId -> navController.navigate(ChannelRoute(creatorId)) }
                            )
                        }

                        composable<LibraryRoute> {
                            val watchHistoryFlow = remember(currentUser.id) {
                                repository.observeWatchHistory(currentUser.id)
                            }
                            val watchHistoryVideos by watchHistoryFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                            LibraryScreen(
                                playlists = userPlaylists,
                                availableVideos = effectiveFeedState.allMatchingVideos,
                                watchHistoryVideos = watchHistoryVideos,
                                subscriptionState = subscriptionState,
                                onOpenSubscriptionSheet = { showSubscriptionSheet = true },
                                onCreatePlaylist = { title, desc, thumb, isPub ->
                                    val res = UserPlaylistStore.createPlaylist(currentUser.id, title, desc, thumb, isPub)
                                    shellScope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (res.isSuccess) "Playlist created" else res.exceptionOrNull()?.message ?: "Could not create playlist"
                                        )
                                    }
                                },
                                onUpdatePlaylist = { pid, title, desc, thumb, isPub ->
                                    val res = UserPlaylistStore.updatePlaylist(currentUser.id, pid, title, desc, thumb, isPub)
                                    shellScope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (res.isSuccess) "Playlist updated" else res.exceptionOrNull()?.message ?: "Could not update playlist"
                                        )
                                    }
                                },
                                onDeletePlaylist = { pid ->
                                    UserPlaylistStore.deletePlaylist(currentUser.id, pid)
                                    shellScope.launch {
                                        snackbarHostState.showSnackbar("Playlist deleted")
                                    }
                                },
                                onAddVideoToPlaylist = { pid, video ->
                                    UserPlaylistStore.addVideoToPlaylist(currentUser.id, pid, video)
                                    shellScope.launch {
                                        snackbarHostState.showSnackbar("Added to playlist")
                                    }
                                },
                                onRemoveVideoFromPlaylist = { pid, vid ->
                                    UserPlaylistStore.removeVideoFromPlaylist(currentUser.id, pid, vid)
                                    shellScope.launch {
                                        snackbarHostState.showSnackbar("Removed from playlist")
                                    }
                                },
                                onPlayVideo = { videoId -> navController.navigate(PlayerRoute(videoId)) }
                            )
                        }

                        composable<ProfileRoute> {
                            val blockedUsers by appViewModel.blockedUsers.collectAsStateWithLifecycle()
                            val notificationPreferences by appViewModel.notificationPreferences.collectAsStateWithLifecycle()
                            val coroutineScope = rememberCoroutineScope()
                            val userVideosFlow = remember(currentUser.id) {
                                repository.observeAllVideosForCreatorStudio(currentUser.id)
                            }
                            val watchHistoryFlow = remember(currentUser.id) {
                                repository.observeWatchHistory(currentUser.id)
                            }
                            val userVideos by userVideosFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                            val watchHistoryVideos by watchHistoryFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                            ProfileScreen(
                                currentUser = currentUser,
                                currentLanguage = currentLanguage,
                                isDarkTheme = isDarkTheme,
                                unreadNotificationCount = unreadNotificationCount,
                                blockedUsers = blockedUsers,
                                subscribedCreators = subscribedCreators,
                                userVideos = userVideos,
                                watchHistoryVideos = watchHistoryVideos,
                                notificationPreferences = notificationPreferences,
                                onUpdateNotificationPreferences = { updated ->
                                    appViewModel.updateNotificationPreferences(updated)
                                },
                                onClearWatchHistory = {
                                    coroutineScope.launch {
                                        repository.clearWatchHistory(currentUser.id)
                                    }
                                },
                                onToggleLanguage = { appViewModel.toggleLanguage() },
                                onToggleTheme = { appViewModel.setDarkTheme(it) },
                                onUpdateChannelProfile = { displayName, username, bio, desc, avatar, banner, onOk, onErr ->
                                    appViewModel.updateChannelProfile(
                                        displayName = displayName,
                                        username = username,
                                        bio = bio,
                                        channelDescription = desc,
                                        avatarUri = avatar,
                                        bannerUri = banner,
                                        onSuccess = onOk,
                                        onError = onErr
                                    )
                                },
                                onUpdatePrivacy = { isPrivate, hideSubs ->
                                    appViewModel.updatePrivacySettings(isPrivate, hideSubs)
                                },
                                onUnblockUser = { targetId -> appViewModel.unblockUser(targetId) },
                                onVideoClick = { videoId -> navController.navigate(PlayerRoute(videoId)) },
                                onOpenUpload = { navigateTopLevel(UploadRoute) },
                                onOpenChannel = { cid -> navController.navigate(ChannelRoute(cid)) },
                                onOpenStudio = { navController.navigate(CreatorStudioRoute) },
                                onOpenDashboard = { navController.navigate(CreatorDashboardRoute) },
                                onOpenNotifications = { navController.navigate(NotificationsRoute) },
                                onOpenAdminPanel = { navController.navigate(AdminRoute) },
                                onOpenSetupGuide = { navController.navigate(SetupGuideRoute) },
                                onLogout = onSignOut,
                                onDeleteAccount = { appViewModel.deleteAccount() },
                                subscriptionState = subscriptionState,
                                onOpenSubscriptionSheet = { showSubscriptionSheet = true }
                            )
                        }

                        composable<CreatorStudioRoute> {
                            val studioViewModel: CreatorStudioViewModel = viewModel(
                                key = "studio_${currentUser.id}",
                                factory = CreatorStudioViewModel.Factory(currentUser.id, currentUser.id, repository)
                            )
                            val studioState by studioViewModel.uiState.collectAsStateWithLifecycle()
                            val studioMessage by studioViewModel.message.collectAsStateWithLifecycle()

                            LaunchedEffect(studioMessage) {
                                if (studioMessage != null) {
                                    snackbarHostState.showSnackbar(studioMessage!!)
                                    studioViewModel.clearMessage()
                                }
                            }

                            CreatorStudioScreen(
                                uiState = studioState,
                                currentLanguage = currentLanguage,
                                onBack = { navController.popBackStack() },
                                onOpenUpload = { navigateTopLevel(UploadRoute) },
                                onOpenVideo = { vid -> navController.navigate(PlayerRoute(vid)) },
                                onUpdateVideo = { vid, title, desc, cat, thumb, tags ->
                                    studioViewModel.updateVideo(vid, title, desc, cat, thumb, tags)
                                },
                                onDeleteVideo = { vid -> studioViewModel.deleteVideo(vid) },
                                adMobState = adMobMonetizationState,
                                onWatchRewardedAd = {
                                    AdMobMonetizationManager.showRewardedAd(
                                        activity = hostActivity,
                                        onRewardEarned = { amount, type ->
                                            shellScope.launch {
                                                snackbarHostState.showSnackbar("Reward earned: +$amount $type")
                                            }
                                        },
                                        onUnavailable = {
                                            shellScope.launch {
                                                snackbarHostState.showSnackbar("Rewarded ad is loading. Try again in a moment.")
                                            }
                                        }
                                    )
                                },
                                onRefreshAds = {
                                    AdMobMonetizationManager.preloadAll(shellContext.applicationContext)
                                    shellScope.launch {
                                        snackbarHostState.showSnackbar("Refreshing AdMob ad placements...")
                                    }
                                },
                                onOpenDashboard = { navController.navigate(CreatorDashboardRoute) }
                            )
                        }

                        composable<CreatorDashboardRoute> {
                            val dashboardViewModel: CreatorStudioViewModel = viewModel(
                                key = "dashboard_${currentUser.id}",
                                factory = CreatorStudioViewModel.Factory(currentUser.id, currentUser.id, repository)
                            )
                            val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()

                            CreatorDashboardScreen(
                                uiState = dashboardState,
                                adMobState = adMobMonetizationState,
                                onBack = { navController.popBackStack() },
                                onOpenUpload = { navigateTopLevel(UploadRoute) },
                                onOpenVideo = { vid -> navController.navigate(PlayerRoute(vid)) }
                            )
                        }

                        composable<NotificationsRoute> {
                            val notificationsViewModel: NotificationsViewModel = viewModel(
                                key = "notif_${currentUser.id}",
                                factory = NotificationsViewModel.Factory(currentUser.id, repository)
                            )
                            val notifState by notificationsViewModel.uiState.collectAsStateWithLifecycle()
                            val notifMessage by notificationsViewModel.message.collectAsStateWithLifecycle()

                            LaunchedEffect(notifMessage) {
                                if (notifMessage != null) {
                                    snackbarHostState.showSnackbar(notifMessage!!)
                                    notificationsViewModel.clearMessage()
                                }
                            }

                            NotificationsScreen(
                                uiState = notifState,
                                currentLanguage = currentLanguage,
                                onBack = { navController.popBackStack() },
                                onSelectCategory = { cat -> notificationsViewModel.selectCategory(cat) },
                                onMarkRead = { nid -> notificationsViewModel.markRead(nid) },
                                onMarkAllRead = { notificationsViewModel.markAllRead() },
                                onDeleteNotification = { nid -> notificationsViewModel.deleteNotification(nid) },
                                onClearAll = { notificationsViewModel.clearAllNotifications() },
                                onUpdatePreferences = { updated -> notificationsViewModel.updatePreferences(updated) },
                                onOpenVideo = { vid, commentId ->
                                    navController.navigate(PlayerRoute(vid, commentId))
                                },
                                onOpenChannel = { cid -> navController.navigate(ChannelRoute(cid)) }
                            )
                        }

                        composable<PlayerRoute> { backStackEntry ->
                            val route = backStackEntry.toRoute<PlayerRoute>()
                            val isDemoVideo = isFirebaseCloudMode && SampleShowcaseStore.isDemoVideo(route.videoId)
                            if (isDemoVideo) {
                                val demoVideo = remember(route.videoId, showcaseSnapshot) {
                                    SampleShowcaseStore.getVideoById(route.videoId, showcaseSnapshot)
                                }
                                val demoCreator = remember(demoVideo?.creatorId) {
                                    demoVideo?.creatorId?.let { SampleShowcaseStore.getCreatorProfile(it) }
                                }
                                val demoComments = remember(route.videoId, showcaseSnapshot) {
                                    SampleShowcaseStore.getComments(route.videoId, showcaseSnapshot)
                                }
                                val demoRelated = remember(route.videoId, showcaseSnapshot) {
                                    SampleShowcaseStore.getAllVideos(showcaseSnapshot)
                                        .filter { it.id != route.videoId }
                                        .take(6)
                                }
                                val demoSubscribed = remember(demoVideo?.creatorId, showcaseSnapshot) {
                                    demoVideo?.creatorId?.let {
                                        SampleShowcaseStore.isSubscribed(it, showcaseSnapshot)
                                    } ?: false
                                }
                                var demoViewRecorded by remember(route.videoId) { mutableStateOf(false) }
                                var demoPlaybackError by remember(route.videoId) { mutableStateOf<String?>(null) }

                                PlayerScreen(
                                    currentUserId = currentUser.id,
                                    currentLanguage = currentLanguage,
                                    uiState = com.example.ui.viewmodel.PlayerUiState(
                                        video = demoVideo,
                                        creator = demoCreator,
                                        comments = demoComments,
                                        relatedVideos = demoRelated,
                                        isSubscribed = demoSubscribed,
                                        isViewRecordedThisSession = demoViewRecorded,
                                        playbackError = demoPlaybackError
                                    ),
                                    targetCommentId = route.targetCommentId,
                                    onBack = { navController.popBackStack() },
                                    onVideoClick = { nextId -> navController.navigate(PlayerRoute(nextId)) },
                                    onCreatorClick = { cid -> navController.navigate(ChannelRoute(cid)) },
                                    onGenuinePlaybackReached = {
                                        if (!demoViewRecorded) {
                                            demoViewRecorded = true
                                            SampleShowcaseStore.recordView(route.videoId)
                                        }
                                    },
                                    onPlaybackError = { err -> demoPlaybackError = err },
                                    onClearPlaybackError = { demoPlaybackError = null },
                                    onToggleLike = { SampleShowcaseStore.toggleLike(route.videoId) },
                                    onToggleDislike = { SampleShowcaseStore.toggleDislike(route.videoId) },
                                    isDisliked = SampleShowcaseStore.isDisliked(route.videoId, showcaseSnapshot),
                                    dislikeCount = SampleShowcaseStore.getDislikeCount(route.videoId, showcaseSnapshot),
                                    onToggleSubscribe = {
                                        demoVideo?.creatorId?.let { SampleShowcaseStore.toggleSubscribe(it) }
                                    },
                                    onBlockCreator = { navController.popBackStack() },
                                    onPostComment = { text, parentId, onDone ->
                                        SampleShowcaseStore.addComment(
                                            videoId = route.videoId,
                                            userId = currentUser.id,
                                            username = currentUser.displayName,
                                            avatarUri = currentUser.avatarUri,
                                            text = text,
                                            parentCommentId = parentId
                                        )
                                        onDone()
                                    },
                                    onReportVideo = {
                                        shellScope.launch {
                                            snackbarHostState.showSnackbar("Report submitted for moderation review.")
                                        }
                                    },
                                    ownPlaylists = userPlaylists,
                                    onAddToPlaylist = { playlistId ->
                                        demoVideo?.let { v ->
                                            val added = UserPlaylistStore.toggleVideoInPlaylist(currentUser.id, playlistId, v)
                                            shellScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    if (added) "Saved to playlist" else "Removed from playlist"
                                                )
                                            }
                                        }
                                    },
                                    onCreatePlaylistAndAdd = { title ->
                                        demoVideo?.let { v ->
                                            val res = UserPlaylistStore.createPlaylistAndAddVideo(currentUser.id, title, v)
                                            shellScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    if (res.isSuccess) "Playlist created & video saved" else res.exceptionOrNull()?.message ?: "Failed"
                                                )
                                            }
                                        }
                                    },
                                    onShareVideo = { SampleShowcaseStore.recordShare(route.videoId) },
                                    enableVideoAds = !isAdFreeActive
                                )
                            } else {
                                val playerViewModel: PlayerViewModel = viewModel(
                                    key = "player_${route.videoId}_${currentUser.id}",
                                    factory = PlayerViewModel.Factory(route.videoId, currentUser.id, repository)
                                )
                                val playerUiState by playerViewModel.uiState.collectAsStateWithLifecycle()
                                val feedback by playerViewModel.feedbackMessage.collectAsStateWithLifecycle()
                                val coroutineScope = rememberCoroutineScope()
                                val ownPlaylistsFlow = remember(currentUser.id) {
                                    repository.observePlaylistsForChannel(currentUser.id, currentUser.id)
                                }
                                val ownPlaylists by ownPlaylistsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                                LaunchedEffect(feedback) {
                                    if (feedback != null) {
                                        snackbarHostState.showSnackbar(feedback!!)
                                        playerViewModel.clearFeedback()
                                    }
                                }

                                PlayerScreen(
                                    currentUserId = currentUser.id,
                                    currentLanguage = currentLanguage,
                                    uiState = playerUiState,
                                    targetCommentId = route.targetCommentId,
                                    ownPlaylists = (userPlaylists + ownPlaylists).distinctBy { it.id },
                                    onAddToPlaylist = { playlistId ->
                                        val isLocalPlaylist = userPlaylists.any { it.id == playlistId }
                                        val currentVid = playerUiState.video
                                        if (isLocalPlaylist && currentVid != null) {
                                            val added = UserPlaylistStore.toggleVideoInPlaylist(currentUser.id, playlistId, currentVid)
                                            shellScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    if (added) "Saved to playlist" else "Removed from playlist"
                                                )
                                            }
                                        } else {
                                            coroutineScope.launch {
                                                val res = repository.addVideoToPlaylist(currentUser.id, playlistId, route.videoId)
                                                snackbarHostState.showSnackbar(
                                                    if (res.isSuccess) "Saved to playlist." else res.exceptionOrNull()?.message ?: "Failed"
                                                )
                                            }
                                        }
                                    },
                                    onCreatePlaylistAndAdd = { title ->
                                        val currentVid = playerUiState.video
                                        if (currentVid != null) {
                                            val localRes = UserPlaylistStore.createPlaylistAndAddVideo(currentUser.id, title, currentVid)
                                            shellScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    if (localRes.isSuccess) "Playlist created & video saved." else localRes.exceptionOrNull()?.message ?: "Failed"
                                                )
                                            }
                                        }
                                    },
                                    onBack = { navController.popBackStack() },
                                    onVideoClick = { nextId -> navController.navigate(PlayerRoute(nextId)) },
                                    onCreatorClick = { cid -> navController.navigate(ChannelRoute(cid)) },
                                    onGenuinePlaybackReached = { playerViewModel.onGenuinePlaybackReached() },
                                    onSaveWatchHistory = { posMs -> playerViewModel.recordWatchHistory(posMs) },
                                    onPlaybackError = { err -> playerViewModel.onPlaybackError(err) },
                                    onClearPlaybackError = { playerViewModel.clearPlaybackError() },
                                    onToggleLike = { playerViewModel.toggleLike() },
                                    onToggleSubscribe = { playerViewModel.toggleSubscribe() },
                                    onBlockCreator = {
                                        playerViewModel.blockCreator { navController.popBackStack() }
                                    },
                                    onPostComment = { text, parentId, onDone ->
                                        playerViewModel.postComment(text, parentId, onDone)
                                    },
                                    onReportVideo = { reason -> playerViewModel.reportVideo(reason) },
                                    onShareVideo = { playerViewModel.recordShare("player") },
                                    enableVideoAds = !isAdFreeActive
                                )
                            }
                        }

                        composable<ChannelRoute> { backStackEntry ->
                            val route = backStackEntry.toRoute<ChannelRoute>()
                            val channelViewModel: ChannelViewModel = viewModel(
                                key = "channel_${route.creatorId}_${currentUser.id}",
                                factory = ChannelViewModel.Factory(route.creatorId, currentUser.id, repository)
                            )
                            val channelState by channelViewModel.uiState.collectAsStateWithLifecycle()
                            val channelMessage by channelViewModel.message.collectAsStateWithLifecycle()

                            LaunchedEffect(channelMessage) {
                                if (channelMessage != null) {
                                    snackbarHostState.showSnackbar(channelMessage!!)
                                    channelViewModel.clearMessage()
                                }
                            }

                            ChannelScreen(
                                currentUserId = currentUser.id,
                                currentLanguage = currentLanguage,
                                uiState = channelState,
                                onBack = { navController.popBackStack() },
                                onToggleSubscribe = { channelViewModel.toggleSubscription() },
                                onToggleBlock = { channelViewModel.toggleBlock() },
                                onOpenStudio = { navController.navigate(CreatorStudioRoute) },
                                onOpenUpload = { navigateTopLevel(UploadRoute) },
                                onOpenChannel = { nextCid -> navController.navigate(ChannelRoute(nextCid)) },
                                onUpdateChannelProfile = { displayName, username, bio, desc, avatar, banner, onOk, onErr ->
                                    appViewModel.updateChannelProfile(
                                        displayName = displayName,
                                        username = username,
                                        bio = bio,
                                        channelDescription = desc,
                                        avatarUri = avatar,
                                        bannerUri = banner,
                                        onSuccess = onOk,
                                        onError = onErr
                                    )
                                },
                                onCreatePlaylist = { title, desc, thumb, isPub, onDone ->
                                    channelViewModel.createPlaylist(title, desc, thumb, isPub, onDone)
                                },
                                onUpdatePlaylist = { pid, title, desc, thumb, isPub, onDone ->
                                    channelViewModel.updatePlaylist(pid, title, desc, thumb, isPub, onDone)
                                },
                                onDeletePlaylist = { pid -> channelViewModel.deletePlaylist(pid) },
                                onAddVideoToPlaylist = { pid, vid -> channelViewModel.addVideoToPlaylist(pid, vid) },
                                onRemoveVideoFromPlaylist = { pid, vid ->
                                    channelViewModel.removeVideoFromPlaylist(pid, vid)
                                },
                                onVideoClick = { videoId -> navController.navigate(PlayerRoute(videoId)) },
                                onLikeClick = { videoId -> channelViewModel.toggleLike(videoId) },
                                onReportVideo = { videoId, reason ->
                                    channelViewModel.reportVideo(videoId, reason)
                                },
                                onShareVideo = { videoId ->
                                    channelViewModel.recordShare(videoId, "channel")
                                },
                                observeComments = { vid -> channelViewModel.observeComments(vid) },
                                onPostComment = { vid, text, parentId, onDone ->
                                    channelViewModel.addComment(vid, text, parentId, onDone)
                                }
                            )
                        }

                        composable<AdminRoute> {
                            val adminViewModel: AdminViewModel = viewModel(
                                key = "admin_${currentUser.id}",
                                factory = AdminViewModel.Factory(currentUser.id, repository)
                            )
                            val stats by adminViewModel.statistics.collectAsStateWithLifecycle()
                            val adminVideos by adminViewModel.allVideos.collectAsStateWithLifecycle()
                            val adminUsers by adminViewModel.allUsers.collectAsStateWithLifecycle()
                            val adminReports by adminViewModel.reports.collectAsStateWithLifecycle()
                            val adminErrors by adminViewModel.errorLogs.collectAsStateWithLifecycle()
                            val adminMsg by adminViewModel.adminMessage.collectAsStateWithLifecycle()

                            LaunchedEffect(adminMsg) {
                                if (adminMsg != null) {
                                    snackbarHostState.showSnackbar(adminMsg!!)
                                    adminViewModel.clearMessage()
                                }
                            }

                            AdminScreen(
                                currentUser = currentUser,
                                statistics = stats,
                                videos = adminVideos,
                                users = adminUsers,
                                reports = adminReports,
                                errorLogs = adminErrors,
                                onBack = { navController.popBackStack() },
                                onRemoveVideo = { vid, reason -> adminViewModel.removeVideo(vid, reason) },
                                onRestoreVideo = { vid -> adminViewModel.restoreVideo(vid) },
                                onToggleApproval = { uid, approved ->
                                    adminViewModel.setUploaderApproval(uid, approved)
                                },
                                onToggleSuspend = { uid, suspended ->
                                    adminViewModel.setUserSuspended(uid, suspended)
                                },
                                onResolveReport = { rid -> adminViewModel.resolveReport(rid) }
                            )
                        }

                        composable<SetupGuideRoute> {
                            SetupGuideScreen(onBack = { navController.popBackStack() })
                        }

                        composable<SearchRoute> {
                            val searchViewModel: SearchViewModel = viewModel(
                                key = "search_${currentUser.id}",
                                factory = SearchViewModel.Factory(repository)
                            )
                            val searchState by searchViewModel.uiState.collectAsStateWithLifecycle()

                            SearchScreen(
                                currentUserId = currentUser.id,
                                uiState = searchState,
                                currentLanguage = currentLanguage,
                                onBack = { navController.popBackStack() },
                                onQueryChange = { searchViewModel.onQueryChange(it) },
                                onSubmitSearch = { searchViewModel.submitSearch(it) },
                                onClearQuery = { searchViewModel.clearQuery() },
                                onScopeChange = { searchViewModel.setScope(it) },
                                onRetry = { searchViewModel.retry() },
                                onVideoClick = { videoId -> navController.navigate(PlayerRoute(videoId)) },
                                onCreatorClick = { creatorId -> navController.navigate(ChannelRoute(creatorId)) },
                                onLikeClick = { videoId -> searchViewModel.toggleLike(videoId, currentUser.id) },
                                observeComments = { vid -> searchViewModel.observeComments(vid) },
                                onPostComment = { vid, text, parentId, onDone ->
                                    searchViewModel.addComment(vid, currentUser.id, text, parentId, onDone)
                                },
                                onShareClick = { videoId ->
                                    searchViewModel.recordShare(videoId, currentUser.id, "search")
                                }
                            )
                        }

                        composable<VideoFeedRoute> {
                            val videoFeedViewModel: VideoFeedViewModel = viewModel(
                                key = "video_feed_${currentUser.id}",
                                factory = VideoFeedViewModel.Factory(repository)
                            )
                            val videoFeedState by videoFeedViewModel.uiState.collectAsStateWithLifecycle()
                            val videoFeedMessage by videoFeedViewModel.actionMessage.collectAsStateWithLifecycle()

                            LaunchedEffect(videoFeedMessage) {
                                if (videoFeedMessage != null) {
                                    snackbarHostState.showSnackbar(videoFeedMessage!!)
                                    videoFeedViewModel.clearMessage()
                                }
                            }

                            VideoFeedScreen(
                                currentUserId = currentUser.id,
                                uiState = videoFeedState,
                                currentLanguage = currentLanguage,
                                followedCreatorIds = followedCreatorIds,
                                onBack = { navController.popBackStack() },
                                onFormatFilterChange = { videoFeedViewModel.setFormatFilter(it) },
                                onTagFilterChange = { videoFeedViewModel.setTagFilter(it) },
                                onSortChange = { videoFeedViewModel.setSortOrder(it) },
                                onClearFilters = { videoFeedViewModel.clearFilters() },
                                onRefresh = { videoFeedViewModel.refresh() },
                                onVideoClick = { videoId -> navController.navigate(PlayerRoute(videoId)) },
                                onCreatorClick = { creatorId -> navController.navigate(ChannelRoute(creatorId)) },
                                onLikeClick = { videoId -> videoFeedViewModel.toggleLike(videoId, currentUser.id) },
                                onFollowClick = { cid -> videoFeedViewModel.toggleFollow(cid, currentUser.id) },
                                onOpenUpload = { navigateTopLevel(UploadRoute) },
                                onGenuineViewReached = { vid ->
                                    videoFeedViewModel.recordGenuineView(vid, currentUser.id)
                                },
                                onPlaybackError = { vid, msg ->
                                    videoFeedViewModel.logPlaybackError(vid, currentUser.id, msg)
                                },
                                observeComments = { vid -> videoFeedViewModel.observeComments(vid) },
                                onPostComment = { vid, text, parentId, onDone ->
                                    videoFeedViewModel.addComment(vid, currentUser.id, text, parentId, onDone)
                                },
                                onShareVideo = { videoId ->
                                    videoFeedViewModel.recordShare(videoId, currentUser.id, "video_feed")
                                }
                            )
                        }

                        composable<LiveStreamsRoute> {
                            LiveStreamsScreen(
                                uiState = liveStreamHubState,
                                currentLanguage = currentLanguage,
                                canGoLive = currentUser.isApprovedUploader && !currentUser.isSuspended,
                                onBack = { navController.popBackStack() },
                                onFilterChange = { liveStreamHubViewModel.setFilter(it) },
                                onCategoryChange = { liveStreamHubViewModel.setCategory(it) },
                                onStreamClick = { streamId ->
                                    navController.navigate(LiveRoomRoute(streamId))
                                },
                                onHostClick = { hostId ->
                                    navController.navigate(ChannelRoute(hostId))
                                },
                                onOpenGoLive = {
                                    navController.navigate(GoLiveRoute)
                                }
                            )
                        }

                        composable<GoLiveRoute> {
                            val goLiveViewModel: GoLiveViewModel = viewModel(
                                key = "go_live_${currentUser.id}",
                                factory = GoLiveViewModel.Factory(currentUser.id, repository)
                            )
                            val goLiveState by goLiveViewModel.uiState.collectAsStateWithLifecycle()

                            GoLiveScreen(
                                currentUser = currentUser,
                                currentLanguage = currentLanguage,
                                uiState = goLiveState,
                                onBack = { navController.popBackStack() },
                                onStartBroadcast = { title, desc, cat, thumb, url, useCam ->
                                    goLiveViewModel.startBroadcast(title, desc, cat, thumb, url, useCam)
                                },
                                onSendHostChat = { text, onSent ->
                                    goLiveViewModel.sendHostChatMessage(text, onSent)
                                },
                                onEndBroadcast = { goLiveViewModel.endBroadcast() },
                                onStreamEndedNavigate = { endedId ->
                                    goLiveViewModel.clearEndedFlag()
                                    navController.navigate(LiveRoomRoute(endedId)) {
                                        popUpTo<GoLiveRoute> { inclusive = true }
                                    }
                                },
                                onClearError = { goLiveViewModel.clearError() }
                            )
                        }

                        composable<LiveRoomRoute> { backStackEntry ->
                            val route = backStackEntry.toRoute<LiveRoomRoute>()
                            val liveRoomViewModel: LiveRoomViewModel = viewModel(
                                key = "live_room_${route.streamId}_${currentUser.id}",
                                factory = LiveRoomViewModel.Factory(route.streamId, currentUser.id, repository)
                            )
                            val roomState by liveRoomViewModel.uiState.collectAsStateWithLifecycle()
                            val roomFeedback by liveRoomViewModel.feedback.collectAsStateWithLifecycle()

                            LaunchedEffect(roomFeedback) {
                                if (roomFeedback != null) {
                                    snackbarHostState.showSnackbar(roomFeedback!!)
                                    liveRoomViewModel.clearFeedback()
                                }
                            }

                            LiveRoomScreen(
                                currentUserId = currentUser.id,
                                uiState = roomState,
                                onBack = { navController.popBackStack() },
                                onHostClick = { hostId ->
                                    navController.navigate(ChannelRoute(hostId))
                                },
                                onToggleFollowHost = { liveRoomViewModel.toggleFollowHost() },
                                onJoinRoom = { liveRoomViewModel.joinRoom() },
                                onLeaveRoom = { liveRoomViewModel.leaveRoom() },
                                onSendLike = { liveRoomViewModel.sendLike() },
                                onSendChatMessage = { text, onSent ->
                                    liveRoomViewModel.sendChatMessage(text, onSent)
                                }
                            )
                        }
                    }

                    YouTubeCreateSheetOverlay(
                        visible = showYouTubeCreateSheet,
                        onDismiss = { showYouTubeCreateSheet = false },
                        onCreateShort = {
                            preferredUploadFormat = VideoFormat.SHORT
                            showYouTubeCreateSheet = false
                            uploadViewModel.resetState()
                            navigateTopLevel(UploadRoute)
                        },
                        onUploadVideo = {
                            preferredUploadFormat = VideoFormat.LONG
                            showYouTubeCreateSheet = false
                            uploadViewModel.resetState()
                            navigateTopLevel(UploadRoute)
                        },
                        onGoLive = {
                            showYouTubeCreateSheet = false
                            navController.navigate(GoLiveRoute)
                        },
                        onLiveTogether = {
                            showYouTubeCreateSheet = false
                            navController.navigate(LiveStreamsRoute)
                        }
                    )
                }
            }
        }

        if (showNotificationCenter) {
            NotificationCenterSheet(
                notifications = effectiveNotifications,
                onDismiss = { showNotificationCenter = false },
                onNotificationClick = { item ->
                    showNotificationCenter = false
                    if (isFirebaseCloudMode && SampleShowcaseStore.isDemoNotification(item.id)) {
                        SampleShowcaseStore.markNotificationRead(item.id)
                    } else {
                        shellScope.launch {
                            repository.markNotificationRead(currentUser.id, item.id)
                        }
                    }
                    if (!item.videoId.isNullOrBlank()) {
                        navController.navigate(PlayerRoute(item.videoId, item.commentId))
                    } else {
                        navController.navigate(ChannelRoute(item.actorId))
                    }
                },
                onMarkAllRead = {
                    if (isFirebaseCloudMode) {
                        SampleShowcaseStore.markAllNotificationsRead()
                    }
                    shellScope.launch {
                        repository.markAllNotificationsRead(currentUser.id)
                    }
                },
                onOpenFullInbox = {
                    showNotificationCenter = false
                    navController.navigate(NotificationsRoute)
                }
            )
        }

        saveToPlaylistTargetVideo?.let { targetVideo ->
            val savedIds = UserPlaylistStore.playlistIdsContainingVideo(targetVideo.id, userPlaylists)
            SaveToPlaylistDialog(
                playlists = userPlaylists,
                savedPlaylistIds = savedIds,
                onDismiss = { saveToPlaylistTargetVideo = null },
                onSelectPlaylist = { playlistId ->
                    val added = UserPlaylistStore.toggleVideoInPlaylist(currentUser.id, playlistId, targetVideo)
                    saveToPlaylistTargetVideo = null
                    shellScope.launch {
                        snackbarHostState.showSnackbar(
                            if (added) "Saved to playlist" else "Removed from playlist"
                        )
                    }
                },
                onCreateAndAdd = { newTitle ->
                    val res = UserPlaylistStore.createPlaylistAndAddVideo(currentUser.id, newTitle, targetVideo)
                    saveToPlaylistTargetVideo = null
                    shellScope.launch {
                        snackbarHostState.showSnackbar(
                            if (res.isSuccess) "Playlist created & video saved" else res.exceptionOrNull()?.message ?: "Failed"
                        )
                    }
                }
            )
        }

        if (showSubscriptionSheet) {
            SubscriptionPlansSheet(
                subscriptionState = subscriptionState,
                onDismiss = { showSubscriptionSheet = false },
                onActivatePlan = { plan ->
                    val updated = SubscriptionManager.activatePlan(currentUser.id, plan)
                    showSubscriptionSheet = false
                    shellScope.launch {
                        snackbarHostState.showSnackbar(
                            "${plan.title} active! Ad-free until ${updated.formattedExpiryDate} (₹${plan.priceInr} locked)"
                        )
                    }
                }
            )
        }

        if (showUploadBottomSheet) {
            VideoUploadBottomSheet(
                currentUser = currentUser,
                currentLanguage = currentLanguage,
                dailyUploadCount = dailyUploadCount,
                progressState = uploadProgressState,
                onDismiss = {
                    uploadViewModel.resetState()
                    showUploadBottomSheet = false
                },
                onPublish = { title, desc, format, category, duration, sizeBytes, thumb, vidUri, tags ->
                    uploadViewModel.publishVideo(
                        title = title,
                        description = desc,
                        format = format,
                        category = category,
                        durationSeconds = duration,
                        fileSizeBytes = sizeBytes,
                        thumbnailUri = thumb,
                        videoUri = vidUri,
                        tags = tags
                    )
                },
                onCancelUpload = { uploadViewModel.cancelUpload() },
                onRetryUpload = { uploadViewModel.retryUpload() },
                onResetState = { uploadViewModel.resetState() },
                onVideoPublishedNavigate = { videoId ->
                    uploadViewModel.resetState()
                    showUploadBottomSheet = false
                    AdMobMonetizationManager.showInterstitialIfReady(hostActivity) {
                        navController.navigate(PlayerRoute(videoId))
                    }
                },
                onPublishWithVisibility = { title, desc, format, category, duration, sizeBytes, thumb, vidUri, tags, isPublic ->
                    uploadViewModel.publishVideo(
                        title = title,
                        description = desc,
                        format = format,
                        category = category,
                        durationSeconds = duration,
                        fileSizeBytes = sizeBytes,
                        thumbnailUri = thumb,
                        videoUri = vidUri,
                        tags = tags,
                        isPublic = isPublic
                    )
                }
            )
        }

        if (showCreationFlow) {
            CreationFlowHost(
                currentUser = currentUser,
                initialFormat = preferredUploadFormat ?: VideoFormat.SHORT,
                initialStage = creationInitialStage,
                progressState = uploadProgressState,
                onClose = {
                    uploadViewModel.resetState()
                    showCreationFlow = false
                },
                onSwitchToLive = {
                    showCreationFlow = false
                    navController.navigate(GoLiveRoute)
                },
                onDraftSavedMessage = { msg ->
                    shellScope.launch {
                        snackbarHostState.showSnackbar(msg)
                    }
                },
                onPublishDraft = { draft ->
                    preferredUploadFormat = draft.format
                    uploadViewModel.publishVideo(
                        title = draft.title,
                        description = draft.description,
                        format = draft.format,
                        category = draft.category,
                        durationSeconds = draft.durationSeconds.coerceAtLeast(1L),
                        fileSizeBytes = 8_500_000L,
                        thumbnailUri = draft.thumbnailUri,
                        videoUri = draft.mediaUri,
                        tags = parseTagsInput(draft.tagsInput),
                        isPublic = draft.visibility.isPublic
                    )
                },
                onPublishedSuccess = { _ ->
                    val targetFormat = preferredUploadFormat ?: VideoFormat.SHORT
                    uploadViewModel.resetState()
                    showCreationFlow = false
                    shellScope.launch {
                        snackbarHostState.showSnackbar("Uploaded successfully!")
                    }
                    navigateTopLevel(if (targetFormat == VideoFormat.SHORT) ShortsRoute else HomeRoute)
                }
            )
        }

        if (showVoiceSearchDialog) {
            AlertDialog(
                onDismissRequest = { showVoiceSearchDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = Color(0xFF16A34A)
                    )
                },
                title = { Text("Voice Search") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Listening... say a video title, song, or creator name.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = voiceQueryText,
                            onValueChange = { voiceQueryText = it },
                            placeholder = { Text("Spoken query...") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_search_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val q = voiceQueryText.trim()
                            showVoiceSearchDialog = false
                            voiceQueryText = ""
                            if (q.isNotEmpty()) {
                                feedViewModel.setSearchQuery(q)
                            }
                            navController.navigate(SearchRoute)
                        }
                    ) {
                        Text("Search")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showVoiceSearchDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
