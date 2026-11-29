package com.nusapersonal.finance.data.database

import com.nusapersonal.finance.data.entity.*

object DatabaseInitializer {

    val defaultAccounts = listOf(
        AccountEntity("ACC-01", "Tunai", "Cash", 0L),
        AccountEntity("ACC-02", "Rekening Bank Utama", "Bank", 0L),
        AccountEntity("ACC-03", "E-Wallet", "E-Wallet", 0L),
        AccountEntity("ACC-04", "Tabungan", "Savings", 0L)
    )

    val defaultTransactions = emptyList<TransactionEntity>()

    val defaultBudgets = emptyList<BudgetEntity>()

    val defaultGoals = emptyList<GoalEntity>()

    val defaultDebts = emptyList<DebtEntity>()

    val defaultAssets = emptyList<AssetEntity>()

    val defaultInvestments = emptyList<InvestmentEntity>()

    // Empty by default for clean new-user installations (no sample recurring transactions)
    val defaultRecurring = emptyList<RecurringTransactionEntity>()
}
