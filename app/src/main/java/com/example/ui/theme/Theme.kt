package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IronbarkColorScheme = darkColorScheme(
    primary = AmberGlow,
    onPrimary = NightInk,
    primaryContainer = CedarMid,
    onPrimaryContainer = AmberBright,
    secondary = MossGreen,
    onSecondary = ParchmentText,
    secondaryContainer = ForestTeal,
    onSecondaryContainer = RadioCyan,
    tertiary = DuskCrimson,
    onTertiary = ParchmentText,
    background = NightInk,
    onBackground = ParchmentText,
    surface = SlatePanelSolid,
    onSurface = ParchmentText,
    surfaceVariant = CedarDark,
    onSurfaceVariant = MutedSlateText,
    outline = SlateBorder
)

private val IronbarkShapes = Shapes(
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(6.dp)
)

@Composable
fun IronbarkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IronbarkColorScheme,
        typography = IronbarkTypography,
        shapes = IronbarkShapes,
        content = content
    )
}
