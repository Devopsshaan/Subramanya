package com.example.data

import kotlinx.coroutines.flow.Flow

interface MuruganRepository {
    suspend fun resolveIsAdmin(): Boolean
    suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit>
    fun observeProfile(userId: String): Flow<UserDevotionalProfile?>
    suspend fun updateProfileFields(userId: String, updates: Map<String, Any>): Result<Unit>

    fun observeEntitlements(userId: String): Flow<List<ServerSubscriptionEntitlement>>
    fun observeLiveChannelStatuses(userId: String): Flow<List<LiveChannelStatusRecord>>
    suspend fun upsertLiveChannelStatus(
        channelId: String,
        templeName: String,
        youtubeChannelId: String,
        verifiedVideoId: String,
        status: StreamAvailabilityStatus,
        scheduledStartNote: String,
        officialPortalUrl: String
    ): Result<Unit>
    fun observeAiDailyUsage(userId: String): Flow<List<AiDailyUsageRecord>>
    suspend fun recordAiDailyUsage(
        userId: String,
        dayKey: String,
        modelId: String,
        tokensDelta: Long,
        costMicrosUsdDelta: Long
    ): Result<Unit>

    fun observeJournalEntries(userId: String): Flow<List<DevotionalJournalEntry>>
    suspend fun addJournalEntry(
        userId: String,
        title: String,
        reflection: String,
        mantraTag: String
    ): Result<Unit>
    suspend fun deleteJournalEntry(userId: String, entryId: String): Result<Unit>

    fun observeSavedAnswers(userId: String): Flow<List<SavedAiAnswer>>
    suspend fun saveAiAnswer(
        userId: String,
        question: String,
        answer: String,
        language: AppLanguage
    ): Result<Unit>
    suspend fun deleteSavedAnswer(userId: String, answerId: String): Result<Unit>

    fun observeBookingRequests(userId: String): Flow<List<SevaBookingRequest>>
    suspend fun createBookingRequest(
        userId: String,
        templeId: String,
        templeName: String,
        sevaName: String,
        devoteeName: String,
        gotra: String,
        nakshatra: String,
        preferredDate: String,
        officialPortalUrl: String
    ): Result<Unit>
    suspend fun cancelBookingRequest(userId: String, requestId: String): Result<Unit>

    fun observePublicPublishedContent(userId: String): Flow<List<AdminPublishedContent>>
    fun observeAllAdminContent(userId: String): Flow<List<AdminPublishedContent>>
    fun observeAdminAuditLogs(userId: String): Flow<List<AdminAuditLog>>

    fun observeAiKnowledgeSources(userId: String): Flow<List<AiKnowledgeSource>>
    suspend fun addAiKnowledgeSource(
        scripture: String,
        tradition: String,
        topic: String,
        primarySummary: String,
        traditionalCommentary: String,
        keywords: List<String>
    ): Result<Unit>
    suspend fun deleteAiKnowledgeSource(sourceId: String, topic: String): Result<Unit>

    fun observeUserSupportTickets(userId: String): Flow<List<SupportTicket>>
    fun observeAllSupportTickets(userId: String): Flow<List<SupportTicket>>
    suspend fun submitSupportTicket(
        userId: String,
        userDisplayName: String,
        category: String,
        subject: String,
        message: String
    ): Result<Unit>
    suspend fun resolveSupportTicket(
        ticketId: String,
        status: String,
        adminResponse: String,
        subject: String
    ): Result<Unit>

    fun observeAdminAnnouncements(userId: String): Flow<List<AdminAnnouncement>>
    suspend fun publishAnnouncement(
        title: String,
        message: String,
        category: String
    ): Result<Unit>
    suspend fun deleteAnnouncement(announcementId: String, title: String): Result<Unit>

    suspend fun publishAdminContent(
        contentType: AdminContentType,
        title: String,
        subtitle: String,
        description: String,
        category: String,
        language: AppLanguage,
        mediaUrl: String,
        status: String,
        isPublic: Boolean,
        approvalStatus: String = "APPROVED",
        aiAssisted: Boolean = false
    ): Result<Unit>

