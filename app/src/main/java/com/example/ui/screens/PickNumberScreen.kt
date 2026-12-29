package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Plan2RecordEntity
import com.example.domain.ChallengeCalendar
import com.example.domain.ChallengeDay
import com.example.domain.ChallengePhase
import com.example.domain.SavingMethod
import com.example.ui.MainUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SegmentedScaleProgressBar
import com.example.ui.components.savingMethodIcon
import com.example.ui.theme.Charcoal
import com.example.ui.theme.CreamSecondary
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshLimeTint
import com.example.ui.theme.FutureSurface
import com.example.ui.theme.FutureText
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftAquaTint
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SubtleDestructive
import com.example.ui.theme.WarmIvory

private enum class NumberFilter(val shortLabel: String) {
    ALL("All"),
    AVAILABLE("Available"),
    SAVED("Saved")
}

private enum class NumberRange(val label: String, val range: IntRange) {
    ALL("1–365", 1..365),
    R1("1–100", 1..100),
    R2("101–200", 101..200),
    R3("201–300", 201..300),
    R4("301–365", 301..365)
}

@Composable
fun PickNumberScreen(
    uiState: MainUiState,
    targetDayOverride: ChallengeDay?,
    onClearTargetDayOverride: () -> Unit,
    onConfirmPick: (ChallengeDay, Int, SavingMethod, String) -> Unit,
    onReplacePick: (String, Int, SavingMethod, String) -> Unit,
    onUpdatePickDetails: (String, SavingMethod, String) -> Unit,
    onUndoPick: (Plan2RecordEntity) -> Unit
) {
    val stats = uiState.snapshot.stats
    val reducedMotion = uiState.preferences.reducedMotion
    val savedByNumber = uiState.plan2RecordsByNumber

    val activeTargetDay: ChallengeDay? = targetDayOverride ?: when (stats.phase) {
        ChallengePhase.ACTIVE -> stats.todayDay
        ChallengePhase.POST_CHALLENGE -> ChallengeCalendar.allDays2027.firstOrNull { !uiState.plan2RecordsByKey.containsKey(it.dateKey) }
        ChallengePhase.PRE_CHALLENGE -> null
    }

    var replacingRecord by remember { mutableStateOf<Plan2RecordEntity?>(null) }
    val dayAlreadyHasPick = activeTargetDay != null &&
        uiState.plan2RecordsByKey.containsKey(activeTargetDay.dateKey) &&
        replacingRecord == null

    var activeFilter by remember { mutableStateOf(NumberFilter.ALL) }
    var activeRange by remember { mutableStateOf(NumberRange.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var pendingNumber by remember { mutableStateOf<Int?>(null) }
    var viewingSavedRecord by remember { mutableStateOf<Plan2RecordEntity?>(null) }
    var undoConfirmRecord by remember { mutableStateOf<Plan2RecordEntity?>(null) }
    var showPreChallengeSheet by remember { mutableStateOf<Int?>(null) }

    val cleanQuery = searchQuery.trim()
    val numbersToShow = remember(activeFilter, activeRange, cleanQuery, savedByNumber.keys) {
        val base = if (cleanQuery.isNotEmpty()) 1..365 else activeRange.range
        base.filter { num ->
            val matchesFilter = when (activeFilter) {
                NumberFilter.ALL -> true
                NumberFilter.AVAILABLE -> !savedByNumber.containsKey(num)
                NumberFilter.SAVED -> savedByNumber.containsKey(num)
            }
            val matchesQuery = cleanQuery.isEmpty() || num.toString().contains(cleanQuery)
            matchesFilter && matchesQuery
        }
    }

    val availableCount = 365 - stats.completedDays

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvory),
        contentAlignment = Alignment.TopCenter
    ) {
        val columnCount = when {
            maxWidth >= 640.dp -> 8
            maxWidth >= 500.dp -> 7
            else -> 5
        }
        val chunkedRows = remember(numbersToShow, columnCount) {
            numbersToShow.chunked(columnCount)
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Open-air editorial header + progress ledger
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "PLAN 02 · INTERACTIVE BOARD",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                        color = DarkTeal
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Pick Your Number",
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepForest
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${stats.completedDays}",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = DisplaySans,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = DeepForest
                            )
                            Text(
                                text = " / 365 saved",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = MutedGrey,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = ChallengeCalendar.formatInr(stats.totalSaved),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = DarkTeal
                            )
                            Text(
                                text = "of ₹66,795",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MutedText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SegmentedScaleProgressBar(
                        progress = stats.completedDays.toFloat() / ChallengeCalendar.TOTAL_DAYS.toFloat(),
                        reducedMotion = reducedMotion,
                        height = 7.dp,
                        trackColor = CreamSecondary,
                        fillColor = FreshLime,
                        tickColor = WarmIvory
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val statusCopy = when {
                        stats.phase == ChallengePhase.PRE_CHALLENGE ->
                            "Preview mode · Opens Jan 1, 2027 (in ${stats.daysUntilStart}d). Each number equals its ₹ amount."
                        replacingRecord != null ->
                            "Select any available number below to swap your Day ${replacingRecord!!.challengeDay} entry."
                        dayAlreadyHasPick -> {
                            val existing = uiState.plan2RecordsByKey[activeTargetDay.dateKey]!!
                            "Day ${existing.challengeDay} complete (₹${existing.selectedNumber} saved). One number per day."
                        }
                        activeTargetDay != null ->
                            "Choose any available number (₹1–₹365) for Day ${activeTargetDay.dayOfYear} (${activeTargetDay.date.toShortLabel()})."
                        else -> "All 365 numbers completed."
                    }
                    Text(
                        text = statusCopy,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGrey
                    )
                }
            }

            // Contextual Replace / Target Day Override Banner
            if (replacingRecord != null) {
                item {
                    val rec = replacingRecord!!
                    EditorialCard(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        containerColor = SoftAquaTint,
                        borderColor = DarkTeal,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("REPLACING DAY ${rec.challengeDay}", style = MaterialTheme.typography.labelSmall, color = DarkTeal)
                                Text(
                                    "Pick an available number to replace ₹${rec.selectedNumber}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = DeepForest
                                )
                            }
                            IconButton(onClick = { replacingRecord = null }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Cancel replace", tint = DeepForest, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            } else if (targetDayOverride != null) {
                item {
                    EditorialCard(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        containerColor = SoftAquaTint,
                        borderColor = DarkTeal,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("DAY ${targetDayOverride.dayOfYear}", style = MaterialTheme.typography.labelSmall, color = DarkTeal)
                                Text(
                                    targetDayOverride.date.toFullLabel(),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = DeepForest
                                )
                            }
                            IconButton(onClick = onClearTargetDayOverride) {
                                Icon(Icons.Outlined.Close, contentDescription = "Cancel", tint = DeepForest, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Search bar (find any number 1–365 instantly)
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { input ->
                        val digitsOnly = input.filter { it.isDigit() }.take(3)
                        searchQuery = digitsOnly
                    },
                    placeholder = {
                        Text(
                            text = "Search amount (1–365)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search number",
                            tint = MutedGrey,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Clear search",
                                    tint = MutedGrey,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = DeepForest,
                        fontFeatureSettings = "tnum"
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        focusedBorderColor = DarkTeal,
                        unfocusedBorderColor = SoftBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("number_search_input")
                )
            }

            // Segmented Filter Bar + Compact Range Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = CreamSecondary
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NumberFilter.entries.forEach { filter ->
                                val selected = filter == activeFilter
                                val count = when (filter) {
                                    NumberFilter.ALL -> 365
                                    NumberFilter.AVAILABLE -> availableCount
                                    NumberFilter.SAVED -> stats.completedDays
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (selected) PureWhite else Color.Transparent)
                                        .then(
                                            if (selected) Modifier.border(1.dp, SoftBorder, RoundedCornerShape(11.dp))
                                            else Modifier
                                        )
                                        .clickable(role = Role.Tab, onClick = { activeFilter = filter }),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${filter.shortLabel} ($count)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            letterSpacing = 0.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = if (selected) DeepForest else MutedGrey,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    if (cleanQuery.isEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(NumberRange.entries) { range ->
                                val selected = range == activeRange
                                Surface(
                                    onClick = { activeRange = range },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) DeepForest else Color.Transparent,
                                    border = BorderStroke(1.dp, if (selected) DeepForest else SoftBorder),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            text = range.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (selected) WarmIvory else MutedGrey
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Clean State Legend
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    NumberLegendDot(PureWhite, SoftBorder, "Available")
                    NumberLegendDot(SoftAquaTint, DarkTeal, "Selected")
                    NumberLegendDot(DeepForest, null, "Saved")
                    NumberLegendDot(FutureSurface, null, "Locked")
                }
            }

            if (numbersToShow.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = when {
                                cleanQuery.isNotEmpty() -> "No matching number for \"$cleanQuery\"."
                                activeFilter == NumberFilter.SAVED -> "No numbers saved in this range yet."
                                else -> "All numbers in this range are completed."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedGrey
                        )
                    }
                }
            } else {
                items(chunkedRows, key = { row -> "row_${columnCount}_${row.first()}" }) { rowNumbers ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowNumbers.forEach { num ->
                            val savedRecord = savedByNumber[num]
                            val isSaved = savedRecord != null
                            val isCurrentSelection = pendingNumber == num
                            val isLockedForToday = !isSaved && (stats.phase == ChallengePhase.PRE_CHALLENGE || dayAlreadyHasPick)

                            ArchitecturalNumberTile(
                                number = num,
                                isSaved = isSaved,
                                isSelected = isCurrentSelection,
                                isLocked = isLockedForToday,
                                reducedMotion = reducedMotion,
                                onClick = {
                                    when {
                                        isSaved -> viewingSavedRecord = savedRecord
                                        stats.phase == ChallengePhase.PRE_CHALLENGE -> showPreChallengeSheet = num
                                        dayAlreadyHasPick -> {
                                            viewingSavedRecord = uiState.plan2RecordsByKey[activeTargetDay.dateKey]
                                        }
                                        else -> pendingNumber = num
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("number_cell_$num")
                            )
                        }
                        repeat(columnCount - rowNumbers.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    pendingNumber?.let { selectedNum ->
        val dayForPick = replacingRecord?.let { ChallengeCalendar.daysByKey[it.dateKey] } ?: activeTargetDay
        if (dayForPick != null) {
            NumberConfirmBottomSheet(
                selectedNumber = selectedNum,
                targetDay = dayForPick,
                defaultMethod = uiState.preferences.savingMethod,
                isReplacing = replacingRecord != null,
                oldNumber = replacingRecord?.selectedNumber,
                reducedMotion = reducedMotion,
                onDismiss = { pendingNumber = null },
                onConfirm = { method, note ->
                    val replaceTarget = replacingRecord
                    if (replaceTarget != null) {
                        onReplacePick(replaceTarget.dateKey, selectedNum, method, note)
                        replacingRecord = null
                    } else {
                        onConfirmPick(dayForPick, selectedNum, method, note)
                        onClearTargetDayOverride()
                    }
                    pendingNumber = null
                }
            )
        }
    }

    viewingSavedRecord?.let { record ->
        SavedNumberDetailSheet(
            record = record,
            reducedMotion = reducedMotion,
            onDismiss = { viewingSavedRecord = null },
            onSaveNote = { method, note ->
                onUpdatePickDetails(record.dateKey, method, note)
                viewingSavedRecord = null
            },
            onRequestChangeNumber = {
                viewingSavedRecord = null
                replacingRecord = record
            },
            onRequestUndo = {
                viewingSavedRecord = null
                undoConfirmRecord = record
            }
        )
    }

    showPreChallengeSheet?.let { previewNum ->
        PreChallengeNumberSheet(
            number = previewNum,
            daysUntilStart = stats.daysUntilStart,
            onDismiss = { showPreChallengeSheet = null }
        )
    }

    undoConfirmRecord?.let { rec ->
        AlertDialog(
            onDismissRequest = { undoConfirmRecord = null },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "Release ₹${rec.selectedNumber}?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepForest
                )
            },
            text = {
                Text(
                    text = "Removes your Day ${rec.challengeDay} saving (₹${rec.selectedNumber}) and returns number ${rec.selectedNumber} to the available board.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedGrey
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    undoConfirmRecord = null
                    onUndoPick(rec)
                }) {
                    Text("Undo Entry", color = SubtleDestructive, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { undoConfirmRecord = null }) {
                    Text("Cancel", color = MutedGrey)
                }
            }
        )
    }
}

@Composable
private fun ArchitecturalNumberTile(
    number: Int,
    isSaved: Boolean,
    isSelected: Boolean,
    isLocked: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected && !reducedMotion) 0.93f else 1f,
        animationSpec = if (reducedMotion) tween(0) else spring(stiffness = Spring.StiffnessMedium),
        label = "number_tile_scale"
    )
    val bgColor = when {
        isSaved -> DeepForest
        isSelected -> SoftAquaTint
        isLocked -> FutureSurface
        else -> PureWhite
    }
    val textColor = when {
        isSaved -> WarmIvory
        isSelected -> DarkTeal
        isLocked -> FutureText
        else -> DeepForest
    }
    val borderModifier = when {
        isSelected -> Modifier.border(2.dp, DarkTeal, RoundedCornerShape(14.dp))
        isSaved || isLocked -> Modifier
        else -> Modifier.border(1.dp, SoftBorder, RoundedCornerShape(14.dp))
    }
    val semanticState = when {
        isSaved -> "Saved"
        isSelected -> "Selected"
        isLocked -> "Locked preview"
        else -> "Available"
    }

    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .then(borderModifier)
            .semantics {
                contentDescription = "Rupees $number, $semanticState"
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = if (isSaved) FreshLime else DarkTeal),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isSaved) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(FreshLime)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "₹",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = textColor.copy(alpha = if (isLocked) 0.5f else 0.55f),
                modifier = Modifier.padding(top = 1.dp)
            )
            Text(
                text = "$number",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = DisplaySans,
                    fontWeight = if (isSaved || isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NumberLegendDot(fill: Color, border: Color?, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(fill)
                .then(
                    if (border != null) Modifier.border(1.dp, border, RoundedCornerShape(3.dp))
                    else Modifier
                )
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedGrey)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NumberConfirmBottomSheet(
    selectedNumber: Int,
    targetDay: ChallengeDay,
    defaultMethod: SavingMethod,
    isReplacing: Boolean,
    oldNumber: Int?,
    reducedMotion: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (SavingMethod, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var method by remember { mutableStateOf(defaultMethod) }
    var note by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WarmIvory,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = if (isReplacing) "REPLACE · DAY ${targetDay.dayOfYear}" else "CONFIRM SELECTION · DAY ${targetDay.dayOfYear}",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                color = DarkTeal
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = ChallengeCalendar.formatInr(selectedNumber),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 42.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = DeepForest
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isReplacing && oldNumber != null) {
                    "Replaces ₹$oldNumber on ${targetDay.date.toShortLabel()} and releases ₹$oldNumber back to the board."
                } else {
                    "Selected for ${targetDay.date.toFullLabel()}. One saving permitted per challenge day."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MutedGrey
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 1.dp, color = SoftBorder)
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Challenge Day", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                Text(
                    "Day ${targetDay.dayOfYear} of 365",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                    color = DeepForest
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Amount", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                Text(
                    ChallengeCalendar.formatInr(selectedNumber),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                    color = DarkTeal
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SavingMethod.entries) { m ->
                    val selected = m == method
                    Surface(
                        onClick = { method = m },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SoftAquaTint else PureWhite,
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) DarkTeal else SoftBorder),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(savingMethodIcon(m), contentDescription = null, tint = if (selected) DarkTeal else MutedGrey, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(m.shortTitle, style = MaterialTheme.typography.titleSmall, color = if (selected) DeepForest else Charcoal)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 200) note = it },
                label = { Text("Optional note") },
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
            PrimaryActionButton(
                text = "Confirm Savings",
                onClick = { onConfirm(method, note) },
                leadingIcon = Icons.Outlined.Check,
                reducedMotion = reducedMotion,
                containerColor = DeepForest,
                contentColor = WarmIvory,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_pick_savings_button")
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryActionButton(
                text = "Cancel",
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("choose_another_number_button")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedNumberDetailSheet(
    record: Plan2RecordEntity,
    reducedMotion: Boolean,
    onDismiss: () -> Unit,
    onSaveNote: (SavingMethod, String) -> Unit,
    onRequestChangeNumber: () -> Unit,
    onRequestUndo: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var method by remember(record) { mutableStateOf(SavingMethod.fromId(record.savingMethod)) }
    var note by remember(record) { mutableStateOf(record.note) }
    val day = ChallengeCalendar.daysByKey[record.dateKey]

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WarmIvory,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("DAY ${record.challengeDay} OF 365", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp), color = MutedGrey)
                PillBadge("SAVED", backgroundColor = FreshLimeTint, contentColor = DeepForest, leadingIcon = Icons.Outlined.CheckCircle)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = ChallengeCalendar.formatInr(record.selectedNumber),
                style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                color = DeepForest
            )
            Text(
                text = "Saved on ${day?.date?.toFullLabel() ?: record.dateKey}",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGrey
            )

            Spacer(modifier = Modifier.height(14.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SavingMethod.entries) { m ->
                    val selected = m == method
                    Surface(
                        onClick = { method = m },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SoftAquaTint else PureWhite,
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) DarkTeal else SoftBorder),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(savingMethodIcon(m), contentDescription = null, tint = if (selected) DarkTeal else MutedGrey, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(m.shortTitle, style = MaterialTheme.typography.titleSmall, color = if (selected) DeepForest else Charcoal)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 200) note = it },
                label = { Text("Note") },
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

            Spacer(modifier = Modifier.height(16.dp))
            PrimaryActionButton(
                text = "Save Changes",
                onClick = { onSaveNote(method, note) },
                reducedMotion = reducedMotion,
                containerColor = DeepForest,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryActionButton(
                    text = "Change #",
                    onClick = onRequestChangeNumber,
                    leadingIcon = Icons.Outlined.SwapHoriz,
                    modifier = Modifier.weight(1f)
                )
                SecondaryActionButton(
                    text = "Undo",
                    onClick = onRequestUndo,
                    leadingIcon = Icons.AutoMirrored.Outlined.Undo,
                    contentColor = SubtleDestructive,
                    borderColor = SubtleDestructive.copy(alpha = 0.35f),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PreChallengeNumberSheet(
    number: Int,
    daysUntilStart: Int,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WarmIvory,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("PREVIEW ONLY · LOCKED", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp), color = MutedGrey)
                Icon(Icons.Outlined.LockClock, contentDescription = null, tint = MutedGrey, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = ChallengeCalendar.formatInr(number),
                style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                color = DeepForest
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your 2027 Pick Any Number challenge opens in $daysUntilStart day${if (daysUntilStart == 1) "" else "s"} on January 1, 2027. Previewing numbers never counts as saved progress.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedGrey
            )
            Spacer(modifier = Modifier.height(18.dp))
            SecondaryActionButton(text = "Close Preview", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
        }
    }
}
