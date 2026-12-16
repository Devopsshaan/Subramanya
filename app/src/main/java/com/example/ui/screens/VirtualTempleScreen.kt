package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.audio.SacredAudioEngine
import com.example.ui.components.SacredHeroEmbers
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PeacockLight
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.SanctumMaroon

private val TEMPLE_ZONES = listOf(
    "Sanctum Vel" to 3,
    "Rajagopuram" to 0,
    "Mandapam" to 1,
    "Prakaram" to 2,
    "Theppakulam" to 4
)

private val LIGHTING_MODES = listOf("DAWN", "NOON", "DUSK", "NIGHT")
private val QUALITY_TIERS = listOf("ECO", "BALANCED", "ULTRA")

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VirtualTempleScreen(
    audioEngine: SacredAudioEngine,
    reducedMotion: Boolean = false,
    onBack: () -> Unit,
    onStartJourney: () -> Unit
) {
    BackHandler { onBack() }

    val audioState by audioEngine.state.collectAsState()
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var use2DFallback by remember { mutableStateOf(false) }
    var selectedZone by remember { mutableIntStateOf(3) }
    var lightingIdx by remember { mutableIntStateOf(2) }
    var qualityIdx by remember { mutableIntStateOf(1) }
    var shanmukhaHalo by remember { mutableStateOf(true) }
    var lampsLitCount by remember { mutableIntStateOf(6) }
    var flowerOfferings by remember { mutableIntStateOf(0) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var statusFeedback by remember {
        mutableStateOf("Artistic 3D Representation · Drag to look, pinch to zoom · Sculpted granite & brass PBR")
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy)
    ) {
        if (!use2DFallback) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = true
                        settings.cacheMode = WebSettings.LOAD_NO_CACHE
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                val mode = LIGHTING_MODES[lightingIdx]
                                val q = QUALITY_TIERS[qualityIdx]
                                val deity = if (shanmukhaHalo) "SHANMUKHA" else "VEL"
                                view?.evaluateJavascript(
                                    "window.templeApi && (window.templeApi.setZone($selectedZone), window.templeApi.setLighting('$mode'), window.templeApi.setQuality('$q'), window.templeApi.setDeityMode('$deity'), window.templeApi.setReducedMotion($reducedMotion));",
                                    null
                                )
                            }
                        }
                        setBackgroundColor(android.graphics.Color.parseColor("#0A1120"))
                        loadUrl("file:///android_asset/temple3d.html")
                        webViewRef = this
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("temple_3d_webview")
            )
        } else {
            Temple2DFallbackScene(
                selectedZone = selectedZone,
                lampsLit = lampsLitCount,
                flowerOfferings = flowerOfferings,
                lightingMode = LIGHTING_MODES[lightingIdx],
                reducedMotion = reducedMotion
            )
        }

        // Top Floating Navigation, Quality & Deity Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MidnightNavy.copy(alpha = 0.80f),
                    modifier = Modifier.border(1.dp, AntiqueGold.copy(alpha = 0.45f), CircleShape)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("temple_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Return Home",
                            tint = AntiqueGold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Deity Presentation Toggle (Shanmukha Halo / Sacred Vel)
                    Surface(
                        onClick = {
                            shanmukhaHalo = !shanmukhaHalo
                            val mode = if (shanmukhaHalo) "SHANMUKHA" else "VEL"
                            webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.setDeityMode('$mode');", null)
                            statusFeedback = if (shanmukhaHalo) {
                                "Shanmukha 6-Flame Prabhavali Halo illuminated · Artistic representation"
                            } else {
                                "Sacred Golden Vel Sanctum presentation · Artistic representation"
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = MidnightNavy.copy(alpha = 0.82f),
                        modifier = Modifier
                            .border(1.dp, AntiqueGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                            .testTag("temple_deity_mode_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.AutoAwesome, "Deity Presentation", tint = BrightGold, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (shanmukhaHalo) "Shanmukha" else "Vel",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightGold
                            )
                        }
                    }

                    // 3D Quality Tier Selector (ECO / BALANCED / ULTRA)
                    if (!use2DFallback) {
                        Surface(
                            onClick = {
                                qualityIdx = (qualityIdx + 1) % QUALITY_TIERS.size
                                val q = QUALITY_TIERS[qualityIdx]
                                webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.setQuality('$q');", null)
                                statusFeedback = "3D Graphics Quality set to $q"
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = MidnightNavy.copy(alpha = 0.82f),
                            modifier = Modifier
                                .border(1.dp, PeacockLight.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                                .testTag("temple_quality_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Tune, "3D Quality", tint = PeacockLight, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = QUALITY_TIERS[qualityIdx].lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PeacockLight
                                )
                            }
                        }
                    }

                    // 2D / 3D Switch
                    Surface(
                        onClick = { use2DFallback = !use2DFallback },
                        shape = RoundedCornerShape(20.dp),
                        color = MidnightNavy.copy(alpha = 0.82f),
                        modifier = Modifier
                            .border(1.dp, AntiqueGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                            .testTag("toggle_2d_3d_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ViewInAr,
                                contentDescription = "Switch 3D or 2D Mode",
                                tint = AntiqueGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (use2DFallback) "3D" else "2D",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MidnightNavy.copy(alpha = 0.80f),
                        modifier = Modifier.border(1.dp, AntiqueGold.copy(alpha = 0.45f), CircleShape)
                    ) {
                        IconButton(
                            onClick = { showInfoDialog = true },
                            modifier = Modifier.testTag("temple_info_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = "Temple Architecture Info",
                                tint = AntiqueGold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MidnightNavy.copy(alpha = 0.76f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, AntiqueGold.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = statusFeedback,
                    style = MaterialTheme.typography.labelSmall,
                    color = BrightGold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Bottom Interactive Temple Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, MidnightNavy.copy(alpha = 0.92f), MidnightNavy)
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TEMPLE_ZONES.forEach { (label, zoneId) ->
                    FilterChip(
                        selected = selectedZone == zoneId,
                        onClick = {
                            selectedZone = zoneId
                            webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.setZone($zoneId);", null)
                            statusFeedback = "Exploring $label · Artistic South Indian sacred architecture"
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SanctumMaroon,
                            selectedLabelColor = BrightGold,
                            containerColor = MidnightElevated.copy(alpha = 0.85f),
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedZone == zoneId,
                            borderColor = AntiqueGold.copy(alpha = 0.3f),
                            selectedBorderColor = AntiqueGold
                        ),
                        modifier = Modifier.testTag("temple_zone_$zoneId")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TempleActionPill(
                    icon = Icons.Filled.NotificationsActive,
                    label = "Ring Bell",
                    tint = AntiqueGold,
                    testTag = "temple_ring_bell_button",
                    onClick = {
                        audioEngine.playTempleBell()
                        webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.ringBell();", null)
                        statusFeedback = "Bronze temple bell echoes through the octagonal granite mandapam"
                    }
                )
                TempleActionPill(
                    icon = Icons.Filled.LocalFireDepartment,
                    label = "Diya ($lampsLitCount)",
                    tint = SaffronFlame,
                    testTag = "temple_light_diya_button",
                    onClick = {
                        audioEngine.triggerHaptic(28L)
                        lampsLitCount = if (lampsLitCount >= 18) 6 else lampsLitCount + 2
                        webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.lightDiya();", null)
                        statusFeedback = "Virtual brass kuthuvilakku lit ($lampsLitCount glowing) · Personal devotion"
                    }
                )
                TempleActionPill(
                    icon = Icons.Filled.FilterVintage,
                    label = "Flowers",
                    tint = Color(0xFFFF8A8A),
                    testTag = "temple_offer_flowers_button",
                    onClick = {
                        audioEngine.triggerHaptic(20L)
                        flowerOfferings++
                        webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.offerFlowers();", null)
                        statusFeedback = "Jasmine, marigold & hibiscus offered ($flowerOfferings) · Virtual gesture"
                    }
                )
                TempleActionPill(
                    icon = Icons.Filled.LightMode,
                    label = LIGHTING_MODES[lightingIdx].lowercase().replaceFirstChar { it.uppercase() },
                    tint = BrightGold,
                    testTag = "temple_lighting_button",
                    onClick = {
                        lightingIdx = (lightingIdx + 1) % LIGHTING_MODES.size
                        val mode = LIGHTING_MODES[lightingIdx]
                        webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.setLighting('$mode');", null)
                        statusFeedback = "Lighting transitioned to $mode darshan ambiance"
                    }
                )
                TempleActionPill(
                    icon = if (audioState.droneActive) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                    label = if (audioState.droneActive) "Sound On" else "Ambient",
                    tint = PeacockLight,
                    testTag = "temple_audio_button",
                    onClick = {
                        audioEngine.toggleTanpuraDrone(130.81)
                        statusFeedback = if (!audioState.droneActive) {
                            "Sacred acoustic tanpura drone active"
                        } else {
                            "Ambient temple audio muted"
                        }
                    }
                )
            }
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            containerColor = MidnightElevated,
            title = {
                Text(
                    text = "Virtual Murugan Temple 3.0",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AntiqueGold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Inspired by classical Dravidian Murugan shrines: a 7-tiered Rajagopuram, octagonal fluted granite pillars, sculpted Mayil (Peacock), Shanmukha 6-flame Prabhavali halo, hanging brass lamps, and animated Theppakulam courtyard tank.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Authenticity Note: This is an artistic 3D devotional reconstruction—not a live camera broadcast or exact replica of a physical temple idol. Use the Live Darshan tab for official temple feeds.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showInfoDialog = false
                        onStartJourney()
                    }
                ) {
                    Text("Start Sadhana Journey", color = AntiqueGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun TempleActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MidnightElevated.copy(alpha = 0.9f),
        modifier = Modifier
            .border(1.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun Temple2DFallbackScene(
    selectedZone: Int,
    lampsLit: Int,
    flowerOfferings: Int,
    lightingMode: String,
    reducedMotion: Boolean
) {
    val imageRes = when (selectedZone) {
        0 -> R.drawable.tiruchendur_seashore_gopuram_1797415740113
        1 -> R.drawable.shanmukha_peacock_sanctum_1797415739243
        2 -> R.drawable.img_hero_murugan_temple_1797411539352
        4 -> R.drawable.img_arupadai_palani_1797411543242
        else -> R.drawable.img_sanctum_vel_darshan_1797411544777
    }
    val infinite = rememberInfiniteTransition(label = "lampGlow")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.18f,
        targetValue = if (reducedMotion) 0.24f else 0.42f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "glowAlpha"
    )
    val tintOverlay = when (lightingMode) {
        "DAWN" -> SaffronFlame.copy(alpha = 0.14f)
        "NOON" -> BrightGold.copy(alpha = 0.08f)
        "NIGHT" -> MidnightNavy.copy(alpha = 0.45f)
        else -> SanctumMaroon.copy(alpha = 0.18f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = "2D High-Resolution Virtual Temple View",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(tintOverlay))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(glowAlpha * (lampsLit / 18f).coerceIn(0.4f, 1f))
                .background(
                    Brush.radialGradient(
                        colors = listOf(SaffronFlame.copy(alpha = 0.55f), Color.Transparent)
                    )
                )
        )
        SacredHeroEmbers(reducedMotion = reducedMotion)
        AnimatedVisibility(
            visible = flowerOfferings > 0,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 120.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctumMaroon.copy(alpha = 0.85f),
                modifier = Modifier.border(1.dp, AntiqueGold, RoundedCornerShape(20.dp))
            ) {
                Text(
                    text = "2D Devotional View · $lampsLit Diyas Lit · $flowerOfferings Flower Offerings",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrightGold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}
