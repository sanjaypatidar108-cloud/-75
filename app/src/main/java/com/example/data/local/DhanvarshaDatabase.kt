package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MemberSpaceEntity::class,
        AccountEntity::class,
        PaymentMethodEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        MoneyJarEntity::class,
        LoanEntity::class,
        AssetLiabilityEntity::class,
        InsuranceEntity::class,
        GoalEntity::class,
        InvestmentEntity::class,
        DiaryEntryEntity::class,
        PanchangReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DhanvarshaDatabase : RoomDatabase() {
    abstract fun dao(): DhanvarshaDao

    companion object {
        @Volatile
        private var INSTANCE: DhanvarshaDatabase? = null

        fun getInstance(context: Context): DhanvarshaDatabase {
            return INSTANCE ?: synchronized(this) {
                // Intentionally NO fallbackToDestructiveMigration: user data is NEVER auto-wiped
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DhanvarshaDatabase::class.java,
                    "dhanvarsha_golden_v2.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
