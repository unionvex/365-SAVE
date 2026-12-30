package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Plan2RecordEntity
import com.example.domain.ChallengeCalendar
import com.example.domain.ChallengeDay
import com.example.domain.ChallengePhase
import com.example.domain.SavingPlan
import com.example.ui.MainUiState
import com.example.ui.components.AnimatedInrText
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.EditorialCard
import com.example.ui.components.FlatProgressBar
import com.example.ui.components.LiquidGlassHeroCard
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.Save365Wordmark
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.StatusSavedBadge
import com.example.ui.components.savingMethodIcon
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassEmeraldRim
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSoftGrey
import com.example.ui.theme.InkWhite
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoftTint
import com.example.ui.theme.MotionTokens
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SoftCoral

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
    onNavigateSettings: () -> Unit,
    onDismissGuide: () -> Unit,
    listState: LazyListState = rememberLazyListState()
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
    val greeting = if (prefs.displayName.isNotBlank()) "Hello, ${prefs.displayName.trim()}" else uiState.today.toWeekdayAndDateLabel()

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Minimal, spacious brand header with one clear Settings button
            item(key = "home_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Save365Wordmark(
                        subtitle = "${plan.numberLabel} · ${plan.shortTitle}",
                        symbolSize = 40.dp
                    )
                    Surface(
                        onClick = onNavigateSettings,
                        shape = CircleShape,
                        color = GlassSurfaceElevated,
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = InkWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Dismissible first-time guide banner
            item(key = "home_guide") {
                AnimatedVisibility(
                    visible = !prefs.guideDismissed,
                    enter = fadeIn(tween(220)) + expandVertically(),
                    exit = fadeOut(tween(180)) + shrinkVertically()
                ) {
                    EditorialCard(
                        containerColor = EmeraldSoftTint,
                        borderColor = GlassEmeraldRim,
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("home_guide_banner")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(LimeSoftTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    tint = LimeAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Start with one tap",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = InkWhite
                                )
                                Text(
                                    text = if (isPlan2) "Tap Choose Number below to pick today's saving."
                                    else "Use the main action card below to track today's saving.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSoftGrey
                                )
                            }
                            Surface(
                                onClick = onDismissGuide,
                                shape = RoundedCornerShape(12.dp),
                                color = GlassSurfaceElevated,
                                border = BorderStroke(1.dp, GlassBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_dismiss_guide_button")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = "Got it",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.sp
                                        ),
                                        color = LimeAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Glass Hero Summary Card with Animated Circular Progress Ring
            item(key = "home_hero") {
                LiquidGlassHeroCard(cornerRadius = 28) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = InkSoftGrey,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (stats.currentStreak > 0) {
                                PillBadge(
                                    text = "${stats.currentStreak}d streak",
                                    backgroundColor = Color(0x28F28B7E),
                                    contentColor = SoftCoral,
                                    leadingIcon = Icons.Outlined.LocalFireDepartment
                                )
                            } else {
                                Text(
                                    text = "2027 GOAL",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                    color = EmeraldAccent
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            AnimatedProgressRing(
                                progress = stats.progressFraction,
                                reducedMotion = reducedMotion,
                                size = 128.dp,
                                strokeWidth = 11.dp,
                                trackColor = GlassSurfaceElevated,
                                progressColor = LimeAccent,
                                secondaryRingColor = GlassBorder
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = ChallengeCalendar.formatPercent(stats.progressPercent),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = DisplaySans,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = InkWhite
                                    )
                                    Text(
                                        text = "saved",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSoftGrey
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "TOTAL SAVED",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                                    color = InkSoftGrey
                                )
                                AnimatedInrText(
                                    amount = stats.totalSaved,
                                    reducedMotion = reducedMotion,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontSize = 34.sp,
                                        lineHeight = 38.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-1.0).sp
                                    ),
                                    color = InkWhite
                                )
                                Text(
                                    text = "of ${ChallengeCalendar.formatInr(stats.totalTarget)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    color = InkSoftGrey
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${stats.completedDays} / 365 days · ${ChallengeCalendar.formatInr(stats.remainingTarget)} left",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        letterSpacing = 0.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = EmeraldAccent,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            // Single Impossible-to-Miss Today Focal Card
            item(key = "home_today_action") {
                if (isPlan2) {
                    Plan2TodayGlassCard(
                        uiState = uiState,
                        onOpenPicker = { onNavigatePrimaryTab(previewMonthNumber) },
                        onUndoPlan2Pick = onUndoPlan2Pick
                    )
                } else {
                    Plan1TodayGlassCard(
                        uiState = uiState,
                        onMarkTodaySaved = onMarkTodaySaved,
                        onUndoDay = onUndoDay,
                        onOpenDayDetail = onOpenDayDetail,
                        onNavigateCalendar = onNavigatePrimaryTab
                    )
                }
            }

            // Focused This Month Progress Card
            item(key = "home_month_card") {
                EditorialCard(
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(20.dp),
                    reducedMotion = reducedMotion,
                    onClick = { onNavigatePrimaryTab(previewMonth.month) },
                    modifier = Modifier.testTag("home_monthly_preview_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (stats.phase == ChallengePhase.PRE_CHALLENGE) "FIRST CHAPTER" else "THIS MONTH",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                                color = InkSoftGrey
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${previewMonth.name} 2027",
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkWhite
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isPlan2) "${previewMonth.completedDays} picks"
                                else ChallengeCalendar.formatPercent(previewMonth.progressPercent),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = EmeraldAccent
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = "Open month",
                                tint = InkSoftGrey,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    FlatProgressBar(
                        progress = previewMonth.progressFraction,
                        reducedMotion = reducedMotion,
                        height = 8.dp,
                        trackColor = GlassSurfaceElevated,
                        fillColor = EmeraldAccent
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${ChallengeCalendar.formatInr(previewMonth.savedAmount)} saved",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = InkWhite
                        )
                        Text(
                            text = "${if (isPlan2) "Pace" else "Goal"} ${ChallengeCalendar.formatInr(previewMonth.targetAmount)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = InkSoftGrey
                        )
                    }
                }
            }

            // Single clean secondary link to explore Journey, Insights, Badges, Share & 365 Map
            item(key = "home_view_progress") {
                SecondaryActionButton(
                    text = "View Progress",
                    onClick = onNavigateJourney,
                    reducedMotion = reducedMotion,
                    leadingIcon = Icons.Outlined.Explore,
                    borderColor = GlassBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_journey_preview_card")
                )
            }
        }
    }
}

@Composable
private fun Plan2TodayGlassCard(
    uiState: MainUiState,
    onOpenPicker: () -> Unit,
    onUndoPlan2Pick: (Plan2RecordEntity) -> Unit
) {
    val stats = uiState.snapshot.stats
    val method = uiState.preferences.savingMethod
    val reducedMotion = uiState.preferences.reducedMotion

    when (stats.phase) {
        ChallengePhase.PRE_CHALLENGE -> {
            LiquidGlassHeroCard(accentRim = true, cornerRadius = 26) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PillBadge(
                            text = "STARTS JAN 1 · ${stats.daysUntilStart}D",
                            backgroundColor = LimeSoftTint,
                            contentColor = LimeAccent,
                            borderColor = LimeAccent.copy(alpha = 0.35f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = savingMethodIcon(method),
                                contentDescription = null,
                                tint = InkSoftGrey,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = method.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoftGrey
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Today's Challenge",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Pick ₹1 — ₹365",
                        style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"),
                        color = InkWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Preview the interactive number board now — nothing is recorded until January 1, 2027.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoftGrey
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    PrimaryActionButton(
                        text = "Start Saving",
                        onClick = onOpenPicker,
                        leadingIcon = Icons.Outlined.GridView,
                        reducedMotion = reducedMotion,
                        containerColor = LimeAccent,
                        contentColor = ObsidianBg,
                        highlightPulse = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_pick_today_number_button")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Opens board in preview mode",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        ChallengePhase.ACTIVE -> {
            val todayDay = stats.todayDay ?: return
            val todayRecord = uiState.plan2RecordsByKey[todayDay.dateKey]
            val isSaved = todayRecord != null

            LiquidGlassHeroCard(accentRim = !isSaved, cornerRadius = 26) {
                AnimatedContent(
                    targetState = isSaved,
                    transitionSpec = { MotionTokens.statusTransition(reducedMotion) },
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
                                color = if (saved) LimeAccent else EmeraldAccent
                            )
                            if (saved) StatusSavedBadge()
                            else PillBadge(
                                text = "${stats.remainingChallengeDays} LEFT",
                                backgroundColor = EmeraldSoftTint,
                                contentColor = EmeraldAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        if (saved && todayRecord != null) {
                            Text(
                                text = ChallengeCalendar.formatInr(todayRecord.selectedNumber),
                                style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                                color = InkWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "You completed today's saving.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSoftGrey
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
                                text = "Choose Today's Number",
                                style = MaterialTheme.typography.headlineLarge,
                                color = InkWhite
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Pick any unused amount from ₹1 to ₹365 that fits your day.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSoftGrey
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            PrimaryActionButton(
                                text = "Choose Number",
                                onClick = onOpenPicker,
                                leadingIcon = Icons.Outlined.GridView,
                                reducedMotion = reducedMotion,
                                containerColor = LimeAccent,
                                contentColor = ObsidianBg,
                                highlightPulse = true,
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
            LiquidGlassHeroCard(accentRim = !stats.isChallengeCompleted, cornerRadius = 26) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = if (stats.isChallengeCompleted) "2027 COMPLETED" else "2027 RECAP",
                        style = MaterialTheme.typography.labelMedium,
                        color = LimeAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (stats.isChallengeCompleted) "All 365 numbers saved!" else "${stats.remainingChallengeDays} numbers left",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkWhite
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    PrimaryActionButton(
                        text = "Choose Number",
                        onClick = onOpenPicker,
                        leadingIcon = Icons.Outlined.GridView,
                        reducedMotion = reducedMotion,
                        containerColor = LimeAccent,
                        contentColor = ObsidianBg,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun Plan1TodayGlassCard(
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
            LiquidGlassHeroCard(accentRim = true, cornerRadius = 26) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PillBadge(
                            text = "STARTS JAN 1 · ${stats.daysUntilStart}D",
                            backgroundColor = LimeSoftTint,
                            contentColor = LimeAccent,
                            borderColor = LimeAccent.copy(alpha = 0.35f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = savingMethodIcon(method),
                                contentDescription = null,
                                tint = InkSoftGrey,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = method.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoftGrey
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "DAY 1 · JANUARY 1, 2027",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ChallengeCalendar.formatInr(dayOne.amount),
                        style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                        color = InkWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Drops by ₹1 each day down to ₹1 on Dec 31. Daily saving unlocks on January 1.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoftGrey
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    PrimaryActionButton(
                        text = "View Schedule",
                        onClick = { onNavigateCalendar(1) },
                        leadingIcon = Icons.Outlined.CalendarToday,
                        reducedMotion = reducedMotion,
                        containerColor = LimeAccent,
                        contentColor = ObsidianBg,
                        highlightPulse = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_open_schedule_button")
                    )
                }
            }
        }

        ChallengePhase.ACTIVE -> {
            val todayDay = stats.todayDay ?: return
            val isSaved = uiState.plan1RecordsByKey.containsKey(todayDay.dateKey)

            LiquidGlassHeroCard(
                accentRim = !isSaved,
                reducedMotion = reducedMotion,
                onClick = { onOpenDayDetail(todayDay) },
                cornerRadius = 26
            ) {
                AnimatedContent(
                    targetState = isSaved,
                    transitionSpec = { MotionTokens.statusTransition(reducedMotion) },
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
                                color = if (saved) LimeAccent else EmeraldAccent
                            )
                            if (saved) StatusSavedBadge()
                            else Text(
                                text = method.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoftGrey
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = ChallengeCalendar.formatInr(todayDay.amount),
                            style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                            color = InkWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (saved) "Saved for ${todayDay.date.toFullLabel()}."
                            else method.dailyInstruction,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSoftGrey
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        if (saved) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SecondaryActionButton(
                                    text = "View Details",
                                    onClick = { onOpenDayDetail(todayDay) },
                                    leadingIcon = Icons.Outlined.Check,
                                    modifier = Modifier.weight(1f)
                                )
                                SecondaryActionButton(
                                    text = "Undo",
                                    onClick = { onUndoDay(todayDay) },
                                    leadingIcon = Icons.AutoMirrored.Outlined.Undo
                                )
                            }
                        } else {
                            PrimaryActionButton(
                                text = "Confirm Saving",
                                onClick = { onMarkTodaySaved(todayDay) },
                                leadingIcon = Icons.Outlined.Check,
                                reducedMotion = reducedMotion,
                                containerColor = LimeAccent,
                                contentColor = ObsidianBg,
                                highlightPulse = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_confirm_today_button")
                            )
                        }
                    }
                }
            }
        }

        ChallengePhase.POST_CHALLENGE -> {
            LiquidGlassHeroCard(accentRim = !stats.isChallengeCompleted, cornerRadius = 26) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = if (stats.isChallengeCompleted) "2027 COMPLETED" else "2027 RECAP",
                        style = MaterialTheme.typography.labelMedium,
                        color = LimeAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (stats.isChallengeCompleted) "All 365 days saved!" else "${stats.remainingChallengeDays} days remaining",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkWhite
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    PrimaryActionButton(
                        text = "View Progress",
                        onClick = { onNavigateCalendar(12) },
                        leadingIcon = Icons.Outlined.CalendarToday,
                        reducedMotion = reducedMotion,
                        containerColor = LimeAccent,
                        contentColor = ObsidianBg,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
