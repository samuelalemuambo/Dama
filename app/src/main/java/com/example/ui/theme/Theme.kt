package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DamaDarkColorScheme = darkColorScheme(
    primary = BrassGold,
    onPrimary = EspressoVoid,
    primaryContainer = BrassContainer,
    onPrimaryContainer = BrassLight,
    secondary = Cinnabar,
    onSecondary = IvoryAlabaster,
    secondaryContainer = CinnabarDeep,
    onSecondaryContainer = IvoryAlabaster,
    tertiary = EmeraldCaribbean,
    onTertiary = IvoryAlabaster,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = IvoryAlabaster,
    background = EspressoVoid,
    onBackground = ParchmentText,
    surface = WalnutSurface,
    onSurface = ParchmentText,
    surfaceVariant = WalnutElevated,
    onSurfaceVariant = SandMuted,
    surfaceContainerLowest = EspressoVoid,
    surfaceContainerLow = WalnutDark,
    surfaceContainer = WalnutSurface,
    surfaceContainerHigh = WalnutElevated,
    surfaceContainerHighest = WalnutCard,
    outline = WalnutBorder,
    outlineVariant = WalnutBorder.copy(alpha = 0.55f),
    error = CinnabarGlow,
    onError = EspressoVoid
)

val DamaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DamaClubTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DamaDarkColorScheme,
        typography = AppTypography,
        shapes = DamaShapes,
        content = content
    )
}
