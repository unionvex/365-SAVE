package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ChallengeCalendar
import com.example.domain.MonthSummary
import com.example.ui.theme.CreamSecondary
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshLimeTint
import com.example.ui.theme.FutureSurface
import com.example.ui.theme.MissedText
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftAquaTint
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.WarmIvory
import java.util.Locale

private enum class MonthlyChartMode {
    AMOUNT,
    PERCENT
}

@Composable
fun MonthlyProgressBarChartCard(
    summaries: List<MonthSummary>,
    isPlan2: Boolean,
    maxTarget: Int,
    defaultMonth: Int,
    currentMonthIn2027: Int?,
    reveal: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    if (summaries.isEmpty()) return

    var chartMode by remember { mutableStateOf(MonthlyChartMode.AMOUNT) }
    var selectedMonth by remember(defaultMonth) {
        mutableIntStateOf(defaultMonth.coerceIn(1, summaries.size))
    }

    val selectedSummary = summaries.firstOrNull { it.month == selectedMonth } ?: summaries.first()
    val axisMax = remember(maxTarget) { computeNiceAxisMax(maxTarget) }
    val showBestLegend = summaries.any { it.isBestMonth && it.savedAmount > 0 }

    EditorialCard(modifier = modifier, contentPadding = PaddingValues(18.dp)) {
        // Header + Amount / % mode toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MONTHLY PROGRESS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedGrey
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Month-by-Month Savings",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepForest
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            ChartModeToggle(
                mode = chartMode,
                onModeSelected = { chartMode = it }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Clean Legend Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendSwatch(label = "Saved", color = DarkTeal)
            if (showBestLegend) {
                ChartLegendSwatch(label = "Best month", color = FreshLime)
            }
            ChartLegendSwatch(
                label = when {
                    chartMode == MonthlyChartMode.PERCENT -> "100% goal"
                    isPlan2 -> "Even pace"
                    else -> "Target"
                },
                color = CreamSecondary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Y-axis + 12-month bar plot
        val plotHeight = 148.dp
        val labelRowHeight = 28.dp

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(plotHeight + labelRowHeight)
        ) {
            // Left Y-axis labels aligned with 100%, 50%, 0% horizontal lines
            Column(
                modifier = Modifier
                    .width(38.dp)
                    .height(plotHeight),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                val topLabel = if (chartMode == MonthlyChartMode.PERCENT) "100%" else formatAxisInr(axisMax)
                val midLabel = if (chartMode == MonthlyChartMode.PERCENT) "50%" else formatAxisInr(axisMax / 2)
                val bottomLabel = if (chartMode == MonthlyChartMode.PERCENT) "0%" else "₹0"

                AxisTickLabel(topLabel)
                AxisTickLabel(midLabel)
                AxisTickLabel(bottomLabel)
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Plot canvas gridlines overlaid with 12 interactive month bar columns
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // Subtle dashed horizontal gridlines + crisp baseline
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(plotHeight)
                ) {
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                    val strokePx = 1.dp.toPx()
                    listOf(0f, 0.5f).forEach { fraction ->
                        val y = strokePx / 2f + (size.height - strokePx) * fraction
                        drawLine(
                            color = SoftBorder,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = strokePx,
                            pathEffect = dashEffect
                        )
                    }
                    // Solid 0 baseline
                    drawLine(
                        color = SoftBorder,
                        start = Offset(0f, size.height - strokePx / 2f),
                        end = Offset(size.width, size.height - strokePx / 2f),
                        strokeWidth = strokePx
                    )
                }

                // 12 interactive month columns
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    summaries.forEach { summary ->
                        val isSelected = summary.month == selectedMonth
                        val isCurrent = currentMonthIn2027 == summary.month
                        val targetFraction = if (chartMode == MonthlyChartMode.PERCENT) {
                            1f
                        } else {
                            (summary.targetAmount.toFloat() / axisMax.toFloat()).coerceIn(0f, 1f)
                        }
                        val rawFillFraction = if (chartMode == MonthlyChartMode.PERCENT) {
                            summary.progressFraction
                        } else {
                            (summary.savedAmount.toFloat() / axisMax.toFloat()).coerceIn(0f, 1f)
                        }

                        val animatedTrack by animateFloatAsState(
                            targetValue = targetFraction * reveal,
                            animationSpec = if (reducedMotion) tween(0) else tween(420, easing = FastOutSlowInEasing),
                            label = "month_track_${summary.month}"
                        )
                        val animatedFill by animateFloatAsState(
                            targetValue = rawFillFraction * reveal,
                            animationSpec = if (reducedMotion) tween(0) else tween(480, easing = FastOutSlowInEasing),
                            label = "month_fill_${summary.month}"
                        )

                        val isFutureOnly = summary.futureDays == summary.totalDays && summary.savedAmount == 0
                        val barFillColor = when {
                            summary.isBestMonth && summary.savedAmount > 0 -> FreshLime
                            summary.savedAmount > 0 -> DarkTeal
                            else -> Color.Transparent
                        }
                        val trackColor = if (isFutureOnly) FutureSurface else CreamSecondary
                        val accessibilityLabel = buildString {
                            append(summary.name)
                            append(" 2027: ")
                            append(ChallengeCalendar.formatInr(summary.savedAmount))
                            append(" of ")
                            append(ChallengeCalendar.formatInr(summary.targetAmount))
                            append(" saved, ")
                            append(ChallengeCalendar.formatPercent(summary.progressPercent))
                            if (summary.isBestMonth && summary.savedAmount > 0) append(", best month")
                            if (isCurrent) append(", current month")
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) SoftAquaTint else Color.Transparent)
                                .semantics {
                                    contentDescription = accessibilityLabel
                                    selected = isSelected
                                }
                                .testTag("monthly_bar_${summary.month}")
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true, color = DarkTeal),
                                    role = Role.Button,
                                    onClick = { selectedMonth = summary.month }
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(plotHeight)
                                    .padding(horizontal = 2.dp)
                            ) {
                                val barW = (size.width * 0.78f).coerceAtMost(18.dp.toPx()).coerceAtLeast(8.dp.toPx())
                                val left = (size.width - barW) / 2f
                                val baseY = size.height
                                val radiusPx = 4.dp.toPx()

                                val trackH = (size.height * animatedTrack).coerceAtLeast(0f)
                                if (trackH > 0f) {
                                    drawRoundRect(
                                        color = trackColor,
                                        topLeft = Offset(left, baseY - trackH),
                                        size = Size(barW, trackH),
                                        cornerRadius = CornerRadius(radiusPx, radiusPx)
                                    )
                                }

                                if (summary.savedAmount > 0 && animatedFill > 0f) {
                                    val minVisible = 4.dp.toPx()
                                    val rawH = size.height * animatedFill
                                    val fillH = rawH.coerceAtLeast(minVisible).coerceAtMost(trackH.coerceAtLeast(minVisible))
                                    drawRoundRect(
                                        color = barFillColor,
                                        topLeft = Offset(left, baseY - fillH),
                                        size = Size(barW, fillH),
                                        cornerRadius = CornerRadius(radiusPx, radiusPx)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(labelRowHeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = summary.shortName.take(1),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected || isCurrent) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = when {
                                            isSelected -> DeepForest
                                            isCurrent -> DarkTeal
                                            else -> MutedGrey
                                        },
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> DarkTeal
                                                    isCurrent -> FreshLime
                                                    else -> Color.Transparent
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Selected Month Detail Panel with accessible 48.dp prev/next controls
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = WarmIvory,
            border = BorderStroke(1.dp, SoftBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            selectedMonth = if (selectedMonth <= 1) summaries.size else selectedMonth - 1
                        },
                        modifier = Modifier.testTag("insights_prev_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                            contentDescription = "Previous month",
                            tint = DeepForest,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${selectedSummary.name} 2027",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = DeepForest
                            )
                            if (selectedSummary.isBestMonth && selectedSummary.savedAmount > 0) {
                                PillBadge(
                                    text = "BEST",
                                    backgroundColor = FreshLimeTint,
                                    contentColor = DeepForest
                                )
                            } else if (currentMonthIn2027 == selectedSummary.month) {
                                PillBadge(
                                    text = "NOW",
                                    backgroundColor = SoftAquaTint,
                                    contentColor = DarkTeal
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${ChallengeCalendar.formatInr(selectedSummary.savedAmount)} of ${ChallengeCalendar.formatInr(selectedSummary.targetAmount)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = MutedGrey
                        )
                    }

                    IconButton(
                        onClick = {
                            selectedMonth = if (selectedMonth >= summaries.size) 1 else selectedMonth + 1
                        },
                        modifier = Modifier.testTag("insights_next_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Next month",
                            tint = DeepForest,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlatProgressBar(
                    progress = selectedSummary.progressFraction,
                    reducedMotion = reducedMotion,
                    height = 7.dp,
                    trackColor = CreamSecondary,
                    fillColor = if (selectedSummary.isBestMonth && selectedSummary.savedAmount > 0) FreshLime else DarkTeal,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${ChallengeCalendar.formatPercent(selectedSummary.progressPercent)} complete",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = DeepForest
                    )
                    Text(
                        text = "${selectedSummary.completedDays}/${selectedSummary.totalDays} days saved",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MutedGrey
                    )
                    val trailingText = when {
                        selectedSummary.missedDays > 0 -> "${selectedSummary.missedDays} missed"
                        selectedSummary.pendingDays > 0 -> "${selectedSummary.pendingDays} pending"
                        selectedSummary.futureDays > 0 -> "${selectedSummary.futureDays} upcoming"
                        else -> "All logged"
                    }
                    val trailingColor = when {
                        selectedSummary.missedDays > 0 -> MissedText
                        selectedSummary.pendingDays > 0 -> DarkTeal
                        else -> MutedGrey
                    }
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = trailingColor
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartModeToggle(
    mode: MonthlyChartMode,
    onModeSelected: (MonthlyChartMode) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CreamSecondary
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToggleSegment(
                label = "₹",
                selected = mode == MonthlyChartMode.AMOUNT,
                onClick = { onModeSelected(MonthlyChartMode.AMOUNT) },
                testTag = "insights_chart_mode_amount"
            )
            ToggleSegment(
                label = "%",
                selected = mode == MonthlyChartMode.PERCENT,
                onClick = { onModeSelected(MonthlyChartMode.PERCENT) },
                testTag = "insights_chart_mode_percent"
            )
        }
    }
}

@Composable
private fun ToggleSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .height(48.dp)
            .width(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .testTag(testTag)
            .semantics { this.selected = selected }
            .clickable(
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .padding(horizontal = 2.dp),
            shape = RoundedCornerShape(9.dp),
            color = if (selected) PureWhite else Color.Transparent,
            border = if (selected) BorderStroke(1.dp, SoftBorder) else null
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (selected) DeepForest else MutedGrey
                )
            }
        }
    }
}

@Composable
private fun AxisTickLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            fontFeatureSettings = "tnum"
        ),
        color = MutedGrey,
        maxLines = 1
    )
}

@Composable
private fun ChartLegendSwatch(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedGrey
        )
    }
}

private fun computeNiceAxisMax(rawMax: Int): Int {
    val safe = rawMax.coerceAtLeast(1)
    return when {
        safe <= 2000 -> 2000
        safe <= 4000 -> 4000
        safe <= 6000 -> 6000
        safe <= 8000 -> 8000
        safe <= 10000 -> 10000
        else -> ((safe + 1999) / 2000) * 2000
    }
}

private fun formatAxisInr(value: Int): String {
    return when {
        value <= 0 -> "₹0"
        value >= 1000 && value % 1000 == 0 -> "₹${value / 1000}k"
        value >= 1000 -> String.format(Locale.US, "₹%.1fk", value / 1000f)
        else -> "₹$value"
    }
}
