# Benahi tampilan utama Rel Neon

## Prompt

> oke sekarang 10 repo itu lu simpen dan jadiin acuan utama. sekarang gua mau buat tampilan utama yang proper dulu terus instal uiux pro max juga dan unslop gua suka UI nya PostKnight bisa lu pake jadi referensi tuh ada healthbar, level, str, agi, int, vit terus baru icon tas,skills dll . kita benahi ui dulu baru lanjut ke game design terkait atrribute player

> oke push ke main

Target: `origin/main` dengan push biasa. Perubahan lokal di luar commit tidak ikut.

## Keputusan/hasil

- [Shortlist Compose](../research/compose-repo-shortlist.md) menjadi acuan utama. UI/UX Pro Max dan Unslop dipasang sebagai skill lokal yang ditemukan OMP; cara memasangnya di perangkat lain tercatat di [workflow desain](../../design-workflow.md).
- Audit layar lama: status kurir di bawah beberapa tombol, potret tidak menyatu dengan status, dan tombol penting ikut hilang ke bawah saat layar digulir. Arah baru mengambil hierarki HUD dari [Postknight](https://postknight.com/1/), dengan potret atlas, panel grafit, dan jingga sinyal milik Rel Neon.
- HUD menampilkan level, HP/XP aktual, serta STR/AGI/INT/VIT sebagai kategori berlabel belum aktif. Pintasan Rute, Tas, Skill dan Hasil membawa pemain ke fitur asli. Dialog Skill membaca jurus, daya, ATK, dan DEF saat ini; tombol utama tidak ikut tergulir.
- Simulasi, penyimpanan, dan aset Postknight tidak ikut berubah atau dibawa ke proyek. Desain nilai, alokasi, dan efek STR/AGI/INT/VIT tetap di luar pekerjaan ini.

## Verifikasi/lanjutan

19 tes duel/progres lulus. Build debug dan release berhasil. Build debug dipasang ulang lewat `:app:installDebug` dan Rel Neon dibuka di emulator pengguna. HUD juga diperiksa pada emulator uji 320 dp dengan font 150%: keempat pintasan punya tinggi yang sama, panel atribut tetap terbaca, dan aksi utama tetap terlihat. Smoke release pada Android API 37 lulus: HUD awal, dialog Skill, Tas, Rute, mulai, laporan, jeda, dan lanjut setelah restart. Smoke debug menyelesaikan semua asersi kapsul tetapi runner mencapai timeout saat pengambilan log akhir.
