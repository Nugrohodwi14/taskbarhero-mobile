# Rel Neon

[Desain Figma](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=5-265) · [Coba prototipe](https://www.figma.com/proto/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-3&page-id=0-1&starting-point-node-id=3-3&scaling=scale-down) · [Indeks layar dan pemetaan Compose](DESIGN.md)

[![Android](https://github.com/Nugrohodwi14/taskbarhero-mobile/actions/workflows/android.yml/badge.svg)](https://github.com/Nugrohodwi14/taskbarhero-mobile/actions/workflows/android.yml)

Idle RPG Android tentang lima kurir di jalur kereta Jakarta.

**Phase 10 · 1.0.0** menjalankan duel otomatis di arena dan kapsul dengan satu penyimpanan Room. Tekan **Mulai pengiriman** untuk bermain. Ketuk **Jeda** sebelum mengganti kurir atau menghentikan progres.

Layar utama menampilkan potret kurir, level, HP, XP, dan pintasan **Rute**, **Buka tas**, **Skill**, serta **Lihat hasil**. **Skill** menampilkan jurus otomatis dan daya yang terkumpul; tidak perlu ditekan untuk menyerang. STR, AGI, INT, dan VIT belum memengaruhi duel.

Lima kurir memiliki sembilan pose per karakter dan efek skill masing-masing. Setiap kroco memakai dua pose dengan kilatan saat terkena serangan dan efek menghilang saat kalah. Ketiga bos masing-masing memakai empat pose. Arena menampilkan latar paralaks dan angka damage serta pemulihan. Kapsul memakai urutan yang sama dengan lebih sedikit partikel dan tanpa angka mengambang.

1. Gulir ke bawah saat game dijeda. Pilih kurir dan konfirmasi dengan tombol Pilih.
2. Ketuk **Aktifkan kapsul** dan izinkan Rel Neon tampil di atas aplikasi lain. Kembali, lalu ketuk **Aktifkan kapsul** lagi. Izin notifikasi memudahkan akses ke tombol berhenti.
3. Tekan Home atau buka aplikasi lain. Geser kapsul untuk memindahkannya. Ketuk untuk membuka panel. Ketuk bagian animasi untuk menciutkan panel.
4. **Buka game** menyembunyikan kapsul selama game berada di depan. Gunakan kontrol di game untuk mengganti ukuran atau mengatur ulang posisi.
5. **Hentikan** pada panel, notifikasi, atau aplikasi mengakhiri layanan. Kapsul tidak dimulai otomatis setelah proses dihentikan.

## Performa dan keseimbangan

Duel aktif mengikuti waktu giliran, termasuk bonus tempo. Saat jeda, pengatur giliran berhenti. Saat layar mati, kapsul dilepas dan progres dihitung saat kembali. Simulasi di atas lima detik dijalankan di luar thread tampilan. Cache gambar arena dan kapsul dibatasi hingga 12 MiB atau seperdua belas heap aplikasi, mana yang lebih kecil.

Serangan dasar Bara dan Gema naik 16%, Pijar 12%, dibulatkan ke bawah sebelum bonus peralatan. Pengujian otomatis membandingkan waktu tamat kelima kurir tanpa peralatan dan membandingkan progres langsung dengan simulasi offline saat tempo berubah.

## Pengaturan

Musik awalnya mati dan efek suara aktif. Saat diaktifkan, loop instrumental Priok dipakai di semua wilayah. Audio berhenti saat aplikasi kehilangan fokus. Pengaturan tersimpan otomatis di perangkat. Lima bunyi permainan dibuat dengan `python tools/score.py`; asal loop musik dicatat di [audisi Priok](docs/tasks/execution/priok-audio-audition.md).

Matikan **Efek visual** untuk menyembunyikan kilatan, partikel, angka melayang dan paralaks. **Hemat baterai** mengurangi frekuensi gambar arena dan kapsul tanpa mengubah perhitungan duel. Layar pengaturan juga menyediakan pratinjau ukuran dan jarak kapsul dari atas. Geser kapsul langsung untuk memindahkannya secara horizontal.

## Hasil pengiriman

Tekan **Lihat hasil** saat duel atau jeda. Laporan menunjukkan hasil sejak terakhir mulai atau melanjutkan duel, termasuk wilayah baru, perubahan stok bekal dan bahan. Angka tetap selama laporan dibuka, sementara duel aktif tetap berjalan. Hadiah langsung masuk tanpa tombol klaim. Memulai sesi baru mengganti laporan. Mengganti kurir, melakukan upgrade atau keluar dari tahap ulang menutup riwayat sesi tersebut.

Setelah pergi setidaknya 10 detik saat duel berjalan, laporan menampilkan hasil selama pergi, termasuk ketika kapsul aktif. Progres offline dibatasi delapan jam. Saat kalah, gunakan **Coba lagi** atau kembali untuk mengatur perlengkapan.

## Pilih rute

Buka **Rute** sebelum berangkat atau saat jeda. Priok terbuka setelah tahap 100 dan Kuningan setelah tahap 200. Pilih tahap melalui penggeser, tombol satu langkah atau nomor bos.

**Ulang tahap** menjalankan satu tahap yang sudah selesai. Hadiah langsung masuk dan bekal terpakai seperti biasa. Tekan **Kembali ke rute utama** setelah menang, kalah atau menjeda pengulangan. Posisi duel utama tetap tersimpan. Perubahan kurir dan tas tersedia kembali di rute utama.

## Aturan MVP

- Setiap wilayah berisi 100 tahap. Tiga gelombang per tahap biasa dan satu bos setiap kelipatan 10. Urutan wilayah Manggarai, Priok, Kuningan.
- Setiap 100 XP menaikkan level. Setiap tiga kroco atau satu bos memberi pelat baja. Saat jeda buka **Buka tas** untuk memasang senjata, rompi, sepatu, baterai dan satu modul. Semua tersedia sejak awal. Peningkatan hingga +5 memakai koin dan bahan dari duel. Level senjata tersimpan per kurir, perlengkapan lain dipakai bersama.
- Pilih satu bekal otomatis. Stok berkurang saat efek terpicu dan pilihan berulang tiap tahap selama stok tersedia. P3K memulihkan HP, minuman mempercepat duel, semprotan memulihkan HP tiap awal gelombang dan granat asap menahan serangan pertama.
- Skill otomatis mengikuti penghitung tiap kurir. Pertempuran memakai satu target sekaligus. Ilustrasi, variasi serangan area dan pola bos akan dikembangkan lagi.
- Kekalahan menghentikan duel. Coba lagi mengulang tahap dengan HP penuh dan mempertahankan hadiah. Setelah tahap 300 rute selesai.
- Menutup kapsul hanya menghentikan layanan tampilan. Saat kembali, game menghitung ulang hingga 8 jam yang terlewat, kecuali saat dijeda atau kalah. Hadiah langsung masuk. Waktu mengikuti jam perangkat.

Posisi awal berada di bawah bilah status. Beberapa aplikasi dapat menyembunyikan overlay. Layanan memakai tipe specialUse dan perlu ditinjau sebelum distribusi melalui Google Play.
![Konsep pemilihan kurir dan rute](phase-0/kabut-v4/03-berangkat.png)

*Konsep visual Phase 0. Menu Rute tersedia saat permainan dijeda.*

## Kandidat rilis 1.0.0

Lihat [persiapan Google Play](release/PLAY.md) dan [kebijakan privasi](app/src/main/res/raw/privacy.txt). CI membuat APK dan AAB produksi tanpa tanda tangan serta menguji varian rilis di Android 16 dengan kunci sementara. Kunci uji tidak digunakan untuk distribusi produksi. Aplikasi belum dipublikasikan ke Google Play.

## APK debug

Buka [GitHub Actions](https://github.com/Nugrohodwi14/taskbarhero-mobile/actions/workflows/android.yml), pilih build sukses, lalu unduh dan ekstrak artefak **rel-neon-debug**. Minimum Android 8.0 (API 26). APK debug ditujukan untuk pengujian. Tanda tangan debug dapat berbeda antar-run CI.

## Build lokal

Gunakan JDK 17 dan Android SDK Platform 36. Buka folder ini di Android Studio atau atur ANDROID_HOME ke direktori SDK. Dari PowerShell jalankan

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
