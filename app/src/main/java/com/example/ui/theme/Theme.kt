package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val Save365ColorScheme = lightColorScheme(
    primary = DarkTeal,
    onPrimary = PureWhite,
    primaryContainer = SoftAquaTint,
    onPrimaryContainer = DeepForest,
    secondary = FreshTeal,
    onSecondary = DeepForest,
    secondaryContainer = CreamSecondary,
    onSecondaryContainer = Charcoal,
    tertiary = FreshLime,
    onTertiary = DeepForest,
    background = WarmIvory,
    onBackground = Charcoal,
    surface = PureWhite,
    onSurface = Charcoal,
    surfaceVariant = CreamSecondary,
    onSurfaceVariant = MutedGrey,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = WarmIvory,
    surfaceContainer = CreamSecondary,
    surfaceContainerHigh = SoftAquaTint,
    surfaceContainerHighest = SoftBorder,
    outline = SoftBorder,
    outlineVariant = SoftBorder,
    error = SubtleDestructive,
    onError = PureWhite,
    errorContainer = SubtleDestructiveSurface,
    onErrorContainer = SubtleDestructive
)

val Save365Shapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun Save365Theme(
    content: @Composable () -> Unit
) {
    // Strictly light mode premium fintech identity
    MaterialTheme(
        colorScheme = Save365ColorScheme,
        typography = Save365Typography,
        shapes = Save365Shapes,
        content = content
    )
}
