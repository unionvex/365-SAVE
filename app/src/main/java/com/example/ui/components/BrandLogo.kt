package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.FreshLime
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftAqua
import com.example.ui.theme.WarmIvory

/**
 * Brand logo visual variants (gradient-free architectural geometric construction):
 * - PRIMARY: Deep Forest & Rich Teal interlocking S-fold mark.
 * - COMPACT_ICON: Crisp S-fold mark on Deep Forest rounded tile.
 * - MONOCHROME: Single-color S-fold silhouette for print/headers.
 * - ON_LIGHT: Optimized for Warm Ivory / Soft White surfaces.
 * - ON_DARK: Optimized for Deep Forest / Rich Teal surfaces.
 */
enum class LogoVariant {
    PRIMARY,
    COMPACT_ICON,
    MONOCHROME,
    ON_LIGHT,
    ON_DARK
}

/**
 * Architectural interlocking S-shaped ribbon symbol constructed from two
 * razor-sharp flat geometric polygons separated by a clean diagonal fold.
 * Recognizable even at 16dp.
 */
@Composable
fun Save365RibbonSymbol(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    variant: LogoVariant = LogoVariant.PRIMARY,
    monochromeColor: Color = DeepForest
) {
    Canvas(modifier = modifier.size(size)) {
        drawArchitecturalSMark(variant = variant, monochromeColor = monochromeColor)
    }
}

private fun DrawScope.drawArchitecturalSMark(
    variant: LogoVariant,
    monochromeColor: Color
) {
    val w = size.width
    val h = size.height

    // Upper interlocking ribbon fold (curves smoothly left -> right crest)
    val upperRibbon = Path().apply {
        moveTo(w * 0.24f, h * 0.44f)
        cubicTo(w * 0.14f, h * 0.30f, w * 0.24f, h * 0.12f, w * 0.46f, h * 0.12f)
        lineTo(w * 0.78f, h * 0.12f)
        cubicTo(w * 0.80f, h * 0.24f, w * 0.70f, h * 0.32f, w * 0.56f, h * 0.32f)
        lineTo(w * 0.43f, h * 0.32f)
        cubicTo(w * 0.36f, h * 0.32f, w * 0.35f, h * 0.40f, w * 0.42f, h * 0.44f)
        lineTo(w * 0.57f, h * 0.51f)
        lineTo(w * 0.45f, h * 0.57f)
        close()
    }

    // Lower interlocking ribbon fold (counter-balanced mirror into base)
    val lowerRibbon = Path().apply {
        moveTo(w * 0.76f, h * 0.56f)
        cubicTo(w * 0.86f, h * 0.70f, w * 0.76f, h * 0.88f, w * 0.54f, h * 0.88f)
        lineTo(w * 0.22f, h * 0.88f)
        cubicTo(w * 0.20f, h * 0.76f, w * 0.30f, h * 0.68f, w * 0.44f, h * 0.68f)
        lineTo(w * 0.57f, h * 0.68f)
        cubicTo(w * 0.64f, h * 0.68f, w * 0.65f, h * 0.60f, w * 0.58f, h * 0.56f)
        lineTo(w * 0.43f, h * 0.49f)
        lineTo(w * 0.55f, h * 0.43f)
        close()
    }

    // Diagonal emerald center spine binding both planes cleanly
    val upperColor: Color
    val lowerColor: Color
    when (variant) {
        LogoVariant.MONOCHROME -> {
            upperColor = monochromeColor
            lowerColor = monochromeColor.copy(alpha = 0.72f)
        }
        LogoVariant.ON_DARK, LogoVariant.COMPACT_ICON -> {
            upperColor = FreshLime
            lowerColor = SoftAqua
        }
        LogoVariant.PRIMARY, LogoVariant.ON_LIGHT -> {
            upperColor = DarkTeal
            lowerColor = DeepForest
        }
    }

    drawPath(path = lowerRibbon, color = lowerColor)
    drawPath(path = upperRibbon, color = upperColor)
}

@Composable
fun Save365LogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    variant: LogoVariant = LogoVariant.COMPACT_ICON,
    containerColor: Color = if (variant == LogoVariant.ON_LIGHT) WarmIvory else DeepForest,
    monochromeColor: Color = DeepForest
) {
    val corner = (size.value * 0.27f).dp
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Save365RibbonSymbol(
            size = size * 0.64f,
            variant = variant,
            monochromeColor = monochromeColor
        )
    }
}

/**
 * Refined Swiss-editorial horizontal wordmark lockup pairing the architectural S-fold
 * symbol with balanced Manrope numerals and tracked uppercase typography.
 */
@Composable
fun Save365Wordmark(
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    symbolSize: Dp = 36.dp,
    darkSurface: Boolean = false
) {
    val titleColor = if (darkSurface) WarmIvory else DeepForest
    val accentColor = if (darkSurface) SoftAqua else DarkTeal
    val subtitleColor = if (darkSurface) SoftAqua.copy(alpha = 0.8f) else MutedGrey
    val markVariant = if (darkSurface) LogoVariant.ON_DARK else LogoVariant.COMPACT_ICON
    val markContainer = if (darkSurface) DarkTeal else DeepForest

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Save365LogoMark(
            size = symbolSize,
            variant = markVariant,
            containerColor = markContainer
        )
        Spacer(modifier = Modifier.width(11.dp))
        Column {
            Text(
                text = buildAnnotatedString {
                    pushStyle(
                        SpanStyle(
                            fontFamily = DisplaySans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            letterSpacing = (-0.4).sp,
                            color = titleColor
                        )
                    )
                    append("365 ")
                    pop()
                    pushStyle(
                        SpanStyle(
                            fontFamily = DisplaySans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            letterSpacing = 2.0.sp,
                            color = accentColor
                        )
                    )
                    append("SAVE")
                    pop()
                },
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                maxLines = 1
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.35.sp),
                    color = subtitleColor
                )
            }
        }
    }
}

@Composable
fun Save365MonochromeLogo(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    tint: Color = PureWhite
) {
    Save365RibbonSymbol(
        modifier = modifier,
        size = size,
        variant = LogoVariant.MONOCHROME,
        monochromeColor = tint
    )
}