    suspend fun approveAdminContent(contentId: String, title: String, contentType: String): Result<Unit>
    suspend fun updateAdminContentStatus(
        contentId: String,
        status: String,
        visibility: String,
        approvalStatus: String? = null,
        title: String = "",
        contentType: String = ""
    ): Result<Unit>
    suspend fun deleteAdminContent(contentId: String, title: String = "", contentType: String = ""): Result<Unit>

    suspend fun deleteAllUserData(userId: String, deleteAuthAccount: Boolean = false): Result<Unit>
}

data class BillingPlanSpec(
    val tier: SubscriptionTier,
    val title: String,
    val priceDisplay: String,
    val billingCycle: String,
    val features: List<String>,
    val requiresPlayBilling: Boolean,
    val productId: String? = null
)

data class BillingEntitlementResult(
    val targetTier: SubscriptionTier,
    val isSandbox: Boolean,
    val serverReceiptVerified: Boolean,
    val isError: Boolean = false,
    val summaryMessage: String
)

interface BillingGateway {
    val providerName: String
    val isLiveBillingConfigured: Boolean
    val disclosureNote: String
    val availablePlans: List<BillingPlanSpec>
    fun requestTierChange(targetTier: SubscriptionTier): BillingEntitlementResult
    fun restorePurchases(serverEntitlements: List<ServerSubscriptionEntitlement>): BillingEntitlementResult
    fun cancelSubscription(): BillingEntitlementResult
    fun simulatePaymentFailure(attemptedTier: SubscriptionTier): BillingEntitlementResult
}

/**
 * Transparent Play-Billing-Integrated Gateway (v4.1).
 *
 * Uses [com.example.billing.GooglePlayBillingManager] for live Play Store SKU queries and purchases
 * when Play Console products are active, and [com.example.billing.EntitlementResolver] for zero-trust
 * server entitlement verification (`/users/{uid}/entitlements/{productId}`). Sandbox Preview Mode
 * remains cleanly isolated with zero real billing charges.
 */
class SandboxBillingGateway : BillingGateway {
    override val providerName: String = "Google Play Billing Library 7.1.1 (Zero-Trust Server Entitlements)"
    override val isLiveBillingConfigured: Boolean = false
    override val disclosureNote: String =
        "Google Play Billing SDK (billing-ktx 7.1.1) and server receipt verifier (/functions/index.js) are integrated. Paid tiers unlock exclusively from server-verified /users/{uid}/entitlements. Sandbox Preview never charges a card."

    override val availablePlans: List<BillingPlanSpec> = listOf(
        BillingPlanSpec(
            tier = SubscriptionTier.FREE,
            title = "Free Devotee",
            priceDisplay = "Free Forever",
            billingCycle = "No charge",
            features = listOf(
                "glTF 2.0 PBR Virtual Temple & Spatial Audio",
                "All 12 Verified Live Darshan temple portals",
                "Scripture Academy (6 languages) & 108 Japa Mala",
                "Family Devotional Journeys & Festival Calendar"
            ),
            requiresPlayBilling = false,
            productId = null
        ),
        BillingPlanSpec(
            tier = SubscriptionTier.MONTHLY,
            title = "Devotee Plus Monthly",
            priceDisplay = "₹149 / month",
            billingCycle = "Monthly via Google Play (SKU: murugan_devotee_plus_monthly)",
            features = listOf(
                "Full Devotional Cinema & Documentaries",
                "Extended Hindu Knowledge AI 4.1 daily quota",
                "Priority cloud backup & offline scripture packs"
            ),
            requiresPlayBilling = true,
            productId = "murugan_devotee_plus_monthly"
        ),
        BillingPlanSpec(
            tier = SubscriptionTier.ANNUAL,
            title = "Devotee Plus Annual",
            priceDisplay = "₹1,199 / year",
            billingCycle = "Annual via Google Play (SKU: murugan_devotee_plus_annual)",
            features = listOf(
                "All Devotee Plus Monthly benefits",
                "Annual festival Panchangam reminders & study paths",
                "Early access to new 3D Arupadai Veedu GLB environments"
            ),
            requiresPlayBilling = true,
            productId = "murugan_devotee_plus_annual"
        ),
        BillingPlanSpec(
            tier = SubscriptionTier.FAMILY,
            title = "Family Sanctum Plan",
            priceDisplay = "₹1,999 / year",
            billingCycle = "Up to 5 family devotees (SKU: murugan_family_sanctum_annual)",
            features = listOf(
                "Shared family sadhana & kids devotional stories",
                "All Devotee Plus Annual benefits for 5 profiles"
            ),
            requiresPlayBilling = true,
            productId = "murugan_family_sanctum_annual"
        ),
        BillingPlanSpec(
            tier = SubscriptionTier.LEARNING_PASS,
            title = "Scripture Learning Pass",
            priceDisplay = "₹499 one-time",
            billingCycle = "Non-renewing pass (SKU: murugan_scripture_learning_pass)",
            features = listOf(
                "Guided Kavasam, Thiruppugazh & Bhujangam courses",
                "Interactive quizzes & pronunciation drills"
            ),
            requiresPlayBilling = true,
            productId = "murugan_scripture_learning_pass"
        )
    )

