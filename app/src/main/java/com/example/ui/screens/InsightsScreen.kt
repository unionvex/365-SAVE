package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.ChallengeCalendar
import com.example.domain.CumulativePoint
import com.example.domain.SavingPlan
import com.example.ui.MainUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.MonthlyProgressBarChartCard
import com.example.ui.components.PillBadge
import com.example.ui.theme.CreamSecondary
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshTeal
import com.example.ui.theme.FutureSurface
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.WarmIvory

private data class WeeklyBarPoint(
    val label: String,
    val saved: Boolean,
    val amount: Int
)

@Composable
fun InsightsScreen(
    uiState: MainUiState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val snapshot = uiState.snapshot
    val stats = snapshot.stats
    val isPlan2 = uiState.activePlan == SavingPlan.PICK_ANY_NUMBER
    val hasSavings = stats.completedDays > 0
    val reducedMotion = uiState.preferences.reducedMotion

    // Compute real 7-day weekly window strictly from local records (no fake numbers)
    val weeklyPoints = remember(uiState.today, uiState.plan1RecordsByKey, uiState.plan2RecordsByKey, isPlan2) {
        val allDays = ChallengeCalendar.allDays2027
        val todayIdx = allDays.indexOfFirst { it.date == uiState.today }
        val slice = when {
            todayIdx >= 0 -> allDays.subList((todayIdx - 6).coerceAtLeast(0), todayIdx + 1)
            stats.phase == com.example.domain.ChallengePhase.POST_CHALLENGE -> allDays.takeLast(7)
            else -> allDays.take(7)
        }
        val shortLabels = ChallengeCalendar.weekdayShortLabels()
        slice.map { day ->
            val savedAmount = if (isPlan2) uiState.plan2RecordsByKey[day.dateKey]?.selectedNumber
            else uiState.plan1RecordsByKey[day.dateKey]?.amount
            WeeklyBarPoint(
                label = shortLabels[day.dayOfWeek.coerceIn(0, 6)],
                saved = savedAmount != null,
                amount = savedAmount ?: 0
            )
        }
    }
    val weeklySavedCount = weeklyPoints.count { it.saved }
    val weeklySavedTotal = weeklyPoints.sumOf { it.amount }

    var chartProgressTarget by remember { mutableFloatStateOf(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(Unit) { chartProgressTarget = 1f }
    val chartProgress by animateFloatAsState(
        targetValue = chartProgressTarget,
        animationSpec = if (reducedMotion) tween(0) else tween(680, easing = FastOutSlowInEasing),
        label = "insights_chart_reveal"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvory),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = DeepForest
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "${uiState.activePlan.numberLabel} · ANALYTICS",
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkTeal
                        )
                        Text(
                            text = "Savings Insights",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepForest
                        )
                    }
                }
            }

            // Swiss-Editorial Key Metrics Ledger (hairline-divided, zero boxy card clutter)
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(thickness = 1.dp, color = SoftBorder)
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        InsightLedgerCell(
                            label = "TOTAL SAVED",
                            value = ChallengeCalendar.formatInr(stats.totalSaved),
                            subtext = "${ChallengeCalendar.formatPercent(stats.progressPercent)} of goal",
                            accentDot = FreshLime,
                            modifier = Modifier.weight(1f).padding(end = 14.dp, top = 14.dp, bottom = 14.dp)
                        )
                        VerticalDivider(thickness = 1.dp, color = SoftBorder, modifier = Modifier.height(64.dp))
                        InsightLedgerCell(
                            label = "REMAINING",
                            value = ChallengeCalendar.formatInr(stats.remainingTarget),
                            subtext = if (isPlan2) "${stats.remainingChallengeDays} numbers left" else "${stats.remainingChallengeDays} days left",
                            accentDot = DarkTeal,
                            modifier = Modifier.weight(1f).padding(start = 16.dp, top = 14.dp, bottom = 14.dp)
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = SoftBorder)
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        InsightLedgerCell(
                            label = "COMPLETION RATE",
                            value = ChallengeCalendar.formatPercent(stats.completionRatePercent),
                            subtext = if (stats.eligibleDaysSoFar == 0) "Starts Jan 1, 2027"
                            else "${stats.completedDays}/${stats.eligibleDaysSoFar} eligible",
                            accentDot = FreshTeal,
                            modifier = Modifier.weight(1f).padding(end = 14.dp, top = 14.dp, bottom = 14.dp)
                        )
                        VerticalDivider(thickness = 1.dp, color = SoftBorder, modifier = Modifier.height(64.dp))
                        InsightLedgerCell(
                            label = "BEST MONTH",
                            value = stats.bestMonth?.shortName ?: "—",
                            subtext = stats.bestMonth?.let { ChallengeCalendar.formatInr(it.savedAmount) } ?: "No entries yet",
                            accentDot = MutedLavender,
                            modifier = Modifier.weight(1f).padding(start = 16.dp, top = 14.dp, bottom = 14.dp)
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = SoftBorder)
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        InsightLedgerCell(
                            label = "CURRENT STREAK",
                            value = "${stats.currentStreak} days",
                            subtext = "Longest: ${stats.longestStreak} days",
                            accentDot = SoftCoral,
                            modifier = Modifier.weight(1f).padding(end = 14.dp, top = 14.dp, bottom = 14.dp)
                        )
                        VerticalDivider(thickness = 1.dp, color = SoftBorder, modifier = Modifier.height(64.dp))
                        if (isPlan2) {
                            InsightLedgerCell(
                                label = "AVERAGE PICK",
                                value = if (stats.averagePick > 0) ChallengeCalendar.formatInr(stats.averagePick) else "—",
                                subtext = if (stats.lowestPick != null && stats.highestPick != null) {
                                    "₹${stats.lowestPick}–₹${stats.highestPick}"
                                } else "No picks yet",
                                accentDot = DarkTeal,
                                modifier = Modifier.weight(1f).padding(start = 16.dp, top = 14.dp, bottom = 14.dp)
                            )
                        } else {
                            InsightLedgerCell(
                                label = "MISSED SO FAR",
                                value = ChallengeCalendar.formatInr(stats.missedOpportunityAmount),
                                subtext = "${stats.missedDays} missed day${if (stats.missedDays == 1) "" else "s"}",
                                accentDot = SoftCoral,
                                modifier = Modifier.weight(1f).padding(start = 16.dp, top = 14.dp, bottom = 14.dp)
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = SoftBorder)
                }
            }

            if (!hasSavings) {
                item {
                    EditorialCard(
                        containerColor = CreamSecondary,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Insights,
                                contentDescription = null,
                                tint = DarkTeal,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Analytics plot only real saved entries. Once you confirm your first saving in 2027, your weekly, monthly, and yearly charts will populate automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGrey
                            )
                        }
                    }
                }
            }

            // Weekly Progress Card (7-day real record summary)
            item {
                EditorialCard(contentPadding = PaddingValues(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("WEEKLY PROGRESS", style = MaterialTheme.typography.labelSmall, color = MutedGrey)
                            Text("7-Day Activity", style = MaterialTheme.typography.titleLarge, color = DeepForest)
                        }
                        PillBadge(
                            text = "$weeklySavedCount/7 SAVED",
                            backgroundColor = if (weeklySavedCount > 0) CreamSecondary else FutureSurface,
                            contentColor = DeepForest
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${ChallengeCalendar.formatInr(weeklySavedTotal)} saved in this 7-day window",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = MutedGrey
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val maxWeekly = (weeklyPoints.maxOfOrNull { it.amount } ?: 365).coerceAtLeast(1)
                        weeklyPoints.forEach { point ->
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val heightFrac = if (point.saved) (point.amount.toFloat() / maxWeekly.toFloat()).coerceIn(0.18f, 1f) else 0.10f
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.68f)
                                            .height((64f * heightFrac * chartProgress).dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (point.saved) DarkTeal else FutureSurface)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = point.label.take(1),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (point.saved) DeepForest else MutedGrey
                                )
                            }
                        }
                    }
                }
            }

            // Month-by-Month Savings Progress Bar Chart
            item {
                val currentMonthIn2027 = if (uiState.today.year == ChallengeCalendar.CHALLENGE_YEAR) {
                    uiState.today.month
                } else {
                    null
                }
                val defaultMonth = currentMonthIn2027 ?: stats.bestMonth?.month ?: 1
                MonthlyProgressBarChartCard(
                    summaries = snapshot.monthlySummaries,
                    isPlan2 = isPlan2,
                    maxTarget = snapshot.monthTargetMax,
                    defaultMonth = defaultMonth,
                    currentMonthIn2027 = currentMonthIn2027,
                    reveal = chartProgress,
                    reducedMotion = reducedMotion
                )
            }

            // Yearly Overview / Cumulative Savings Chart
            item {
                EditorialCard(contentPadding = PaddingValues(18.dp)) {
                    Text(
                        text = "YEARLY OVERVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGrey
                    )
                    Text(
                        text = "Cumulative Path to ₹66,795",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepForest
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ChartLegend("Actual Cumulative", DarkTeal)
                        ChartLegend(if (isPlan2) "Even Pace Guide" else "Planned Schedule", MutedLavender)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    CumulativeGrowthChart(points = snapshot.cumulativePoints)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Jan (₹0)", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MutedGrey)
                        Text("Jun", style = MaterialTheme.typography.labelSmall, color = MutedGrey)
                        Text("Dec (₹66,795)", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MutedGrey)
                    }
                }
            }

            // Completion Statistics Distribution
            item {
                EditorialCard(contentPadding = PaddingValues(18.dp)) {
                    Text(
                        text = "COMPLETION STATISTICS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGrey
                    )
                    Text(
                        text = "365-Day Breakdown",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepForest
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val completed = stats.completedDays
                    val missed = stats.missedDays
                    val upcoming = (ChallengeCalendar.TOTAL_DAYS - completed - missed).coerceAtLeast(0)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(CircleShape)
                            .background(FutureSurface)
                    ) {
                        if (completed > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(completed.toFloat())
                                    .height(14.dp)
                                    .background(FreshLime)
                            )
                        }
                        if (missed > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(missed.toFloat())
                                    .height(14.dp)
                                    .background(SoftCoral)
                            )
                        }
                        if (upcoming > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(upcoming.toFloat())
                                    .height(14.dp)
                                    .background(FutureSurface)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OverviewCount("Saved", "$completed", FreshLime)
                        OverviewCount("Missed", "$missed", SoftCoral)
                        OverviewCount("Upcoming", "$upcoming", FutureSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightLedgerCell(
    label: String,
    value: String,
    subtext: String,
    accentDot: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accentDot)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedGrey,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = DeepForest
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = subtext,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MutedGrey
        )
    }
}

