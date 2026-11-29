package com.nusapersonal.finance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nusapersonal.finance.data.entity.AccountEntity
import com.nusapersonal.finance.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReconcileBalanceDialog(
    accounts: List<AccountEntity>,
    accountBalances: Map<String, Long>,
    onDismiss: () -> Unit,
    onReconcile: (accountId: String, actualBalance: Long, notes: String) -> Unit
) {
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: "") }
    val currentAppBalance = accountBalances[selectedAccountId]
        ?: accounts.find { it.id == selectedAccountId }?.initialBalance
        ?: 0L

    var actualBalanceText by remember(selectedAccountId) { mutableStateOf(currentAppBalance.toString()) }
    var notesText by remember { mutableStateOf("Rekonsiliasi Saldo Riil Bank/Kas") }

    val parsedActualBalance = actualBalanceText.toLongOrNull()
    val difference = if (parsedActualBalance != null) parsedActualBalance - currentAppBalance else 0L
    val canReconcile = selectedAccountId.isNotEmpty() && parsedActualBalance != null && difference != 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("⚖️ Rekonsiliasi Saldo Rekening", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Bandingkan saldo catatan aplikasi dengan saldo nyata di rekening bank/dompet Anda. Penyesuaian saldo tidak akan merusak laporan pemasukan/pengeluaran bulanan.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                // Account dropdown
                var accountExpanded by remember { mutableStateOf(false) }
                val selectedAccount = accounts.find { it.id == selectedAccountId }

                ExposedDropdownMenuBox(
                    expanded = accountExpanded,
                    onExpandedChange = { accountExpanded = it }
                ) {
                    OutlinedTextField(
                        value = "${selectedAccount?.name ?: ""} (${selectedAccount?.type ?: ""})",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Rekening / Dompet") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = accountExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = BackgroundDark,
                            unfocusedContainerColor = BackgroundDark,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = BorderDark
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = accountExpanded,
                        onDismissRequest = { accountExpanded = false },
                        modifier = Modifier.background(SurfaceDark)
                    ) {
                        accounts.forEach { acc ->
                            DropdownMenuItem(
                                text = { Text("${acc.name} (${acc.type}) - ${CurrencyFormatter.formatRupiah(accountBalances[acc.id] ?: acc.initialBalance)}", color = TextPrimary) },
                                onClick = {
                                    selectedAccountId = acc.id
                                    accountExpanded = false
                                }
                            )
                        }
                    }
                }

                // Current App Balance Display
                Surface(
                    color = BackgroundDark,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Saldo di Aplikasi:", fontSize = 12.sp, color = TextSecondary)
                        Text(CurrencyFormatter.formatRupiah(currentAppBalance), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                }

                // Input Actual Real Balance
                OutlinedTextField(
                    value = actualBalanceText,
                    onValueChange = { input ->
                        val cleaned = buildString {
                            input.forEachIndexed { idx, c ->
                                if (c.isDigit() || (c == '-' && idx == 0)) append(c)
                            }
                        }
                        actualBalanceText = cleaned
                    },
                    isError = parsedActualBalance == null,
                    label = { Text("Saldo Nyata / Riil (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BackgroundDark,
                        unfocusedContainerColor = BackgroundDark,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = BorderDark
                    )
                )

                // Discrepancy / Selisih Badge
                Surface(
                    color = when {
                        parsedActualBalance == null -> RoseExpense.copy(alpha = 0.15f)
                        difference > 0 -> EmeraldPrimary.copy(alpha = 0.15f)
                        difference < 0 -> RoseExpense.copy(alpha = 0.15f)
                        else -> BlueSavings.copy(alpha = 0.15f)
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        when {
                            parsedActualBalance == null -> RoseExpense.copy(alpha = 0.4f)
                            difference > 0 -> EmeraldLight.copy(alpha = 0.4f)
                            difference < 0 -> RoseExpense.copy(alpha = 0.4f)
                            else -> BlueSavings.copy(alpha = 0.4f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Selisih Saldo:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text(
                                if (parsedActualBalance == null) "Nominal tidak valid"
                                else (if (difference > 0) "+" else "") + CurrencyFormatter.formatRupiah(difference),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = when {
                                    parsedActualBalance == null -> RoseExpense
                                    difference > 0 -> EmeraldLight
                                    difference < 0 -> RoseExpense
                                    else -> EmeraldLight
                                }
                            )
                        }
                        Text(
                            when {
                                parsedActualBalance == null -> "Masukkan angka saldo nyata yang valid untuk menghitung selisih."
                                difference > 0 -> "Saldo nyata lebih besar. Catatan Penyesuaian Saldo (+${CurrencyFormatter.formatRupiah(difference)}) akan dibuat."
                                difference < 0 -> "Saldo nyata lebih kecil. Catatan Penyesuaian Saldo (${CurrencyFormatter.formatRupiah(difference)}) akan dibuat."
                                else -> "Saldo sudah cocok & akurat! Tidak ada penyesuaian yang diperlukan."
                            },
                            fontSize = 10.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                // Notes input
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Catatan Rekonsiliasi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BackgroundDark,
                        unfocusedContainerColor = BackgroundDark,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = BorderDark
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val actual = parsedActualBalance ?: return@Button
                    onReconcile(selectedAccountId, actual, notesText)
                    onDismiss()
                },
                enabled = canReconcile,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("Proses Rekonsiliasi", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
