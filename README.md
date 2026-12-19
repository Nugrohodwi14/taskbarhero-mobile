# Rel Neon

[Desain Figma](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=5-265) · [Coba prototipe](https://www.figma.com/proto/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-3&page-id=0-1&starting-point-node-id=3-3&scaling=scale-down) · [Indeks layar dan pemetaan Compose](DESIGN.md)

[![Android](https://github.com/Nugrohodwi14/taskbarhero-mobile/actions/workflows/android.yml/badge.svg)](https://github.com/Nugrohodwi14/taskbarhero-mobile/actions/workflows/android.yml)

Prototipe idle RPG Android tentang lima kurir di jalur kereta Jakarta.

**Phase 2 · 0.2.0** menampilkan pratinjau kurir yang tersimpan di atas aplikasi lain. Animasi belum menghitung pertarungan, koin atau progres offline.

1. Pilih kurir dan konfirmasi dengan tombol Pilih.
2. Ketuk **Aktifkan kapsul** dan izinkan Rel Neon tampil di atas aplikasi lain. Kembali, lalu ketuk **Aktifkan kapsul** lagi. Izin notifikasi memudahkan akses ke tombol berhenti.
3. Tekan Home atau buka aplikasi lain. Geser kapsul untuk memindahkannya. Ketuk untuk membuka panel. Ketuk bagian animasi untuk menciutkan panel.
4. **Buka game** menyembunyikan kapsul selama game berada di depan. Gunakan kontrol di game untuk mengganti ukuran atau mengatur ulang posisi.
5. **Hentikan** pada panel, notifikasi, atau aplikasi mengakhiri layanan. Kapsul tidak dimulai otomatis setelah proses dihentikan.

Posisi awal berada di bawah bilah status. Beberapa aplikasi dapat menyembunyikan overlay. Layanan memakai tipe specialUse dan perlu ditinjau sebelum distribusi melalui Google Play.
![Konsep pemilihan kurir dan rute](phase-0/kabut-v4/03-berangkat.png)

*Konsep visual Phase 0. Menu rute masih berupa rancangan.*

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
