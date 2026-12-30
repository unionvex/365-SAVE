package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.domain.ChallengeCalendar
import com.example.domain.SavingMethod
import com.example.domain.SavingPlan
import com.example.notifications.ReminderReceiver
import com.example.ui.components.EditorialCard
import com.example.ui.components.LiquidGlassHeroCard
import com.example.ui.components.LogoVariant
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.Save365LogoMark
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.savingMethodIcon
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.theme.Charcoal
import com.example.ui.theme.CreamSecondary
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshLimeTint
import com.example.ui.theme.FreshTeal
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassEmeraldRim
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.InkSoftGrey
import com.example.ui.theme.InkWhite
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoftTint
import com.example.ui.theme.MotionTokens
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftAqua
import com.example.ui.theme.SoftAquaTint
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftCoralTint
import com.example.ui.theme.WarmIvory
import java.util.Locale

/**
 * Phase 05 Premium 5-Step Onboarding Flow:
 * 0 -> Welcome ("Make Every Rupee Count.")
 * 1 -> Personal Setup (Optional name, INR ₹, 2027, optional reminder)
 * 2 -> Select Your Saving Plan (Plan 01 vs Plan 02 — equal weight, never auto-selected)
 * 3 -> Saving Method (Tracking preference only)
 * 4 -> Final Challenge Review ("Start My 365 Journey" + Edit option)
 */
