package com.nusapersonal.finance.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nusapersonal.finance.ui.theme.*

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                "🔒 Kebijakan Privasi & Data",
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
                Text(
                    "Pembaruan Terakhir: November 2026 • NusaweSolution Finance",
                    fontSize = 11.sp,
                    color = EmeraldLight,
                    fontWeight = FontWeight.SemiBold
                )

                PrivacySection(
                    title = "1. Penyimpanan 100% Lokal (Offline-First)",
                    body = "Seluruh catatan keuangan Anda (rekening, transaksi, anggaran, target, aset, utang, dan transaksi berulang) disimpan sepenuhnya secara lokal di database SQLite pada perangkat Anda. Aplikasi tidak memiliki server eksternal dan tidak mengunggah data keuangan Anda ke cloud tanpa tindakan ekspor manual dari Anda."
                )

                PrivacySection(
                    title = "2. Informasi Pengumpulan Data",
                    body = "Kami tidak mengumpulkan, melacak, menjual, atau membagikan data pribadi maupun data finansial Anda kepada pihak ketiga mana pun. Tidak ada pelacak iklan (ad tracker) maupun analitik pihak ketiga di dalam aplikasi."
                )

                PrivacySection(
                    title = "3. Izin Kamera & Pemindaian Nota (OCR)",
                    body = "Jika Anda menggunakan fitur Scan Nota, gambar struk diproses langsung di perangkat (on-device) menggunakan Google ML Kit Text Recognition. Foto nota tidak dikirim ke server eksternal."
                )

                PrivacySection(
                    title = "4. Kunci Biometrik & PIN Perangkat",
                    body = "Fitur keamanan pembukaan aplikasi menggunakan Android Biometric API resmi dari sistem operasi Android. Aplikasi tidak pernah membaca, mengakses, atau menyimpan data sidik jari, wajah, maupun PIN Anda."
                )

                PrivacySection(
                    title = "5. Backup, Ekspor & Penghapusan Data",
                    body = "File cadangan JSON dan ekspor CSV disimpan di lokasi penyimpanan yang Anda pilih sendiri. Anda memegang kendali penuh untuk menghapus transaksi tertentu atau mereset seluruh database aplikasi kapan saja."
                )

                Surface(
                    color = BackgroundDark,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Pertanyaan terkait privasi dapat dikirim ke: support@nusawesolution.com",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("Saya Mengerti", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun PrivacySection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
        Text(body, fontSize = 12.sp, color = TextSecondary, lineHeight = 17.sp)
    }
}
