package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FunverseDarkColorScheme = darkColorScheme(
    primary = ElectricPurple,
    onPrimary = CrispWhite,
    primaryContainer = ElectricPurpleContainer,
    onPrimaryContainer = ElectricPurpleBright,
    secondary = SapphireBlue,
    onSecondary = CrispWhite,
    secondaryContainer = SapphireContainer,
    onSecondaryContainer = SkyCyan,
    tertiary = WarmGold,
    onTertiary = CosmicVoid,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = RadiantGold,
    background = CosmicVoid,
    onBackground = CrispWhite,
    surface = CosmicAbyss,
    onSurface = CrispWhite,
    surfaceVariant = CosmicSurface,
    onSurfaceVariant = SoftLavenderText,
    surfaceContainerLow = CosmicAbyss,
    surfaceContainer = CosmicSurface,
    surfaceContainerHigh = CosmicSurfaceElevated,
    outline = CosmicOutline,
    error = CoralAlert,
    onError = CrispWhite
)

val FunverseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FunverseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FunverseDarkColorScheme,
        typography = FunverseTypography,
        shapes = FunverseShapes,
        content = content
    )
}
