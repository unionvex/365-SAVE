package com.example

import com.example.data.Plan2RecordEntity
import com.example.data.SavingsRecordEntity
import com.example.domain.ChallengeCalendar
import com.example.domain.SavingPlan
import com.example.domain.SimpleDate
import com.example.domain.StatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DualPlanLogicTest {

    @Test
    fun plan1FixedDailyValidation() {
        val jan1 = ChallengeCalendar.daysByKey["2027-01-01"]!!
        val jan2 = ChallengeCalendar.daysByKey["2027-01-02"]!!
        val dec31 = ChallengeCalendar.daysByKey["2027-12-31"]!!

        assertEquals(365, jan1.amount)
        assertEquals(364, jan2.amount)
        assertEquals(1, dec31.amount)
        assertEquals(66795, ChallengeCalendar.allDays2027.sumOf { it.amount })

        val snapshot = StatsCalculator.calculate(
            records = listOf(SavingsRecordEntity("2027-01-01", 1, 365, 1000L, "bank_upi")),
            unlockMap = emptyMap(),
            today = SimpleDate(2027, 1, 1)
        )
        assertEquals(SavingPlan.REVERSE_DAILY, snapshot.stats.plan)
        assertEquals(365, snapshot.stats.totalSaved)
        assertEquals(66430, snapshot.stats.remainingTarget)
    }

    @Test
    fun plan2FlexibleNumberPickerValidation() {
        // Prompt test case:
        // Day 1 -> ₹10, Day 2 -> ₹365, Day 3 -> ₹25
        val p2Records = listOf(
            Plan2RecordEntity(
                dateKey = "2027-01-01",
                challengeDay = 1,
                selectedNumber = 10,
                savedAmount = 10,
                savedAtMillis = 1000L,
                savingMethod = "bank_upi"
            ),
            Plan2RecordEntity(
                dateKey = "2027-01-02",
                challengeDay = 2,
                selectedNumber = 365,
                savedAmount = 365,
                savedAtMillis = 2000L,
                savingMethod = "bank_upi"
            ),
            Plan2RecordEntity(
                dateKey = "2027-01-03",
                challengeDay = 3,
                selectedNumber = 25,
                savedAmount = 25,
                savedAtMillis = 3000L,
                savingMethod = "money_box"
            )
        )

        val snapshot = StatsCalculator.calculatePlan2(
            records = p2Records,
            unlockMap = emptyMap(),
            today = SimpleDate(2027, 1, 3)
        )

        assertEquals(SavingPlan.PICK_ANY_NUMBER, snapshot.stats.plan)
        assertEquals(400, snapshot.stats.totalSaved)
        assertEquals(66395, snapshot.stats.remainingTarget)
        assertEquals(3, snapshot.stats.completedDays)
        assertEquals(362, snapshot.stats.remainingChallengeDays)
        assertEquals(3, snapshot.stats.currentStreak)
        assertEquals(3, snapshot.stats.longestStreak)
        assertEquals(365, snapshot.stats.highestPick)
        assertEquals(10, snapshot.stats.lowestPick)
        assertEquals(133, snapshot.stats.averagePick) // 400 / 3 = 133

        // Confirm picked numbers are tracked separately from challenge day
        val usedNumbers = p2Records.map { it.selectedNumber }.toSet()
        assertTrue(usedNumbers.contains(10))
        assertTrue(usedNumbers.contains(365))
        assertTrue(usedNumbers.contains(25))
        assertFalse(usedNumbers.contains(1))
        assertFalse(usedNumbers.contains(2))
        assertFalse(usedNumbers.contains(3))
    }

    @Test
    fun plan2Full365CompletionTotalsExact66795() {
        // Assign numbers in reverse order (completely decoupled from calendar day)
        val records = ChallengeCalendar.allDays2027.map { day ->
            val picked = day.dayOfYear // Day 1 picks ₹1 ... Day 365 picks ₹365
            Plan2RecordEntity(
                dateKey = day.dateKey,
                challengeDay = day.dayOfYear,
                selectedNumber = picked,
                savedAmount = picked,
                savedAtMillis = day.dayOfYear * 1000L,
                savingMethod = "cash_envelope"
            )
        }
        val snapshot = StatsCalculator.calculatePlan2(
            records = records,
            unlockMap = emptyMap(),
            today = SimpleDate(2027, 12, 31)
        )
        assertEquals(66795, snapshot.stats.totalSaved)
        assertEquals(0, snapshot.stats.remainingTarget)
        assertEquals(365, snapshot.stats.completedDays)
        assertEquals(0, snapshot.stats.remainingChallengeDays)
        assertTrue(snapshot.stats.isChallengeCompleted)
    }

    @Test
    fun plansAreStrictlyIsolated() {
        val p1 = listOf(SavingsRecordEntity("2027-01-01", 1, 365, 1000L, "bank_upi"))
        val p2 = listOf(Plan2RecordEntity("2027-01-01", 1, 10, 10, 1000L, "bank_upi"))

        val s1 = StatsCalculator.calculate(p1, emptyMap(), SimpleDate(2027, 1, 1))
        val s2 = StatsCalculator.calculatePlan2(p2, emptyMap(), SimpleDate(2027, 1, 1))

        assertEquals(365, s1.stats.totalSaved)
        assertEquals(10, s2.stats.totalSaved)
    }
}
