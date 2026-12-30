package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.ChallengeDay
import com.example.domain.ChallengePhase
import com.example.domain.SavingPlan
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.components.DayDetailBottomSheet
import com.example.ui.components.EditorialCard
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LogoVariant
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.Save365LogoMark
import com.example.ui.components.Save365ModalHeader
import com.example.ui.components.Save365SplashScreen
import com.example.ui.components.SavingCelebrationDialog
import com.example.ui.components.pressableFeedback
import com.example.ui.theme.CharcoalBg
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshLimeTint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassEmeraldRim
import com.example.ui.theme.GlassNavBg
import com.example.ui.theme.InkSoftGrey
import com.example.ui.theme.InkWhite
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.MotionTokens
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.Save365Theme
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftCoral
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.JourneyScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PickNumberScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShareScreen

private enum class MainTab(val testTag: String) {
    HOME("nav_home"),
    PLAN_PRIMARY("nav_plan_primary"),
    JOURNEY("nav_journey"),
    SETTINGS("nav_settings")
}

private enum class SecondaryDestination {
    NONE,
    INSIGHTS,
    ACHIEVEMENTS,
    SHARE
}

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            Save365Theme {
                Save365App(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun Save365App(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val newlyUnlocked by viewModel.newlyUnlocked.collectAsStateWithLifecycle()
    val celebrationEvent by viewModel.celebrationEvent.collectAsStateWithLifecycle()
    val storageError by viewModel.storageError.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshToday()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
            viewModel.clearFeedback()
        }
    }

    if (!uiState.isReady) {
        Save365SplashScreen(reducedMotion = uiState.preferences.reducedMotion)
        return
    }

    if (!uiState.preferences.onboardingCompleted) {
        OnboardingScreen(
            reducedMotion = uiState.preferences.reducedMotion,
            onFinish = { selectedPlan, name, method, remindersEnabled, hour, minute ->
                viewModel.completeOnboarding(selectedPlan, name, method, remindersEnabled, hour, minute)
            }
        )
    } else {
        MainAppShell(
            uiState = uiState,
            snackbarHostState = snackbarHostState,
            viewModel = viewModel
        )
    }

    celebrationEvent?.let { event ->
        SavingCelebrationDialog(
            event = event,
            reducedMotion = uiState.preferences.reducedMotion,
            onDismiss = { viewModel.dismissCelebration() }
        )
    }

    if (celebrationEvent == null) newlyUnlocked?.let { achievement ->
        val modalEntrance = remember(achievement) { Animatable(if (uiState.preferences.reducedMotion) 1f else 0f) }
        LaunchedEffect(achievement) {
            if (!uiState.preferences.reducedMotion) {
                modalEntrance.animateTo(1f, MotionTokens.modalTween(false))
            }
        }
        Dialog(onDismissRequest = { viewModel.dismissUnlockedDialog() }) {
            EditorialCard(
                containerColor = CharcoalBg,
                borderColor = GlassEmeraldRim,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp),
                modifier = Modifier
                    .testTag("achievement_unlocked_dialog")
                    .graphicsLayer {
                        val s = 0.94f + 0.06f * modalEntrance.value
                        scaleX = s
                        scaleY = s
                        alpha = modalEntrance.value
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Save365ModalHeader(
                        eyebrow = "MILESTONE UNLOCKED",
                        eyebrowColor = EmeraldAccent,
                        onClose = { viewModel.dismissUnlockedDialog() },
                        closeTestTag = "achievement_dialog_close_button"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(FreshLimeTint)
                            .border(2.dp, FreshLime, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EmojiEvents,
                            contentDescription = "Achievement unlocked",
                            tint = FreshLime,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = achievement.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = achievement.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoftGrey,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    PrimaryActionButton(
                        text = "Continue",
                        onClick = { viewModel.dismissUnlockedDialog() },
                        reducedMotion = uiState.preferences.reducedMotion,
                        containerColor = LimeAccent,
                        contentColor = ObsidianBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("achievement_continue_button")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }

    storageError?.let { message ->
        val errEntrance = remember(message) { Animatable(if (uiState.preferences.reducedMotion) 1f else 0f) }
        LaunchedEffect(message) {
            if (!uiState.preferences.reducedMotion) {
                errEntrance.animateTo(1f, MotionTokens.modalTween(false))
            }
        }
        Dialog(onDismissRequest = { viewModel.dismissStorageError() }) {
            EditorialCard(
                containerColor = CharcoalBg,
                borderColor = SoftCoral.copy(alpha = 0.5f),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp),
                modifier = Modifier.graphicsLayer {
                    val s = 0.95f + 0.05f * errEntrance.value
                    scaleX = s
                    scaleY = s
                    alpha = errEntrance.value
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Save365ModalHeader(
                        eyebrow = "STORAGE NOTICE",
                        eyebrowColor = SoftCoral,
                        onClose = { viewModel.dismissStorageError() },
                        closeTestTag = "storage_recovery_close_button"
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Local Data Recovery",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoftGrey
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    PrimaryActionButton(
                        text = "Got It",
                        onClick = { viewModel.dismissStorageError() },
                        reducedMotion = uiState.preferences.reducedMotion,
                        containerColor = LimeAccent,
                        contentColor = ObsidianBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("storage_recovery_dismiss_button")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun MainAppShell(
    uiState: MainUiState,
    snackbarHostState: SnackbarHostState,
    viewModel: MainViewModel
) {
    val isPlan2 = uiState.activePlan == SavingPlan.PICK_ANY_NUMBER
    val defaultMonth = remember(uiState.snapshot.stats.phase, uiState.today) {
        when (uiState.snapshot.stats.phase) {
            ChallengePhase.PRE_CHALLENGE -> 1
            ChallengePhase.ACTIVE -> uiState.today.month
            ChallengePhase.POST_CHALLENGE -> 12
        }
    }

    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var secondary by rememberSaveable { mutableStateOf(SecondaryDestination.NONE) }
    var selectedCalendarMonth by rememberSaveable { mutableIntStateOf(defaultMonth) }
    var activeDaySheet by remember { mutableStateOf<ChallengeDay?>(null) }
    var plan2TargetDayOverride by remember { mutableStateOf<ChallengeDay?>(null) }

    val reducedMotion = uiState.preferences.reducedMotion
    val context = LocalContext.current

    // Hoisted per-tab scroll states so switching tabs never resets scroll position
    val homeListState = rememberLazyListState()
    val calendarListState = rememberLazyListState()
    val numbersListState = rememberLazyListState()
    val journeyListState = rememberLazyListState()
    val settingsListState = rememberLazyListState()

    fun tabLabel(tab: MainTab): String = when (tab) {
        MainTab.HOME -> "Home"
        MainTab.PLAN_PRIMARY -> if (isPlan2) "Numbers" else "Calendar"
        MainTab.JOURNEY -> "Journey"
        MainTab.SETTINGS -> "Settings"
    }

    fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
        MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        MainTab.PLAN_PRIMARY -> if (isPlan2) {
            if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
        } else {
            if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
        }
        MainTab.JOURNEY -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
        MainTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    }

    LiquidGlassBackdrop {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        val lower = data.visuals.message.lowercase()
                        val isError = lower.contains("failed") || lower.contains("error") ||
                            lower.contains("could not") || lower.contains("denied") || lower.contains("invalid")
                        val isSuccess = lower.contains("saved") || lower.contains("restored") ||
                            lower.contains("exported") || lower.contains("confirmed") || lower.contains("updated")
                        val rimColor = if (isError) SoftCoral.copy(alpha = 0.55f) else GlassEmeraldRim
                        val accentTint = when {
                            isError -> SoftCoral
                            isSuccess -> LimeAccent
                            else -> EmeraldAccent
                        }
                        val icon = when {
                            isError -> Icons.Outlined.ErrorOutline
                            isSuccess -> Icons.Outlined.CheckCircle
                            else -> Icons.Outlined.Info
                        }
                        Snackbar(
                            containerColor = CharcoalBg,
                            contentColor = InkWhite,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .padding(bottom = 10.dp)
                                .border(1.dp, rimColor, RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = accentTint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = data.visuals.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkWhite
                                )
                            }
                        }
                    }
                },
                bottomBar = {
                    if (!useRail && secondary == SecondaryDestination.NONE) {
                        Save365BottomBar(
                            currentTab = currentTab,
                            isPlan2 = isPlan2,
                            reducedMotion = reducedMotion,
                            onSelectTab = { tab ->
                                if (secondary != SecondaryDestination.NONE || currentTab != tab) {
                                    secondary = SecondaryDestination.NONE
                                    currentTab = tab
                                }
                            },
                            tabLabel = ::tabLabel,
                            tabIcon = ::tabIcon
                        )
                    }
                }
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = GlassNavBg,
                            modifier = Modifier.fillMaxHeight(),
                            header = {
                                Spacer(modifier = Modifier.height(14.dp))
                                Save365LogoMark(size = 44.dp, variant = LogoVariant.ON_DARK)
                                Spacer(modifier = Modifier.height(18.dp))
                            }
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab && secondary == SecondaryDestination.NONE
                                val label = tabLabel(tab)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (secondary != SecondaryDestination.NONE || currentTab != tab) {
                                            secondary = SecondaryDestination.NONE
                                            currentTab = tab
                                        }
                                    },
                                    icon = { Icon(tabIcon(tab, selected), contentDescription = label, modifier = Modifier.size(25.dp)) },
                                    label = { Text(label, style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.sp)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = LimeAccent,
                                        selectedTextColor = InkWhite,
                                        unselectedIconColor = InkSoftGrey,
                                        unselectedTextColor = InkSoftGrey,
                                        indicatorColor = EmeraldSoftTint
                                    )
                                )
                            }
                        }
                        VerticalDivider(thickness = 1.dp, color = GlassBorder)
                    }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    val destinationKey = if (secondary != SecondaryDestination.NONE) secondary else currentTab
                    AnimatedContent(
                        targetState = destinationKey,
                        transitionSpec = { MotionTokens.tabTransition(reducedMotion) },
                        label = "main_nav_transition"
                    ) { dest ->
                        when (dest) {
                            SecondaryDestination.INSIGHTS -> InsightsScreen(
                                uiState = uiState,
                                onBack = { secondary = SecondaryDestination.NONE }
                            )
                            SecondaryDestination.ACHIEVEMENTS -> AchievementsScreen(
                                uiState = uiState,
                                onBack = { secondary = SecondaryDestination.NONE }
                            )
                            SecondaryDestination.SHARE -> ShareScreen(
                                uiState = uiState,
                                onFeedback = { viewModel.showFeedback(it) },
                                onBack = { secondary = SecondaryDestination.NONE }
                            )
                            MainTab.HOME -> HomeScreen(
                                uiState = uiState,
                                onMarkTodaySaved = { day -> viewModel.markDaySaved(day) },
                                onUndoDay = { day -> viewModel.undoDay(day) },
                                onUndoPlan2Pick = { rec -> viewModel.undoPlan2Pick(rec) },
                                onOpenDayDetail = { day -> activeDaySheet = day },
                                onNavigatePrimaryTab = { month ->
                                    selectedCalendarMonth = month.coerceIn(1, 12)
                                    plan2TargetDayOverride = null
                                    currentTab = MainTab.PLAN_PRIMARY
                                },
                                onNavigateJourney = { currentTab = MainTab.JOURNEY },
                                onNavigateInsights = { secondary = SecondaryDestination.INSIGHTS },
                                onNavigateAchievements = { secondary = SecondaryDestination.ACHIEVEMENTS },
                                onNavigateShare = { secondary = SecondaryDestination.SHARE },
                                onNavigateSettings = { currentTab = MainTab.SETTINGS },
                                onDismissGuide = { viewModel.dismissFirstTimeGuide() },
                                listState = homeListState
                            )
                            MainTab.PLAN_PRIMARY -> if (isPlan2) {
                                PickNumberScreen(
                                    uiState = uiState,
                                    targetDayOverride = plan2TargetDayOverride,
                                    onClearTargetDayOverride = { plan2TargetDayOverride = null },
                                    onConfirmPick = viewModel::savePlan2Pick,
                                    onReplacePick = viewModel::replacePlan2Pick,
                                    onUpdatePickDetails = viewModel::updatePlan2Details,
                                    onUndoPick = viewModel::undoPlan2Pick,
                                    listState = numbersListState
                                )
                            } else {
                                CalendarScreen(
                                    uiState = uiState,
                                    selectedMonth = selectedCalendarMonth,
                                    onSelectMonth = { selectedCalendarMonth = it.coerceIn(1, 12) },
                                    onDayClick = { day -> activeDaySheet = day },
                                    listState = calendarListState
                                )
                            }
                            MainTab.JOURNEY -> JourneyScreen(
                                uiState = uiState,
                                onOpenInsights = { secondary = SecondaryDestination.INSIGHTS },
                                onOpenAchievements = { secondary = SecondaryDestination.ACHIEVEMENTS },
                                onOpenShare = { secondary = SecondaryDestination.SHARE },
                                onOpenDayDetail = { day -> activeDaySheet = day },
                                onJumpToCalendarMonth = { month ->
                                    selectedCalendarMonth = month.coerceIn(1, 12)
                                    currentTab = MainTab.PLAN_PRIMARY
                                },
                                onPickForPastDay = { day ->
                                    plan2TargetDayOverride = day
                                    currentTab = MainTab.PLAN_PRIMARY
                                },
                                listState = journeyListState
                            )
                            MainTab.SETTINGS -> SettingsScreen(
                                uiState = uiState,
                                onUpdateName = viewModel::updateDisplayName,
                                onUpdateMethod = viewModel::updateSavingMethod,
                                onUpdateReminders = viewModel::updateReminders,
                                onUpdateMilestoneAlerts = viewModel::updateMilestoneAlerts,
                                onUpdateCompletionAlert = viewModel::updateCompletionAlert,
                                onUpdateReducedMotion = viewModel::updateReducedMotion,
                                onExportJson = viewModel::generateBackupJson,
                                onImportJson = viewModel::importBackupJson,
                                onExportPdf = viewModel::exportPdfReport,
                                onResetChallenge = viewModel::resetActivePlanChallenge,
                                onClearAllData = { viewModel.clearAllData(context) },
                                onSwitchPlan = { newPlan ->
                                    plan2TargetDayOverride = null
                                    viewModel.switchSavingPlan(newPlan)
                                    currentTab = MainTab.HOME
                                },
                                onFeedback = viewModel::showFeedback,
                                listState = settingsListState
                            )
                        }
                    }
                }
            }
        }
    }
    }

    if (!isPlan2) {
        activeDaySheet?.let { day ->
            DayDetailBottomSheet(
                day = day,
                today = uiState.today,
                existingRecord = uiState.plan1RecordsByKey[day.dateKey],
                defaultMethod = uiState.preferences.savingMethod,
                reducedMotion = reducedMotion,
                onDismiss = { activeDaySheet = null },
                onMarkSaved = { d, method, note -> viewModel.markDaySaved(d, method, note) },
                onUpdateEntry = { key, method, note -> viewModel.updateSavedEntry(key, method, note) },
                onUndo = { d -> viewModel.undoDay(d) }
            )
        }
    }
}

