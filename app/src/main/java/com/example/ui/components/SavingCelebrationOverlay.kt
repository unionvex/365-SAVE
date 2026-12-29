package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.ChallengeCalendar
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.FreshLime
import com.example.ui.theme.MotionTokens
import com.example.ui.theme.SoftAqua
import com.example.ui.theme.WarmIvory
import kotlinx.coroutines.delay

/**
 * Emitted only after a genuine saving is confirmed and persisted locally.
 * Never triggered by preview interactions, edits, or undos.
 */
data class SavingCelebrationEvent(
    val id: Long,
    val savedAmount: Int,
    val dayLabel: String,
    val updatedTotalSaved: Int,
    val updatedPercent: Float,
    val updatedFraction: Float,
    val completedDays: Int
)

/**
 * Restrained Swiss-editorial celebration card shown when a saving is confirmed.
 * Uses a single crisp ring pulse and animated progress advance (no loud confetti).
 */
@Composable
fun SavingCelebrationDialog(
    event: SavingCelebrationEvent,
    reducedMotion: Boolean,
    onDismiss: () -> Unit
) {
    val entrance = remember(event.id) { Animatable(if (reducedMotion) 1f else 0f) }
    val pulse = remember(event.id) { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(event.id) {
        if (!reducedMotion) {
            entrance.animateTo(1f, tween(MotionTokens.MODAL_MS, easing = MotionTokens.StandardEasing))
            pulse.animateTo(1f, tween(700, easing = MotionTokens.StandardEasing))
        }
        delay(MotionTokens.CELEBRATION_HOLD_MS)
        onDismiss()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            onClick = onDismiss,
            shape = RoundedCornerShape(24.dp),
            color = DeepForest,
            border = BorderStroke(1.dp, DarkTeal),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .fillMaxWidth()
                .testTag("saving_celebration_dialog")
                .graphicsLayer {
                    val s = 0.94f + 0.06f * entrance.value
                    scaleX = s
                    scaleY = s
                    alpha = entrance.value
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Checkmark emblem with single subtle ring pulse
                Box(
                    modifier = Modifier.size(72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (!reducedMotion) {
                        Canvas(modifier = Modifier.size(72.dp)) {
                            val r = (size.minDimension / 2f) * (0.68f + 0.30f * pulse.value)
                            drawCircle(
                                color = FreshLime.copy(alpha = (1f - pulse.value) * 0.45f),
                                radius = r,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(FreshLime),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Saving confirmed",
                            tint = DeepForest,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "SAVING CONFIRMED",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftAqua
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "+${ChallengeCalendar.formatInr(event.savedAmount)}",
                    style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                    color = WarmIvory
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = event.dayLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftAqua.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(thickness = 1.dp, color = DarkTeal)
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "TOTAL SAVED",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftAqua
                        )
                        Text(
                            text = ChallengeCalendar.formatInr(event.updatedTotalSaved),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = WarmIvory
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = ChallengeCalendar.formatPercent(event.updatedPercent),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = FreshLime
                        )
                        Text(
                            text = "${event.completedDays} / 365",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = SoftAqua
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                SegmentedScaleProgressBar(
                    progress = event.updatedFraction,
                    reducedMotion = reducedMotion,
                    height = 8.dp,
                    trackColor = DarkTeal,
                    fillColor = FreshLime,
                    tickColor = DeepForest
                )

                Spacer(modifier = Modifier.height(18.dp))
                PrimaryActionButton(
                    text = "Done",
                    onClick = onDismiss,
                    reducedMotion = reducedMotion,
                    containerColor = FreshLime,
                    contentColor = DeepForest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("celebration_done_button")
                )
            }
        }
    }
}
