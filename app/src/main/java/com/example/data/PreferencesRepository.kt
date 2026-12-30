package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.domain.AppPreferences
import com.example.domain.SavingMethod
import com.example.domain.SavingPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("save365_prefs", Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(readPrefsSafe())
    val preferences: StateFlow<AppPreferences> = _preferences.asStateFlow()

    var hadReadError: Boolean = false
        private set

    private fun readPrefsSafe(): AppPreferences = try {
        hadReadError = false
        AppPreferences(
            onboardingCompleted = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false),
            selectedPlan = SavingPlan.fromId(prefs.getString(KEY_SELECTED_PLAN, SavingPlan.REVERSE_DAILY.id)),
            displayName = prefs.getString(KEY_DISPLAY_NAME, "").orEmpty().take(40),
            savingMethod = SavingMethod.fromId(prefs.getString(KEY_SAVING_METHOD, SavingMethod.BANK_UPI.id)),
            remindersEnabled = prefs.getBoolean(KEY_REMINDERS_ENABLED, false),
            reminderHour = prefs.getInt(KEY_REMINDER_HOUR, 20).coerceIn(0, 23),
            reminderMinute = prefs.getInt(KEY_REMINDER_MINUTE, 0).coerceIn(0, 59),
            milestoneAlertsEnabled = prefs.getBoolean(KEY_MILESTONE_ALERTS, true),
            completionAlertEnabled = prefs.getBoolean(KEY_COMPLETION_ALERT, true),
            reducedMotion = prefs.getBoolean(KEY_REDUCED_MOTION, false),
            guideDismissed = prefs.getBoolean(KEY_GUIDE_DISMISSED, false)
        )
    } catch (e: Exception) {
        hadReadError = true
        AppPreferences()
    }

    fun update(transform: (AppPreferences) -> AppPreferences): Boolean {
        val rawNext = transform(_preferences.value)
        val next = rawNext.copy(
            displayName = rawNext.displayName.trim().take(40),
            reminderHour = rawNext.reminderHour.coerceIn(0, 23),
            reminderMinute = rawNext.reminderMinute.coerceIn(0, 59)
        )
        return try {
            prefs.edit {
                putBoolean(KEY_ONBOARDING_COMPLETED, next.onboardingCompleted)
                putString(KEY_SELECTED_PLAN, next.selectedPlan.id)
                putString(KEY_DISPLAY_NAME, next.displayName)
                putString(KEY_SAVING_METHOD, next.savingMethod.id)
                putBoolean(KEY_REMINDERS_ENABLED, next.remindersEnabled)
                putInt(KEY_REMINDER_HOUR, next.reminderHour)
                putInt(KEY_REMINDER_MINUTE, next.reminderMinute)
                putBoolean(KEY_MILESTONE_ALERTS, next.milestoneAlertsEnabled)
                putBoolean(KEY_COMPLETION_ALERT, next.completionAlertEnabled)
                putBoolean(KEY_REDUCED_MOTION, next.reducedMotion)
                putBoolean(KEY_GUIDE_DISMISSED, next.guideDismissed)
            }
            _preferences.value = next
            true
        } catch (e: Exception) {
            false
        }
    }

    fun resetAll() {
        try {
            prefs.edit { clear() }
        } catch (_: Exception) {
            // Best-effort clear; fall through to in-memory reset
        }
        hadReadError = false
        _preferences.value = AppPreferences()
    }

    companion object {
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_SELECTED_PLAN = "selected_plan"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_SAVING_METHOD = "saving_method"
        private const val KEY_REMINDERS_ENABLED = "reminders_enabled"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
        private const val KEY_MILESTONE_ALERTS = "milestone_alerts"
        private const val KEY_COMPLETION_ALERT = "completion_alert"
        private const val KEY_REDUCED_MOTION = "reduced_motion"
        private const val KEY_GUIDE_DISMISSED = "guide_dismissed"
    }
}