@Composable
fun OnboardingScreen(
    reducedMotion: Boolean,
    onFinish: (
        selectedPlan: SavingPlan,
        displayName: String,
        method: SavingMethod,
        remindersEnabled: Boolean,
        hour: Int,
        minute: Int
    ) -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    // Never auto-select a plan without explicit user input
    var selectedPlanId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedMethodId by rememberSaveable { mutableStateOf(SavingMethod.BANK_UPI.id) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var remindersEnabled by rememberSaveable { mutableStateOf(false) }
    var reminderHour by rememberSaveable { mutableIntStateOf(20) }
    var reminderMinute by rememberSaveable { mutableIntStateOf(0) }

    val selectedPlan: SavingPlan? = selectedPlanId?.let { SavingPlan.fromId(it) }
    val selectedMethod = SavingMethod.fromId(selectedMethodId)

    BackHandler(enabled = step > 0) {
        step--
    }

    LiquidGlassBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
            // Minimal top progress bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 0) {
                    IconButton(
                        onClick = { step-- },
                        modifier = Modifier.testTag("onboarding_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = DeepForest
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) { idx ->
                        val active = idx == step
                        val done = idx < step
                        val barColor by animateColorAsState(
                            targetValue = when {
                                active -> DarkTeal
                                done -> FreshTeal
                                else -> SoftBorder
                            },
                            animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.STANDARD_MS),
                            label = "step_dot_color"
                        )
                        val barScale by animateFloatAsState(
                            targetValue = if (active) 1f else 0.42f,
                            animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.STANDARD_MS, easing = MotionTokens.StandardEasing),
                            label = "step_dot_scale"
                        )
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .width(24.dp)
                                .graphicsLayer { scaleX = barScale }
                                .clip(CircleShape)
                                .background(barColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        MotionTokens.stepTransition(
                            forward = targetState > initialState,
                            reducedMotion = reducedMotion
                        )
                    },
                    label = "onboarding_step"
                ) { currentStep ->
                    when (currentStep) {
                        0 -> WelcomeStep()
                        1 -> PersonalSetupStep(
                            displayName = displayName,
                            onNameChange = { displayName = it },
                            remindersEnabled = remindersEnabled,
                            reminderHour = reminderHour,
                            reminderMinute = reminderMinute,
                            onReminderToggle = { remindersEnabled = it },
                            onTimeChange = { h, m ->
                                reminderHour = h
                                reminderMinute = m
                            }
                        )
                        2 -> PlanSelectionStep(
                            selectedPlan = selectedPlan,
                            reducedMotion = reducedMotion,
                            onSelect = { selectedPlanId = it.id }
                        )
                        3 -> MethodStep(
                            selectedMethod = selectedMethod,
                            onSelect = { selectedMethodId = it.id }
                        )
                        else -> ChallengePreviewStep(
                            selectedPlan = selectedPlan ?: SavingPlan.REVERSE_DAILY,
                            displayName = displayName,
                            selectedMethod = selectedMethod,
                            remindersEnabled = remindersEnabled,
                            reminderHour = reminderHour,
                            reminderMinute = reminderMinute,
                            onEditPlan = { step = 2 },
                            onEditSetup = { step = 1 },
                            onEditMethod = { step = 3 }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (step) {
                0 -> PrimaryActionButton(
                    text = "Get Started",
                    onClick = { step = 1 },
                    reducedMotion = reducedMotion,
                    containerColor = LimeAccent,
                    contentColor = ObsidianBg,
                    highlightPulse = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_start_button")
                )
                1 -> PrimaryActionButton(
                    text = if (displayName.isBlank()) "Skip & Continue" else "Continue",
                    onClick = { step = 2 },
                    reducedMotion = reducedMotion,
                    containerColor = LimeAccent,
                    contentColor = ObsidianBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_personalize_continue_button")
                )
                2 -> PrimaryActionButton(
                    text = if (selectedPlan == null) "Select a Plan to Continue" else "Continue with ${selectedPlan.numberLabel}",
                    onClick = { if (selectedPlan != null) step = 3 },
                    enabled = selectedPlan != null,
                    reducedMotion = reducedMotion,
                    containerColor = LimeAccent,
                    contentColor = ObsidianBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_plan_continue_button")
                )
                3 -> PrimaryActionButton(
                    text = "Review Challenge",
                    onClick = { step = 4 },
                    reducedMotion = reducedMotion,
                    containerColor = LimeAccent,
                    contentColor = ObsidianBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_method_continue_button")
                )
                else -> Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrimaryActionButton(
                        text = "Start My 365 Journey",
                        onClick = {
                            onFinish(
                                selectedPlan ?: SavingPlan.REVERSE_DAILY,
                                displayName,
                                selectedMethod,
                                remindersEnabled,
                                reminderHour,
                                reminderMinute
                            )
                        },
                        reducedMotion = reducedMotion,
                        containerColor = LimeAccent,
                        contentColor = ObsidianBg,
                        highlightPulse = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_finish_button")
                    )
                    SecondaryActionButton(
                        text = "Edit Plan",
                        onClick = { step = 2 },
                        leadingIcon = Icons.Outlined.Edit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_edit_button")
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
    }
}

@Composable
private fun WelcomeStep() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Save365LogoMark(
            size = 92.dp,
            variant = LogoVariant.ON_DARK,
            containerColor = EmeraldDeep
        )
        Spacer(modifier = Modifier.height(26.dp))

        PillBadge(
            text = "2027 EDITION",
            backgroundColor = SoftAquaTint,
            contentColor = DarkTeal
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "365",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = DisplaySans,
                    fontSize = 42.sp,
                    letterSpacing = (-1.4).sp,
                    fontFeatureSettings = "tnum"
                ),
                color = DeepForest
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SAVE",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = DisplaySans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 36.sp,
                    letterSpacing = 3.sp
                ),
                color = DarkTeal
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Make Every Rupee Count.",
            style = MaterialTheme.typography.headlineLarge,
            color = DeepForest,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Build a saving habit, one day at a time. Reach ₹66,795 across all 365 days of 2027 — privately on your device.",
            style = MaterialTheme.typography.bodyLarge,
            color = MutedGrey,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))
        HorizontalDivider(thickness = 1.dp, color = SoftBorder)
        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WelcomeMetric("2 Plans", "Your Style", DeepForest, Modifier.weight(1f))
            VerticalDivider(thickness = 1.dp, color = SoftBorder, modifier = Modifier.height(32.dp))
            WelcomeMetric("₹66,795", "2027 Target", DarkTeal, Modifier.weight(1f))
            VerticalDivider(thickness = 1.dp, color = SoftBorder, modifier = Modifier.height(32.dp))
            WelcomeMetric("Offline", "Local Only", DeepForest, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(thickness = 1.dp, color = SoftBorder)

        Spacer(modifier = Modifier.height(18.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(FreshLime)
            )
            Text(
                text = "No login, no bank links, no subscriptions.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGrey
            )
        }
    }
}

