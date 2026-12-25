# Rel Neon — aturan kerja

Maul dan Dwi mengerjakan repositori ini dari perangkat yang berbeda. Git menyimpan konteks bersama; chat, emulator, dan graph lokal tidak ikut tersinkron.

## Clean Architecture

Ikuti [batas arsitektur](docs/architecture.md) untuk setiap perubahan. Arah dependensi menuju domain: aturan game tidak mengenal Android, Compose, Room, audio, atau renderer. Pertahankan satu sumber kebenaran duel untuk arena, kapsul, dan simulasi offline. Jangan lakukan refactor massal untuk perubahan yang tidak menyentuh batas antar-lapisan.

## Catat setiap prompt proyek

1. Saat mulai, baca [indeks tugas](docs/tasks/README.md) dan catatan tugas yang relevan. Cek branch dan perubahan lokal sebelum mengedit.
2. Catat setiap prompt pengguna sebelum mengerjakannya: satu file Markdown per tugas di `docs/tasks/planning/`, `docs/tasks/research/`, atau `docs/tasks/execution/`. Tindak lanjut untuk tugas yang sama ditambahkan sebagai entri prompt terpisah di file yang sama. Berlaku juga untuk pertanyaan, riset tanpa perubahan kode, dan tugas tooling.
3. Salin prompt proyek apa adanya kecuali rahasia, data pribadi yang tidak diperlukan, atau lokasi privat. Ganti bagian yang disensor dengan `[disunting]`. Jangan simpan pesan sistem, transkrip internal, kredensial, kunci rilis, atau dump data pemain.
4. Setelah bekerja, isi keputusan, status, bukti verifikasi, dan langkah berikutnya. Bedakan yang sudah dicek, belum dicek, dan ditunda. Perbarui indeks saat tugas baru dibuat atau status penting berubah.
5. Simpan catatan tugas di branch yang sama dengan perubahannya. Sebelum pindah perangkat atau giliran kerja, pastikan branch dan commit yang diperlukan sudah dibagikan lewat remote sesuai persetujuan tim. Di perangkat berikutnya, ambil branch itu lalu baca catatan tugas. Jangan asumsikan file lokal atau chat dari perangkat lain tersedia.

## Acuan UI utama

Gunakan [10 repo Compose](docs/tasks/research/compose-repo-shortlist.md) sebagai acuan utama untuk UI/UX, desain, performa, motion, dan teks. Terapkan pola yang cocok dengan versi Compose proyek; bukan daftar dependensi wajib. [Workflow desain](docs/design-workflow.md) mendokumentasikan UI/UX Pro Max, Unslop, dan arah visual Rel Neon.

## Preview emulator setelah perubahan game

Setelah perubahan kode atau aset yang masuk APK selesai dan cek terkait lulus, cek `adb devices -l`. Jika emulator preview pengguna sudah berjalan, build APK debug terbaru dengan `:app:assembleDebug` bila belum dibuat setelah edit terakhir. Targetkan serial emulator tersebut secara eksplisit. Jalankan `adb -s <serial> install -r app/build/outputs/apk/debug/app-debug.apk`, lalu `adb -s <serial> shell am force-stop id.relneon.game` dan `adb -s <serial> shell am start -W -n id.relneon.game/.MainActivity`. Pastikan Rel Neon kembali tampil sebelum melaporkan bahwa preview siap.

Pakai emulator yang pengguna pilih, atau satu-satunya emulator siap pakai jika hanya ada satu. Kalau ada beberapa dan target tidak jelas, jangan menebak. Jangan targetkan HP fisik, emulator tes sementara, atau perangkat offline. Jangan uninstall, hapus simpanan, reboot emulator, atau membuka emulator baru. Kalau instalasi gagal, laporkan penyebabnya tanpa mencoba menghapus data. Perubahan yang tidak masuk APK tidak memicu refresh.

## Graphify

Graphify adalah indeks kode lokal, bukan sumber keputusan atau pengganti catatan tugas. Lihat [instalasi dan perintah](docs/graphify.md). Gunakan pemindaian kode saja; jangan kirim dokumen, prompt, atau aset ke layanan Graphify. Cocokkan temuan graph dengan sumber sebelum mengubah kode.
