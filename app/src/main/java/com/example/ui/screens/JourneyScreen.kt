package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AchievementProgress
import com.example.domain.ChallengeCalendar
import com.example.domain.ChallengeDay
import com.example.domain.CumulativePoint
import com.example.domain.DayStatus
import com.example.domain.MonthSummary
import com.example.domain.SavingPlan
import com.example.ui.MainUiState
import com.example.ui.components.AnimatedInrText
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.EditorialCard
import com.example.ui.components.FlatProgressBar
import com.example.ui.components.LiquidGlassHeroCard
import com.example.ui.components.PillBadge
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.Charcoal
import com.example.ui.theme.CharcoalBg
import com.example.ui.theme.CreamSecondary
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshLimeTint
import com.example.ui.theme.FreshTeal
import com.example.ui.theme.FutureSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassEmeraldRim
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceTranslucent
import com.example.ui.theme.InkSoftGrey
import com.example.ui.theme.InkWhite
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoftTint
import com.example.ui.theme.MissedSurface
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftAqua
import com.example.ui.theme.SoftAquaTint
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.WarmIvory
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun JourneyScreen(
    uiState: MainUiState,
    onOpenInsights: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenShare: () -> Unit,
    onOpenDayDetail: (ChallengeDay) -> Unit,
    onJumpToCalendarMonth: (Int) -> Unit,
    onPickForPastDay: (ChallengeDay) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val stats = uiState.snapshot.stats
    val isPlan2 = uiState.activePlan == SavingPlan.PICK_ANY_NUMBER
    val reducedMotion = uiState.preferences.reducedMotion
    var selectedMonthForSheet by remember { mutableStateOf<MonthSummary?>(null) }
    var inspectedPlan2Number by remember { mutableStateOf<Int?>(null) }
    var showAllHistory by remember { mutableStateOf(false) }

    val activityEntries = remember(uiState.plan1RecordsByKey, uiState.plan2RecordsByKey, isPlan2) {
        if (isPlan2) {
            uiState.plan2RecordsByKey.values
                .sortedByDescending { it.challengeDay }
                .map { rec ->
                    val d = ChallengeCalendar.daysByKey[rec.dateKey]
                    ActivityHistoryEntry(
                        dateKey = rec.dateKey,
                        dateLabel = d?.date?.toShortLabel() ?: rec.dateKey,
                        dayNumber = rec.challengeDay,
                        amount = rec.selectedNumber,
                        planLabel = SavingPlan.PICK_ANY_NUMBER.shortTitle,
                        note = rec.note
                    )
                }
        } else {
            uiState.plan1RecordsByKey.values
                .sortedByDescending { it.dayOfYear }
                .map { rec ->
                    val d = ChallengeCalendar.daysByKey[rec.dateKey]
                    ActivityHistoryEntry(
                        dateKey = rec.dateKey,
                        dateLabel = d?.date?.toShortLabel() ?: rec.dateKey,
                        dayNumber = rec.dayOfYear,
                        amount = rec.amount,
                        planLabel = SavingPlan.REVERSE_DAILY.shortTitle,
                        note = rec.note
                    )
                }
        }
    }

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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // Minimal Editorial Title
            item {
                Column {
                    Text(
                        text = "${uiState.activePlan.numberLabel} · PROGRESS JOURNAL",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                        color = DarkTeal
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "My Savings Journey",
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepForest
                    )
                }
            }

            // Liquid Glass Journal Hero Card with Animated Progress Ring
            item {
                LiquidGlassHeroCard(accentRim = true, cornerRadius = 26) {
                    Column(modifier = Modifier.padding(22.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            AnimatedProgressRing(
                                progress = stats.progressFraction,
                                reducedMotion = reducedMotion,
                                size = 114.dp,
                                strokeWidth = 10.dp,
                                trackColor = GlassSurfaceElevated,
                                progressColor = LimeAccent,
                                secondaryRingColor = GlassBorder
                            ) {
                                Text(
                                    text = ChallengeCalendar.formatPercent(stats.progressPercent),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = DisplaySans,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = InkWhite
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "CUMULATIVE TOTAL",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                                    color = EmeraldAccent
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                AnimatedInrText(
                                    amount = stats.totalSaved,
                                    reducedMotion = reducedMotion,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontSize = 34.sp,
                                        lineHeight = 38.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = InkWhite
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "of ${ChallengeCalendar.formatInr(stats.totalTarget)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    color = InkSoftGrey
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        HorizontalDivider(thickness = 1.dp, color = GlassBorder)
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            JourneyMiniStat(if (isPlan2) "Saved #" else "Saved", "${stats.completedDays}")
                            JourneyMiniStat("Left", "${stats.remainingChallengeDays}")
                            JourneyMiniStat("Streak", "${stats.currentStreak}d")
                            JourneyMiniStat("Best", "${stats.longestStreak}d")
                        }
                    }
                }
            }

            // Sleek Inline Action Strip (replaces stacked buttons)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JournalActionButton(
                        icon = Icons.Outlined.BarChart,
                        label = "Insights",
                        onClick = onOpenInsights,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("journey_insights_button")
                    )
                    JournalActionButton(
                        icon = Icons.Outlined.EmojiEvents,
                        label = "Badges",
                        onClick = onOpenAchievements,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("journey_achievements_button")
                    )
                    JournalActionButton(
                        icon = Icons.Outlined.Share,
                        label = "Share",
                        onClick = onOpenShare,
                        accent = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("journey_share_button")
                    )
                }
            }



            // Framed Artifact White Card: 365-Day / 365-Number Completion Map
            item {
                EditorialCard(
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isPlan2) "365-NUMBER ARCHIVE" else "365-DAY ARCHIVE",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                color = MutedGrey
                            )
                            Text(
                                text = if (isPlan2) "Numbers 1 to 365" else "Every Day of 2027",
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepForest
                            )
                        }
                        Text(
                            text = "${stats.completedDays}/365",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = DarkTeal
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    if (isPlan2) {
                        Full365NumberMap(
                            uiState = uiState,
                            selectedNumber = inspectedPlan2Number,
                            onSelectNumber = { num -> inspectedPlan2Number = num }
                        )
                        inspectedPlan2Number?.let { num ->
                            val rec = uiState.plan2RecordsByNumber[num]
                            val recDate = rec?.let { ChallengeCalendar.daysByKey[it.dateKey]?.date?.toShortLabel() }
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (rec != null) SoftAquaTint else WarmIvory,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (rec != null) {
                                        "₹$num · Saved on Day ${rec.challengeDay} (${recDate ?: rec.dateKey})"
                                    } else {
                                        "₹$num · Available to select on the Numbers board"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (rec != null) DeepForest else MutedGrey,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    } else {
                        Full365JourneyMap(
                            uiState = uiState,
                            onDayTap = onOpenDayDetail
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    if (isPlan2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally)
                        ) {
                            MapLegendDot(color = FreshTeal, label = "Saved")
                            MapLegendDot(color = FutureSurface, border = true, label = "Available")
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MapLegendDot(color = DarkTeal, label = "Saved")
                            MapLegendDot(color = MissedSurface, label = "Missed")
                            MapLegendDot(color = FutureSurface, border = true, label = "Upcoming")
                            MapLegendDot(color = FreshLimeTint, todayOutline = true, label = "Today")
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isPlan2) "Tap any square to inspect that number." else "Tap any square to inspect that day.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText
                    )
                }
            }

            // Swiss-Editorial Index Table for the 12 Months (replaces 12 repetitive rounded cards!)
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(
                        eyebrow = "Monthly Ledger",
                        title = "Twelve Chapters of 2027"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, SoftBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            uiState.snapshot.monthlySummaries.forEachIndexed { idx, summary ->
                                MonthlyLedgerRow(
                                    summary = summary,
                                    reducedMotion = reducedMotion,
                                    onClick = { selectedMonthForSheet = summary }
                                )
                                if (idx < uiState.snapshot.monthlySummaries.lastIndex) {
                                    HorizontalDivider(
                                        thickness = 1.dp,
                                        color = SoftBorder,
                                        modifier = Modifier.padding(start = 18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Savings Activity History (newest-first transaction timeline + empty state)
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(
                        eyebrow = "Activity Ledger",
                        title = "Savings History",
                        actionLabel = if (activityEntries.size > 8) {
                            if (showAllHistory) "Show less" else "View all (${activityEntries.size})"
                        } else null,
                        onAction = if (activityEntries.size > 8) {
                            { showAllHistory = !showAllHistory }
                        } else null
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (activityEntries.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CreamSecondary.copy(alpha = 0.65f))
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = MutedGrey,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No transactions yet",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = DeepForest
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Confirmed savings appear here newest first with date, day number, and status.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGrey,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    } else {
                        val visible = if (showAllHistory) activityEntries else activityEntries.take(8)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(thickness = 1.dp, color = SoftBorder)
                            visible.forEach { entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${entry.dateLabel} · Day ${entry.dayNumber}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = DeepForest
                                        )
                                        Text(
                                            text = buildString {
                                                append(entry.planLabel)
                                                if (entry.note.isNotBlank()) append(" · ${entry.note}")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedGrey,
                                            maxLines = 1
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = ChallengeCalendar.formatInr(entry.amount),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = DarkTeal
                                        )
                                        Text(
                                            text = "SAVED",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                letterSpacing = 0.6.sp
                                            ),
                                            color = DeepForest
                                        )
                                    }
                                }
                                HorizontalDivider(thickness = 1.dp, color = SoftBorder)
                            }
                        }
                    }
                }
            }

            // Open-Air Milestone Timeline (no card box wrapper!)
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(
                        eyebrow = "Milestones",
                        title = "Progress Timeline",
                        actionLabel = "All Badges",
                        onAction = onOpenAchievements
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Column {
                        uiState.snapshot.achievements.forEachIndexed { idx, item ->
                            MilestoneTimelineRow(
                                progress = item,
                                isLast = idx == uiState.snapshot.achievements.lastIndex
                            )
                        }
                    }
                }
            }
        }
    }

    selectedMonthForSheet?.let { monthSummary ->
        MonthHistoryBottomSheet(
            summary = monthSummary,
            uiState = uiState,
            isPlan2 = isPlan2,
            onDismiss = { selectedMonthForSheet = null },
            onSelectDay = { day ->
                selectedMonthForSheet = null
                if (isPlan2) {
                    if (ChallengeCalendar.isEligibleToComplete(day, uiState.today)) {
                        onPickForPastDay(day)
                    }
                } else {
                    onOpenDayDetail(day)
                }
            },
            onOpenInCalendar = {
                val m = monthSummary.month
                selectedMonthForSheet = null
                onJumpToCalendarMonth(m)
            }
        )
    }
}

