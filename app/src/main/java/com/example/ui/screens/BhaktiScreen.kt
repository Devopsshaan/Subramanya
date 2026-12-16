package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SacredAudioEngine
import com.example.data.AppLanguage
import com.example.data.DevotionalJournalEntry
import com.example.data.MuruganCatalog
import com.example.data.ScriptureVerse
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
import com.example.viewmodel.AiAssistantUiState
import com.example.viewmodel.DataUiState
import com.example.viewmodel.HinduAiAssistantViewModel

enum class BhaktiSubTab(val label: String) {
    KAVASAM("Kavasam & Thiruppugazh"),
    SADHANA("108 Japa & Sadhana"),
    AUDIO("Devotional Audio"),
    AI_GUIDE("AI Scripture Guide")
}

@Composable
fun BhaktiScreen(
    initialTab: BhaktiSubTab,
    profile: UserDevotionalProfile,
    journalState: DataUiState<List<DevotionalJournalEntry>>,
    audioEngine: SacredAudioEngine,
    aiViewModel: HinduAiAssistantViewModel,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleVerseBookmark: (String) -> Unit,
    onSaveKavasamProgress: (Int) -> Unit,
    onIncrementJapa: () -> Unit,
    onResetTodayJapa: () -> Unit,
    onSetJapaTarget: (Long) -> Unit,
    onUpdateReminder: (Boolean, String) -> Unit,
    onAddJournal: (String, String, String) -> Unit,
    onDeleteJournal: (String) -> Unit,
    onSaveAiAnswer: (String, String, AppLanguage) -> Unit
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    val currentLang = AppLanguage.fromRaw(profile.preferredLanguage)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy)
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)) {
            Text(
                text = "BHAKTI & DAILY PRACTICE",
                style = MaterialTheme.typography.labelMedium,
                color = AntiqueGold
            )
            Text(
                text = "Scripture, Japa & Wisdom",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BhaktiSubTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SanctumMaroon,
                            selectedLabelColor = BrightGold,
                            containerColor = MidnightElevated,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("bhakti_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        when (activeTab) {
            BhaktiSubTab.KAVASAM -> KavasamAcademySection(
                language = currentLang,
                bookmarkedIds = profile.bookmarkedVerseIds,
                lastVerseIndex = profile.kavasamLastVerseIndex.toInt(),
                audioEngine = audioEngine,
                onSelectLanguage = onSelectLanguage,
                onToggleBookmark = onToggleVerseBookmark,
                onSaveProgress = onSaveKavasamProgress
            )
            BhaktiSubTab.SADHANA -> DailySadhanaSection(
                profile = profile,
                journalState = journalState,
                audioEngine = audioEngine,
                onIncrementJapa = onIncrementJapa,
                onResetTodayJapa = onResetTodayJapa,
                onSetJapaTarget = onSetJapaTarget,
                onUpdateReminder = onUpdateReminder,
                onAddJournal = onAddJournal,
                onDeleteJournal = onDeleteJournal
            )
            BhaktiSubTab.AUDIO -> DevotionalAudioSection(
                language = currentLang,
                audioEngine = audioEngine
            )
            BhaktiSubTab.AI_GUIDE -> HinduAiAssistantSection(
                language = currentLang,
                aiViewModel = aiViewModel,
                onSaveAnswer = onSaveAiAnswer
            )
        }
    }
}

