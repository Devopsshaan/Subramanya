package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.PeacockLight
import com.example.ui.theme.SaffronFlame
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class SacredEmberSeed(
    val xFraction: Float,
    val yOffset: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float
)

/**
 * Subtle atmospheric golden lamp embers rising gently over temple imagery.
 * Respects reduced-motion preferences by rendering cleanly as a still atmospheric glow.
 */
@Composable
fun SacredHeroEmbers(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val seeds = remember {
        List(18) { i ->
            SacredEmberSeed(
                xFraction = ((i * 37 + 11) % 94 + 3) / 100f,
                yOffset = ((i * 53) % 100) / 100f,
                radius = 1.8f + (i % 3) * 1.1f,
                speed = 0.6f + (i % 4) * 0.22f,
                phase = i * 0.9f
            )
        }
    }

    if (reducedMotion) {
        Canvas(modifier = modifier.fillMaxSize()) {
            seeds.take(8).forEach { s ->
                drawCircle(
                    color = BrightGold.copy(alpha = 0.22f),
                    radius = s.radius * density,
                    center = Offset(size.width * s.xFraction, size.height * (0.3f + s.yOffset * 0.55f))
                )
            }
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "sacredEmbers")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "emberProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        seeds.forEach { s ->
            val yFrac = 1f - ((progress * s.speed + s.yOffset) % 1f)
            val drift = sin((progress * 2f * PI + s.phase).toDouble()).toFloat() * 12f
            val alpha = sin(yFrac * PI.toFloat()).coerceIn(0f, 1f) * 0.55f
            val cx = (size.width * s.xFraction + drift).coerceIn(4f, size.width - 4f)
            val cy = size.height * (0.15f + yFrac * 0.80f)
            drawCircle(
                color = SaffronFlame.copy(alpha = alpha * 0.5f),
                radius = s.radius * 2.2f * density,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = BrightGold.copy(alpha = alpha),
                radius = s.radius * density,
                center = Offset(cx, cy)
            )
        }
    }
}

/**
 * Scroll-linked parallax hero crossfade across curated South Indian Murugan temple imagery.
 * Cycles gracefully every 6 seconds unless reduced motion is enabled.
 */
@Composable
fun SacredHeroCrossfade(
    drawableIds: List<Int>,
    contentDescription: String,
    parallaxOffsetPx: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    if (drawableIds.isEmpty()) return
    var activeIndex by remember(drawableIds) { mutableIntStateOf(0) }

    LaunchedEffect(drawableIds, reducedMotion) {
        if (reducedMotion || drawableIds.size <= 1) {
            activeIndex = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(6200L)
            activeIndex = (activeIndex + 1) % drawableIds.size
        }
    }

    val motionModifier = if (reducedMotion) {
        Modifier.fillMaxSize()
    } else {
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = parallaxOffsetPx * 0.35f
                scaleX = 1.08f
                scaleY = 1.08f
            }
    }

    Box(modifier = modifier) {
        if (reducedMotion) {
            Image(
                painter = painterResource(id = drawableIds.first()),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = motionModifier
            )
        } else {
            Crossfade(
                targetState = drawableIds[activeIndex],
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                label = "heroCrossfade"
            ) { resId ->
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = motionModifier
                )
            }
        }
    }
}

/**
 * Breathing aura beacon for LIVE temple streams and active festival announcements.
 */
@Composable
fun SacredPulseBeacon(
    color: Color,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    if (reducedMotion) {
        Canvas(modifier = modifier.size(12.dp)) {
            drawCircle(color = color, radius = size.minDimension * 0.36f)
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "pulseBeacon")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseVal"
    )
    Canvas(modifier = modifier.size(12.dp)) {
        drawCircle(
            color = color.copy(alpha = (1f - pulse) * 0.55f),
            radius = size.minDimension * (0.32f + pulse * 0.22f)
        )
        drawCircle(
            color = color,
            radius = size.minDimension * 0.28f
        )
    }
}

/**
 * Animated sacred sound equalizer bars synchronized with Tanpura / Chant playback.
 */
