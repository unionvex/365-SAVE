package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AchievementId
import com.example.domain.AchievementProgress
import com.example.ui.MainUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.FlatProgressBar
import com.example.ui.components.PillBadge
import com.example.ui.components.SegmentedScaleProgressBar
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CreamSecondary
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshLimeTint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassEmeraldRim
import com.example.ui.theme.GlassSurfaceTranslucent
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.MotionTokens
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftAquaTint
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.WarmIvory
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun AchievementsScreen(
    uiState: MainUiState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val achievements = uiState.snapshot.achievements
    val unlockedCount = achievements.count { it.isUnlocked }
    val reducedMotion = uiState.preferences.reducedMotion

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${uiState.activePlan.numberLabel} · COLLECTION",
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkTeal
                        )
                        Text(
                            text = "Achievements",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepForest
                        )
                    }
                    PillBadge(
                        text = "$unlockedCount / ${achievements.size}",
                        backgroundColor = SoftAquaTint,
                        contentColor = DarkTeal
                    )
                }
            }

            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Small savings earn lasting milestones.",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForest
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Badges unlock automatically only when you confirm real savings days. Zero shortcuts — pure consistency.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGrey
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SegmentedScaleProgressBar(
                        progress = unlockedCount.toFloat() / achievements.size.toFloat(),
                        reducedMotion = reducedMotion,
                        height = 7.dp,
                        trackColor = CreamSecondary,
                        fillColor = FreshLime,
                        tickColor = WarmIvory
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(thickness = 1.dp, color = SoftBorder)
                }
            }

            items(achievements, key = { it.definition.id }) { item ->
                AchievementBadgeCard(item = item, reducedMotion = reducedMotion)
            }
        }
    }
}

@Composable
private fun AchievementBadgeCard(
    item: AchievementProgress,
    reducedMotion: Boolean
) {
    val unlocked = item.isUnlocked
    val icon = achievementIcon(item.definition)
    val locale = LocalLocale.current.platformLocale
    val dateStr = item.unlockedAtMillis?.let {
        SimpleDateFormat("MMM d, yyyy", locale).format(Date(it))
    }

    EditorialCard(
        containerColor = GlassSurfaceTranslucent,
        borderColor = if (unlocked) GlassEmeraldRim else GlassBorder,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) FreshLimeTint else CreamSecondary)
                    .border(1.5.dp, if (unlocked) LimeAccent else SoftBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) icon else Icons.Outlined.Lock,
                    contentDescription = if (unlocked) "Unlocked badge" else "Locked badge",
                    tint = if (unlocked) LimeAccent else MutedGrey,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.definition.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (unlocked) DeepForest else MutedGrey
                    )
                    AnimatedContent(
                        targetState = unlocked,
                        transitionSpec = { MotionTokens.statusTransition(reducedMotion) },
                        label = "achievement_status_${item.definition.id}"
                    ) { isDone ->
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = "Unlocked",
                                tint = DarkTeal,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "${item.currentDays}/${item.definition.requiredDays}d",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MutedGrey
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.definition.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGrey
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (unlocked && dateStr != null) {
                    Text(
                        text = "Unlocked on $dateStr",
                        style = MaterialTheme.typography.labelSmall,
                        color = DarkTeal
                    )
                } else {
                    FlatProgressBar(
                        progress = item.fraction,
                        reducedMotion = reducedMotion,
                        height = 5.dp,
                        fillColor = DarkTeal
                    )
                }
            }
        }
    }
}

private fun achievementIcon(id: AchievementId): ImageVector = when (id) {
    AchievementId.FIRST_STEP -> Icons.Outlined.Flag
    AchievementId.WEEK_ONE -> Icons.Outlined.StarOutline
    AchievementId.MONTHLY_DISCIPLINE -> Icons.Outlined.CalendarMonth
    AchievementId.FIFTY_DAYS -> Icons.Outlined.Verified
    AchievementId.HUNDRED_DAYS -> Icons.Outlined.MilitaryTech
    AchievementId.HALFWAY_HERO -> Icons.Outlined.EmojiEvents
    AchievementId.TWO_FIFTY_DAYS -> Icons.Outlined.WorkspacePremium
    AchievementId.FINISHER_365 -> Icons.Outlined.EmojiEvents
}
