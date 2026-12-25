# Workflow desain Rel Neon

[Sepuluh repo Compose](tasks/research/compose-repo-shortlist.md) adalah acuan utama Maul dan Dwi. Pin versi sebelum memasang library; contoh upstream bukan alasan untuk menaikkan Kotlin/Compose atau menambah dependensi tanpa kebutuhan.

## Arah UI utama

- **Produk:** idle RPG kurir di jaringan rel Jakarta.
- **Karakter:** hangat, tangguh, mudah dibaca sambil jalan. Cahaya sinyal jingga dipakai untuk aksi utama, bukan di semua kontrol.
- **Dunia:** tiket kertas, panel kontrol grafit, dan aset kurir serta arena yang sudah ada. Warna HP berbeda dari XP dan keduanya selalu disertai angka.
- **Hierarki:** potret, level, HP, dan XP; kategori atribut; pintasan; lalu arena. Tombol pengiriman tetap terjangkau saat isi layar digulir.
- **Referensi:** [Postknight](https://postknight.com/1/) untuk keterbacaan HUD RPG dan letak pintasan. Jangan menyalin gambar, tata letak persis, atau rumusnya. STR, AGI, INT, dan VIT belum punya nilai atau efek di Rel Neon. Statistik duel yang ada tetap dibaca dari progres game.

## Skill lokal per perangkat

[UI/UX Pro Max](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill) dipakai untuk mencari pedoman Compose dan aksesibilitas. [Unslop](https://github.com/heydamir/unslop), oleh Damir Sokolovsky (CC BY 4.0), dipakai untuk audit visual. Keduanya adalah alat desain, bukan dependensi APK. Folder `.agents/skills/` diabaikan Git dan Graphify.

Dari root repo, jalankan di Bash atau Git Bash (Node.js/npm, Git, dan Python 3 diperlukan):

```sh
npm exec --yes --package ui-ux-pro-max-cli@2.15.0 -- uipro init --ai universal --offline
mkdir -p .runtime/design-tools .agents/skills
git clone --no-checkout https://github.com/heydamir/unslop.git .runtime/design-tools/unslop
git -C .runtime/design-tools/unslop checkout --detach 7b01aa91a3f0074dadc00d6d4b3d098ab12dcbfd
cp -R .runtime/design-tools/unslop/skills/unslop .agents/skills/
```

Buka sesi baru bila skill belum muncul. Untuk perubahan berikutnya, cek UI sungguhan di emulator: layar sempit, font besar, status duel, kontrol yang dinonaktifkan, serta tombol utama. Pakai Compose bawaan untuk transisi sederhana dan jangan pindahkan perhitungan duel ke animasi.
