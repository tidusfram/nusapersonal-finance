package com.nusapersonal.finance.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nusapersonal.finance.data.dao.*
import com.nusapersonal.finance.data.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        AccountEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        GoalEntity::class,
        DebtEntity::class,
        AssetEntity::class,
        InvestmentEntity::class,
        RecurringTransactionEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun goalDao(): GoalDao
    abstract fun debtDao(): DebtDao
    abstract fun assetDao(): AssetDao
    abstract fun investmentDao(): InvestmentDao
    abstract fun recurringTransactionDao(): RecurringTransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Safe migration from schema v1 to v2:
         * Adds the recurring_transactions table without dropping any existing user data.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recurring_transactions` (
                        `id` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `amount` INTEGER NOT NULL,
                        `type` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `accountId` TEXT NOT NULL,
                        `frequency` TEXT NOT NULL,
                        `nextDueDate` TEXT NOT NULL,
                        `party` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nusapersonal_finance.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = getDatabase(context)
                                if (DatabaseInitializer.defaultAccounts.isNotEmpty()) {
                                    database.accountDao().insertAll(DatabaseInitializer.defaultAccounts)
                                }
                                if (DatabaseInitializer.defaultTransactions.isNotEmpty()) {
                                    database.transactionDao().insertAll(DatabaseInitializer.defaultTransactions)
                                }
                                if (DatabaseInitializer.defaultBudgets.isNotEmpty()) {
                                    database.budgetDao().insertAll(DatabaseInitializer.defaultBudgets)
                                }
                                if (DatabaseInitializer.defaultGoals.isNotEmpty()) {
                                    database.goalDao().insertAll(DatabaseInitializer.defaultGoals)
                                }
                                if (DatabaseInitializer.defaultDebts.isNotEmpty()) {
                                    database.debtDao().insertAll(DatabaseInitializer.defaultDebts)
                                }
                                if (DatabaseInitializer.defaultAssets.isNotEmpty()) {
                                    database.assetDao().insertAll(DatabaseInitializer.defaultAssets)
                                }
                                if (DatabaseInitializer.defaultInvestments.isNotEmpty()) {
                                    database.investmentDao().insertAll(DatabaseInitializer.defaultInvestments)
                                }
                                if (DatabaseInitializer.defaultRecurring.isNotEmpty()) {
                                    database.recurringTransactionDao().insertAll(DatabaseInitializer.defaultRecurring)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