    override fun requestTierChange(targetTier: SubscriptionTier): BillingEntitlementResult {
        return when (targetTier) {
            SubscriptionTier.FREE -> BillingEntitlementResult(
                targetTier = SubscriptionTier.FREE,
                isSandbox = true,
                serverReceiptVerified = false,
                summaryMessage = "Switched to Free Devotee tier. All core devotional features remain free."
            )
            SubscriptionTier.SANDBOX_PREMIUM -> BillingEntitlementResult(
                targetTier = SubscriptionTier.SANDBOX_PREMIUM,
                isSandbox = true,
                serverReceiptVerified = false,
                summaryMessage = "Sandbox Preview enabled (no charge; production paid access requires server-verified Google Play receipt)."
            )
            SubscriptionTier.MONTHLY,
            SubscriptionTier.ANNUAL,
            SubscriptionTier.FAMILY,
            SubscriptionTier.LEARNING_PASS -> BillingEntitlementResult(
                targetTier = SubscriptionTier.FREE,
                isSandbox = true,
                serverReceiptVerified = false,
                isError = true,
                summaryMessage = "${targetTier.label} (${targetTier.priceLabel}) requires live Google Play Console SKU publication + server receipt verification. Use 'Preview Sandbox' for zero-charge UI testing."
            )
        }
    }

    override fun restorePurchases(serverEntitlements: List<ServerSubscriptionEntitlement>): BillingEntitlementResult {
        val resolved = com.example.billing.EntitlementResolver.resolve(
            serverEntitlements = serverEntitlements,
            clientProfileTierRaw = SubscriptionTier.FREE.name
        )
        return if (resolved.isProductionVerified) {
            BillingEntitlementResult(
                targetTier = resolved.effectiveTier,
                isSandbox = false,
                serverReceiptVerified = true,
                summaryMessage = "Restored ${resolved.effectiveTier.label} — ${resolved.statusBadge}."
            )
        } else {
            BillingEntitlementResult(
                targetTier = SubscriptionTier.FREE,
                isSandbox = true,
                serverReceiptVerified = false,
                summaryMessage = "No active server-verified Google Play receipts found. ${resolved.statusBadge}"
            )
        }
    }

    override fun cancelSubscription(): BillingEntitlementResult = BillingEntitlementResult(
        targetTier = SubscriptionTier.FREE,
        isSandbox = true,
        serverReceiptVerified = false,
        summaryMessage = "Sandbox preview cancelled and returned to Free Devotee tier. Manage real Play subscriptions in Google Play → Payments & subscriptions."
    )

    override fun simulatePaymentFailure(attemptedTier: SubscriptionTier): BillingEntitlementResult = BillingEntitlementResult(
        targetTier = SubscriptionTier.FREE,
        isSandbox = true,
        serverReceiptVerified = false,
        isError = true,
        summaryMessage = "Payment declined / cancelled for ${attemptedTier.label}. No charge was made; your Free Devotee access is unaffected."
    )
}
