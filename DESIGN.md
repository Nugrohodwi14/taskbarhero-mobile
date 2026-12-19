# Rel Neon · Desain Android

[Panduan Figma](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=5-265) · [Komponen](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=2-16) · [Aset sumber](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=2-118) · [Panduan visual V4](phase-0/kabut-v4/PANDUAN.md)

## Prototipe

- [Perjalanan](https://www.figma.com/proto/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-3&page-id=0-1&starting-point-node-id=3-3&scaling=scale-down) — pilih kurir, rute dan tahap. Ketuk arena untuk melanjutkan simulasi sampai hadiah. Tombol Jeda membuka pengaturan.
- [Inventaris](https://www.figma.com/proto/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-116&page-id=0-1&starting-point-node-id=3-116&scaling=scale-down) — pilih kategori, lalu pasang atau tingkatkan modul.
- [Kapsul](https://www.figma.com/proto/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-918&page-id=0-1&starting-point-node-id=3-918&scaling=scale-down) — ketuk kapsul, lalu buka game atau sembunyikan untuk melihat hasil offline.

Prototipe memperagakan perpindahan layar dengan data contoh. Dari menu Mulai, 29 layar terhubung. Empat layar terpisah dapat dibuka langsung di Figma melalui [Capit Laut](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-679), [Raja Siar](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-710), [Kurir tumbang](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-803), [Senjata khas](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-1109). Pada layar Pilih rute satu panah melewati batas baris sekitar 6 px.

## Pemetaan Android

| Figma | Kotlin atau aset |
|---|---|
| [Pilih kurir](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-19) | [CourierScreen](app/src/main/java/id/relneon/game/MainActivity.kt#L63) |
| [Kilat](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=2-78) · [Bara](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=2-80) · [Bidik](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=2-82) · [Gema](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=2-84) · [Pijar](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=2-86) | [Sprite](app/src/main/java/id/relneon/game/MainActivity.kt#L50) dan [atlas](app/src/main/res/drawable-nodpi/couriers.png) |
| [Aksi utama](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=2-110) | [Tombol pemilihan kurir](app/src/main/java/id/relneon/game/MainActivity.kt) dan [GameStore](app/src/main/java/id/relneon/game/Progress.kt) |

Figma memakai Roboto dan frame 390 × 820. Phase 3 mencakup [arena](app/src/main/java/id/relneon/game/Arena.kt), [mesin duel](app/src/main/java/id/relneon/game/Battle.kt) dan [sesi bersama](app/src/main/java/id/relneon/game/GameSession.kt). Panel memakai Hentikan agar layanan bisa diakhiri secara eksplisit. Tautan ini dipelihara manual. Jika komponen dibuat ulang, perbarui ID node di sini dan tautan dokumentasi komponen di Figma. Izin file mengikuti pengaturan tim Altair.

[Kontrol kapsul](app/src/main/java/id/relneon/game/CapsuleControls.kt) · [Layanan dan panel](app/src/main/java/id/relneon/game/CapsuleService.kt) · [Area gerak](app/src/main/java/id/relneon/game/CapsuleArea.kt)

## Indeks 33 layar

| Lembar V4 | Kiri | Tengah | Kanan |
|---|---|---|---|
| [01-tas](phase-0/kabut-v4/01-tas.png) | [Bekal](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-116) | [Bahan](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-168) | [Peralatan](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-220) |
| [02-peralatan](phase-0/kabut-v4/02-peralatan.png) | [Garasi](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-292) | [Ganti modul](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-352) | [Tingkatkan modul](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-396) |
| [03-berangkat](phase-0/kabut-v4/03-berangkat.png) | [Mulai](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-3) | [Pilih kurir](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-19) | [Pilih rute](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-77) |
| [04-persiapan](phase-0/kabut-v4/04-persiapan.png) | [Pilih tahap](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-443) | [Kotak P3K](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-487) | [Siap berangkat](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-519) |
| [05-duel](phase-0/kabut-v4/05-duel.png) | [Kroco](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-566) | [Peringatan bos](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-593) | [Fase pertama](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-616) |
| [06-bos](phase-0/kabut-v4/06-bos.png) | [Gardu Baja](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-648) | [Capit Laut](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-679) | [Raja Siar](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-710) |
| [07-hasil](phase-0/kabut-v4/07-hasil.png) | [Hadiah](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-742) | [Rute terbuka](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-778) | [Kurir tumbang](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-803) |
| [08-pengaturan](phase-0/kabut-v4/08-pengaturan.png) | [Jeda](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-829) | [Pengaturan](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-856) | [Izin kapsul](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-896) |
| [09-kapsul](phase-0/kabut-v4/09-kapsul.png) | [Kapsul mini](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-918) | [Panel kapsul](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-929) | [Progres offline](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-943) |
| [10-kurir](phase-0/kabut-v4/10-kurir.png) | [Kilat](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-973) | [Bara](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-1000) | [Bidik](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-1027) |
| [11-kurir](phase-0/kabut-v4/11-kurir.png) | [Gema](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-1055) | [Pijar](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-1082) | [Senjata khas](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=3-1109) |

## Katalog musuh

[Depo Manggarai](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=4-543) · [Pelabuhan Priok](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=4-582) · [Menara Kuningan](https://www.figma.com/design/3wb5nNDPhyvnJiMzkg1Tqp/Rel-Neon?node-id=4-621) · [Pola serangan](phase-0/rel-neon-musuh.md)
