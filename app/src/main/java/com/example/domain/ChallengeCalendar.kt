package com.example.domain

import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

data class SimpleDate(val year: Int, val month: Int, val day: Int) : Comparable<SimpleDate> {
    override fun compareTo(other: SimpleDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    fun toDateKey(): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun toShortLabel(): String {
        val m = ChallengeCalendar.monthShortName(month)
        return "$m $day, $year"
    }

    fun toFullLabel(): String {
        val m = ChallengeCalendar.monthName(month)
        return "$m $day, $year"
    }

    fun toWeekdayAndDateLabel(): String {
        val weekday = ChallengeCalendar.weekdayFullName(ChallengeCalendar.dayOfWeekSundayFirst(year, month, day))
        return "$weekday, ${toFullLabel()}"
    }

    companion object {
        fun parse(dateKey: String): SimpleDate? {
            val parts = dateKey.split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (m !in 1..12) return null
            val maxDay = ChallengeCalendar.daysInMonth(y, m)
            if (d !in 1..maxDay) return null
            return SimpleDate(y, m, d)
        }
    }
}

enum class DayStatus {
    COMPLETED,
    PENDING,
    MISSED,
    FUTURE
}

enum class ChallengePhase {
    PRE_CHALLENGE,
    ACTIVE,
    POST_CHALLENGE
}

data class ChallengeDay(
    val dayOfYear: Int,
    val date: SimpleDate,
    val dateKey: String,
    val month: Int,
    val dayOfMonth: Int,
    val amount: Int,
    val dayOfWeek: Int // 0 = Sun, 1 = Mon, ..., 6 = Sat
)

object ChallengeCalendar {
    const val CHALLENGE_YEAR = 2027
    const val TOTAL_DAYS = 365
    const val TOTAL_TARGET = 66795 // 365 * 366 / 2

    val START_DATE = SimpleDate(2027, 1, 1)
    val END_DATE = SimpleDate(2027, 12, 31)

    private val MONTH_NAMES = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private val MONTH_SHORT_NAMES = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    private val WEEKDAY_SHORT = arrayOf("S", "M", "T", "W", "T", "F", "S")
    private val WEEKDAY_FULL = arrayOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )

    private val DAYS_IN_MONTH_COMMON = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

    val allDays2027: List<ChallengeDay> by lazy {
        val list = ArrayList<ChallengeDay>(TOTAL_DAYS)
        var dayOfYear = 1
        for (month in 1..12) {
            val count = daysInMonth(CHALLENGE_YEAR, month)
            for (day in 1..count) {
                val date = SimpleDate(CHALLENGE_YEAR, month, day)
                list.add(
                    ChallengeDay(
                        dayOfYear = dayOfYear,
                        date = date,
                        dateKey = date.toDateKey(),
                        month = month,
                        dayOfMonth = day,
                        amount = amountForDayOfYear(dayOfYear),
                        dayOfWeek = dayOfWeekSundayFirst(CHALLENGE_YEAR, month, day)
                    )
                )
                dayOfYear++
            }
        }
        list
    }

    val daysByKey: Map<String, ChallengeDay> by lazy {
        allDays2027.associateBy { it.dateKey }
    }

    val daysByMonth: Map<Int, List<ChallengeDay>> by lazy {
        allDays2027.groupBy { it.month }
    }

    fun amountForDayOfYear(dayOfYear: Int): Int {
        require(dayOfYear in 1..TOTAL_DAYS) { "dayOfYear must be between 1 and 365, got $dayOfYear" }
        return 366 - dayOfYear
    }

    fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun daysInMonth(year: Int, month: Int): Int {
        if (month == 2 && isLeapYear(year)) return 29
        return DAYS_IN_MONTH_COMMON[month - 1]
    }

    fun monthName(month: Int): String = MONTH_NAMES[month - 1]
    fun monthShortName(month: Int): String = MONTH_SHORT_NAMES[month - 1]
    fun weekdayShortLabels(): List<String> = WEEKDAY_SHORT.toList()
    fun weekdayFullName(dayOfWeek: Int): String = WEEKDAY_FULL[dayOfWeek]

    /**
     * Sakamoto's algorithm — pure integer math, zero timezone/UTC conversion.
     * Returns 0 = Sunday, 1 = Monday, ..., 6 = Saturday.
     */
    fun dayOfWeekSundayFirst(year: Int, month: Int, day: Int): Int {
        val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
        val y = if (month < 3) year - 1 else year
        return (y + y / 4 - y / 100 + y / 400 + t[month - 1] + day) % 7
    }

    fun todayLocal(): SimpleDate {
        val cal = Calendar.getInstance()
        return SimpleDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun phaseFor(today: SimpleDate): ChallengePhase = when {
        today < START_DATE -> ChallengePhase.PRE_CHALLENGE
        today > END_DATE -> ChallengePhase.POST_CHALLENGE
        else -> ChallengePhase.ACTIVE
    }

    /**
     * Exact day difference (to - from) using Julian Day Number integer arithmetic.
     * Zero DST or UTC errors.
     */
    fun daysBetween(from: SimpleDate, to: SimpleDate): Int =
        toJulianDayNumber(to) - toJulianDayNumber(from)

    private fun toJulianDayNumber(date: SimpleDate): Int {
        val a = (14 - date.month) / 12
        val y = date.year + 4800 - a
        val m = date.month + 12 * a - 3
        return date.day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun dayStatus(day: ChallengeDay, today: SimpleDate, isCompleted: Boolean): DayStatus {
        if (isCompleted) return DayStatus.COMPLETED
        return when {
            day.date > today -> DayStatus.FUTURE
            day.date == today -> DayStatus.PENDING
            else -> DayStatus.MISSED
        }
    }

    fun isEligibleToComplete(day: ChallengeDay, today: SimpleDate): Boolean =
        day.date <= today

    fun formatInr(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
        formatter.maximumFractionDigits = 0
        return "₹${formatter.format(amount)}"
    }

    fun formatNumber(value: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
        formatter.maximumFractionDigits = 0
        return formatter.format(value)
    }

    fun formatPercent(value: Float): String {
        val clamped = value.coerceIn(0f, 100f)
        return if (clamped > 0f && clamped < 1f) {
            String.format(Locale.US, "%.1f%%", clamped)
        } else {
            "${clamped.toInt()}%"
        }
    }
}
