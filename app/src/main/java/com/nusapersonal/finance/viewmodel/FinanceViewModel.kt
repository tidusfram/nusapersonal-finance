package com.nusapersonal.finance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nusapersonal.finance.data.entity.*
import com.nusapersonal.finance.data.repository.FinanceRepository
import com.nusapersonal.finance.domain.BackupManager
import com.nusapersonal.finance.domain.FinanceCalculator
import com.nusapersonal.finance.ui.components.CurrencyFormatter
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

enum class ReportPeriodType(val label: String) {
    DAILY("Harian"),
    WEEKLY("Mingguan"),
    MONTHLY("Bulanan"),
    YEARLY("Tahunan"),
    CUSTOM("Custom Tanggal"),
    ALL_TIME("Semua Waktu")
}

data class FinancialHealthAnalysis(
    val needsAmount: Long = 0,
    val needsPct: Double = 0.0,
    val wantsAmount: Long = 0,
    val wantsPct: Double = 0.0,
    val savingsAmount: Long = 0,
    val savingsPct: Double = 0.0,
    val emergencyFundMonths: Double = 0.0,
    val emergencyFundStatus: String = "Normal",
    val debtServiceRatio: Double = 0.0,
    val dsrStatus: String = "Aman",
    val healthScore: Int = 100,
    val healthRating: String = "Prima",
    val topExpenses: List<Pair<String, Long>> = emptyList(),
    val momExpenseChangePct: Double = 0.0,
    val projectedEomBalance: Long = 0,
    val recommendations: List<String> = emptyList()
)

data class FinanceUiState(
    val activePeriodType: ReportPeriodType = ReportPeriodType.MONTHLY,
    val activePeriodLabel: String = "",
    val activePeriod: String = "2026-11",
    val customStartDate: String = "",
    val customEndDate: String = "",
    val accounts: List<AccountEntity> = emptyList(),
    val accountBalances: Map<String, Long> = emptyMap(),
    val transactions: List<TransactionEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val debts: List<DebtEntity> = emptyList(),
    val assets: List<AssetEntity> = emptyList(),
    val investments: List<InvestmentEntity> = emptyList(),
    val recurringTransactions: List<RecurringTransactionEntity> = emptyList(),
    val monthlyIncome: Long = 0,
    val monthlyExpense: Long = 0,
    val monthlyDebtPayment: Long = 0,
    val monthlySavings: Long = 0,
    val monthlyInvestment: Long = 0,
    val netCashflow: Long = 0,
    val availableCashflow: Long = 0,
    val savingRate: Double = 0.0,
    val totalCash: Long = 0,
    val totalAssets: Long = 0,
    val totalInvestments: Long = 0,
    val totalDebts: Long = 0,
    val netWorth: Long = 0,
    val expenseByCategory: Map<String, Long> = emptyMap(),
    val financialAnalysis: FinancialHealthAnalysis = FinancialHealthAnalysis()
)

class FinanceViewModel(private val repository: FinanceRepository) : ViewModel() {

    private val _activePeriodType = MutableStateFlow(ReportPeriodType.MONTHLY)
    private val _currentDate = MutableStateFlow(Date())
    private val _customStartDate = MutableStateFlow("")
    private val _customEndDate = MutableStateFlow("")

    val activePeriodType: StateFlow<ReportPeriodType> = _activePeriodType.asStateFlow()

    private val _uiState = MutableStateFlow(FinanceUiState())
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()

    init {
        observeData()
        processDueRecurringTransactions()
    }

    private data class PeriodConfig(
        val type: ReportPeriodType,
        val date: Date,
        val start: String,
        val end: String
    )

    private data class CoreData(
        val config: PeriodConfig,
        val accounts: List<AccountEntity>,
        val transactions: List<TransactionEntity>,
        val budgets: List<BudgetEntity>
    )

    private data class AdditionalData(
        val goals: List<GoalEntity>,
        val debts: List<DebtEntity>,
        val assets: List<AssetEntity>,
        val investments: List<InvestmentEntity>,
        val recurring: List<RecurringTransactionEntity>
    )