@Composable
private fun JourneyMiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = InkWhite
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkSoftGrey
        )
    }
}

@Composable
private fun JournalActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (accent) LimeAccent else GlassSurfaceTranslucent,
        border = if (accent) BorderStroke(1.dp, LimeAccent) else BorderStroke(1.dp, GlassBorder),
        modifier = modifier.heightIn(min = 50.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (accent) ObsidianBg else EmeraldAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.sp
                ),
                color = if (accent) ObsidianBg else InkWhite,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MonthlyLedgerRow(
    summary: MonthSummary,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("journey_month_card_${summary.month}")
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.width(86.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = summary.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepForest
                )
            }
            Text(
                text = "${summary.completedDays}/${summary.totalDays} days",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MutedText
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp)
        ) {
            FlatProgressBar(
                progress = summary.progressFraction,
                reducedMotion = reducedMotion,
                height = 5.dp,
                trackColor = CreamSecondary,
                fillColor = if (summary.isBestMonth && summary.savedAmount > 0) FreshLime else DarkTeal
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${ChallengeCalendar.formatInr(summary.savedAmount)} / ${ChallengeCalendar.formatInr(summary.targetAmount)}",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MutedGrey
            )
        }

        Text(
            text = ChallengeCalendar.formatPercent(summary.progressPercent),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
                fontFeatureSettings = "tnum"
            ),
            color = if (summary.savedAmount > 0) DarkTeal else MutedText
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = "View ${summary.name}",
            tint = MutedText,
            modifier = Modifier.size(16.dp)
        )
    }
}



