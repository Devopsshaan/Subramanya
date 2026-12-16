package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminContentType
import com.example.data.AdminPublishedContent
import com.example.data.AppLanguage
import com.example.data.DevotionalJournalEntry
import com.example.data.LiveDarshanChannel
import com.example.data.MuruganCatalog
import com.example.data.MuruganFirestoreRepository
import com.example.data.SavedAiAnswer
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
    private val repository: MuruganFirestoreRepository?,
    val currentUserId: String,
    initialDisplayName: String,
    val isGuestMode: Boolean = false
) : ViewModel() {

    val isAdmin: Boolean = if (isGuestMode) false else repository?.isCurrentUserAdmin() == true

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

    init {
        if (!isGuestMode && repository != null) {
            viewModelScope.launch {
                repository.ensureUserProfile(currentUserId, initialDisplayName)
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
            if (res.isSuccess) {
                _statusBanner.value = "Language set to ${language.displayName} (${language.nativeLabel})"
            } else {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update language"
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

    fun updateSubscriptionTier(tier: SubscriptionTier, message: String) {
        if (isGuestMode || repository == null) {
            _guestProfile.update { it.copy(subscriptionTier = tier.name) }
            _statusBanner.value = message
            return
        }
        viewModelScope.launch {
            val res = repository.updateProfileFields(
                currentUserId,
                mapOf("subscriptionTier" to tier.name)
            )
            _statusBanner.value = if (res.isSuccess) {
                message
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Unable to update membership"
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

    fun publishAdminContent(
        contentType: AdminContentType,
        title: String,
        subtitle: String,
        description: String,
        category: String,
        language: AppLanguage,
        mediaUrl: String,
        status: String,
        isPublic: Boolean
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
                isPublic = isPublic
            )
            _statusBanner.value = if (res.isSuccess) {
                "Published \"$title\" to Murugan Bhakti"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Admin publish failed"
            }
        }
    }

    fun toggleAdminContentVisibility(item: AdminPublishedContent) {
        if (isGuestMode || repository == null) return
        val nextPublic = item.visibility != "PUBLIC"
        val nextStatus = if (nextPublic) "PUBLISHED" else "DRAFT"
        val nextVisibility = if (nextPublic) "PUBLIC" else "ADMIN_ONLY"
        viewModelScope.launch {
            val res = repository.updateAdminContentStatus(item.id, nextStatus, nextVisibility)
            _statusBanner.value = if (res.isSuccess) {
                "Updated \"${item.title}\" to $nextStatus"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to update status"
            }
        }
    }

    fun deleteAdminContent(contentId: String) {
        if (isGuestMode || repository == null) return
        viewModelScope.launch {
            val res = repository.deleteAdminContent(contentId)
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
                                message = if (channel.status == StreamAvailabilityStatus.OFFLINE) {
                                    "Official temple portal reachable · Live feed currently OFFLINE (recordings available)"
                                } else {
                                    "Official portal verified (HTTP ${response.code}) · Tap to open official broadcast"
                                }
                            )
                        } else {
                            StreamCheckStatus(
                                checking = false,
                                reachable = false,
                                message = "Portal returned HTTP ${response.code} · Try official YouTube archive"
                            )
                        }
                    }
                } catch (e: Exception) {
                    StreamCheckStatus(
                        checking = false,
                        reachable = false,
                        message = "Unable to reach portal right now (${e.javaClass.simpleName}). Recorded guide available."
                    )
                }
            }
            _streamChecks.value = _streamChecks.value + (channel.id to result)
        }
    }

    fun mergedLiveChannels(published: List<AdminPublishedContent>): List<LiveDarshanChannel> {
        val adminChannels = published
            .filter { it.contentType == AdminContentType.LIVE_STREAM.name && it.visibility == "PUBLIC" }
            .map { item ->
                LiveDarshanChannel(
                    id = "admin_${item.id}",
                    templeName = item.title,
                    category = item.category.ifBlank { "Verified Murugan Temple" },
                    location = item.subtitle.ifBlank { "Admin Verified Channel" },
                    description = item.description.ifBlank { "Published via Murugan Bhakti Admin Studio." },
                    officialWebsiteUrl = item.mediaUrl.ifBlank { "https://hrce.tn.gov.in" },
                    officialChannelUrl = item.mediaUrl.ifBlank { "https://www.youtube.com/results?search_query=${item.title}" },
                    embedUrl = item.mediaUrl.ifBlank { "https://hrce.tn.gov.in" },
                    status = when (item.status) {
                        "OFFLINE" -> StreamAvailabilityStatus.OFFLINE
                        "LIVE" -> StreamAvailabilityStatus.OFFICIAL_CHANNEL
                        else -> StreamAvailabilityStatus.OFFICIAL_CHANNEL
                    },
                    language = AppLanguage.fromRaw(item.language).displayName,
                    dailySchedule = "Admin Verified Broadcast",
                    hasRecordings = true,
                    thumbnailRes = com.example.R.drawable.img_hero_murugan_temple_1797411539352,
                    adminManaged = true
                )
            }
        return adminChannels + MuruganCatalog.liveDarshanChannels
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}
