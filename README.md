# Rel Neon

[Desain Figma](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=5-265) · [Coba prototipe](https://www.figma.com/proto/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-3&page-id=0-1&starting-point-node-id=3-3&scaling=scale-down) · [Indeks layar dan pemetaan Compose](DESIGN.md)

[![Android](https://github.com/Nugrohodwi14/taskbarhero-mobile/actions/workflows/android.yml/badge.svg)](https://github.com/Nugrohodwi14/taskbarhero-mobile/actions/workflows/android.yml)

Prototipe idle RPG Android tentang lima kurir di jalur kereta Jakarta.

**Phase 1** menyediakan pemilihan kurir dengan Jetpack Compose dan penyimpanan lokal Room. Ketuk kurir untuk melihat nama skill, lalu tekan **Pilih** untuk menyimpan. Tutup dan buka kembali aplikasi untuk memeriksa pilihan. Tahap dan koin masih bernilai awal. Pertarungan otomatis, overlay, dan hadiah offline direncanakan untuk fase berikutnya.

![Konsep pemilihan kurir dan rute](phase-0/kabut-v4/03-berangkat.png)

*Konsep visual Phase 0. Hanya layar pemilihan kurir yang sudah diimplementasikan.*

## APK debug

Buka [GitHub Actions](https://github.com/Nugrohodwi14/taskbarhero-mobile/actions/workflows/android.yml), pilih build sukses, lalu unduh dan ekstrak artefak **rel-neon-debug**. Minimum Android 8.0 (API 26). APK debug ditujukan untuk pengujian. Tanda tangan debug dapat berbeda antar-run CI.

## Build lokal

Gunakan JDK 17 dan Android SDK Platform 35. Buka folder ini di Android Studio atau atur ANDROID_HOME ke direktori SDK. Dari PowerShell jalankan

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

Di macOS atau Linux gunakan `./gradlew testDebugUnitTest assembleDebug`. Hasilnya ada di `app/build/outputs/apk/debug/app-debug.apk`.

Tes unit memakai penyimpanan tiruan untuk memeriksa kondisi awal dan pergantian kurir tanpa menghapus koin atau tahap. Untuk menguji Room pada perangkat, pilih Bara, tutup aplikasi sepenuhnya, lalu buka kembali. Pastikan Bara tetap aktif. Pratinjau kurir lain tanpa menekan Pilih dan ulangi pemeriksaan.

## Desain

- [Panduan visual dan item](phase-0/kabut-v4/PANDUAN.md)
- [Lima kurir dan skill](phase-0/rel-neon-kurir.md)
- [Tiga wilayah dan musuh](phase-0/rel-neon-musuh.md)
- [Konsep pertarungan bos](phase-0/kabut-v4/06-bos.png)
- [Konsep kapsul dan progres offline](phase-0/kabut-v4/09-kapsul.png)
