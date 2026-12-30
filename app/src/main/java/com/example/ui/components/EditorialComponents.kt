package com.example.ui.components

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ChallengeCalendar
import com.example.domain.SavingMethod
import com.example.ui.theme.FreshLimeTint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceTranslucent
import com.example.ui.theme.InkSoftGrey
import com.example.ui.theme.InkWhite
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.MotionTokens
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SoftBorder

// Cached default glass border to prevent Brush allocations on every scroll/recomposition
private val DefaultGlassCardBorder = BorderStroke(
    width = 1.dp,
    brush = Brush.verticalGradient(listOf(Color(0x30FFFFFF), GlassBorder, Color(0x10FFFFFF)))
)

/**
 * Reusable GPU-only tactile press feedback shared across buttons, cards, and navigation items.
 * Zero layout thrash and zero action delay; honors reducedMotion.
 */
fun Modifier.pressableFeedback(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    reducedMotion: Boolean = false,
    pressedScale: Float = MotionTokens.PRESS_SCALE_CARD,
    pressedAlpha: Float = MotionTokens.PRESS_ALPHA
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reducedMotion) pressedScale else 1f,
        animationSpec = MotionTokens.pressTween(reducedMotion),
        label = "press_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedAlpha else 1f,
        animationSpec = MotionTokens.pressTween(reducedMotion),
        label = "press_alpha"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
        this.alpha = alpha
    }
}

/**
 * Lightweight frosted Liquid Glass card with cached specular hairline border and tactile press feedback.
 */
@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    containerColor: Color = GlassSurfaceTranslucent,
    borderColor: Color = GlassBorder,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    reducedMotion: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val rimBorder = if (borderColor == GlassBorder && borderWidth == 1.dp) {
        DefaultGlassCardBorder
    } else {
        remember(borderColor, borderWidth) { BorderStroke(borderWidth, borderColor) }
    }
    if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            modifier = modifier
                .fillMaxWidth()
                .pressableFeedback(
                    interactionSource = interactionSource,
                    reducedMotion = reducedMotion,
                    pressedScale = MotionTokens.PRESS_SCALE_CARD,
                    pressedAlpha = 0.94f
                ),
            shape = shape,
            color = containerColor,
            border = rimBorder,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            border = rimBorder,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun AnimatedProgressRing(
    progress: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 148.dp,
    strokeWidth: Dp = 12.dp,
    trackColor: Color = GlassSurfaceElevated,
    progressColor: Color = LimeAccent,
    secondaryRingColor: Color? = null,
    centerContent: @Composable () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = MotionTokens.PROGRESS_MS, easing = MotionTokens.StandardEasing),
        label = "progress_ring"
    )
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val sw = strokeWidth.toPx()
            val inset = sw / 2f
            val arcSize = Size(this.size.width - sw, this.size.height - sw)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = sw, cap = StrokeCap.Round)
            )
            if (secondaryRingColor != null) {
                val innerInset = sw * 1.45f
                val innerSize = Size(this.size.width - innerInset * 2f, this.size.height - innerInset * 2f)
                if (innerSize.width > 0f && innerSize.height > 0f) {
                    drawArc(
                        color = secondaryRingColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(innerInset, innerInset),
                        size = innerSize,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
            if (animatedProgress > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

/**
 * Transitions rupee totals with a crisp vertical fade/slide between EXACT values.
 * Never counts through intermediate fake totals that could mislead users.
 */
@Composable
fun AnimatedInrText(
    amount: Int,
    reducedMotion: Boolean,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = InkWhite
) {
    val resolvedStyle = remember(style) { style.copy(fontFeatureSettings = "tnum") }
    AnimatedContent(
        targetState = amount,
        transitionSpec = { MotionTokens.amountTransition(reducedMotion) },
        label = "inr_exact_transition",
        modifier = modifier
    ) { exactAmount ->
        Text(
            text = ChallengeCalendar.formatInr(exactAmount),
            style = resolvedStyle,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * High-contrast primary CTA with instant GPU press feedback, optional inline loading spinner,
 * immediate execution with boot-safe double-tap protection, and NO continuous idle pulse loop.
 */
@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    reducedMotion: Boolean = false,
    containerColor: Color = LimeAccent,
    contentColor: Color = ObsidianBg,
    highlightPulse: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    var lastClickMs by remember { mutableLongStateOf(-1L) }
    val interactive = enabled && !isLoading

    // Static subtle highlight rim instead of a continuous 60 FPS infinite pulse loop
    val staticHighlightBorder = remember(highlightPulse, interactive) {
        if (highlightPulse && interactive) BorderStroke(1.2.dp, InkWhite.copy(alpha = 0.32f)) else null
    }

    Button(
        onClick = {
            if (!isLoading) {
                val now = SystemClock.elapsedRealtime()
                if (lastClickMs < 0L || now - lastClickMs >= MotionTokens.DOUBLE_TAP_GUARD_MS) {
                    lastClickMs = now
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            }
        },
        enabled = interactive,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        border = staticHighlightBorder,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = if (isLoading) containerColor.copy(alpha = 0.72f) else GlassSurfaceElevated,
            disabledContentColor = if (isLoading) contentColor else MutedGrey
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 16.dp),
        modifier = modifier
            .heightIn(min = 56.dp)
            .pressableFeedback(
                interactionSource = interactionSource,
                enabled = interactive,
                reducedMotion = reducedMotion,
                pressedScale = MotionTokens.PRESS_SCALE_PRIMARY,
                pressedAlpha = MotionTokens.PRESS_ALPHA
            )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = contentColor,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    reducedMotion: Boolean = false,
    leadingIcon: ImageVector? = null,
    contentColor: Color = InkWhite,
    containerColor: Color = GlassSurfaceTranslucent,
    borderColor: Color = SoftBorder
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    var lastClickMs by remember { mutableLongStateOf(-1L) }
    val interactive = enabled && !isLoading
    val border = remember(borderColor) { BorderStroke(1.dp, borderColor) }

    OutlinedButton(
        onClick = {
            if (!isLoading) {
                val now = SystemClock.elapsedRealtime()
                if (lastClickMs < 0L || now - lastClickMs >= MotionTokens.DOUBLE_TAP_GUARD_MS) {
                    lastClickMs = now
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            }
        },
        enabled = interactive,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        border = border,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 52.dp)
            .pressableFeedback(
                interactionSource = interactionSource,
                enabled = interactive,
                reducedMotion = reducedMotion,
                pressedScale = MotionTokens.PRESS_SCALE_SECONDARY,
                pressedAlpha = MotionTokens.PRESS_ALPHA_SECONDARY
            )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = contentColor,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PillBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    leadingIcon: ImageVector? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        border = borderColor?.let { BorderStroke(1.dp, it) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Pure draw-phase progress bar (zero measure/layout pass per animation frame).
 */
@Composable
fun FlatProgressBar(
    progress: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    trackColor: Color = GlassSurfaceElevated,
    fillColor: Color = LimeAccent
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = MotionTokens.PROGRESS_MS, easing = MotionTokens.StandardEasing),
        label = "flat_progress"
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
    ) {
        val r = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = trackColor,
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = r
        )
        if (animated > 0f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset.Zero,
                size = Size(width = size.width * animated, height = size.height),
                cornerRadius = r
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    eyebrow: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (eyebrow != null) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                    color = InkSoftGrey
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = InkWhite
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoftGrey
                )
            }
        }
        if (trailing != null) {
            trailing()
        } else if (actionLabel != null && onAction != null) {
            Surface(
                onClick = onAction,
                shape = RoundedCornerShape(10.dp),
                color = Color.Transparent,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = LimeAccent
                    )
                }
            }
        }
    }
}

@Composable
fun StatusSavedBadge(modifier: Modifier = Modifier) {
    PillBadge(
        text = "SAVED",
        backgroundColor = FreshLimeTint,
        contentColor = LimeAccent,
        borderColor = LimeAccent.copy(alpha = 0.4f),
        leadingIcon = Icons.Outlined.CheckCircle,
        modifier = modifier
    )
}

/**
 * Pure draw-phase segmented progress bar (zero layout passes during animation).
 */
@Composable
fun SegmentedScaleProgressBar(
    progress: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    segments: Int = 12,
    height: Dp = 8.dp,
    trackColor: Color = GlassSurfaceElevated,
    fillColor: Color = LimeAccent,
    tickColor: Color = ObsidianBg
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.PROGRESS_MS, easing = MotionTokens.StandardEasing),
        label = "segmented_progress"
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
    ) {
        val r = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = trackColor,
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = r
        )
        if (animated > 0f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset.Zero,
                size = Size(width = size.width * animated, height = size.height),
                cornerRadius = r
            )
        }
        if (segments > 1) {
            val tickW = 2.dp.toPx()
            for (i in 1 until segments) {
                val x = (size.width * i) / segments
                drawRect(
                    color = tickColor,
                    topLeft = Offset(x - tickW / 2f, 0f),
                    size = Size(tickW, size.height)
                )
            }
        }
    }
}

