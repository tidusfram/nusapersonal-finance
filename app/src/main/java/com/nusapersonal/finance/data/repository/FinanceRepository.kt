package com.nusapersonal.finance.data.repository

import androidx.room.withTransaction
import com.nusapersonal.finance.data.database.AppDatabase
import com.nusapersonal.finance.data.database.DatabaseInitializer
import com.nusapersonal.finance.data.entity.*
import com.nusapersonal.finance.domain.BackupPayload
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FinanceRepository(private val database: AppDatabase) {

    private val accountDao = database.accountDao()
    private val transactionDao = database.transactionDao()
    private val budgetDao = database.budgetDao()
    private val goalDao = database.goalDao()
    private val debtDao = database.debtDao()
    private val assetDao = database.assetDao()
    private val investmentDao = database.investmentDao()
    private val recurringDao = database.recurringTransactionDao()

    // Observables
    val allAccounts: Flow<List<AccountEntity>> = accountDao.getAllAccounts()
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val allGoals: Flow<List<GoalEntity>> = goalDao.getAllGoals()
    val allDebts: Flow<List<DebtEntity>> = debtDao.getAllDebts()
    val allAssets: Flow<List<AssetEntity>> = assetDao.getAllAssets()
    val allInvestments: Flow<List<InvestmentEntity>> = investmentDao.getAllInvestments()
    val allRecurring: Flow<List<RecurringTransactionEntity>> = recurringDao.getAllRecurring()

    fun getBudgetsByPeriod(period: String): Flow<List<BudgetEntity>> = budgetDao.getBudgetsByPeriod(period)
    fun getAllBudgets(): Flow<List<BudgetEntity>> = budgetDao.getAllBudgets()

    // Transaction actions
    suspend fun insertTransaction(transaction: TransactionEntity) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: String) {
        transactionDao.deleteById(id)
    }

    // Recurring actions
    suspend fun insertRecurring(recurring: RecurringTransactionEntity) {
        recurringDao.insertRecurring(recurring)
    }

    suspend fun updateRecurring(recurring: RecurringTransactionEntity) {
        recurringDao.updateRecurring(recurring)
    }

    suspend fun deleteRecurring(recurring: RecurringTransactionEntity) {
        recurringDao.deleteRecurring(recurring)
    }

    suspend fun getActiveRecurring(): List<RecurringTransactionEntity> {
        return recurringDao.getAllActiveRecurring().first()
    }

    // Goal actions
    suspend fun addFundsToGoal(goalId: String, amount: Long) {
        goalDao.addFundsToGoal(goalId, amount)
    }

    // Atomic Reset to clean default accounts
    suspend fun resetToDefaultSimulation() {
        database.withTransaction {
            accountDao.deleteAll()
            transactionDao.deleteAll()
            budgetDao.deleteAll()
            goalDao.deleteAll()
            debtDao.deleteAll()
            assetDao.deleteAll()
            investmentDao.deleteAll()
            recurringDao.deleteAll()

            if (DatabaseInitializer.defaultAccounts.isNotEmpty()) accountDao.insertAll(DatabaseInitializer.defaultAccounts)
            if (DatabaseInitializer.defaultTransactions.isNotEmpty()) transactionDao.insertAll(DatabaseInitializer.defaultTransactions)
            if (DatabaseInitializer.defaultBudgets.isNotEmpty()) budgetDao.insertAll(DatabaseInitializer.defaultBudgets)
            if (DatabaseInitializer.defaultGoals.isNotEmpty()) goalDao.insertAll(DatabaseInitializer.defaultGoals)
            if (DatabaseInitializer.defaultDebts.isNotEmpty()) debtDao.insertAll(DatabaseInitializer.defaultDebts)
            if (DatabaseInitializer.defaultAssets.isNotEmpty()) assetDao.insertAll(DatabaseInitializer.defaultAssets)
            if (DatabaseInitializer.defaultInvestments.isNotEmpty()) investmentDao.insertAll(DatabaseInitializer.defaultInvestments)
            if (DatabaseInitializer.defaultRecurring.isNotEmpty()) recurringDao.insertAll(DatabaseInitializer.defaultRecurring)
        }
    }

    // Atomic Backup & Restore actions
    suspend fun getFullBackupData(): BackupPayload {
        return database.withTransaction {
            BackupPayload(
                schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION,
                exportedAt = System.currentTimeMillis(),
                accounts = accountDao.getAllAccounts().first(),
                transactions = transactionDao.getAllTransactions().first(),
                budgets = budgetDao.getAllBudgets().first(),
                goals = goalDao.getAllGoals().first(),
                debts = debtDao.getAllDebts().first(),
                assets = assetDao.getAllAssets().first(),
                investments = investmentDao.getAllInvestments().first(),
                recurring = recurringDao.getAllRecurring().first()
            )
        }
    }

    /**
     * Atomically restores all data inside a single SQLite transaction.
     * If any step fails, Room rolls back everything so existing user data is never lost.
     */
    suspend fun restoreBackupData(backup: BackupPayload) {
        require(backup.accounts.isNotEmpty()) { "Backup harus memiliki minimal satu rekening." }
        database.withTransaction {
            accountDao.deleteAll()
            transactionDao.deleteAll()
            budgetDao.deleteAll()
            goalDao.deleteAll()
            debtDao.deleteAll()
            assetDao.deleteAll()
            investmentDao.deleteAll()
            recurringDao.deleteAll()

            accountDao.insertAll(backup.accounts)
            if (backup.transactions.isNotEmpty()) transactionDao.insertAll(backup.transactions)
            if (backup.budgets.isNotEmpty()) budgetDao.insertAll(backup.budgets)
            if (backup.goals.isNotEmpty()) goalDao.insertAll(backup.goals)
            if (backup.debts.isNotEmpty()) debtDao.insertAll(backup.debts)
            if (backup.assets.isNotEmpty()) assetDao.insertAll(backup.assets)
            if (backup.investments.isNotEmpty()) investmentDao.insertAll(backup.investments)
            if (backup.recurring.isNotEmpty()) recurringDao.insertAll(backup.recurring)
        }
    }
}
