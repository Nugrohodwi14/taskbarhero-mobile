# ACE-Step 1.5

## Prompt

> https://github.com/ACE-Music/ACE-Step-1.5 coba cek ini

## Keputusan/hasil

[ACE-Step 1.5](https://github.com/ACE-Music/ACE-Step-1.5) layak diuji sebagai alat produksi musik instrumental di workstation, bukan dependensi runtime Android. Pertahankan loop dan lima bunyi permainan yang dibuat `tools/score.py` sampai ada kandidat yang lebih cocok. Jika dicoba, bandingkan satu cue instrumental original untuk Priok dengan musik sekarang. Periksa sambungan loop, volume relatif terhadap bunyi duel, dan apakah melodi terlalu dominan. Catat checkpoint, prompt, seed, dan edit audio yang dipakai jika kandidat dipilih.

Perangkat ini punya RTX 4060 Laptop dengan 8188 MiB VRAM. Dokumentasi upstream menyarankan model standar 2B Turbo dan LM 0.6B (PyTorch) di kelas 6–8 GB; jangan mulai dari XL (minimum 12 GB dengan offload). Angka ini rekomendasi upstream, bukan benchmark lokal.

`GameAudio.kt` memainkan loop 16 detik dan bunyi pendek dengan `SoundPool`. [Android membatasi tiap sampel hasil dekode ke sekitar 1 MB](https://developer.android.com/reference/android/media/SoundPool); mengganti WAV dengan Ogg saja tidak mengubah batas itu. Kandidat pendek dapat mengikuti format sekarang (mono PCM 22.050 Hz); untuk BGM panjang, pisahkan pemutar streaming lokal dari `SoundPool` yang tetap menangani SFX.

[Lisensi repo](https://github.com/ACE-Music/ACE-Step-1.5/blob/main/LICENSE) dan [model card standar](https://huggingface.co/ACE-Step/Ace-Step1.5) mencantumkan MIT, dan model card mengizinkan penggunaan komersial. Gunakan brief original dan periksa hasil sebelum dipaketkan; lisensi model tidak membuktikan audio tertentu bebas dari kemiripan dengan karya yang sudah ada.

## Verifikasi/lanjutan

README upstream, lisensi, model card, dokumentasi Android, `tools/score.py`, dan `GameAudio.kt` ditinjau. VRAM dicek dengan `nvidia-smi`. Tidak memasang model, menghasilkan musik, atau mengubah audio game.