/**
 * Consistent empty state card with icon, clear copy, and optional action.
 */
@Composable
fun Save365EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(GlassSurfaceElevated)
                .border(1.dp, GlassBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = InkSoftGrey,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = InkWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MutedGrey,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryActionButton(
                text = actionLabel,
                onClick = onAction
            )
        }
    }
}

/**
 * Non-blocking skeleton placeholder bar honoring reducedMotion (no idle pulse when reduced).
 */
@Composable
fun Save365SkeletonBox(
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
    cornerRadius: Dp = 10.dp
) {
    val alpha = if (reducedMotion) {
        0.5f
    } else {
        val pulse = rememberInfiniteTransition(label = "skeleton_pulse")
        pulse.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.72f,
            animationSpec = infiniteRepeatable(
                animation = tween(MotionTokens.LOADING_PULSE_MS, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "skeleton_alpha"
        ).value
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .graphicsLayer { this.alpha = alpha }
            .background(GlassSurfaceElevated)
    )
}

/**
 * Small inline loading indicator for background actions (export/import/save).
 */
@Composable
fun Save365InlineLoader(
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = LimeAccent
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CircularProgressIndicator(
            color = tint,
            strokeWidth = 2.dp,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = InkSoftGrey
        )
    }
}

fun savingMethodIcon(method: SavingMethod): ImageVector = when (method) {
    SavingMethod.BANK_UPI -> Icons.Outlined.AccountBalance
    SavingMethod.MONEY_BOX -> Icons.Outlined.Savings
    SavingMethod.CASH_ENVELOPE -> Icons.Outlined.MailOutline
    SavingMethod.MANUAL_TRACKING -> Icons.Outlined.EditNote
}
