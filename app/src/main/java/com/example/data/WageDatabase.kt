package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [WageEntry::class, TonWageEntry::class, SlabWageEntry::class],
    version = 4,
    exportSchema = false,
)
abstract class WageDatabase : RoomDatabase() {
    abstract fun wageEntryDao(): WageEntryDao
    abstract fun tonWageEntryDao(): TonWageEntryDao
    abstract fun slabWageEntryDao(): SlabWageEntryDao

    companion object {
        @Volatile
        private var INSTANCE: WageDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ton_wage_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `date` TEXT NOT NULL,
                        `driverName` TEXT NOT NULL,
                        `tons` REAL NOT NULL,
                        `ratePerTon` REAL NOT NULL,
                        `loadingPlace` TEXT NOT NULL,
                        `shopName` TEXT NOT NULL,
                        `unloadingPlace` TEXT NOT NULL,
                        `totalAmount` REAL NOT NULL,
                        `numberOfPeople` INTEGER NOT NULL,
                        `perPersonWage` REAL NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `slab_wage_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `date` TEXT NOT NULL,
                        `driverName` TEXT NOT NULL,
                        `materialName` TEXT NOT NULL,
                        `width` REAL NOT NULL,
                        `height` REAL NOT NULL,
                        `unit` TEXT NOT NULL,
                        `slabCount` INTEGER NOT NULL,
                        `areaPerSlabSqFt` REAL NOT NULL,
                        `totalSqFt` REAL NOT NULL,
                        `rateMode` TEXT NOT NULL,
                        `manualRate` REAL NOT NULL,
                        `loadingPlace` TEXT NOT NULL,
                        `shopName` TEXT NOT NULL,
                        `unloadingPlace` TEXT NOT NULL,
                        `totalAmount` REAL NOT NULL,
                        `numberOfPeople` INTEGER NOT NULL,
                        `perPersonWage` REAL NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `wage_entries` ADD COLUMN `isPaid` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `ton_wage_entries` ADD COLUMN `isPaid` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `slab_wage_entries` ADD COLUMN `isPaid` INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): WageDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WageDatabase::class.java,
                    "loadwage_ledger.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
