# BudsMate T300

Aplikasi companion Android ringan (Kotlin + Jetpack Compose + Material 3) untuk **realme Buds T300** (juga kompatibel dengan TWS realme/OPPO/OnePlus berbasis protokol **OPOv1** RFCOMM/SPP).

## Fitur
- **Info Baterai & Firmware**: Baterai Kiri, Kanan, Case (+ indikator charging) dan versi firmware.
- **Kontrol ANC**: Off / Transparan / ANC dengan sinkronisasi push event real-time.
- **Equalizer**: 4 preset bawaan (*Seimbang*, *Bass Boost*, *Vokal Jernih*, *Clear Bass*) + **Custom EQ 6-band** (`62`, `250`, `1k`, `4k`, `8k`, `16k` Hz, `-6` s/d `+6`).
- **Kontrol Cepat**: Game Mode (Low Latency), Audio Spasial/3D (jika didukung firmware), dan Cari Earbuds.
- **Kontrol Sentuh**: Baca dan ubah fungsi gestur sentuh kiri/kanan.
- **Widget Home Screen**: Tampilkan baterai L/R/Case dan tombol ganti ANC cepat.
- **Quick Settings Tile**: Ganti mode ANC langsung dari panel notifikasi.
- **Log Protokol**: Inspeksi paket raw TX/RX `OPOv1` untuk debugging firmware.

## Cara Build APK Otomatis (GitHub Actions)
1. Buat repository baru di GitHub.
2. Push folder proyek ini ke branch `main`:
   ```bash
   git init
   git add .
   git commit -m "Initial BudsMate T300"
   git branch -M main
   git remote add origin https://github.com/<USERNAME>/<REPO>.git
   git push -u origin main
   ```
3. Buka tab **Actions** di GitHub → workflow **Build Android APK** akan berjalan otomatis.
4. Setelah selesai, download artifact **`BudsMate-T300-debug`** (siap langsung di-install di HP).

## Catatan Penggunaan
- Pasangkan **realme Buds T300** lewat pengaturan Bluetooth HP terlebih dahulu.
- Tutup / Force Stop aplikasi **realme Link** jika gagal terhubung (karena saluran Bluetooth RFCOMM `079A` hanya bisa dibuka oleh satu aplikasi pada satu waktu).
