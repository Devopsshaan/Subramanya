package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminAuditLog
import com.example.data.AdminContentType
import com.example.data.AdminPublishedContent
import com.example.data.AppLanguage
import com.example.data.BillingGateway
import com.example.data.CinemaItem
import com.example.data.DevotionalJournalEntry
import com.example.data.LiveDarshanChannel
import com.example.data.MuruganCatalog
import com.example.data.MuruganRepository
import com.example.data.SandboxBillingGateway
import com.example.data.SavedAiAnswer
import com.example.data.SevaBookingRequest
import com.example.data.StreamAvailabilityStatus
import com.example.data.SubscriptionTier
import com.example.data.UserDevotionalProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.UUID
import java.util.concurrent.TimeUnit

private const val TAG = "MuruganViewModel"

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

data class StreamCheckStatus(
    val checking: Boolean = false,
    val reachable: Boolean? = null,
    val message: String = ""
)

class MuruganViewModel(
    private val repository: MuruganRepository?,
    val currentUserId: String,
    initialDisplayName: String,
    val isGuestMode: Boolean = false,
    val billingGateway: BillingGateway = SandboxBillingGateway()
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _streamChecks = MutableStateFlow<Map<String, StreamCheckStatus>>(emptyMap())
    val streamChecks: StateFlow<Map<String, StreamCheckStatus>> = _streamChecks.asStateFlow()

    private val _guestProfile = MutableStateFlow(
        UserDevotionalProfile(
            id = currentUserId,
            userId = currentUserId,
            displayName = initialDisplayName.ifBlank { "Guest Devotee" }
        )
    )
    private val _guestJournal = MutableStateFlow<List<DevotionalJournalEntry>>(emptyList())
    private val _guestSavedAnswers = MutableStateFlow<List<SavedAiAnswer>>(emptyList())
    private val _guestBookingRequests = MutableStateFlow<List<SevaBookingRequest>>(emptyList())

    val profileState: StateFlow<DataUiState<UserDevotionalProfile>> =
        if (isGuestMode || repository == null) {
            _guestProfile
                .map<UserDevotionalProfile, DataUiState<UserDevotionalProfile>> { DataUiState.Success(it) }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = DataUiState.Success(_guestProfile.value)
                )
        } else {
            repository.observeProfile(currentUserId)
                .map<UserDevotionalProfile?, DataUiState<UserDevotionalProfile>> { profile ->
                    DataUiState.Success(
                        profile ?: UserDevotionalProfile(
                            id = currentUserId,
                            userId = currentUserId,
                            displayName = initialDisplayName.ifBlank { "Murugan Devotee" }
                        )
                    )
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing profile", root)
                    emit(DataUiState.Error(root.message ?: "Unable to sync devotional profile"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = DataUiState.Loading
                )
        }

    val journalState: StateFlow<DataUiState<List<DevotionalJournalEntry>>> =
        if (isGuestMode || repository == null) {
            _guestJournal
                .map<List<DevotionalJournalEntry>, DataUiState<List<DevotionalJournalEntry>>> { DataUiState.Success(it) }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = DataUiState.Success(emptyList())
                )
        } else {
            repository.observeJournalEntries(currentUserId)
                .map<List<DevotionalJournalEntry>, DataUiState<List<DevotionalJournalEntry>>> {
                    DataUiState.Success(it)
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing journal", root)
                    emit(DataUiState.Error(root.message ?: "Unable to load devotional journal"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = DataUiState.Loading
                )
        }

    val savedAnswersState: StateFlow<DataUiState<List<SavedAiAnswer>>> =
        if (isGuestMode || repository == null) {
            _guestSavedAnswers
                .map<List<SavedAiAnswer>, DataUiState<List<SavedAiAnswer>>> { DataUiState.Success(it) }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = DataUiState.Success(emptyList())
                )
        } else {
            repository.observeSavedAnswers(currentUserId)
                .map<List<SavedAiAnswer>, DataUiState<List<SavedAiAnswer>>> {
                    DataUiState.Success(it)
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing saved AI answers", root)
                    emit(DataUiState.Error(root.message ?: "Unable to load saved scripture answers"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = DataUiState.Loading
                )
        }

    val bookingRequestsState: StateFlow<DataUiState<List<SevaBookingRequest>>> =
        if (isGuestMode || repository == null) {
            _guestBookingRequests
                .map<List<SevaBookingRequest>, DataUiState<List<SevaBookingRequest>>> { DataUiState.Success(it) }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = DataUiState.Success(emptyList())
                )
        } else {
            repository.observeBookingRequests(currentUserId)
                .map<List<SevaBookingRequest>, DataUiState<List<SevaBookingRequest>>> {
                    DataUiState.Success(it)
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing booking drafts", root)
                    emit(DataUiState.Error(root.message ?: "Unable to load temple seva drafts"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = DataUiState.Loading
                )
        }

    val publicPublishedContent: StateFlow<List<AdminPublishedContent>> =
        if (isGuestMode || repository == null) {
            flowOf(emptyList<AdminPublishedContent>()).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )
        } else {
            repository.observePublicPublishedContent(currentUserId)
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing published content", fsError ?: error)
                    emit(emptyList())
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = emptyList()
                )
        }

    val adminContentState: StateFlow<DataUiState<List<AdminPublishedContent>>> =
        if (isGuestMode || repository == null) {
            flowOf<DataUiState<List<AdminPublishedContent>>>(DataUiState.Success(emptyList())).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Success(emptyList())
            )
        } else {
            repository.observeAllAdminContent(currentUserId)
                .map<List<AdminPublishedContent>, DataUiState<List<AdminPublishedContent>>> {
                    DataUiState.Success(it)
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing admin content", root)
                    emit(DataUiState.Error(root.message ?: "Admin feed unavailable"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = DataUiState.Loading
                )
        }

    val adminAuditLogsState: StateFlow<List<AdminAuditLog>> =
        if (isGuestMode || repository == null) {
            flowOf(emptyList<AdminAuditLog>()).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )
        } else {
            repository.observeAdminAuditLogs(currentUserId)
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = emptyList()
                )
        }

    init {
        if (!isGuestMode && repository != null) {
            viewModelScope.launch {
                repository.ensureUserProfile(currentUserId, initialDisplayName)
                _isAdmin.value = repository.resolveIsAdmin()
            }
        }
    }

    private fun currentProfileOrDefault(): UserDevotionalProfile {
        if (isGuestMode || repository == null) return _guestProfile.value
        return (profileState.value as? DataUiState.Success)?.data
            ?: UserDevotionalProfile(id = currentUserId, userId = currentUserId)
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun setLanguage(language: AppLanguage) {
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(preferredLanguage = language.name) }
            _statusBanner.value = "Language set to ${language.displayName} (${language.nativeLabel})"
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileFields(
                currentUserId,
                mapOf("preferredLanguage" to language.name)
            )
            _statusBanner.value = if (res.isSuccess) {
                "Language set to ${language.displayName} (${language.nativeLabel})"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to update language"
            }
        }
    }

    fun setPersonalizationEnabled(enabled: Boolean) {
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(personalizationEnabled = enabled) }
            _statusBanner.value = if (enabled) {
                "Personalised devotional recommendations enabled"
            } else {
                "Personalised recommendations paused"
            }
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileFields(
                currentUserId,
                mapOf("personalizationEnabled" to enabled)
            )
            if (res.isSuccess) {
                _statusBanner.value = if (enabled) {
                    "Personalised devotional recommendations enabled"
                } else {
                    "Personalised recommendations paused"
                }
            }
        }
    }

    fun setReducedMotionEnabled(enabled: Boolean) {
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(reducedMotionEnabled = enabled) }
            _statusBanner.value = if (enabled) {
                "Reduced Motion enabled for calmer transitions"
            } else {
                "Cinematic motion restored"
            }
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileFields(
                currentUserId,
                mapOf("reducedMotionEnabled" to enabled)
            )
            if (res.isSuccess) {
                _statusBanner.value = if (enabled) {
                    "Reduced Motion enabled for calmer transitions"
                } else {
                    "Cinematic motion restored"
                }
            }
        }
    }

    fun incrementJapa(step: Long = 1L) {
        val current = currentProfileOrDefault()
        val newToday = (current.japaTodayCount + step).coerceAtMost(100000L)
        val newTotal = (current.japaCountTotal + step).coerceAtMost(10000000L)
        val completedCycle = current.japaTodayCount < current.japaTarget && newToday >= current.japaTarget
        val newStreak = if (completedCycle) current.readingStreakDays + 1L else current.readingStreakDays

        if (isGuestMode || repository == null) {
            _guestProfile.update {
                it.copy(
                    japaTodayCount = newToday,
                    japaCountTotal = newTotal,
                    readingStreakDays = newStreak
                )
            }
            if (completedCycle) {
                _statusBanner.value = "Sadhana milestone reached! ${current.japaTarget} Japa completed."
            }
            return
        }

        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "japaTodayCount" to newToday,
                    "japaCountTotal" to newTotal,
                    "readingStreakDays" to newStreak
                )
            )
            if (completedCycle) {
                _statusBanner.value = "Sadhana milestone reached! ${current.japaTarget} Japa completed."
            }
        }
    }

    fun resetTodayJapa() {
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(japaTodayCount = 0L) }
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("japaTodayCount" to 0L))
        }
    }

    fun setJapaTarget(target: Long) {
        val safeTarget = target.coerceIn(1L, 10008L)
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(japaTarget = safeTarget) }
            _statusBanner.value = "Japa target updated to $safeTarget repetitions"
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("japaTarget" to safeTarget))
            _statusBanner.value = "Japa target updated to $safeTarget repetitions"
        }
    }

    fun updateReminder(enabled: Boolean, time: String) {
        val safeTime = time.trim().ifBlank { "06:00" }.take(16)
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(reminderEnabled = enabled, reminderTime = safeTime) }
            _statusBanner.value = if (enabled) {
                "Gentle daily prayer reminder set for $safeTime"
            } else {
                "Daily prayer reminder paused"
            }
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("reminderEnabled" to enabled, "reminderTime" to safeTime)
            )
            _statusBanner.value = if (enabled) {
                "Gentle daily prayer reminder set for $safeTime"
            } else {
                "Daily prayer reminder paused"
            }
        }
    }

    fun toggleTempleVisited(templeId: String) {
        val current = currentProfileOrDefault()
        val updated = if (templeId in current.visitedTemples) {
            current.visitedTemples - templeId
        } else {
            (current.visitedTemples + templeId).distinct().take(20)
        }
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(visitedTemples = updated) }
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("visitedTemples" to updated))
        }
    }

    fun toggleFavoriteStream(streamId: String) {
        val current = currentProfileOrDefault()
        val updated = if (streamId in current.favoriteStreamIds) {
            current.favoriteStreamIds - streamId
        } else {
            (current.favoriteStreamIds + streamId).distinct().take(30)
        }
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(favoriteStreamIds = updated) }
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("favoriteStreamIds" to updated))
        }
    }

    fun toggleVerseBookmark(verseId: String) {
        val current = currentProfileOrDefault()
        val updated = if (verseId in current.bookmarkedVerseIds) {
            current.bookmarkedVerseIds - verseId
        } else {
            (current.bookmarkedVerseIds + verseId).distinct().take(50)
        }
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(bookmarkedVerseIds = updated) }
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("bookmarkedVerseIds" to updated))
        }
    }

    fun saveKavasamProgress(verseIndex: Int) {
        val safeIdx = verseIndex.coerceIn(0, 500).toLong()
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(kavasamLastVerseIndex = safeIdx) }
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("kavasamLastVerseIndex" to safeIdx))
        }
    }

    fun markVideoWatched(videoId: String) {
        val current = currentProfileOrDefault()
        if (videoId in current.watchedVideoIds) return
        val updated = (current.watchedVideoIds + videoId).distinct().take(50)
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(watchedVideoIds = updated) }
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("watchedVideoIds" to updated))
        }
    }

    fun updateSubscriptionTier(tier: SubscriptionTier) {
        val outcome = billingGateway.requestTierChange(tier)
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(subscriptionTier = outcome.targetTier.name) }
            _statusBanner.value = outcome.summaryMessage
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileFields(
                currentUserId,
                mapOf("subscriptionTier" to outcome.targetTier.name)
            )
            _statusBanner.value = if (res.isSuccess) {
                outcome.summaryMessage
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Unable to update membership"
            }
        }
    }

    fun createBookingRequest(
        templeId: String,
        templeName: String,
        sevaName: String,
        devoteeName: String,
        gotra: String,
        nakshatra: String,
        preferredDate: String,
        officialPortalUrl: String
    ) {
        val cleanDevotee = devoteeName.trim().take(100)
        if (cleanDevotee.isBlank()) {
            _statusBanner.value = "Please enter the devotee's name for your Sankalpam draft."
            return
        }
        if (isGuestMode || repository == null) {
            val draft = SevaBookingRequest(
                id = UUID.randomUUID().toString(),
                userId = currentUserId,
                templeId = templeId,
                templeName = templeName,
                sevaName = sevaName,
                devoteeName = cleanDevotee,
                gotra = gotra.trim().take(64),
                nakshatra = nakshatra.trim().take(64),
                preferredDate = preferredDate.trim().take(32),
                status = "DRAFT_PENDING_PORTAL",
                officialPortalUrl = officialPortalUrl
            )
            _guestBookingRequests.update { listOf(draft) + it }
            _statusBanner.value = "Seva Sankalpam draft saved locally. Complete booking on the official temple portal."
            return
        }
        viewModelScope.launch {
            val res = repository.createBookingRequest(
                userId = currentUserId,
                templeId = templeId,
                templeName = templeName,
                sevaName = sevaName,
                devoteeName = cleanDevotee,
                gotra = gotra,
                nakshatra = nakshatra,
                preferredDate = preferredDate,
                officialPortalUrl = officialPortalUrl
            )
            _statusBanner.value = if (res.isSuccess) {
                "Seva Sankalpam draft saved (DRAFT_PENDING_PORTAL). Tap 'Complete on Official Portal' to finalize."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save seva draft"
            }
        }
    }

    fun cancelBookingRequest(requestId: String) {
        if (isGuestMode || repository == null) {
            _guestBookingRequests.update { list -> list.filterNot { it.id == requestId } }
            _statusBanner.value = "Seva draft removed"
            return
        }
        viewModelScope.launch {
            val res = repository.cancelBookingRequest(currentUserId, requestId)
            if (res.isSuccess) {
                _statusBanner.value = "Seva draft removed"
            }
        }
    }

    fun addJournalEntry(title: String, reflection: String, mantraTag: String) {
        val cleanTitle = title.trim().take(120)
        val cleanReflection = reflection.trim().take(2000)
        if (cleanTitle.isBlank() || cleanReflection.isBlank()) return
        if (isGuestMode || repository == null) {
            val entry = DevotionalJournalEntry(
                id = UUID.randomUUID().toString(),
                userId = currentUserId,
                title = cleanTitle,
                reflection = cleanReflection,
                mantraTag = mantraTag.trim().ifBlank { "Om Saravana Bhava" }.take(60)
            )
            _guestJournal.update { listOf(entry) + it }
            _statusBanner.value = "Reflection saved locally in Guest Mode (Sign in to sync)"
            return
        }
        viewModelScope.launch {
            val res = repository.addJournalEntry(currentUserId, cleanTitle, cleanReflection, mantraTag)
            _statusBanner.value = if (res.isSuccess) {
                "Journal reflection saved to your devotional diary"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save reflection"
            }
        }
    }

    fun deleteJournalEntry(entryId: String) {
        if (isGuestMode || repository == null) {
            _guestJournal.update { list -> list.filterNot { it.id == entryId } }
            return
        }
        viewModelScope.launch {
            repository.deleteJournalEntry(currentUserId, entryId)
        }
    }

    fun saveAiAnswer(question: String, answer: String, language: AppLanguage) {
        if (isGuestMode || repository == null) {
            val item = SavedAiAnswer(
                id = UUID.randomUUID().toString(),
                userId = currentUserId,
                question = question.trim().take(400),
                answer = answer.trim().take(4000),
                language = language.name
            )
            _guestSavedAnswers.update { listOf(item) + it }
            _statusBanner.value = "Answer saved locally in Guest Mode (Sign in to sync)"
            return
        }
        viewModelScope.launch {
            val res = repository.saveAiAnswer(currentUserId, question, answer, language)
            _statusBanner.value = if (res.isSuccess) {
                "Answer saved to your Scripture Library"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save answer"
            }
        }
    }

    fun deleteSavedAnswer(answerId: String) {
        if (isGuestMode || repository == null) {
            _guestSavedAnswers.update { list -> list.filterNot { it.id == answerId } }
            return
        }
        viewModelScope.launch {
            repository.deleteSavedAnswer(currentUserId, answerId)
        }
    }

    fun deleteAllMyData(onCompleted: () -> Unit = {}) {
        if (isGuestMode || repository == null) {
            _guestProfile.value = UserDevotionalProfile(
                id = currentUserId,
                userId = currentUserId,
                displayName = "Guest Devotee"
            )
            _guestJournal.value = emptyList()
            _guestSavedAnswers.value = emptyList()
            _guestBookingRequests.value = emptyList()
            _statusBanner.value = "All local Guest Mode devotional data cleared"
            onCompleted()
            return
        }
        viewModelScope.launch {
            val res = repository.deleteAllUserData(currentUserId)
            if (res.isSuccess) {
                _statusBanner.value = "All your cloud devotional records have been permanently deleted"
                onCompleted()
            } else {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete cloud data"
            }
        }
    }

    fun publishAdminContent(
        contentType: AdminContentType,
        title: String,
        subtitle: String,
        description: String,
        category: String,
        language: AppLanguage,
        mediaUrl: String,
        status: String,
        isPublic: Boolean,
        aiAssisted: Boolean = false
    ) {
        if (isGuestMode || repository == null) {
            _statusBanner.value = "Sign in with an admin Google account to publish content"
            return
        }
        viewModelScope.launch {
            val res = repository.publishAdminContent(
                contentType = contentType,
                title = title,
                subtitle = subtitle,
                description = description,
                category = category,
                language = language,
                mediaUrl = mediaUrl,
                status = status,
                isPublic = isPublic,
                approvalStatus = if (aiAssisted) "PENDING_REVIEW" else "APPROVED",
                aiAssisted = aiAssisted
            )
            _statusBanner.value = if (res.isSuccess) {
                if (aiAssisted) {
                    "Saved AI draft \"$title\" to Approval Queue (human approval required before public release)"
                } else {
                    "Published \"$title\" to Murugan Bhakti"
                }
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Admin publish failed"
            }
        }
    }

    fun approveAdminContent(item: AdminPublishedContent) {
        if (isGuestMode || repository == null) return
        viewModelScope.launch {
            val res = repository.approveAdminContent(item.id, item.title, item.contentType)
            _statusBanner.value = if (res.isSuccess) {
                "Approved & published \"${item.title}\""
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Approval failed"
            }
        }
    }

    fun toggleAdminContentVisibility(item: AdminPublishedContent) {
        if (isGuestMode || repository == null) return
        val nextPublic = item.visibility != "PUBLIC"
        val nextStatus = if (nextPublic) "PUBLISHED" else "DRAFT"
        val nextVisibility = if (nextPublic) "PUBLIC" else "ADMIN_ONLY"
        val nextApproval = if (nextPublic) "APPROVED" else item.approvalStatus
        viewModelScope.launch {
            val res = repository.updateAdminContentStatus(
                contentId = item.id,
                status = nextStatus,
                visibility = nextVisibility,
                approvalStatus = nextApproval,
                title = item.title,
                contentType = item.contentType
            )
            _statusBanner.value = if (res.isSuccess) {
                "Updated \"${item.title}\" to $nextStatus"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to update status"
            }
        }
    }

    fun deleteAdminContent(item: AdminPublishedContent) {
        if (isGuestMode || repository == null) return
        viewModelScope.launch {
            val res = repository.deleteAdminContent(item.id, item.title, item.contentType)
            if (res.isSuccess) {
                _statusBanner.value = "Content removed from catalog"
            }
        }
    }

    fun verifyStreamPortal(channel: LiveDarshanChannel) {
        _streamChecks.value = _streamChecks.value + (
            channel.id to StreamCheckStatus(checking = true, message = "Verifying official temple portal...")
        )
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    val req = Request.Builder()
                        .url(channel.officialWebsiteUrl)
                        .head()
                        .build()
                    httpClient.newCall(req).execute().use { response ->
                        if (response.isSuccessful || response.code in 300..405) {
                            StreamCheckStatus(
                                checking = false,
                                reachable = true,
                                message = "Official temple portal reachable (HTTP ${response.code}) · Status: ${channel.status.badgeText}"
                            )
                        } else {
                            StreamCheckStatus(
                                checking = false,
                                reachable = false,
                                message = "Portal returned HTTP ${response.code} · Official schedule still available"
                            )
                        }
                    }
                } catch (e: Exception) {
                    StreamCheckStatus(
                        checking = false,
                        reachable = false,
                        message = "Network unreachable (${e.javaClass.simpleName}). Retry or explore offline temple guide."
                    )
                }
            }
            _streamChecks.value = _streamChecks.value + (channel.id to result)
        }
    }

    fun mergedLiveChannels(published: List<AdminPublishedContent>): List<LiveDarshanChannel> {
        val adminChannels = published
            .filter {
                it.contentType == AdminContentType.LIVE_STREAM.name &&
                    it.visibility == "PUBLIC" &&
                    it.approvalStatus == "APPROVED"
            }
            .map { item ->
                val safeUrl = item.mediaUrl.trim().takeIf {
                    it.startsWith("https://") && !it.contains("/results?search_query=")
                } ?: "https://hrce.tn.gov.in"
                LiveDarshanChannel(
                    id = "admin_${item.id}",
                    templeName = item.title,
                    category = item.category.ifBlank { "Verified Murugan Temple" },
                    location = item.subtitle.ifBlank { "Admin Verified Channel" },
                    description = item.description.ifBlank { "Published via Murugan Bhakti Admin Studio." },
                    officialWebsiteUrl = safeUrl,
                    officialChannelUrl = safeUrl,
                    embedUrl = safeUrl,
                    recordedArchiveUrl = safeUrl,
                    status = when (item.status) {
                        "LIVE" -> StreamAvailabilityStatus.LIVE
                        "OFFLINE" -> StreamAvailabilityStatus.OFFLINE
                        "DRAFT" -> StreamAvailabilityStatus.SOURCE_UNAVAILABLE
                        else -> StreamAvailabilityStatus.UPCOMING
                    },
                    language = AppLanguage.fromRaw(item.language).displayName,
                    dailySchedule = "Admin Verified Official Broadcast",
                    hasRecordings = true,
                    thumbnailRes = com.example.R.drawable.shanmukha_peacock_sanctum_1797415739243,
                    adminManaged = true
                )
            }
        return adminChannels + MuruganCatalog.liveDarshanChannels
    }

    fun recommendedCinema(profile: UserDevotionalProfile): List<CinemaItem> {
        if (!profile.personalizationEnabled) return emptyList()
        val unwatched = MuruganCatalog.cinemaCatalog.filterNot { it.id in profile.watchedVideoIds }
        val pool = unwatched.ifEmpty { MuruganCatalog.cinemaCatalog }
        return pool.sortedByDescending { item ->
            var score = 0
            if (profile.visitedTemples.contains("tiruchendur") && item.id == "vid_soorasamharam") score += 3
            if (profile.visitedTemples.contains("palani") && item.id == "vid_temple_history_palani") score += 3
            if (profile.kavasamLastVerseIndex > 0 && item.category == "Six Sacred Abodes") score += 2
            if (!item.premiumOnly) score += 1
            score
        }.take(3)
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}
