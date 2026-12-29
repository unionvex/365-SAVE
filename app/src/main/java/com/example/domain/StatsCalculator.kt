package com.example.domain

import com.example.data.Plan2RecordEntity
import com.example.data.SavingsRecordEntity

data class AnalyticsSnapshot(
    val stats: DashboardStats,
    val monthlySummaries: List<MonthSummary>,
    val cumulativePoints: List<CumulativePoint>,
    val achievements: List<AchievementProgress>,
    val monthTargetMax: Int
)

object StatsCalculator {

    /** Calculates Plan 01 (Reverse Daily Saving) metrics from fixed date-based records. */
    fun calculate(
        records: List<SavingsRecordEntity>,
        unlockMap: Map<String, Long>,
        today: SimpleDate
    ): AnalyticsSnapshot {
        val completedByKey = records.associateBy { it.dateKey }
        val completedDayNumbers = completedByKey.keys
            .mapNotNull { ChallengeCalendar.daysByKey[it]?.dayOfYear }
            .toSortedSet()

        val allDays = ChallengeCalendar.allDays2027
        val phase = ChallengeCalendar.phaseFor(today)
        val todayDay = ChallengeCalendar.daysByKey[today.toDateKey()]
        val daysUntilStart = if (phase == ChallengePhase.PRE_CHALLENGE) {
            ChallengeCalendar.daysBetween(today, ChallengeCalendar.START_DATE).coerceAtLeast(0)
        } else 0

        var totalSaved = 0
        var requiredSoFar = 0
        var missedAmount = 0
        var completedCount = 0
        var missedCount = 0
        var eligibleCount = 0

        val monthSaved = IntArray(13)
        val monthTarget = IntArray(13)
        val monthCompleted = IntArray(13)
        val monthMissed = IntArray(13)
        val monthPending = IntArray(13)
        val monthFuture = IntArray(13)
        val monthTotalDays = IntArray(13)

        for (day in allDays) {
            val m = day.month
            monthTotalDays[m]++
            monthTarget[m] += day.amount

            val isDone = completedByKey.containsKey(day.dateKey)
            val status = ChallengeCalendar.dayStatus(day, today, isDone)

            if (day.date <= today) {
                eligibleCount++
                requiredSoFar += day.amount
            }

            when (status) {
                DayStatus.COMPLETED -> {
                    completedCount++
                    totalSaved += day.amount
                    monthCompleted[m]++
                    monthSaved[m] += day.amount
                }
                DayStatus.MISSED -> {
                    missedCount++
                    missedAmount += day.amount
                    monthMissed[m]++
                }
                DayStatus.PENDING -> monthPending[m]++
                DayStatus.FUTURE -> monthFuture[m]++
            }
        }

        val remainingTarget = (ChallengeCalendar.TOTAL_TARGET - totalSaved).coerceAtLeast(0)
        val progressFraction = (totalSaved.toFloat() / ChallengeCalendar.TOTAL_TARGET.toFloat()).coerceIn(0f, 1f)
        val remainingChallengeDays = (ChallengeCalendar.TOTAL_DAYS - completedCount).coerceAtLeast(0)
        val completionRatePercent = if (eligibleCount > 0) {
            (completedCount.toFloat() / eligibleCount.toFloat() * 100f).coerceIn(0f, 100f)
        } else 0f

        val longestStreak = computeLongestStreak(completedDayNumbers)
        val currentStreak = computeCurrentStreak(completedDayNumbers, today, phase)

        val maxMonthSaved = (1..12).maxOfOrNull { monthSaved[it] } ?: 0
        val bestMonthNumber = if (maxMonthSaved > 0) {
            (1..12).firstOrNull { monthSaved[it] == maxMonthSaved }
        } else null

        val monthlySummaries = (1..12).map { m ->
            MonthSummary(
                month = m,
                name = ChallengeCalendar.monthName(m),
                shortName = ChallengeCalendar.monthShortName(m),
                totalDays = monthTotalDays[m],
                targetAmount = monthTarget[m],
                savedAmount = monthSaved[m],
                completedDays = monthCompleted[m],
                missedDays = monthMissed[m],
                pendingDays = monthPending[m],
                futureDays = monthFuture[m],
                isBestMonth = (m == bestMonthNumber)
            )
        }

        var runningTarget = 0
        var runningActual = 0
        val cumulativePoints = (1..12).map { m ->
            runningTarget += monthTarget[m]
            runningActual += monthSaved[m]
            CumulativePoint(
                month = m,
                shortLabel = ChallengeCalendar.monthShortName(m),
                targetCumulative = runningTarget,
                actualCumulative = runningActual
            )
        }

        val achievements = buildAchievements(completedCount, unlockMap)

        val stats = DashboardStats(
            plan = SavingPlan.REVERSE_DAILY,
            totalSaved = totalSaved,
            totalTarget = ChallengeCalendar.TOTAL_TARGET,
            remainingTarget = remainingTarget,
            missedOpportunityAmount = missedAmount,
            requiredSoFarAmount = requiredSoFar,
            progressFraction = progressFraction,
            progressPercent = progressFraction * 100f,
            completedDays = completedCount,
            remainingChallengeDays = remainingChallengeDays,
            missedDays = missedCount,
            eligibleDaysSoFar = eligibleCount,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            completionRatePercent = completionRatePercent,
            bestMonth = bestMonthNumber?.let { monthlySummaries[it - 1] },
            isChallengeCompleted = (completedCount == ChallengeCalendar.TOTAL_DAYS),
            phase = phase,
            daysUntilStart = daysUntilStart,
            todayDay = todayDay
        )

        return AnalyticsSnapshot(
            stats = stats,
            monthlySummaries = monthlySummaries,
            cumulativePoints = cumulativePoints,
            achievements = achievements,
            monthTargetMax = (1..12).maxOfOrNull { monthTarget[it] } ?: 11000
        )
    }

