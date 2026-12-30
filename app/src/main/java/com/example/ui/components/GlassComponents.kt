package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassEmeraldRim
import com.example.ui.theme.GlassSurfaceTranslucent
import com.example.ui.theme.InkSoftGrey
import com.example.ui.theme.InkWhite
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.MotionTokens
import com.example.ui.theme.ObsidianBg
import kotlinx.coroutines.delay

// Cached immutable borders & brushes so glass cards never allocate gradients during recomposition/scroll
private val DefaultHeroBorder = BorderStroke(
    width = 1.dp,
    brush = Brush.verticalGradient(
        colors = listOf(Color(0x38FFFFFF), GlassBorder, Color(0x12FFFFFF))
    )
)
private val AccentHeroBorder = BorderStroke(
    width = 1.dp,
    brush = Brush.verticalGradient(
        colors = listOf(GlassEmeraldRim, GlassBorder, Color.Transparent)
    )
)
private val DefaultHeroBrush = Brush.verticalGradient(
    colors = listOf(Color(0xFF1A221F).copy(alpha = 0.88f), GlassSurfaceTranslucent)
)
private val AccentHeroBrush = Brush.verticalGradient(
    colors = listOf(EmeraldDeep.copy(alpha = 0.92f), Color(0xFF0E1B17).copy(alpha = 0.94f))
)

/**
 * Full-bleed dark Obsidian background with cached ambient radial gradients.
 * Uses drawWithCache so brushes are created once per size change, not on every frame.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .drawWithCache {
                val topGlow = Brush.radialGradient(
                    colors = listOf(Color(0xFF103026).copy(alpha = 0.52f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.04f),
                    radius = size.width * 0.95f
                )
                val midGlow = Brush.radialGradient(
                    colors = listOf(Color(0xFF0C1D1A).copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.62f),
                    radius = size.width * 0.72f
                )
                onDrawBehind {
                    drawRect(brush = topGlow)
                    drawRect(brush = midGlow)
                }
            }
    ) {
        content()
    }
}

/**
 * Lightweight translucent dark glass hero surface with cached specular top rim and press feedback.
 * Avoids real-time backdrop blur so mid-range and budget Android phones stay silky smooth.
 */
@Composable
fun LiquidGlassHeroCard(
    modifier: Modifier = Modifier,
    accentRim: Boolean = false,
    reducedMotion: Boolean = false,
    onClick: (() -> Unit)? = null,
    cornerRadius: Int = 26,
    content: @Composable () -> Unit
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius.dp) }
    val border = if (accentRim) AccentHeroBorder else DefaultHeroBorder
    val bgBrush = if (accentRim) AccentHeroBrush else DefaultHeroBrush

    if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = shape,
            color = Color.Transparent,
            border = border,
            modifier = modifier
                .fillMaxWidth()
                .pressableFeedback(
                    interactionSource = interactionSource,
                    reducedMotion = reducedMotion,
                    pressedScale = MotionTokens.PRESS_SCALE_CARD,
                    pressedAlpha = 0.95f
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgBrush)
            ) {
                content()
            }
        }
    } else {
        Surface(
            shape = shape,
            color = Color.Transparent,
            border = border,
            modifier = modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgBrush)
            ) {
                content()
            }
        }
    }
}

/**
 * Shared accessible modal / bottom-sheet header with eyebrow label, optional trailing badge,
 * and a clear 48.dp close button.
 */
@Composable
fun Save365ModalHeader(
    eyebrow: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    eyebrowColor: Color = InkSoftGrey,
    badge: (@Composable () -> Unit)? = null,
    closeTestTag: String = "modal_close_button"
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                color = eyebrowColor
            )
            if (badge != null) badge()
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier.testTag(closeTestTag)
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Close",
                tint = InkSoftGrey,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

private val SPLASH_TIPS = listOf(
    "Small daily steps create big results.",
    "Your 2027 saving journey starts here.",
    "Every completed day brings you closer to ₹66,795."
)

/**
 * Lightweight dark splash screen displayed strictly while local initialization finishes.
 * Uses GPU-only alpha/scale entrance and an indeterminate loader (never a fake percentage).
 * Does not allocate an infinite transition when reducedMotion is enabled.
 */
@Composable
fun Save365SplashScreen(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val logoAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val logoScale = remember { Animatable(if (reducedMotion) 1f else 0.92f) }
    var tipIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            logoAlpha.animateTo(1f, tween(MotionTokens.TAB_MS, easing = MotionTokens.StandardEasing))
            logoScale.animateTo(1f, tween(MotionTokens.PAGE_MS, easing = MotionTokens.StandardEasing))
        } else {
            logoAlpha.snapTo(1f)
            logoScale.snapTo(1f)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2200L)
            tipIndex = (tipIndex + 1) % SPLASH_TIPS.size
        }
    }

    LiquidGlassBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    alpha = logoAlpha.value
                    scaleX = logoScale.value
                    scaleY = logoScale.value
                }
            ) {
                Save365LogoMark(
                    size = 86.dp,
                    variant = LogoVariant.ON_DARK,
                    containerColor = EmeraldDeep
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "365 SAVE",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = DisplaySans,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.4.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = InkWhite,
                modifier = Modifier.graphicsLayer { alpha = logoAlpha.value }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "2027 EDITION",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.0.sp),
                color = EmeraldAccent,
                modifier = Modifier.graphicsLayer { alpha = logoAlpha.value }
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Indeterminate hairline loader — honest feedback, never a fake %
            Box(
                modifier = Modifier
                    .width(148.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(GlassBorder)
            ) {
                if (reducedMotion) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(3.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(LimeAccent)
                    )
                } else {
                    SplashIndeterminateBar()
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .height(44.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = SPLASH_TIPS[tipIndex],
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else fadeIn(tween(MotionTokens.TAB_MS, easing = MotionTokens.StandardEasing)) togetherWith
                            fadeOut(tween(MotionTokens.FAST_MS, easing = MotionTokens.ExitEasing))
                    },
                    label = "splash_tip"
                ) { tip ->
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoftGrey,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SplashIndeterminateBar() {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_bar")
    val barOffset by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_bar_offset"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val segmentW = size.width * 0.35f
        val startX = barOffset * size.width
        drawRoundRect(
            color = LimeAccent,
            topLeft = Offset(startX, 0f),
            size = Size(segmentW, size.height),
            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
        )
    }
}
