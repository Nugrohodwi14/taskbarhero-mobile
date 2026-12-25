# Sepuluh repo Compose untuk Rel Neon

## Prompt

> gini deh list in 10 repo compose yg paling powerfull buat scalling pengerjaan game kita ini dari semua sisi UIUX, design, performance, animasi, teks

## Keputusan/hasil

Ini acuan utama UI Rel Neon. Urutan berdasarkan manfaat untuk Rel Neon, bukan jumlah bintang. Contoh kode bukan dependensi yang harus dipasang. Lihat [workflow desain](../../design-workflow.md) untuk penerapannya.

| # | Repo | Manfaat untuk Rel Neon |
|---|---|---|
| 1 | [android/compose-samples](https://github.com/android/compose-samples) | **UI/UX dan motion.** Jetsnack untuk komponen bertema, Reply untuk layout layar lebar, Jetchat untuk pola state UI. Mulai dari Tas dan Rute. |
| 2 | [material-foundation/material-theme-builder](https://github.com/material-foundation/material-theme-builder) | **Figma ke Compose.** Sepakati warna, kontras, dan skala tipografi. Adaptasi token tanpa mengganti identitas visual Rel Neon dengan tema generik. |
| 3 | [android/nowinandroid](https://github.com/android/nowinandroid) | **Arsitektur UI.** Ambil pola state satu arah dan komponen yang menerima state/callback. Jangan menyalin semua modul atau stack dependensinya. |
| 4 | [android/performance-samples](https://github.com/android/performance-samples) | **Performa.** Pakai Macrobenchmark/Perfetto sebagai referensi mengukur buka game, gulir Tas, dan frame arena di perangkat fisik. Kapsul perlu skenario tersendiri; emulator berguna untuk cek UI, bukan angka performa rilis. |
| 5 | [takahirom/roborazzi](https://github.com/takahirom/roborazzi) | **Regresi visual.** Mulai dari snapshot Tas/Rute untuk layar sempit dan font besar. Dependensi tes saja; izin serta interaksi overlay tetap diuji di emulator/perangkat. |
| 6 | [androidx/androidx — Compose UI Text](https://github.com/androidx/androidx/tree/androidx-main/compose/ui/ui-text) | **Teks native.** `AnnotatedString` dan `SpanStyle` untuk penekanan hadiah/HP pada laporan; string resource dan plural Android untuk lokalisasi. Tidak perlu parser teks untuk label singkat. |
| 7 | [airbnb/lottie-android](https://github.com/airbnb/lottie-android) | **Animasi UI.** Opsional untuk satu-shot rute terbuka/hadiah dari aset JSON desainer. Untuk transisi sederhana gunakan Compose bawaan; VFX duel tetap sprite/Canvas. |
| 8 | [skydoves/Balloon](https://github.com/skydoves/Balloon) | **Onboarding.** Opsional untuk tooltip kontekstual pertama kali di Tas atau petunjuk kapsul di dalam game. Mulai dengan tooltip Material jika cukup. |
| 9 | [coil-kt/coil](https://github.com/coil-kt/coil) | **Gambar layar Compose.** Pertimbangkan decoding sesuai ukuran dan cache kalau daftar potret/item makin besar. Jangan mengganti cache sprite `Arena` atau menambah jaringan untuk aset lokal. |
| 10 | [mikepenz/multiplatform-markdown-renderer](https://github.com/mikepenz/multiplatform-markdown-renderer) | **Teks panjang.** Opsional jika nanti ada kodex, arsip pesan radio, atau panduan dalam Markdown. Jangan pakai untuk nama item atau HUD. |

## Verifikasi/lanjutan

README atau sumber upstream untuk semua repo sudah diperiksa. Proyek sekarang memakai Kotlin 1.9.25 dan Compose BOM 2024.12.01; kompatibilitas versi library belum diuji. Tidak ada instalasi atau perubahan game.

Pilot: satu irisan Tas. Pakai token tema bersama, komponen Compose yang menerima state, resource teks, lalu snapshot pada font normal/besar dan ukur frame saat menggulir. Jangan ubah `Battle`, Room, atau renderer arena/kapsul demi pilot ini.
