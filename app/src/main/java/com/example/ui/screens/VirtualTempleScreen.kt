package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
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
import androidx.compose.material.icons.filled.DoorSliding
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Landscape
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
    Triple("Sanctum Vel", 3, 0.05f),
    Triple("Rajagopuram", 0, 0.85f),
    Triple("Mandapam", 1, 0.45f),
    Triple("Prakaram", 2, 0.25f),
    Triple("Theppakulam", 4, 0.65f)
)

private val LIGHTING_MODES = listOf("DAWN", "NOON", "DUSK", "NIGHT")
private val QUALITY_TIERS = listOf("LOW", "MEDIUM", "HIGH")
private val ENVIRONMENTS = listOf(
    "MANDAPAM" to "Classic",
    "PALANI" to "Palani Hills",
    "TIRUCHENDUR" to "Seashore",
    "THIRUPARANKUNDRAM" to "Rock Cave",
    "PAZHAMUDIRCHOLAI" to "Sacred Grove"
)
private val DEITY_MODES = listOf(
    "SHANMUKHA" to "Shanmukha",
    "MAYURA" to "Mayura Aura",
    "VEL" to "Sacred Vel"
)
private val INSPECT_KEYS = listOf(
    "vel" to "Inspect Vel",
    "thoranam" to "Thoranam",
    "bell" to "Bronze Bell",
    "lamp" to "Brass Diya",
    "gopuram" to "Gopuram",
    "theppakulam" to "Lotus Tank"
)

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
    var envIdx by remember { mutableIntStateOf(0) }
    var deityIdx by remember { mutableIntStateOf(0) }
    var inspectIdx by remember { mutableIntStateOf(0) }
    var inspectedInfo by remember { mutableStateOf<Pair<String, String>?>(null) }
    var doorsOpen by remember { mutableStateOf(true) }
    var lampsLitCount by remember { mutableIntStateOf(8) }
    var flowerOfferings by remember { mutableIntStateOf(0) }
    var showWalkPad by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var statusFeedback by remember {
        mutableStateOf("Virtual Temple 4.2 · Streaming 7 glTF 2.0 (.glb) PBR Models · Drag to orbit, pinch to zoom")
    }

    DisposableEffect(Unit) {
        audioEngine.updateSpatialListener("Sanctum Vel", pan = 0f, distanceFactor = 0.05f)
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
                        settings.allowFileAccess = false
                        settings.cacheMode = WebSettings.LOAD_NO_CACHE
                        webChromeClient = WebChromeClient()
                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun onAssetProgress(loaded: Int, total: Int, tris: Int, lastAsset: String) {
                                    post {
                                        statusFeedback = if (loaded >= total) {
                                            "glTF 2.0 PBR Ready · $loaded/$total GLB Models ($tris unique tris) · Drag to orbit"
                                        } else {
                                            "Streaming GLB ($loaded/$total): $lastAsset..."
                                        }
                                    }
                                }

                                @JavascriptInterface
                                fun onWebGLUnavailable(reason: String) {
                                    post {
                                        use2DFallback = true
                                        statusFeedback = "Switched to 2D High-Res Fallback ($reason)"
                                    }
                                }

                                @JavascriptInterface
                                fun onObjectInspected(title: String, detail: String) {
                                    post {
                                        inspectedInfo = title to detail
                                        statusFeedback = "Inspecting $title"
                                    }
                                }
                            },
                            "AndroidTempleBridge"
                        )
                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val uri = request?.url ?: return super.shouldInterceptRequest(view, request)
                                if (uri.scheme == "https" && uri.host == "appassets.muruganbhakti.local") {
                                    val rawPath = uri.path.orEmpty().removePrefix("/assets/").removePrefix("/")
                                    if (rawPath.isEmpty() || rawPath.contains("..") || rawPath.startsWith("/")) {
                                        return WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden", emptyMap(), null)
                                    }
                                    return runCatching {
                                        val mime = when {
                                            rawPath.endsWith(".html") -> "text/html"
                                            rawPath.endsWith(".glb") -> "model/gltf-binary"
                                            rawPath.endsWith(".json") -> "application/json"
                                            rawPath.endsWith(".png") -> "image/png"
                                            else -> "application/octet-stream"
                                        }
                                        val stream = context.assets.open(rawPath)
                                        WebResourceResponse(
                                            mime,
                                            if (mime.startsWith("text/") || mime == "application/json") "UTF-8" else null,
                                            200,
                                            "OK",
                                            mapOf("Access-Control-Allow-Origin" to "https://appassets.muruganbhakti.local"),
                                            stream
                                        )
                                    }.getOrElse {
                                        WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", emptyMap(), null)
                                    }
                                }
                                return super.shouldInterceptRequest(view, request)
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                val mode = LIGHTING_MODES[lightingIdx]
                                val q = QUALITY_TIERS[qualityIdx]
                                val env = ENVIRONMENTS[envIdx].first
                                val deity = DEITY_MODES[deityIdx].first
                                view?.evaluateJavascript(
                                    "window.templeApi && (window.templeApi.setLighting('$mode'), window.templeApi.setQuality('$q'), window.templeApi.setEnvironment('$env'), window.templeApi.setDeityMode('$deity'), window.templeApi.setReducedMotion($reducedMotion));",
                                    null
                                )
                            }
                        }
                        setBackgroundColor(android.graphics.Color.parseColor("#080E1C"))
                        loadUrl("https://appassets.muruganbhakti.local/assets/temple3d.html")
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

        // Top Floating Navigation, Environment, Quality & Deity Controls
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
                    color = MidnightNavy.copy(alpha = 0.82f),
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

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Environment Switcher (Classic / Palani Hills / Tiruchendur Seashore)
                    Surface(
                        onClick = {
                            envIdx = (envIdx + 1) % ENVIRONMENTS.size
                            val (envKey, envLabel) = ENVIRONMENTS[envIdx]
                            webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.setEnvironment('$envKey');", null)
                            statusFeedback = "Temple Environment: $envLabel · Artistic 3D reconstruction"
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = MidnightNavy.copy(alpha = 0.84f),
                        modifier = Modifier
                            .border(1.dp, SaffronFlame.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .testTag("temple_environment_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Landscape, "Switch Temple Environment", tint = SaffronFlame, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = ENVIRONMENTS[envIdx].second,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightGold
                            )
                        }
                    }

                    // Deity Presentation Cycle (Shanmukha Halo / Mayura Peacock Aura / Sacred Vel)
                    Surface(
                        onClick = {
                            deityIdx = (deityIdx + 1) % DEITY_MODES.size
                            val (modeKey, modeLabel) = DEITY_MODES[deityIdx]
                            webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.setDeityMode('$modeKey');", null)
                            statusFeedback = when (modeKey) {
                                "SHANMUKHA" -> "Shanmukha 6-Flame Prabhavali illuminated · Virtual representation"
                                "MAYURA" -> "Mayura Vahana emerald-gold peacock aura illuminated · Virtual representation"
                                else -> "Sacred Beveled Golden Vel Sanctum · Virtual representation"
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = MidnightNavy.copy(alpha = 0.84f),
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
                                text = DEITY_MODES[deityIdx].second,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightGold
                            )
                        }
                    }

                    // GPU Quality Tier Selector (LOW / MEDIUM / HIGH)
                    if (!use2DFallback) {
                        Surface(
                            onClick = {
                                qualityIdx = (qualityIdx + 1) % QUALITY_TIERS.size
                                val q = QUALITY_TIERS[qualityIdx]
                                webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.setQuality('$q');", null)
                                statusFeedback = "3D GPU Quality: $q (Cook-Torrance PBR)"
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = MidnightNavy.copy(alpha = 0.84f),
                            modifier = Modifier
                                .border(1.dp, PeacockLight.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                                .testTag("temple_quality_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Tune, "GPU Quality", tint = PeacockLight, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = QUALITY_TIERS[qualityIdx],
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
                        color = MidnightNavy.copy(alpha = 0.84f),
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
                        color = MidnightNavy.copy(alpha = 0.82f),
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

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MidnightNavy.copy(alpha = 0.78f),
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

            inspectedInfo?.let { (title, detail) ->
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SanctumMaroon.copy(alpha = 0.90f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AntiqueGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .testTag("temple_inspector_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold
                            )
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = { inspectedInfo = null }) {
                            Text("Hide", color = AntiqueGold)
                        }
                    }
                }
            }
        }

        // Optional On-Screen Free-Walk Locomotion D-Pad (right side, above bottom bar)
        if (!use2DFallback && showWalkPad) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightNavy.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
                    .border(1.dp, AntiqueGold.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(onClick = {
                        webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.stepForward(1.6);", null)
                    }) {
                        Icon(Icons.Filled.KeyboardArrowUp, "Walk Forward", tint = BrightGold)
                    }
                    Row {
                        IconButton(onClick = {
                            webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.strafe(-1.2);", null)
                        }) {
                            Icon(Icons.Filled.KeyboardArrowLeft, "Step Left", tint = AntiqueGold)
                        }
                        IconButton(onClick = {
                            webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.strafe(1.2);", null)
                        }) {
                            Icon(Icons.Filled.KeyboardArrowRight, "Step Right", tint = AntiqueGold)
                        }
                    }
                    IconButton(onClick = {
                        webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.stepForward(-1.6);", null)
                    }) {
                        Icon(Icons.Filled.KeyboardArrowDown, "Walk Backward", tint = BrightGold)
                    }
                }
            }
        }

        // Bottom Interactive Temple Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, MidnightNavy.copy(alpha = 0.94f), MidnightNavy)
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TEMPLE_ZONES.forEach { (label, zoneId, distFactor) ->
                    FilterChip(
                        selected = selectedZone == zoneId,
                        onClick = {
                            selectedZone = zoneId
                            audioEngine.updateSpatialListener(label, pan = if (zoneId == 2) -0.25f else 0f, distanceFactor = distFactor)
                            webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.setZone($zoneId);", null)
                            statusFeedback = "Exploring $label · Spatial acoustic depth active"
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

                if (!use2DFallback) {
                    FilterChip(
                        selected = false,
                        onClick = {
                            inspectedInfo = null
                            selectedZone = 3
                            webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.enterFromGate();", null)
                            statusFeedback = "Cinematic Temple Entry: Gliding from Rajagopuram through Thoranam to Sanctum Vel"
                        },
                        label = { Text("Gate Entry", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MidnightElevated.copy(alpha = 0.85f),
                            labelColor = PeacockLight
                        ),
                        modifier = Modifier.testTag("temple_gate_entry_button")
                    )

                    FilterChip(
                        selected = inspectedInfo != null,
                        onClick = {
                            val (key, _) = INSPECT_KEYS[inspectIdx]
                            inspectIdx = (inspectIdx + 1) % INSPECT_KEYS.size
                            webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.inspectObject('$key');", null)
                        },
                        label = { Text(INSPECT_KEYS[inspectIdx].second, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SanctumMaroon,
                            selectedLabelColor = BrightGold,
                            containerColor = MidnightElevated.copy(alpha = 0.85f),
                            labelColor = BrightGold
                        ),
                        modifier = Modifier.testTag("temple_inspect_button")
                    )

                    FilterChip(
                        selected = showWalkPad,
                        onClick = { showWalkPad = !showWalkPad },
                        label = { Text(if (showWalkPad) "Walk On" else "Walk Pad", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AntiqueGold,
                            selectedLabelColor = MidnightNavy,
                            containerColor = MidnightElevated.copy(alpha = 0.85f),
                            labelColor = BrightGold
                        ),
                        modifier = Modifier.testTag("temple_walk_toggle_button")
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TempleActionPill(
                    icon = Icons.Filled.NotificationsActive,
                    label = "Ring Bell",
                    tint = AntiqueGold,
                    testTag = "temple_ring_bell_button",
                    onClick = {
                        val dist = TEMPLE_ZONES.firstOrNull { it.second == selectedZone }?.third ?: 0.2f
                        audioEngine.playTempleBell(pan = 0f, distanceFactor = dist)
                        webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.ringBell();", null)
                        statusFeedback = "Revolved bronze bell echoes with spatial resonance across the mandapam"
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
                    icon = Icons.Filled.DoorSliding,
                    label = if (doorsOpen) "Doors" else "Open",
                    tint = BrightGold,
                    testTag = "temple_doors_button",
                    onClick = {
                        doorsOpen = !doorsOpen
                        webViewRef?.evaluateJavascript("window.templeApi && window.templeApi.toggleDoors();", null)
                        statusFeedback = if (doorsOpen) "Carved teak sanctum doors opened for darshan" else "Carved teak sanctum doors closed"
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
                        statusFeedback = "Smoothly transitioning atmospheric lighting to $mode"
                    }
                )
                TempleActionPill(
                    icon = if (audioState.droneActive) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                    label = if (audioState.droneActive) "Spatial On" else "Audio",
                    tint = PeacockLight,
                    testTag = "temple_audio_button",
                    onClick = {
                        audioEngine.toggleTanpuraDrone(130.81)
                        statusFeedback = if (!audioState.droneActive) {
                            "Stereo spatial tanpura & sanctum acoustics active"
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
                    text = "Virtual Murugan Temple 4.2 (glTF 2.0 PBR)",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AntiqueGold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Asset-based 3D PBR architecture streaming 7 bundled glTF 2.0 binary (.glb) models (34,726 unique triangles with 57 embedded 256×256 PNG base-color, tangent-space normal, and metallic-roughness maps): Sanctum Vel with Shanmukha & Mayura Auras, Carved Teak Twin Doors & Chola Bell, Brass Kuthuvilakku Lamps, Vijayanagara Pillars, Mandapam Thoranam & Swaying Garlands, 7-Tier Rajagopuram, and Theppakulam Lotus Pavilion & Sacred Grove. Rendered via WebGL 2.0 (with WebGL 1.0 fallback) Cook-Torrance GGX PBR, volumetric sun shafts, 5 sacred temple environments, and automatic 2D fallback.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Authenticity Notice: All bundled .glb models are original devotional architectural CAD reconstructions (CC0-1.0, full attribution in assets/models/manifest.json)—not photographic scans of copyrighted temple idols or live sanctum cameras. Use Live Darshan for official temple portals.",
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
                    text = "2D High-Res Fallback · $lampsLit Diyas Lit · $flowerOfferings Flower Offerings",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrightGold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}
