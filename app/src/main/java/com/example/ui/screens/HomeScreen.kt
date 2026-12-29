package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Plan2RecordEntity
import com.example.domain.ChallengeCalendar
import com.example.domain.ChallengeDay
import com.example.domain.ChallengePhase
import com.example.domain.DayStatus
import com.example.domain.SavingPlan
import com.example.ui.MainUiState
import com.example.ui.components.AnimatedInrText
import com.example.ui.components.EditorialCard
import com.example.ui.components.FlatProgressBar
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.Save365Wordmark
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedScaleProgressBar
import com.example.ui.components.StatusSavedBadge
import com.example.ui.components.savingMethodIcon
import com.example.ui.theme.Charcoal
import com.example.ui.theme.CreamSecondary
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshLimeTint
import com.example.ui.theme.FreshTeal
import com.example.ui.theme.FutureSurface
import com.example.ui.theme.MissedSurface
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftAqua
import com.example.ui.theme.SoftAquaTint
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.WarmIvory

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onMarkTodaySaved: (ChallengeDay) -> Unit,
    onUndoDay: (ChallengeDay) -> Unit,
    onUndoPlan2Pick: (Plan2RecordEntity) -> Unit,
    onOpenDayDetail: (ChallengeDay) -> Unit,
    onNavigatePrimaryTab: (Int) -> Unit,
    onNavigateJourney: () -> Unit,
    onNavigateInsights: () -> Unit,
    onNavigateAchievements: () -> Unit,
    onNavigateShare: () -> Unit,
    onNavigateSettings: () -> Unit
) {
    val stats = uiState.snapshot.stats
    val prefs = uiState.preferences
    val plan = uiState.activePlan
    val isPlan2 = plan == SavingPlan.PICK_ANY_NUMBER
    val reducedMotion = prefs.reducedMotion

    val previewMonthNumber = when (stats.phase) {
        ChallengePhase.PRE_CHALLENGE -> 1
        ChallengePhase.ACTIVE -> uiState.today.month
        ChallengePhase.POST_CHALLENGE -> 12
    }
    val previewMonth = uiState.snapshot.monthlySummaries[previewMonthNumber - 1]
    val unlockedCount = uiState.snapshot.achievements.count { it.isUnlocked }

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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Minimal Editorial Brand Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Save365Wordmark(
                        subtitle = "${plan.numberLabel} · ${plan.shortTitle}",
                        symbolSize = 36.dp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(contentAlignment = Alignment.Center) {
                            IconButton(
                                onClick = onNavigateSettings,
                                modifier = Modifier.testTag("home_reminders_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsNone,
                                    contentDescription = "Reminders & preferences",
                                    tint = if (prefs.remindersEnabled) DeepForest else MutedGrey,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            if (prefs.remindersEnabled) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 12.dp, end = 12.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(SoftCoral)
                                )
                            }
                        }
                        IconButton(
                            onClick = onNavigateSettings,
                            modifier = Modifier.testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = DeepForest,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            // Open-Air Swiss-Editorial Savings Ledger (no boxy card wrapper, no giant circle!)
            item {
                val greeting = if (prefs.displayName.isNotBlank()) "Hello, ${prefs.displayName}" else "Your 2027 Ledger"
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.today.toWeekdayAndDateLabel().uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                            color = MutedGrey
                        )
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = Charcoal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "TOTAL SAVED",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedGrey
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                AnimatedInrText(
                                    amount = stats.totalSaved,
                                    reducedMotion = reducedMotion,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 46.sp,
                                        lineHeight = 48.sp,
                                        letterSpacing = (-1.8).sp
                                    ),
                                    color = DeepForest
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "/ ${ChallengeCalendar.formatInr(stats.totalTarget)}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.Normal
                                    ),
                                    color = MutedGrey,
                                    modifier = Modifier.padding(bottom = 7.dp)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 6.dp)) {
                            Text(
                                text = ChallengeCalendar.formatPercent(stats.progressPercent),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (stats.totalSaved > 0) DarkTeal else DeepForest
                            )
                            Text(
                                text = "completed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    SegmentedScaleProgressBar(
                        progress = stats.progressFraction,
                        reducedMotion = reducedMotion,
                        height = 9.dp,
                        trackColor = CreamSecondary,
                        fillColor = FreshLime,
                        tickColor = WarmIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("₹0", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MutedText)
                        Text("₹33,398", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MutedText)
                        Text("₹66,795", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MutedText)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(thickness = 1.dp, color = SoftBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    // 4-column hairline-divided typographic stat row (Saved, Streak, Best, Left)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialStatColumn(
                            label = if (isPlan2) "SAVED #" else "SAVED",
                            value = "${stats.completedDays}",
                            subtext = "of 365",
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            thickness = 1.dp,
                            color = SoftBorder,
                            modifier = Modifier.height(34.dp)
                        )
                        EditorialStatColumn(
                            label = "STREAK",
                            value = "${stats.currentStreak}d",
                            subtext = "current",
                            leadingIcon = if (stats.currentStreak > 0) Icons.Outlined.LocalFireDepartment else null,
                            leadingTint = SoftCoral,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp)
                        )
                        VerticalDivider(
                            thickness = 1.dp,
                            color = SoftBorder,
                            modifier = Modifier.height(34.dp)
                        )
                        EditorialStatColumn(
                            label = "BEST",
                            value = "${stats.longestStreak}d",
                            subtext = "streak",
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp)
                        )
                        VerticalDivider(
                            thickness = 1.dp,
                            color = SoftBorder,
                            modifier = Modifier.height(34.dp)
                        )
                        EditorialStatColumn(
                            label = "LEFT",
                            value = "${stats.remainingChallengeDays}",
                            subtext = ChallengeCalendar.formatInr(stats.remainingTarget),
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp)
                        )
                    }
                }
            }

            // Single Bold Focal Pass — Today's Challenge (Apple Wallet elegance)
            item {
                if (isPlan2) {
                    Plan2TodayPass(
                        uiState = uiState,
                        onOpenPicker = { onNavigatePrimaryTab(previewMonthNumber) },
                        onUndoPlan2Pick = onUndoPlan2Pick
                    )
                } else {
                    Plan1TodayPass(
                        uiState = uiState,
                        onMarkTodaySaved = onMarkTodaySaved,
                        onUndoDay = onUndoDay,
                        onOpenDayDetail = onOpenDayDetail,
                        onNavigateCalendar = onNavigatePrimaryTab
                    )
                }
            }

            // Restrained Quick Actions Strip (compact hairline pills, single calm color language)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MinimalActionPill(
                        icon = Icons.Outlined.BarChart,
                        label = "Insights",
                        onClick = onNavigateInsights,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_insights_button")
                    )
                    MinimalActionPill(
                        icon = Icons.Outlined.EmojiEvents,
                        label = "Badges $unlockedCount/8",
                        onClick = onNavigateAchievements,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_achievements_button")
                    )
                    MinimalActionPill(
                        icon = Icons.Outlined.Share,
                        label = "Share",
                        onClick = onNavigateShare,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_share_button")
                    )
                }
            }

            // Clean Editorial Section — Active/Upcoming Month Chapter
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(thickness = 1.dp, color = SoftBorder)
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .testTag("home_monthly_preview_card")
                            .clickable { onNavigatePrimaryTab(previewMonth.month) }
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (stats.phase == ChallengePhase.PRE_CHALLENGE) "OPENING CHAPTER" else "THIS MONTH",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                    color = MutedGrey
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${previewMonth.name} 2027",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = DeepForest
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isPlan2) "${previewMonth.completedDays} picks"
                                    else ChallengeCalendar.formatPercent(previewMonth.progressPercent),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = DarkTeal
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = "Open month",
                                    tint = MutedGrey,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        FlatProgressBar(
                            progress = previewMonth.progressFraction,
                            reducedMotion = reducedMotion,
                            height = 6.dp,
                            trackColor = CreamSecondary,
                            fillColor = DarkTeal
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${ChallengeCalendar.formatInr(previewMonth.savedAmount)} saved",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = Charcoal
                            )
                            Text(
                                text = "${if (isPlan2) "Even pace" else "Target"} ${ChallengeCalendar.formatInr(previewMonth.targetAmount)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MutedGrey
                            )
                        }
                    }
                }
            }

            // Signature 365-Matrix Preview (soft white artifact card for visual rhythm contrast)
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(
                        eyebrow = "Visual Archive",
                        title = if (isPlan2) "365-Number Matrix" else "365-Day Matrix",
                        actionLabel = "Journey",
                        onAction = onNavigateJourney
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    EditorialCard(
                        onClick = onNavigateJourney,
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.testTag("home_journey_preview_card")
                    ) {
                        if (isPlan2) MiniNumberMapPreview(uiState) else MiniJourneyGrid(uiState)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPlan2) {
                                    "${stats.completedDays} saved · ${stats.remainingChallengeDays} available"
                                } else {
                                    "${stats.completedDays} saved · ${stats.missedDays} missed · ${365 - stats.completedDays - stats.missedDays} upcoming"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MutedGrey
                            )
                            Text(
                                text = "View all →",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = DarkTeal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialStatColumn(
    label: String,
    value: String,
    subtext: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingTint: Color = SoftCoral
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
            color = MutedGrey,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = leadingTint,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = DeepForest,
                maxLines = 1
            )
        }
        Text(
            text = subtext,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MinimalActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SoftBorder),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DarkTeal,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.sp
                ),
                color = DeepForest,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun Plan2TodayPass(
    uiState: MainUiState,
    onOpenPicker: () -> Unit,
    onUndoPlan2Pick: (Plan2RecordEntity) -> Unit
) {
    val stats = uiState.snapshot.stats
    val method = uiState.preferences.savingMethod
    val reducedMotion = uiState.preferences.reducedMotion

    when (stats.phase) {
        ChallengePhase.PRE_CHALLENGE -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = DeepForest
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PillBadge(
                            text = "OPENS JAN 1 · ${stats.daysUntilStart}D",
                            backgroundColor = DarkTeal,
                            contentColor = FreshLime
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = savingMethodIcon(method),
                                contentDescription = null,
                                tint = SoftAqua,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = method.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftAqua
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Pick Today's Number",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftAqua
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹1 — ₹365",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = WarmIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "One unused number each day once 2027 begins. Preview the interactive board now without recording any saving.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmIvory.copy(alpha = 0.74f)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    PrimaryActionButton(
                        text = "Preview Number Board",
                        onClick = onOpenPicker,
                        leadingIcon = Icons.Outlined.GridView,
                        reducedMotion = reducedMotion,
                        containerColor = FreshLime,
                        contentColor = DeepForest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_pick_today_number_button")
                    )
                }
            }
        }

        ChallengePhase.ACTIVE -> {
            val todayDay = stats.todayDay ?: return
            val todayRecord = uiState.plan2RecordsByKey[todayDay.dateKey]
            val isSaved = todayRecord != null

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = if (isSaved) FreshLimeTint else DeepForest,
                border = if (isSaved) BorderStroke(1.dp, FreshLime) else null
            ) {
                AnimatedContent(
                    targetState = isSaved,
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                    },
                    label = "plan2_today_state"
                ) { saved ->
                    Column(modifier = Modifier.padding(22.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DAY ${todayDay.dayOfYear} OF 365",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (saved) DeepForest else SoftAqua
                            )
                            if (saved) StatusSavedBadge()
                            else PillBadge(
                                text = "${stats.remainingChallengeDays} AVAILABLE",
                                backgroundColor = DarkTeal,
                                contentColor = FreshLime
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        if (saved && todayRecord != null) {
                            Text(
                                text = ChallengeCalendar.formatInr(todayRecord.selectedNumber),
                                style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                                color = DeepForest
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Number ${todayRecord.selectedNumber} confirmed today.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGrey
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SecondaryActionButton(
                                    text = "View Board",
                                    onClick = onOpenPicker,
                                    leadingIcon = Icons.Outlined.GridView,
                                    modifier = Modifier.weight(1f)
                                )
                                SecondaryActionButton(
                                    text = "Undo",
                                    onClick = { onUndoPlan2Pick(todayRecord) },
                                    leadingIcon = Icons.AutoMirrored.Outlined.Undo
                                )
                            }
                        } else {
                            Text(
                                text = "Pick Today's Number",
                                style = MaterialTheme.typography.headlineLarge,
                                color = WarmIvory
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Choose any unused amount from ₹1 to ₹365 that fits today.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmIvory.copy(alpha = 0.78f)
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            PrimaryActionButton(
                                text = "Choose From 1–365",
                                onClick = onOpenPicker,
                                leadingIcon = Icons.Outlined.GridView,
                                reducedMotion = reducedMotion,
                                containerColor = FreshLime,
                                contentColor = DeepForest,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_pick_today_number_button")
                            )
                        }
                    }
                }
            }
        }

        ChallengePhase.POST_CHALLENGE -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = if (stats.isChallengeCompleted) FreshLimeTint else DeepForest
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = if (stats.isChallengeCompleted) "2027 COMPLETED" else "2027 RECAP",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (stats.isChallengeCompleted) DarkTeal else SoftAqua
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (stats.isChallengeCompleted) "All 365 numbers saved!" else "${stats.remainingChallengeDays} numbers left",
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (stats.isChallengeCompleted) DeepForest else WarmIvory
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    PrimaryActionButton(
                        text = "Open Number Board",
                        onClick = onOpenPicker,
                        leadingIcon = Icons.Outlined.GridView,
                        containerColor = if (stats.isChallengeCompleted) DarkTeal else FreshLime,
                        contentColor = if (stats.isChallengeCompleted) PureWhite else DeepForest,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun Plan1TodayPass(
    uiState: MainUiState,
    onMarkTodaySaved: (ChallengeDay) -> Unit,
    onUndoDay: (ChallengeDay) -> Unit,
    onOpenDayDetail: (ChallengeDay) -> Unit,
    onNavigateCalendar: (Int) -> Unit
) {
    val stats = uiState.snapshot.stats
    val method = uiState.preferences.savingMethod
    val reducedMotion = uiState.preferences.reducedMotion

    when (stats.phase) {
        ChallengePhase.PRE_CHALLENGE -> {
            val dayOne = ChallengeCalendar.allDays2027.first()
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = DeepForest
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PillBadge(
                            text = "OPENS JAN 1 · ${stats.daysUntilStart}D",
                            backgroundColor = DarkTeal,
                            contentColor = FreshLime
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = savingMethodIcon(method),
                                contentDescription = null,
                                tint = SoftAqua,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = method.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftAqua
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Day 1 · January 1, 2027",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftAqua
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ChallengeCalendar.formatInr(dayOne.amount),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = WarmIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Decreases by ₹1 each day down to ₹1 on Dec 31. Future dates stay locked until they arrive.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmIvory.copy(alpha = 0.74f)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryActionButton(
                            text = "Opens Jan 1, 2027",
                            onClick = {},
                            enabled = false,
                            containerColor = DarkTeal,
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryActionButton(
                            text = "Schedule",
                            onClick = { onNavigateCalendar(1) },
                            leadingIcon = Icons.Outlined.CalendarToday,
                            containerColor = PureWhite,
                            contentColor = DeepForest
                        )
                    }
                }
            }
        }

        ChallengePhase.ACTIVE -> {
            val todayDay = stats.todayDay ?: return
            val isSaved = uiState.plan1RecordsByKey.containsKey(todayDay.dateKey)

            Surface(
                onClick = { onOpenDayDetail(todayDay) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = if (isSaved) FreshLimeTint else DeepForest,
                border = if (isSaved) BorderStroke(1.dp, FreshLime) else null
            ) {
                AnimatedContent(
                    targetState = isSaved,
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                    },
                    label = "today_saved_state"
                ) { saved ->
                    Column(modifier = Modifier.padding(22.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DAY ${todayDay.dayOfYear} OF 365",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (saved) DeepForest else SoftAqua
                            )
                            if (saved) StatusSavedBadge()
                            else Text(
                                text = method.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftAqua
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = ChallengeCalendar.formatInr(todayDay.amount),
                            style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                            color = if (saved) DeepForest else WarmIvory
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (saved) "Confirmed for ${todayDay.date.toFullLabel()}."
                            else method.dailyInstruction,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (saved) MutedGrey else WarmIvory.copy(alpha = 0.78f)
                        )
                        Spacer(modifier = Modifier.height(18.dp))

                        if (saved) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(PureWhite)
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = DarkTeal, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Saved Today", style = MaterialTheme.typography.labelLarge, color = DeepForest)
                                }
                                SecondaryActionButton(text = "Undo", onClick = { onUndoDay(todayDay) }, leadingIcon = Icons.AutoMirrored.Outlined.Undo)
                            }
                        } else {
                            PrimaryActionButton(
                                text = "Mark ${ChallengeCalendar.formatInr(todayDay.amount)} as Saved",
                                onClick = { onMarkTodaySaved(todayDay) },
                                reducedMotion = reducedMotion,
                                containerColor = FreshLime,
                                contentColor = DeepForest,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_mark_today_saved_button")
                            )
                        }
                    }
                }
            }
        }

        ChallengePhase.POST_CHALLENGE -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = if (stats.isChallengeCompleted) FreshLimeTint else DeepForest
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = if (stats.isChallengeCompleted) "2027 COMPLETED" else "2027 RECAP",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (stats.isChallengeCompleted) DarkTeal else SoftAqua
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (stats.isChallengeCompleted) "Every single day saved." else "${stats.remainingChallengeDays} entries left",
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (stats.isChallengeCompleted) DeepForest else WarmIvory
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    PrimaryActionButton(
                        text = "Open 2027 Schedule",
                        onClick = { onNavigateCalendar(12) },
                        containerColor = if (stats.isChallengeCompleted) DarkTeal else FreshLime,
                        contentColor = if (stats.isChallengeCompleted) PureWhite else DeepForest,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniJourneyGrid(uiState: MainUiState) {
    val cols = 37
    val rows = 10
    val days = ChallengeCalendar.allDays2027
    val records = uiState.plan1RecordsByKey
    val today = uiState.today

    Canvas(modifier = Modifier.fillMaxWidth().height(60.dp)) {
        val gap = 2.5.dp.toPx()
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
            val status = ChallengeCalendar.dayStatus(day, today, records.containsKey(day.dateKey))
            val color = when (status) {
                DayStatus.COMPLETED -> DarkTeal
                DayStatus.PENDING -> FreshLime
                DayStatus.MISSED -> MissedSurface
                DayStatus.FUTURE -> FutureSurface
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(side, side),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
            )
        }
    }
}

@Composable
private fun MiniNumberMapPreview(uiState: MainUiState) {
    val cols = 37
    val rows = 10
    val savedNumbers = uiState.plan2RecordsByNumber

    Canvas(modifier = Modifier.fillMaxWidth().height(60.dp)) {
        val gap = 2.5.dp.toPx()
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
            val isSaved = savedNumbers.containsKey(num)
            drawRoundRect(
                color = if (isSaved) FreshTeal else FutureSurface,
                topLeft = Offset(x, y),
                size = Size(side, side),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
            )
        }
    }
}
