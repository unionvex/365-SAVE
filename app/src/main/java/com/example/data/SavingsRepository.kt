package com.example.data

import com.example.domain.AchievementId
import com.example.domain.AppPreferences
import com.example.domain.ChallengeCalendar
import com.example.domain.ChallengeDay
import com.example.domain.SavingMethod
import com.example.domain.SavingPlan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

sealed interface ImportResult {
    data class Success(val plan1Count: Int, val plan2Count: Int) : ImportResult
    data class Error(val message: String) : ImportResult
}

sealed interface Plan2SaveResult {
    data class Success(val newlyUnlocked: List<AchievementId>) : Plan2SaveResult
    data class Error(val message: String) : Plan2SaveResult
}

class SavingsRepository(
    private val savingsDao: SavingsDao,
    private val plan2Dao: Plan2Dao,
    private val achievementUnlockDao: AchievementUnlockDao,
    private val plan2AchievementUnlockDao: Plan2AchievementUnlockDao,
    private val preferencesRepository: PreferencesRepository,
    private val runInTransaction: suspend (suspend () -> Unit) -> Unit = { block -> block() }
) {
    val plan1RecordsFlow: Flow<List<SavingsRecordEntity>> = savingsDao.observeAll()
    val plan2RecordsFlow: Flow<List<Plan2RecordEntity>> = plan2Dao.observeAll()
    val plan1UnlocksFlow: Flow<List<AchievementUnlockEntity>> = achievementUnlockDao.observeAll()
    val plan2UnlocksFlow: Flow<List<Plan2AchievementUnlockEntity>> = plan2AchievementUnlockDao.observeAll()
    val preferencesFlow: StateFlow<AppPreferences> = preferencesRepository.preferences

    fun updatePreferences(transform: (AppPreferences) -> AppPreferences): Boolean =
        preferencesRepository.update(transform)

    val preferencesHadReadError: Boolean
        get() = preferencesRepository.hadReadError

    private fun sanitizeText(input: String, maxLen: Int): String =
        input
            .replace(Regex("[\\u0000-\\u001F\\u007F\\u202A-\\u202E\\u2066-\\u2069]"), "")
            .trim()
            .take(maxLen)

    // -------------------------------------------------------------------------
    // PLAN 01 — REVERSE DAILY SAVING
    // -------------------------------------------------------------------------
    suspend fun markDaySaved(
        day: ChallengeDay,
        method: SavingMethod,
        note: String = ""
    ): List<AchievementId> = withContext(Dispatchers.IO) {
        val today = ChallengeCalendar.todayLocal()
        if (!ChallengeCalendar.isEligibleToComplete(day, today)) {
            return@withContext emptyList()
        }
        val existing = savingsDao.getByDateKey(day.dateKey)
        val record = SavingsRecordEntity(
            dateKey = day.dateKey,
            dayOfYear = day.dayOfYear,
            amount = ChallengeCalendar.amountForDayOfYear(day.dayOfYear),
            savedAtMillis = existing?.savedAtMillis ?: System.currentTimeMillis(),
            savingMethod = method.id,
            note = note.trim().take(200)
        )
        savingsDao.upsert(record)
        syncAndDetectNewPlan1Achievements()
    }

    suspend fun updateEntryDetails(
        dateKey: String,
        method: SavingMethod,
        note: String
    ) = withContext(Dispatchers.IO) {
        val existing = savingsDao.getByDateKey(dateKey) ?: return@withContext
        savingsDao.upsert(
            existing.copy(
                savingMethod = method.id,
                note = note.trim().take(200)
            )
        )
    }

    suspend fun undoDay(dateKey: String) = withContext(Dispatchers.IO) {
        savingsDao.deleteByDateKey(dateKey)
        val remainingCount = savingsDao.getAll().size
        val currentUnlocks = achievementUnlockDao.getAll()
        for (unlock in currentUnlocks) {
            val def = AchievementId.entries.firstOrNull { it.id == unlock.id }
            if (def == null || remainingCount < def.requiredDays) {
                achievementUnlockDao.deleteById(unlock.id)
            }
        }
    }

    private suspend fun syncAndDetectNewPlan1Achievements(): List<AchievementId> {
        val count = savingsDao.getAll().size
        val existingIds = achievementUnlockDao.getAll().map { it.id }.toSet()
        val newlyUnlocked = mutableListOf<AchievementId>()
        val now = System.currentTimeMillis()
        for (def in AchievementId.entries) {
            if (count >= def.requiredDays && !existingIds.contains(def.id)) {
                achievementUnlockDao.insertIgnore(AchievementUnlockEntity(def.id, now))
                newlyUnlocked.add(def)
            }
        }
        return newlyUnlocked
    }

    // -------------------------------------------------------------------------
    // PLAN 02 — PICK ANY NUMBER (1..365, max one per day, each number once)
    // -------------------------------------------------------------------------
    suspend fun savePlan2Pick(
        day: ChallengeDay,
        selectedNumber: Int,
        method: SavingMethod,
        note: String = ""
    ): Plan2SaveResult = withContext(Dispatchers.IO) {
        val today = ChallengeCalendar.todayLocal()
        if (!ChallengeCalendar.isEligibleToComplete(day, today)) {
            return@withContext Plan2SaveResult.Error("Future challenge days cannot be completed yet.")
        }
        if (selectedNumber !in 1..ChallengeCalendar.TOTAL_DAYS) {
            return@withContext Plan2SaveResult.Error("Number must be between 1 and 365.")
        }
        if (plan2Dao.getByDateKey(day.dateKey) != null) {
            return@withContext Plan2SaveResult.Error("Day ${day.dayOfYear} already has a saved number. Undo or change it first.")
        }
        if (plan2Dao.getByNumber(selectedNumber) != null) {
            return@withContext Plan2SaveResult.Error("₹$selectedNumber has already been saved. Please pick another number.")
        }

        val record = Plan2RecordEntity(
            dateKey = day.dateKey,
            challengeDay = day.dayOfYear,
            selectedNumber = selectedNumber,
            savedAmount = selectedNumber,
            savedAtMillis = System.currentTimeMillis(),
            savingMethod = method.id,
            note = note.trim().take(200)
        )
        return@withContext try {
            plan2Dao.insertStrict(record)
            Plan2SaveResult.Success(syncAndDetectNewPlan2Achievements())
        } catch (e: Exception) {
            Plan2SaveResult.Error("Could not save selection — that day or number is already used.")
        }
    }

    suspend fun replacePlan2Pick(
        dateKey: String,
        newNumber: Int,
        method: SavingMethod,
        note: String
    ): Plan2SaveResult = withContext(Dispatchers.IO) {
        val existing = plan2Dao.getByDateKey(dateKey)
            ?: return@withContext Plan2SaveResult.Error("Existing entry not found.")
        if (newNumber !in 1..ChallengeCalendar.TOTAL_DAYS) {
            return@withContext Plan2SaveResult.Error("Number must be between 1 and 365.")
        }
        if (newNumber != existing.selectedNumber && plan2Dao.getByNumber(newNumber) != null) {
            return@withContext Plan2SaveResult.Error("₹$newNumber is already used on another day.")
        }
        return@withContext try {
            runInTransaction {
                plan2Dao.deleteByDateKey(dateKey)
                val updated = existing.copy(
                    selectedNumber = newNumber,
                    savedAmount = newNumber,
                    savingMethod = method.id,
                    note = note.trim().take(200)
                )
                plan2Dao.insertStrict(updated)
            }
            Plan2SaveResult.Success(emptyList())
        } catch (e: Exception) {
            Plan2SaveResult.Error("Could not update selection — that number may already be in use.")
        }
    }

    suspend fun updatePlan2Details(
        dateKey: String,
        method: SavingMethod,
        note: String
    ) = withContext(Dispatchers.IO) {
        val existing = plan2Dao.getByDateKey(dateKey) ?: return@withContext
        plan2Dao.deleteByDateKey(dateKey)
        plan2Dao.insertStrict(
            existing.copy(
                savingMethod = method.id,
                note = note.trim().take(200)
            )
        )
    }

    suspend fun undoPlan2Pick(dateKey: String) = withContext(Dispatchers.IO) {
        plan2Dao.deleteByDateKey(dateKey)
        val remainingCount = plan2Dao.getAll().size
        val currentUnlocks = plan2AchievementUnlockDao.getAll()
        for (unlock in currentUnlocks) {
            val def = AchievementId.entries.firstOrNull { it.id == unlock.id }
            if (def == null || remainingCount < def.requiredDays) {
                plan2AchievementUnlockDao.deleteById(unlock.id)
            }
        }
    }

    private suspend fun syncAndDetectNewPlan2Achievements(): List<AchievementId> {
        val count = plan2Dao.getAll().size
        val existingIds = plan2AchievementUnlockDao.getAll().map { it.id }.toSet()
        val newlyUnlocked = mutableListOf<AchievementId>()
        val now = System.currentTimeMillis()
        for (def in AchievementId.entries) {
            if (count >= def.requiredDays && !existingIds.contains(def.id)) {
                plan2AchievementUnlockDao.insertIgnore(Plan2AchievementUnlockEntity(def.id, now))
                newlyUnlocked.add(def)
            }
        }
        return newlyUnlocked
    }

    // -------------------------------------------------------------------------
    // RESET & CLEAR
    // -------------------------------------------------------------------------
    suspend fun resetActivePlanChallenge(plan: SavingPlan) = withContext(Dispatchers.IO) {
        when (plan) {
            SavingPlan.REVERSE_DAILY -> {
                savingsDao.deleteAll()
                achievementUnlockDao.deleteAll()
            }
            SavingPlan.PICK_ANY_NUMBER -> {
                plan2Dao.deleteAll()
                plan2AchievementUnlockDao.deleteAll()
            }
        }
    }

    suspend fun clearAllData() = withContext(Dispatchers.IO) {
        savingsDao.deleteAll()
        plan2Dao.deleteAll()
        achievementUnlockDao.deleteAll()
        plan2AchievementUnlockDao.deleteAll()
        preferencesRepository.resetAll()
    }

    // -------------------------------------------------------------------------
    // BACKUP & RESTORE (Schema v2 — supports both plans independently + v1 import)
    // -------------------------------------------------------------------------
    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val prefs = preferencesRepository.preferences.value
        val plan1Records = savingsDao.getAll()
        val plan2Records = plan2Dao.getAll()
        val plan1Unlocks = achievementUnlockDao.getAll()
        val plan2Unlocks = plan2AchievementUnlockDao.getAll()

        val root = JSONObject().apply {
            put("app", "365_SAVE_2027")
            put("schemaVersion", 2)
            put("exportedAtMillis", System.currentTimeMillis())
            put("challengeYear", ChallengeCalendar.CHALLENGE_YEAR)
            put("preferences", JSONObject().apply {
                put("onboardingCompleted", prefs.onboardingCompleted)
                put("selectedPlan", prefs.selectedPlan.id)
                put("displayName", prefs.displayName)
                put("savingMethod", prefs.savingMethod.id)
                put("remindersEnabled", prefs.remindersEnabled)
                put("reminderHour", prefs.reminderHour)
                put("reminderMinute", prefs.reminderMinute)
                put("milestoneAlertsEnabled", prefs.milestoneAlertsEnabled)
                put("completionAlertEnabled", prefs.completionAlertEnabled)
                put("reducedMotion", prefs.reducedMotion)
            })

            val p1Array = JSONArray()
            for (r in plan1Records) {
                p1Array.put(JSONObject().apply {
                    put("dateKey", r.dateKey)
                    put("dayOfYear", r.dayOfYear)
                    put("amount", r.amount)
                    put("savedAtMillis", r.savedAtMillis)
                    put("savingMethod", r.savingMethod)
                    put("note", r.note)
                })
            }
            put("records", p1Array) // Backwards-compatible Plan 1 array

            val p2Array = JSONArray()
            for (r in plan2Records) {
                p2Array.put(JSONObject().apply {
                    put("dateKey", r.dateKey)
                    put("challengeDay", r.challengeDay)
                    put("selectedNumber", r.selectedNumber)
                    put("savedAmount", r.savedAmount)
                    put("savedAtMillis", r.savedAtMillis)
                    put("savingMethod", r.savingMethod)
                    put("note", r.note)
                })
            }
            put("plan2Records", p2Array)

            val u1Array = JSONArray()
            for (u in plan1Unlocks) {
                u1Array.put(JSONObject().apply {
                    put("id", u.id)
                    put("unlockedAtMillis", u.unlockedAtMillis)
                })
            }
            put("achievementUnlocks", u1Array)

            val u2Array = JSONArray()
            for (u in plan2Unlocks) {
                u2Array.put(JSONObject().apply {
                    put("id", u.id)
                    put("unlockedAtMillis", u.unlockedAtMillis)
                })
            }
            put("plan2AchievementUnlocks", u2Array)
        }
        root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): ImportResult = withContext(Dispatchers.IO) {
        if (rawJson.isBlank() || rawJson.length > 3_000_000) {
            return@withContext ImportResult.Error("Backup file is empty or too large.")
        }
        val root = try {
            JSONObject(rawJson)
        } catch (e: Exception) {
            return@withContext ImportResult.Error("Invalid JSON format.")
        }

        val appId = root.optString("app", "")
        val challengeYear = root.optInt("challengeYear", -1)
        val schemaVersion = root.optInt("schemaVersion", 1)
        if (appId != "365_SAVE_2027" || challengeYear != ChallengeCalendar.CHALLENGE_YEAR) {
            return@withContext ImportResult.Error("This file is not a valid 365 SAVE — 2027 backup.")
        }
        if (schemaVersion !in 1..2) {
            return@withContext ImportResult.Error("Unsupported backup version ($schemaVersion). Please update the app.")
        }

        val today = ChallengeCalendar.todayLocal()
        val p1Array = root.optJSONArray("records") ?: JSONArray()
        val seenP1Keys = mutableSetOf<String>()
        val validatedP1 = mutableListOf<SavingsRecordEntity>()

        for (i in 0 until p1Array.length()) {
            val item = p1Array.optJSONObject(i)
                ?: return@withContext ImportResult.Error("Corrupted Plan 1 record at index $i.")
            val dateKey = item.optString("dateKey", "")
            val day = ChallengeCalendar.daysByKey[dateKey]
                ?: return@withContext ImportResult.Error("Invalid 2027 date key: $dateKey")
            if (!ChallengeCalendar.isEligibleToComplete(day, today)) {
                return@withContext ImportResult.Error("Backup contains a future Plan 1 date ($dateKey).")
            }
            if (!seenP1Keys.add(dateKey)) continue
            validatedP1.add(
                SavingsRecordEntity(
                    dateKey = day.dateKey,
                    dayOfYear = day.dayOfYear,
                    amount = ChallengeCalendar.amountForDayOfYear(day.dayOfYear),
                    savedAtMillis = item.optLong("savedAtMillis", System.currentTimeMillis()).takeIf { it > 0L }
                        ?: System.currentTimeMillis(),
                    savingMethod = SavingMethod.fromId(item.optString("savingMethod", SavingMethod.MANUAL_TRACKING.id)).id,
                    note = sanitizeText(item.optString("note", ""), 200)
                )
            )
        }

        val p2Array = root.optJSONArray("plan2Records") ?: JSONArray()
        val seenP2Keys = mutableSetOf<String>()
        val seenNumbers = mutableSetOf<Int>()
        val validatedP2 = mutableListOf<Plan2RecordEntity>()

        for (i in 0 until p2Array.length()) {
            val item = p2Array.optJSONObject(i)
                ?: return@withContext ImportResult.Error("Corrupted Plan 2 record at index $i.")
            val dateKey = item.optString("dateKey", "")
            val day = ChallengeCalendar.daysByKey[dateKey]
                ?: return@withContext ImportResult.Error("Invalid Plan 2 date key: $dateKey")
            if (!ChallengeCalendar.isEligibleToComplete(day, today)) {
                return@withContext ImportResult.Error("Backup contains a future Plan 2 date ($dateKey).")
            }
            val selectedNum = item.optInt("selectedNumber", -1)
            if (selectedNum !in 1..ChallengeCalendar.TOTAL_DAYS) {
                return@withContext ImportResult.Error("Invalid Plan 2 selected number: $selectedNum")
            }
            if (!seenP2Keys.add(dateKey)) {
                return@withContext ImportResult.Error("Duplicate Plan 2 challenge day found: $dateKey")
            }
            if (!seenNumbers.add(selectedNum)) {
                return@withContext ImportResult.Error("Duplicate Plan 2 number found: ₹$selectedNum")
            }
            validatedP2.add(
                Plan2RecordEntity(
                    dateKey = day.dateKey,
                    challengeDay = day.dayOfYear,
                    selectedNumber = selectedNum,
                    savedAmount = selectedNum,
                    savedAtMillis = item.optLong("savedAtMillis", System.currentTimeMillis()).takeIf { it > 0L }
                        ?: System.currentTimeMillis(),
                    savingMethod = SavingMethod.fromId(item.optString("savingMethod", SavingMethod.MANUAL_TRACKING.id)).id,
                    note = sanitizeText(item.optString("note", ""), 200)
                )
            )
        }

        val validAchievementIds = AchievementId.entries.associateBy { it.id }
        val validatedU1 = mutableListOf<AchievementUnlockEntity>()
        root.optJSONArray("achievementUnlocks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val u = arr.optJSONObject(i) ?: continue
                val id = u.optString("id", "")
                val def = validAchievementIds[id] ?: continue
                if (validatedP1.size >= def.requiredDays) {
                    val ts = u.optLong("unlockedAtMillis", System.currentTimeMillis()).takeIf { it > 0L }
                        ?: System.currentTimeMillis()
                    validatedU1.add(AchievementUnlockEntity(id = id, unlockedAtMillis = ts))
                }
            }
        }

        val validatedU2 = mutableListOf<Plan2AchievementUnlockEntity>()
        root.optJSONArray("plan2AchievementUnlocks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val u = arr.optJSONObject(i) ?: continue
                val id = u.optString("id", "")
                val def = validAchievementIds[id] ?: continue
                if (validatedP2.size >= def.requiredDays) {
                    val ts = u.optLong("unlockedAtMillis", System.currentTimeMillis()).takeIf { it > 0L }
                        ?: System.currentTimeMillis()
                    validatedU2.add(Plan2AchievementUnlockEntity(id = id, unlockedAtMillis = ts))
                }
            }
        }

        val dedupU1 = validatedU1.distinctBy { it.id }
        val dedupU2 = validatedU2.distinctBy { it.id }

        try {
            runInTransaction {
                savingsDao.deleteAll()
                plan2Dao.deleteAll()
                achievementUnlockDao.deleteAll()
                plan2AchievementUnlockDao.deleteAll()

                if (validatedP1.isNotEmpty()) savingsDao.upsertAll(validatedP1)
                if (validatedP2.isNotEmpty()) plan2Dao.upsertAll(validatedP2)
                if (dedupU1.isNotEmpty()) achievementUnlockDao.upsertAll(dedupU1)
                if (dedupU2.isNotEmpty()) plan2AchievementUnlockDao.upsertAll(dedupU2)

                syncAndDetectNewPlan1Achievements()
                syncAndDetectNewPlan2Achievements()
            }
        } catch (e: Exception) {
            return@withContext ImportResult.Error("Restore failed safely — existing data was kept intact.")
        }

        root.optJSONObject("preferences")?.let { prefsObj ->
            preferencesRepository.update { current ->
                current.copy(
                    onboardingCompleted = true,
                    selectedPlan = SavingPlan.fromId(prefsObj.optString("selectedPlan", current.selectedPlan.id)),
                    displayName = sanitizeText(prefsObj.optString("displayName", current.displayName), 40),
                    savingMethod = SavingMethod.fromId(prefsObj.optString("savingMethod", current.savingMethod.id)),
                    remindersEnabled = prefsObj.optBoolean("remindersEnabled", current.remindersEnabled),
                    reminderHour = prefsObj.optInt("reminderHour", current.reminderHour).coerceIn(0, 23),
                    reminderMinute = prefsObj.optInt("reminderMinute", current.reminderMinute).coerceIn(0, 59),
                    milestoneAlertsEnabled = prefsObj.optBoolean("milestoneAlertsEnabled", current.milestoneAlertsEnabled),
                    completionAlertEnabled = prefsObj.optBoolean("completionAlertEnabled", current.completionAlertEnabled),
                    reducedMotion = prefsObj.optBoolean("reducedMotion", current.reducedMotion)
                )
            }
        }

        ImportResult.Success(validatedP1.size, validatedP2.size)
    }
}
