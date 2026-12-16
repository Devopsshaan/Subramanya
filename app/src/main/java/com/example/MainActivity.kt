package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.SacredAudioEngine
import com.example.auth.AuthScreen
import com.example.auth.authStateFlow
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutUser
import com.example.billing.GooglePlayBillingManager
import com.example.data.AppLanguage
import com.example.data.MuruganFirestoreRepository
import com.example.data.SubscriptionTier
import com.example.data.UserDevotionalProfile
import com.example.firebase.configureAppCheck
import com.example.ui.components.SacredAudioVisualizer
import com.example.ui.components.SacredTabTransition
import com.example.ui.screens.BhaktiScreen
import com.example.ui.screens.BhaktiSubTab
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.ExploreSubTab
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveDarshanScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VirtualTempleScreen
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MuruganBhaktiTheme
import com.example.ui.theme.SanctumMaroon
import com.example.viewmodel.DataUiState
import com.example.viewmodel.HinduAiAssistantViewModel
import com.example.viewmodel.MuruganViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private enum class MainDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    LIVE("Darshan", Icons.Filled.LiveTv, Icons.Outlined.LiveTv),
    EXPLORE("Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    BHAKTI("Bhakti", Icons.Filled.SelfImprovement, Icons.Outlined.SelfImprovement),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory Firebase App Check wiring with launch intent before UI/ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            MuruganBhaktiTheme {
                MuruganBhaktiRoot()
            }
        }
    }
}

@Composable
fun MuruganBhaktiRoot() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var isGuestMode by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            isGuestMode = false
        }
    }

    val user = currentUser
    if (user == null && !isGuestMode) {
        AuthScreen(
            onAuthSuccess = { isGuestMode = false },
            onContinueAsGuest = { isGuestMode = true }
        )
    } else {
        val activeUserId = user?.uid ?: "guest_local"
        val guestSession = user == null
        key(activeUserId) {
            AuthenticatedMuruganApp(
                isGuestMode = guestSession,
                currentUserId = activeUserId,
                userDisplayName = user?.displayName.orEmpty().ifBlank { if (guestSession) "Guest Devotee" else "Murugan Devotee" },
                userEmail = user?.email.orEmpty(),
                onExitGuestMode = { isGuestMode = false }
            )
        }
    }
}

