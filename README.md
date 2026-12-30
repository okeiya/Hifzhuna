# Hifzhuna v26.12 (Pre-release)

Rilis pratinjau awal (**Pre-release**) aplikasi Android Al-Quran dan pendamping hafalan offline **Hifzhuna (حفظنا)** berbasis Kotlin & Jetpack Compose.

> **Status Rilis:** Pre-release untuk pengujian fungsionalitas inti di perangkat Android (minimal Android 7.0 / API 24).

---

## Fitur Utama

### 1. Mushaf Al-Quran Offline
- **Teks Asli Tanzil & Terjemah Indonesia:** Mempertahankan teks Uthmani asli Tanzil tanpa modifikasi huruf maupun harakat.
- **Pewarnaan Tajwid Pra-Komputasi:** Mendukung 2 palet warna hukum tajwid (mode **Normal Teal** dan mode **Dark Slate**).
- **Navigasi Bacaan Minimalis:** Header 1 baris dengan fitur *auto-hide* saat menggulir ke bawah dan *tap* layar untuk menampilkan kembali, serta perpindahan antar surah berkesinambungan cukup dengan melanjutkan guliran ke bawah.
- **Penanda Ayat:** Ketuk dan tahan ayat untuk menandai **Bacaan Terakhir**, **Bookmark**, atau memutar **Audio Ayat**.

### 2. Mode Latihan Tahfidz & Muroja'ah
- **5 Mode Bacaan:** `Normal`, `Tahfidz 1` (selang-seling), `Tahfidz 2` (tampil 1 tutup 2, kata awal & akhir tetap tampil), `Muroja'ah` (kata awal, tengah, akhir, serta kelipatan ke-10 pada ayat panjang), dan `Terjemah`.
- **Masking Tanpa Geser Baris:** Kata disembunyikan secara transparan agar tata letak mushaf tetap stabil, dengan dukungan **tap-to-peek** per kata serta pengecualian tanda waqaf dari hitungan kata.
- **Swipe Antar Sub-mode:** Geser kiri/kanan pada mode Tahfidz untuk berpindah antara `Tahfidz 1`, `Tahfidz 2`, dan `Muroja'ah`.

### 3. Manajemen Hafalan & Rekaman Setoran
- **Target & Pengingat Harian:** Tambah target berdasarkan surah, rentang ayat, durasi (3/7/15/30 hari atau custom), dan pengingat terjadwal (`AlarmManager` + pemulihan otomatis pasca *reboot*).
- **Setor Hafalan Paralel:** Perekam audio AAC (`.m4a`) yang tetap berjalan paralel saat membuka *drawer* mushaf (`BottomSheetScaffold`), lengkap dengan penilaian 4 kriteria (skor 1–3, konversi linear `0–100`), status (`Ulangi`, `Muroja'ah`, `Lulus`), dan catatan.
- **Riwayat Setoran:** Memantau perkembangan skor dan memutar ulang rekaman `.m4a` langsung dari detail target.

### 4. Multi-Profil, Audio Offline, & Materi Tajwid
- **Multi-Profil:** Pemisahan preferensi tampilan (tema, ukuran font, toggle terjemahan), bookmark, bacaan terakhir, target, dan riwayat setoran per profil (tekan & tahan kartu profil untuk ubah nama atau hapus).
- **Audio Murottal Offline:** Unduhan per ayat berbasis `WorkManager` dengan dukungan *pause/resume* dan hapus cache, serta pemutaran `Media3 ExoPlayer` untuk satu ayat maupun rentang ayat target dengan opsi **Loop**.
- **Materi Tajwid Offline:** Panduan hukum tajwid lengkap per kategori beserta contoh penerapan berwarna.

### 5. Cadangan Google Drive (`appDataFolder`)
- Ekspor & pulihkan profil, preferensi, bookmark, bacaan terakhir, target/riwayat hafalan, serta file rekaman `.m4a` secara privat menggunakan ruang `appDataFolder` Google Drive dengan indikator progres dan opsi batal.

---

## Catatan Pengujian Pre-release
- Fitur **Cadangan Google Drive** memerlukan pendaftaran *package name* (`com.hifzhuna.app`) dan *SHA-1 fingerprint* sertifikat build pada Google Cloud Console (scope `drive.appdata`).
- Pada Android 13+ dan Android 12+, izin notifikasi (`POST_NOTIFICATIONS`) dan alarm tepat waktu (`SCHEDULE_EXACT_ALARM`) dapat disesuaikan melalui menu tambah target atau pengaturan perangkat.

---

## Atribusi Data & Aset
- **Teks Al-Quran & Terjemahan Bahasa Indonesia:** [Tanzil Project (tanzil.net)](https://tanzil.net) — Creative Commons Attribution 3.0 (CC BY 3.0).
- **Tipografi Mushaf & Kaligrafi Nama Surah:** Digital Khatt V2 & Surah Name Fonts V4 ([Quranic Universal Library / Tarteel](https://qul.tarteel.ai)).
