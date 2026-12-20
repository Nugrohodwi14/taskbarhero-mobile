# Rel Neon · Google Play Indonesia

## Materi toko

**Nama** — Rel Neon

**Deskripsi singkat**

Antar paket, lawan bos, dan pantau kurirmu lewat kapsul kecil di layar.

**Deskripsi lengkap**

Dari Depo Manggarai hingga Menara Kuningan, satu paket harus melewati 300 tahap. Pilih Kilat, Bara, Bidik, Gema, atau Pijar. Setiap kurir punya cara sendiri menghadapi penjaga jalur Jakarta.

Pertarungan berlangsung otomatis. Tentukan bekal, pasang perlengkapan, dan tingkatkan senjata khas kurirmu. Ulangi tahap yang sudah selesai untuk mengumpulkan bahan tanpa kehilangan posisi duel utama.

Ingin melihat perjalanan sambil membuka aplikasi lain? Aktifkan kapsul dan izinkan Rel Neon tampil di atas aplikasi lain. Geser kapsul ke posisi yang nyaman atau ketuk untuk kembali ke duel. Mode ini opsional.

Main tanpa akun dan tanpa koneksi internet. Saat duel aktif, progres yang terlewat dihitung hingga delapan jam. Simpanan hanya tersedia di perangkat ini. Menghapus data aplikasi atau mencopot game akan menghapus progres.

**Catatan versi 1.0.0**

Lima kurir, tiga wilayah, 300 tahap, pertarungan bos, perlengkapan, laporan offline dan mode kapsul opsional.

## Pemeriksaan sebelum distribusi

- ID aplikasi `id.relneon.game`, versi 1.0.0 (10), Android 8.0 ke atas, target API 36. Pastikan ID dan kode versi tersedia di akun penerbit.
- Gunakan ikon 512 × 512, grafis 1024 × 500 dan tangkapan layar ponsel dari build yang diuji. [Spesifikasi aset](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en).
- Tinjau [teks privasi](../app/src/main/res/raw/privacy.txt) dan identitas penerbit. URL publik yang disiapkan [Kebijakan privasi Rel Neon](https://raw.githubusercontent.com/Nugrohodwi14/taskbarhero-mobile/main/app/src/main/res/raw/privacy.txt). Periksa akses tanpa login dan sediakan email dukungan yang dipantau penerbit.
- Draf Keamanan Data berdasarkan build ini — tanpa akun, iklan, analitik atau pengiriman data pengguna. Room dan preferensi lokal. Verifikasi kembali dependensi dan manifest final. Isi target audiens, rating IARC dan akses aplikasi di Play Console.
- Uji instalasi dan pembaruan dengan kunci yang sama di perangkat fisik, penolakan izin, layar mati, mode hemat daya dan ketahanan baterai. Mulai dari jalur pengujian internal. Penuhi syarat pengujian yang ditampilkan untuk akun penerbit.

## Deklarasi layanan latar depan

Jenis `specialUse`. Pemain memulai sendiri pratinjau duel melalui tombol Aktifkan kapsul. Selama aktif, layanan menjaga jendela kecil tetap terlihat di atas aplikasi lain. Jika ditunda atau dihentikan, pemain kehilangan pratinjau langsung. Progres tetap dihitung saat kembali. Pemain dapat menghentikan layanan lewat panel, notifikasi, atau game. Layar mati menyembunyikan pratinjau.

Rekam demonstrasi tanpa data pribadi. Mulai duel, aktifkan kapsul, tunjukkan persetujuan izin, buka aplikasi lain, geser kapsul, buka panel dan tekan Hentikan. Siapkan tautan video untuk peninjau. Kelayakan ditentukan Google Play. Jika penggunaan ditolak, evaluasi build tanpa layanan overlay sebelum pengajuan ulang. [Panduan deklarasi](https://support.google.com/googleplay/android-developer/answer/13392821?hl=en).

## Penandatanganan

Artefak CI `release-unsigned` berisi APK dan AAB tanpa tanda tangan. Ekstrak ke `build/phase-10/unsigned`. Dengan JDK 17 dan Android Build Tools 36 di PATH, gunakan `tools/sign-release.ps1 -KeyStore <lokasi> -KeyAlias <alias>` untuk distribusi APK langsung dan unggahan AAB dengan satu kunci lokal. Jaga cadangan kunci dan sandi secara terpisah. Jangan unggah kunci ke repo.

Jika memakai Play App Signing dengan kunci aplikasi berbeda dari kunci unggah, APK yang ditandatangani lokal tidak bisa memperbarui instalasi dari Play. Gunakan jalur pengujian Play untuk menguji pembaruan pengguna Play. [Panduan resmi](https://developer.android.com/studio/publish/app-signing).