@Composable
private fun AuthenticatedMuruganApp(
    isGuestMode: Boolean,
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    onExitGuestMode: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val audioEngine = remember(context) { SacredAudioEngine(context) }
    val audioState by audioEngine.state.collectAsState()
    DisposableEffect(audioEngine) {
        onDispose { audioEngine.release() }
    }

    val mainViewModel: MuruganViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val repo = if (isGuestMode) {
                    null
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    MuruganFirestoreRepository(FirebaseFirestore.getInstance(databaseId))
                }
                MuruganViewModel(
                    repository = repo,
                    currentUserId = currentUserId,
                    initialDisplayName = userDisplayName,
                    isGuestMode = isGuestMode
                )
            }
        }
    )

    val aiViewModel: HinduAiAssistantViewModel = viewModel(key = "ai_$currentUserId")

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val entitlements by mainViewModel.entitlementsState.collectAsStateWithLifecycle()
    val liveChannelStatuses by mainViewModel.liveChannelStatuses.collectAsStateWithLifecycle()
    val aiDailyUsage by mainViewModel.aiDailyUsageState.collectAsStateWithLifecycle()
    val billingNotice by mainViewModel.billingNotice.collectAsStateWithLifecycle()
    val journalState by mainViewModel.journalState.collectAsStateWithLifecycle()
    val savedAnswersState by mainViewModel.savedAnswersState.collectAsStateWithLifecycle()
    val bookingRequestsState by mainViewModel.bookingRequestsState.collectAsStateWithLifecycle()
    val publicContent by mainViewModel.publicPublishedContent.collectAsStateWithLifecycle()
    val adminContentState by mainViewModel.adminContentState.collectAsStateWithLifecycle()
    val adminAuditLogs by mainViewModel.adminAuditLogsState.collectAsStateWithLifecycle()
    val aiKnowledgeSources by mainViewModel.aiKnowledgeSources.collectAsStateWithLifecycle()
    val userSupportTickets by mainViewModel.userSupportTickets.collectAsStateWithLifecycle()
    val allSupportTickets by mainViewModel.allSupportTickets.collectAsStateWithLifecycle()
    val announcements by mainViewModel.announcementsState.collectAsStateWithLifecycle()
    val isAdmin by mainViewModel.isAdmin.collectAsStateWithLifecycle()
    val streamChecks by mainViewModel.streamChecks.collectAsStateWithLifecycle()
    val statusBanner by mainViewModel.statusBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    val playBillingManager = remember(context) {
        GooglePlayBillingManager(
            context = context,
            idTokenProvider = { Firebase.auth.currentUser?.getIdToken(false)?.await()?.token },
            onStatusMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
        )
    }
    DisposableEffect(playBillingManager) {
        playBillingManager.startConnection()
        onDispose { playBillingManager.endConnection() }
    }

    LaunchedEffect(aiKnowledgeSources) {
        aiViewModel.updateDynamicKnowledgeSources(aiKnowledgeSources)
    }

    LaunchedEffect(mainViewModel) {
        aiViewModel.setCloudUsageRecorder { modelId, tokens, costMicros ->
            mainViewModel.recordCloudAiUsage(modelId, tokens, costMicros)
        }
    }

    var currentTab by remember { mutableStateOf(MainDestination.HOME) }
    var exploreInitialTab by remember { mutableStateOf(ExploreSubTab.ARUPADAI) }
    var exploreInitialTempleId by remember { mutableStateOf<String?>(null) }
    var bhaktiInitialTab by remember { mutableStateOf(BhaktiSubTab.KAVASAM) }
    var showVirtualTemple by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearBanner()
        }
    }

    val activeProfile = when (val st = profileState) {
        is DataUiState.Success -> st.data
        else -> UserDevotionalProfile(
            id = currentUserId,
            userId = currentUserId,
            displayName = userDisplayName.ifBlank { "Murugan Devotee" }
        )
    }

    if (showVirtualTemple) {
        VirtualTempleScreen(
            audioEngine = audioEngine,
            reducedMotion = activeProfile.reducedMotionEnabled,
            onBack = { showVirtualTemple = false },
            onStartJourney = {
                showVirtualTemple = false
                bhaktiInitialTab = BhaktiSubTab.SADHANA
                currentTab = MainDestination.BHAKTI
            }
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy)
    ) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = MidnightNavy,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                Column {
                    // Persistent Mini Audio Player Bar when chanting or tanpura drone is active
                    if (audioState.isPlaying || audioState.droneActive) {
                        Surface(
                            color = SanctumMaroon,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.8.dp, AntiqueGold.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SacredAudioVisualizer(
                                    isPlaying = true,
                                    reducedMotion = activeProfile.reducedMotionEnabled,
                                    barCount = 5
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = audioState.activeTitle.ifBlank { "Sacred Tanpura Drone" },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrightGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { audioEngine.stopAll() },
                                    modifier = Modifier.testTag("mini_audio_stop_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Stop,
                                        contentDescription = "Stop Sacred Audio",
                                        tint = AntiqueGold
                                    )
                                }
                            }
                        }
                    }

                    if (!useRail) {
                        NavigationBar(
                            containerColor = MidnightSurface,
                            contentColor = AntiqueGold
                        ) {
                            MainDestination.entries.forEach { dest ->
                                val selected = currentTab == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrightGold,
                                        selectedTextColor = BrightGold,
                                        indicatorColor = SanctumMaroon,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                                )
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
                if (useRail) {
                    NavigationRail(
                        containerColor = MidnightSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        MainDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrightGold,
                                    selectedTextColor = BrightGold,
                                    indicatorColor = SanctumMaroon,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (profileState is DataUiState.Loading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = AntiqueGold)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Entering Murugan Bhakti...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BrightGold
                                )
                            }
                        }
                    } else {
                        SacredTabTransition(
                            targetState = currentTab,
                            reducedMotion = activeProfile.reducedMotionEnabled
                        ) { destination ->
                            when (destination) {
                                MainDestination.HOME -> HomeScreen(
                                    profile = activeProfile,
                                    publishedContent = publicContent,
                                    recommendedCinema = mainViewModel.recommendedCinema(activeProfile),
                                    audioEngine = audioEngine,
                                    onEnterVirtualTemple = { showVirtualTemple = true },
                                    onOpenLiveDarshan = { currentTab = MainDestination.LIVE },
                                    onOpenArupadaiVeedu = { templeId ->
                                        exploreInitialTab = ExploreSubTab.ARUPADAI
                                        exploreInitialTempleId = templeId
                                        currentTab = MainDestination.EXPLORE
                                    },
                                    onOpenCinema = {
                                        exploreInitialTab = ExploreSubTab.CINEMA
                                        exploreInitialTempleId = null
                                        currentTab = MainDestination.EXPLORE
                                    },
                                    onOpenFestivals = {
                                        exploreInitialTab = ExploreSubTab.FESTIVALS
                                        exploreInitialTempleId = null
                                        currentTab = MainDestination.EXPLORE
                                    },
                                    onOpenKavasam = {
                                        bhaktiInitialTab = BhaktiSubTab.KAVASAM
                                        currentTab = MainDestination.BHAKTI
                                    },
                                    onOpenSadhana = {
                                        bhaktiInitialTab = BhaktiSubTab.SADHANA
                                        currentTab = MainDestination.BHAKTI
                                    },
                                    onOpenAiAssistant = {
                                        bhaktiInitialTab = BhaktiSubTab.AI_GUIDE
                                        currentTab = MainDestination.BHAKTI
                                    },
                                    onOpenProfile = { currentTab = MainDestination.PROFILE },
                                    onOpenLanguagePicker = { showLanguageDialog = true },
                                    announcements = announcements
                                )

                                MainDestination.LIVE -> LiveDarshanScreen(
                                    channels = mainViewModel.mergedLiveChannels(publicContent, liveChannelStatuses),
                                    favoriteStreamIds = activeProfile.favoriteStreamIds,
                                    streamChecks = streamChecks,
                                    onToggleFavorite = mainViewModel::toggleFavoriteStream,
                                    onVerifyPortal = mainViewModel::verifyStreamPortal,
                                    alertTempleIds = activeProfile.subscribedAlertTempleIds,
                                    onToggleTempleAlert = mainViewModel::toggleTempleAlert,
                                    reducedMotion = activeProfile.reducedMotionEnabled
                                )

                                MainDestination.EXPLORE -> ExploreScreen(
                                    initialTab = exploreInitialTab,
                                    initialTempleId = exploreInitialTempleId,
                                    profile = activeProfile,
                                    publishedContent = publicContent,
                                    bookingRequestsState = bookingRequestsState,
                                    onToggleTempleVisited = mainViewModel::toggleTempleVisited,
                                    onMarkVideoWatched = mainViewModel::markVideoWatched,
                                    onCreateBookingRequest = mainViewModel::createBookingRequest,
                                    onCancelBookingRequest = mainViewModel::cancelBookingRequest,
                                    onEnterVirtualTemple = { showVirtualTemple = true },
                                    onOpenLiveDarshan = { currentTab = MainDestination.LIVE }
                                )

                                MainDestination.BHAKTI -> BhaktiScreen(
                                    initialTab = bhaktiInitialTab,
                                    profile = activeProfile,
                                    journalState = journalState,
                                    audioEngine = audioEngine,
                                    aiViewModel = aiViewModel,
                                    onSelectLanguage = mainViewModel::setLanguage,
                                    onToggleVerseBookmark = mainViewModel::toggleVerseBookmark,
                                    onSaveKavasamProgress = mainViewModel::saveKavasamProgress,
                                    onIncrementJapa = { mainViewModel.incrementJapa(1L) },
                                    onResetTodayJapa = mainViewModel::resetTodayJapa,
                                    onSetJapaTarget = mainViewModel::setJapaTarget,
                                    onUpdateReminder = mainViewModel::updateReminder,
                                    onAddJournal = mainViewModel::addJournalEntry,
                                    onDeleteJournal = mainViewModel::deleteJournalEntry,
                                    onSaveAiAnswer = mainViewModel::saveAiAnswer
                                )

                                MainDestination.PROFILE -> ProfileScreen(
                                    isGuestMode = isGuestMode,
                                    userEmail = userEmail,
                                    isAdmin = isAdmin,
                                    profile = activeProfile,
                                    billingGateway = mainViewModel.billingGateway,
                                    serverEntitlements = entitlements,
                                    aiDailyUsage = aiDailyUsage,
                                    liveChannelStatuses = liveChannelStatuses,
                                    billingNotice = billingNotice,
                                    savedAnswersState = savedAnswersState,
                                    userSupportTickets = userSupportTickets,
                                    adminContentState = adminContentState,
                                    adminAuditLogs = adminAuditLogs,
                                    aiKnowledgeSources = aiKnowledgeSources,
                                    allSupportTickets = allSupportTickets,
                                    announcements = announcements,
                                    aiViewModel = aiViewModel,
                                    onSelectLanguage = mainViewModel::setLanguage,
                                    onSetPersonalization = mainViewModel::setPersonalizationEnabled,
                                    onSetReducedMotion = mainViewModel::setReducedMotionEnabled,
                                    onDeleteAllUserData = { deleteAuth ->
                                        mainViewModel.deleteAllMyData(deleteAuthAccount = deleteAuth) {
                                            if (deleteAuth && !isGuestMode) {
                                                signOutUser(credentialManager, scope)
                                            }
                                        }
                                    },
                                    onUpdateSubscription = { targetTier ->
                                        val activity = generateSequence(context) {
                                            (it as? android.content.ContextWrapper)?.baseContext
                                        }.filterIsInstance<android.app.Activity>().firstOrNull()
                                        val launchedPlay = if (
                                            activity != null &&
                                            targetTier != SubscriptionTier.FREE &&
                                            targetTier != SubscriptionTier.SANDBOX_PREMIUM
                                        ) {
                                            playBillingManager.launchPurchaseFlow(activity, targetTier)
                                        } else {
                                            false
                                        }
                                        if (!launchedPlay) {
                                            mainViewModel.updateSubscriptionTier(targetTier)
                                        }
                                    },
                                    onRestorePurchases = {
                                        playBillingManager.restorePlayPurchases { _, msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                        mainViewModel.restorePurchases()
                                    },
                                    onCancelSubscription = {
                                        val resolved = com.example.billing.EntitlementResolver.resolve(
                                            serverEntitlements = entitlements,
                                            clientProfileTierRaw = activeProfile.subscriptionTier
                                        )
                                        if (resolved.isProductionVerified) {
                                            playBillingManager.openPlaySubscriptionManagement(context, resolved.activeProductId)
                                        } else {
                                            mainViewModel.cancelSubscription()
                                        }
                                    },
                                    onSimulatePaymentFailure = { mainViewModel.simulatePaymentFailure() },
                                    onSubmitSupportTicket = mainViewModel::submitSupportTicket,
                                    onResolveSupportTicket = mainViewModel::resolveSupportTicket,
                                    onAddKnowledgeSource = mainViewModel::addAiKnowledgeSource,
                                    onDeleteKnowledgeSource = mainViewModel::deleteAiKnowledgeSource,
                                    onPublishAnnouncement = mainViewModel::publishAnnouncement,
                                    onDeleteAnnouncement = mainViewModel::deleteAnnouncement,
                                    onVerifyLiveStream = mainViewModel::verifyAndUpsertLiveStream,
                                    onDeleteSavedAnswer = mainViewModel::deleteSavedAnswer,
                                    onPublishAdminContent = mainViewModel::publishAdminContent,
                                    onApproveAdminContent = mainViewModel::approveAdminContent,
                                    onToggleAdminVisibility = mainViewModel::toggleAdminContentVisibility,
                                    onDeleteAdminContent = mainViewModel::deleteAdminContent,
                                    onSignInWithGoogle = {
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = { /* AuthStateListener switches to cloud profile */ },
                                            onAuthError = { msg ->
                                                scope.launch { snackbarHostState.showSnackbar(msg) }
                                            },
                                            scope = scope
                                        )
                                    },
                                    onSignOut = {
                                        audioEngine.stopAll()
                                        if (isGuestMode) {
                                            onExitGuestMode()
                                        } else {
                                            signOutUser(credentialManager, scope)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        val currentLang = AppLanguage.fromRaw(activeProfile.preferredLanguage)
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = MidnightElevated,
            title = {
                Text(
                    text = "Select Devotional Language",
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrightGold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == currentLang
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) SanctumMaroon else MidnightSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    mainViewModel.setLanguage(lang)
                                    showLanguageDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${lang.nativeLabel} · ${lang.displayName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) BrightGold else MaterialTheme.colorScheme.onSurface
                                )
                                if (selected) {
                                    Text("Active", style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Close", color = AntiqueGold)
                }
            }
        )
    }
}
