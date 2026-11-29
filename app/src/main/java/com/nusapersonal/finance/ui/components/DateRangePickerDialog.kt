package com.nusapersonal.finance.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nusapersonal.finance.ui.theme.*

@Composable
fun DateRangePickerDialog(
    initialStartDate: String,
    initialEndDate: String,
    onDismiss: () -> Unit,
    onApply: (startDate: String, endDate: String) -> Unit
) {
    var startDate by remember { mutableStateOf(initialStartDate.ifEmpty { "2026-11-01" }) }
    var endDate by remember { mutableStateOf(initialEndDate.ifEmpty { "2026-11-30" }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text("📅 Pilih Rentang Tanggal Custom", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Masukkan tanggal awal dan tanggal akhir dalam format YYYY-MM-DD", fontSize = 12.sp, color = TextSecondary)

                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Tanggal Awal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text("Tanggal Akhir (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (startDate.isNotBlank() && endDate.isNotBlank()) {
                        onApply(startDate, endDate)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("Terapkan Filter", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
