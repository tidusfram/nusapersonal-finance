package com.nusapersonal.finance

import com.nusapersonal.finance.data.database.DatabaseInitializer
import com.nusapersonal.finance.data.entity.AccountEntity
import com.nusapersonal.finance.data.entity.RecurringTransactionEntity
import com.nusapersonal.finance.data.entity.TransactionEntity
import com.nusapersonal.finance.domain.BackupManager
import com.nusapersonal.finance.domain.BackupPayload
import com.nusapersonal.finance.domain.FinanceCalculator
import org.junit.Assert.*
import org.junit.Test

class ReleaseReadinessUnitTest {

    private val sampleAccounts = listOf(
        AccountEntity("ACC-01", "Tunai", "Cash", 1_000_000L),
        AccountEntity("ACC-02", "Bank Utama", "Bank", 5_000_000L),
        AccountEntity("ACC-03", "E-Wallet", "E-Wallet", 500_000L)
    )

    @Test
    fun newInstall_hasNoSampleRecurringTransactions() {
        assertTrue(
            "Instalasi pengguna baru tidak boleh memiliki data contoh transaksi berulang",
            DatabaseInitializer.defaultRecurring.isEmpty()
        )
        assertTrue(DatabaseInitializer.defaultTransactions.isEmpty())
        assertTrue(DatabaseInitializer.defaultAccounts.isNotEmpty())
        assertTrue(DatabaseInitializer.defaultAccounts.all { it.initialBalance == 0L })
    }

    @Test
    fun transfer_movesFundsBetweenDistinctAccountsAndConservesTotalCash() {
        val tx = TransactionEntity(
            id = "TX-1",
            date = "2026-11-26",
            type = FinanceCalculator.TYPE_TRANSFER,
            description = "Top up E-Wallet",
            category = "Dompet Digital",
            accountId = "ACC-02",
            transferId = "ACC-03",
            amount = 750_000L
        )

        val balances = FinanceCalculator.calculateAccountBalances(sampleAccounts, listOf(tx))

        assertEquals(1_000_000L, balances["ACC-01"])
        assertEquals(4_250_000L, balances["ACC-02"])
        assertEquals(1_250_000L, balances["ACC-03"])
        assertEquals(6_500_000L, balances.values.sum())
    }

    @Test
    fun transfer_selfOrInvalidDestination_doesNotLoseFunds() {
        val selfTransfer = TransactionEntity(
            id = "TX-SELF",
            date = "2026-11-26",
            type = FinanceCalculator.TYPE_TRANSFER,
            description = "Invalid self transfer",
            category = "Antar Rekening",
            accountId = "ACC-01",
            transferId = "ACC-01",
            amount = 500_000L
        )
        val missingDestTransfer = TransactionEntity(
            id = "TX-BAD-DEST",
            date = "2026-11-26",
            type = FinanceCalculator.TYPE_TRANSFER,
            description = "Invalid dest",
            category = "Antar Rekening",
            accountId = "ACC-02",
            transferId = "ACC-UNKNOWN",
            amount = 500_000L
        )

        val balances = FinanceCalculator.calculateAccountBalances(sampleAccounts, listOf(selfTransfer, missingDestTransfer))

        assertEquals(1_000_000L, balances["ACC-01"])
        assertEquals(5_000_000L, balances["ACC-02"])
        assertEquals(500_000L, balances["ACC-03"])
        assertFalse(balances.containsKey("ACC-UNKNOWN"))
    }

    @Test
    fun reconciliation_adjustsBalanceWithoutPollutingCashflowSummary() {
        val incomeTx = TransactionEntity(
            id = "TX-INC",
            date = "2026-11-05",
            type = FinanceCalculator.TYPE_INCOME,
            description = "Gaji",
            category = "Gaji",
            accountId = "ACC-02",
            amount = 10_000_000L
        )
        val expenseTx = TransactionEntity(
            id = "TX-EXP",
            date = "2026-11-10",
            type = FinanceCalculator.TYPE_EXPENSE,
            description = "Makan",
            category = "Makanan",
            accountId = "ACC-01",
            amount = 200_000L
        )
        val negativeReconcile = TransactionEntity(
            id = "TX-ADJ-1",
            date = "2026-11-26",
            type = FinanceCalculator.TYPE_ADJUSTMENT,
            description = "Penyesuaian Saldo (-Rp 50.000)",
            category = FinanceCalculator.CATEGORY_RECONCILIATION,
            accountId = "ACC-01",
            amount = -50_000L
        )
        val positiveReconcile = TransactionEntity(
            id = "TX-ADJ-2",
            date = "2026-11-26",
            type = FinanceCalculator.TYPE_ADJUSTMENT,
            description = "Penyesuaian Saldo (+Rp 100.000)",
            category = FinanceCalculator.CATEGORY_RECONCILIATION,
            accountId = "ACC-03",
            amount = 100_000L
        )

        val allTx = listOf(incomeTx, expenseTx, negativeReconcile, positiveReconcile)
        val balances = FinanceCalculator.calculateAccountBalances(sampleAccounts, allTx)
        val summary = FinanceCalculator.calculatePeriodSummary(allTx, "2026-11-01", "2026-11-31")

        // Balances reflect the adjustments accurately
        assertEquals(750_000L, balances["ACC-01"]) // 1.000.000 - 200.000 - 50.000
        assertEquals(15_000_000L, balances["ACC-02"]) // 5.000.000 + 10.000.000
        assertEquals(600_000L, balances["ACC-03"]) // 500.000 + 100.000

        // Period summary excludes adjustments so income/expense/wants are unaffected
        assertEquals(10_000_000L, summary.income)
        assertEquals(200_000L, summary.expense)
        assertEquals(200_000L, summary.needsTotal)
        assertEquals(0L, summary.wantsTotal)
    }

    @Test
    fun backupAndRestore_validPayloadRoundTripsSafely() {
        val payload = BackupPayload(
            accounts = sampleAccounts,
            transactions = listOf(
                TransactionEntity("TX-1", "2026-11-26", "Income", "Bonus", "Bonus", "ACC-02", 2_000_000L)
            ),
            recurring = listOf(
                RecurringTransactionEntity("REC-1", "Internet", 350_000L, "Expense", "Tagihan", "ACC-02", "Bulanan", "2026-12-01")
            )
        )

        val json = BackupManager.serialize(payload)
        val parsedResult = BackupManager.parseAndValidate(json)

        assertTrue(parsedResult.isSuccess)
        val restored = parsedResult.getOrThrow()
        assertEquals(3, restored.accounts.size)
        assertEquals(1, restored.transactions.size)
        assertEquals(1, restored.recurring.size)
        assertEquals(2_000_000L, restored.transactions.first().amount)
    }

    @Test
    fun backupAndRestore_rejectsInvalidOrEmptyJsonToPreventDataLoss() {
        assertTrue(BackupManager.parseAndValidate("").isFailure)
        assertTrue(BackupManager.parseAndValidate("not-json").isFailure)
        assertTrue(BackupManager.parseAndValidate("{}").isFailure)
        assertTrue(BackupManager.parseAndValidate("""{"accounts": []}""").isFailure)
        assertTrue(BackupManager.parseAndValidate("""{"accounts": null}""").isFailure)
    }
}
