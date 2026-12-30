package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SavingsRecordEntity
import com.example.domain.ChallengeCalendar
import com.example.domain.ChallengeDay
import com.example.domain.DayStatus
import com.example.domain.SavingMethod
import com.example.domain.SimpleDate
import com.example.ui.theme.Charcoal
import com.example.ui.theme.CharcoalBg
import com.example.ui.theme.CreamSecondary
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.FreshLimeTint
import com.example.ui.theme.FutureSurface
import com.example.ui.theme.FutureText
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.MissedSurface
import com.example.ui.theme.MissedText
import com.example.ui.theme.MotionTokens
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftAquaTint
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SubtleDestructive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailBottomSheet(
    day: ChallengeDay,
    today: SimpleDate,
    existingRecord: SavingsRecordEntity?,
    defaultMethod: SavingMethod,
    reducedMotion: Boolean,
    onDismiss: () -> Unit,
    onMarkSaved: (ChallengeDay, SavingMethod, String) -> Unit,
    onUpdateEntry: (String, SavingMethod, String) -> Unit,
    onUndo: (ChallengeDay) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val status = ChallengeCalendar.dayStatus(day, today, existingRecord != null)
    var selectedMethod by remember(day.dateKey, existingRecord) {
        mutableStateOf(
            if (existingRecord != null) SavingMethod.fromId(existingRecord.savingMethod)
            else defaultMethod
        )
    }
    var note by remember(day.dateKey, existingRecord) {
        mutableStateOf(existingRecord?.note.orEmpty())
    }
    var actionCommitted by remember(day.dateKey) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalBg,
        scrimColor = ObsidianBg.copy(alpha = MotionTokens.MODAL_SCRIM_ALPHA),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            val (badgeLabel, badgeBg, badgeFg) = when (status) {
                DayStatus.COMPLETED -> Triple("SAVED", FreshLimeTint, LimeAccent)
                DayStatus.PENDING -> Triple("TODAY", SoftAquaTint, DarkTeal)
                DayStatus.MISSED -> Triple("MISSED", MissedSurface, MissedText)
                DayStatus.FUTURE -> Triple("UPCOMING", FutureSurface, FutureText)
            }
            Save365ModalHeader(
                eyebrow = "DAY ${day.dayOfYear} OF 365",
                eyebrowColor = MutedGrey,
                badge = {
                    PillBadge(
                        text = badgeLabel,
                        backgroundColor = badgeBg,
                        contentColor = badgeFg,
                        borderColor = when (status) {
                            DayStatus.PENDING -> DarkTeal
                            DayStatus.COMPLETED -> LimeAccent.copy(alpha = 0.45f)
                            else -> null
                        }
                    )
                },
                onClose = onDismiss,
                closeTestTag = "day_sheet_close_button"
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = day.date.toWeekdayAndDateLabel(),
                style = MaterialTheme.typography.headlineMedium,
                color = DeepForest
            )

            Spacer(modifier = Modifier.height(16.dp))

            EditorialCard(
                containerColor = if (status == DayStatus.COMPLETED) FreshLimeTint else PureWhite,
                borderColor = if (status == DayStatus.COMPLETED) LimeAccent.copy(alpha = 0.45f) else SoftBorder,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (status == DayStatus.COMPLETED) "CONFIRMED SAVING" else "DAILY TARGET",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (status == DayStatus.COMPLETED) DeepForest else MutedGrey
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = ChallengeCalendar.formatInr(day.amount),
                            style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                            color = DeepForest
                        )
                    }
                    if (status == DayStatus.COMPLETED) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Saved",
                            tint = DarkTeal,
                            modifier = Modifier.size(32.dp)
                        )
                    } else if (status == DayStatus.FUTURE) {
                        Icon(
                            imageVector = Icons.Outlined.LockClock,
                            contentDescription = "Upcoming",
                            tint = MutedGrey,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (status == DayStatus.FUTURE) {
                val daysAway = ChallengeCalendar.daysBetween(today, day.date)
                Text(
                    text = "This date is $daysAway day${if (daysAway == 1) "" else "s"} ahead. Future dates stay locked so your progress remains honest — return on or after ${day.date.toShortLabel()}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedGrey,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CreamSecondary)
                        .padding(14.dp)
                )
                Spacer(modifier = Modifier.height(18.dp))
                SecondaryActionButton(
                    text = "Close",
                    onClick = onDismiss,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = "SAVING METHOD",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedGrey
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SavingMethod.entries) { method ->
                        val selected = method == selectedMethod
                        val chipBg by animateColorAsState(
                            targetValue = if (selected) SoftAquaTint else PureWhite,
                            animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.FAST_MS, easing = MotionTokens.StandardEasing),
                            label = "day_method_bg"
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = if (selected) DarkTeal else SoftBorder,
                            animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.FAST_MS, easing = MotionTokens.StandardEasing),
                            label = "day_method_border"
                        )
                        Surface(
                            onClick = { selectedMethod = method },
                            shape = RoundedCornerShape(12.dp),
                            color = chipBg,
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, chipBorder),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = savingMethodIcon(method),
                                    contentDescription = null,
                                    tint = if (selected) DarkTeal else MutedGrey,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = method.shortTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (selected) DeepForest else Charcoal
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = selectedMethod.dailyInstruction,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGrey
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 200) note = it },
                    label = { Text("Optional note") },
                    placeholder = { Text("e.g., Morning UPI transfer", color = MutedGrey) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        focusedBorderColor = DarkTeal,
                        unfocusedBorderColor = SoftBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (status == DayStatus.COMPLETED) {
                    PrimaryActionButton(
                        text = "Save Changes",
                        onClick = {
                            if (!actionCommitted) {
                                actionCommitted = true
                                onUpdateEntry(day.dateKey, selectedMethod, note)
                                onDismiss()
                            }
                        },
                        enabled = !actionCommitted,
                        reducedMotion = reducedMotion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_save_changes_button")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SecondaryActionButton(
                        text = "Undo Saved Entry",
                        onClick = {
                            if (!actionCommitted) {
                                actionCommitted = true
                                onUndo(day)
                                onDismiss()
                            }
                        },
                        enabled = !actionCommitted,
                        reducedMotion = reducedMotion,
                        leadingIcon = Icons.AutoMirrored.Outlined.Undo,
                        contentColor = SubtleDestructive,
                        borderColor = SubtleDestructive.copy(alpha = 0.35f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_undo_button")
                    )
                } else {
                    PrimaryActionButton(
                        text = "Confirm Saving · ${ChallengeCalendar.formatInr(day.amount)}",
                        onClick = {
                            if (!actionCommitted) {
                                actionCommitted = true
                                onMarkSaved(day, selectedMethod, note)
                                onDismiss()
                            }
                        },
                        enabled = !actionCommitted,
                        reducedMotion = reducedMotion,
                        highlightPulse = status == DayStatus.PENDING,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_mark_saved_button")
                    )
                }
            }
        }
    }
}
