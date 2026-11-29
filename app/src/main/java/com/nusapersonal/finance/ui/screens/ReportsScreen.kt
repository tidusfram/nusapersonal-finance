package com.nusapersonal.finance.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nusapersonal.finance.ui.components.CurrencyFormatter
import com.nusapersonal.finance.ui.components.FinancialAnalysisCard
import com.nusapersonal.finance.ui.components.HelpSupportDialog
import com.nusapersonal.finance.ui.components.PrivacyPolicyDialog
import com.nusapersonal.finance.ui.theme.*
import com.nusapersonal.finance.viewmodel.FinanceUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

@Composable
fun ReportsScreen(
    state: FinanceUiState,
    onResetSimulation: () -> Unit,
    onExportBackup: suspend () -> String,
    onRestoreBackup: suspend (String) -> Result<String>
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showResetDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }

    // Launcher for Exporting JSON Backup
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            coroutineScope.launch {
                try {
                    val jsonString = onExportBackup()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(it, "wt")?.use { outputStream ->
                            OutputStreamWriter(outputStream, Charsets.UTF_8).use { writer ->
                                writer.write(jsonString)
                                writer.flush()
                            }
                        } ?: throw IllegalStateException("Tidak dapat membuka file tujuan.")
                    }
                    Toast.makeText(context, "Backup berhasil disimpan dengan aman.", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Gagal menyimpan backup: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Launcher for Importing JSON Backup (reads safely, then asks confirmation before replacing DB)
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            coroutineScope.launch {
                try {
                    val jsonString = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(it)?.use { inputStream ->
                            BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
                                reader.readText()
                            }
                        } ?: throw IllegalStateException("File tidak dapat dibaca.")
                    }
                    if (jsonString.isBlank()) {
                        Toast.makeText(context, "File backup kosong. Data Anda tetap aman.", Toast.LENGTH_LONG).show()
                    } else {
                        pendingRestoreJson = jsonString
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Gagal membaca file backup: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Confirmation dialog before restoring backup
    pendingRestoreJson?.let { jsonToRestore ->
        AlertDialog(
            onDismissRequest = { pendingRestoreJson = null },
            containerColor = SurfaceDark,
            title = { Text("Pulihkan Data Backup?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Data saat ini akan diganti dengan isi file backup secara atomik. Jika file backup rusak atau tidak valid, pemulihan dibatalkan otomatis dan data lama Anda tetap aman.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingRestoreJson = null
                        coroutineScope.launch {
                            val result = onRestoreBackup(jsonToRestore)
                            result.onSuccess { msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }.onFailure { err ->
                                Toast.makeText(
                                    context,
                                    err.message ?: "Gagal memulihkan data. Data lama tetap aman.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Ya, Pulihkan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreJson = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Reset Semua Data?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Seluruh transaksi, anggaran, target, utang, aset, dan transaksi berulang akan dihapus dan dikembalikan ke kondisi awal (rekening kosong). Pastikan Anda sudah mencadangkan data terlebih dahulu.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetSimulation()
                        showResetDialog = false
                        Toast.makeText(context, "Data berhasil direset ke kondisi awal.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseExpense)
                ) {
                    Text("Ya, Reset Data", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showPrivacyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
    }

    if (showHelpDialog) {
        HelpSupportDialog(onDismiss = { showHelpDialog = false })
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp)
    ) {
        // 0. Financial Health AI Analysis Card
        item {
            FinancialAnalysisCard(analysis = state.financialAnalysis)
        }

        // 1. Laporan Arus Kas Bulanan
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "RINGKASAN LAPORAN ARUS KAS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    ReportRow("Total Pemasukan (Income)", CurrencyFormatter.formatRupiah(state.monthlyIncome), EmeraldLight)
                    ReportRow("Total Pengeluaran (Expense)", CurrencyFormatter.formatRupiah(state.monthlyExpense), RoseExpense)
                    ReportRow("Pembayaran Cicilan Utang", CurrencyFormatter.formatRupiah(state.monthlyDebtPayment), AmberWarning)
                    ReportRow("Setoran Alokasi Tabungan", CurrencyFormatter.formatRupiah(state.monthlySavings), BlueSavings)
                    ReportRow("Investasi Dibeli", CurrencyFormatter.formatRupiah(state.monthlyInvestment), PurpleInvest)

                    HorizontalDivider(color = BorderDark)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Arus Kas Tersedia", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                        Text(
                            CurrencyFormatter.formatRupiah(state.availableCashflow),
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = if (state.availableCashflow >= 0) EmeraldLight else RoseExpense
                        )
                    }
                }
            }
        }

        // 2. Neraca Kekayaan Bersih (Net Worth)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "NERACA KEKAYAAN BERSIH (NET WORTH)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    ReportRow("Total Kas & Rekening Bank", CurrencyFormatter.formatRupiah(state.totalCash), TextPrimary)
                    ReportRow("Total Nilai Aset Fisik", CurrencyFormatter.formatRupiah(state.totalAssets), TextPrimary)
                    ReportRow("Total Nilai Portofolio Investasi", CurrencyFormatter.formatRupiah(state.totalInvestments), TextPrimary)
                    ReportRow("Dikurangi: Total Sisa Utang", "- " + CurrencyFormatter.formatRupiah(state.totalDebts), RoseExpense)

                    HorizontalDivider(color = BorderDark)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Net Worth Bersih", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                        Text(
                            CurrencyFormatter.formatRupiah(state.netWorth),
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = if (state.netWorth >= 0) EmeraldLight else RoseExpense
                        )
                    }
                }
            }
        }

        // 3. Database Backup, Restore & Reset
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { createDocumentLauncher.launch("NusaFinance_Backup.json") },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("💾 Cadangkan Data (Ekspor JSON)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = { openDocumentLauncher.launch(arrayOf("application/json", "*/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📂 Pulihkan Data (Impor JSON)", color = EmeraldLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = { showResetDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = BackgroundDark),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🔄 Reset Semua Data ke Kondisi Awal", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 4. Privacy Policy, Help & User Support
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "PRIVASI, BANTUAN & DUKUNGAN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    OutlinedButton(
                        onClick = { showPrivacyDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🔒 Kebijakan Privasi & Pengumpulan Data", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = { showHelpDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("❓ Pusat Bantuan & Kontak Dukungan", color = EmeraldLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // 5. Workflows Guide
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "ALUR KERJA FINANSIAL (WORKFLOW)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    WorkflowItem("Harian", "1. Catat Transaksi", "Masukkan pemasukan/pengeluaran segera setelah terjadi.")
                    WorkflowItem("Harian", "2. Klasifikasi Tepat", "Bedakan expense, savings, debt payment, investment, transfer.")
                    WorkflowItem("Mingguan", "3. Review Budget", "Periksa kategori yang mendekati batas anggaran 80%.")
                    WorkflowItem("Mingguan", "4. Review Tagihan", "Periksa tanggal jatuh tempo dan cicilan utang.")
                    WorkflowItem("Bulanan", "5. Rekonsiliasi & Net Worth", "Kunci transaksi bulan tersebut dan periksa pertumbuhan kekayaan.")
                }
            }
        }
    }
}

@Composable
fun ReportRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = TextSecondary)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
fun WorkflowItem(freq: String, title: String, desc: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EmeraldLight)
            Text(freq, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = IndigoAccent)
        }
        Text(desc, fontSize = 11.sp, color = TextMuted)
    }
}
