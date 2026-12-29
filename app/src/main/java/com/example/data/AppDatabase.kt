package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SavingsRecordEntity::class,
        Plan2RecordEntity::class,
        AchievementUnlockEntity::class,
        Plan2AchievementUnlockEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savingsDao(): SavingsDao
    abstract fun plan2Dao(): Plan2Dao
    abstract fun achievementUnlockDao(): AchievementUnlockDao
    abstract fun plan2AchievementUnlockDao(): Plan2AchievementUnlockDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `plan2_records` (
                        `dateKey` TEXT NOT NULL,
                        `challengeDay` INTEGER NOT NULL,
                        `selectedNumber` INTEGER NOT NULL,
                        `savedAmount` INTEGER NOT NULL,
                        `savedAtMillis` INTEGER NOT NULL,
                        `savingMethod` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        PRIMARY KEY(`dateKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_plan2_records_selectedNumber` ON `plan2_records` (`selectedNumber`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `plan2_achievement_unlocks` (
                        `id` TEXT NOT NULL,
                        `unlockedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "save365_2027.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