private data class ActivityHistoryEntry(
    val dateKey: String,
    val dateLabel: String,
    val dayNumber: Int,
    val amount: Int,
    val planLabel: String,
    val note: String
)

@Composable
private fun Full365JourneyMap(
    uiState: MainUiState,
    onDayTap: (ChallengeDay) -> Unit
) {
    val cols = 25
    val days = ChallengeCalendar.allDays2027
    val rows = (days.size + cols - 1) / cols
    val records = uiState.recordsByKey
    val today = uiState.today

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .pointerInput(days) {
                detectTapGestures { offset ->
                    val gap = 3.dp.toPx()
                    val cellW = (size.width - gap * (cols - 1)) / cols
                    val cellH = (size.height - gap * (rows - 1)) / rows
                    val side = minOf(cellW, cellH)
                    val totalW = side * cols + gap * (cols - 1)
                    val startX = (size.width - totalW) / 2f
                    val col = ((offset.x - startX) / (side + gap)).toInt()
                    val row = (offset.y / (side + gap)).toInt()
                    if (col in 0 until cols && row in 0 until rows) {
                        val idx = row * cols + col
                        if (idx in days.indices) onDayTap(days[idx])
                    }
                }
            }
    ) {
        val gap = 3.dp.toPx()
        val cellW = (size.width - gap * (cols - 1)) / cols
        val cellH = (size.height - gap * (rows - 1)) / rows
        val side = minOf(cellW, cellH)
        val totalW = side * cols + gap * (cols - 1)
        val startX = (size.width - totalW) / 2f

        for (i in days.indices) {
            val day = days[i]
            val r = i / cols
            val c = i % cols
            val x = startX + c * (side + gap)
            val y = r * (side + gap)
            val isSaved = records.containsKey(day.dateKey)
            val status = ChallengeCalendar.dayStatus(day, today, isSaved)
            val color = when (status) {
                DayStatus.COMPLETED -> DarkTeal
                DayStatus.PENDING -> FreshLimeTint
                DayStatus.MISSED -> MissedSurface
                DayStatus.FUTURE -> FutureSurface
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(side, side),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            if (day.date == today) {
                drawRoundRect(
                    color = LimeAccent,
                    topLeft = Offset(x, y),
                    size = Size(side, side),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun Full365NumberMap(
    uiState: MainUiState,
    selectedNumber: Int?,
    onSelectNumber: (Int) -> Unit
) {
    val cols = 25
    val rows = (365 + cols - 1) / cols
    val savedByNumber = uiState.plan2RecordsByNumber

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val gap = 3.dp.toPx()
                    val cellW = (size.width - gap * (cols - 1)) / cols
                    val cellH = (size.height - gap * (rows - 1)) / rows
                    val side = minOf(cellW, cellH)
                    val totalW = side * cols + gap * (cols - 1)
                    val startX = (size.width - totalW) / 2f
                    val col = ((offset.x - startX) / (side + gap)).toInt()
                    val row = (offset.y / (side + gap)).toInt()
                    if (col in 0 until cols && row in 0 until rows) {
                        val num = row * cols + col + 1
                        if (num in 1..365) onSelectNumber(num)
                    }
                }
            }
    ) {
        val gap = 3.dp.toPx()
        val cellW = (size.width - gap * (cols - 1)) / cols
        val cellH = (size.height - gap * (rows - 1)) / rows
        val side = minOf(cellW, cellH)
        val totalW = side * cols + gap * (cols - 1)
        val startX = (size.width - totalW) / 2f

        for (num in 1..365) {
            val i = num - 1
            val r = i / cols
            val c = i % cols
            val x = startX + c * (side + gap)
            val y = r * (side + gap)
            val isSaved = savedByNumber.containsKey(num)
            drawRoundRect(
                color = if (isSaved) FreshTeal else FutureSurface,
                topLeft = Offset(x, y),
                size = Size(side, side),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            if (selectedNumber == num) {
                drawRoundRect(
                    color = LimeAccent,
                    topLeft = Offset(x, y),
                    size = Size(side, side),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                    style = Stroke(width = 1.8.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun MapLegendDot(
    color: Color,
    label: String,
    border: Boolean = false,
    todayOutline: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
                .then(
                    when {
                        todayOutline -> Modifier.border(1.5.dp, LimeAccent, RoundedCornerShape(2.dp))
                        border -> Modifier.border(0.75.dp, GlassBorder, RoundedCornerShape(2.dp))
                        else -> Modifier
                    }
                )
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedGrey)
    }
}

@Composable
private fun MilestoneTimelineRow(
    progress: AchievementProgress,
    isLast: Boolean
) {
    val unlocked = progress.isUnlocked
    val locale = LocalLocale.current.platformLocale
    val dateStr = progress.unlockedAtMillis?.let {
        SimpleDateFormat("MMM d, yyyy", locale).format(Date(it))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) EmeraldDeep else CreamSecondary)
                    .border(1.dp, if (unlocked) GlassEmeraldRim else SoftBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) Icons.Outlined.Check else Icons.Outlined.Lock,
                    contentDescription = if (unlocked) "Unlocked" else "Locked",
                    tint = if (unlocked) LimeAccent else MutedGrey,
                    modifier = Modifier.size(12.dp)
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(34.dp)
                        .background(if (unlocked) DarkTeal else SoftBorder)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = progress.definition.milestoneTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) DeepForest else Charcoal
                )
                if (unlocked && dateStr != null) {
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = DarkTeal
                    )
                } else {
                    Text(
                        text = "${progress.currentDays}/${progress.definition.requiredDays}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MutedText
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = progress.definition.description,
                style = MaterialTheme.typography.bodySmall,
                color = MutedGrey
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthHistoryBottomSheet(
    summary: MonthSummary,
    uiState: MainUiState,
    isPlan2: Boolean,
    onDismiss: () -> Unit,
    onSelectDay: (ChallengeDay) -> Unit,
    onOpenInCalendar: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val days = ChallengeCalendar.daysByMonth[summary.month].orEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalBg,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MONTHLY HISTORY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGrey
                    )
                    Text(
                        text = "${summary.name} 2027",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepForest
                    )
                }
                PillBadge(
                    text = "${summary.completedDays}/${summary.totalDays}",
                    backgroundColor = SoftAquaTint,
                    contentColor = DarkTeal
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isPlan2) {
                    "${ChallengeCalendar.formatInr(summary.savedAmount)} saved across ${summary.completedDays} flexible pick${if (summary.completedDays == 1) "" else "s"}"
                } else {
                    "${ChallengeCalendar.formatInr(summary.savedAmount)} saved of ${ChallengeCalendar.formatInr(summary.targetAmount)} target"
                },
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = MutedGrey
            )
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryActionButton(
                text = if (isPlan2) "Open 365-Number Board" else "Open in Full Calendar",
                onClick = onOpenInCalendar,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(days, key = { it.dateKey }) { day ->
                    val p1Record = uiState.plan1RecordsByKey[day.dateKey]
                    val p2Record = uiState.plan2RecordsByKey[day.dateKey]
                    val isDone = if (isPlan2) p2Record != null else p1Record != null
                    val status = ChallengeCalendar.dayStatus(day, uiState.today, isDone)
                    val displayNote = if (isPlan2) p2Record?.note else p1Record?.note
                    val displayAmount = if (isPlan2) {
                        p2Record?.let { ChallengeCalendar.formatInr(it.selectedNumber) } ?: "—"
                    } else {
                        ChallengeCalendar.formatInr(day.amount)
                    }
                    Surface(
                        onClick = { onSelectDay(day) },
                        shape = RoundedCornerShape(12.dp),
                        color = GlassSurfaceTranslucent,
                        border = BorderStroke(1.dp, if (status == DayStatus.COMPLETED) GlassEmeraldRim else GlassBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = day.date.toShortLabel(),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = DeepForest
                                )
                                Text(
                                    text = if (!displayNote.isNullOrBlank()) displayNote else "Day ${day.dayOfYear}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedGrey
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = displayAmount,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (status == DayStatus.COMPLETED) DarkTeal else DeepForest
                                )
                                val tag = when (status) {
                                    DayStatus.COMPLETED -> "Saved"
                                    DayStatus.PENDING -> "Today"
                                    DayStatus.MISSED -> "Missed"
                                    DayStatus.FUTURE -> "Future"
                                }
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (status == DayStatus.COMPLETED) DarkTeal else MutedGrey
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
