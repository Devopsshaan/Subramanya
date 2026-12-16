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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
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
import com.example.billing.EntitlementResolver
import com.example.data.AdminAnnouncement
import com.example.data.AdminAuditLog
import com.example.data.AdminContentType
import com.example.data.AdminPublishedContent
import com.example.data.AiDailyUsageRecord
import com.example.data.AiKnowledgeSource
import com.example.data.AppLanguage
import com.example.data.BillingGateway
import com.example.data.LiveChannelStatusRecord
import com.example.data.MuruganCatalog
import com.example.data.SavedAiAnswer
import com.example.data.ServerSubscriptionEntitlement
import com.example.data.StreamAvailabilityStatus
import com.example.data.SubscriptionTier
import com.example.data.SupportTicket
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
import com.example.viewmodel.AdminAiDraft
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
    serverEntitlements: List<ServerSubscriptionEntitlement> = emptyList(),
    aiDailyUsage: List<AiDailyUsageRecord> = emptyList(),
    liveChannelStatuses: List<LiveChannelStatusRecord> = emptyList(),
    billingNotice: String? = null,
    savedAnswersState: DataUiState<List<SavedAiAnswer>>,
    userSupportTickets: List<SupportTicket> = emptyList(),
    adminContentState: DataUiState<List<AdminPublishedContent>>,
    adminAuditLogs: List<AdminAuditLog>,
    aiKnowledgeSources: List<AiKnowledgeSource> = emptyList(),
    allSupportTickets: List<SupportTicket> = emptyList(),
    announcements: List<AdminAnnouncement> = emptyList(),
    aiViewModel: HinduAiAssistantViewModel,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSetPersonalization: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onDeleteAllUserData: (Boolean) -> Unit,
    onUpdateSubscription: (SubscriptionTier) -> Unit,
    onRestorePurchases: () -> Unit = {},
    onCancelSubscription: () -> Unit = {},
    onSimulatePaymentFailure: () -> Unit = {},
    onSubmitSupportTicket: (String, String, String) -> Unit = { _, _, _ -> },
    onResolveSupportTicket: (SupportTicket, String, String) -> Unit = { _, _, _ -> },
    onAddKnowledgeSource: (String, String, String, String, String, String) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteKnowledgeSource: (AiKnowledgeSource) -> Unit = {},
    onPublishAnnouncement: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteAnnouncement: (AdminAnnouncement) -> Unit = {},
    onVerifyLiveStream: (String, String, String, String, StreamAvailabilityStatus, String, String) -> Unit = { _, _, _, _, _, _, _ -> },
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
    var supportCategory by remember { mutableStateOf("Temple Info") }
    var supportSubject by remember { mutableStateOf("") }
    var supportMessage by remember { mutableStateOf("") }

    if (showAdminStudio && isAdmin) {
        AdminStudioScreen(
            adminContentState = adminContentState,
            adminAuditLogs = adminAuditLogs,
            aiKnowledgeSources = aiKnowledgeSources,
            allSupportTickets = allSupportTickets,
            announcements = announcements,
            liveChannelStatuses = liveChannelStatuses,
            aiViewModel = aiViewModel,
            onBack = { showAdminStudio = false },
            onPublish = onPublishAdminContent,
            onApprove = onApproveAdminContent,
            onToggleVisibility = onToggleAdminVisibility,
            onDelete = onDeleteAdminContent,
            onAddKnowledgeSource = onAddKnowledgeSource,
            onDeleteKnowledgeSource = onDeleteKnowledgeSource,
            onPublishAnnouncement = onPublishAnnouncement,
            onDeleteAnnouncement = onDeleteAnnouncement,
            onResolveSupportTicket = onResolveSupportTicket,
            onVerifyLiveStream = onVerifyLiveStream
        )
        return
    }

    val currentLang = AppLanguage.fromRaw(profile.preferredLanguage)
    val resolvedEntitlement = EntitlementResolver.resolve(
        serverEntitlements = serverEntitlements,
        clientProfileTierRaw = profile.subscriptionTier
    )
    val tier = resolvedEntitlement.effectiveTier
    val aiSessionUsage by aiViewModel.usageStats.collectAsState()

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
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_google_sign_in_button")
                        ) {
                            Text("Sign in with Google to Sync Cloud", style = MaterialTheme.typography.titleSmall)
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

        // Admin Dashboard 4.0 Entry (Pure server-controlled RBAC)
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
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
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
                            Text("Admin Dashboard 4.0", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                            Text(
                                text = "AI Content Studio (scripts & storyboards), Approval Queue, Live RAG Knowledge, Festival Alerts & Support Tickets.",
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
                        text = "Applies across Scripture Academy meanings, Cinema subtitles, and Hindu Knowledge AI 4.0.",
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

        // Transparent Multi-Tier Membership & Billing Architecture
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AntiqueGold.copy(alpha = 0.35f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, null, tint = AntiqueGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Transparent Membership & Plans", style = MaterialTheme.typography.titleMedium, color = BrightGold)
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
                        text = "Current Entitlement: ${tier.label} · ${resolvedEntitlement.statusBadge}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (resolvedEntitlement.isProductionVerified) PeacockLight else AntiqueGold
                    )
                    if (resolvedEntitlement.activeProductId != null) {
                        Text(
                            text = "Verified Play SKU: ${resolvedEntitlement.activeProductId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (billingNotice != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = billingNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // All 5 Transparent Plan Tiers with Play Store SKU separation
                    billingGateway.availablePlans.forEach { plan ->
                        val isCurrent = tier == plan.tier
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (isCurrent) SanctumMaroon.copy(alpha = 0.65f) else CarvedGranite.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    0.8.dp,
                                    if (isCurrent) AntiqueGold else AntiqueGold.copy(alpha = 0.22f),
                                    MaterialTheme.shapes.medium
                                )
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(plan.title, style = MaterialTheme.typography.titleSmall, color = BrightGold)
                                    Text(plan.priceDisplay, style = MaterialTheme.typography.labelMedium, color = PeacockLight)
                                }
                                Text(
                                    text = if (!plan.productId.isNullOrBlank()) "${plan.billingCycle} · Play SKU: ${plan.productId}" else plan.billingCycle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AntiqueGold
                                )
                                plan.features.forEach { feat ->
                                    Text("• $feat", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (plan.requiresPlayBilling) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedButton(
                                        onClick = { onUpdateSubscription(plan.tier) },
                                        border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Subscribe via Google Play", color = BrightGold, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }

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
                                onClick = onCancelSubscription,
                                border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sandbox_cancel_button")
                            ) {
                                Text(
                                    if (resolvedEntitlement.isProductionVerified) "Manage in Play" else "Exit Sandbox / Free",
                                    color = BrightGold
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onRestorePurchases,
                            border = androidx.compose.foundation.BorderStroke(1.dp, PeacockLight.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("restore_purchase_button")
                        ) {
                            Text("Restore", color = PeacockLight)
                        }
                    }

                    OutlinedButton(
                        onClick = onSimulatePaymentFailure,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("simulate_payment_failure_button")
                    ) {
                        Text("Test Payment Declined Recovery", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Cloud AI Usage & Cost Monitoring Card
        item {
            val totalCloudRequests = aiDailyUsage.sumOf { it.requestCount }
            val totalCloudTokens = aiDailyUsage.sumOf { it.estimatedTokens }
            val totalCloudCostUsd = aiDailyUsage.sumOf { it.estimatedCostMicrosUsd } / 1_000_000.0
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, PeacockLight.copy(alpha = 0.3f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = PeacockLight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Usage & Cost Telemetry", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    }
                    Text(
                        text = "Session: ${aiSessionUsage.queriesUsed}/${aiSessionUsage.maxSessionQueries} queries · ~${aiSessionUsage.estimatedTokens} tokens · ${aiSessionUsage.estimatedCostDisplay}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isGuestMode) {
                            "Sign in with Google to persist daily AI usage telemetry under /users/{uid}/ai_usage."
                        } else {
                            "Cloud Ledger (${aiDailyUsage.size} days): $totalCloudRequests requests · ~$totalCloudTokens tokens · ~$${String.format(java.util.Locale.US, "%.4f", totalCloudCostUsd)} est. USD"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Privacy, Motion Accessibility & Account / Cloud Data Deletion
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
                                text = "Disable ambient embers, parallax crossfade, and continuous 3D animations.",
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
                            text = if (isGuestMode) "Clear All Local Guest Data" else "Delete Account & Cloud Data",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        // Devotee Support & Temple Feedback Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, AntiqueGold.copy(alpha = 0.3f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SupportAgent, null, tint = AntiqueGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Devotee Support & Corrections", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Temple Info", "Stream Link", "Scripture", "Account").forEach { cat ->
                            FilterChip(
                                selected = supportCategory == cat,
                                onClick = { supportCategory = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = supportSubject,
                        onValueChange = { supportSubject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        colors = templeTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                    )
                    OutlinedTextField(
                        value = supportMessage,
                        onValueChange = { supportMessage = it },
                        label = { Text("Describe your question or temple schedule correction...") },
                        minLines = 2,
                        colors = templeTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("support_message_input")
                    )
                    Button(
                        onClick = {
                            onSubmitSupportTicket(supportCategory, supportSubject, supportMessage)
                            supportSubject = ""
                            supportMessage = ""
                        },
                        enabled = supportSubject.isNotBlank() && supportMessage.trim().length >= 5,
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_support_ticket_button")
                    ) {
                        Text("Submit Support Ticket")
                    }
                    if (userSupportTickets.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        userSupportTickets.take(3).forEach { ticket ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CarvedGranite.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${ticket.category} · ${ticket.status}", style = MaterialTheme.typography.labelSmall, color = PeacockLight)
                                    Text(ticket.subject, style = MaterialTheme.typography.titleSmall, color = BrightGold)
                                    if (ticket.adminResponse.isNotBlank()) {
                                        Text("Curator Reply: ${ticket.adminResponse}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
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
                                    text = "Ask Hindu Knowledge AI 4.0 in Bhakti and tap 'Save' to build your personal scripture library.",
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
                    text = if (isGuestMode) "Clear Local Data?" else "Delete Cloud Data & Account?",
                    color = BrightGold
                )
            },
            text = {
                Text(
                    text = if (isGuestMode) {
                        "This resets your local Guest Mode Japa progress, journal entries, saved answers, seva drafts, and support notes."
                    } else {
                        "This permanently deletes your Firestore devotional profile, journal entries, saved AI answers, seva drafts, support tickets, and requests Firebase account deletion. This cannot be undone."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllUserData(!isGuestMode)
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
    STUDIO("Studio 4.0"),
    QUEUE("Queue & Streams"),
    KNOWLEDGE("RAG & Alerts"),
    SUPPORT("Support & Audit")
}

@Composable
private fun AdminStudioScreen(
    adminContentState: DataUiState<List<AdminPublishedContent>>,
    adminAuditLogs: List<AdminAuditLog>,
    aiKnowledgeSources: List<AiKnowledgeSource>,
    allSupportTickets: List<SupportTicket>,
    announcements: List<AdminAnnouncement>,
    liveChannelStatuses: List<LiveChannelStatusRecord>,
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
    onDelete: (AdminPublishedContent) -> Unit,
    onAddKnowledgeSource: (String, String, String, String, String, String) -> Unit,
    onDeleteKnowledgeSource: (AiKnowledgeSource) -> Unit,
    onPublishAnnouncement: (String, String, String) -> Unit,
    onDeleteAnnouncement: (AdminAnnouncement) -> Unit,
    onResolveSupportTicket: (SupportTicket, String, String) -> Unit,
    onVerifyLiveStream: (String, String, String, String, StreamAvailabilityStatus, String, String) -> Unit
) {
    BackHandler { onBack() }

    val draftState by aiViewModel.adminDraftState.collectAsState()
    var activeTab by remember { mutableStateOf(AdminStudioTab.STUDIO) }
    var selectedType by remember { mutableStateOf(AdminContentType.LIVE_STREAM) }
    var studioLanguage by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var aiTopic by remember { mutableStateOf("") }
    var lastGeneratedPackage by remember { mutableStateOf<AdminAiDraft?>(null) }

    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Palani") }
    var mediaUrl by remember { mutableStateOf("https://") }
    var publishImmediately by remember { mutableStateOf(true) }
    var aiAssistedFlag by remember { mutableStateOf(false) }

    // Live Stream Verification Workflow state
    val defaultTempleStream = MuruganCatalog.liveDarshanChannels.first()
    var verifyChannelId by remember { mutableStateOf(defaultTempleStream.id) }
    var verifyTempleName by remember { mutableStateOf(defaultTempleStream.templeName) }
    var verifyYoutubeChannelId by remember { mutableStateOf(defaultTempleStream.channelId.orEmpty()) }
    var verifyVideoIdOrUrl by remember { mutableStateOf("") }
    var verifyStatus by remember { mutableStateOf(StreamAvailabilityStatus.OFFLINE) }
    var verifyScheduleNote by remember { mutableStateOf(defaultTempleStream.dailySchedule) }
    var verifyPortalUrl by remember { mutableStateOf(defaultTempleStream.officialWebsiteUrl) }

    // RAG Knowledge composer state
    var ragScripture by remember { mutableStateOf("") }
    var ragTradition by remember { mutableStateOf("Tamil Kaumaram") }
    var ragTopic by remember { mutableStateOf("") }
    var ragSummary by remember { mutableStateOf("") }
    var ragCommentary by remember { mutableStateOf("") }
    var ragKeywords by remember { mutableStateOf("") }

    // Festival Alert composer state
    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var alertCategory by remember { mutableStateOf("Festival Alert") }

    // Support response text state
    var replyDraft by remember { mutableStateOf("") }

    LaunchedEffect(draftState) {
        val ready = draftState as? AdminDraftUiState.Ready ?: return@LaunchedEffect
        lastGeneratedPackage = ready.draft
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
    val openTicketsCount = allSupportTickets.count { it.status != "RESOLVED" }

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
                    Text("ADMIN DASHBOARD 4.2", style = MaterialTheme.typography.labelSmall, color = PeacockLight)
                    Text("AI Content Studio & Governance", style = MaterialTheme.typography.headlineSmall, color = BrightGold)
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip(Modifier.weight(1f), "$publishedCount", "Live")
                StatChip(Modifier.weight(1f), "$pendingCount", "Queue")
                StatChip(Modifier.weight(1f), "${16 + aiKnowledgeSources.size}", "RAG Docs")
                StatChip(Modifier.weight(1f), "$openTicketsCount", "Tickets")
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
            AdminStudioTab.STUDIO -> {
                // Gemini Structured AI Studio 4.2 Multilingual Package Generator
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
                                Text("AI Production Studio 4.2 (Structured JSON)", style = MaterialTheme.typography.titleSmall, color = BrightGold)
                            }
                            Text(
                                text = "Generates catalog metadata, video script, storyboard scenes, subtitles, narration cue, and scripture quiz in 6 Indian languages. Human approval is enforced before public release.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AppLanguage.entries.forEach { lang ->
                                    FilterChip(
                                        selected = studioLanguage == lang,
                                        onClick = { studioLanguage = lang },
                                        label = { Text(lang.nativeLabel, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AntiqueGold,
                                            selectedLabelColor = MidnightNavy,
                                            containerColor = MidnightNavy,
                                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = aiTopic,
                                onValueChange = { aiTopic = it },
                                label = { Text("Topic (e.g., Skanda Sashti at Tiruchendur)") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = { aiViewModel.draftAdminContent(selectedType, aiTopic, studioLanguage) },
                                enabled = aiTopic.isNotBlank() && draftState !is AdminDraftUiState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = PeacockEmerald, contentColor = BrightGold),
                                modifier = Modifier.height(48.dp)
                            ) {
                                if (draftState is AdminDraftUiState.Loading) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = BrightGold, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Generating Package...")
                                } else {
                                    Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Generate ${studioLanguage.displayName} Package")
                                }
                            }
                            if (draftState is AdminDraftUiState.Error) {
                                Text(
                                    text = (draftState as AdminDraftUiState.Error).message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            lastGeneratedPackage?.let { pkg ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MidnightNavy.copy(alpha = 0.8f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text(pkg.disclosureNote, style = MaterialTheme.typography.labelSmall, color = SaffronFlame)
                                        if (pkg.videoScript.isNotBlank()) {
                                            Text("Script: ${pkg.videoScript}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                        if (pkg.narrationScript.isNotBlank()) {
                                            Text("Narration Cue: ${pkg.narrationScript}", style = MaterialTheme.typography.bodySmall, color = AntiqueGold)
                                        }
                                        if (pkg.storyboardScenes.isNotEmpty()) {
                                            Text("Storyboard:", style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
                                            pkg.storyboardScenes.forEachIndexed { idx, scene ->
                                                Text("${idx + 1}. $scene", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        if (pkg.subtitleLines.isNotEmpty()) {
                                            Text("Subtitles: ${pkg.subtitleLines.joinToString(" | ")}", style = MaterialTheme.typography.bodySmall, color = PeacockLight)
                                        }
                                        if (pkg.quizQuestion.isNotBlank()) {
                                            Text("Quiz: ${pkg.quizQuestion}", style = MaterialTheme.typography.bodySmall, color = BrightGold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Catalog Composer (supports Official Portal URL OR verified YouTube Video ID/URL)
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
                                        text = "AI-Assisted Package: Enforced as PENDING_REVIEW + ADMIN_ONLY in Firestore rules until a human administrator approves it.",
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
                                modifier = Modifier.fillMaxWidth().testTag("admin_title_input")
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
                                label = { Text("Official Portal URL or Verified YouTube Video ID / Watch URL") },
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
                                            studioLanguage,
                                            mediaUrl,
                                            if (publishImmediately && !aiAssistedFlag) "PUBLISHED" else "DRAFT",
                                            publishImmediately && !aiAssistedFlag,
                                            aiAssistedFlag
                                        )
                                        title = ""
                                        subtitle = ""
                                        description = ""
                                        aiAssistedFlag = false
                                        lastGeneratedPackage = null
                                    }
                                },
                                enabled = title.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_publish_button")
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
                // Admin Live Darshan Stream Verification Workflow (/live_channel_status/{channelId})
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MidnightElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PeacockLight.copy(alpha = 0.45f), MaterialTheme.shapes.large)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Official Live Darshan Verification Workflow", style = MaterialTheme.typography.titleSmall, color = BrightGold)
                            Text(
                                text = "Verify official temple YouTube channel IDs (UC...), set LIVE/UPCOMING/OFFLINE/SOURCE_UNAVAILABLE state, and attach an 11-char verified YouTube video ID. LIVE without a valid video ID is automatically downgraded to SOURCE_UNAVAILABLE.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                MuruganCatalog.liveDarshanChannels.forEach { ch ->
                                    FilterChip(
                                        selected = verifyChannelId == ch.id,
                                        onClick = {
                                            verifyChannelId = ch.id
                                            verifyTempleName = ch.templeName
                                            verifyYoutubeChannelId = ch.channelId.orEmpty()
                                            verifyScheduleNote = ch.dailySchedule
                                            verifyPortalUrl = ch.officialWebsiteUrl
                                            val existing = liveChannelStatuses.firstOrNull { it.id == ch.id }
                                            verifyVideoIdOrUrl = existing?.verifiedVideoId.orEmpty()
                                            verifyStatus = existing?.let {
                                                StreamAvailabilityStatus.entries.firstOrNull { e -> e.name == it.status }
                                            } ?: ch.status
                                        },
                                        label = { Text(ch.templeName.substringBefore(" "), style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            Text(
                                text = "Selected: $verifyTempleName ($verifyChannelId)",
                                style = MaterialTheme.typography.labelSmall,
                                color = PeacockLight
                            )
                            OutlinedTextField(
                                value = verifyYoutubeChannelId,
                                onValueChange = { verifyYoutubeChannelId = it },
                                label = { Text("Official YouTube Channel ID (UC... 24 chars)") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = verifyVideoIdOrUrl,
                                onValueChange = { verifyVideoIdOrUrl = it },
                                label = { Text("Verified YouTube Video ID or Watch URL (required for LIVE)") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StreamAvailabilityStatus.entries.forEach { st ->
                                    FilterChip(
                                        selected = verifyStatus == st,
                                        onClick = { verifyStatus = st },
                                        label = { Text(st.badgeText, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = verifyScheduleNote,
                                onValueChange = { verifyScheduleNote = it },
                                label = { Text("Verified Schedule / Broadcast Note") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onVerifyLiveStream(
                                        verifyChannelId,
                                        verifyTempleName,
                                        verifyYoutubeChannelId,
                                        verifyVideoIdOrUrl,
                                        verifyStatus,
                                        verifyScheduleNote,
                                        verifyPortalUrl
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PeacockEmerald, contentColor = BrightGold),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_verify_stream_button")
                            ) {
                                Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Verified Live Status")
                            }
                            if (liveChannelStatuses.isNotEmpty()) {
                                liveChannelStatuses.take(6).forEach { rec ->
                                    Text(
                                        text = "• ${rec.templeName}: ${rec.status}" +
                                            if (rec.verifiedVideoId.isNotBlank()) " (Video: ${rec.verifiedVideoId})" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AntiqueGold
                                    )
                                }
                            }
                        }
                    }
                }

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
                            .border(1.dp, if (needsReview) SaffronFlame else AntiqueGold.copy(alpha = 0.25f), MaterialTheme.shapes.medium)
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

            AdminStudioTab.KNOWLEDGE -> {
                // Live Festival Alert Publisher (no APK update required)
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MidnightElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SaffronFlame.copy(alpha = 0.45f), MaterialTheme.shapes.large)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Campaign, null, tint = SaffronFlame, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Push Live Festival / Temple Alert", style = MaterialTheme.typography.titleSmall, color = BrightGold)
                            }
                            OutlinedTextField(
                                value = alertTitle,
                                onValueChange = { alertTitle = it },
                                label = { Text("Alert Headline (e.g., Skanda Sashti Kavasam Live)") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = alertMessage,
                                onValueChange = { alertMessage = it },
                                label = { Text("Devotee Notification Message") },
                                minLines = 2,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onPublishAnnouncement(alertTitle, alertMessage, alertCategory)
                                    alertTitle = ""
                                    alertMessage = ""
                                },
                                enabled = alertTitle.isNotBlank() && alertMessage.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Publish Alert to Home Screen")
                            }
                            announcements.forEach { alert ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(alert.title, style = MaterialTheme.typography.labelMedium, color = BrightGold)
                                        Text(alert.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onDeleteAnnouncement(alert) }) {
                                        Icon(Icons.Filled.Delete, "Delete Alert", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }

                // Live AI Knowledge Base (RAG) Editor
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MidnightElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PeacockLight.copy(alpha = 0.45f), MaterialTheme.shapes.large)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LibraryBooks, null, tint = PeacockLight, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Knowledge Base (RAG Sources: ${16 + aiKnowledgeSources.size})", style = MaterialTheme.typography.titleSmall, color = BrightGold)
                            }
                            OutlinedTextField(
                                value = ragScripture,
                                onValueChange = { ragScripture = it },
                                label = { Text("Primary Scripture / Text Name") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = ragTopic,
                                onValueChange = { ragTopic = it },
                                label = { Text("Topic Heading") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = ragKeywords,
                                onValueChange = { ragKeywords = it },
                                label = { Text("Keywords (comma-separated)") },
                                singleLine = true,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = ragSummary,
                                onValueChange = { ragSummary = it },
                                label = { Text("Verified Primary Summary (10+ chars)") },
                                minLines = 2,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = ragCommentary,
                                onValueChange = { ragCommentary = it },
                                label = { Text("Traditional Commentary") },
                                minLines = 2,
                                colors = templeTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onAddKnowledgeSource(ragScripture, ragTradition, ragTopic, ragSummary, ragCommentary, ragKeywords)
                                    ragScripture = ""
                                    ragTopic = ""
                                    ragSummary = ""
                                    ragCommentary = ""
                                    ragKeywords = ""
                                },
                                enabled = ragScripture.isNotBlank() && ragTopic.isNotBlank() && ragSummary.trim().length >= 10,
                                colors = ButtonDefaults.buttonColors(containerColor = PeacockEmerald, contentColor = BrightGold),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Add Verified RAG Source")
                            }
                        }
                    }
                }

                items(aiKnowledgeSources, key = { it.id }) { src ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MidnightElevated,
                        modifier = Modifier.fillMaxWidth().border(0.8.dp, PeacockLight.copy(alpha = 0.25f), MaterialTheme.shapes.medium)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(src.scripture, style = MaterialTheme.typography.labelSmall, color = PeacockLight)
                                Text(src.topic, style = MaterialTheme.typography.titleSmall, color = BrightGold)
                                Text(src.primarySummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteKnowledgeSource(src) }) {
                                Icon(Icons.Filled.Delete, "Delete RAG Source", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            AdminStudioTab.SUPPORT -> {
                item {
                    Text("Devotee Support Tickets (${allSupportTickets.size})", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                }
                if (allSupportTickets.isEmpty()) {
                    item {
                        Text(
                            text = "No devotee support tickets waiting right now.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(allSupportTickets, key = { it.id }) { ticket ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MidnightElevated,
                            modifier = Modifier.fillMaxWidth().border(0.8.dp, AntiqueGold.copy(alpha = 0.3f), MaterialTheme.shapes.medium)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${ticket.category} · ${ticket.status} · ${ticket.userDisplayName}", style = MaterialTheme.typography.labelSmall, color = PeacockLight)
                                Text(ticket.subject, style = MaterialTheme.typography.titleSmall, color = BrightGold)
                                Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                if (ticket.status != "RESOLVED") {
                                    OutlinedTextField(
                                        value = replyDraft,
                                        onValueChange = { replyDraft = it },
                                        label = { Text("Curator reply") },
                                        singleLine = true,
                                        colors = templeTextFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            onResolveSupportTicket(
                                                ticket,
                                                "RESOLVED",
                                                replyDraft.ifBlank { "Thank you — reviewed and updated by Murugan Bhakti curators." }
                                            )
                                            replyDraft = ""
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PeacockEmerald, contentColor = BrightGold),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Mark Resolved")
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.History, null, tint = AntiqueGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Immutable Admin Audit Log (${adminAuditLogs.size})", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    }
                }
                if (adminAuditLogs.isEmpty()) {
                    item {
                        Text(
                            text = "No audit events recorded yet. Every publish, approval, RAG edit, alert, and ticket resolution writes an immutable log record.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(adminAuditLogs, key = { it.id }) { log ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MidnightElevated,
                            modifier = Modifier.fillMaxWidth().border(0.8.dp, AntiqueGold.copy(alpha = 0.2f), MaterialTheme.shapes.medium)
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