@Composable
private fun ChartLegend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedGrey)
    }
}

@Composable
private fun CumulativeGrowthChart(points: List<CumulativePoint>) {
    val maxVal = ChallengeCalendar.TOTAL_TARGET.toFloat()
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
    ) {
        if (points.isEmpty()) return@Canvas
        val padTop = 8.dp.toPx()
        val padBottom = 6.dp.toPx()
        val chartH = size.height - padTop - padBottom

        listOf(0f, 0.5f, 1f).forEach { fraction ->
            val y = padTop + chartH * (1f - fraction)
            drawLine(
                color = SoftBorder,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val targetPath = Path()
        val actualPath = Path()
        val count = points.size
        val stepX = size.width / count.toFloat()

        targetPath.moveTo(0f, padTop + chartH)
        actualPath.moveTo(0f, padTop + chartH)

        points.forEachIndexed { idx, p ->
            val x = (idx + 1) * stepX
            val ty = padTop + chartH * (1f - (p.targetCumulative / maxVal))
            val ay = padTop + chartH * (1f - (p.actualCumulative / maxVal))
            targetPath.lineTo(x, ty)
            actualPath.lineTo(x, ay)
        }

        drawPath(
            path = targetPath,
            color = MutedLavender,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
            )
        )

        drawPath(
            path = actualPath,
            color = DarkTeal,
            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun OverviewCount(
    label: String,
    count: String,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodySmall,
            color = MutedGrey
        )
        Text(
            text = count,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = DeepForest
        )
    }
}