    private fun observeData() {
        val periodConfigFlow = combine(
            _activePeriodType,
            _currentDate,
            _customStartDate,
            _customEndDate
        ) { pType, date, cStart, cEnd ->
            PeriodConfig(pType, date, cStart, cEnd)
        }

        val coreFlow = combine(
            periodConfigFlow,
            repository.allAccounts,
            repository.allTransactions,
            repository.getAllBudgets()
        ) { config, accounts, transactions, budgets ->
            CoreData(config, accounts, transactions, budgets)
        }

        val additionalFlow = combine(
            repository.allGoals,
            repository.allDebts,
            repository.allAssets,
            repository.allInvestments,
            repository.allRecurring
        ) { goals, debts, assets, investments, recurring ->
            AdditionalData(goals, debts, assets, investments, recurring)
        }

        combine(coreFlow, additionalFlow) { core, additional ->
            val pType = core.config.type
            val date = core.config.date
            val cStart = core.config.start
            val cEnd = core.config.end

            val cal = Calendar.getInstance().apply { time = date }
            val fallbackPeriodStr = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(date)

            val label = when (pType) {
                ReportPeriodType.DAILY -> SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(date)
                ReportPeriodType.WEEKLY -> "Minggu ke-${cal.get(Calendar.WEEK_OF_MONTH)} ${SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(date)}"
                ReportPeriodType.MONTHLY -> SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(date)
                ReportPeriodType.YEARLY -> SimpleDateFormat("yyyy", Locale.getDefault()).format(date)
                ReportPeriodType.CUSTOM -> if (cStart.isNotEmpty() && cEnd.isNotEmpty()) "$cStart s/d $cEnd" else "Custom Date"
                ReportPeriodType.ALL_TIME -> "Semua Waktu"
            }

            val filterStart: String
            val filterEnd: String
            when (pType) {
                ReportPeriodType.DAILY -> {
                    val d = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
                    filterStart = d; filterEnd = d
                }
                ReportPeriodType.WEEKLY -> {
                    val c = Calendar.getInstance().apply { time = date }
                    c.set(Calendar.DAY_OF_WEEK, c.firstDayOfWeek)
                    filterStart = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(c.time)
                    c.add(Calendar.DAY_OF_WEEK, 6)
                    filterEnd = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(c.time)
                }
                ReportPeriodType.MONTHLY -> {
                    filterStart = "$fallbackPeriodStr-01"
                    filterEnd = "$fallbackPeriodStr-31"
                }
                ReportPeriodType.YEARLY -> {
                    val y = SimpleDateFormat("yyyy", Locale.getDefault()).format(date)
                    filterStart = "$y-01-01"
                    filterEnd = "$y-12-31"
                }
                ReportPeriodType.CUSTOM -> {
                    filterStart = cStart.ifEmpty { "0000-00-00" }
                    filterEnd = cEnd.ifEmpty { "9999-99-99" }
                }
                ReportPeriodType.ALL_TIME -> {
                    filterStart = "0000-00-00"
                    filterEnd = "9999-99-99"
                }
            }

            val accounts = core.accounts
            val transactions = core.transactions
            val budgets = core.budgets
            val goals = additional.goals
            val debts = additional.debts
            val assets = additional.assets
            val investments = additional.investments
            val recurring = additional.recurring

            // 1. Calculate Account Balances safely via FinanceCalculator
            val balances = FinanceCalculator.calculateAccountBalances(accounts, transactions)

            // 2. Calculate Period Summary (excludes Transfers & Balance Adjustments)
            val summary = FinanceCalculator.calculatePeriodSummary(transactions, filterStart, filterEnd)
            val income = summary.income
            val expense = summary.expense
            val debtPayment = summary.debtPayment
            val savings = summary.savings
            val investment = summary.investment
            val needsTotal = summary.needsTotal
            val wantsTotal = summary.wantsTotal
            val expByCat = summary.expenseByCategory

            val netCash = income - expense
            val available = income - (expense + debtPayment + savings + investment)
            val sRate = if (income > 0) ((savings + investment).toDouble() / income.toDouble()) * 100.0 else 0.0

            // 3. Net Worth Calculation
            val cashTotal = balances.values.sum()
            val assetsTotal = assets.sumOf { it.currentValue }
            val investmentsTotal = investments.sumOf { it.currentValue }
            val debtsTotal = debts.sumOf { it.remainingAmount }
            val totalNetWorth = (cashTotal + assetsTotal + investmentsTotal) - debtsTotal

            // 4. Financial Health AI Analysis Calculation
            val savingsInvestTotal = savings + investment
            val totalAllocated = needsTotal + wantsTotal + savingsInvestTotal
            val needsPct = if (totalAllocated > 0) (needsTotal.toDouble() / totalAllocated.toDouble()) * 100.0 else 0.0
            val wantsPct = if (totalAllocated > 0) (wantsTotal.toDouble() / totalAllocated.toDouble()) * 100.0 else 0.0
            val savingsPct = if (totalAllocated > 0) (savingsInvestTotal.toDouble() / totalAllocated.toDouble()) * 100.0 else 0.0

            val avgMonthlyExpense = if (expense > 0) expense.toDouble() else 1.0
            val efMonths = if (expense > 0) cashTotal.toDouble() / avgMonthlyExpense else 0.0
            val efStatus = when {
                efMonths >= 6.0 -> "Aman"
                efMonths >= 3.0 -> "Waspada"
                else -> "Bahaya"
            }

            val dsr = if (income > 0) (debtPayment.toDouble() / income.toDouble()) * 100.0 else 0.0
            val dsrStatus = when {
                dsr <= 30.0 -> "Aman"
                dsr <= 35.0 -> "Waspada"
                else -> "Bahaya"
            }

            var score = 50
            if (sRate >= 20.0) score += 20 else if (sRate >= 10.0) score += 10
            if (dsr <= 30.0) score += 15
            if (efMonths >= 6.0) score += 15 else if (efMonths >= 3.0) score += 10
            if (netCash > 0) score += 10
            score = score.coerceIn(0, 100)

            val rating = when {
                score >= 80 -> "Prima"
                score >= 65 -> "Baik"
                score >= 50 -> "Waspada"
                else -> "Bahaya"
            }

            // Calculate Top 3 Expense Categories
            val topExpenses = expByCat.entries
                .sortedByDescending { it.value }
                .take(3)
                .map { Pair(it.key, it.value) }

            // Calculate MoM % change compared to previous month
            val prevCal = Calendar.getInstance().apply {
                time = date
                add(Calendar.MONTH, -1)
            }
            val prevMonthStr = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(prevCal.time)
            val prevSummary = FinanceCalculator.calculatePeriodSummary(transactions, "$prevMonthStr-01", "$prevMonthStr-31")
            val prevExpense = prevSummary.expense
            val momExpenseChangePct = if (prevExpense > 0L) {
                ((expense.toDouble() - prevExpense.toDouble()) / prevExpense.toDouble()) * 100.0
            } else 0.0

            // Calculate End-of-Month projected cash balance
            val todayCal = Calendar.getInstance()
            val dayOfMonth = todayCal.get(Calendar.DAY_OF_MONTH)
            val maxDaysInMonth = todayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val remainingDays = (maxDaysInMonth - dayOfMonth).coerceAtLeast(0)
            val dailyBurnRate = if (dayOfMonth > 0) expense.toDouble() / dayOfMonth.toDouble() else 0.0
            val projectedRemainingExpense = (dailyBurnRate * remainingDays).toLong()
            val projectedEomBalance = cashTotal - projectedRemainingExpense

            val recommendations = mutableListOf<String>()
            if (dsr > 30.0) {
                recommendations.add("Cicilan utang Anda (${String.format(Locale.US, "%.1f", dsr)}%) melebihi batas aman 30%. Prioritaskan pelunasan utang.")
            }
            if (expense > 0 && efMonths < 3.0) {
                recommendations.add("Dana darurat Anda baru cukup untuk ${String.format(Locale.US, "%.1f", efMonths)} bulan. Alokasikan lebih banyak ke tabungan kas.")
            }
            if (needsPct > 50.0) {
                recommendations.add("Pengeluaran kebutuhan pokok (${needsPct.toInt()}%) melebihi 50%. Evaluasi tagihan dan belanja rutin.")
            }
            if (sRate < 20.0 && income > 0) {
                recommendations.add("Tingkatkan tabungan & investasi hingga minimal 20% dari total pemasukan.")
            }
            if (topExpenses.isNotEmpty()) {
                val topCat = topExpenses.first()
                recommendations.add("Pengeluaran terbesar bulan ini: ${topCat.first} (${com.nusapersonal.finance.ui.components.CurrencyFormatter.formatRupiah(topCat.second)}). Pertimbangkan efisiensi di kategori ini.")
            }
            if (recommendations.isEmpty()) {
                recommendations.add("Keuangan Anda dalam kondisi sangat baik dan seimbang! Pertahankan pola ini.")
            }

            val analysis = FinancialHealthAnalysis(
                needsAmount = needsTotal,
                needsPct = needsPct,
                wantsAmount = wantsTotal,
                wantsPct = wantsPct,
                savingsAmount = savingsInvestTotal,
                savingsPct = savingsPct,
                emergencyFundMonths = efMonths,
                emergencyFundStatus = efStatus,
                debtServiceRatio = dsr,
                dsrStatus = dsrStatus,
                healthScore = score,
                healthRating = rating,
                topExpenses = topExpenses,
                momExpenseChangePct = momExpenseChangePct,
                projectedEomBalance = projectedEomBalance,
                recommendations = recommendations
            )

            FinanceUiState(
                activePeriodType = pType,
                activePeriodLabel = label,
                activePeriod = fallbackPeriodStr,
                customStartDate = cStart,
                customEndDate = cEnd,
                accounts = accounts,
                accountBalances = balances,
                transactions = transactions,
                budgets = budgets.filter { it.period == fallbackPeriodStr }.ifEmpty { budgets },
                goals = goals,
                debts = debts,
                assets = assets,
                investments = investments,
                recurringTransactions = recurring,
                monthlyIncome = income,
                monthlyExpense = expense,
                monthlyDebtPayment = debtPayment,
                monthlySavings = savings,
                monthlyInvestment = investment,
                netCashflow = netCash,
                availableCashflow = available,
                savingRate = sRate,
                totalCash = cashTotal,
                totalAssets = assetsTotal,
                totalInvestments = investmentsTotal,
                totalDebts = debtsTotal,
                netWorth = totalNetWorth,
                expenseByCategory = expByCat,
                financialAnalysis = analysis
            )
        }.onEach { state ->
            _uiState.value = state
        }.launchIn(viewModelScope)
    }

