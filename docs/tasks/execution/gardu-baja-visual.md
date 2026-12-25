# Ancang-ancang Gardu Baja

## Prompt

> oke simpen PixelFX sebagai reference kita kalo mau ngasih visual. terus coba implement yg lu rencanain itu

## Keputusan/hasil

PixelFX dicatat di `DESIGN.md`; atlas delapan frame dan atribusi ikut di aplikasi. Arena menampilkan percikan biru di lampu Gardu Baja sebelum serangan balasan yang menghasilkan damage. Efek mengikuti pengaturan Efek visual, tidak menambah VFX kapsul, dan tidak mengubah damage atau jadwal simulasi.

## Verifikasi/lanjutan

`assembleDebug` dan 21 tes terpilih lulus (`MotionTest`, `BattleTest`, `InventoryTest`, `PhaseNineTest`, `DisplayOptionsTest`, `CapsuleAreaTest`). Preview emulator mengonfirmasi efek terlihat saat aktif dan tidak terlihat ketika dimatikan tanpa menghentikan duel. Status integrasi cek di Git; preview perangkat asal dicatat [terpisah](gardu-baja-emulator.md).
