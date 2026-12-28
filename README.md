# FinKu

Aplikasi pencatat keuangan pribadi untuk Android: pemasukan, pengeluaran, wallet, utang, dan piutang dalam satu tempat.

**Versi saat ini: 1.0.6** · Dibuat oleh **Makoto Dev** dengan bantuan Muse (asisten AI dari Meta)

## Fitur

- **Beranda** — saldo saat ini, ringkasan pemasukan/pengeluaran, dan transaksi terbaru dengan filter
- **Transaksi** — catat pemasukan dan pengeluaran per kategori, dengan peringatan kalau wallet kosong atau saldonya kurang
- **Wallet** — banyak wallet sekaligus, transfer antar-wallet, dan warna custom untuk tiap wallet
- **Pinjaman** — catat utang dan piutang, termasuk bunga; total yang harus dikembalikan (pokok + bunga) langsung kelihatan, dan pembayaran dicatat dari wallet yang dipilih
- **Statistik** — diagram garis arus kas, pemasukan per kategori, dan pengeluaran per kategori
- **Pengaturan** — mata uang, cadangan data (ekspor/impor JSON), dan About

## Privasi

Semua data tersimpan lokal di perangkat masing-masing. Tidak ada akun, tidak ada server, dan tidak ada data yang dikirim ke mana pun. Cadangan bisa dibuat lewat fitur ekspor JSON di Pengaturan.

## Cara build

Project ini dibuka dengan Android Studio:

1. Clone repo ini, lalu di Android Studio pilih **Open** dan arahkan ke folder project-nya.
2. Tunggu Gradle sync selesai (Gradle 8.9, SDK Android 35).
3. Colok HP dengan USB debugging aktif lalu klik **Run**, atau pilih **Build > Build App Bundle(s) / APK(s) > Build APK(s)** untuk membuat file APK.

Aplikasinya dibangun dengan HTML, CSS, dan JavaScript yang dibungkus WebView Android (Java).

---

Dibuat dengan ❤️ di Indonesia · © 2026 Makoto Dev
