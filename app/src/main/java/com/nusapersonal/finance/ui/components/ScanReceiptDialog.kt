package com.nusapersonal.finance.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nusapersonal.finance.data.entity.AccountEntity
import com.nusapersonal.finance.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.platform.LocalContext
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.IOException

@Composable
fun ScanReceiptDialog(
    accounts: List<AccountEntity>,
    onDismiss: () -> Unit,
    onSaveScanned: (party: String, amount: Long, date: String, category: String, accountId: String, desc: String, notes: String, imageUri: String) -> Unit
) {
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var merchant by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(todayStr) }
    var category by remember { mutableStateOf("Belanja") }
    var accountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: "ACC-01") }
    var desc by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("Dipindai otomatis dari screenshot / nota OCR AI") }
    
    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { imageUri ->
            selectedImageUri = imageUri
            isProcessing = true
            
            try {
                val image = InputImage.fromFilePath(context, imageUri)
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                
                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        val text = visionText.text
                        val lines = text.split("\n")
                        val lowerText = text.lowercase()

                        // Detect merchant & platform automatically
                        when {
                            lowerText.contains("shopee") -> {
                                merchant = "Shopee"
                                category = "Belanja"
                            }
                            lowerText.contains("tokopedia") -> {
                                merchant = "Tokopedia"
                                category = "Belanja"
                            }
                            lowerText.contains("gofood") || lowerText.contains("gojek") -> {
                                merchant = "Gojek / GoFood"
                                category = "Makanan"
                            }
                            lowerText.contains("grab") -> {
                                merchant = "GrabFood / Grab"
                                category = "Makanan"
                            }
                            lowerText.contains("mandiri") || lowerText.contains("livin") -> {
                                merchant = "Bank Mandiri"
                                category = "Transfer / Tagihan"
                            }
                            lowerText.contains("bca") -> {
                                merchant = "Bank BCA"
                                category = "Transfer / Tagihan"
                            }
                            else -> {
                                merchant = lines.firstOrNull { it.isNotBlank() } ?: "Toko / Merchant"
                            }
                        }

                        // Intelligent amount extraction (prioritizing 'Total', 'Bayar', 'Rp')
                        var maxAmount = 0L
                        for (line in lines) {
                            val cleanLine = line.lowercase()
                            if (cleanLine.contains("total") || cleanLine.contains("bayar") || cleanLine.contains("rp") || cleanLine.contains("nominal")) {
                                val amountMatches = Regex("[0-9.,]+").findAll(line)
                                for (m in amountMatches) {
                                    val numStr = m.value.replace(Regex("[^0-9]"), "")
                                    val num = numStr.toLongOrNull() ?: 0L
                                    if (num > maxAmount && num < 1_000_000_000L) {
                                        maxAmount = num
                                    }
                                }
                            }
                        }

                        // Fallback if no specific keyword matched
                        if (maxAmount == 0L) {
                            for (line in lines) {
                                val amountMatches = Regex("[0-9.,]+").findAll(line)
                                for (m in amountMatches) {
                                    val numStr = m.value.replace(Regex("[^0-9]"), "")
                                    val num = numStr.toLongOrNull() ?: 0L
                                    if (num > maxAmount && num < 1_000_000_000L && num >= 1000L) {
                                        maxAmount = num
                                    }
                                }
                            }
                        }

                        amountText = if (maxAmount > 0) maxAmount.toString() else ""
                        desc = "Belanja $merchant"
                        isProcessing = false
                    }
                    .addOnFailureListener {
                        merchant = "Gagal membaca nota"
                        isProcessing = false
                    }
            } catch (e: IOException) {
                e.printStackTrace()
                isProcessing = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📷 OCR AI: Scan Screenshot / Nota", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Upload / Camera box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BackgroundDark)
                        .border(1.dp, EmeraldPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .clickable {
                            galleryLauncher.launch("image/*")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri == null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Pilih Foto",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Pilih Screenshot Shopee / Bukti Transfer / Nota",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                            Text(
                                "Mendukung Shopee, GoPay, Livin Mandiri, BCA, Struk Kasir",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Nota Dipilih",
                                tint = EmeraldLight,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "✓ Gambar Berhasil Dipindai OCR AI",
                                color = EmeraldLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                "Ketuk untuk mengganti gambar",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                if (isProcessing) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = EmeraldPrimary
                    )
                }

                // Extracted fields (editable)
                OutlinedTextField(
                    value = merchant,
                    onValueChange = { merchant = it },
                    label = { Text("Toko / Platform / Bank") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                    label = { Text("Total Nominal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Kategori") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Deskripsi") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    if (amt > 0) {
                        onSaveScanned(
                            merchant.ifBlank { "Toko / Merchant" },
                            amt,
                            date,
                            category,
                            accountId,
                            desc.ifBlank { "Belanja di $merchant" },
                            notes,
                            selectedImageUri?.toString() ?: ""
                        )
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("⚡ Simpan ke Catatan Keuangan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
