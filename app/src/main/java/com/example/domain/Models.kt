package com.example.domain

enum class SavingMethod(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val dailyInstruction: String,
    val confirmationLabel: String
) {
    BANK_UPI(
        id = "bank_upi",
        title = "Bank / UPI",
        shortTitle = "Bank / UPI",
        subtitle = "Save money in your bank account or through UPI.",
        dailyInstruction = "Transfer this amount to your savings account via UPI or net banking, then confirm below.",
        confirmationLabel = "I've transferred it"
    ),
    MONEY_BOX(
        id = "money_box",
        title = "Money Box",
        shortTitle = "Money Box",
        subtitle = "Save physical cash in a piggy bank or savings box.",
        dailyInstruction = "Drop this cash amount into your money box, then confirm below.",
        confirmationLabel = "I've placed it in my box"
    ),
    CASH_ENVELOPE(
        id = "cash_envelope",
        title = "Cash Envelope",
        shortTitle = "Cash Envelope",
        subtitle = "Put daily savings into a dedicated cash envelope.",
        dailyInstruction = "Tuck this amount inside your 2027 savings envelope, then confirm below.",
        confirmationLabel = "I've sealed it in my envelope"
    ),
    MANUAL_TRACKING(
        id = "manual_tracking",
        title = "Manual Tracking",
        shortTitle = "Manual",
        subtitle = "Track savings without choosing a physical storage method.",
        dailyInstruction = "Set aside today's target amount wherever works best, then confirm below.",
        confirmationLabel = "Mark as Saved"
    );

    companion object {
        fun fromId(id: String?): SavingMethod =
            entries.firstOrNull { it.id == id } ?: MANUAL_TRACKING
    }
}

enum class AchievementId(
    val id: String,
    val title: String,
    val milestoneTitle: String,
    val description: String,
    val requiredDays: Int
) {
    FIRST_STEP(
        id = "first_step",
        title = "First Step",
        milestoneTitle = "First Saving",
        description = "Record your very first saving in the 2027 challenge.",
        requiredDays = 1
    ),
    WEEK_ONE(
        id = "week_one",
        title = "Week One",
        milestoneTitle = "7 Days Completed",
        description = "Complete 7 days of your personal savings habit.",
        requiredDays = 7
    ),
    MONTHLY_DISCIPLINE(
        id = "monthly_discipline",
        title = "Monthly Discipline",
        milestoneTitle = "30 Days Completed",
        description = "Complete 30 days of saving in 2027.",
        requiredDays = 30
    ),
    FIFTY_DAYS(
        id = "fifty_days",
        title = "50-Day Consistency",
        milestoneTitle = "50 Days Completed",
        description = "Stay steady through 50 confirmed savings days.",
        requiredDays = 50
    ),
    HUNDRED_DAYS(
        id = "hundred_days",
        title = "100-Day Champion",
        milestoneTitle = "100 Days Completed",
        description = "Cross the 100-day mark on your yearly journal.",
        requiredDays = 100
    ),
    HALFWAY_HERO(
        id = "halfway_hero",
        title = "Halfway Hero",
        milestoneTitle = "180 Days Completed",
        description = "Complete 180 days — nearly half of 2027 saved.",
        requiredDays = 180
    ),
    TWO_FIFTY_DAYS(
        id = "two_fifty_days",
        title = "250-Day Milestone",
        milestoneTitle = "250 Days Completed",
        description = "Reach 250 completed days toward ₹66,795.",
        requiredDays = 250
    ),
    FINISHER_365(
        id = "finisher_365",
        title = "365-Day Finisher",
        milestoneTitle = "365 Days Completed",
        description = "Complete every single day of 2027 and reach ₹66,795.",
        requiredDays = 365
    )
}

data class AchievementProgress(
    val definition: AchievementId,
    val isUnlocked: Boolean,
    val unlockedAtMillis: Long?,
    val currentDays: Int
) {
    val fraction: Float
        get() = (currentDays.toFloat() / definition.requiredDays.toFloat()).coerceIn(0f, 1f)
}

data class MonthSummary(
    val month: Int,
    val name: String,
    val shortName: String,
    val totalDays: Int,
    val targetAmount: Int,
    val savedAmount: Int,
    val completedDays: Int,
    val missedDays: Int,
    val pendingDays: Int,
    val futureDays: Int,
    val isBestMonth: Boolean
) {
    val progressFraction: Float
        get() = if (targetAmount > 0) (savedAmount.toFloat() / targetAmount.toFloat()).coerceIn(0f, 1f) else 0f

    val progressPercent: Float
        get() = progressFraction * 100f
}

data class CumulativePoint(
    val month: Int,
    val shortLabel: String,
    val targetCumulative: Int,
    val actualCumulative: Int
)

enum class SavingPlan(
    val id: String,
    val numberLabel: String,
    val title: String,
    val shortTitle: String,
    val description: String,
    val totalTargetLabel: String = "₹66,795"
) {
    REVERSE_DAILY(
        id = "reverse_daily",
        numberLabel = "PLAN 01",
        title = "Reverse Daily Saving",
        shortTitle = "Reverse Daily",
        description = "Start with ₹365 and decrease your daily saving by ₹1 every day."
    ),
    PICK_ANY_NUMBER(
        id = "pick_any_number",
        numberLabel = "PLAN 02",
        title = "Pick Any Number",
        shortTitle = "Pick Any Number",
        description = "Choose any available number from 1 to 365 and save that amount. Your choice, your flexibility."
    );

    companion object {
        fun fromId(id: String?): SavingPlan =
            entries.firstOrNull { it.id == id } ?: REVERSE_DAILY
    }
}

data class DashboardStats(
    val plan: SavingPlan,
    val totalSaved: Int,
    val totalTarget: Int,
    val remainingTarget: Int,
    val missedOpportunityAmount: Int,
    val requiredSoFarAmount: Int,
    val progressFraction: Float,
    val progressPercent: Float,
    val completedDays: Int,
    val remainingChallengeDays: Int,
    val missedDays: Int,
    val eligibleDaysSoFar: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val completionRatePercent: Float,
    val bestMonth: MonthSummary?,
    val isChallengeCompleted: Boolean,
    val phase: ChallengePhase,
    val daysUntilStart: Int,
    val todayDay: ChallengeDay?,
    val highestPick: Int? = null,
    val lowestPick: Int? = null,
    val averagePick: Int = 0
)

data class AppPreferences(
    val onboardingCompleted: Boolean = false,
    val selectedPlan: SavingPlan = SavingPlan.REVERSE_DAILY,
    val displayName: String = "",
    val savingMethod: SavingMethod = SavingMethod.BANK_UPI,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val milestoneAlertsEnabled: Boolean = true,
    val completionAlertEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val guideDismissed: Boolean = false
)
