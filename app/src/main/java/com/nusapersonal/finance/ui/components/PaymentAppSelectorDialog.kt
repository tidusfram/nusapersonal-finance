package com.nusapersonal.finance.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nusapersonal.finance.domain.PaymentIntegrationManager
import com.nusapersonal.finance.ui.theme.*

@Composable
fun PaymentAppSelectorDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val apps = remember { PaymentIntegrationManager.supportedApps }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Column {
                Text("📲 Integrasi App Bank & Pembayaran", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                Text("Pilih aplikasi untuk transfer, bayar QRIS, atau cek saldo:", fontSize = 11.sp, color = TextSecondary)
            }
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
            ) {
                items(apps, key = { it.id }) { app ->
                    val isInstalled = remember { PaymentIntegrationManager.isAppInstalled(context, app.packageName) }
                    Surface(
                        color = BackgroundDark,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                PaymentIntegrationManager.launchPaymentApp(context, app)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(app.emoji, fontSize = 20.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Surface(
                                    color = if (isInstalled) EmeraldPrimary.copy(alpha = 0.2f) else SurfaceDark,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        if (isInstalled) "Terpasang" else "Play Store",
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isInstalled) EmeraldLight else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", fontWeight = FontWeight.Bold)
            }
        }
    )
}
