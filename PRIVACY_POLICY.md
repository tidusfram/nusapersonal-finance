# Kebijakan Privasi — NusaweSolution Finance (Nusa Personal Finance)

**Tanggal Berlaku:** 26 November 2026  
**Pengembang:** NusaweSolution  
**Kontak Dukungan:** support@nusawesolution.com

---

## 1. Ringkasan Singkat
NusaweSolution Finance dirancang dengan prinsip **Privasi Utama (*Privacy-First*)** dan **100% Penyimpanan Lokal (*Offline-First*)**. Kami **tidak mengumpulkan, menyimpan, menjual, atau membagikan** data pribadi maupun catatan keuangan Anda ke server mana pun.

## 2. Data yang Anda Masukkan
Seluruh data yang Anda catat di dalam aplikasi—termasuk rekening, transaksi, transfer, anggaran, target tabungan, utang, aset, investasi, dan transaksi berulang—disimpan secara eksklusif pada database SQLite lokal di perangkat Android Anda.

## 3. Pengumpulan Data & Pihak Ketiga
- **Tidak ada pengumpulan data pribadi** ke server pengembang.
- **Tidak ada SDK iklan atau pelacak analitik pihak ketiga.**
- **Tidak ada sinkronisasi cloud otomatis** tanpa tindakan eksplisit dari pengguna.

## 4. Penggunaan Izin Perangkat
1. **Kamera & Penyimpanan (Opsional — Fitur Scan Nota / OCR)**
   - Digunakan hanya ketika Anda memilih fitur *Scan Nota* untuk membaca teks struk belanja.
   - Pemrosesan teks (OCR) dilakukan sepenuhnya di perangkat (*on-device*) menggunakan Google ML Kit Text Recognition. Foto tidak dikirim ke server eksternal.
2. **Biometrik / Kunci Perangkat (Opsional)**
   - Digunakan untuk mengamankan akses pembukaan aplikasi menggunakan Android Biometric API bawaan sistem.
   - Aplikasi tidak pernah mengakses atau menyimpan data sidik jari, wajah, atau PIN Anda.
3. **Akses Dokumen (Storage Access Framework)**
   - Digunakan hanya ketika Anda secara sadar menekan tombol *Cadangkan Data (Ekspor JSON)*, *Pulihkan Data (Impor JSON)*, atau *Ekspor CSV*.

## 5. Keamanan & Kendali Pengguna
- Anda dapat mengekspor seluruh data Anda dalam format JSON atau CSV kapan saja.
- Anda dapat menghapus transaksi tertentu atau menghapus seluruh data aplikasi melalui menu **Laporan ➔ Reset Semua Data ke Kondisi Awal** atau dengan menghapus instalasi aplikasi.

## 6. Kontak & Bantuan
Jika Anda memiliki pertanyaan tentang kebijakan privasi ini atau memerlukan dukungan teknis, hubungi kami melalui email:
- **Email:** support@nusawesolution.com
