# Workflow Maul dan Dwi + Graphify

## Prompt

> oke skip dulu bro inget ya 1. project ini clean architecture 2. setiap prompt itu kecatet di md file dan lu split md file berdasar tugas apapun itu dari planning riset eksekusi . karena utamanya bakal di kerjain dua orang ini project gua maul dan temen gua dwi . nah bisa juga kami akses nya dari device yg beda2 jadi konteks harus tetep jalan install graphiphy juga ya

## Keputusan/hasil

- WFC ditunda. Clean Architecture jadi aturan dari sekarang, tanpa mengklaim implementasi lama sudah sepenuhnya terpisah.
- `AGENTS.md` mengarahkan asisten ke aturan dan indeks tugas. Prompt proyek yang tersedia dicatat ulang per tugas; penerus membaca catatan dari branch yang sama, bukan riwayat chat lokal.
- Graphify CLI dipasang per perangkat di `.runtime/graphify`, tanpa hook, akun hosted, atau pemindaian semantik. Panduan lintas OS dan versi paket ada di [Graphify](../../graphify.md).

## Verifikasi/lanjutan

`graphify --version` mengembalikan `0.9.133` di perangkat asal. Ekstraksi AST dan pengelompokan berhasil (340 node, 655 relasi); query `GameSession Battle Progress` menemukan ketiga simbol. Parser hanya membaca sebagian `Arena.kt` dan `CapsuleService.kt`; cek kode sumber untuk detail keduanya. Tautan dan struktur catatan Markdown lulus pemeriksaan. Perangkat lain mengambil commit dokumen dari remote lalu memasang CLI dan membuat ulang graph lokal mengikuti panduan.