@Composable
fun SacredAudioVisualizer(
    isPlaying: Boolean,
    reducedMotion: Boolean,
    barCount: Int = 9,
    barColor: Color = AntiqueGold,
    accentColor: Color = PeacockLight,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "audioVisualizer")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Row(
        modifier = modifier.height(26.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.width((barCount * 6).dp).height(26.dp)) {
            val spacing = size.width / barCount
            val barW = spacing * 0.58f
            for (i in 0 until barCount) {
                val frac = when {
                    !isPlaying -> 0.18f
                    reducedMotion -> 0.45f + (i % 3) * 0.16f
                    else -> {
                        val wave = 0.5f + 0.5f * sin(phase + i * 0.72f)
                        0.22f + wave * 0.74f
                    }
                }
                val h = size.height * frac
                val top = (size.height - h) * 0.5f
                drawRoundRect(
                    color = if (i % 3 == 0) accentColor else barColor,
                    topLeft = Offset(i * spacing + (spacing - barW) * 0.5f, top),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(barW * 0.5f, barW * 0.5f)
                )
            }
        }
    }
}

/**
 * Circular animated 108 Japa Mala progress arc with sacred bead markers.
 */
@Composable
fun JapaMalaProgressRing(
    progress: Float,
    reducedMotion: Boolean,
    ringSize: Dp = 212.dp,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else 420,
            easing = FastOutSlowInEasing
        ),
        label = "japaRingProgress"
    )

    Canvas(modifier = modifier.width(ringSize).height(ringSize)) {
        val strokePx = 7.dp.toPx()
        val inset = strokePx + 6.dp.toPx()
        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
        val topLeft = Offset(inset, inset)
        val center = Offset(size.width / 2f, size.height / 2f)
        val beadRadius = (size.minDimension - strokePx) / 2f - 2.dp.toPx()

        // 27 subtle Mala bead dots around the outer perimeter (4x27 = 108)
        for (i in 0 until 27) {
            val angleRad = (-90.0 + i * (360.0 / 27.0)) * PI / 180.0
            val bx = center.x + (beadRadius * cos(angleRad)).toFloat()
            val by = center.y + (beadRadius * sin(angleRad)).toFloat()
            val lit = (i.toFloat() / 27f) <= animatedProgress && animatedProgress > 0f
            drawCircle(
                color = if (lit) BrightGold else AntiqueGold.copy(alpha = 0.22f),
                radius = if (lit) 2.6.dp.toPx() else 1.8.dp.toPx(),
                center = Offset(bx, by)
            )
        }

        // Background track
        drawArc(
            color = AntiqueGold.copy(alpha = 0.16f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )

        // Glowing golden-saffron progress sweep
        if (animatedProgress > 0f) {
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(AntiqueGold, SaffronFlame, BrightGold, AntiqueGold)
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Smooth screen transition wrapper respecting reduced-motion settings.
 */
@Composable
fun <T> SacredTabTransition(
    targetState: T,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    if (reducedMotion) {
        content(targetState)
    } else {
        AnimatedContent(
            targetState = targetState,
            modifier = modifier,
            transitionSpec = {
                (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(240, easing = FastOutSlowInEasing)) { it / 28 }) togetherWith
                    fadeOut(tween(160))
            },
            label = "sacredTabTransition"
        ) { state ->
            content(state)
        }
    }
}

/**
 * Staggered spring-smooth entrance reveal for devotional cards & feature sections.
 * Bypasses animation immediately when reducedMotion is enabled.
 */
@Composable
fun SacredRevealCard(
    index: Int,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (reducedMotion) {
        Box(modifier = modifier) { content() }
        return
    }
    var visible by remember(index) { mutableIntStateOf(0) }
    LaunchedEffect(index) {
        delay((index.coerceIn(0, 6) * 45L))
        visible = 1
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible == 1) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "revealAlpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible == 1) 0f else 18f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "revealOffsetY"
    )
    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            this.translationY = offsetY
        }
    ) {
        content()
    }
}

