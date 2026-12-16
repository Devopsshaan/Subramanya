package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.LiveDarshanChannel
import com.example.data.StreamAvailabilityStatus
import com.example.data.YouTubeLiveDiscoveryService
import com.example.ui.components.SacredPulseBeacon
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CarvedGranite
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PeacockEmerald
import com.example.ui.theme.PeacockLight
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.SanctumMaroon
import com.example.viewmodel.StreamCheckStatus

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LiveDarshanScreen(
    channels: List<LiveDarshanChannel>,
    favoriteStreamIds: List<String>,
    streamChecks: Map<String, StreamCheckStatus>,
    onToggleFavorite: (String) -> Unit,
    onVerifyPortal: (LiveDarshanChannel) -> Unit,
    alertTempleIds: List<String> = emptyList(),
    onToggleTempleAlert: (String) -> Unit = {},
    reducedMotion: Boolean = false
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }
    var embeddedChannel by remember { mutableStateOf<LiveDarshanChannel?>(null) }
    var recentChannelIds by remember { mutableStateOf<List<String>>(emptyList()) }

    val openChannelInApp: (LiveDarshanChannel) -> Unit = { ch ->
        recentChannelIds = (listOf(ch.id) + recentChannelIds.filterNot { it == ch.id }).take(4)
        embeddedChannel = ch
    }

    val categories = remember(channels) {
        listOf("All", "Favourites", "Live Now", "Recorded Archive", "Arupadai Veedu") +
            channels.map { it.category }.distinct().filterNot { it == "Arupadai Veedu" }
    }

    val filteredChannels = remember(channels, selectedCategory, favoriteStreamIds) {
        when (selectedCategory) {
            "All" -> channels
            "Favourites" -> channels.filter { it.id in favoriteStreamIds }
            "Live Now" -> channels.filter {
                it.status == StreamAvailabilityStatus.LIVE || it.status == StreamAvailabilityStatus.UPCOMING
            }
            "Recorded Archive" -> channels.filter {
                it.status == StreamAvailabilityStatus.RECORDED || it.hasRecordings
            }
            "Arupadai Veedu" -> channels.filter {
                it.category.contains("Arupadai", ignoreCase = true) ||
                    it.id in setOf(
                        "stream_palani",
                        "stream_tiruchendur",
                        "stream_thiruparankundram",
                        "stream_swamimalai",
                        "stream_thiruthani",
                        "stream_pazhamudircholai"
                    )
            }
            else -> channels.filter { it.category == selectedCategory }
        }
    }

    if (embeddedChannel != null) {
        val active = embeddedChannel!!
        var isFullScreen by remember { mutableStateOf(false) }
        var webErrorMessage by remember { mutableStateOf<String?>(null) }
        var webViewRef by remember { mutableStateOf<WebView?>(null) }

        BackHandler {
            if (isFullScreen) isFullScreen = false else embeddedChannel = null
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightNavy)
        ) {
            if (!isFullScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightElevated)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { embeddedChannel = null }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Close Stream Portal",
                            tint = AntiqueGold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = active.templeName,
                            style = MaterialTheme.typography.titleSmall,
                            color = BrightGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${active.status.badgeText} · ${active.status.detailLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PeacockLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { isFullScreen = true }) {
                        Icon(
                            imageVector = Icons.Filled.Fullscreen,
                            contentDescription = "Full Screen Portal",
                            tint = AntiqueGold
                        )
                    }
                    IconButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(active.officialWebsiteUrl)))
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open in External Browser",
                            tint = AntiqueGold
                        )
                    }
                }
            }

            val resolvedEmbedUrl = remember(active) {
                val ytId = YouTubeLiveDiscoveryService.extractYouTubeVideoId(active.videoId)
                    ?: YouTubeLiveDiscoveryService.extractYouTubeVideoId(active.embedUrl)
                ytId?.let { YouTubeLiveDiscoveryService.buildAuthorizedEmbedUrl(it) } ?: active.embedUrl
            }

            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            webViewClient = object : WebViewClient() {
                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        webErrorMessage = error?.description?.toString()
                                            ?: "Unable to load temple portal right now."
                                    }
                                }
                            }
                            loadUrl(resolvedEmbedUrl)
                            webViewRef = this
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                if (isFullScreen) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MidnightNavy.copy(alpha = 0.8f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        IconButton(onClick = { isFullScreen = false }) {
                            Icon(
                                imageVector = Icons.Filled.FullscreenExit,
                                contentDescription = "Exit Full Screen",
                                tint = BrightGold
                            )
                        }
                    }
                }

                if (webErrorMessage != null) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MidnightElevated,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                            .border(1.dp, AntiqueGold.copy(alpha = 0.5f), MaterialTheme.shapes.large)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.WifiOff, null, tint = AntiqueGold, modifier = Modifier.size(36.dp))
                            Text("Temple Portal Unreachable", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                            Text(
                                text = webErrorMessage ?: "Check your internet connection and retry.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        webErrorMessage = null
                                        webViewRef?.reload()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = MidnightNavy),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Retry")
                                }
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(active.officialWebsiteUrl)))
                                        }
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Open Browser", color = BrightGold)
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "LIVE DARSHAN 4.2 · 12 MURUGAN SHRINES",
                    style = MaterialTheme.typography.labelMedium,
                    color = AntiqueGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Verified Temple Broadcasts",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = SanctumMaroon.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, AntiqueGold.copy(alpha = 0.3f), MaterialTheme.shapes.medium)
                ) {
                    Text(
                        text = "Authenticity Policy 4.2: Zero search redirects or fabricated LIVE badges. Verified YouTube broadcasts & recorded archives play via privacy-enhanced embeds backed by server discovery; all other shrines open their official HR&CE or Temple Trust portal with real-time reachability checks.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (recentChannelIds.isNotEmpty()) {
            item {
                val recentList = recentChannelIds.mapNotNull { id -> channels.firstOrNull { it.id == id } }
                if (recentList.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "RECENTLY OPENED STREAMS",
                            style = MaterialTheme.typography.labelSmall,
                            color = PeacockLight
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            recentList.forEach { recent ->
                                Surface(
                                    onClick = { openChannelInApp(recent) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MidnightElevated,
                                    modifier = Modifier
                                        .border(1.dp, AntiqueGold.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                        .testTag("recent_stream_${recent.id}")
                                ) {
                                    Text(
                                        text = "${recent.templeName.take(22)} · ${recent.status.badgeText}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightGold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SanctumMaroon,
                            selectedLabelColor = BrightGold,
                            containerColor = MidnightElevated,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }

        if (filteredChannels.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MidnightElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                            tint = AntiqueGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No favourite temple streams yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold
                        )
                        Text(
                            text = "Tap the heart icon on any temple to pin it here and sync across your devices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredChannels, key = { it.id }) { channel ->
                val isFav = channel.id in favoriteStreamIds
                val isAlertOn = channel.id in alertTempleIds
                val checkState = streamChecks[channel.id]
                LiveDarshanCard(
                    channel = channel,
                    isFavorite = isFav,
                    isAlertSubscribed = isAlertOn,
                    reducedMotion = reducedMotion,
                    checkStatus = checkState,
                    onToggleFavorite = { onToggleFavorite(channel.id) },
                    onToggleAlert = { onToggleTempleAlert(channel.id) },
                    onVerify = { onVerifyPortal(channel) },
                    onOpenInApp = { openChannelInApp(channel) },
                    onOpenExternal = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(channel.officialWebsiteUrl))
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun LiveDarshanCard(
    channel: LiveDarshanChannel,
    isFavorite: Boolean,
    isAlertSubscribed: Boolean,
    reducedMotion: Boolean,
    checkStatus: StreamCheckStatus?,
    onToggleFavorite: () -> Unit,
    onToggleAlert: () -> Unit,
    onVerify: () -> Unit,
    onOpenInApp: () -> Unit,
    onOpenExternal: () -> Unit
) {
    val hasAuthorizedYouTubeEmbed = remember(channel) {
        YouTubeLiveDiscoveryService.extractYouTubeVideoId(channel.videoId) != null ||
            YouTubeLiveDiscoveryService.extractYouTubeVideoId(channel.embedUrl) != null
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MidnightElevated,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AntiqueGold.copy(alpha = 0.28f), MaterialTheme.shapes.large)
            .testTag("darshan_card_${channel.id}")
    ) {
        Column {
            Box(modifier = Modifier.height(148.dp).fillMaxWidth()) {
                Image(
                    painter = painterResource(id = channel.thumbnailRes),
                    contentDescription = channel.templeName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                val badgeBg = when (channel.status) {
                    StreamAvailabilityStatus.LIVE -> PeacockEmerald
                    StreamAvailabilityStatus.UPCOMING -> AntiqueGold
                    StreamAvailabilityStatus.OFFLINE -> CarvedGranite
                    StreamAvailabilityStatus.RECORDED -> SanctumMaroon
                    StreamAvailabilityStatus.VERIFICATION_REQUIRED -> SaffronFlame
                    StreamAvailabilityStatus.SOURCE_UNAVAILABLE -> Color(0xFF455A64)
                }
                val badgeFg = if (
                    channel.status == StreamAvailabilityStatus.UPCOMING ||
                    channel.status == StreamAvailabilityStatus.VERIFICATION_REQUIRED
                ) MidnightNavy else Color.White

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg.copy(alpha = 0.94f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (channel.status == StreamAvailabilityStatus.LIVE) {
                            SacredPulseBeacon(color = Color.White, reducedMotion = reducedMotion)
                        } else {
                            Icon(
                                imageVector = Icons.Filled.LiveTv,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (hasAuthorizedYouTubeEmbed) "${channel.status.badgeText} · YT EMBED" else channel.status.badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeFg
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MidnightNavy.copy(alpha = 0.78f)
                    ) {
                        IconButton(
                            onClick = onToggleAlert,
                            modifier = Modifier.testTag("alert_stream_${channel.id}")
                        ) {
                            Icon(
                                imageVector = if (isAlertSubscribed) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                                contentDescription = if (isAlertSubscribed) "Disable Temple Puja Alerts" else "Enable Temple Puja Alerts",
                                tint = if (isAlertSubscribed) BrightGold else AntiqueGold.copy(alpha = 0.75f)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MidnightNavy.copy(alpha = 0.78f)
                    ) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("fav_stream_${channel.id}")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove from Favourites" else "Add to Favourites",
                                tint = if (isFavorite) Color(0xFFFF6B6B) else AntiqueGold
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = channel.templeName,
                        style = MaterialTheme.typography.titleMedium,
                        color = BrightGold,
                        modifier = Modifier.weight(1f)
                    )
                    if (channel.adminManaged) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Admin Verified",
                            tint = PeacockLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${channel.location} · ${channel.language}",
                    style = MaterialTheme.typography.labelMedium,
                    color = AntiqueGold
                )
                Text(
                    text = channel.status.detailLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = PeacockLight
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = channel.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = channel.dailySchedule,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (checkStatus != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (checkStatus.reachable == true) PeacockEmerald.copy(alpha = 0.25f) else CarvedGranite,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (checkStatus.checking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = AntiqueGold,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = checkStatus.message,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenInApp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGold,
                            contentColor = MidnightNavy
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = when (channel.status) {
                                StreamAvailabilityStatus.LIVE -> "Watch Live"
                                StreamAvailabilityStatus.RECORDED -> "Official Archive"
                                else -> "Open Portal"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenExternal,
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open Official Website",
                            tint = BrightGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Site", color = BrightGold, style = MaterialTheme.typography.labelMedium)
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CarvedGranite,
                        modifier = Modifier.border(1.dp, AntiqueGold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    ) {
                        IconButton(onClick = onVerify) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Verify Portal Status",
                                tint = AntiqueGold
                            )
                        }
                    }
                }
            }
        }
    }
}
