// Data Awal NusaPersonal Finance sesuai workbook Excel
const INITIAL_DATA = {
  accounts: [
    { id: 'ACC-01', name: 'Tunai', type: 'Cash', initialBalance: 0, active: true },
    { id: 'ACC-02', name: 'Rekening Bank Utama', type: 'Bank', initialBalance: 0, active: true },
    { id: 'ACC-03', name: 'E-Wallet', type: 'E-Wallet', initialBalance: 0, active: true },
    { id: 'ACC-04', name: 'Tabungan', type: 'Savings', initialBalance: 0, active: true }
  ],

  categories: [
    { type: 'Income', name: 'Gaji', active: true },
    { type: 'Income', name: 'Usaha', active: true },
    { type: 'Income', name: 'Bonus', active: true },
    { type: 'Income', name: 'Freelance', active: true },
    { type: 'Income', name: 'Hadiah', active: true },
    { type: 'Income', name: 'Bunga/Dividen', active: true },
    { type: 'Income', name: 'Lainnya', active: true },
    { type: 'Expense', name: 'Makanan', active: true },
    { type: 'Expense', name: 'Transportasi', active: true },
    { type: 'Expense', name: 'Rumah Tangga', active: true },
    { type: 'Expense', name: 'Tagihan', active: true },
    { type: 'Expense', name: 'Kesehatan', active: true },
    { type: 'Expense', name: 'Pendidikan', active: true },
    { type: 'Expense', name: 'Hiburan', active: true },
    { type: 'Expense', name: 'Belanja', active: true },
    { type: 'Expense', name: 'Donasi', active: true },
    { type: 'Expense', name: 'Lainnya', active: true },
    { type: 'Savings', name: 'Dana Darurat', active: true },
    { type: 'Savings', name: 'Tabungan Tujuan', active: true },
    { type: 'Savings', name: 'Tabungan Umum', active: true },
    { type: 'Investment', name: 'Deposito', active: true },
    { type: 'Investment', name: 'Reksa Dana', active: true },
    { type: 'Investment', name: 'Saham', active: true },
    { type: 'Investment', name: 'Obligasi', active: true },
    { type: 'Investment', name: 'Emas', active: true },
    { type: 'Investment', name: 'Properti', active: true },
    { type: 'Investment', name: 'Kripto', active: true },
    { type: 'Investment', name: 'Lainnya', active: true },
    { type: 'Debt', name: 'KPR', active: true },
    { type: 'Debt', name: 'Kendaraan', active: true },
    { type: 'Debt', name: 'Kartu Kredit', active: true },
    { type: 'Debt', name: 'Pinjaman Pribadi', active: true },
    { type: 'Debt', name: 'Paylater', active: true },
    { type: 'Debt', name: 'Lainnya', active: true },
    { type: 'Transfer', name: 'Antar Rekening', active: true },
    { type: 'Transfer', name: 'Dompet Digital', active: true }
  ],

  transactions: [],

  budgets: [],

  goals: [],

  debts: [],

  assets: [],

  investments: [],

  workflows: [
    {
      frequency: 'Harian',
      step: '1. Catat Transaksi',
      action: 'Segera catat setiap pemasukan/pengeluaran setelah terjadi',
      control: 'Pastikan tanggal, kategori, akun, nominal, dan status Posted'
    },
    {
      frequency: 'Harian',
      step: '2. Klasifikasi Tepat',
      action: 'Bedakan expense, savings, debt payment, investment, transfer',
      control: 'Transfer bukan expense/income; tabungan bukan biaya konsumsi'
    },
    {
      frequency: 'Harian',
      step: '3. Cek Saldo',
      action: 'Cocokkan saldo kas/rekening dengan mutasi aktual bank/e-wallet',
      control: 'Jangan pernah menyimpan PIN, password bank, atau OTP'
    },
    {
      frequency: 'Mingguan',
      step: '4. Review Budget',
      action: 'Periksa kategori pengeluaran yang mendekati batas anggaran bulanan',
      control: 'Lakukan penyesuaian belanja jika sudah >80%'
    },
    {
      frequency: 'Mingguan',
      step: '5. Review Tagihan & Utang',
      action: 'Periksa tanggal jatuh tempo cicilan untuk menghindari denda keterlambatan',
      control: 'Prioritaskan pelunasan cicilan berbunga tinggi'
    },
    {
      frequency: 'Bulanan',
      step: '6. Rekonsiliasi & Tutup Bulan',
      action: 'Bandingkan mutasi semua akun, kunci transaksi bulan tersebut',
      control: 'Ekspor backup data berkala dalam format JSON / Excel'
    },
    {
      frequency: 'Bulanan',
      step: '7. Analisis & Evaluasi',
      action: 'Hitung Saving Rate, Cashflow, dan update nilai estimasi Aset & Investasi',
      control: 'Periksa pertumbuhan Kekayaan Bersih (Net Worth)'
    },
    {
      frequency: 'Tahunan',
      step: '8. Evaluasi Tujuan & Rencana Baru',
      action: 'Tinjau pencapaian target tabungan, pelunasan utang, dan alokasi portofolio',
      control: 'Sesuaikan target tahun depan dengan proyeksi pemasukan'
    }
  ],

  glossary: [
    { term: 'Income', def: 'Pemasukan uang dari gaji, usaha, bonus, dividen, dan sumber lain. Jangan masukkan transfer antar rekening sendiri.' },
    { term: 'Expense', def: 'Pengeluaran kebutuhan atau konsumsi sehari-hari. Berbeda dengan pembelian aset berharga atau tabungan.' },
    { term: 'Savings', def: 'Alokasi pemindahan dana ke rekening tabungan/dana darurat. Bukan beban konsumsi.' },
    { term: 'Debt Payment', def: 'Pembayaran kewajiban cicilan utang. Arus kas keluar yang mengurangi saldo sisa utang pokok.' },
    { term: 'Investment', def: 'Pembelian instrumen investasi (saham, reksa dana, emas, properti). Nilai pasar bisa naik/turun.' },
    { term: 'Transfer', def: 'Pemindahan dana antar rekening sendiri (misal Bank ke E-Wallet). Tidak menambah/mengurangi total kekayaan.' },
    { term: 'Budget', def: 'Batas plafon rencana belanja per kategori bulanan untuk menjaga pengeluaran tetap terkendali.' },
    { term: 'Net Worth', def: 'Kekayaan bersih: Total Saldo Kas/Bank + Nilai Aset + Nilai Investasi dikurangi Total Sisa Utang.' },
    { term: 'Saving Rate', def: 'Persentase pendapatan yang berhasil ditabung atau diinvestasikan (Target ideal: >20%).' },
    { term: 'Posted', def: 'Status transaksi yang telah final dan sah dihitung dalam saldo dan laporan bulanan.' }
  ]
};
