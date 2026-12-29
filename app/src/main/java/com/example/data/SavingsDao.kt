package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings_records ORDER BY dayOfYear ASC")
    fun observeAll(): Flow<List<SavingsRecordEntity>>

    @Query("SELECT * FROM savings_records ORDER BY dayOfYear ASC")
    suspend fun getAll(): List<SavingsRecordEntity>

    @Query("SELECT * FROM savings_records WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getByDateKey(dateKey: String): SavingsRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: SavingsRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<SavingsRecordEntity>)

    @Query("DELETE FROM savings_records WHERE dateKey = :dateKey")
    suspend fun deleteByDateKey(dateKey: String)

    @Query("DELETE FROM savings_records")
    suspend fun deleteAll()
}

@Dao
interface Plan2Dao {
    @Query("SELECT * FROM plan2_records ORDER BY challengeDay ASC")
    fun observeAll(): Flow<List<Plan2RecordEntity>>

    @Query("SELECT * FROM plan2_records ORDER BY challengeDay ASC")
    suspend fun getAll(): List<Plan2RecordEntity>

    @Query("SELECT * FROM plan2_records WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getByDateKey(dateKey: String): Plan2RecordEntity?

    @Query("SELECT * FROM plan2_records WHERE selectedNumber = :number LIMIT 1")
    suspend fun getByNumber(number: Int): Plan2RecordEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStrict(record: Plan2RecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<Plan2RecordEntity>)

    @Query("DELETE FROM plan2_records WHERE dateKey = :dateKey")
    suspend fun deleteByDateKey(dateKey: String)

    @Query("DELETE FROM plan2_records WHERE selectedNumber = :number")
    suspend fun deleteByNumber(number: Int)

    @Query("DELETE FROM plan2_records")
    suspend fun deleteAll()
}

@Dao
interface AchievementUnlockDao {
    @Query("SELECT * FROM achievement_unlocks")
    fun observeAll(): Flow<List<AchievementUnlockEntity>>

    @Query("SELECT * FROM achievement_unlocks")
    suspend fun getAll(): List<AchievementUnlockEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(unlock: AchievementUnlockEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(unlocks: List<AchievementUnlockEntity>)

    @Query("DELETE FROM achievement_unlocks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM achievement_unlocks")
    suspend fun deleteAll()
}

@Dao
interface Plan2AchievementUnlockDao {
    @Query("SELECT * FROM plan2_achievement_unlocks")
    fun observeAll(): Flow<List<Plan2AchievementUnlockEntity>>

    @Query("SELECT * FROM plan2_achievement_unlocks")
    suspend fun getAll(): List<Plan2AchievementUnlockEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(unlock: Plan2AchievementUnlockEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(unlocks: List<Plan2AchievementUnlockEntity>)

    @Query("DELETE FROM plan2_achievement_unlocks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM plan2_achievement_unlocks")
    suspend fun deleteAll()
}