@Composable
private fun WelcomeMetric(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedGrey)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonalSetupStep(
    displayName: String,
    onNameChange: (String) -> Unit,
    remindersEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    onReminderToggle: (Boolean) -> Unit,
    onTimeChange: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    var showTimePicker by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> onReminderToggle(granted) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "STEP 2 OF 5",
            style = MaterialTheme.typography.labelMedium,
            color = MutedGrey
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Personalize your journal",
            style = MaterialTheme.typography.headlineLarge,
            color = DeepForest
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Everything stays strictly on your device. No account or email required.",
            style = MaterialTheme.typography.bodyLarge,
            color = MutedGrey
        )
        Spacer(modifier = Modifier.height(22.dp))

        Text("DISPLAY NAME (OPTIONAL)", style = MaterialTheme.typography.labelMedium, color = MutedGrey)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = displayName,
            onValueChange = { if (it.length <= 40) onNameChange(it) },
            placeholder = { Text("How should we greet you?", color = MutedGrey) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite,
                focusedBorderColor = DarkTeal,
                unfocusedBorderColor = SoftBorder,
                focusedTextColor = Charcoal,
                unfocusedTextColor = Charcoal
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_name_input")
        )

        Spacer(modifier = Modifier.height(16.dp))
        EditorialCard(contentPadding = PaddingValues(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("CURRENCY", style = MaterialTheme.typography.labelSmall, color = MutedGrey)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Indian Rupee (INR ₹)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = DeepForest
                    )
                }
                PillBadge(
                    text = "DEFAULT",
                    backgroundColor = CreamSecondary,
                    contentColor = DarkTeal
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = SoftBorder)
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("CHALLENGE YEAR", style = MaterialTheme.typography.labelSmall, color = MutedGrey)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "2027 (Jan 1 – Dec 31)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = DeepForest
                    )
                }
                Text(
                    text = "365 days",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = MutedGrey
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        EditorialCard(contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (remindersEnabled) SoftCoralTint else CreamSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsNone,
                        contentDescription = null,
                        tint = if (remindersEnabled) SoftCoral else DeepForest,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Daily reminder", style = MaterialTheme.typography.titleMedium, color = DeepForest)
                    Text("Optional gentle on-device check-in.", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                }
                Switch(
                    checked = remindersEnabled,
                    onCheckedChange = { checked ->
                        if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !ReminderReceiver.hasNotificationPermission(context)
                        ) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onReminderToggle(checked)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ObsidianBg,
                        checkedTrackColor = LimeAccent,
                        uncheckedThumbColor = InkSoftGrey,
                        uncheckedTrackColor = GlassSurfaceElevated,
                        uncheckedBorderColor = GlassBorder
                    ),
                    modifier = Modifier.testTag("onboarding_reminder_switch")
                )
            }

            if (remindersEnabled) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    onClick = { showTimePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    color = CreamSecondary,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MutedGrey, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Preferred time", style = MaterialTheme.typography.bodyMedium, color = Charcoal)
                        }
                        Text(
                            text = formatTime12Hour(reminderHour, reminderMinute),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                            color = DarkTeal
                        )
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(initialHour = reminderHour, initialMinute = reminderMinute, is24Hour = false)
        Dialog(onDismissRequest = { showTimePicker = false }) {
            EditorialCard(contentPadding = PaddingValues(20.dp)) {
                Text("Reminder time", style = MaterialTheme.typography.headlineMedium, color = DeepForest)
                Spacer(modifier = Modifier.height(16.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(
                        state = pickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = CreamSecondary,
                            selectorColor = DarkTeal,
                            timeSelectorSelectedContainerColor = SoftAquaTint,
                            timeSelectorSelectedContentColor = DeepForest,
                            timeSelectorUnselectedContainerColor = CreamSecondary,
                            timeSelectorUnselectedContentColor = Charcoal
                        )
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                PrimaryActionButton(
                    text = "Set Time",
                    onClick = {
                        onTimeChange(pickerState.hour, pickerState.minute)
                        showTimePicker = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PlanSelectionStep(
    selectedPlan: SavingPlan?,
    reducedMotion: Boolean,
    onSelect: (SavingPlan) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "STEP 3 OF 5",
            style = MaterialTheme.typography.labelMedium,
            color = MutedGrey
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "How would you like to save?",
            style = MaterialTheme.typography.headlineLarge,
            color = DeepForest
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Choose the saving style that fits you best. Both reach ₹66,795.",
            style = MaterialTheme.typography.bodyLarge,
            color = MutedGrey
        )
        Spacer(modifier = Modifier.height(18.dp))

        // PLAN 01 — Reverse Daily Saving (equal visual weight)
        PlanChoiceCard(
            plan = SavingPlan.REVERSE_DAILY,
            tagline = "Start big. Save a little less every day.",
            isSelected = selectedPlan == SavingPlan.REVERSE_DAILY,
            reducedMotion = reducedMotion,
            accentColor = EmeraldAccent,
            accentSurface = EmeraldSoftTint,
            unitLabel = "−₹1 / day · 365 Days",
            onClick = { onSelect(SavingPlan.REVERSE_DAILY) },
            previewContent = { ReverseDailyMiniPreview(selected = selectedPlan == SavingPlan.REVERSE_DAILY) },
            modifier = Modifier.testTag("plan_card_reverse_daily")
        )

        Spacer(modifier = Modifier.height(14.dp))

        // PLAN 02 — Pick Any Number (equal visual weight + interactive mini board)
        PlanChoiceCard(
            plan = SavingPlan.PICK_ANY_NUMBER,
            tagline = "Choose any number. Save at your own pace.",
            isSelected = selectedPlan == SavingPlan.PICK_ANY_NUMBER,
            reducedMotion = reducedMotion,
            accentColor = LimeAccent,
            accentSurface = LimeSoftTint,
            unitLabel = "₹1–₹365 · 1 pick / day",
            onClick = { onSelect(SavingPlan.PICK_ANY_NUMBER) },
            previewContent = { NumberGridMiniPreview(selected = selectedPlan == SavingPlan.PICK_ANY_NUMBER) },
            modifier = Modifier.testTag("plan_card_pick_any_number")
        )

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Both plans stay completely separate. You can switch later in Settings without losing either plan's history.",
            style = MaterialTheme.typography.bodySmall,
            color = MutedGrey,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CreamSecondary)
                .padding(12.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun PlanChoiceCard(
    plan: SavingPlan,
    tagline: String,
    isSelected: Boolean,
    reducedMotion: Boolean,
    accentColor: Color,
    accentSurface: Color,
    unitLabel: String,
    onClick: () -> Unit,
    previewContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected && !reducedMotion) 1.008f else 1f,
        animationSpec = if (reducedMotion) tween(0) else MotionTokens.SpringGentle,
        label = "plan_card_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) accentSurface else PureWhite,
        animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.STANDARD_MS),
        label = "plan_card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else SoftBorder,
        animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.STANDARD_MS),
        label = "plan_card_border"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    PillBadge(
                        text = plan.numberLabel,
                        backgroundColor = if (isSelected) PureWhite else CreamSecondary,
                        contentColor = accentColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = plan.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepForest
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGrey
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) accentColor else PureWhite)
                        .border(1.5.dp, if (isSelected) accentColor else SoftBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Selected",
                            tint = ObsidianBg,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            previewContent()

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(
                thickness = 1.dp,
                color = if (isSelected) accentColor.copy(alpha = 0.18f) else SoftBorder
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = unitLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = MutedGrey
                )
                Text(
                    text = "${plan.totalTargetLabel} Target",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = accentColor
                )
            }
        }
    }
}

