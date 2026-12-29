package com.example

import com.example.data.SavingsRecordEntity
import com.example.domain.AchievementId
import com.example.domain.ChallengeCalendar
import com.example.domain.ChallengePhase
import com.example.domain.DayStatus
import com.example.domain.SimpleDate
import com.example.domain.StatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChallengeCalendarTest {

    @Test
    fun verify2027CalendarCountsAndFormula() {
        val days = ChallengeCalendar.allDays2027
        assertEquals(365, days.size)
        assertEquals(66795, days.sumOf { it.amount })
        assertEquals(66795, ChallengeCalendar.TOTAL_TARGET)

        // Jan 1, 2027
        val jan1 = days.first()
        assertEquals("2027-01-01", jan1.dateKey)
        assertEquals(365, jan1.amount)
        assertEquals(5, jan1.dayOfWeek) // Friday

        // Jan 2, 2027
        val jan2 = days[1]
        assertEquals("2027-01-02", jan2.dateKey)
        assertEquals(364, jan2.amount)

        // Feb 2027 is NOT a leap year (28 days)
        assertEquals(28, ChallengeCalendar.daysInMonth(2027, 2))
        assertEquals(28, ChallengeCalendar.daysByMonth[2]?.size)

        // Dec 29-31, 2027
        assertEquals(3, days[362].amount)
        assertEquals(2, days[363].amount)
        val dec31 = days.last()
        assertEquals("2027-12-31", dec31.dateKey)
        assertEquals(1, dec31.amount)
    }

    @Test
    fun verifyPreChallengeFutureLocks() {
        val dec28_2026 = SimpleDate(2026, 12, 28)
        assertEquals(ChallengePhase.PRE_CHALLENGE, ChallengeCalendar.phaseFor(dec28_2026))
        assertEquals(4, ChallengeCalendar.daysBetween(dec28_2026, ChallengeCalendar.START_DATE))

        val jan1 = ChallengeCalendar.daysByKey["2027-01-01"]!!
        assertFalse(ChallengeCalendar.isEligibleToComplete(jan1, dec28_2026))
        assertEquals(DayStatus.FUTURE, ChallengeCalendar.dayStatus(jan1, dec28_2026, isCompleted = false))

        val snapshot = StatsCalculator.calculate(emptyList(), emptyMap(), dec28_2026)
        assertEquals(0, snapshot.stats.totalSaved)
        assertEquals(66795, snapshot.stats.remainingTarget)
        assertEquals(0, snapshot.stats.completedDays)
        assertEquals(4, snapshot.stats.daysUntilStart)
        assertEquals(0, snapshot.stats.currentStreak)
        assertEquals(0, snapshot.stats.missedDays)
    }

    @Test
    fun verifyStreaksAndMissedDayBehavior() {
        // Pretend today is Jan 5, 2027
        val today = SimpleDate(2027, 1, 5)
        // Saved Jan 1, Jan 2, missed Jan 3, saved Jan 4, pending Jan 5
        val records = listOf(
            SavingsRecordEntity("2027-01-01", 1, 365, 1000L, "bank_upi"),
            SavingsRecordEntity("2027-01-02", 2, 364, 2000L, "bank_upi"),
            SavingsRecordEntity("2027-01-04", 4, 362, 4000L, "bank_upi")
        )
        val snapshot = StatsCalculator.calculate(records, emptyMap(), today)
        assertEquals(365 + 364 + 362, snapshot.stats.totalSaved)
        assertEquals(3, snapshot.stats.completedDays)
        assertEquals(1, snapshot.stats.missedDays)
        assertEquals(363, snapshot.stats.missedOpportunityAmount)
        // Longest streak is Jan 1-2 = 2
        assertEquals(2, snapshot.stats.longestStreak)
        // Current streak anchored at yesterday (Jan 4) = 1
        assertEquals(1, snapshot.stats.currentStreak)
        assertTrue(snapshot.achievements.first { it.definition == AchievementId.FIRST_STEP }.isUnlocked)
        assertFalse(snapshot.achievements.first { it.definition == AchievementId.WEEK_ONE }.isUnlocked)
    }

    @Test
    fun verifyFull365Completion() {
        val records = ChallengeCalendar.allDays2027.map { day ->
            SavingsRecordEntity(day.dateKey, day.dayOfYear, day.amount, day.dayOfYear * 1000L, "money_box")
        }
        val snapshot = StatsCalculator.calculate(records, emptyMap(), SimpleDate(2027, 12, 31))
        assertEquals(66795, snapshot.stats.totalSaved)
        assertEquals(0, snapshot.stats.remainingTarget)
        assertEquals(365, snapshot.stats.completedDays)
        assertEquals(365, snapshot.stats.currentStreak)
        assertEquals(365, snapshot.stats.longestStreak)
        assertTrue(snapshot.stats.isChallengeCompleted)
        assertTrue(snapshot.achievements.all { it.isUnlocked })
    }

    @Test
    fun verifyIndianNumberFormatting() {
        assertEquals("₹66,795", ChallengeCalendar.formatInr(66795))
        assertEquals("₹365", ChallengeCalendar.formatInr(365))
        assertEquals("₹1", ChallengeCalendar.formatInr(1))
        assertEquals("₹0", ChallengeCalendar.formatInr(0))
    }
}
