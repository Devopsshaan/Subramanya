package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MuruganTempleColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = MidnightNavy,
    primaryContainer = DeepMaroon,
    onPrimaryContainer = BrightGold,
    secondary = PeacockLight,
    onSecondary = MidnightNavy,
    secondaryContainer = PeacockEmerald,
    onSecondaryContainer = WarmIvory,
    tertiary = SaffronFlame,
    onTertiary = MidnightNavy,
    tertiaryContainer = DeepSaffron,
    onTertiaryContainer = WarmIvory,
    background = MidnightNavy,
    onBackground = WarmIvory,
    surface = MidnightSurface,
    onSurface = WarmIvory,
    surfaceVariant = MidnightElevated,
    onSurfaceVariant = SoftIvory,
    surfaceContainerLowest = MidnightNavy,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = MidnightElevated,
    surfaceContainerHigh = CarvedGranite,
    surfaceContainerHighest = SanctumMaroon,
    outline = MutedBronze,
    outlineVariant = StoneDivider,
    error = TempleError,
    onError = MidnightNavy,
    errorContainer = TempleErrorContainer,
    onErrorContainer = WarmIvory
)

private val MuruganShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MuruganBhaktiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MuruganTempleColorScheme,
        typography = MuruganTypography,
        shapes = MuruganShapes,
        content = content
    )
}
