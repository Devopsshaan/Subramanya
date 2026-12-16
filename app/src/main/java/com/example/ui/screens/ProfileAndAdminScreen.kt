package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AdminAuditLog
import com.example.data.AdminContentType
import com.example.data.AdminPublishedContent
import com.example.data.AppLanguage
import com.example.data.BillingGateway
import com.example.data.SavedAiAnswer
import com.example.data.SubscriptionTier
import com.example.data.UserDevotionalProfile
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CarvedGranite
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PeacockEmerald
import com.example.ui.theme.PeacockLight
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.SanctumMaroon
import com.example.viewmodel.AdminDraftUiState
import com.example.viewmodel.DataUiState
import com.example.viewmodel.HinduAiAssistantViewModel

@Composable
fun ProfileScreen(
    isGuestMode: Boolean,
    userEmail: String,
    isAdmin: Boolean,
    profile: UserDevotionalProfile,
    billingGateway: BillingGateway,
    savedAnswersState: DataUiState<List<SavedAiAnswer>>,
    adminContentState: DataUiState<List<AdminPublishedContent>>,
    adminAuditLogs: List<AdminAuditLog>,
    aiViewModel: HinduAiAssistantViewModel,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSetPersonalization: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onDeleteAllUserData: () -> Unit,
    onUpdateSubscription: (SubscriptionTier) -> Unit,
    onDeleteSavedAnswer: (String) -> Unit,
    onPublishAdminContent: (
        AdminContentType,
        String,
        String,
        String,
        String,
        AppLanguage,
        String,
        String,
        Boolean,
        Boolean
    ) -> Unit,
    onApproveAdminContent: (AdminPublishedContent) -> Unit,
    onToggleAdminVisibility: (AdminPublishedContent) -> Unit,
    onDeleteAdminContent: (AdminPublishedContent) -> Unit,
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit
) {
    var showAdminStudio by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showAdminStudio && isAdmin) {
        AdminStudioScreen(
            adminContentState = adminContentState,
            adminAuditLogs = adminAuditLogs,
            aiViewModel = aiViewModel,
            onBack = { showAdminStudio = false },
            onPublish = onPublishAdminContent,
            onApprove = onApproveAdminContent,
            onToggleVisibility = onToggleAdminVisibility,
            onDelete = onDeleteAdminContent
        )
        return
    }

    val currentLang = AppLanguage.fromRaw(profile.preferredLanguage)
    val tier = SubscriptionTier.fromRaw(profile.subscriptionTier)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Account & Cloud Sync Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = SanctumMaroon.copy(alpha = 0.72f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AntiqueGold.copy(alpha = 0.45f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(AntiqueGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.displayName.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MidnightNavy
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = BrightGold
                            )
                            Text(
                                text = if (isGuestMode) "Guest Mode · Local Session" else userEmail.ifBlank { "Signed in with Google" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isGuestMode) Icons.Filled.CloudOff else Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = if (isGuestMode) AntiqueGold else PeacockLight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isGuestMode) "On-Device Preview · ${tier.label}" else "Cloud Sync Active · ${tier.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isGuestMode) AntiqueGold else PeacockLight
                                )
                            }
                        }
                    }

                    if (isGuestMode) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onSignInWithGoogle,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AntiqueGold,
                                contentColor = MidnightNavy
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_google_sign_in_button")
                        ) {
                            Text(
                                text = "Sign in with Google to Sync Cloud",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatChip(Modifier.weight(1f), "${profile.japaCountTotal}", "Total Japa")
                        StatChip(Modifier.weight(1f), "${profile.readingStreakDays}d", "Streak")
                        StatChip(Modifier.weight(1f), "${profile.visitedTemples.size}/6", "Abodes")
                        StatChip(Modifier.weight(1f), "${profile.bookmarkedVerseIds.size}", "Verses")
                    }
                }
            }
        }

        // Admin Studio Entry (Server-verified RBAC)
        if (isAdmin) {
            item {
                Surface(
                    onClick = { showAdminStudio = true },
                    shape = MaterialTheme.shapes.large,
                    color = MidnightElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, PeacockLight, MaterialTheme.shapes.large)
                        .testTag("open_admin_studio_button")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PeacockEmerald.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, null, tint = PeacockLight)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Admin Content Studio 3.0", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                            Text(
                                text = "AI-assisted drafting, human approval queue, live catalog publishing & immutable audit history.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Language Preferences (6 Languages)
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, AntiqueGold.copy(alpha = 0.25f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Multilingual Interface & Scripture", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Applies across Scripture Academy meanings, Cinema subtitles, and Hindu Knowledge Assistant responses.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = currentLang == lang,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text("${lang.nativeLabel} (${lang.displayName})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AntiqueGold,
                                    selectedLabelColor = MidnightNavy,
                                    containerColor = CarvedGranite,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }
        }

        // Privacy, Motion Accessibility & Self-Service Data Deletion
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, PeacockLight.copy(alpha = 0.35f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.PrivacyTip, null, tint = PeacockLight, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Privacy & Accessibility Controls", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Personalised Recommendations", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = "Tailor Devotional Cinema & scripture suggestions to your reading progress.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.personalizationEnabled,
                            onCheckedChange = onSetPersonalization,
                            colors = SwitchDefaults.colors(checkedThumbColor = MidnightNavy, checkedTrackColor = AntiqueGold),
                            modifier = Modifier.testTag("privacy_personalization_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Reduced Motion", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = "Disable ambient embers, parallax motion, and continuous 3D animations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.reducedMotionEnabled,
                            onCheckedChange = onSetReducedMotion,
                            colors = SwitchDefaults.colors(checkedThumbColor = MidnightNavy, checkedTrackColor = AntiqueGold),
                            modifier = Modifier.testTag("accessibility_reduced_motion_switch")
                        )
                    }

                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("delete_my_data_button")
                    ) {
                        Icon(Icons.Filled.DeleteForever, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isGuestMode) "Clear All Local Guest Data" else "Delete My Cloud Data",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        // Transparent Membership & Billing Gateway Disclosure
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AntiqueGold.copy(alpha = 0.35f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, null, tint = AntiqueGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Transparent Membership", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    }
                    Text(
                        text = "Provider: ${billingGateway.providerName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SaffronFlame
                    )
                    Text(
                        text = billingGateway.disclosureNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Free Tier always includes 3D Temple Darshan, Live Darshan directory, Scripture Academy, 108 Japa Sadhana, Family Journeys, and Festival Calendar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Current Entitlement: ${tier.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (tier == SubscriptionTier.SANDBOX_PREMIUM) PeacockLight else AntiqueGold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (tier == SubscriptionTier.FREE) {
                            Button(
                                onClick = { onUpdateSubscription(SubscriptionTier.SANDBOX_PREMIUM) },
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sandbox_upgrade_button")
                            ) {
                                Text("Preview Sandbox")
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onUpdateSubscription(SubscriptionTier.FREE) },
                                border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sandbox_cancel_button")
                            ) {
                                Text("Return to Free", color = BrightGold)
                            }
                        }

                        OutlinedButton(
                            onClick = { onUpdateSubscription(tier) },
                            border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("restore_purchase_button")
                        ) {
                            Text("Verify", color = BrightGold)
                        }
                    }
                }
            }
        }

        // Saved AI Answers Library
        item {
            Text(
                text = "Saved Hindu Knowledge Answers",
                style = MaterialTheme.typography.titleLarge,
                color = BrightGold
            )
        }

        when (savedAnswersState) {
            is DataUiState.Loading -> item {
                Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AntiqueGold)
                }
            }
            is DataUiState.Error -> item {
                Text(savedAnswersState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            is DataUiState.Success -> {
                if (savedAnswersState.data.isEmpty()) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MidnightElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Bookmark, null, tint = AntiqueGold)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Ask the Hindu Knowledge Assistant in Bhakti and tap 'Save' to build your personal scripture library.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(savedAnswersState.data, key = { it.id }) { item ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MidnightElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.8.dp, AntiqueGold.copy(alpha = 0.25f), MaterialTheme.shapes.medium)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.question, style = MaterialTheme.typography.titleSmall, color = BrightGold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(item.answer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                                IconButton(onClick = { onDeleteSavedAnswer(item.id) }) {
                                    Icon(Icons.Filled.Delete, "Remove Saved Answer", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sign Out / Exit Guest Button
        item {
            OutlinedButton(
                onClick = onSignOut,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isGuestMode) AntiqueGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = if (isGuestMode) BrightGold else MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isGuestMode) "Return to Sign-In Screen" else "Sign Out",
                    color = if (isGuestMode) BrightGold else MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MidnightElevated,
            title = {
                Text(
                    text = if (isGuestMode) "Clear Local Data?" else "Delete All Cloud Data?",
                    color = BrightGold
                )
            },
            text = {
                Text(
                    text = if (isGuestMode) {
                        "This resets your local Guest Mode Japa progress, journal entries, saved answers, and seva drafts."
                    } else {
                        "This permanently deletes your Firestore devotional profile, journal entries, saved AI answers, and seva drafts. This cannot be undone."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllUserData()
                    }
                ) {
                    Text("Delete Permanently", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = AntiqueGold)
                }
            }
        )
    }
}

@Composable
private fun StatChip(modifier: Modifier, value: String, label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MidnightNavy.copy(alpha = 0.75f),
        modifier = modifier.border(0.8.dp, AntiqueGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = BrightGold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private enum class AdminStudioTab(val label: String) {
    CREATE("Create & AI Draft"),
    QUEUE("Approval Queue"),
    AUDIT("Audit Log")
}

@Composable
private fun AdminStudioScreen(
    adminContentState: DataUiState<List<AdminPublishedContent>>,
    adminAuditLogs: List<AdminAuditLog>,
    aiViewModel: HinduAiAssistantViewModel,
    onBack: () -> Unit,
    onPublish: (
        AdminContentType,
        String,
        String,
        String,
        String,
        AppLanguage,
        String,
        String,
        Boolean,
        Boolean
    ) -> Unit,
    onApprove: (AdminPublishedContent) -> Unit,
    onToggleVisibility: (AdminPublishedContent) -> Unit,
    onDelete: (AdminPublishedContent) -> Unit
) {
    BackHandler { onBack() }

    val draftState by aiViewModel.adminDraftState.collectAsState()
    var activeTab by remember { mutableStateOf(AdminStudioTab.CREATE) }
    var selectedType by remember { mutableStateOf(AdminContentType.LIVE_STREAM) }
    var aiTopic by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Palani") }
    var mediaUrl by remember { mutableStateOf("https://") }
    var publishImmediately by remember { mutableStateOf(true) }
    var aiAssistedFlag by remember { mutableStateOf(false) }

    LaunchedEffect(draftState) {
        val ready = draftState as? AdminDraftUiState.Ready ?: return@LaunchedEffect
        title = ready.draft.title
        subtitle = ready.draft.subtitle
        category = ready.draft.category
        description = ready.draft.description
        aiAssistedFlag = true
        publishImmediately = false
        aiViewModel.clearAdminDraftState()
    }

    val itemsList = (adminContentState as? DataUiState.Success)?.data.orEmpty()
    val publishedCount = itemsList.count { it.visibility == "PUBLIC" && it.approvalStatus == "APPROVED" }
    val pendingCount = itemsList.count { it.approvalStatus == "PENDING_REVIEW" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back to Profile", tint = AntiqueGold)
                }
                Column {
                    Text("ADMIN CONTENT STUDIO 3.0", style = MaterialTheme.typography.labelSmall, color = PeacockLight)
                    Text("Editorial Governance & Publishing", style = MaterialTheme.typography.headlineSmall, color = BrightGold)
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatChip(Modifier.weight(1f), "${itemsList.size}", "Total")
                StatChip(Modifier.weight(1f), "$publishedCount", "Approved")
                StatChip(Modifier.weight(1f), "$pendingCount", "Pending Review")
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStudioTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SanctumMaroon,
                            selectedLabelColor = BrightGold,
                            containerColor = MidnightElevated,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }

        when (activeTab) {
            AdminStudioTab.CREATE -> {
                // Gemini AI Content Assistant for Admins (always gated by human approval)
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = SanctumMaroon.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PeacockLight.copy(alpha = 0.45f), MaterialTheme.shapes.large)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AutoAwesome, null, tint = PeacockLight, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Editorial Drafter (Human Review Mandatory)", style = MaterialTheme.typography.titleSmall, color = BrightGold)
                            }
                            OutlinedTextField(
                                value = aiTopic,
                                onValueChange = { aiTopic = it },
                                label = { Text("Topic (e.g., Aadi Krithigai at Thiruthani)") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = { aiViewModel.draftAdminContent(selectedType, aiTopic, AppLanguage.ENGLISH) },
                                enabled = aiTopic.isNotBlank() && draftState !is AdminDraftUiState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = PeacockEmerald, contentColor = BrightGold),
                                modifier = Modifier.height(48.dp)
                            ) {
                                if (draftState is AdminDraftUiState.Loading) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = BrightGold, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Drafting...")
                                } else {
                                    Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Draft with Gemini AI")
                                }
                            }
                            if (draftState is AdminDraftUiState.Error) {
                                Text(
                                    text = (draftState as AdminDraftUiState.Error).message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                // Publish Composer
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MidnightElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, AntiqueGold.copy(alpha = 0.4f), MaterialTheme.shapes.large)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Catalog Entry Composer", style = MaterialTheme.typography.titleMedium, color = BrightGold)

                            if (aiAssistedFlag) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = PeacockEmerald.copy(alpha = 0.28f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "AI-Assisted Draft detected: Saving places this item in the Approval Queue (PENDING_REVIEW) until a human administrator verifies and approves it.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightGold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AdminContentType.entries.forEach { type ->
                                    FilterChip(
                                        selected = selectedType == type,
                                        onClick = { selectedType = type },
                                        label = { Text(type.label, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Title") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_title_input")
                            )
                            OutlinedTextField(
                                value = subtitle,
                                onValueChange = { subtitle = it },
                                label = { Text("Location / Schedule / Date Note") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = category,
                                onValueChange = { category = it },
                                label = { Text("Category") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = mediaUrl,
                                onValueChange = { mediaUrl = it },
                                label = { Text("Official Temple Portal or Verified Channel URL") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Description & Authenticity Note") },
                                minLines = 3,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (!aiAssistedFlag) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (publishImmediately) "Publish Directly (Human Authored)" else "Save as Draft",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrightGold
                                    )
                                    Switch(
                                        checked = publishImmediately,
                                        onCheckedChange = { publishImmediately = it },
                                        colors = SwitchDefaults.colors(checkedThumbColor = MidnightNavy, checkedTrackColor = AntiqueGold)
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    if (title.isNotBlank()) {
                                        onPublish(
                                            selectedType,
                                            title,
                                            subtitle,
                                            description,
                                            category,
                                            AppLanguage.ENGLISH,
                                            mediaUrl,
                                            if (publishImmediately && !aiAssistedFlag) "PUBLISHED" else "DRAFT",
                                            publishImmediately && !aiAssistedFlag,
                                            aiAssistedFlag
                                        )
                                        title = ""
                                        subtitle = ""
                                        description = ""
                                        aiAssistedFlag = false
                                    }
                                },
                                enabled = title.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_publish_button")
                            ) {
                                Icon(Icons.Filled.Publish, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (aiAssistedFlag) "Submit AI Draft to Approval Queue"
                                    else if (publishImmediately) "Publish to User App"
                                    else "Save as Draft"
                                )
                            }
                        }
                    }
                }
            }

            AdminStudioTab.QUEUE -> {
                item {
                    Text("Approval Queue & Managed Catalog (${itemsList.size})", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                }
                items(itemsList, key = { it.id }) { item ->
                    val needsReview = item.approvalStatus == "PENDING_REVIEW"
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MidnightElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (needsReview) SaffronFlame else AntiqueGold.copy(alpha = 0.25f),
                                MaterialTheme.shapes.medium
                            )
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.contentType} · ${item.approvalStatus} · ${item.visibility}" +
                                            if (item.aiAssisted) " · AI DRAFT" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (needsReview) SaffronFlame else PeacockLight
                                    )
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, color = BrightGold)
                                    if (item.subtitle.isNotBlank()) {
                                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { onToggleVisibility(item) }) {
                                    Icon(
                                        imageVector = if (item.visibility == "PUBLIC") Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = "Toggle Publish Visibility",
                                        tint = AntiqueGold
                                    )
                                }
                                IconButton(onClick = { onDelete(item) }) {
                                    Icon(Icons.Filled.Delete, "Delete Content", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            if (needsReview) {
                                Button(
                                    onClick = { onApprove(item) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PeacockEmerald, contentColor = BrightGold),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Approve & Publish Live")
                                }
                            }
                        }
                    }
                }
            }

            AdminStudioTab.AUDIT -> {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.History, null, tint = AntiqueGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Immutable Admin Audit Log (${adminAuditLogs.size})", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    }
                }
                if (adminAuditLogs.isEmpty()) {
                    item {
                        Text(
                            text = "No audit events recorded yet. Every publish, approval, update, and deletion writes an immutable log record.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(adminAuditLogs, key = { it.id }) { log ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MidnightElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.8.dp, AntiqueGold.copy(alpha = 0.2f), MaterialTheme.shapes.medium)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${log.action} · ${log.targetType}", style = MaterialTheme.typography.labelSmall, color = PeacockLight)
                                Text(log.targetTitle, style = MaterialTheme.typography.titleSmall, color = BrightGold)
                                Text("Actor UID: ${log.actorUid.take(12)}...", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
