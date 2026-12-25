# Refresh emulator setelah perubahan game

## Prompt

> gini deh gua mau lu remember setiap kali ada perubahan ke game dan posisi emulator jalan gua mau lu otomatis restart biar gua liat hasilnya

## Keputusan/hasil

Simpan preferensi di `AGENTS.md`: setelah perubahan yang masuk APK diverifikasi, pasang build debug terbaru dan buka ulang Rel Neon di emulator pengguna yang sudah berjalan. Jangan merestart emulator itu sendiri, mereset save, atau membuka emulator yang sedang mati. Dokumentasi, tooling, dan aset audisi di luar APK tidak memicu refresh.

## Verifikasi/lanjutan

Perubahan ini hanya aturan sesi, jadi tidak memicu build atau refresh emulator. Refresh dilakukan saat asisten mengerjakan perubahan game berikutnya; bukan watcher untuk perubahan di luar sesi.
