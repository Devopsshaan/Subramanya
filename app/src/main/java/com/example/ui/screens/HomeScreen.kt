package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SacredAudioEngine
import com.example.data.AdminAnnouncement
import com.example.data.AdminPublishedContent
import com.example.data.AppLanguage
import com.example.data.CinemaItem
import com.example.data.MuruganCatalog
import com.example.data.StreamAvailabilityStatus
import com.example.data.TempleAbode
import com.example.data.UserDevotionalProfile
import com.example.ui.components.SacredAudioVisualizer
import com.example.ui.components.SacredHeroCrossfade
import com.example.ui.components.SacredHeroEmbers
import com.example.ui.components.SacredPulseBeacon
import com.example.ui.components.SacredRevealCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CarvedGranite
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PeacockEmerald
import com.example.ui.theme.PeacockLight
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.SanctumMaroon

@Composable
fun HomeScreen(
    profile: UserDevotionalProfile,
    publishedContent: List<AdminPublishedContent>,
    recommendedCinema: List<CinemaItem>,
    audioEngine: SacredAudioEngine,
    onEnterVirtualTemple: () -> Unit,
    onOpenLiveDarshan: () -> Unit,
    onOpenArupadaiVeedu: (String?) -> Unit,
    onOpenCinema: () -> Unit,
    onOpenFestivals: () -> Unit,
    onOpenKavasam: () -> Unit,
    onOpenSadhana: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    announcements: List<AdminAnnouncement> = emptyList()
) {
    val audioState by audioEngine.state.collectAsState()
    val currentLang = AppLanguage.fromRaw(profile.preferredLanguage)
    val totalVerses = MuruganCatalog.scriptureVerses.size
    val readIdx = profile.kavasamLastVerseIndex.toInt().coerceIn(0, totalVerses - 1)
    val visitedCount = profile.visitedTemples.size
    val listState = rememberLazyListState()
    val heroParallaxPx by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) {
                (listState.firstVisibleItemScrollOffset * 0.35f).coerceAtMost(84f)
            } else 84f
        }
    }
    val heroDrawables = remember {
        listOf(
            R.drawable.img_hero_murugan_temple_1797411539352,
            R.drawable.shanmukha_peacock_sanctum_1797415739243,
            R.drawable.tiruchendur_seashore_gopuram_1797415740113
        )
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Top Spiritual Brand Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 12.dp, top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_launcher_icon_1797411542649),
                        contentDescription = "Murugan Bhakti Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.dp, AntiqueGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "MURUGAN BHAKTI",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold
                        )
                        Text(
                            text = "Om Saravana Bhava · ${profile.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onOpenLanguagePicker,
                        shape = RoundedCornerShape(18.dp),
                        color = MidnightElevated,
                        modifier = Modifier
                            .border(1.dp, AntiqueGold.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .testTag("home_language_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Translate,
                                contentDescription = "Select Language",
                                tint = AntiqueGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currentLang.shortCode,
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenFestivals,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Festival Reminders",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.testTag("home_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Devotee Profile",
                            tint = AntiqueGold
                        )
                    }
                }
            }
        }

        // 1b. Live Admin-Curated Festival & Temple Announcements (without APK update)
        if (announcements.isNotEmpty()) {
            item {
                val activeAlert = announcements.first()
                Surface(
                    onClick = onOpenFestivals,
                    shape = MaterialTheme.shapes.medium,
                    color = SanctumMaroon.copy(alpha = 0.85f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, AntiqueGold.copy(alpha = 0.55f), MaterialTheme.shapes.medium)
                        .testTag("home_announcement_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SacredPulseBeacon(
                            color = BrightGold,
                            reducedMotion = profile.reducedMotionEnabled
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${activeAlert.category.uppercase()} · ${activeAlert.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeAlert.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 2. Hero Cinematic Temple Presentation + Scroll-Linked Parallax Crossfade & Lamp Embers
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(296.dp)
                    .clip(MaterialTheme.shapes.large)
                    .border(1.dp, AntiqueGold.copy(alpha = 0.5f), MaterialTheme.shapes.large)
                    .clickable(onClick = onEnterVirtualTemple)
            ) {
                SacredHeroCrossfade(
                    drawableIds = heroDrawables,
                    contentDescription = "South Indian Murugan Temple Sanctum",
                    parallaxOffsetPx = heroParallaxPx,
                    reducedMotion = profile.reducedMotionEnabled,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MidnightNavy.copy(alpha = 0.22f),
                                    MidnightNavy.copy(alpha = 0.48f),
                                    MidnightNavy.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                SacredHeroEmbers(
                    reducedMotion = profile.reducedMotionEnabled,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SanctumMaroon.copy(alpha = 0.88f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .border(0.8.dp, AntiqueGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = "VIRTUAL 3D SANCTUM 4.2 · 7 GLB PBR & VOLUMETRIC LIGHT",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Lord Subramanya Swamy",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enter 5 sacred temple realms with 7 PBR GLB monuments, swaying garlands, volumetric sunbeams, Shanmukha & Mayura auras, and spatial bell acoustics.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onEnterVirtualTemple,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AntiqueGold,
                                contentColor = MidnightNavy
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("enter_virtual_temple_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TempleHindu,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Enter 3D Temple",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenLiveDarshan,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_live_darshan_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LiveTv,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Live Darshan",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrightGold
                            )
                        }
                    }
                }
            }
        }

        // 3. Daily Mantra & Instant Chant Card with Audio Visualizer
        item {
            val mantra = MuruganCatalog.dailyMantra
            val isMantraPlaying = audioState.isPlaying && audioState.activeTrackId == mantra.id
            Surface(
                shape = MaterialTheme.shapes.large,
                color = SanctumMaroon.copy(alpha = 0.75f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, AntiqueGold.copy(alpha = 0.4f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "DAILY MANTRA · SHADAKSHARA",
                                style = MaterialTheme.typography.labelSmall,
                                color = AntiqueGold
                            )
                            if (isMantraPlaying) {
                                SacredAudioVisualizer(
                                    isPlaying = true,
                                    reducedMotion = profile.reducedMotionEnabled,
                                    barCount = 5
                                )
                            }
                        }
                        Text(
                            text = "${profile.japaTodayCount}/${profile.japaTarget} Today",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ஓம் சரவண பவ · Om Saravana Bhava",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = mantra.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (isMantraPlaying) {
                                    audioEngine.stopAll()
                                } else {
                                    audioEngine.playRecitation(
                                        trackId = mantra.id,
                                        title = mantra.title,
                                        text = mantra.chantText,
                                        language = currentLang,
                                        withDroneHz = mantra.droneFrequencyHz
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AntiqueGold,
                                contentColor = MidnightNavy
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("daily_mantra_play_button")
                        ) {
                            Icon(
                                imageVector = if (isMantraPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isMantraPlaying) "Stop Chant" else "Chant Now")
                        }

                        OutlinedButton(
                            onClick = onOpenSadhana,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_sadhana_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SelfImprovement,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("108 Japa Mala", color = BrightGold)
                        }
                    }
                }
            }
        }

        // 4. Continue Scripture Academy Card
        item {
            val currentVerse = MuruganCatalog.scriptureVerses[readIdx]
            SectionHeader(
                title = "Continue Scripture Academy",
                actionText = "Open Academy",
                onAction = onOpenKavasam
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                onClick = onOpenKavasam,
                shape = MaterialTheme.shapes.medium,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, AntiqueGold.copy(alpha = 0.25f), MaterialTheme.shapes.medium)
                    .testTag("home_continue_kavasam_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = AntiqueGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${currentVerse.workTitle} · Verse ${currentVerse.verseNumber}",
                                style = MaterialTheme.typography.titleSmall,
                                color = BrightGold
                            )
                        }
                        Text(
                            text = "${readIdx + 1}/$totalVerses",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentVerse.tamilOriginal.lines().firstOrNull().orEmpty(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = currentVerse.meanings[currentLang] ?: currentVerse.meanings[AppLanguage.ENGLISH].orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (readIdx + 1).toFloat() / totalVerses.toFloat() },
                        color = AntiqueGold,
                        trackColor = CarvedGranite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }

        // 5. Personalised Devotional Recommendations (respects user privacy toggle)
        if (profile.personalizationEnabled && recommendedCinema.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recommended For You",
                    actionText = "All Cinema",
                    onAction = onOpenCinema
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recommendedCinema, key = { "rec_${it.id}" }) { item ->
                        Surface(
                            onClick = onOpenCinema,
                            shape = MaterialTheme.shapes.medium,
                            color = MidnightElevated,
                            modifier = Modifier
                                .width(220.dp)
                                .border(1.dp, PeacockLight.copy(alpha = 0.35f), MaterialTheme.shapes.medium)
                        ) {
                            Column {
                                Box(modifier = Modifier.height(104.dp).fillMaxWidth()) {
                                    Image(
                                        painter = painterResource(id = item.posterRes),
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SanctumMaroon.copy(alpha = 0.9f),
                                        modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                                    ) {
                                        Text(
                                            text = item.format.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrightGold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = item.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PeacockLight,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrightGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Live Darshan Strip (12 global & Indian shrines)
        item {
            SectionHeader(
                title = "Official Temple Darshan",
                actionText = "All 12 Temples",
                onAction = onOpenLiveDarshan
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(MuruganCatalog.liveDarshanChannels.take(6), key = { it.id }) { channel ->
                    Surface(
                        onClick = onOpenLiveDarshan,
                        shape = MaterialTheme.shapes.medium,
                        color = MidnightElevated,
                        modifier = Modifier
                            .width(230.dp)
                            .border(1.dp, AntiqueGold.copy(alpha = 0.25f), MaterialTheme.shapes.medium)
                    ) {
                        Column {
                            Box(modifier = Modifier.height(110.dp).fillMaxWidth()) {
                                Image(
                                    painter = painterResource(id = channel.thumbnailRes),
                                    contentDescription = channel.templeName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                val badgeColor = when (channel.status) {
                                    StreamAvailabilityStatus.LIVE -> PeacockEmerald
                                    StreamAvailabilityStatus.UPCOMING -> AntiqueGold
                                    StreamAvailabilityStatus.OFFLINE -> CarvedGranite
                                    StreamAvailabilityStatus.RECORDED -> SanctumMaroon
                                    StreamAvailabilityStatus.VERIFICATION_REQUIRED -> SaffronFlame
                                    StreamAvailabilityStatus.SOURCE_UNAVAILABLE -> Color(0xFF455A64)
                                }
                                val badgeTextColor = if (
                                    channel.status == StreamAvailabilityStatus.UPCOMING ||
                                    channel.status == StreamAvailabilityStatus.VERIFICATION_REQUIRED
                                ) MidnightNavy else Color.White
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = badgeColor.copy(alpha = 0.94f),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = channel.status.badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeTextColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = channel.category,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrightGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = channel.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Explore Arupadai Veedu (Six Sacred Abodes)
        item {
            SectionHeader(
                title = "Arupadai Veedu ($visitedCount/6 Visited)",
                actionText = "Pilgrimage",
                onAction = { onOpenArupadaiVeedu(null) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(MuruganCatalog.arupadaiVeedu, key = { it.id }) { temple ->
                    ArupadaiHomeCard(
                        temple = temple,
                        visited = temple.id in profile.visitedTemples,
                        onClick = { onOpenArupadaiVeedu(temple.id) }
                    )
                }
            }
        }

        // 8. Devotional Cinema & Festival Quick Tiles
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = onOpenCinema,
                    shape = MaterialTheme.shapes.medium,
                    color = MidnightElevated,
                    modifier = Modifier
                        .weight(1f)
                        .height(145.dp)
                        .border(1.dp, AntiqueGold.copy(alpha = 0.3f), MaterialTheme.shapes.medium)
                        .testTag("home_cinema_card")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.tiruchendur_seashore_gopuram_1797415740113),
                            contentDescription = "Devotional Cinema",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MidnightNavy.copy(alpha = 0.68f))
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Movie,
                                contentDescription = null,
                                tint = AntiqueGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Devotional Cinema",
                                style = MaterialTheme.typography.titleSmall,
                                color = BrightGold
                            )
                            Text(
                                text = "10 Collections · Shorts & Films",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    onClick = onOpenFestivals,
                    shape = MaterialTheme.shapes.medium,
                    color = MidnightElevated,
                    modifier = Modifier
                        .weight(1f)
                        .height(145.dp)
                        .border(1.dp, SaffronFlame.copy(alpha = 0.35f), MaterialTheme.shapes.medium)
                        .testTag("home_festivals_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(listOf(SanctumMaroon, MidnightElevated))
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = SaffronFlame,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Festival Calendar",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrightGold
                        )
                        Text(
                            text = "Thaipusam, Skanda Sashti & Panchangam",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 9. AI Hindu Knowledge Assistant Banner
        item {
            Surface(
                onClick = onOpenAiAssistant,
                shape = MaterialTheme.shapes.large,
                color = MidnightElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, PeacockLight.copy(alpha = 0.45f), MaterialTheme.shapes.large)
                    .testTag("home_ai_assistant_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PeacockEmerald.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = PeacockLight,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hindu Knowledge AI 4.2",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold
                        )
                        Text(
                            text = "Verified Gemini tiers, response caching, 16+ RAG scripture sources, continuous voice mode, study plans, and quizzes in ${currentLang.displayName}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open AI Assistant",
                        tint = AntiqueGold
                    )
                }
            }
        }

        // 10. Recently Added Admin-Published Content (approved in Firestore)
        if (publishedContent.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recently Added by Temple Curators",
                    actionText = "Explore",
                    onAction = onOpenLiveDarshan
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    publishedContent.take(3).forEach { content ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MidnightElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, AntiqueGold.copy(alpha = 0.25f), MaterialTheme.shapes.medium)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${content.category.uppercase()} · ${content.status}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PeacockLight
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = content.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrightGold
                                )
                                if (content.description.isNotBlank()) {
                                    Text(
                                        text = content.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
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
private fun SectionHeader(
    title: String,
    actionText: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            onClick = onAction,
            shape = RoundedCornerShape(10.dp),
            color = Color.Transparent
        ) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = AntiqueGold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun ArupadaiHomeCard(
    temple: TempleAbode,
    visited: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MidnightElevated,
        modifier = Modifier
            .width(176.dp)
            .border(
                1.dp,
                if (visited) PeacockLight else AntiqueGold.copy(alpha = 0.28f),
                MaterialTheme.shapes.medium
            )
    ) {
        Column {
            Box(modifier = Modifier.height(104.dp).fillMaxWidth()) {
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
                        .padding(8.dp)
                ) {
                    Text(
                        text = "#${temple.orderNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (visited) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Visited",
                        tint = PeacockLight,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = temple.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = BrightGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = temple.tamilName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