    fun setPeriodType(type: ReportPeriodType) {
        _activePeriodType.value = type
    }

    fun setCustomPeriod(startDate: String, endDate: String) {
        _customStartDate.value = startDate
        _customEndDate.value = endDate
        _activePeriodType.value = ReportPeriodType.CUSTOM
    }

    fun shiftPeriod(amount: Int) {
        val cal = Calendar.getInstance().apply { time = _currentDate.value }
        when (_activePeriodType.value) {
            ReportPeriodType.DAILY -> cal.add(Calendar.DATE, amount)
            ReportPeriodType.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, amount)
            ReportPeriodType.MONTHLY -> cal.add(Calendar.MONTH, amount)
            ReportPeriodType.YEARLY -> cal.add(Calendar.YEAR, amount)
            else -> return
        }
        _currentDate.value = cal.time
    }

    // Balance Reconciliation (uses dedicated Adjustment type so it does not pollute Income/Expense stats)
    fun reconcileAccountBalance(accountId: String, actualBalance: Long, notes: String) {
        viewModelScope.launch {
            val currentAppBalance = _uiState.value.accountBalances[accountId] ?: return@launch
            val diff = FinanceCalculator.computeReconciliationDelta(currentAppBalance, actualBalance) ?: return@launch

            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val absAmount = abs(diff)
            val sign = if (diff > 0) "+" else "-"
            val desc = "Penyesuaian Saldo ($sign${CurrencyFormatter.formatRupiah(absAmount)})"

            val tx = TransactionEntity(
                id = "TX-ADJ-" + UUID.randomUUID().toString().take(8),
                date = todayStr,
                type = FinanceCalculator.TYPE_ADJUSTMENT,
                description = desc,
                category = FinanceCalculator.CATEGORY_RECONCILIATION,
                accountId = accountId,
                amount = diff, // Signed adjustment delta
                party = "Rekonsiliasi Internal",
                status = "Posted",
                notes = notes
            )
            repository.insertTransaction(tx)
        }
    }

    // Process Due Recurring Transactions
    fun processDueRecurringTransactions() {
        viewModelScope.launch {
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val activeRecurring = repository.getActiveRecurring()

            for (rec in activeRecurring) {
                if (rec.nextDueDate <= todayStr) {
                    val txId = "TX-AUTO-" + UUID.randomUUID().toString().take(8)
                    val tx = TransactionEntity(
                        id = txId,
                        date = rec.nextDueDate,
                        type = rec.type,
                        description = "[Otomatis] ${rec.description}",
                        category = rec.category,
                        accountId = rec.accountId,
                        amount = rec.amount,
                        party = rec.party,
                        status = "Posted",
                        notes = "Diproses otomatis dari transaksi berulang (${rec.frequency})"
                    )
                    repository.insertTransaction(tx)

                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val dueDate = try { sdf.parse(rec.nextDueDate) } catch (e: Exception) { Date() }
                    val cal = Calendar.getInstance().apply { time = dueDate ?: Date() }
                    when (rec.frequency) {
                        "Harian" -> cal.add(Calendar.DATE, 1)
                        "Mingguan" -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                        "Bulanan" -> cal.add(Calendar.MONTH, 1)
                        else -> cal.add(Calendar.MONTH, 1)
                    }
                    val newDueDateStr = sdf.format(cal.time)
                    val updatedRec = rec.copy(nextDueDate = newDueDateStr)
                    repository.updateRecurring(updatedRec)
                }
            }
        }
    }

    fun addRecurringTransaction(
        description: String,
        amount: Long,
        type: String,
        category: String,
        accountId: String,
        frequency: String,
        nextDueDate: String,
        party: String
    ) {
        viewModelScope.launch {
            val recId = "REC-" + UUID.randomUUID().toString().take(8)
            val rec = RecurringTransactionEntity(
                id = recId,
                description = description,
                amount = amount,
                type = type,
                category = category,
                accountId = accountId,
                frequency = frequency,
                nextDueDate = nextDueDate,
                party = party
            )
            repository.insertRecurring(rec)
            processDueRecurringTransactions()
        }
    }

    fun deleteRecurringTransaction(recurring: RecurringTransactionEntity) {
        viewModelScope.launch {
            repository.deleteRecurring(recurring)
        }
    }

    fun addTransaction(
        type: String,
        category: String,
        accountId: String,
        date: String,
        amount: Long,
        desc: String,
        party: String,
        notes: String,
        receiptImage: String = "",
        transferId: String = ""
    ) {
        viewModelScope.launch {
            if (amount <= 0L) return@launch
            if (type == FinanceCalculator.TYPE_TRANSFER) {
                val validIds = _uiState.value.accounts.map { it.id }.toSet()
                if (!FinanceCalculator.isValidTransfer(accountId, transferId, amount, validIds)) {
                    return@launch
                }
            }

            val newId = "TX-" + UUID.randomUUID().toString().take(8)
            val tx = TransactionEntity(
                id = newId,
                date = date,
                type = type,
                description = desc.ifBlank { category },
                category = category,
                accountId = accountId,
                amount = amount,
                party = party,
                status = "Posted",
                notes = notes,
                receiptImage = receiptImage,
                transferId = if (type == FinanceCalculator.TYPE_TRANSFER) transferId else ""
            )
            repository.insertTransaction(tx)
        }
    }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(tx)
        }
    }

    fun addFundsToGoal(goalId: String, amount: Long) {
        viewModelScope.launch {
            repository.addFundsToGoal(goalId, amount)
        }
    }

    fun resetToDefaultSimulation() {
        viewModelScope.launch {
            repository.resetToDefaultSimulation()
        }
    }

    suspend fun getBackupJsonString(): String {
        val backupData = repository.getFullBackupData()
        return BackupManager.serialize(backupData)
    }

    suspend fun restoreFromJson(jsonString: String): Result<String> {
        val parsed = BackupManager.parseAndValidate(jsonString)
        return parsed.fold(
            onSuccess = { payload ->
                try {
                    repository.restoreBackupData(payload)
                    Result.success("Data berhasil dipulihkan (${payload.accounts.size} rekening, ${payload.transactions.size} transaksi).")
                } catch (e: Exception) {
                    Result.failure(Exception("Gagal menulis data ke database. Data lama Anda tetap aman. (${e.message})"))
                }
            },
            onFailure = { error ->
                Result.failure(error)
            }
        )
    }
}

class FinanceViewModelFactory(private val repository: FinanceRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FinanceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
