package com.nusapersonal.finance.domain

import com.nusapersonal.finance.data.entity.AccountEntity
import com.nusapersonal.finance.data.entity.TransactionEntity

data class PeriodCashflowSummary(
    val income: Long,
    val expense: Long,
    val debtPayment: Long,
    val savings: Long,
    val investment: Long,
    val needsTotal: Long,
    val wantsTotal: Long,
    val expenseByCategory: Map<String, Long>
)

object FinanceCalculator {

    const val TYPE_INCOME = "Income"
    const val TYPE_EXPENSE = "Expense"
    const val TYPE_SAVINGS = "Savings"
    const val TYPE_DEBT_PAYMENT = "Debt Payment"
    const val TYPE_INVESTMENT = "Investment"
    const val TYPE_TRANSFER = "Transfer"
    const val TYPE_ADJUSTMENT = "Adjustment"
    const val CATEGORY_RECONCILIATION = "Penyesuaian Saldo"

    private val needsCategories = setOf(
        "Makanan",
        "Makanan & Minuman",
        "Tagihan",
        "Tagihan & Utilitas",
        "Rumah Tangga",
        "Sewa Kos/Rumah",
        "Pendidikan",
        "Kesehatan",
        "Transportasi"
    )

    /**
     * Calculates current balance per account from initial balances + all Posted transactions.
     * - Transfers strictly require two distinct, existing accounts so total cash is always conserved.
     * - Adjustments apply signed amounts directly to the target account.
     */
    fun calculateAccountBalances(
        accounts: List<AccountEntity>,
        transactions: List<TransactionEntity>
    ): Map<String, Long> {
        val balances = accounts.associate { it.id to it.initialBalance }.toMutableMap()

        transactions
            .asSequence()
            .filter { it.status == "Posted" }
            .forEach { tx ->
                if (!balances.containsKey(tx.accountId)) return@forEach
                val current = balances[tx.accountId] ?: 0L
                val amt = tx.amount

                when (tx.type) {
                    TYPE_INCOME -> balances[tx.accountId] = current + amt
                    TYPE_EXPENSE, TYPE_DEBT_PAYMENT, TYPE_INVESTMENT -> balances[tx.accountId] = current - amt
                    TYPE_SAVINGS -> balances[tx.accountId] = current + amt
                    TYPE_ADJUSTMENT -> balances[tx.accountId] = current + amt
                    TYPE_TRANSFER -> {
                        val destId = tx.transferId
                        if (destId.isNotEmpty() && destId != tx.accountId && balances.containsKey(destId) && amt > 0L) {
                            balances[tx.accountId] = current - amt
                            balances[destId] = (balances[destId] ?: 0L) + amt
                        }
                    }
                }
            }

        return balances
    }

    /**
     * Calculates cashflow summary for a given date range [filterStart..filterEnd].
     * Transfers and balance reconciliation adjustments are excluded so they do not
     * distort real income, expenses, 50/30/20 allocation, or saving rate.
     */
    fun calculatePeriodSummary(
        transactions: List<TransactionEntity>,
        filterStart: String,
        filterEnd: String
    ): PeriodCashflowSummary {
        var income = 0L
        var expense = 0L
        var debtPayment = 0L
        var savings = 0L
        var investment = 0L
        var needsTotal = 0L
        var wantsTotal = 0L
        val expByCat = mutableMapOf<String, Long>()

        transactions
            .asSequence()
            .filter { it.status == "Posted" && it.date in filterStart..filterEnd }
            .filter { it.type != TYPE_ADJUSTMENT && it.type != TYPE_TRANSFER && it.category != CATEGORY_RECONCILIATION }
            .forEach { tx ->
                when (tx.type) {
                    TYPE_INCOME -> income += tx.amount
                    TYPE_EXPENSE -> {
                        expense += tx.amount
                        expByCat[tx.category] = (expByCat[tx.category] ?: 0L) + tx.amount
                        if (tx.category in needsCategories) {
                            needsTotal += tx.amount
                        } else {
                            wantsTotal += tx.amount
                        }
                    }
                    TYPE_DEBT_PAYMENT -> debtPayment += tx.amount
                    TYPE_SAVINGS -> savings += tx.amount
                    TYPE_INVESTMENT -> investment += tx.amount
                }
            }

        return PeriodCashflowSummary(
            income = income,
            expense = expense,
            debtPayment = debtPayment,
            savings = savings,
            investment = investment,
            needsTotal = needsTotal,
            wantsTotal = wantsTotal,
            expenseByCategory = expByCat
        )
    }

    /**
     * Computes reconciliation delta: actualBalance - currentAppBalance.
     * Returns null if no adjustment is needed (diff == 0).
     */
    fun computeReconciliationDelta(currentAppBalance: Long, actualBalance: Long): Long? {
        val diff = actualBalance - currentAppBalance
        return if (diff == 0L) null else diff
    }

    /**
     * Validates whether a transfer transaction is valid.
     */
    fun isValidTransfer(
        sourceAccountId: String,
        destAccountId: String,
        amount: Long,
        validAccountIds: Set<String>
    ): Boolean {
        return amount > 0L &&
            sourceAccountId.isNotBlank() &&
            destAccountId.isNotBlank() &&
            sourceAccountId != destAccountId &&
            sourceAccountId in validAccountIds &&
            destAccountId in validAccountIds
    }
}