@Composable
private fun KavasamAcademySection(
    language: AppLanguage,
    bookmarkedIds: List<String>,
    lastVerseIndex: Int,
    audioEngine: SacredAudioEngine,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSaveProgress: (Int) -> Unit
) {
    val audioState by audioEngine.state.collectAsState()
    var filterWork by remember { mutableStateOf("All") }
    val works = listOf("All", "Kanda Sashti Kavasam", "Thiruppugazh", "Bookmarked")
    val verses = remember(filterWork, bookmarkedIds) {
        when (filterWork) {
            "All" -> MuruganCatalog.scriptureVerses
            "Bookmarked" -> MuruganCatalog.scriptureVerses.filter { it.id in bookmarkedIds }
            else -> MuruganCatalog.scriptureVerses.filter { it.workTitle == filterWork }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Language quick switcher for meanings (6 Indian & English languages)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang.nativeLabel, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold,
                                selectedLabelColor = MidnightNavy,
                                containerColor = MidnightElevated,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }

                // Work filter + speed & repeat bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    works.forEach { work ->
                        FilterChip(
                            selected = filterWork == work,
                            onClick = { filterWork = work },
                            label = { Text(work, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SanctumMaroon,
                                selectedLabelColor = BrightGold,
                                containerColor = CarvedGranite,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                // Playback speed + repeat controls
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MidnightElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Speed:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            listOf(0.75f, 1.0f, 1.25f).forEach { spd ->
                                FilterChip(
                                    selected = audioState.speed == spd,
                                    onClick = { audioEngine.setSpeed(spd) },
                                    label = { Text("${spd}x", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        IconButton(onClick = { audioEngine.toggleRepeat() }) {
                            Icon(
                                imageVector = Icons.Filled.Repeat,
                                contentDescription = "Repeat Verse",
                                tint = if (audioState.repeatEnabled) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (verses.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MidnightElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No bookmarked verses yet. Tap the bookmark icon on any Kavasam or Thiruppugazh verse to save it here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            itemsIndexed(verses, key = { _, v -> v.id }) { _, verse ->
                val globalIndex = MuruganCatalog.scriptureVerses.indexOfFirst { it.id == verse.id }.coerceAtLeast(0)
                val isPlaying = audioState.isPlaying && audioState.activeTrackId == verse.id
                VerseStudyCard(
                    verse = verse,
                    language = language,
                    bookmarked = verse.id in bookmarkedIds,
                    isLastRead = globalIndex == lastVerseIndex,
                    isPlaying = isPlaying,
                    onBookmark = { onToggleBookmark(verse.id) },
                    onPlayToggle = {
                        onSaveProgress(globalIndex)
                        if (isPlaying) {
                            audioEngine.stopAll()
                        } else {
                            audioEngine.playRecitation(
                                trackId = verse.id,
                                title = "${verse.workTitle} #${verse.verseNumber}",
                                text = verse.transliteration,
                                language = AppLanguage.ENGLISH,
                                withDroneHz = 138.59
                            )
                        }
                    },
                    onMarkProgress = { onSaveProgress(globalIndex) }
                )
            }
        }
    }
}

@Composable
private fun VerseStudyCard(
    verse: ScriptureVerse,
    language: AppLanguage,
    bookmarked: Boolean,
    isLastRead: Boolean,
    isPlaying: Boolean,
    onBookmark: () -> Unit,
    onPlayToggle: () -> Unit,
    onMarkProgress: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MidnightElevated,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isLastRead) AntiqueGold else AntiqueGold.copy(alpha = 0.25f),
                MaterialTheme.shapes.large
            )
            .testTag("verse_card_${verse.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${verse.workTitle.uppercase()} · VERSE ${verse.verseNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AntiqueGold
                    )
                    Text(
                        text = verse.author,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onBookmark,
                    modifier = Modifier.testTag("bookmark_verse_${verse.id}")
                ) {
                    Icon(
                        imageVector = if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark Verse",
                        tint = if (bookmarked) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Original Tamil classical verse
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = SanctumMaroon.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = verse.tamilOriginal,
                    style = MaterialTheme.typography.headlineSmall,
                    color = BrightGold,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Text(
                text = verse.transliteration,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Pronunciation: ${verse.pronunciationGuide}",
                style = MaterialTheme.typography.labelSmall,
                color = PeacockLight
            )

            // Selected language meaning
            Surface(
                shape = MaterialTheme.shapes.small,
                color = CarvedGranite.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Meaning (${language.displayName} · ${language.nativeLabel})",
                        style = MaterialTheme.typography.labelSmall,
                        color = AntiqueGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = verse.meanings[language] ?: verse.meanings[AppLanguage.ENGLISH].orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = "Commentary: ${verse.commentary}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPlayToggle,
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPlaying) "Stop Audio" else "Listen & Chant")
                }

                OutlinedButton(
                    onClick = onMarkProgress,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (isLastRead) "Current Bookmark ✓" else "Save Progress", color = BrightGold)
                }
            }
        }
    }
}

@Composable
private fun DailySadhanaSection(
    profile: UserDevotionalProfile,
    journalState: DataUiState<List<DevotionalJournalEntry>>,
    audioEngine: SacredAudioEngine,
    onIncrementJapa: () -> Unit,
    onResetTodayJapa: () -> Unit,
    onSetJapaTarget: (Long) -> Unit,
    onUpdateReminder: (Boolean, String) -> Unit,
    onAddJournal: (String, String, String) -> Unit,
    onDeleteJournal: (String) -> Unit
) {
    var journalTitle by remember { mutableStateOf("") }
    var journalBody by remember { mutableStateOf("") }
    var journalMantra by remember { mutableStateOf("Om Saravana Bhava") }

    val target = profile.japaTarget.coerceAtLeast(1L)
    val progress = (profile.japaTodayCount.toFloat() / target.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 108 Japa Counter Medallion
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AntiqueGold.copy(alpha = 0.45f), MaterialTheme.shapes.large)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SACRED JAPA MALA · ${profile.readingStreakDays} DAY STREAK",
                        style = MaterialTheme.typography.labelSmall,
                        color = AntiqueGold
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .size(188.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(SanctumMaroon, MidnightNavy)
                                )
                            )
                            .border(3.dp, AntiqueGold, CircleShape)
                            .clickable {
                                audioEngine.triggerHaptic(22L)
                                if (profile.japaTodayCount + 1 == target) {
                                    audioEngine.playTempleBell()
                                }
                                onIncrementJapa()
                            }
                            .testTag("japa_counter_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${profile.japaTodayCount}",
                                style = MaterialTheme.typography.displayLarge,
                                color = BrightGold
                            )
                            Text(
                                text = "of $target Japa",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "TAP TO CHANT",
                                style = MaterialTheme.typography.labelSmall,
                                color = SaffronFlame
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Lifetime Cumulative Japa: ${profile.japaCountTotal} · ${(progress * 100).toInt()}% of today's sankalpa",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(27L, 54L, 108L, 1008L).forEach { count ->
                            FilterChip(
                                selected = profile.japaTarget == count,
                                onClick = { onSetJapaTarget(count) },
                                label = { Text("$count") }
                            )
                        }
                        IconButton(onClick = onResetTodayJapa) {
                            Icon(Icons.Filled.Refresh, "Reset Today's Japa", tint = AntiqueGold)
                        }
                    }
                }
            }
        }

        // Gentle Daily Prayer Reminder Card (non-guilt, user controlled)
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, AntiqueGold.copy(alpha = 0.25f), MaterialTheme.shapes.medium)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gentle Prayer Reminder", style = MaterialTheme.typography.titleSmall, color = BrightGold)
                            Text(
                                text = "Optional peaceful reminder at ${profile.reminderTime}. Customize or pause anytime.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.reminderEnabled,
                            onCheckedChange = { onUpdateReminder(it, profile.reminderTime) },
                            colors = SwitchDefaults.colors(checkedThumbColor = MidnightNavy, checkedTrackColor = AntiqueGold),
                            modifier = Modifier.testTag("sadhana_reminder_switch")
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("05:30", "06:00", "18:30", "20:00").forEach { t ->
                            FilterChip(
                                selected = profile.reminderTime == t,
                                onClick = { onUpdateReminder(profile.reminderEnabled, t) },
                                label = { Text(t, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }

        // Personal Devotional Journal Composer
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, AntiqueGold.copy(alpha = 0.3f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Personal Devotional Journal", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    OutlinedTextField(
                        value = journalTitle,
                        onValueChange = { journalTitle = it },
                        label = { Text("Reflection Title") },
                        singleLine = true,
                        colors = templeTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_title_input")
                    )
                    OutlinedTextField(
                        value = journalBody,
                        onValueChange = { journalBody = it },
                        label = { Text("Write gratitude, prayers, or family sadhana notes...") },
                        minLines = 3,
                        colors = templeTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_body_input")
                    )
                    Button(
                        onClick = {
                            if (journalTitle.isNotBlank() && journalBody.isNotBlank()) {
                                onAddJournal(journalTitle, journalBody, journalMantra)
                                journalTitle = ""
                                journalBody = ""
                            }
                        },
                        enabled = journalTitle.isNotBlank() && journalBody.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_journal_button")
                    ) {
                        Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Reflection to Cloud")
                    }
                }
            }
        }

        // Journal entries list
        when (journalState) {
            is DataUiState.Loading -> item {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AntiqueGold)
                }
            }
            is DataUiState.Error -> item {
                Text(journalState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            is DataUiState.Success -> {
                if (journalState.data.isEmpty()) {
                    item {
                        Text(
                            text = "Your devotional journal is ready. Entries sync securely to your private cloud profile.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(8.dp)
                        )
                    }
                } else {
                    items(journalState.data, key = { it.id }) { entry ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MidnightElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.8.dp, AntiqueGold.copy(alpha = 0.2f), MaterialTheme.shapes.medium)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.title, style = MaterialTheme.typography.titleSmall, color = BrightGold)
                                    Text(entry.mantraTag, style = MaterialTheme.typography.labelSmall, color = PeacockLight)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(entry.reflection, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                                IconButton(onClick = { onDeleteJournal(entry.id) }) {
                                    Icon(Icons.Filled.Delete, "Delete Entry", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DevotionalAudioSection(
    language: AppLanguage,
    audioEngine: SacredAudioEngine
) {
    val audioState by audioEngine.state.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = SanctumMaroon.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, AntiqueGold.copy(alpha = 0.35f), MaterialTheme.shapes.medium)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Timer, null, tint = AntiqueGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sleep Timer & Controls", style = MaterialTheme.typography.titleSmall, color = BrightGold)
                        }
                        if (audioState.isPlaying || audioState.droneActive) {
                            OutlinedButton(onClick = { audioEngine.stopAll() }) {
                                Text("Stop All", color = BrightGold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0 to "Off", 5 to "5m", 15 to "15m", 30 to "30m").forEach { (mins, label) ->
                            FilterChip(
                                selected = audioState.sleepTimerMinutes == mins,
                                onClick = { audioEngine.setSleepTimer(mins) },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        FilterChip(
                            selected = audioState.repeatEnabled,
                            onClick = { audioEngine.toggleRepeat() },
                            label = { Text("Repeat", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        items(MuruganCatalog.devotionalAudioTracks, key = { it.id }) { track ->
            val playing = audioState.isPlaying && audioState.activeTrackId == track.id
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (playing) AntiqueGold else AntiqueGold.copy(alpha = 0.22f),
                        MaterialTheme.shapes.large
                    )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (playing) AntiqueGold else SanctumMaroon)
                            .clickable {
                                if (playing) {
                                    audioEngine.stopAll()
                                } else {
                                    audioEngine.playRecitation(
                                        trackId = track.id,
                                        title = track.title,
                                        text = track.chantText,
                                        language = language,
                                        withDroneHz = track.droneFrequencyHz
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (playing) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = if (playing) "Stop Track" else "Play Track",
                            tint = if (playing) MidnightNavy else BrightGold
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(track.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = PeacockLight)
                        Text(track.title, style = MaterialTheme.typography.titleSmall, color = BrightGold)
                        Text(track.durationLabel, style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(track.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun HinduAiAssistantSection(
    language: AppLanguage,
    aiViewModel: HinduAiAssistantViewModel,
    onSaveAnswer: (String, String, AppLanguage) -> Unit
) {
    val messages by aiViewModel.messages.collectAsState()
    val uiState by aiViewModel.uiState.collectAsState()
    var promptInput by remember { mutableStateOf("") }

    val quickPrompts = listOf(
        "Who is Lord Subramanya?",
        "What is the meaning of Kanda Sashti Kavasam?",
        "What is the significance of Thaipusam?",
        "Explain the six sacred Arupadai Veedu abodes",
        "What is the story of Saint Arunagirinathar?"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MidnightElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PeacockLight.copy(alpha = 0.4f), MaterialTheme.shapes.large)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AutoAwesome, null, tint = PeacockLight, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Source-Grounded Hindu Knowledge Guide",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrightGold
                                )
                            }
                            Text(
                                text = "Ask about Lord Murugan, Skanda Purana, Thiruppugazh, temple architecture, or festivals. Responses cite authentic traditions in ${language.displayName} (${language.nativeLabel}).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            quickPrompts.forEach { sample ->
                                Surface(
                                    onClick = { aiViewModel.askQuestion(sample, language) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = CarvedGranite,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "“$sample”",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrightGold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { turn ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (turn.isUser) SanctumMaroon else MidnightElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            0.8.dp,
                            if (turn.isUser) AntiqueGold.copy(alpha = 0.5f) else PeacockLight.copy(alpha = 0.35f),
                            MaterialTheme.shapes.medium
                        )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (turn.isUser) "YOU" else "HINDU KNOWLEDGE ASSISTANT",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (turn.isUser) AntiqueGold else PeacockLight
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = turn.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!turn.isUser && turn.questionForSave.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { onSaveAnswer(turn.questionForSave, turn.text, language) },
                                border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("save_ai_answer_button")
                            ) {
                                Icon(Icons.Filled.Save, null, tint = BrightGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Answer", color = BrightGold)
                            }
                        }
                    }
                }
            }

            when (val st = uiState) {
                is AiAssistantUiState.Loading -> item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = AntiqueGold, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Consulting scriptural traditions...", style = MaterialTheme.typography.bodySmall, color = BrightGold)
                    }
                }
                is AiAssistantUiState.Streaming -> item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MidnightElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PeacockLight, MaterialTheme.shapes.medium)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("HINDU KNOWLEDGE ASSISTANT · STREAMING", style = MaterialTheme.typography.labelSmall, color = PeacockLight)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(st.partialText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                is AiAssistantUiState.Error -> item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = st.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                is AiAssistantUiState.Idle -> Unit
            }
        }

        // Input Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MidnightElevated)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = promptInput,
                onValueChange = { promptInput = it },
                placeholder = { Text("Ask about Murugan, scriptures, temples...") },
                singleLine = true,
                colors = templeTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_question_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = AntiqueGold
            ) {
                IconButton(
                    onClick = {
                        if (promptInput.isNotBlank()) {
                            aiViewModel.askQuestion(promptInput, language)
                            promptInput = ""
                        }
                    },
                    modifier = Modifier.testTag("ai_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Send Question", tint = MidnightNavy)
                }
            }
        }
    }
}

@Composable
internal fun templeTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AntiqueGold,
    unfocusedBorderColor = AntiqueGold.copy(alpha = 0.35f),
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedLabelColor = BrightGold,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = AntiqueGold
)
