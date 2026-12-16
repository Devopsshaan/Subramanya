package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MuruganFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : MuruganRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    /**
     * Pure server-verified RBAC resolution with ZERO hardcoded emails anywhere.
     * Checks: (1) Firebase ID token custom claim `admin == true`,
     * (2) `/admins/{uid}` allowlist document, and
     * (3) server-side `isAdmin()` enforcement on `admin_audit_logs`.
     */
    override suspend fun resolveIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return try {
            val tokenClaims = user.getIdToken(false).await().claims
            if (tokenClaims["admin"] == true) {
                return true
            }
            val adminDoc = db.collection("admins").document(user.uid).get().await()
            if (adminDoc.exists()) {
                return true
            }
            db.collection("admin_audit_logs").limit(1).get().await()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val docRef = db.collection("users").document(userId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "Murugan Devotee" }.take(80)
                val payload = mapOf(
                    "userId" to userId,
                    "displayName" to safeName,
                    "preferredLanguage" to AppLanguage.ENGLISH.name,
                    "japaCountTotal" to 0L,
                    "japaTodayCount" to 0L,
                    "japaTarget" to 108L,
                    "readingStreakDays" to 1L,
                    "reminderEnabled" to false,
                    "reminderTime" to "06:00",
                    "subscriptionTier" to SubscriptionTier.FREE.name,
                    "personalizationEnabled" to true,
                    "reducedMotionEnabled" to false,
                    "visitedTemples" to emptyList<String>(),
                    "favoriteStreamIds" to emptyList<String>(),
                    "subscribedAlertTempleIds" to emptyList<String>(),
                    "bookmarkedVerseIds" to emptyList<String>(),
                    "kavasamLastVerseIndex" to 0L,
                    "watchedVideoIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override fun observeProfile(userId: String): Flow<UserDevotionalProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserDevotionalProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    rethrowOrLog(error, userId, OperationType.GET, path)
                }
        )
    }

    override suspend fun updateProfileFields(userId: String, updates: Map<String, Any>): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile update." }
            val safeUpdates = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(userId).update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override fun observeEntitlements(userId: String): Flow<List<ServerSubscriptionEntitlement>> = flow {
        val path = "users/$userId/entitlements"
        emitAll(
            db.collection("users").document(userId).collection("entitlements")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ServerSubscriptionEntitlement::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    rethrowOrLog(error, userId, OperationType.LIST, path)
                }
        )
    }

    override fun observeJournalEntries(userId: String): Flow<List<DevotionalJournalEntry>> = flow {
        val path = "users/$userId/journal"
        emitAll(
            db.collection("users").document(userId).collection("journal")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        DevotionalJournalEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override suspend fun addJournalEntry(
        userId: String,
        title: String,
        reflection: String,
        mantraTag: String
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120)
        val cleanReflection = reflection.trim().take(2000)
        val cleanTag = mantraTag.trim().take(60)
        if (cleanTitle.isEmpty() || cleanReflection.isEmpty()) {
            return Result.failure(IllegalArgumentException("Title and reflection are required."))
        }
        var docPath = "users/$userId/journal"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user journal write." }
            val docRef = db.collection("users").document(userId).collection("journal").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "title" to cleanTitle,
                    "reflection" to cleanReflection,
                    "mantraTag" to cleanTag,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteJournalEntry(userId: String, entryId: String): Result<Unit> {
        val docPath = "users/$userId/journal/$entryId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user journal delete." }
            require(entryId.isNotBlank()) { "Entry ID must not be blank" }
            db.collection("users").document(userId).collection("journal").document(entryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override fun observeSavedAnswers(userId: String): Flow<List<SavedAiAnswer>> = flow {
        val path = "users/$userId/saved_answers"
        emitAll(
            db.collection("users").document(userId).collection("saved_answers")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SavedAiAnswer::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override suspend fun saveAiAnswer(
        userId: String,
        question: String,
        answer: String,
        language: AppLanguage
    ): Result<Unit> {
        val cleanQ = question.trim().take(500)
        val cleanA = answer.trim().take(6000)
        if (cleanQ.isEmpty() || cleanA.isEmpty()) {
            return Result.failure(IllegalArgumentException("Question and answer must not be empty."))
        }
        var docPath = "users/$userId/saved_answers"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user saved answer write." }
            val docRef = db.collection("users").document(userId).collection("saved_answers").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "question" to cleanQ,
                    "answer" to cleanA,
                    "language" to language.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteSavedAnswer(userId: String, answerId: String): Result<Unit> {
        val docPath = "users/$userId/saved_answers/$answerId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user saved answer delete." }
            require(answerId.isNotBlank()) { "Answer ID must not be blank" }
            db.collection("users").document(userId).collection("saved_answers").document(answerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override fun observeBookingRequests(userId: String): Flow<List<SevaBookingRequest>> = flow {
        val path = "users/$userId/booking_requests"
        emitAll(
            db.collection("users").document(userId).collection("booking_requests")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SevaBookingRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override suspend fun createBookingRequest(
        userId: String,
        templeId: String,
        templeName: String,
        sevaName: String,
        devoteeName: String,
        gotra: String,
        nakshatra: String,
        preferredDate: String,
        officialPortalUrl: String
    ): Result<Unit> {
        val cleanDevotee = devoteeName.trim().take(100)
        val cleanSeva = sevaName.trim().take(120)
        val cleanTemple = templeName.trim().take(120)
        if (cleanDevotee.isEmpty() || cleanSeva.isEmpty() || cleanTemple.isEmpty()) {
            return Result.failure(IllegalArgumentException("Devotee name, temple, and seva are required."))
        }
        var docPath = "users/$userId/booking_requests"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user booking draft write." }
            val docRef = db.collection("users").document(userId).collection("booking_requests").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "templeId" to templeId.trim().take(64),
                    "templeName" to cleanTemple,
                    "sevaName" to cleanSeva,
                    "devoteeName" to cleanDevotee,
                    "gotra" to gotra.trim().take(64),
                    "nakshatra" to nakshatra.trim().take(64),
                    "preferredDate" to preferredDate.trim().take(32),
                    "status" to "DRAFT_PENDING_PORTAL",
                    "officialPortalUrl" to officialPortalUrl.trim().take(400),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun cancelBookingRequest(userId: String, requestId: String): Result<Unit> {
        val docPath = "users/$userId/booking_requests/$requestId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user booking draft delete." }
            require(requestId.isNotBlank()) { "Request ID required" }
            db.collection("users").document(userId).collection("booking_requests").document(requestId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override fun observePublicPublishedContent(userId: String): Flow<List<AdminPublishedContent>> = flow {
        val path = "published_content"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("approvalStatus", "APPROVED")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AdminPublishedContent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override fun observeAllAdminContent(userId: String): Flow<List<AdminPublishedContent>> = flow {
        if (!resolveIsAdmin()) {
            emit(emptyList())
            return@flow
        }
        val path = "published_content"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AdminPublishedContent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override fun observeAdminAuditLogs(userId: String): Flow<List<AdminAuditLog>> = flow {
        if (!resolveIsAdmin()) {
            emit(emptyList())
            return@flow
        }
        val path = "admin_audit_logs"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AdminAuditLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override fun observeAiKnowledgeSources(userId: String): Flow<List<AiKnowledgeSource>> = flow {
        val path = "ai_knowledge_sources"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AiKnowledgeSource::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override suspend fun addAiKnowledgeSource(
        scripture: String,
        tradition: String,
        topic: String,
        primarySummary: String,
        traditionalCommentary: String,
        keywords: List<String>
    ): Result<Unit> {
        val cleanScripture = scripture.trim().take(160)
        val cleanTradition = tradition.trim().ifBlank { "Kaumaram & Agamic Tradition" }.take(100)
        val cleanTopic = topic.trim().take(160)
        val cleanSummary = primarySummary.trim().take(1500)
        val cleanCommentary = traditionalCommentary.trim().take(1500)
        val cleanKeywords = keywords.map { it.trim().lowercase().take(48) }.filter { it.length >= 2 }.distinct().take(15)

        if (cleanScripture.isEmpty() || cleanTopic.isEmpty() || cleanSummary.length < 10) {
            return Result.failure(IllegalArgumentException("Scripture name, topic, and summary (10+ chars) are required."))
        }
        var docPath = "ai_knowledge_sources"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("ai_knowledge_sources").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "scripture" to cleanScripture,
                    "tradition" to cleanTradition,
                    "topic" to cleanTopic,
                    "primarySummary" to cleanSummary,
                    "traditionalCommentary" to cleanCommentary,
                    "keywords" to cleanKeywords,
                    "verifiedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("ADD_RAG_SOURCE", "KNOWLEDGE", cleanTopic)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteAiKnowledgeSource(sourceId: String, topic: String): Result<Unit> {
        val docPath = "ai_knowledge_sources/$sourceId"
        return try {
            requireUserId()
            require(sourceId.isNotBlank())
            db.collection("ai_knowledge_sources").document(sourceId).delete().await()
            writeAuditLog("DELETE_RAG_SOURCE", "KNOWLEDGE", topic.ifBlank { sourceId })
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override fun observeUserSupportTickets(userId: String): Flow<List<SupportTicket>> = flow {
        val path = "support_tickets"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SupportTicket::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override fun observeAllSupportTickets(userId: String): Flow<List<SupportTicket>> = flow {
        if (!resolveIsAdmin()) {
            emit(emptyList())
            return@flow
        }
        val path = "support_tickets"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SupportTicket::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override suspend fun submitSupportTicket(
        userId: String,
        userDisplayName: String,
        category: String,
        subject: String,
        message: String
    ): Result<Unit> {
        val cleanSubject = subject.trim().take(120)
        val cleanMessage = message.trim().take(2000)
        if (cleanSubject.isEmpty() || cleanMessage.length < 5) {
            return Result.failure(IllegalArgumentException("Subject and message (5+ chars) are required."))
        }
        var docPath = "support_tickets"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user support ticket submission." }
            val docRef = db.collection("support_tickets").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "userDisplayName" to userDisplayName.trim().ifBlank { "Devotee" }.take(80),
                    "category" to category.trim().ifBlank { "General" }.take(40),
                    "subject" to cleanSubject,
                    "message" to cleanMessage,
                    "status" to "OPEN",
                    "adminResponse" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun resolveSupportTicket(
        ticketId: String,
        status: String,
        adminResponse: String,
        subject: String
    ): Result<Unit> {
        val docPath = "support_tickets/$ticketId"
        return try {
            requireUserId()
            val safeStatus = if (status in listOf("OPEN", "IN_PROGRESS", "RESOLVED")) status else "RESOLVED"
            db.collection("support_tickets").document(ticketId).update(
                mapOf(
                    "status" to safeStatus,
                    "adminResponse" to adminResponse.trim().take(1500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("TICKET_$safeStatus", "SUPPORT", subject.ifBlank { ticketId })
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override fun observeAdminAnnouncements(userId: String): Flow<List<AdminAnnouncement>> = flow {
        val path = "admin_announcements"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AdminAnnouncement::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { it.active }.sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override suspend fun publishAnnouncement(
        title: String,
        message: String,
        category: String
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120)
        val cleanMessage = message.trim().take(600)
        if (cleanTitle.isEmpty() || cleanMessage.isEmpty()) {
            return Result.failure(IllegalArgumentException("Announcement title and message are required."))
        }
        var docPath = "admin_announcements"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("admin_announcements").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "title" to cleanTitle,
                    "message" to cleanMessage,
                    "category" to category.trim().ifBlank { "Festival Alert" }.take(40),
                    "active" to true,
                    "publishedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("PUBLISH_ALERT", "ANNOUNCEMENT", cleanTitle)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteAnnouncement(announcementId: String, title: String): Result<Unit> {
        val docPath = "admin_announcements/$announcementId"
        return try {
            requireUserId()
            db.collection("admin_announcements").document(announcementId).delete().await()
            writeAuditLog("DELETE_ALERT", "ANNOUNCEMENT", title.ifBlank { announcementId })
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun writeAuditLog(action: String, targetType: String, targetTitle: String) {
        try {
            val uid = auth.currentUser?.uid ?: return
            db.collection("admin_audit_logs").document().set(
                mapOf(
                    "actorUid" to uid,
                    "action" to action.take(40),
                    "targetType" to targetType.take(40),
                    "targetTitle" to targetTitle.take(140),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Best-effort audit record
        }
    }

    override suspend fun publishAdminContent(
        contentType: AdminContentType,
        title: String,
        subtitle: String,
        description: String,
        category: String,
        language: AppLanguage,
        mediaUrl: String,
        status: String,
        isPublic: Boolean,
        approvalStatus: String,
        aiAssisted: Boolean
    ): Result<Unit> {
        val cleanTitle = title.trim().take(140)
        val cleanSubtitle = subtitle.trim().take(240)
        val cleanDescription = description.trim().take(1200)
        val cleanCategory = category.trim().ifBlank { contentType.label }.take(60)
        val cleanUrl = mediaUrl.trim().take(500)

        val safeApproval = if (aiAssisted) {
            "PENDING_REVIEW"
        } else if (approvalStatus in listOf("PENDING_REVIEW", "APPROVED", "REJECTED")) {
            approvalStatus
        } else {
            "APPROVED"
        }

        val safeStatus = if (safeApproval != "APPROVED") {
            "DRAFT"
        } else if (status in listOf("PUBLISHED", "DRAFT", "OFFLINE", "LIVE")) {
            status
        } else {
            "PUBLISHED"
        }

        val visibility = if (isPublic && safeStatus != "DRAFT" && safeApproval == "APPROVED") {
            "PUBLIC"
        } else {
            "ADMIN_ONLY"
        }

        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Content title is required."))
        }

        var docPath = "published_content"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("published_content").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "contentType" to contentType.name,
                    "title" to cleanTitle,
                    "subtitle" to cleanSubtitle,
                    "description" to cleanDescription,
                    "category" to cleanCategory,
                    "language" to language.name,
                    "mediaUrl" to cleanUrl,
                    "status" to safeStatus,
                    "visibility" to visibility,
                    "approvalStatus" to safeApproval,
                    "aiAssisted" to aiAssisted,
                    "publishedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(
                action = if (aiAssisted) "CREATE_AI_DRAFT" else "CREATE_CONTENT",
                targetType = contentType.name,
                targetTitle = cleanTitle
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun approveAdminContent(contentId: String, title: String, contentType: String): Result<Unit> {
        return updateAdminContentStatus(
            contentId = contentId,
            status = "PUBLISHED",
            visibility = "PUBLIC",
            approvalStatus = "APPROVED",
            title = title,
            contentType = contentType
        )
    }

    override suspend fun updateAdminContentStatus(
        contentId: String,
        status: String,
        visibility: String,
        approvalStatus: String?,
        title: String,
        contentType: String
    ): Result<Unit> {
        val docPath = "published_content/$contentId"
        return try {
            requireUserId()
            require(contentId.isNotBlank()) { "Content ID required" }
            val updates = mutableMapOf<String, Any>(
                "status" to status,
                "visibility" to visibility,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (approvalStatus != null) {
                updates["approvalStatus"] = approvalStatus
            }
            db.collection("published_content").document(contentId).update(updates).await()
            writeAuditLog(
                action = if (approvalStatus == "APPROVED") "APPROVE_PUBLISH" else "UPDATE_$status",
                targetType = contentType.ifBlank { "CONTENT" },
                targetTitle = title.ifBlank { contentId }
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteAdminContent(contentId: String, title: String, contentType: String): Result<Unit> {
        val docPath = "published_content/$contentId"
        return try {
            requireUserId()
            require(contentId.isNotBlank()) { "Content ID required" }
            db.collection("published_content").document(contentId).delete().await()
            writeAuditLog(
                action = "DELETE_CONTENT",
                targetType = contentType.ifBlank { "CONTENT" },
                targetTitle = title.ifBlank { contentId }
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override fun observeLiveChannelStatuses(userId: String): Flow<List<LiveChannelStatusRecord>> = flow {
        val path = "live_channel_status"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        LiveChannelStatusRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override suspend fun upsertLiveChannelStatus(
        channelId: String,
        templeName: String,
        youtubeChannelId: String,
        verifiedVideoId: String,
        status: StreamAvailabilityStatus,
        scheduledStartNote: String,
        officialPortalUrl: String
    ): Result<Unit> {
        val cleanDocId = channelId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        if (cleanDocId.isEmpty()) {
            return Result.failure(IllegalArgumentException("Channel ID is required."))
        }
        val cleanVid = YouTubeLiveDiscoveryService.extractYouTubeVideoId(verifiedVideoId).orEmpty()
        val safeStatus = if (status == StreamAvailabilityStatus.LIVE && cleanVid.isEmpty()) {
            StreamAvailabilityStatus.SOURCE_UNAVAILABLE
        } else {
            status
        }
        val docPath = "live_channel_status/$cleanDocId"
        return try {
            val uid = requireUserId()
            db.collection("live_channel_status").document(cleanDocId).set(
                mapOf(
                    "templeName" to templeName.trim().ifBlank { cleanDocId }.take(140),
                    "youtubeChannelId" to youtubeChannelId.trim().take(40),
                    "verifiedVideoId" to cleanVid,
                    "status" to safeStatus.name,
                    "scheduledStartNote" to scheduledStartNote.trim().take(180),
                    "officialPortalUrl" to officialPortalUrl.trim().take(400),
                    "verifiedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("VERIFY_STREAM", "LIVE_STREAM", "${templeName.take(80)} -> ${safeStatus.name}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override fun observeAiDailyUsage(userId: String): Flow<List<AiDailyUsageRecord>> = flow {
        val path = "users/$userId/ai_usage"
        emitAll(
            db.collection("users").document(userId).collection("ai_usage")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AiDailyUsageRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.dayKey }
                }
                .catch { error -> rethrowOrLog(error, userId, OperationType.LIST, path) }
        )
    }

    override suspend fun recordAiDailyUsage(
        userId: String,
        dayKey: String,
        modelId: String,
        tokensDelta: Long,
        costMicrosUsdDelta: Long
    ): Result<Unit> {
        val cleanDay = dayKey.trim().take(16)
        if (cleanDay.isEmpty()) return Result.failure(IllegalArgumentException("Day key required"))
        val docPath = "users/$userId/ai_usage/$cleanDay"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user AI usage write." }
            val docRef = db.collection("users").document(userId).collection("ai_usage").document(cleanDay)
            val existing = docRef.get().await()
            val prevReqs = (existing.get("requestCount") as? Number)?.toLong() ?: 0L
            val prevTokens = (existing.get("estimatedTokens") as? Number)?.toLong() ?: 0L
            val prevCost = (existing.get("estimatedCostMicrosUsd") as? Number)?.toLong() ?: 0L
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "dayKey" to cleanDay,
                    "requestCount" to (prevReqs + 1L).coerceAtMost(100L),
                    "estimatedTokens" to (prevTokens + tokensDelta.coerceAtLeast(1L)).coerceAtMost(500_000L),
                    "estimatedCostMicrosUsd" to (prevCost + costMicrosUsdDelta.coerceAtLeast(1L)).coerceAtMost(50_000_000L),
                    "lastModelId" to modelId.take(64),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteAllUserData(userId: String, deleteAuthAccount: Boolean): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user deletion." }
            val userDoc = db.collection("users").document(userId)
            listOf("journal", "saved_answers", "booking_requests", "ai_usage").forEach { sub ->
                val snap = userDoc.collection(sub).get().await()
                snap.documents.forEach { it.reference.delete().await() }
            }
            val ticketSnap = db.collection("support_tickets").whereEqualTo("userId", userId).get().await()
            ticketSnap.documents.forEach { it.reference.delete().await() }
            userDoc.delete().await()

            if (deleteAuthAccount) {
                runCatching { auth.currentUser?.delete()?.await() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun rethrowOrLog(error: Throwable, userId: String, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val toLog = firestoreError ?: (error as? Exception)
        if (toLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(toLog, op, path)
        }
        throw error
    }
}
