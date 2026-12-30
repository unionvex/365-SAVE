package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.ImportResult
import com.example.data.Plan2RecordEntity
import com.example.data.PreferencesRepository
import com.example.data.SavingsRecordEntity
import com.example.data.SavingsRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppSmokeRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun fullOnboardingAndMainNavigationPlan2() {
        // Step 1: Welcome ("Make Every Rupee Count.")
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithText("Make Every Rupee Count.").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Make Every Rupee Count.").assertExists()
        composeRule.onNodeWithTag("onboarding_start_button").assertExists().performClick()

        // Step 2: Personal Setup (optional name, INR ₹, 2027)
        composeRule.onNodeWithTag("onboarding_personalize_continue_button").performClick()

        // Step 3: Plan Selection — verify no auto-selection, then pick Plan 02
        composeRule.onNodeWithTag("onboarding_plan_continue_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("plan_card_pick_any_number").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_plan_continue_button").performClick()

        // Step 4: Saving Method
        composeRule.onNodeWithTag("onboarding_method_continue_button").performClick()

        // Step 5: Final Review — verify Edit button returns to Plan Selection, then continue back
        composeRule.onNodeWithText("Start My 365 Journey").assertExists()
        composeRule.onNodeWithTag("onboarding_edit_button").performClick()
        composeRule.onNodeWithTag("onboarding_plan_continue_button").performClick()
        composeRule.onNodeWithTag("onboarding_method_continue_button").performClick()

        // Start My 365 Journey
        composeRule.onNodeWithTag("onboarding_finish_button").performClick()

        // Verify Home loaded
        composeRule.onNodeWithText("365 SAVE").assertExists()

        // Verify Numbers tab (Plan 02)
        composeRule.onNodeWithTag("nav_plan_primary").performClick()
        composeRule.onNodeWithText("Pick Your Number").assertExists()

        // Navigate to Journey
        composeRule.onNodeWithTag("nav_journey").performClick()
        composeRule.onNodeWithText("My Savings Journey").assertExists()

        // Navigate to Settings (scroll LazyColumn to Challenge card below brand header)
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("settings_switch_plan_row"))
        composeRule.onNodeWithText("Active saving plan").assertExists()

        // Test Plan Switch dialog in Settings
        composeRule.onNodeWithTag("settings_switch_plan_row").performClick()
        composeRule.onNodeWithTag("confirm_switch_plan_button").performClick()

        // Verify switched to Plan 01 Calendar tab
        composeRule.onNodeWithTag("nav_plan_primary").performClick()
        composeRule.onNodeWithText("2027 Schedule").assertExists()
    }

    @Test
    fun roomDatabaseEnforcesPlan2Uniqueness() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getInstance(context)
        db.plan2Dao().deleteAll()
        db.savingsDao().deleteAll()

        db.savingsDao().upsert(SavingsRecordEntity("2027-01-01", 1, 365, 1000L, "bank_upi"))
        db.plan2Dao().insertStrict(
            Plan2RecordEntity("2027-01-01", 1, 10, 10, 1000L, "bank_upi")
        )
        db.plan2Dao().insertStrict(
            Plan2RecordEntity("2027-01-02", 2, 365, 365, 2000L, "bank_upi")
        )
        assertEquals(1, db.savingsDao().getAll().size)
        assertEquals(2, db.plan2Dao().getAll().size)

        var duplicateNumberBlocked = false
        try {
            db.plan2Dao().insertStrict(
                Plan2RecordEntity("2027-01-03", 3, 10, 10, 3000L, "bank_upi")
            )
        } catch (e: Exception) {
            duplicateNumberBlocked = true
        }
        assertTrue("Expected duplicate number ₹10 to be blocked by unique index", duplicateNumberBlocked)

        var duplicateDayBlocked = false
        try {
            db.plan2Dao().insertStrict(
                Plan2RecordEntity("2027-01-01", 1, 25, 25, 4000L, "bank_upi")
            )
        } catch (e: Exception) {
            duplicateDayBlocked = true
        }
        assertTrue("Expected duplicate challenge day 1 to be blocked by PK", duplicateDayBlocked)
    }

    @Test
    fun backupRejectsCorruptUnsupportedAndFuturePayloadsSafely() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getInstance(context)
        val prefs = PreferencesRepository(context)
        val repo = SavingsRepository(
            savingsDao = db.savingsDao(),
            plan2Dao = db.plan2Dao(),
            achievementUnlockDao = db.achievementUnlockDao(),
            plan2AchievementUnlockDao = db.plan2AchievementUnlockDao(),
            preferencesRepository = prefs,
            runInTransaction = { block -> db.withTransaction { block() } }
        )

        db.savingsDao().deleteAll()
        db.plan2Dao().deleteAll()

        // Invalid JSON
        assertTrue(repo.importBackupJson("{not valid json") is ImportResult.Error)

        // Wrong app identifier / challenge year
        val wrongYear = """{"app":"365_SAVE_2027","schemaVersion":2,"challengeYear":2026}"""
        assertTrue(repo.importBackupJson(wrongYear) is ImportResult.Error)

        // Unsupported future schemaVersion
        val futureSchema = """{"app":"365_SAVE_2027","schemaVersion":99,"challengeYear":2027}"""
        assertTrue(repo.importBackupJson(futureSchema) is ImportResult.Error)

        // Duplicate Plan 2 number rejected
        val dupNumber = """
            {
              "app":"365_SAVE_2027",
              "schemaVersion":2,
              "challengeYear":2027,
              "records":[],
              "plan2Records":[
                {"dateKey":"2027-01-01","selectedNumber":10},
                {"dateKey":"2027-01-02","selectedNumber":10}
              ]
            }
        """.trimIndent()
        assertTrue(repo.importBackupJson(dupNumber) is ImportResult.Error)

        // Export empty backup round-trips cleanly
        val exported = repo.exportBackupJson()
        val restored = repo.importBackupJson(exported)
        assertTrue("Expected valid round-trip export/import, got $restored", restored is ImportResult.Success)
    }
}
