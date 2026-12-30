package com.example

import android.content.Context
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.ui.theme.MotionTokens
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp-mdpi")
class Phase2InteractionRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @After
    fun resetPreferences() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("save365_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun motionTokensKeepDurationsBoundedAndFast() {
        assertTrue(MotionTokens.PRESS_MS in 100..160)
        assertTrue(MotionTokens.FAST_MS in 150..200)
        assertTrue(MotionTokens.TAB_MS in 180..240)
        assertTrue(MotionTokens.PAGE_MS in 220..300)
        assertTrue(MotionTokens.MODAL_MS in 180..250)
        assertTrue(MotionTokens.PROGRESS_MS in 500..800)
    }

    @Test
    fun smallScreenNavigationModalsAndRapidTapsStayResponsive() {
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("onboarding_start_button").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("nav_home").fetchSemanticsNodes().isNotEmpty()
        }

        // Complete onboarding into Plan 02 on compact 360x640dp screen if fresh state
        if (composeRule.onAllNodesWithTag("onboarding_start_button").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding_start_button").performClick()
            composeRule.onNodeWithTag("onboarding_personalize_continue_button").performClick()
            composeRule.onNodeWithTag("plan_card_pick_any_number").performScrollTo().performClick()
            composeRule.onNodeWithTag("onboarding_plan_continue_button").performClick()
            composeRule.onNodeWithTag("onboarding_method_continue_button").performClick()
            composeRule.onNodeWithTag("onboarding_finish_button").performClick()
            composeRule.waitForIdle()
        }

        // Rapid repeated tab switching should remain responsive and end on the target screen
        composeRule.onNodeWithTag("nav_plan_primary").performClick()
        composeRule.onNodeWithTag("nav_journey").performClick()
        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.onNodeWithTag("nav_plan_primary").performClick()
        composeRule.waitForIdle()

        // Ensure Plan 02 is active if a prior test switched PreferencesRepository to Plan 01
        if (composeRule.onAllNodesWithText("Pick Your Number").fetchSemanticsNodes().isEmpty()) {
            composeRule.onNodeWithTag("nav_settings").performClick()
            composeRule.waitForIdle()
            composeRule.onAllNodes(hasScrollToIndexAction())[0].performScrollToNode(hasTestTag("settings_switch_plan_row"))
            composeRule.onNodeWithTag("settings_switch_plan_row").performClick()
            composeRule.onNodeWithTag("confirm_switch_plan_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("nav_plan_primary").performClick()
            composeRule.waitForIdle()
        }

        // Verify Pick Any Number board & modal open/close via accessible close button
        composeRule.onNodeWithText("Pick Your Number").assertExists()
        composeRule.onAllNodes(hasScrollToIndexAction())[0].performScrollToNode(hasTestTag("number_cell_1"))
        composeRule.onNodeWithTag("number_cell_1").performClick()
        composeRule.waitUntil(timeoutMillis = 3000L) {
            composeRule.onAllNodesWithTag("preview_sheet_close_button").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("confirm_sheet_close_button").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("saved_number_close_button").fetchSemanticsNodes().isNotEmpty()
        }
        val closeTag = when {
            composeRule.onAllNodesWithTag("preview_sheet_close_button").fetchSemanticsNodes().isNotEmpty() -> "preview_sheet_close_button"
            composeRule.onAllNodesWithTag("confirm_sheet_close_button").fetchSemanticsNodes().isNotEmpty() -> "confirm_sheet_close_button"
            else -> "saved_number_close_button"
        }
        composeRule.onNodeWithTag(closeTag).performClick()
        composeRule.waitUntil(timeoutMillis = 3000L) {
            composeRule.onAllNodesWithTag(closeTag).fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("number_cell_1").assertExists()

        // Navigate to Settings -> enable Reduced Motion and verify smooth switching still works
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToIndexAction())[0].performScrollToNode(hasTestTag("settings_reduced_motion_switch"))
        composeRule.onNodeWithTag("settings_reduced_motion_switch").performClick()
        composeRule.waitForIdle()

        // Switch across tabs with reduced motion active
        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("365 SAVE").assertExists()
        composeRule.onNodeWithTag("nav_journey").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("My Savings Journey").assertExists()
    }
}
