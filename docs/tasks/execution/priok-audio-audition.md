# Audisi musik Priok dengan ACE-Step 1.5

## Prompt

> oke go

Tindak lanjut [riset ACE-Step 1.5](../research/ace-step-1-5.md): coba kandidat instrumental original Priok dan bandingkan dengan loop saat ini.

> tadi nambahin musik tema apa gimana

Klarifikasi: loop instrumental berlatar Pelabuhan Priok dibuat sebagai kandidat soundtrack, bukan musik yang sudah dipasang di game. APK masih memutar `rails.wav`.

> coba bukain foldernya

## Keputusan/hasil

Kandidat Priok awalnya dibuat sebagai bahan audisi di luar `app/`. Setelah [dipilih untuk semua wilayah](shared-priok-soundtrack.md), WAV audisi dipindah ke [aset BGM aplikasi](../../../app/src/main/res/raw/rails.wav). Angka A/B di bawah membandingkan kandidat dengan musik lama, bukan dengan aset yang sekarang.

## Verifikasi/lanjutan

ACE-Step 1.5 source `2e59c9d00d62c86ddb3d3b779203a20663f001f7`, checkpoint `acestep-v15-turbo` revisi `19671f406d603126926c1b7e2adc169acbcade22`, seed `16427`, delapan langkah, tanpa LM atau audio referensi. PyTorch `2.7.1+cpu` dipakai setelah unduhan wheel CUDA tidak selesai. Runtime model ada di `.runtime/ace-step/.venv-cpu/` pada perangkat asal.

Prompt model:

> Original instrumental underscore for a neon freight terminal at night, 120 BPM, steady 4/4 minimal downtempo electronic groove. A soft rounded mono synth bass pulse, muted kick, dry metallic rail clacks and short relay ticks, distant cool analog pad. Sparse, understated, one repeating two-bar groove with a constant dynamic, space for game hit sounds, no featured melody, no solos, no voices, no build or ending. The beat is already running at the first bar and continues unchanged.

Metadata: 120 BPM, 4/4, D minor, `[Instrumental]`, durasi permintaan 24 detik. Hasil 48 kHz dipotong dari detik 5,991 menjadi 16 detik, dijadikan mono PCM 16-bit 22.050 Hz, dengan crossfade 50 ms dan RMS disamakan ke versi lama `rails.wav`.

| Pemeriksaan | BGM lama | Kandidat Priok |
|---|---:|---:|
| RMS sebelum gain pemutar | −17,24 dBFS | −17,24 dBFS |
| Puncak campuran dengan SFX | −6,68 dBFS | −6,96 dBFS |
| Selisih sampel di sambungan loop | 0,002106 | 0 |

Campuran A/B memakai dua putaran loop dengan jadwal dan gain SFX yang sama, bukan rekaman gameplay. Tidak ada clipping digital pada campuran. Kandidat didekode menjadi 705.600 byte, di bawah batas per sampel `SoundPool`. Selisih sampel nol bukan bukti sambungan ritmenya tidak terasa. Dengarkan A/B untuk menilai sambungan, apakah pukulan tetap jelas, dan apakah loop enak setelah beberapa putaran. Belum ada uji dengar langsung di emulator.
