# Rawatin

Aplikasi Android untuk mencatat dan merawat barang rumah tangga: motor, mobil, sepeda, laptop, rumah, dan isi rumah.
Gratis, tanpa iklan, tanpa akun, 100% offline, ringan (APK rilis ± 1,6 MB, Android 8.0 ke atas).
Tampilan bergaya cyberpunk dengan mode gelap dan terang, bahasa Indonesia dan Inggris.

![Tampilan mode terang](dokumentasi/mode-terang.png)

## Pasang cepat

`Rawatin-0.1.0.apk` di folder ini bisa langsung dipasang ke HP Android (izinkan "pasang dari sumber tidak dikenal").
APK ini ditandatangani dengan kunci debug: cukup untuk uji, **bukan** untuk Play Store.

## Build sendiri

```
gradlew.bat :app:assembleRelease      # hasil: app/build/outputs/apk/release/app-release.apk
gradlew.bat :app:testDebugUnitTest    # uji hitungan jadwal & pengingat
```

Butuh JDK 17 dan Android SDK (platform 36, build-tools 36.0.0). Lokasi SDK ada di `local.properties`.

## 100% offline, 100% gratis

Rawatin **tidak punya server** dan **tidak meminta izin internet** (lihat `AndroidManifest.xml`), jadi tidak ada data yang bisa naik ke mana pun. Tidak ada akun, langganan, atau iklan, dan tidak ada biaya server.

- Pengingat harian jam 07.00 dibuat langsung oleh HP (WorkManager).
- **Cadangkan / Pulihkan** di Pengaturan: semua data + foto jadi satu file `.zip` yang disimpan sendiri oleh pengguna; file itu dipakai untuk pindah HP.
- **Ekspor ke Excel**: ZIP berisi CSV.

Untuk rilis ke Play Store: buat kunci rilis sendiri, ganti `signingConfig` di `app/build.gradle.kts`, lalu `gradlew.bat :app:bundleRelease`. Biaya pendaftaran akun Play Console sekali bayar, di luar aplikasi.

## Susunan kode

| Folder | Isi |
|---|---|
| `domain/` | Aturan murni: kategori & jadwal bawaan, hitungan jatuh tempo (waktu / km / mana yang duluan), aturan pengingat |
| `data/` | Database lokal Room, semua proses bisnis (`Repo.kt`), ekspor CSV, cadangan & pulihkan (`Cadangan.kt`) |
| `notif/` | Pengingat harian (WorkManager), seluruhnya di HP |
| `ui/` | Tema cyberpunk (gelap & terang), komponen bersama, semua layar |
