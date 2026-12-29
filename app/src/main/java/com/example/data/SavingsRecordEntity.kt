package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Plan 01: Reverse Daily Saving — fixed amount (366 - dayOfYear) per calendar date. */
@Entity(tableName = "savings_records")
data class SavingsRecordEntity(
    @PrimaryKey val dateKey: String,
    val dayOfYear: Int,
    val amount: Int,
    val savedAtMillis: Long,
    val savingMethod: String,
    val note: String = ""
)

/**
 * Plan 02: Pick Any Number — calendar day and selected number are stored separately.
 * Primary key on dateKey enforces at most ONE selection per challenge day.
 * Unique index on selectedNumber enforces that each number (1..365) can be used ONCE.
 */
@Entity(
    tableName = "plan2_records",
    indices = [Index(value = ["selectedNumber"], unique = true)]
)
data class Plan2RecordEntity(
    @PrimaryKey val dateKey: String,
    val challengeDay: Int,
    val selectedNumber: Int,
    val savedAmount: Int,
    val savedAtMillis: Long,
    val savingMethod: String,
    val note: String = ""
)

@Entity(tableName = "achievement_unlocks")
data class AchievementUnlockEntity(
    @PrimaryKey val id: String,
    val unlockedAtMillis: Long
)

@Entity(tableName = "plan2_achievement_unlocks")
data class Plan2AchievementUnlockEntity(
    @PrimaryKey val id: String,
    val unlockedAtMillis: Long
)
