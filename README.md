# BudsMate

Aplikasi companion Android ringan (Kotlin + Jetpack Compose + Material 3) untuk **TWS realme, OPPO, dan OnePlus** berbasis protokol **OPOv1** RFCOMM/SPP.

## Fitur
- **UI Simpel & Bersih ala realme Link**: Ilustrasi TWS, indikator baterai inline (`L` / `R` / `Case`), tombol bulat **Kontrol bising**, menu list **Efek suara**, dan **Lainnya**.
- **Light Mode, Dark Mode & Sistem**: Tersedia di menu Pengaturan (`⋮`).
- **Pop-up ala AirPods (dalam aplikasi)**: Muncul halus dari bawah saat TWS terhubung di dalam BudsMate (bisa diaktifkan/nonaktifkan + tombol **Tes Pop-up**).
- **Equalizer**: 4 preset bawaan + **Custom EQ 6-band** (`62`, `250`, `1k`, `4k`, `8k`, `16k` Hz, `-6` s/d `+6`).
- **Kontrol Cepat**: Audio Spasial, Game Mode (Low Latency), Cari Earbuds, dan editor Kontrol Sentuh.
- **Pengaturan Aplikasi**: Tema, Pop-up, Koneksi Otomatis, Status & Info Izin HP, Informasi Build & Firmware, Log Protokol, dan Reset Cache.
- **Widget Home Screen & Quick Settings Tile**: Pantau baterai dan ganti mode ANC cepat.

## Build APK Otomatis (GitHub Actions)
Setiap push ke branch `main` otomatis membangun artifact Debug & Release APK di tab **Actions**.
