package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
import com.example.ui.components.LogoVariant
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.Save365LogoMark
import com.example.ui.components.SavingCelebrationDialog
import com.example.ui.theme.MotionTokens
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.JourneyScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PickNumberScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShareScreen
import com.example.ui.theme.DarkTeal
import com.example.ui.theme.DeepForest
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshLimeTint
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Save365Theme
import com.example.ui.theme.SoftAquaTint
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.WarmIvory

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
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmIvory),
            contentAlignment = Alignment.Center
        ) {
            Save365LogoMark(size = 56.dp, variant = LogoVariant.COMPACT_ICON)
        }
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
        Dialog(onDismissRequest = { viewModel.dismissUnlockedDialog() }) {
            EditorialCard(contentPadding = PaddingValues(24.dp)) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(FreshLimeTint)
                            .border(2.dp, FreshLime, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EmojiEvents,
                            contentDescription = "Achievement unlocked",
                            tint = DeepForest,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("MILESTONE UNLOCKED", style = MaterialTheme.typography.labelSmall, color = DarkTeal)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = achievement.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepForest,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = achievement.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGrey,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    PrimaryActionButton(
                        text = "Continue",
                        onClick = { viewModel.dismissUnlockedDialog() },
                        reducedMotion = uiState.preferences.reducedMotion,
                        containerColor = DarkTeal,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    storageError?.let { message ->
        Dialog(onDismissRequest = { viewModel.dismissStorageError() }) {
            EditorialCard(contentPadding = PaddingValues(24.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "STORAGE NOTICE",
                        style = MaterialTheme.typography.labelSmall,
                        color = DarkTeal
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Local Data Recovery",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepForest
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGrey
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    PrimaryActionButton(
                        text = "Got It",
                        onClick = { viewModel.dismissStorageError() },
                        reducedMotion = uiState.preferences.reducedMotion,
                        containerColor = DeepForest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("storage_recovery_dismiss_button")
                    )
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvory)
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = WarmIvory,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = DeepForest,
                        contentColor = WarmIvory,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            },
            bottomBar = {
                if (!useRail && secondary == SecondaryDestination.NONE) {
                    Save365BottomBar(
                        currentTab = currentTab,
                        isPlan2 = isPlan2,
                        reducedMotion = reducedMotion,
                        onSelectTab = { tab ->
                            secondary = SecondaryDestination.NONE
                            currentTab = tab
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
                        containerColor = PureWhite,
                        modifier = Modifier.fillMaxHeight(),
                        header = {
                            Spacer(modifier = Modifier.height(12.dp))
                            Save365LogoMark(size = 40.dp, variant = LogoVariant.COMPACT_ICON)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab && secondary == SecondaryDestination.NONE
                            val label = tabLabel(tab)
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    secondary = SecondaryDestination.NONE
                                    currentTab = tab
                                },
                                icon = { Icon(tabIcon(tab, selected), contentDescription = label) },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DarkTeal,
                                    selectedTextColor = DeepForest,
                                    unselectedIconColor = MutedGrey,
                                    unselectedTextColor = MutedGrey,
                                    indicatorColor = SoftAquaTint
                                )
                            )
                        }
                    }
                    VerticalDivider(thickness = 1.dp, color = SoftBorder)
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
                                onNavigateSettings = { currentTab = MainTab.SETTINGS }
                            )
                            MainTab.PLAN_PRIMARY -> if (isPlan2) {
                                PickNumberScreen(
                                    uiState = uiState,
                                    targetDayOverride = plan2TargetDayOverride,
                                    onClearTargetDayOverride = { plan2TargetDayOverride = null },
                                    onConfirmPick = viewModel::savePlan2Pick,
                                    onReplacePick = viewModel::replacePlan2Pick,
                                    onUpdatePickDetails = viewModel::updatePlan2Details,
                                    onUndoPick = viewModel::undoPlan2Pick
                                )
                            } else {
                                CalendarScreen(
                                    uiState = uiState,
                                    selectedMonth = selectedCalendarMonth,
                                    onSelectMonth = { selectedCalendarMonth = it.coerceIn(1, 12) },
                                    onDayClick = { day -> activeDaySheet = day }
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
                                }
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
                                onFeedback = viewModel::showFeedback
                            )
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
    // Re-keyed cleanly by isPlan2 so tab label flips smoothly between Calendar and Numbers
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(WarmIvory)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(thickness = 1.dp, color = SoftBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val label = tabLabel(tab)
                val iconTint by animateColorAsState(
                    targetValue = if (selected) DeepForest else MutedGrey,
                    animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.FAST_MS, easing = MotionTokens.StandardEasing),
                    label = "nav_icon_${tab.name}"
                )
                val textTint by animateColorAsState(
                    targetValue = if (selected) DeepForest else MutedGrey,
                    animationSpec = if (reducedMotion) tween(0) else tween(MotionTokens.FAST_MS, easing = MotionTokens.StandardEasing),
                    label = "nav_text_${tab.name}"
                )
                val indicatorW by animateDpAsState(
                    targetValue = if (selected) 20.dp else 0.dp,
                    animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow),
                    label = "nav_bar_${tab.name}"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag(tab.testTag)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 32.dp, color = DarkTeal),
                            onClick = { onSelectTab(tab) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(2.5.dp)
                                .width(indicatorW)
                                .clip(CircleShape)
                                .background(DarkTeal)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Icon(
                            imageVector = tabIcon(tab, selected),
                            contentDescription = label,
                            tint = iconTint,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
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

