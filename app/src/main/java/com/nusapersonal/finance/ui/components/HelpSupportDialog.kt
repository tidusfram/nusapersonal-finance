package com.nusapersonal.finance.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nusapersonal.finance.ui.theme.*

@Composable
fun HelpSupportDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                "❓ Pusat Bantuan & Dukungan",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HelpFaqItem(
                    question = "Bagaimana cara mencatat Transfer antar rekening?",
                    answer = "Tekan tombol '+' di kanan bawah, pilih jenis 'Transfer', lalu pilih Rekening Sumber dan Rekening Tujuan yang berbeda. Saldo kedua rekening akan otomatis disesuaikan tanpa memengaruhi total pemasukan/pengeluaran."
                )

                HelpFaqItem(
                    question = "Bagaimana cara mencocokkan saldo dengan bank (Rekonsiliasi)?",
                    answer = "Buka menu Rekonsiliasi Saldo di Dasbor, pilih rekening, lalu masukkan saldo riil saat ini. Sistem akan membuat catatan Penyesuaian Saldo tanpa merusak statistik pengeluaran bulanan Anda."
                )

                HelpFaqItem(
                    question = "Bagaimana cara Backup & Restore agar data aman?",
                    answer = "Di tab Laporan, tekan 'Cadangkan Data (Ekspor JSON)' secara berkala dan simpan file di Google Drive atau penyimpanan aman. Untuk memulihkan, gunakan 'Pulihkan Data (Impor JSON)' — sistem akan memvalidasi file terlebih dahulu agar data lama tidak hilang jika file rusak."
                )

                HelpFaqItem(
                    question = "Bagaimana cara menggunakan Scan Nota otomatis?",
                    answer = "Tekan tombol 'Scan Nota' di kanan bawah, ambil foto struk yang jelas dengan pencahayaan cukup, lalu periksa nominal dan kategori sebelum menekan Simpan."
                )

                HorizontalDivider(color = BorderDark)

                Surface(
                    color = BackgroundDark,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Kontak Dukungan Pengguna", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmeraldLight)
                        Text("Email: support@nusawesolution.com", fontSize = 12.sp, color = TextPrimary)
                        Text("Jam Layanan: Senin – Jumat, 09.00 – 17.00 WIB", fontSize = 11.sp, color = TextSecondary)
                        Text("Versi Aplikasi: 1.0.0 (SQLite Schema v2)", fontSize = 11.sp, color = TextMuted)

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:support@nusawesolution.com")
                                    putExtra(Intent.EXTRA_SUBJECT, "[Bantuan] NusaweSolution Finance v1.0.0")
                                    putExtra(Intent.EXTRA_TEXT, "Halo Tim Dukungan,\n\nSaya membutuhkan bantuan terkait:\n")
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Tidak ada aplikasi email terpasang. Hubungi support@nusawesolution.com",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("✉️ Hubungi Tim Dukungan", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = EmeraldLight, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun HelpFaqItem(question: String, answer: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(question, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
        Text(answer, fontSize = 12.sp, color = TextSecondary, lineHeight = 17.sp)
    }
}
