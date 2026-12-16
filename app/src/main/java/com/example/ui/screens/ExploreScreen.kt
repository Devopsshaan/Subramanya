package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminContentType
import com.example.data.AdminPublishedContent
import com.example.data.AppLanguage
import com.example.data.CinemaFormat
import com.example.data.CinemaItem
import com.example.data.FestivalEvent
import com.example.data.MuruganCatalog
import com.example.data.SevaBookingRequest
import com.example.data.TempleAbode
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
import com.example.viewmodel.DataUiState

enum class ExploreSubTab(val label: String) {
    ARUPADAI("Arupadai Veedu"),
    CINEMA("Cinema & Shorts"),
    FESTIVALS("Festivals"),
    BOOKINGS("Seva & Connect")
}

@Composable
fun ExploreScreen(
    initialTab: ExploreSubTab,
    initialTempleId: String?,
    profile: UserDevotionalProfile,
    publishedContent: List<AdminPublishedContent>,
    bookingRequestsState: DataUiState<List<SevaBookingRequest>>,
    onToggleTempleVisited: (String) -> Unit,
    onMarkVideoWatched: (String) -> Unit,
    onCreateBookingRequest: (String, String, String, String, String, String, String, String) -> Unit,
    onCancelBookingRequest: (String) -> Unit,
    onEnterVirtualTemple: () -> Unit,
    onOpenLiveDarshan: () -> Unit
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var selectedTemple by remember(initialTempleId) {
        mutableStateOf(MuruganCatalog.arupadaiVeedu.firstOrNull { it.id == initialTempleId })
    }
    var activeCinema by remember { mutableStateOf<CinemaItem?>(null) }

    val currentLang = AppLanguage.fromRaw(profile.preferredLanguage)

    if (selectedTemple != null) {
        TempleDetailView(
            temple = selectedTemple!!,
            visited = selectedTemple!!.id in profile.visitedTemples,
            onBack = { selectedTemple = null },
            onToggleVisited = { onToggleTempleVisited(selectedTemple!!.id) },
            onEnterVirtualTemple = onEnterVirtualTemple,
            onOpenLiveDarshan = onOpenLiveDarshan
        )
        return
    }

    if (activeCinema != null) {
        CinemaPlayerView(
            item = activeCinema!!,
            language = currentLang,
            watched = activeCinema!!.id in profile.watchedVideoIds,
            onBack = { activeCinema = null },
            onMarkWatched = { onMarkVideoWatched(activeCinema!!.id) }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy)
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)) {
            Text(
                text = "SACRED EXPLORATION",
                style = MaterialTheme.typography.labelMedium,
                color = AntiqueGold
            )
            Text(
                text = "Pilgrimage, Cinema & Temple Seva",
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
                ExploreSubTab.entries.forEach { tab ->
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
                        modifier = Modifier.testTag("explore_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        when (activeTab) {
            ExploreSubTab.ARUPADAI -> ArupadaiVeeduList(
                visitedTemples = profile.visitedTemples,
                onSelectTemple = { selectedTemple = it }
            )
            ExploreSubTab.CINEMA -> DevotionalCinemaList(
                publishedContent = publishedContent,
                watchedIds = profile.watchedVideoIds,
                onOpenCinema = { item ->
                    onMarkVideoWatched(item.id)
                    activeCinema = item
                }
            )
            ExploreSubTab.FESTIVALS -> FestivalCalendarList(
                publishedContent = publishedContent
            )
            ExploreSubTab.BOOKINGS -> TempleConnectDirectory(
                bookingRequestsState = bookingRequestsState,
                defaultDevoteeName = profile.displayName,
                onCreateBookingRequest = onCreateBookingRequest,
                onCancelBookingRequest = onCancelBookingRequest,
                onSelectTemple = { selectedTemple = it }
            )
        }
    }
}

@Composable
private fun ArupadaiVeeduList(
    visitedTemples: List<String>,
    onSelectTemple: (TempleAbode) -> Unit
) {
    val total = MuruganCatalog.arupadaiVeedu.size
    val count = visitedTemples.count { id -> MuruganCatalog.arupadaiVeedu.any { it.id == id } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = SanctumMaroon.copy(alpha = 0.72f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AntiqueGold.copy(alpha = 0.45f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SIX SACRED ABODES PILGRIMAGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = AntiqueGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$count of $total Abodes Explored",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BrightGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { count.toFloat() / total.toFloat() },
                        color = AntiqueGold,
                        trackColor = MidnightNavy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Journey through the six ancient Tamil abodes celebrated by Poet Nakkeerar in Tirumurugatruppadai.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(MuruganCatalog.arupadaiVeedu, key = { it.id }) { temple ->
            val visited = temple.id in visitedTemples
            Surface(
                onClick = { onSelectTemple(temple) },
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (visited) PeacockLight else AntiqueGold.copy(alpha = 0.25f),
                        MaterialTheme.shapes.large
                    )
                    .testTag("arupadai_card_${temple.id}")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(MaterialTheme.shapes.medium)
                    ) {
                        Image(
                            painter = painterResource(id = temple.imageRes),
                            contentDescription = temple.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = CircleShape,
                            color = MidnightNavy.copy(alpha = 0.85f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                        ) {
                            Text(
                                text = "${temple.orderNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightGold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = temple.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = BrightGold
                            )
                            if (visited) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Explored",
                                    tint = PeacockLight,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = "${temple.tamilName} · ${temple.location}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AntiqueGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = temple.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TempleDetailView(
    temple: TempleAbode,
    visited: Boolean,
    onBack: () -> Unit,
    onToggleVisited: () -> Unit,
    onEnterVirtualTemple: () -> Unit,
    onOpenLiveDarshan: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                Image(
                    painter = painterResource(id = temple.imageRes),
                    contentDescription = temple.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, MidnightNavy)))
                )
                Surface(
                    shape = CircleShape,
                    color = MidnightNavy.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Arupadai Veedu",
                            tint = AntiqueGold
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "ABODE #${temple.orderNumber} · ${temple.tamilName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AntiqueGold
                    )
                    Text(
                        text = temple.name,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${temple.deityForm} · ${temple.location}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onToggleVisited,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (visited) PeacockEmerald else AntiqueGold,
                        contentColor = if (visited) Color.White else MidnightNavy
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("mark_temple_visited_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (visited) "Explored ✓" else "Mark Explored")
                }

                OutlinedButton(
                    onClick = {
                        val mapUri = Uri.parse("geo:${temple.latitude},${temple.longitude}?q=${Uri.encode(temple.name + " Murugan Temple")}")
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, mapUri)) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.Directions, null, tint = BrightGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Maps", color = BrightGold)
                }
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailInfoBlock("Sacred History", temple.history)
                DetailInfoBlock("Dravidian Architecture", temple.architecture)
                DetailInfoBlock("Spiritual Significance", temple.significance)
                DetailInfoBlock("Major Festivals", temple.majorFestivals.joinToString(" · "))
                DetailInfoBlock("Pilgrimage Travel", temple.travelInfo)

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = SanctumMaroon.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AntiqueGold.copy(alpha = 0.4f), MaterialTheme.shapes.medium)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("AUTHORISED TEMPLE SERVICES", style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = temple.bookingDisclosure,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(temple.officialBookingUrl)))
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Official Portal")
                            }
                            OutlinedButton(
                                onClick = onEnterVirtualTemple,
                                border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.TempleHindu, null, tint = BrightGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("3D Tour", color = BrightGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoBlock(title: String, body: String) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MidnightElevated,
        modifier = Modifier
            .fillMaxWidth()
            .border(0.8.dp, AntiqueGold.copy(alpha = 0.2f), MaterialTheme.shapes.medium)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = BrightGold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun DevotionalCinemaList(
    publishedContent: List<AdminPublishedContent>,
    watchedIds: List<String>,
    onOpenCinema: (CinemaItem) -> Unit
) {
    var selectedFormat by remember { mutableStateOf<CinemaFormat?>(null) }
    var selectedCollection by remember { mutableStateOf("All") }

    val adminVideos = remember(publishedContent) {
        publishedContent
            .filter {
                it.contentType == AdminContentType.CINEMA_VIDEO.name &&
                    it.visibility == "PUBLIC" &&
                    it.approvalStatus == "APPROVED"
            }
            .map { item ->
                val safeUrl = item.mediaUrl.trim().takeIf {
                    it.startsWith("https://") && !it.contains("/results?search_query=")
                } ?: "https://hrce.tn.gov.in"
                CinemaItem(
                    id = "admin_${item.id}",
                    title = item.title,
                    category = item.category.ifBlank { "Curated Devotional" },
                    format = CinemaFormat.STORY,
                    durationLabel = item.subtitle.ifBlank { "Curated Feature" },
                    synopsis = item.description.ifBlank { "Published via Murugan Bhakti Admin Studio." },
                    chapters = listOf("00:00 · Featured Devotional Chapter"),
                    subtitleLines = mapOf(AppLanguage.ENGLISH to listOf(item.description.ifBlank { item.title })),
                    referenceUrl = safeUrl,
                    posterRes = R.drawable.img_devotional_cinema_1797411545272,
                    adminManaged = true
                )
            }
    }
    val allItems = adminVideos + MuruganCatalog.cinemaCatalog
    val collections = remember(allItems) { listOf("All") + allItems.map { it.category }.distinct() }

    val filtered = remember(allItems, selectedFormat, selectedCollection) {
        allItems.filter { item ->
            (selectedFormat == null || item.format == selectedFormat) &&
                (selectedCollection == "All" || item.category == selectedCollection)
        }
    }
    val continueWatching = remember(allItems, watchedIds) {
        watchedIds.reversed().mapNotNull { id -> allItems.firstOrNull { it.id == id } }.take(4)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedFormat == null,
                        onClick = { selectedFormat = null },
                        label = { Text("All Formats", style = MaterialTheme.typography.labelSmall) }
                    )
                    CinemaFormat.entries.forEach { fmt ->
                        FilterChip(
                            selected = selectedFormat == fmt,
                            onClick = { selectedFormat = fmt },
                            label = { Text(fmt.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    collections.forEach { col ->
                        FilterChip(
                            selected = selectedCollection == col,
                            onClick = { selectedCollection = col },
                            label = { Text(col, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SanctumMaroon,
                                selectedLabelColor = BrightGold,
                                containerColor = CarvedGranite,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }

        if (continueWatching.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "CONTINUE WATCHING (${continueWatching.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = PeacockLight
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        continueWatching.forEach { recent ->
                            Surface(
                                onClick = { onOpenCinema(recent) },
                                shape = RoundedCornerShape(12.dp),
                                color = SanctumMaroon.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .width(196.dp)
                                    .border(1.dp, AntiqueGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .testTag("continue_watching_${recent.id}")
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = recent.format.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AntiqueGold
                                    )
                                    Text(
                                        text = recent.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrightGold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            val watched = item.id in watchedIds
            Surface(
                onClick = { onOpenCinema(item) },
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AntiqueGold.copy(alpha = 0.28f), MaterialTheme.shapes.large)
                    .testTag("cinema_card_${item.id}")
            ) {
                Column {
                    Box(modifier = Modifier.height(164.dp).fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = item.posterRes),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MidnightNavy.copy(alpha = 0.35f))
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SanctumMaroon.copy(alpha = 0.9f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = item.format.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        if (watched) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PeacockEmerald.copy(alpha = 0.9f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "WATCHED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(AntiqueGold.copy(alpha = 0.92f))
                                .align(Alignment.Center),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Play Devotional Feature",
                                tint = MidnightNavy,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = item.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = AntiqueGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.synopsis,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CinemaPlayerView(
    item: CinemaItem,
    language: AppLanguage,
    watched: Boolean,
    onBack: () -> Unit,
    onMarkWatched: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var showSubtitles by remember { mutableStateOf(true) }
    var subtitleLang by remember(language) { mutableStateOf(language) }
    var activeChapter by remember { mutableIntStateOf(0) }
    val subtitles = item.subtitleLines[subtitleLang] ?: item.subtitleLines[AppLanguage.ENGLISH].orEmpty()
    val currentSubtitle = subtitles.getOrNull(activeChapter % subtitles.size.coerceAtLeast(1)).orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                Image(
                    painter = painterResource(id = item.posterRes),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MidnightNavy.copy(alpha = 0.48f))
                )
                Surface(
                    shape = CircleShape,
                    color = MidnightNavy.copy(alpha = 0.8f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Close Player", tint = AntiqueGold)
                    }
                }
                if (showSubtitles && currentSubtitle.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MidnightNavy.copy(alpha = 0.88f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(14.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = "[${subtitleLang.shortCode}] $currentSubtitle",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrightGold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(text = "${item.category} · ${item.durationLabel}", style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = item.title, style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = item.synopsis, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = subtitleLang == lang,
                            onClick = {
                                subtitleLang = lang
                                showSubtitles = true
                            },
                            label = { Text(lang.nativeLabel, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold,
                                selectedLabelColor = MidnightNavy,
                                containerColor = MidnightElevated,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("cinema_sub_lang_${lang.name.lowercase()}")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            onMarkWatched()
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.referenceUrl)))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Official Heritage Link")
                    }
                    OutlinedButton(
                        onClick = { showSubtitles = !showSubtitles },
                        border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.Subtitles, null, tint = BrightGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (showSubtitles) "CC On" else "CC Off", color = BrightGold)
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Interactive Story Chapters", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                item.chapters.forEachIndexed { idx, chapter ->
                    Surface(
                        onClick = { activeChapter = idx },
                        shape = MaterialTheme.shapes.medium,
                        color = if (activeChapter == idx) SanctumMaroon else MidnightElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (activeChapter == idx) AntiqueGold else AntiqueGold.copy(alpha = 0.2f),
                                MaterialTheme.shapes.medium
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Movie, null, tint = AntiqueGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = chapter, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FestivalCalendarList(publishedContent: List<AdminPublishedContent>) {
    val adminFestivals = remember(publishedContent) {
        publishedContent
            .filter {
                it.contentType == AdminContentType.FESTIVAL.name &&
                    it.visibility == "PUBLIC" &&
                    it.approvalStatus == "APPROVED"
            }
            .map { item ->
                FestivalEvent(
                    id = "admin_${item.id}",
                    name = item.title,
                    tamilMonthAndTithi = item.subtitle.ifBlank { "Admin Verified Festival Date" },
                    regionalTradition = item.category.ifBlank { "Regional Panchangam" },
                    significance = item.description,
                    observanceTips = "Published and verified by Murugan Bhakti administrators.",
                    calendarNote = "Verified via Admin Calendar Studio.",
                    adminVerified = true
                )
            }
    }
    val events = adminFestivals + MuruganCatalog.festivalCalendar

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = SanctumMaroon.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, AntiqueGold.copy(alpha = 0.35f), MaterialTheme.shapes.medium)
            ) {
                Text(
                    text = "Regional Panchangam Note: Hindu lunar festival dates vary by sunrise, timezone, and Vakyam / Thirukanitha traditions. Exact annual dates are verified through regional Panchangams and the Admin Calendar Studio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        items(events, key = { it.id }) { fest ->
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AntiqueGold.copy(alpha = 0.25f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CalendarMonth, null, tint = SaffronFlame, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(fest.name, style = MaterialTheme.typography.titleMedium, color = BrightGold, modifier = Modifier.weight(1f))
                        if (fest.adminVerified) {
                            Icon(Icons.Filled.Verified, "Admin Verified", tint = PeacockLight, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(fest.tamilMonthAndTithi, style = MaterialTheme.typography.labelMedium, color = AntiqueGold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(fest.significance, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Observance: ${fest.observanceTips}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(fest.calendarNote, style = MaterialTheme.typography.labelSmall, color = PeacockLight)
                }
            }
        }
    }
}

@Composable
private fun TempleConnectDirectory(
    bookingRequestsState: DataUiState<List<SevaBookingRequest>>,
    defaultDevoteeName: String,
    onCreateBookingRequest: (String, String, String, String, String, String, String, String) -> Unit,
    onCancelBookingRequest: (String) -> Unit,
    onSelectTemple: (TempleAbode) -> Unit
) {
    val context = LocalContext.current
    var selectedSeva by remember { mutableStateOf(MuruganCatalog.templeSevaOptions.first()) }
    var devoteeName by remember { mutableStateOf(defaultDevoteeName) }
    var gotra by remember { mutableStateOf("") }
    var nakshatra by remember { mutableStateOf("") }
    var preferredDate by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = SanctumMaroon.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AntiqueGold.copy(alpha = 0.45f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("TRANSPARENT TEMPLE COMMERCE FOUNDATION", style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Seva Sankalpam Draft + Official HR&CE Handoff", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Prepare your devotee name, gotra, and nakshatra here as a saved draft (DRAFT_PENDING_PORTAL), then finalize payment and receive your official receipt directly on the temple's authorized HR&CE / Trust portal. Murugan Bhakti never fabricates puja confirmations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Structured Seva Sankalpam Draft Composer
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AntiqueGold.copy(alpha = 0.35f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Prepare Seva Request Draft", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MuruganCatalog.templeSevaOptions.forEach { opt ->
                            FilterChip(
                                selected = selectedSeva.id == opt.id,
                                onClick = { selectedSeva = opt },
                                label = { Text(opt.templeName.substringBefore(" "), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Text(
                        text = "${selectedSeva.templeName} · ${selectedSeva.sevaName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PeacockLight
                    )
                    Text(
                        text = selectedSeva.feeDisclosure,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = devoteeName,
                        onValueChange = { devoteeName = it },
                        label = { Text("Devotee Name") },
                        singleLine = true,
                        colors = templeTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("seva_devotee_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = gotra,
                            onValueChange = { gotra = it },
                            label = { Text("Gotra (Optional)") },
                            singleLine = true,
                            colors = templeTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = nakshatra,
                            onValueChange = { nakshatra = it },
                            label = { Text("Nakshatra") },
                            singleLine = true,
                            colors = templeTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = preferredDate,
                        onValueChange = { preferredDate = it },
                        label = { Text("Preferred Date / Festival (e.g., Next Krithigai)") },
                        singleLine = true,
                        colors = templeTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onCreateBookingRequest(
                                selectedSeva.templeId,
                                selectedSeva.templeName,
                                selectedSeva.sevaName,
                                devoteeName,
                                gotra,
                                nakshatra,
                                preferredDate,
                                selectedSeva.officialPortalUrl
                            )
                            gotra = ""
                            nakshatra = ""
                            preferredDate = ""
                        },
                        enabled = devoteeName.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_seva_draft_button")
                    ) {
                        Text("Save Seva Draft (Pending Official Portal)")
                    }
                }
            }
        }

        // Saved Seva Drafts
        when (bookingRequestsState) {
            is DataUiState.Loading -> item {
                Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AntiqueGold)
                }
            }
            is DataUiState.Error -> item {
                Text(bookingRequestsState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            is DataUiState.Success -> {
                if (bookingRequestsState.data.isNotEmpty()) {
                    item {
                        Text(
                            text = "Your Seva Sankalpam Drafts (${bookingRequestsState.data.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold
                        )
                    }
                    items(bookingRequestsState.data, key = { it.id }) { req ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MidnightElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.8.dp, PeacockLight.copy(alpha = 0.4f), MaterialTheme.shapes.medium)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(req.status, style = MaterialTheme.typography.labelSmall, color = SaffronFlame)
                                        Text("${req.templeName} · ${req.sevaName}", style = MaterialTheme.typography.titleSmall, color = BrightGold)
                                    }
                                    IconButton(onClick = { onCancelBookingRequest(req.id) }) {
                                        Icon(Icons.Filled.Delete, "Remove Draft", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Text(
                                    text = "Devotee: ${req.devoteeName}" +
                                        (if (req.gotra.isNotBlank()) " · Gotra: ${req.gotra}" else "") +
                                        (if (req.nakshatra.isNotBlank()) " · Star: ${req.nakshatra}" else ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Button(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(req.officialPortalUrl)))
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PeacockEmerald, contentColor = BrightGold),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Complete on Official Portal")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Official Arupadai Veedu Directory
        item {
            Text("Official HR&CE Temple Directory", style = MaterialTheme.typography.titleMedium, color = BrightGold)
        }
        items(MuruganCatalog.arupadaiVeedu, key = { "connect_${it.id}" }) { temple ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, AntiqueGold.copy(alpha = 0.25f), MaterialTheme.shapes.medium)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, null, tint = AntiqueGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${temple.name} (${temple.district})",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrightGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(temple.bookingDisclosure, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(temple.officialBookingUrl)))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Official Portal")
                        }
                        OutlinedButton(
                            onClick = { onSelectTemple(temple) },
                            border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Temple Info", color = BrightGold)
                        }
                    }
                }
            }
        }
    }
}
