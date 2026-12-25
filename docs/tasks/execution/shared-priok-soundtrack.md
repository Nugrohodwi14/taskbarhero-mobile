# Loop Priok untuk semua wilayah

## Prompt

> oke terapin ke semua map deh pake itu dulu

## Keputusan/hasil

[Kandidat Priok](priok-audio-audition.md) menjadi BGM bersama di Manggarai, Priok, dan Kuningan. `GameAudio` tetap memakai satu aset `R.raw.rails`, tanpa cabang per wilayah atau runtime AI. `tools/score.py` hanya membuat lima bunyi permainan dan tidak lagi menimpa BGM.

## Verifikasi/lanjutan

- WAV dalam APK identik dengan hasil audisi: 16 detik, PCM mono 22.050 Hz. Lima SFX hasil regenerasi identik byte demi byte.
- `:app:installDebug` sukses. Rel Neon dibuka ulang di emulator preview tanpa menghapus simpanan.
- Mixer Android mengonfirmasi track 352.800 frame tetap aktif setelah satu putaran. Toggle Musik menghentikan BGM dan mengaktifkannya kembali. Emulator ditinggalkan di layar utama dengan musik aktif seperti sebelumnya. Tidak ada uji terpisah di setiap wilayah; ketiganya memakai pemutar global yang sama.
