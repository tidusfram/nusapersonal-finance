package com.nusapersonal.finance.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recurring_transactions")
data class RecurringTransactionEntity(
    @PrimaryKey
    val id: String,
    val description: String,
    val amount: Long,
    val type: String, // Income, Expense, Savings, Debt Payment, Investment
    val category: String,
    val accountId: String,
    val frequency: String, // Harian, Mingguan, Bulanan
    val nextDueDate: String, // YYYY-MM-DD
    val party: String = "",
    val isActive: Boolean = true
)