@Composable
private fun Save365BottomBar(
    currentTab: MainTab,
    isPlan2: Boolean,
    reducedMotion: Boolean,
    onSelectTab: (MainTab) -> Unit,
    tabLabel: (MainTab) -> String,
    tabIcon: (MainTab, Boolean) -> androidx.compose.ui.graphics.vector.ImageVector
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(GlassNavBg)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(thickness = 1.dp, color = GlassBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val label = tabLabel(tab)
                val iconTint by animateColorAsState(
                    targetValue = if (selected) LimeAccent else InkSoftGrey,
                    animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.FAST_MS, easing = MotionTokens.StandardEasing),
                    label = "nav_icon_${tab.name}"
                )
                val textTint by animateColorAsState(
                    targetValue = if (selected) InkWhite else InkSoftGrey,
                    animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.FAST_MS, easing = MotionTokens.StandardEasing),
                    label = "nav_text_${tab.name}"
                )
                val pillProgress by animateFloatAsState(
                    targetValue = if (selected) 1f else 0f,
                    animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.TAB_MS, easing = MotionTokens.StandardEasing),
                    label = "nav_pill_${tab.name}"
                )

                val navInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag(tab.testTag)
                        .pressableFeedback(
                            interactionSource = navInteraction,
                            reducedMotion = reducedMotion,
                            pressedScale = MotionTokens.PRESS_SCALE_NAV,
                            pressedAlpha = 0.85f
                        )
                        .clickable(
                            interactionSource = navInteraction,
                            indication = ripple(bounded = false, radius = 38.dp, color = EmeraldAccent),
                            onClick = {
                                if (!selected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(tab)
                                }
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(34.dp)
                                .width(56.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(34.dp)
                                    .graphicsLayer {
                                        scaleX = 0.65f + 0.35f * pillProgress
                                        alpha = pillProgress
                                    }
                                    .clip(CircleShape)
                                    .background(EmeraldSoftTint)
                                    .border(1.dp, GlassEmeraldRim, CircleShape)
                            )
                            Icon(
                                imageVector = tabIcon(tab, selected),
                                contentDescription = label,
                                tint = iconTint,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                letterSpacing = 0.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = textTint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

