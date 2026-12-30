package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.domain.ChallengeCalendar
import com.example.domain.SavingMethod
import com.example.notifications.ReminderReceiver
import com.example.ui.MainUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.Save365ModalHeader
import com.example.ui.components.Save365Wordmark
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.savingMethodIcon
import com.example.ui.theme.CharcoalBg
import com.example.ui.theme.CreamBg
import com.example.ui.theme.CreamSecondary
import com.example.ui.theme.DeepForest
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LineBorder
import com.example.ui.theme.MutedBg
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SageDark
import com.example.ui.theme.SageSoft
import com.example.ui.theme.SubtleDestructive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onUpdateName: (String) -> Unit,
    onUpdateMethod: (SavingMethod) -> Unit,
    onUpdateReminders: (Boolean, Int, Int) -> Unit,
    onUpdateMilestoneAlerts: (Boolean) -> Unit,
    onUpdateCompletionAlert: (Boolean) -> Unit,
    onUpdateReducedMotion: (Boolean) -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onExportPdf: suspend (OutputStream) -> Boolean,
    onResetChallenge: () -> Unit,
    onClearAllData: () -> Unit,
    onSwitchPlan: (com.example.domain.SavingPlan) -> Unit,
    onFeedback: (String) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = uiState.preferences

    var showNameDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }
    var showSwitchPlanDialog by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateReminders(true, prefs.reminderHour, prefs.reminderMinute)
        } else {
            onUpdateReminders(false, prefs.reminderHour, prefs.reminderMinute)
            onFeedback("Notification permission denied. Enable in Android Settings if needed.")
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        val json = onExportJson()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                        true
                    } catch (e: Exception) {
                        false
                    }
                }
                onFeedback(if (ok) "JSON backup saved." else "Failed to export backup.")
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    } catch (e: Exception) {
                        null
                    }
                }
                if (raw.isNullOrBlank()) {
                    onFeedback("Could not read backup file.")
                } else {
                    pendingImportJson = raw
                }
            }
        }
    }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            onExportPdf(out)
                        } ?: false
                    } catch (e: Exception) {
                        false
                    }
                }
                onFeedback(if (ok) "PDF report exported." else "Failed to export PDF report.")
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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "PREFERENCES & DATA",
                        style = MaterialTheme.typography.labelMedium,
                        color = SageDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepForest
                    )
                }
            }

            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Save365Wordmark(
                        subtitle = "2027 Edition · Small Savings. Big Milestones.",
                        symbolSize = 38.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(thickness = 1.dp, color = LineBorder)
                }
            }

            // PROFILE
            item {
                SettingsGroupLabel("PROFILE")
                EditorialCard(contentPadding = PaddingValues(0.dp)) {
                    SettingsRow(
                        icon = Icons.Outlined.PersonOutline,
                        title = "Display name",
                        subtitle = prefs.displayName.ifBlank { "Optional · Tap to add" },
                        onClick = { showNameDialog = true },
                        modifier = Modifier.testTag("settings_name_row")
                    )
                    RowDivider()
                    SettingsRow(
                        icon = savingMethodIcon(prefs.savingMethod),
                        title = "Saving method",
                        subtitle = prefs.savingMethod.title,
                        onClick = { showMethodDialog = true },
                        modifier = Modifier.testTag("settings_method_row")
                    )
                }
            }

            // CHALLENGE
            item {
                SettingsGroupLabel("CHALLENGE")
                EditorialCard(contentPadding = PaddingValues(0.dp)) {
                    SettingsRow(
                        icon = Icons.Outlined.RestartAlt,
                        title = "Active saving plan",
                        subtitle = "${prefs.selectedPlan.numberLabel}: ${prefs.selectedPlan.title} · Tap to switch",
                        onClick = { showSwitchPlanDialog = true },
                        modifier = Modifier.testTag("settings_switch_plan_row")
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Outlined.CalendarMonth,
                        title = "Challenge dates",
                        subtitle = "January 1, 2027 – December 31, 2027 (365 days)",
                        onClick = null
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Outlined.EmojiEvents,
                        title = "Yearly savings target",
                        subtitle = "${ChallengeCalendar.formatInr(ChallengeCalendar.TOTAL_TARGET)} (both plans equal ₹66,795)",
                        onClick = null
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Outlined.Description,
                        title = "Challenge rules",
                        subtitle = "Plan 01 & Plan 02 rules and streak logic",
                        onClick = { showRulesDialog = true }
                    )
                }
            }

            // PREFERENCES & REMINDERS
            item {
                SettingsGroupLabel("PREFERENCES & REMINDERS")
                EditorialCard(contentPadding = PaddingValues(0.dp)) {
                    SettingsToggleRow(
                        icon = Icons.Outlined.NotificationsNone,
                        title = "Daily reminder",
                        subtitle = if (prefs.remindersEnabled) {
                            "Scheduled locally around ${formatTime12Hour(prefs.reminderHour, prefs.reminderMinute)}"
                        } else {
                            "Off · Optional local notification"
                        },
                        checked = prefs.remindersEnabled,
                        onCheckedChange = { checked ->
                            if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !ReminderReceiver.hasNotificationPermission(context)
                            ) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onUpdateReminders(checked, prefs.reminderHour, prefs.reminderMinute)
                            }
                        }
                    )
                    if (prefs.remindersEnabled) {
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Outlined.Schedule,
                            title = "Preferred reminder time",
                            subtitle = formatTime12Hour(prefs.reminderHour, prefs.reminderMinute),
                            onClick = { showTimePicker = true }
                        )
                    }
                    RowDivider()
                    SettingsToggleRow(
                        icon = Icons.Outlined.EmojiEvents,
                        title = "Milestone notifications",
                        subtitle = "Notify when unlocking 7, 30, 50, 100+ day badges",
                        checked = prefs.milestoneAlertsEnabled,
                        onCheckedChange = onUpdateMilestoneAlerts
                    )
                    RowDivider()
                    SettingsToggleRow(
                        icon = Icons.Outlined.Info,
                        title = "Completion notification",
                        subtitle = "Notify when all 365 days are completed",
                        checked = prefs.completionAlertEnabled,
                        onCheckedChange = onUpdateCompletionAlert
                    )
                    RowDivider()
                    SettingsToggleRow(
                        icon = Icons.Outlined.Animation,
                        title = "Reduced motion",
                        subtitle = "Minimize transitions and counter animations",
                        checked = prefs.reducedMotion,
                        onCheckedChange = onUpdateReducedMotion,
                        switchTestTag = "settings_reduced_motion_switch"
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Android battery optimization may delay exact delivery of daily local reminders. Open the app anytime to log your day.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // DATA MANAGEMENT
            item {
                SettingsGroupLabel("DATA MANAGEMENT")
                EditorialCard(contentPadding = PaddingValues(0.dp)) {
                    SettingsRow(
                        icon = Icons.Outlined.Download,
                        title = "Export backup (JSON)",
                        subtitle = "Save a complete local copy of your records",
                        onClick = { exportJsonLauncher.launch("365-save-2027-backup.json") },
                        modifier = Modifier.testTag("settings_export_json")
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Outlined.Upload,
                        title = "Import backup (JSON)",
                        subtitle = "Restore from a validated 365 SAVE backup",
                        onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.testTag("settings_import_json")
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Outlined.PictureAsPdf,
                        title = "Export savings report (PDF)",
                        subtitle = "Generate a printable 2027 summary document",
                        onClick = { exportPdfLauncher.launch("365-save-2027-report.pdf") },
                        modifier = Modifier.testTag("settings_export_pdf")
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Outlined.RestartAlt,
                        title = "Reset ${prefs.selectedPlan.shortTitle}",
                        subtitle = "Clear ${prefs.selectedPlan.numberLabel} entries only; keep the other plan and preferences",
                        titleColor = SubtleDestructive,
                        iconTint = SubtleDestructive,
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag("settings_reset_challenge")
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Outlined.DeleteForever,
                        title = "Clear all data",
                        subtitle = "Delete all entries, badges, and settings",
                        titleColor = SubtleDestructive,
                        iconTint = SubtleDestructive,
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.testTag("settings_clear_all")
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "All data lives solely on this device with no cloud account. Uninstalling or clearing app storage removes local records — please export a JSON backup periodically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MutedBg)
                        .padding(12.dp)
                )
            }

            // ABOUT
            item {
                SettingsGroupLabel("ABOUT")
                EditorialCard(contentPadding = PaddingValues(0.dp)) {
                    SettingsRow(
                        icon = Icons.Outlined.Shield,
                        title = "Privacy information",
                        subtitle = "Zero accounts, zero analytics, local-only storage",
                        onClick = { showPrivacyDialog = true }
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Outlined.Policy,
                        title = "Terms & conditions",
                        subtitle = "Personal tracking tool disclaimer",
                        onClick = { showTermsDialog = true }
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Outlined.Info,
                        title = "365 SAVE — 2027",
                        subtitle = "Version 1.0 · Small Savings. Big Milestones.",
                        onClick = { showAboutDialog = true }
                    )
                }
            }
        }
    }

    // Dialogs
    if (showNameDialog) {
        var draft by remember { mutableStateOf(prefs.displayName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = CharcoalBg,
            title = { Text("Display name", style = MaterialTheme.typography.headlineMedium, color = InkPrimary) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 40) draft = it },
                    placeholder = { Text("Optional", color = InkSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageDark,
                        unfocusedBorderColor = LineBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateName(draft)
                    showNameDialog = false
                }) {
                    Text("Save", color = SageDark, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Cancel", color = InkSecondary)
                }
            }
        )
    }

    if (showMethodDialog) {
        Dialog(onDismissRequest = { showMethodDialog = false }) {
            EditorialCard(contentPadding = PaddingValues(20.dp)) {
                Text("Saving method", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Tracking preference only — transfers are never automated.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SavingMethod.entries.forEach { method ->
                        val selected = method == prefs.savingMethod
                        Surface(
                            onClick = {
                                onUpdateMethod(method)
                                showMethodDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) SageSoft else CreamBg,
                            border = BorderStroke(1.dp, if (selected) SageDark else LineBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = savingMethodIcon(method),
                                    contentDescription = null,
                                    tint = if (selected) SageDark else InkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(method.title, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                    Text(method.subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = prefs.reminderHour,
            initialMinute = prefs.reminderMinute,
            is24Hour = false
        )
        Dialog(onDismissRequest = { showTimePicker = false }) {
            EditorialCard(contentPadding = PaddingValues(20.dp)) {
                Text("Reminder time", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                Spacer(modifier = Modifier.height(14.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(
                        state = pickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = CreamSecondary,
                            selectorColor = SageDark,
                            timeSelectorSelectedContainerColor = SageSoft,
                            timeSelectorSelectedContentColor = SageDark,
                            timeSelectorUnselectedContainerColor = MutedBg,
                            timeSelectorUnselectedContentColor = InkPrimary
                        )
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                PrimaryActionButton(
                    text = "Save Time",
                    onClick = {
                        onUpdateReminders(true, pickerState.hour, pickerState.minute)
                        showTimePicker = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showSwitchPlanDialog) {
        val targetPlan = if (prefs.selectedPlan == com.example.domain.SavingPlan.REVERSE_DAILY) {
            com.example.domain.SavingPlan.PICK_ANY_NUMBER
        } else {
            com.example.domain.SavingPlan.REVERSE_DAILY
        }
        AlertDialog(
            onDismissRequest = { showSwitchPlanDialog = false },
            containerColor = CharcoalBg,
            title = {
                Text(
                    text = "Switch to ${targetPlan.numberLabel}?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
            },
            text = {
                Text(
                    text = "You are switching from ${prefs.selectedPlan.title} to ${targetPlan.title}.\n\n" +
                        "Plan 01 and Plan 02 keep completely separate progress records. Nothing from ${prefs.selectedPlan.shortTitle} is deleted or mixed — it stays safely stored if you ever switch back.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSwitchPlanDialog = false
                        onSwitchPlan(targetPlan)
                    },
                    modifier = Modifier.testTag("confirm_switch_plan_button")
                ) {
                    Text("Switch Plan", color = SageDark, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSwitchPlanDialog = false }) {
                    Text("Cancel", color = InkSecondary)
                }
            }
        )
    }

    if (showRulesDialog) {
        SimpleInfoDialog(
            title = "Challenge Rules",
            body = "PLAN 01 — Reverse Daily Saving\n" +
                "• Fixed schedule from Jan 1 (₹365) down to Dec 31 (₹1).\n" +
                "• Formula: Daily Saving = 366 − Day of Year.\n\n" +
                "PLAN 02 — Pick Any Number\n" +
                "• Choose any unused number from 1 to 365 on each day.\n" +
                "• Maximum one selection per challenge day.\n" +
                "• Each number can only be used once until undone.\n\n" +
                "SHARED RULES\n" +
                "• Yearly total for both plans: ₹66,795.\n" +
                "• Future dates cannot be completed.\n" +
                "• Both plans keep separate progress records.",
            onDismiss = { showRulesDialog = false }
        )
    }

    if (showPrivacyDialog) {
        SimpleInfoDialog(
            title = "Privacy Information",
            body = "365 SAVE — 2027 is built privacy-first.\n\n" +
                "• No login, signup, or account required.\n" +
                "• All savings records and preferences are stored strictly inside local device storage.\n" +
                "• Zero external analytics, tracking SDKs, or cloud transmissions.\n" +
                "• Backup files are written only to locations you choose.",
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showTermsDialog) {
        SimpleInfoDialog(
            title = "Terms & Conditions",
            body = "365 SAVE is a personal habit-tracking journal, not a bank, wallet, or payment service.\n\n" +
                "Selecting Bank / UPI, Money Box, or Cash Envelope sets your reminder preference only. The app cannot execute or verify actual money transfers or physical cash deposits.",
            onDismiss = { showTermsDialog = false }
        )
    }

    if (showAboutDialog) {
        SimpleInfoDialog(
            title = "365 SAVE — 2027",
            body = "Version 1.0 (2027 Edition)\n\n" +
                "\"Small Savings. Big Milestones.\"\n\n" +
                "Designed as a calm, private daily savings companion to help build consistency one day at a time.",
            onDismiss = { showAboutDialog = false }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = CharcoalBg,
            title = { Text("Reset ${prefs.selectedPlan.shortTitle}?", style = MaterialTheme.typography.headlineMedium, color = InkPrimary) },
            text = {
                Text(
                    "This deletes all saved entries and unlocked badges for ${prefs.selectedPlan.numberLabel}: ${prefs.selectedPlan.title}. Your other plan and preferences remain untouched. This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetChallenge()
                }) {
                    Text("Reset Progress", color = SubtleDestructive, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = InkSecondary)
                }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = CharcoalBg,
            title = { Text("Clear all local data?", style = MaterialTheme.typography.headlineMedium, color = InkPrimary) },
            text = {
                Text(
                    "This permanently deletes all savings records, badges, preferences, and returns you to onboarding. Export a JSON backup first if you want to keep a copy.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showClearConfirm = false
                    onClearAllData()
                }) {
                    Text("Delete Everything", color = SubtleDestructive, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = InkSecondary)
                }
            }
        )
    }

    pendingImportJson?.let { raw ->
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            containerColor = CharcoalBg,
            title = { Text("Restore backup?", style = MaterialTheme.typography.headlineMedium, color = InkPrimary) },
            text = {
                Text(
                    "Importing this backup will validate every date and replace your current 2027 entries with the restored data.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingImportJson = null
                    onImportJson(raw)
                }) {
                    Text("Restore", color = SageDark, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportJson = null }) {
                    Text("Cancel", color = InkSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsGroupLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = InkSecondary,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = LineBorder,
        modifier = Modifier.padding(start = 52.dp)
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    titleColor: Color = InkPrimary,
    iconTint: Color = SageDark
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(15.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = titleColor)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
        if (onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = InkSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SageDark,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(15.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (switchTestTag != null) Modifier.testTag(switchTestTag) else Modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBg,
                checkedTrackColor = LimeAccent,
                uncheckedThumbColor = InkSecondary,
                uncheckedTrackColor = GlassSurfaceElevated,
                uncheckedBorderColor = GlassBorder
            )
        )
    }
}

@Composable
private fun SimpleInfoDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        EditorialCard(contentPadding = PaddingValues(horizontal = 22.dp, vertical = 16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Save365ModalHeader(
                    eyebrow = "INFORMATION",
                    eyebrowColor = SageDark,
                    onClose = onDismiss,
                    closeTestTag = "info_dialog_close_button"
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = title, style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = body, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                Spacer(modifier = Modifier.height(18.dp))
                SecondaryActionButton(
                    text = "Close",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
