package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.data.AppDatabase
import com.example.data.ImportResult
import com.example.data.PdfReportExporter
import com.example.data.Plan2RecordEntity
import com.example.data.Plan2SaveResult
import com.example.data.PreferencesRepository
import com.example.data.SavingsRecordEntity
import com.example.data.SavingsRepository
import com.example.domain.AchievementId
import com.example.domain.AnalyticsSnapshot
import com.example.domain.AppPreferences
import com.example.domain.ChallengeCalendar
import com.example.domain.ChallengeDay
import com.example.domain.SavingMethod
import com.example.domain.SavingPlan
import com.example.domain.SimpleDate
import com.example.domain.StatsCalculator
import com.example.notifications.ReminderReceiver
import com.example.notifications.ReminderScheduler
import com.example.ui.components.SavingCelebrationEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream

data class MainUiState(
    val isReady: Boolean = false,
    val preferences: AppPreferences = AppPreferences(),
    val today: SimpleDate = ChallengeCalendar.todayLocal(),
    val plan1RecordsByKey: Map<String, SavingsRecordEntity> = emptyMap(),
    val plan1Records: List<SavingsRecordEntity> = emptyList(),
    val plan2RecordsByKey: Map<String, Plan2RecordEntity> = emptyMap(),
    val plan2RecordsByNumber: Map<Int, Plan2RecordEntity> = emptyMap(),
    val plan2Records: List<Plan2RecordEntity> = emptyList(),
    val snapshot: AnalyticsSnapshot = StatsCalculator.calculate(emptyList(), emptyMap(), ChallengeCalendar.todayLocal())
) {
    val activePlan: SavingPlan get() = preferences.selectedPlan
    val recordsByKey: Map<String, SavingsRecordEntity> get() = plan1RecordsByKey
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val preferencesRepository = PreferencesRepository(application)
    private val repository = SavingsRepository(
        savingsDao = database.savingsDao(),
        plan2Dao = database.plan2Dao(),
        achievementUnlockDao = database.achievementUnlockDao(),
        plan2AchievementUnlockDao = database.plan2AchievementUnlockDao(),
        preferencesRepository = preferencesRepository,
        runInTransaction = { block -> database.withTransaction { block() } }
    )

    private val _today = MutableStateFlow(ChallengeCalendar.todayLocal())
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _newlyUnlocked = MutableStateFlow<AchievementId?>(null)
    val newlyUnlocked: StateFlow<AchievementId?> = _newlyUnlocked.asStateFlow()

    private val _celebrationEvent = MutableStateFlow<SavingCelebrationEvent?>(null)
    val celebrationEvent: StateFlow<SavingCelebrationEvent?> = _celebrationEvent.asStateFlow()

    private val _storageError = MutableStateFlow<String?>(
        if (repository.preferencesHadReadError) {
            "Some saved preferences could not be read and were safely reset to defaults. Your savings records were not deleted."
        } else null
    )
    val storageError: StateFlow<String?> = _storageError.asStateFlow()

    private data class RawDataBundle(
        val p1Records: List<SavingsRecordEntity>,
        val p2Records: List<Plan2RecordEntity>,
        val p1Unlocks: Map<String, Long>,
        val p2Unlocks: Map<String, Long>
    )

    private val rawDataFlow = combine(
        repository.plan1RecordsFlow,
        repository.plan2RecordsFlow,
        repository.plan1UnlocksFlow,
        repository.plan2UnlocksFlow
    ) { p1, p2, u1, u2 ->
        RawDataBundle(
            p1Records = p1,
            p2Records = p2,
            p1Unlocks = u1.associate { it.id to it.unlockedAtMillis },
            p2Unlocks = u2.associate { it.id to it.unlockedAtMillis }
        )
    }

    val uiState: StateFlow<MainUiState> = combine(
        rawDataFlow,
        repository.preferencesFlow,
        _today
    ) { data, prefs, today ->
        val snapshot = when (prefs.selectedPlan) {
            SavingPlan.REVERSE_DAILY -> StatsCalculator.calculate(data.p1Records, data.p1Unlocks, today)
            SavingPlan.PICK_ANY_NUMBER -> StatsCalculator.calculatePlan2(data.p2Records, data.p2Unlocks, today)
        }
        MainUiState(
            isReady = true,
            preferences = prefs,
            today = today,
            plan1RecordsByKey = data.p1Records.associateBy { it.dateKey },
            plan1Records = data.p1Records,
            plan2RecordsByKey = data.p2Records.associateBy { it.dateKey },
            plan2RecordsByNumber = data.p2Records.associateBy { it.selectedNumber },
            plan2Records = data.p2Records,
            snapshot = snapshot
        )
    }.catch {
        _storageError.value = "Local storage encountered a read error. Please restart the app or restore from a JSON backup."
        emit(
            MainUiState(
                isReady = true,
                preferences = preferencesRepository.preferences.value,
                today = _today.value
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MainUiState(
            isReady = false,
            preferences = preferencesRepository.preferences.value,
            today = _today.value
        )
    )

    fun refreshToday() {
        val current = ChallengeCalendar.todayLocal()
        if (current != _today.value) _today.value = current
    }

    fun clearFeedback() { _feedbackMessage.value = null }
    fun showFeedback(message: String) { _feedbackMessage.value = message }
    fun dismissUnlockedDialog() { _newlyUnlocked.value = null }
    fun dismissCelebration() { _celebrationEvent.value = null }
    fun dismissStorageError() { _storageError.value = null }

    fun completeOnboarding(
        selectedPlan: SavingPlan,
        displayName: String,
        savingMethod: SavingMethod,
        remindersEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        repository.updatePreferences { current ->
            current.copy(
                onboardingCompleted = true,
                selectedPlan = selectedPlan,
                displayName = displayName.trim().take(40),
                savingMethod = savingMethod,
                remindersEnabled = remindersEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute
            )
        }
        val app = getApplication<Application>()
        if (remindersEnabled && ReminderReceiver.hasNotificationPermission(app)) {
            ReminderScheduler.scheduleDailyReminder(app, reminderHour, reminderMinute)
        } else {
            ReminderScheduler.cancelDailyReminder(app)
        }
    }

    fun switchSavingPlan(newPlan: SavingPlan) {
        if (newPlan == uiState.value.activePlan) return
        repository.updatePreferences { it.copy(selectedPlan = newPlan) }
        _feedbackMessage.value = "Switched to ${newPlan.numberLabel}: ${newPlan.title}."
    }

    // -------------------------------------------------------------------------
    // PLAN 01 ACTIONS
    // -------------------------------------------------------------------------
    fun markDaySaved(
        day: ChallengeDay,
        method: SavingMethod = uiState.value.preferences.savingMethod,
        note: String = ""
    ) {
        val today = ChallengeCalendar.todayLocal()
        if (!ChallengeCalendar.isEligibleToComplete(day, today)) {
            _feedbackMessage.value = "Future dates cannot be marked as saved."
            return
        }
        val alreadySaved = uiState.value.plan1RecordsByKey.containsKey(day.dateKey)
        val prevStats = uiState.value.snapshot.stats
        viewModelScope.launch {
            try {
                val unlocked = repository.markDaySaved(day, method, note)
                _feedbackMessage.value = "Saved ${ChallengeCalendar.formatInr(day.amount)} for ${day.date.toShortLabel()}"
                if (!alreadySaved) {
                    val updatedTotal = (prevStats.totalSaved + day.amount).coerceAtMost(ChallengeCalendar.TOTAL_TARGET)
                    val updatedDays = (prevStats.completedDays + 1).coerceAtMost(ChallengeCalendar.TOTAL_DAYS)
                    val frac = (updatedTotal.toFloat() / ChallengeCalendar.TOTAL_TARGET.toFloat()).coerceIn(0f, 1f)
                    _celebrationEvent.value = SavingCelebrationEvent(
                        id = System.nanoTime(),
                        savedAmount = day.amount,
                        dayLabel = "Day ${day.dayOfYear} · ${day.date.toShortLabel()}",
                        updatedTotalSaved = updatedTotal,
                        updatedPercent = frac * 100f,
                        updatedFraction = frac,
                        completedDays = updatedDays
                    )
                }
                handleNewAchievements(unlocked)
            } catch (e: Exception) {
                _storageError.value = "Could not save this entry because local storage is full or unavailable. Free up space and try again."
            }
        }
    }

    fun updateSavedEntry(dateKey: String, method: SavingMethod, note: String) {
        viewModelScope.launch {
            try {
                repository.updateEntryDetails(dateKey, method, note)
                _feedbackMessage.value = "Entry updated."
            } catch (e: Exception) {
                _feedbackMessage.value = "Could not update entry — local storage unavailable."
            }
        }
    }

    fun undoDay(day: ChallengeDay) {
        viewModelScope.launch {
            try {
                repository.undoDay(day.dateKey)
                _feedbackMessage.value = "Removed saving for ${day.date.toShortLabel()}"
            } catch (e: Exception) {
                _feedbackMessage.value = "Could not remove entry — local storage unavailable."
            }
        }
    }

    // -------------------------------------------------------------------------
    // PLAN 02 ACTIONS
    // -------------------------------------------------------------------------
    fun savePlan2Pick(
        day: ChallengeDay,
        selectedNumber: Int,
        method: SavingMethod = uiState.value.preferences.savingMethod,
        note: String = ""
    ) {
        val prevStats = uiState.value.snapshot.stats
        viewModelScope.launch {
            try {
                when (val res = repository.savePlan2Pick(day, selectedNumber, method, note)) {
                    is Plan2SaveResult.Success -> {
                        _feedbackMessage.value = "Saved ${ChallengeCalendar.formatInr(selectedNumber)} on Day ${day.dayOfYear}"
                        val updatedTotal = (prevStats.totalSaved + selectedNumber).coerceAtMost(ChallengeCalendar.TOTAL_TARGET)
                        val updatedDays = (prevStats.completedDays + 1).coerceAtMost(ChallengeCalendar.TOTAL_DAYS)
                        val frac = (updatedTotal.toFloat() / ChallengeCalendar.TOTAL_TARGET.toFloat()).coerceIn(0f, 1f)
                        _celebrationEvent.value = SavingCelebrationEvent(
                            id = System.nanoTime(),
                            savedAmount = selectedNumber,
                            dayLabel = "Day ${day.dayOfYear} · ${day.date.toShortLabel()}",
                            updatedTotalSaved = updatedTotal,
                            updatedPercent = frac * 100f,
                            updatedFraction = frac,
                            completedDays = updatedDays
                        )
                        handleNewAchievements(res.newlyUnlocked)
                    }
                    is Plan2SaveResult.Error -> _feedbackMessage.value = res.message
                }
            } catch (e: Exception) {
                _storageError.value = "Could not save ₹$selectedNumber because local storage is full or unavailable."
            }
        }
    }

    fun replacePlan2Pick(
        dateKey: String,
        newNumber: Int,
        method: SavingMethod,
        note: String
    ) {
        viewModelScope.launch {
            try {
                when (val res = repository.replacePlan2Pick(dateKey, newNumber, method, note)) {
                    is Plan2SaveResult.Success -> _feedbackMessage.value = "Updated selection to ${ChallengeCalendar.formatInr(newNumber)}"
                    is Plan2SaveResult.Error -> _feedbackMessage.value = res.message
                }
            } catch (e: Exception) {
                _feedbackMessage.value = "Could not update selection — local storage unavailable."
            }
        }
    }

    fun updatePlan2Details(dateKey: String, method: SavingMethod, note: String) {
        viewModelScope.launch {
            try {
                repository.updatePlan2Details(dateKey, method, note)
                _feedbackMessage.value = "Selection note updated."
            } catch (e: Exception) {
                _feedbackMessage.value = "Could not update note — local storage unavailable."
            }
        }
    }

    fun undoPlan2Pick(record: Plan2RecordEntity) {
        viewModelScope.launch {
            try {
                repository.undoPlan2Pick(record.dateKey)
                _feedbackMessage.value = "Released ${ChallengeCalendar.formatInr(record.selectedNumber)} back to available pool"
            } catch (e: Exception) {
                _feedbackMessage.value = "Could not undo pick — local storage unavailable."
            }
        }
    }

    private fun handleNewAchievements(unlocked: List<AchievementId>) {
        if (unlocked.isEmpty()) return
        val highlight = unlocked.last()
        _newlyUnlocked.value = highlight
        val prefs = uiState.value.preferences
        val app = getApplication<Application>()
        if (highlight == AchievementId.FINISHER_365 && prefs.completionAlertEnabled) {
            ReminderReceiver.postMilestoneNotification(
                app,
                "2027 Challenge Complete!",
                "You completed all 365 days and saved ₹66,795."
            )
        } else if (prefs.milestoneAlertsEnabled) {
            ReminderReceiver.postMilestoneNotification(
                app,
                "Milestone Unlocked: ${highlight.title}",
                highlight.description
            )
        }
    }

    // -------------------------------------------------------------------------
    // PREFERENCES, BACKUP, PDF & RESET
    // -------------------------------------------------------------------------
    fun updateDisplayName(name: String) {
        repository.updatePreferences { it.copy(displayName = name.trim().take(40)) }
        _feedbackMessage.value = "Display name updated."
    }

    fun updateSavingMethod(method: SavingMethod) {
        repository.updatePreferences { it.copy(savingMethod = method) }
        _feedbackMessage.value = "Saving method changed to ${method.title}."
    }

    fun updateReminders(enabled: Boolean, hour: Int, minute: Int) {
        val app = getApplication<Application>()
        repository.updatePreferences {
            it.copy(
                remindersEnabled = enabled,
                reminderHour = hour.coerceIn(0, 23),
                reminderMinute = minute.coerceIn(0, 59)
            )
        }
        if (enabled && ReminderReceiver.hasNotificationPermission(app)) {
            ReminderScheduler.scheduleDailyReminder(app, hour, minute)
            _feedbackMessage.value = "Daily reminder set."
        } else {
            ReminderScheduler.cancelDailyReminder(app)
            if (!enabled) _feedbackMessage.value = "Daily reminder turned off."
        }
    }

    fun updateMilestoneAlerts(enabled: Boolean) {
        repository.updatePreferences { it.copy(milestoneAlertsEnabled = enabled) }
    }

    fun updateCompletionAlert(enabled: Boolean) {
        repository.updatePreferences { it.copy(completionAlertEnabled = enabled) }
    }

    fun updateReducedMotion(enabled: Boolean) {
        repository.updatePreferences { it.copy(reducedMotion = enabled) }
    }

    fun dismissFirstTimeGuide() {
        repository.updatePreferences { it.copy(guideDismissed = true) }
    }

    suspend fun generateBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            when (val result = repository.importBackupJson(rawJson)) {
                is ImportResult.Success -> {
                    val prefs = preferencesRepository.preferences.value
                    val app = getApplication<Application>()
                    if (prefs.remindersEnabled && ReminderReceiver.hasNotificationPermission(app)) {
                        ReminderScheduler.scheduleDailyReminder(app, prefs.reminderHour, prefs.reminderMinute)
                    }
                    _feedbackMessage.value = "Restored (Plan 1: ${result.plan1Count}, Plan 2: ${result.plan2Count})."
                }
                is ImportResult.Error -> _feedbackMessage.value = result.message
            }
        }
    }

    suspend fun exportPdfReport(outputStream: OutputStream): Boolean = withContext(Dispatchers.IO) {
        try {
            val state = uiState.value
            PdfReportExporter.writeReport(
                outputStream = outputStream,
                displayName = state.preferences.displayName,
                plan = state.activePlan,
                savingMethod = state.preferences.savingMethod,
                snapshot = state.snapshot,
                plan1Records = state.plan1Records,
                plan2Records = state.plan2Records
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    fun resetActivePlanChallenge() {
        val plan = uiState.value.activePlan
        viewModelScope.launch {
            try {
                repository.resetActivePlanChallenge(plan)
                _feedbackMessage.value = "${plan.title} progress has been reset."
            } catch (e: Exception) {
                _storageError.value = "Could not reset progress — local storage is currently unavailable."
            }
        }
    }

    fun clearAllData(context: Context) {
        viewModelScope.launch {
            try {
                ReminderScheduler.cancelDailyReminder(context)
                repository.clearAllData()
                _storageError.value = null
                _feedbackMessage.value = "All local data cleared."
            } catch (e: Exception) {
                _storageError.value = "Could not clear all local data. Try clearing app storage from Android Settings."
            }
        }
    }
}
