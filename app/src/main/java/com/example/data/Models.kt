package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

enum class AppLanguage(
    val displayName: String,
    val nativeLabel: String,
    val shortCode: String,
    val bcp47Tag: String
) {
    ENGLISH("English", "English", "EN", "en-IN"),
    TAMIL("Tamil", "தமிழ்", "த", "ta-IN"),
    TELUGU("Telugu", "తెలుగు", "తె", "te-IN"),
    KANNADA("Kannada", "ಕನ್ನಡ", "ಕ", "kn-IN"),
    MALAYALAM("Malayalam", "മലയാളം", "മ", "ml-IN"),
    HINDI("Hindi", "हिन्दी", "हि", "hi-IN");

    companion object {
        fun fromRaw(raw: String?): AppLanguage =
            entries.firstOrNull { it.name == raw } ?: ENGLISH
    }
}

enum class SubscriptionTier(val label: String, val priceLabel: String) {
    FREE("Free Devotee", "Free"),
    MONTHLY("Devotee Plus Monthly", "₹149 / month"),
    ANNUAL("Devotee Plus Annual", "₹1,199 / year"),
    FAMILY("Family Sanctum Plan", "₹1,999 / year (up to 5 members)"),
    LEARNING_PASS("Scripture Learning Pass", "₹499 / one-time"),
    SANDBOX_PREMIUM("Sandbox Preview Tier", "Test Mode · No Charge");

    companion object {
        fun fromRaw(raw: String?): SubscriptionTier =
            entries.firstOrNull { it.name == raw } ?: FREE
    }
}

enum class AdminContentType(val label: String) {
    LIVE_STREAM("Live Darshan"),
    CINEMA_VIDEO("Devotional Cinema"),
    FESTIVAL("Festival Calendar"),
    AUDIO_TRACK("Devotional Audio"),
    SCRIPTURE("Scripture Verse"),
    TEMPLE("Temple Listing");

    companion object {
        fun fromRaw(raw: String?): AdminContentType =
            entries.firstOrNull { it.name == raw } ?: LIVE_STREAM
    }
}

