package com.nusapersonal.finance.domain

import androidx.annotation.Keep
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.annotations.SerializedName
import com.nusapersonal.finance.data.entity.*

@Keep
data class BackupPayload(
    @SerializedName("schemaVersion")
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    @SerializedName("exportedAt")
    val exportedAt: Long = System.currentTimeMillis(),
    @SerializedName("accounts")
    val accounts: List<AccountEntity> = emptyList(),
    @SerializedName("transactions")
    val transactions: List<TransactionEntity> = emptyList(),
    @SerializedName("budgets")
    val budgets: List<BudgetEntity> = emptyList(),
    @SerializedName("goals")
    val goals: List<GoalEntity> = emptyList(),
    @SerializedName("debts")
    val debts: List<DebtEntity> = emptyList(),
    @SerializedName("assets")
    val assets: List<AssetEntity> = emptyList(),
    @SerializedName("investments")
    val investments: List<InvestmentEntity> = emptyList(),
    @SerializedName("recurring")
    val recurring: List<RecurringTransactionEntity> = emptyList()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}

@Keep
private data class RawBackupDto(
    @SerializedName("schemaVersion") val schemaVersion: Int? = null,
    @SerializedName("exportedAt") val exportedAt: Long? = null,
    @SerializedName("accounts") val accounts: List<AccountEntity?>? = null,
    @SerializedName("transactions") val transactions: List<TransactionEntity?>? = null,
    @SerializedName("budgets") val budgets: List<BudgetEntity?>? = null,
    @SerializedName("goals") val goals: List<GoalEntity?>? = null,
    @SerializedName("debts") val debts: List<DebtEntity?>? = null,
    @SerializedName("assets") val assets: List<AssetEntity?>? = null,
    @SerializedName("investments") val investments: List<InvestmentEntity?>? = null,
    @SerializedName("recurring") val recurring: List<RecurringTransactionEntity?>? = null
)

object BackupManager {

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    fun serialize(payload: BackupPayload): String {
        return gson.toJson(payload)
    }

    /**
     * Parses and strictly validates a backup JSON string before touching the database.
     * Prevents data loss caused by invalid/corrupted files, missing fields, or Gson null injection.
     */
    fun parseAndValidate(jsonString: String): Result<BackupPayload> {
        if (jsonString.isBlank()) {
            return Result.failure(IllegalArgumentException("File backup kosong."))
        }

        return try {
            val element = JsonParser.parseString(jsonString)
            if (!element.isJsonObject) {
                return Result.failure(IllegalArgumentException("Format JSON tidak valid: root harus berupa objek."))
            }

            val jsonObj = element.asJsonObject
            if (!jsonObj.has("accounts")) {
                return Result.failure(IllegalArgumentException("File backup tidak valid: data rekening (accounts) tidak ditemukan."))
            }

            val raw = gson.fromJson(jsonObj, RawBackupDto::class.java)
                ?: return Result.failure(IllegalArgumentException("Gagal membaca isi file backup."))

            val accounts = raw.accounts?.filterNotNull()?.filter { it.id.isNotBlank() } ?: emptyList()
            if (accounts.isEmpty()) {
                return Result.failure(IllegalArgumentException("File backup tidak memiliki rekening yang valid. Pemulihan dibatalkan agar data tidak hilang."))
            }

            val transactions = raw.transactions?.filterNotNull()?.filter { it.id.isNotBlank() } ?: emptyList()
            val budgets = raw.budgets?.filterNotNull() ?: emptyList()
            val goals = raw.goals?.filterNotNull()?.filter { it.id.isNotBlank() } ?: emptyList()
            val debts = raw.debts?.filterNotNull()?.filter { it.id.isNotBlank() } ?: emptyList()
            val assets = raw.assets?.filterNotNull()?.filter { it.id.isNotBlank() } ?: emptyList()
            val investments = raw.investments?.filterNotNull()?.filter { it.id.isNotBlank() } ?: emptyList()
            val recurring = raw.recurring?.filterNotNull()?.filter { it.id.isNotBlank() } ?: emptyList()

            Result.success(
                BackupPayload(
                    schemaVersion = raw.schemaVersion ?: 1,
                    exportedAt = raw.exportedAt ?: System.currentTimeMillis(),
                    accounts = accounts,
                    transactions = transactions,
                    budgets = budgets,
                    goals = goals,
                    debts = debts,
                    assets = assets,
                    investments = investments,
                    recurring = recurring
                )
            )
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("File backup rusak atau format JSON tidak dikenali: ${e.message}"))
        }
    }
}
