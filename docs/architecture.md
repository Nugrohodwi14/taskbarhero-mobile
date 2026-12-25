# Clean Architecture Rel Neon

Clean Architecture adalah aturan arah dependensi, bukan kewajiban membuat modul Gradle untuk setiap lapisan. `app` tetap satu modul sampai ada kebutuhan nyata untuk memisahkannya.

| Lapisan | Tanggung jawab |
|---|---|
| Domain | Model permainan dan aturan deterministik: duel, hadiah, perlengkapan, bekal, rute, serta perhitungan waktu. Kotlin yang bisa diuji di JVM tanpa Android atau Room. Waktu datang dari pemanggil. |
| Aplikasi | Orkestrasi perintah pemain dan sinkronisasi sesi. Mendefinisikan kontrak penyimpanan/jam yang dibutuhkannya, menggunakan domain, dan tidak mengandalkan detail Room atau Compose. |
| Adaptor | Penyimpanan Room, jam perangkat, serta integrasi lifecycle Android. Pemetaan antara entitas Room dan model domain dilakukan di batas penyimpanan. |
| Presentasi | Compose, arena, kapsul, preferensi visual, dan audio. Menampilkan state dan event dari aplikasi; tidak menghitung atau menulis ulang hasil duel. |

## Kondisi sekarang

`Battle.kt`, `Inventory.kt`, `Routes.kt`, dan `Report.kt` memuat aturan permainan, tetapi semuanya masih memakai `Progress` yang sekaligus entitas Room. `Progress.kt` juga memuat DAO dan migrasi. `GameSession.kt` masih menggabungkan orkestrasi, state Compose, dan pembukaan database. Jadi struktur saat ini **belum sepenuhnya memisahkan lapisan**.

Saat perubahan berikutnya memang menyentuh batas itu, pertahankan engine deterministik dan pisahkan model permainan dari entitas Room. Pasang implementasi penyimpanan di sisi Android, bukan di domain. Jangan menambah abstraksi untuk fitur presentasi murni. Jika struktur simpanan berubah, pertahankan data pemain dan verifikasi migrasinya. Perubahan battle harus tetap menjaga kesetaraan duel aktif dan simulasi offline.