@Keep
@IgnoreExtraProperties
data class UserDevotionalProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Devotee",
    val preferredLanguage: String = AppLanguage.ENGLISH.name,
    val japaCountTotal: Long = 0L,
    val japaTodayCount: Long = 0L,
    val japaTarget: Long = 108L,
    val readingStreakDays: Long = 1L,
    val reminderEnabled: Boolean = false,
    val reminderTime: String = "06:00",
    val subscriptionTier: String = SubscriptionTier.FREE.name,
    val personalizationEnabled: Boolean = true,
    val reducedMotionEnabled: Boolean = false,
    val visitedTemples: List<String> = emptyList(),
    val favoriteStreamIds: List<String> = emptyList(),
    val subscribedAlertTempleIds: List<String> = emptyList(),
    val bookmarkedVerseIds: List<String> = emptyList(),
    val kavasamLastVerseIndex: Long = 0L,
    val watchedVideoIds: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DevotionalJournalEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val reflection: String = "",
    val mantraTag: String = "Om Saravana Bhava",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedAiAnswer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val question: String = "",
    val answer: String = "",
    val language: String = AppLanguage.ENGLISH.name,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SevaBookingRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val templeId: String = "",
    val templeName: String = "",
    val sevaName: String = "",
    val devoteeName: String = "",
    val gotra: String = "",
    val nakshatra: String = "",
    val preferredDate: String = "",
    val status: String = "DRAFT_PENDING_PORTAL",
    val officialPortalUrl: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminPublishedContent(
    @DocumentId val id: String = "",
    val contentType: String = AdminContentType.LIVE_STREAM.name,
    val title: String = "",
    val subtitle: String = "",
    val description: String = "",
    val category: String = "",
    val language: String = AppLanguage.TAMIL.name,
    val mediaUrl: String = "",
    val status: String = "PUBLISHED",
    val visibility: String = "PUBLIC",
    val approvalStatus: String = "APPROVED",
    val aiAssisted: Boolean = false,
    val publishedBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminAuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetTitle: String = "",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiKnowledgeSource(
    @DocumentId val id: String = "",
    val scripture: String = "",
    val tradition: String = "",
    val topic: String = "",
    val primarySummary: String = "",
    val traditionalCommentary: String = "",
    val keywords: List<String> = emptyList(),
    val verifiedBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userDisplayName: String = "Devotee",
    val category: String = "General",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    val adminResponse: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminAnnouncement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "Festival Alert",
    val active: Boolean = true,
    val publishedBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServerSubscriptionEntitlement(
    @DocumentId val id: String = "",
    val planId: String = SubscriptionTier.FREE.name,
    val productId: String = "",
    val purchaseType: String = "SUBS",
    val status: String = "INACTIVE", // ACTIVE, GRACE_PERIOD, CANCELLED_UNTIL_EXPIRY, ON_HOLD, EXPIRED, REVOKED, INACTIVE
    val provider: String = "UNCONFIGURED",
    val verifiedServerSide: Boolean = false,
    val autoRenewing: Boolean = false,
    val expiresAtMillis: Long = 0L,
    val updatedAt: Timestamp? = null
) {
    fun isCurrentlyActive(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!verifiedServerSide) return false
        val validStatus = status == "ACTIVE" || status == "GRACE_PERIOD" || status == "CANCELLED_UNTIL_EXPIRY"
        if (!validStatus) return false
        return expiresAtMillis == 0L || expiresAtMillis > nowMillis
    }
}

@Keep
@IgnoreExtraProperties
data class LiveChannelStatusRecord(
    @DocumentId val id: String = "",
    val templeName: String = "",
    val youtubeChannelId: String = "",
    val verifiedVideoId: String = "",
    val status: String = StreamAvailabilityStatus.OFFLINE.name,
    val scheduledStartNote: String = "",
    val officialPortalUrl: String = "",
    val verifiedBy: String = "",
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiDailyUsageRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dayKey: String = "",
    val requestCount: Long = 0L,
    val estimatedTokens: Long = 0L,
    val estimatedCostMicrosUsd: Long = 0L,
    val lastModelId: String = "",
    val updatedAt: Timestamp? = null
)

data class TempleAbode(
    val id: String,
    val orderNumber: Int,
    val name: String,
    val tamilName: String,
    val location: String,
    val district: String,
    val deityForm: String,
    val tagline: String,
    val history: String,
    val architecture: String,
    val significance: String,
    val majorFestivals: List<String>,
    val travelInfo: String,
    val latitude: Double,
    val longitude: Double,
    val officialWebsiteUrl: String,
    val officialBookingUrl: String,
    val bookingDisclosure: String,
    @DrawableRes val imageRes: Int
)

enum class StreamAvailabilityStatus(val badgeText: String, val detailLabel: String) {
    LIVE("LIVE NOW", "Admin-verified live temple broadcast"),
    UPCOMING("UPCOMING", "Scheduled daily puja broadcast window"),
    OFFLINE("OFFLINE", "Outside live broadcast hours"),
    RECORDED("RECORDED ARCHIVE", "Official recorded temple archive (not live)"),
    VERIFICATION_REQUIRED("VERIFICATION NEEDED", "Pending official temple channel verification"),
    SOURCE_UNAVAILABLE("SOURCE UNAVAILABLE", "No public live camera stream; official portal available")
}

data class LiveDarshanChannel(
    val id: String,
    val templeName: String,
    val category: String,
    val location: String,
    val description: String,
    val officialWebsiteUrl: String,
    val officialChannelUrl: String,
    val embedUrl: String,
    val videoId: String? = null,
    val channelId: String? = null,
    val recordedArchiveUrl: String? = null,
    val status: StreamAvailabilityStatus,
    val language: String,
    val dailySchedule: String,
    val hasRecordings: Boolean,
    @DrawableRes val thumbnailRes: Int,
    val adminManaged: Boolean = false
)

data class ScriptureVerse(
    val id: String,
    val workTitle: String,
    val author: String,
    val verseNumber: Int,
    val tamilOriginal: String,
    val transliteration: String,
    val pronunciationGuide: String,
    val commentary: String,
    val meanings: Map<AppLanguage, String>
)

enum class CinemaFormat(val label: String) {
    SHORT("Short · 45s"),
    STORY("Story · 4m"),
    EPISODE("Episode · 12m"),
    DOCUMENTARY("Documentary · 32m")
}

data class CinemaItem(
    val id: String,
    val title: String,
    val category: String,
    val format: CinemaFormat,
    val durationLabel: String,
    val synopsis: String,
    val chapters: List<String>,
    val subtitleLines: Map<AppLanguage, List<String>>,
    val referenceUrl: String,
    @DrawableRes val posterRes: Int,
    val premiumOnly: Boolean = false,
    val adminManaged: Boolean = false
)

data class DevotionalAudioTrack(
    val id: String,
    val title: String,
    val category: String,
    val durationLabel: String,
    val chantText: String,
    val droneFrequencyHz: Double,
    val description: String,
    val sourceNote: String
)

data class FestivalEvent(
    val id: String,
    val name: String,
    val tamilMonthAndTithi: String,
    val regionalTradition: String,
    val significance: String,
    val observanceTips: String,
    val calendarNote: String,
    val adminVerified: Boolean = false
)

data class FamilyJourneyRoutine(
    val id: String,
    val title: String,
    val durationMinutes: Int,
    val audienceLabel: String,
    val description: String,
    val steps: List<String>,
    val closingMantra: String
)

data class TempleSevaOption(
    val id: String,
    val templeId: String,
    val templeName: String,
    val sevaName: String,
    val timingNote: String,
    val officialPortalUrl: String,
    val feeDisclosure: String
)