@Composable
private fun ReverseDailyMiniPreview(selected: Boolean) {
    val surfaceColor = if (selected) PureWhite else WarmIvory
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceColor)
            .border(1.dp, SoftBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Jan 1 → ₹365  ·  Jan 2 → ₹364",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = DeepForest
                )
                Text(
                    text = "Formula: 366 − Day of Year  ·  Dec 31 → ₹1",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MutedGrey
                )
            }
        }
        // 365-day linear decreasing silhouette (18 crisp bars)
        Canvas(modifier = Modifier.fillMaxWidth().height(26.dp)) {
            val count = 18
            val gap = 2.5.dp.toPx()
            val barW = (size.width - gap * (count - 1)) / count.toFloat()
            for (i in 0 until count) {
                val frac = (1f - (i.toFloat() / (count - 1).toFloat()) * 0.90f)
                val bh = size.height * frac
                drawRoundRect(
                    color = when {
                        i < 5 -> LimeAccent
                        i < 11 -> EmeraldAccent
                        else -> GlassBorder
                    },
                    topLeft = Offset(i * (barW + gap), size.height - bh),
                    size = Size(barW, bh),
                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun NumberGridMiniPreview(selected: Boolean) {
    val surfaceColor = if (selected) PureWhite else WarmIvory
    val sampleNums = remember { listOf(10, 25, 45, 100, 150, 200, 300, 365) }
    var previewPicked by remember { mutableStateOf(setOf(10, 365, 45)) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceColor)
            .border(1.dp, SoftBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Day 1: ₹10 · Day 2: ₹365 · Day 3: ₹45",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = DeepForest
            )
            Text(
                text = "Tap to try",
                style = MaterialTheme.typography.labelSmall,
                color = DarkTeal
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            sampleNums.forEach { num ->
                val isPicked = previewPicked.contains(num)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isPicked) EmeraldDeep else GlassSurfaceElevated)
                        .border(
                            1.dp,
                            if (isPicked) GlassEmeraldRim else GlassBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            previewPicked = if (isPicked) previewPicked - num else previewPicked + num
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$num",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (isPicked) LimeAccent else InkSoftGrey,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MethodStep(
    selectedMethod: SavingMethod,
    onSelect: (SavingMethod) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "STEP 4 OF 5",
            style = MaterialTheme.typography.labelMedium,
            color = MutedGrey
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Where will you save your money?",
            style = MaterialTheme.typography.headlineLarge,
            color = DeepForest
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Choose a tracking preference for your daily check-ins. You can change this anytime in Settings.",
            style = MaterialTheme.typography.bodyLarge,
            color = MutedGrey
        )
        Spacer(modifier = Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SavingMethod.entries.forEach { method ->
                val isSelected = method == selectedMethod
                Surface(
                    onClick = { onSelect(method) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("method_option_${method.id}"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) SoftAquaTint else PureWhite,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) DarkTeal else SoftBorder),
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) PureWhite else CreamSecondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = savingMethodIcon(method),
                                contentDescription = null,
                                tint = if (isSelected) DarkTeal else DeepForest,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(method.title, style = MaterialTheme.typography.titleMedium, color = DeepForest)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(method.subtitle, style = MaterialTheme.typography.bodyMedium, color = MutedGrey)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) DarkTeal else PureWhite)
                                .border(1.5.dp, if (isSelected) DarkTeal else SoftBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Selected",
                                    tint = ObsidianBg,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Tracking preference only. 365 SAVE never requests banking credentials or initiates payments.",
            style = MaterialTheme.typography.bodySmall,
            color = MutedGrey,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CreamSecondary)
                .padding(14.dp)
        )
    }
}

