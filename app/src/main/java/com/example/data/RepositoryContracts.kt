package com.example.data

import kotlinx.coroutines.flow.Flow

interface MuruganRepository {
    suspend fun resolveIsAdmin(): Boolean
    suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit>
    fun observeProfile(userId: String): Flow<UserDevotionalProfile?>
    suspend fun updateProfileFields(userId: String, updates: Map<String, Any>): Result<Unit>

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

    suspend fun deleteAllUserData(userId: String): Result<Unit>
}

data class BillingEntitlementResult(
    val targetTier: SubscriptionTier,
    val isSandbox: Boolean,
    val serverReceiptVerified: Boolean,
    val summaryMessage: String
)

interface BillingGateway {
    val providerName: String
    val isLiveBillingConfigured: Boolean
    val disclosureNote: String
    fun requestTierChange(targetTier: SubscriptionTier): BillingEntitlementResult
}

/**
 * Transparent Sandbox Billing Gateway used until Google Play Billing Library
 * and a server-side Play Developer API receipt verification endpoint are connected.
 * Never claims real payment processing or production receipt verification.
 */
class SandboxBillingGateway : BillingGateway {
    override val providerName: String = "Sandbox Preview (No Real Charge)"
    override val isLiveBillingConfigured: Boolean = false
    override val disclosureNote: String =
        "Production subscriptions require Google Play Billing merchant setup and server-side receipt verification. Sandbox mode previews membership UI without charging any payment method."

    override fun requestTierChange(targetTier: SubscriptionTier): BillingEntitlementResult {
        return when (targetTier) {
            SubscriptionTier.SANDBOX_PREMIUM -> BillingEntitlementResult(
                targetTier = SubscriptionTier.SANDBOX_PREMIUM,
                isSandbox = true,
                serverReceiptVerified = false,
                summaryMessage = "Sandbox Premium preview enabled (no real payment processed; server receipt verification required for production)."
            )
            SubscriptionTier.FREE -> BillingEntitlementResult(
                targetTier = SubscriptionTier.FREE,
                isSandbox = true,
                serverReceiptVerified = false,
                summaryMessage = "Switched to Free Devotee tier."
            )
        }
    }
}
