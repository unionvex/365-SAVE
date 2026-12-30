package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorElevatedHighest = androidx.compose.ui.graphics.Color(0xFF232C28)

private val Save365ColorScheme = darkColorScheme(
    primary = LimeAccent,
    onPrimary = ObsidianBg,
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = LimeAccent,
    secondary = EmeraldAccent,
    onSecondary = ObsidianBg,
    secondaryContainer = GlassSurfaceElevated,
    onSecondaryContainer = InkWhite,
    tertiary = AquaHighlight,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = InkWhite,
    surface = GlassSurface,
    onSurface = InkWhite,
    surfaceVariant = GlassSurfaceElevated,
    onSurfaceVariant = InkSoftGrey,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = CharcoalBg,
    surfaceContainer = GlassSurface,
    surfaceContainerHigh = GlassSurfaceElevated,
    surfaceContainerHighest = ColorElevatedHighest,
    outline = GlassBorderStrong,
    outlineVariant = GlassBorder,
    error = DangerAccent,
    onError = ObsidianBg,
    errorContainer = DangerSurface,
    onErrorContainer = MissedGlassText
)

val Save365Shapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Save365Theme(
    content: @Composable () -> Unit
) {
    // Liquid Glass Black dark fintech theme
    MaterialTheme(
        colorScheme = Save365ColorScheme,
        typography = Save365Typography,
        shapes = Save365Shapes,
        content = content
    )
}