    /**
     * Calculates Plan 02 (Pick Any Number) metrics purely from confirmed flexible picks.
     * Day count and picked rupee values are completely independent.
     */
    fun calculatePlan2(
        records: List<Plan2RecordEntity>,
        unlockMap: Map<String, Long>,
        today: SimpleDate
    ): AnalyticsSnapshot {
        val completedByKey = records.associateBy { it.dateKey }
        val completedDayNumbers = completedByKey.keys
            .mapNotNull { ChallengeCalendar.daysByKey[it]?.dayOfYear }
            .toSortedSet()

        val allDays = ChallengeCalendar.allDays2027
        val phase = ChallengeCalendar.phaseFor(today)
        val todayDay = ChallengeCalendar.daysByKey[today.toDateKey()]
        val daysUntilStart = if (phase == ChallengePhase.PRE_CHALLENGE) {
            ChallengeCalendar.daysBetween(today, ChallengeCalendar.START_DATE).coerceAtLeast(0)
        } else 0

        var totalSaved = 0
        var completedCount = 0
        var missedCount = 0
        var eligibleCount = 0

        val monthSaved = IntArray(13)
        val monthCompleted = IntArray(13)
        val monthMissed = IntArray(13)
        val monthPending = IntArray(13)
        val monthFuture = IntArray(13)
        val monthTotalDays = IntArray(13)

        for (day in allDays) {
            val m = day.month
            monthTotalDays[m]++
            val record = completedByKey[day.dateKey]
            val status = ChallengeCalendar.dayStatus(day, today, record != null)

            if (day.date <= today) {
                eligibleCount++
            }

            when (status) {
                DayStatus.COMPLETED -> {
                    val amount = record!!.selectedNumber
                    completedCount++
                    totalSaved += amount
                    monthCompleted[m]++
                    monthSaved[m] += amount
                }
                DayStatus.MISSED -> {
                    missedCount++
                    monthMissed[m]++
                }
                DayStatus.PENDING -> monthPending[m]++
                DayStatus.FUTURE -> monthFuture[m]++
            }
        }

        val remainingTarget = (ChallengeCalendar.TOTAL_TARGET - totalSaved).coerceAtLeast(0)
        val progressFraction = (totalSaved.toFloat() / ChallengeCalendar.TOTAL_TARGET.toFloat()).coerceIn(0f, 1f)
        val remainingNumbers = (ChallengeCalendar.TOTAL_DAYS - completedCount).coerceAtLeast(0)
        val completionRatePercent = if (eligibleCount > 0) {
            (completedCount.toFloat() / eligibleCount.toFloat() * 100f).coerceIn(0f, 100f)
        } else 0f

        val longestStreak = computeLongestStreak(completedDayNumbers)
        val currentStreak = computeCurrentStreak(completedDayNumbers, today, phase)

        val maxMonthSaved = (1..12).maxOfOrNull { monthSaved[it] } ?: 0
        val bestMonthNumber = if (maxMonthSaved > 0) {
            (1..12).firstOrNull { monthSaved[it] == maxMonthSaved }
        } else null

        // For Plan 2, monthly guide target is proportional by days (no fixed per-day number!)
        val averageDaily = ChallengeCalendar.TOTAL_TARGET.toDouble() / ChallengeCalendar.TOTAL_DAYS.toDouble()
        val monthlySummaries = (1..12).map { m ->
            val guideTarget = (monthTotalDays[m] * averageDaily).toInt()
            MonthSummary(
                month = m,
                name = ChallengeCalendar.monthName(m),
                shortName = ChallengeCalendar.monthShortName(m),
                totalDays = monthTotalDays[m],
                targetAmount = guideTarget,
                savedAmount = monthSaved[m],
                completedDays = monthCompleted[m],
                missedDays = monthMissed[m],
                pendingDays = monthPending[m],
                futureDays = monthFuture[m],
                isBestMonth = (m == bestMonthNumber)
            )
        }

        var runningDays = 0
        var runningActual = 0
        val cumulativePoints = (1..12).map { m ->
            runningDays += monthTotalDays[m]
            runningActual += monthSaved[m]
            CumulativePoint(
                month = m,
                shortLabel = ChallengeCalendar.monthShortName(m),
                targetCumulative = ((runningDays.toDouble() / ChallengeCalendar.TOTAL_DAYS) * ChallengeCalendar.TOTAL_TARGET).toInt(),
                actualCumulative = runningActual
            )
        }

        val pickedNumbers = records.map { it.selectedNumber }
        val maxBarScale = maxOf(
            maxMonthSaved,
            (1..12).maxOfOrNull { monthlySummaries[it - 1].targetAmount } ?: 6000
        ).coerceAtLeast(1000)

        val stats = DashboardStats(
            plan = SavingPlan.PICK_ANY_NUMBER,
            totalSaved = totalSaved,
            totalTarget = ChallengeCalendar.TOTAL_TARGET,
            remainingTarget = remainingTarget,
            missedOpportunityAmount = 0, // Flexible picks have no fixed missed rupee amount
            requiredSoFarAmount = 0,
            progressFraction = progressFraction,
            progressPercent = progressFraction * 100f,
            completedDays = completedCount,
            remainingChallengeDays = remainingNumbers,
            missedDays = missedCount,
            eligibleDaysSoFar = eligibleCount,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            completionRatePercent = completionRatePercent,
            bestMonth = bestMonthNumber?.let { monthlySummaries[it - 1] },
            isChallengeCompleted = (completedCount == ChallengeCalendar.TOTAL_DAYS),
            phase = phase,
            daysUntilStart = daysUntilStart,
            todayDay = todayDay,
            highestPick = pickedNumbers.maxOrNull(),
            lowestPick = pickedNumbers.minOrNull(),
            averagePick = if (pickedNumbers.isNotEmpty()) totalSaved / pickedNumbers.size else 0
        )

        return AnalyticsSnapshot(
            stats = stats,
            monthlySummaries = monthlySummaries,
            cumulativePoints = cumulativePoints,
            achievements = buildAchievements(completedCount, unlockMap),
            monthTargetMax = maxBarScale
        )
    }

