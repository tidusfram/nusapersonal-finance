package com.nusapersonal.finance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nusapersonal.finance.data.entity.AccountEntity
import com.nusapersonal.finance.data.entity.RecurringTransactionEntity
import com.nusapersonal.finance.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringTransactionDialog(
    recurringList: List<RecurringTransactionEntity>,
    accounts: List<AccountEntity>,
    onDismiss: () -> Unit,
    onAddRecurring: (description: String, amount: Long, type: String, category: String, accountId: String, frequency: String, nextDueDate: String, party: String) -> Unit,
    onDeleteRecurring: (RecurringTransactionEntity) -> Unit,
    onProcessNow: () -> Unit
) {
    var isAddingNew by remember { mutableStateOf(false) }

    var description by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Expense") }
    var category by remember { mutableStateOf("Tagihan & Utilitas") }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: "") }
    var frequency by remember { mutableStateOf("Bulanan") }
    var party by remember { mutableStateOf("") }

    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    var nextDueDate by remember { mutableStateOf(todayStr) }

    val categoriesMap = mapOf(
        "Income" to listOf("Gaji", "Bonus", "Investasi", "Usaha", "Lainnya"),
        "Expense" to listOf("Makanan & Minuman", "Tagihan & Utilitas", "Sewa Kos/Rumah", "Hiburan", "Belanja", "Pendidikan", "Kesehatan", "Lainnya"),
        "Savings" to listOf("Tabungan Utama", "Dana Darurat", "Investasi"),
        "Debt Payment" to listOf("Cicilan Bank", "Kartu Kredit", "Pinjaman Sdr")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (isAddingNew) "➕ Buat Transaksi Berulang" else "🔁 Transaksi Berulang Otomatis",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                if (!isAddingNew) {
                    IconButton(onClick = { isAddingNew = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah", tint = EmeraldLight)
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isAddingNew) {
                    // Type selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Expense", "Income", "Savings", "Debt Payment").forEach { t ->
                            FilterChip(
                                selected = selectedType == t,
                                onClick = {
                                    selectedType = t
                                    category = categoriesMap[t]?.firstOrNull() ?: "Lainnya"
                                },
                                label = { Text(t, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Deskripsi / Nama (e.g. Gaji, Netflix, PLN)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Nominal (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Account selection
                    var accExpanded by remember { mutableStateOf(false) }
                    val currentAccount = accounts.find { it.id == selectedAccountId }

                    ExposedDropdownMenuBox(
                        expanded = accExpanded,
                        onExpandedChange = { accExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = "${currentAccount?.name ?: ""} (${currentAccount?.type ?: ""})",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Rekening") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = accExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = accExpanded,
                            onDismissRequest = { accExpanded = false }
                        ) {
                            accounts.forEach { acc ->
                                DropdownMenuItem(
                                    text = { Text("${acc.name} (${acc.type})") },
                                    onClick = {
                                        selectedAccountId = acc.id
                                        accExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Frequency selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Frekuensi:", fontSize = 12.sp, color = TextSecondary)
                        listOf("Harian", "Mingguan", "Bulanan").forEach { f ->
                            FilterChip(
                                selected = frequency == f,
                                onClick = { frequency = f },
                                label = { Text(f, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = nextDueDate,
                        onValueChange = { nextDueDate = it },
                        label = { Text("Tanggal Mulai / Jatuh Tempo (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = party,
                        onValueChange = { party = it },
                        label = { Text("Penerima / Merchant (Opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                } else {
                    // List of existing recurring transactions
                    Button(
                        onClick = onProcessNow,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("⚡ Eksekusi Transaksi Jatuh Tempo Sekarang", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    if (recurringList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Belum ada transaksi berulang.", fontSize = 12.sp, color = TextMuted)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(recurringList, key = { it.id }) { item ->
                                Surface(
                                    color = BackgroundDark,
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Surface(
                                                    color = EmeraldPrimary.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        item.frequency,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EmeraldLight
                                                    )
                                                }
                                                Text(item.type, fontSize = 10.sp, color = TextSecondary)
                                            }
                                            Text(item.description, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            Text("Jatuh tempo: ${item.nextDueDate} • ${item.accountId}", fontSize = 10.sp, color = TextMuted)
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(CurrencyFormatter.formatRupiah(item.amount), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            IconButton(onClick = { onDeleteRecurring(item) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = RoseExpense, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isAddingNew) {
                Button(
                    onClick = {
                        val amt = amountText.toLongOrNull() ?: 0L
                        if (description.isNotBlank() && amt > 0) {
                            onAddRecurring(description, amt, selectedType, category, selectedAccountId, frequency, nextDueDate, party)
                            isAddingNew = false
                            description = ""
                            amountText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Simpan Transaksi Berulang", fontWeight = FontWeight.Bold)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Tutup")
                }
            }
        },
        dismissButton = {
            if (isAddingNew) {
                TextButton(onClick = { isAddingNew = false }) {
                    Text("Kembali")
                }
            }
        }
    )
}