@Composable
private fun ChallengePreviewStep(
    selectedPlan: SavingPlan,
    displayName: String,
    selectedMethod: SavingMethod,
    remindersEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    onEditPlan: () -> Unit,
    onEditSetup: () -> Unit,
    onEditMethod: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "STEP 5 OF 5",
            style = MaterialTheme.typography.labelMedium,
            color = MutedGrey
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (displayName.isNotBlank()) "Ready, ${displayName.trim()}?" else "Review your challenge",
            style = MaterialTheme.typography.headlineLarge,
            color = DeepForest
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Confirm your setup before starting your 2027 savings journal.",
            style = MaterialTheme.typography.bodyLarge,
            color = MutedGrey
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Liquid Glass Highlight Plate
        LiquidGlassHeroCard(
            accentRim = true,
            cornerRadius = 22
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillBadge(
                        text = "${selectedPlan.numberLabel} · ${selectedPlan.shortTitle.uppercase()}",
                        backgroundColor = EmeraldSoftTint,
                        contentColor = EmeraldAccent,
                        borderColor = GlassEmeraldRim
                    )
                    Save365LogoMark(
                        size = 36.dp,
                        variant = LogoVariant.ON_DARK,
                        containerColor = EmeraldDeep
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "2027 TARGET AMOUNT",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                    color = InkSoftGrey
                )
                Text(
                    text = ChallengeCalendar.formatInr(ChallengeCalendar.TOTAL_TARGET),
                    style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                    color = InkWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (selectedPlan == SavingPlan.PICK_ANY_NUMBER) {
                        "Across all 365 unique numbers (₹1–₹365)"
                    } else {
                        "Across 365 daily entries (₹365 down to ₹1)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldAccent
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        EditorialCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)) {
            ReviewRow("Selected Plan", selectedPlan.title, onEdit = onEditPlan)
            HorizontalDivider(thickness = 1.dp, color = SoftBorder)
            ReviewRow("Saving Method", selectedMethod.title, onEdit = onEditMethod)
            HorizontalDivider(thickness = 1.dp, color = SoftBorder)
            ReviewRow("Challenge Year", "2027 (INR ₹)", onEdit = null)
            HorizontalDivider(thickness = 1.dp, color = SoftBorder)
            ReviewRow("Start Date", "January 1, 2027", onEdit = null)
            HorizontalDivider(thickness = 1.dp, color = SoftBorder)
            ReviewRow("End Date", "December 31, 2027", onEdit = null)
            HorizontalDivider(thickness = 1.dp, color = SoftBorder)
            ReviewRow(
                "Daily Reminder",
                if (remindersEnabled) formatTime12Hour(reminderHour, reminderMinute) else "Off",
                onEdit = onEditSetup
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        EditorialCard(containerColor = CreamSecondary, contentPadding = PaddingValues(16.dp)) {
            if (selectedPlan == SavingPlan.REVERSE_DAILY) {
                Text("HOW IT WORKS", style = MaterialTheme.typography.labelSmall, color = MutedGrey)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Daily saving = 366 − Day of Year", style = MaterialTheme.typography.titleMedium, color = DeepForest)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ScheduleChip("Jan 1", "₹365")
                    ScheduleChip("Jan 2", "₹364")
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = MutedGrey, modifier = Modifier.size(16.dp))
                    ScheduleChip("Dec 30", "₹2")
                    ScheduleChip("Dec 31", "₹1")
                }
            } else {
                Text("HOW IT WORKS", style = MaterialTheme.typography.labelSmall, color = MutedGrey)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Pick any unused number from 1 to 365", style = MaterialTheme.typography.titleMedium, color = DeepForest)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ScheduleChip("Day 1", "₹10")
                    ScheduleChip("Day 2", "₹365")
                    ScheduleChip("Day 3", "₹45")
                    ScheduleChip("Day 4", "₹100")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Maximum one pick per challenge day. Each number is used once until undone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGrey
                )
            }
        }
    }
}

@Composable
private fun ReviewRow(
    label: String,
    value: String,
    onEdit: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(if (onEdit != null) Modifier.clickable(onClick = onEdit) else Modifier)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MutedGrey)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = DeepForest
            )
            if (onEdit != null) {
                Text(
                    text = "Edit",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = DarkTeal
                )
            }
        }
    }
}

@Composable
private fun ScheduleChip(date: String, amount: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(PureWhite)
            .border(1.dp, SoftBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = date, style = MaterialTheme.typography.labelSmall, color = MutedGrey)
        Text(
            text = amount,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
            color = DarkTeal
        )
    }
}

fun formatTime12Hour(hour: Int, minute: Int): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val h12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format(Locale.US, "%d:%02d %s", h12, minute, amPm)
}
