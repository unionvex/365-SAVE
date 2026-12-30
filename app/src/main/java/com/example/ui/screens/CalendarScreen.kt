package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ChallengeCalendar
import com.example.domain.ChallengeDay
import com.example.domain.DayStatus
import com.example.ui.MainUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.FlatProgressBar
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshLimeTint
import com.example.ui.theme.FutureSurface
import com.example.ui.theme.FutureText
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassEmeraldRim
import com.example.ui.theme.GlassSurfaceTranslucent
import com.example.ui.theme.InkSoftGrey
import com.example.ui.theme.InkWhite
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoftTint
import com.example.ui.theme.MissedSurface
import com.example.ui.theme.MissedText
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.WarmIvory

@Composable
fun CalendarScreen(
    uiState: MainUiState,
    selectedMonth: Int,
    onSelectMonth: (Int) -> Unit,
    onDayClick: (ChallengeDay) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val monthListState = rememberLazyListState()
    val reducedMotion = uiState.preferences.reducedMotion

    LaunchedEffect(selectedMonth) {
        val targetIndex = (selectedMonth - 2).coerceIn(0, 11)
        if (reducedMotion) {
            monthListState.scrollToItem(targetIndex)
        } else {
            monthListState.animateScrollToItem(targetIndex)
        }
    }

    val summary = uiState.snapshot.monthlySummaries[selectedMonth - 1]
    val days = ChallengeCalendar.daysByMonth[selectedMonth].orEmpty()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "PLAN 01 · FIXED DAILY CALENDAR",
                        style = MaterialTheme.typography.labelMedium,
                        color = DarkTeal
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "2027 Schedule",
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepForest
                    )
                }
            }

            // Month chip selector
            item {
                LazyRow(
                    state = monthListState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items((1..12).toList()) { month ->
                        val active = month == selectedMonth
                        Surface(
                            onClick = { onSelectMonth(month) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) LimeAccent else GlassSurfaceTranslucent,
                            border = BorderStroke(1.dp, if (active) LimeAccent else GlassBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("month_chip_$month")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = ChallengeCalendar.monthShortName(month),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) ObsidianBg else InkWhite
                                )
                            }
                        }
                    }
                }
            }

            // Active month card with improved narrow-screen spacing so ₹365 never clips
            item {
                EditorialCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { if (selectedMonth > 1) onSelectMonth(selectedMonth - 1) },
                            enabled = selectedMonth > 1,
                            modifier = Modifier.testTag("calendar_prev_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                contentDescription = "Previous month",
                                tint = if (selectedMonth > 1) DeepForest else SoftBorder
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${summary.name} 2027",
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepForest
                            )
                            Text(
                                text = "${ChallengeCalendar.formatInr(summary.savedAmount)} of ${ChallengeCalendar.formatInr(summary.targetAmount)} · ${summary.completedDays}/${summary.totalDays}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MutedGrey
                            )
                        }
                        IconButton(
                            onClick = { if (selectedMonth < 12) onSelectMonth(selectedMonth + 1) },
                            enabled = selectedMonth < 12,
                            modifier = Modifier.testTag("calendar_next_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = "Next month",
                                tint = if (selectedMonth < 12) DeepForest else SoftBorder
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    FlatProgressBar(
                        progress = summary.progressFraction,
                        reducedMotion = reducedMotion,
                        fillColor = DarkTeal,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Weekday headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ChallengeCalendar.weekdayShortLabels().forEach { label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MutedGrey,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    // Animated Calendar Grid
                    AnimatedContent(
                        targetState = selectedMonth,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else if (targetState > initialState) {
                                (slideInHorizontally(tween(220)) { it / 8 } + fadeIn(tween(180))) togetherWith
                                    (slideOutHorizontally(tween(180)) { -it / 8 } + fadeOut(tween(140)))
                            } else {
                                (slideInHorizontally(tween(220)) { -it / 8 } + fadeIn(tween(180))) togetherWith
                                    (slideOutHorizontally(tween(180)) { it / 8 } + fadeOut(tween(140)))
                            }
                        },
                        label = "calendar_month_grid"
                    ) { monthNumber ->
                        val monthDays = ChallengeCalendar.daysByMonth[monthNumber].orEmpty()
                        val leadingBlanks = monthDays.firstOrNull()?.dayOfWeek ?: 0
                        val totalCells = leadingBlanks + monthDays.size
                        val rowCount = (totalCells + 6) / 7

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            for (row in 0 until rowCount) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (col in 0 until 7) {
                                        val cellIdx = row * 7 + col
                                        val dayIdx = cellIdx - leadingBlanks
                                        if (dayIdx !in monthDays.indices) {
                                            Spacer(modifier = Modifier.weight(1f).height(52.dp))
                                        } else {
                                            val day = monthDays[dayIdx]
                                            val isSaved = uiState.recordsByKey.containsKey(day.dateKey)
                                            val status = ChallengeCalendar.dayStatus(day, uiState.today, isSaved)
                                            CalendarDayCell(
                                                day = day,
                                                status = status,
                                                isToday = day.date == uiState.today,
                                                onClick = { onDayClick(day) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Open-air legend directly on Warm Ivory canvas
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(color = EmeraldDeep, borderColor = GlassEmeraldRim, label = "Saved")
                    LegendItem(color = LimeSoftTint, borderColor = LimeAccent, label = "Today")
                    LegendItem(color = MissedSurface, label = "Missed")
                    LegendItem(color = FutureSurface, borderColor = GlassBorder, label = "Future")
                }
            }

            item {
                val firstDay = days.firstOrNull()
                val lastDay = days.lastOrNull()
                if (firstDay != null && lastDay != null) {
                    Text(
                        text = "${summary.name} amounts run from ${ChallengeCalendar.formatInr(firstDay.amount)} (${firstDay.date.toShortLabel()}) to ${ChallengeCalendar.formatInr(lastDay.amount)} (${lastDay.date.toShortLabel()}). Tap any date to inspect or confirm.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGrey,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: ChallengeDay,
    status: DayStatus,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        status == DayStatus.COMPLETED -> EmeraldDeep
        isToday -> LimeSoftTint
        status == DayStatus.MISSED -> MissedSurface
        else -> FutureSurface
    }
    val dateTextColor = when {
        status == DayStatus.COMPLETED -> InkWhite
        isToday -> InkWhite
        status == DayStatus.MISSED -> MissedText
        else -> FutureText
    }
    val amountTextColor = when {
        status == DayStatus.COMPLETED -> LimeAccent
        isToday -> LimeAccent
        status == DayStatus.MISSED -> MissedText
        else -> InkSoftGrey.copy(alpha = 0.72f)
    }
    val border = when {
        isToday -> BorderStroke(1.6.dp, LimeAccent)
        status == DayStatus.COMPLETED -> BorderStroke(1.dp, GlassEmeraldRim)
        status == DayStatus.FUTURE -> BorderStroke(0.6.dp, GlassBorder)
        else -> null
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = border,
        modifier = modifier
            .heightIn(min = 56.dp)
            .testTag("calendar_day_${day.dateKey}")
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 1.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${day.dayOfMonth}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = if (isToday || status == DayStatus.COMPLETED) FontWeight.Bold else FontWeight.Medium,
                    fontFeatureSettings = "tnum"
                ),
                color = dateTextColor,
                maxLines = 1
            )
            Text(
                text = "₹${day.amount}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = amountTextColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    borderColor: Color? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
                .then(
                    if (borderColor != null) Modifier.border(1.dp, borderColor, RoundedCornerShape(3.dp))
                    else Modifier
                )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MutedGrey
        )
    }
}
