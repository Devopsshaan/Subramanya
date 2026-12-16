package com.example.data

import kotlinx.coroutines.flow.Flow

interface MuruganRepository {
    suspend fun resolveIsAdmin(): Boolean
    suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit>
    fun observeProfile(userId: String): Flow<UserDevotionalProfile?>
    suspend fun updateProfileFields(userId: String, updates: Map<String, Any>): Result<Unit>

    fun observeEntitlements(userId: String): Flow<List<ServerSubscriptionEntitlement>>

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
    val requiresPlayBilling: Boolean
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
 * Transparent Play-Billing-Ready Gateway.
 *
 * Production paid tiers (Monthly, Annual, Family, Learning Pass) require Google Play Billing Library
 * merchant registration + a backend Play Developer API receipt verifier writing to
 * `/users/{uid}/entitlements/{id}`. Until connected, paid checkout attempts fail transparently
 * without fabricating charges, while Sandbox Preview lets users test membership UI honestly.
 */
class SandboxBillingGateway : BillingGateway {
    override val providerName: String = "Google Play Billing Ready (Sandbox Mode Active)"
    override val isLiveBillingConfigured: Boolean = false
    override val disclosureNote: String =
        "Real payments require Google Play Console merchant registration and a server-side Play Developer API receipt verifier writing to /users/{uid}/entitlements. No card is charged in Sandbox Mode."

    override val availablePlans: List<BillingPlanSpec> = listOf(
        BillingPlanSpec(
            tier = SubscriptionTier.FREE,
            title = "Free Devotee",
            priceDisplay = "Free Forever",
            billingCycle = "No charge",
            features = listOf(
                "3D PBR Virtual Temple & Spatial Audio",
                "All 12 Verified Live Darshan temple portals",
                "Scripture Academy (6 languages) & 108 Japa Mala",
                "Family Devotional Journeys & Festival Calendar"
            ),
            requiresPlayBilling = false
        ),
        BillingPlanSpec(
            tier = SubscriptionTier.MONTHLY,
            title = "Devotee Plus Monthly",
            priceDisplay = "₹149 / month",
            billingCycle = "Monthly via Google Play",
            features = listOf(
                "Full Devotional Cinema & Documentaries",
                "Extended Hindu Knowledge AI 4.0 daily quota",
                "Priority cloud backup & offline scripture packs"
            ),
            requiresPlayBilling = true
        ),
        BillingPlanSpec(
            tier = SubscriptionTier.ANNUAL,
            title = "Devotee Plus Annual",
            priceDisplay = "₹1,199 / year",
            billingCycle = "Annual via Google Play (Save 33%)",
            features = listOf(
                "All Devotee Plus Monthly benefits",
                "Annual festival Panchangam reminders & study paths",
                "Early access to new 3D Arupadai Veedu environments"
            ),
            requiresPlayBilling = true
        ),
        BillingPlanSpec(
            tier = SubscriptionTier.FAMILY,
            title = "Family Sanctum Plan",
            priceDisplay = "₹1,999 / year",
            billingCycle = "Up to 5 family devotees via Google Play",
            features = listOf(
                "Shared family sadhana & kids devotional stories",
                "All Devotee Plus Annual benefits for 5 profiles"
            ),
            requiresPlayBilling = true
        ),
        BillingPlanSpec(
            tier = SubscriptionTier.LEARNING_PASS,
            title = "Scripture Learning Pass",
            priceDisplay = "₹499 one-time",
            billingCycle = "Non-renewing pass via Google Play",
            features = listOf(
                "Guided Kavasam, Thiruppugazh & Bhujangam courses",
                "Interactive quizzes & pronunciation drills"
            ),
            requiresPlayBilling = true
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
                summaryMessage = "Sandbox Preview enabled (no charge; production requires Play Billing + server receipt verification)."
            )
            SubscriptionTier.MONTHLY,
            SubscriptionTier.ANNUAL,
            SubscriptionTier.FAMILY,
            SubscriptionTier.LEARNING_PASS -> BillingEntitlementResult(
                targetTier = SubscriptionTier.FREE,
                isSandbox = true,
                serverReceiptVerified = false,
                isError = true,
                summaryMessage = "${targetTier.label} (${targetTier.priceLabel}) requires live Google Play Billing merchant credentials & server receipt verification. Use 'Preview Sandbox' to test UI without payment."
            )
        }
    }

    override fun restorePurchases(serverEntitlements: List<ServerSubscriptionEntitlement>): BillingEntitlementResult {
        val active = serverEntitlements.firstOrNull { it.verifiedServerSide && it.status == "ACTIVE" }
        return if (active != null) {
            val resolved = SubscriptionTier.fromRaw(active.planId)
            BillingEntitlementResult(
                targetTier = resolved,
                isSandbox = false,
                serverReceiptVerified = true,
                summaryMessage = "Restored server-verified ${resolved.label} entitlement (${active.provider})."
            )
        } else {
            BillingEntitlementResult(
                targetTier = SubscriptionTier.FREE,
                isSandbox = true,
                serverReceiptVerified = false,
                summaryMessage = "No server-verified Google Play receipts found on this account. Free Devotee access remains active."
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