    private fun buildAchievements(
        completedCount: Int,
        unlockMap: Map<String, Long>
    ): List<AchievementProgress> = AchievementId.entries.map { def ->
        val unlocked = completedCount >= def.requiredDays
        AchievementProgress(
            definition = def,
            isUnlocked = unlocked,
            unlockedAtMillis = if (unlocked) unlockMap[def.id] else null,
            currentDays = completedCount
        )
    }

    private fun computeLongestStreak(sortedDays: Set<Int>): Int {
        if (sortedDays.isEmpty()) return 0
        var longest = 1
        var current = 1
        var prev = -1
        for (day in sortedDays) {
            if (prev != -1 && day == prev + 1) {
                current++
                if (current > longest) longest = current
            } else {
                current = 1
            }
            prev = day
        }
        return longest
    }

    private fun computeCurrentStreak(
        sortedDays: Set<Int>,
        today: SimpleDate,
        phase: ChallengePhase
    ): Int {
        if (sortedDays.isEmpty()) return 0
        val anchorDay: Int = when (phase) {
            ChallengePhase.PRE_CHALLENGE -> return 0
            ChallengePhase.POST_CHALLENGE -> ChallengeCalendar.TOTAL_DAYS
            ChallengePhase.ACTIVE -> {
                val todayNum = ChallengeCalendar.daysByKey[today.toDateKey()]?.dayOfYear ?: return 0
                when {
                    sortedDays.contains(todayNum) -> todayNum
                    todayNum > 1 && sortedDays.contains(todayNum - 1) -> todayNum - 1
                    else -> return 0
                }
            }
        }
        if (!sortedDays.contains(anchorDay)) return 0
        var streak = 0
        var cursor = anchorDay
        while (cursor >= 1 && sortedDays.contains(cursor)) {
            streak++
            cursor--
        }
        return streak
    }
}
