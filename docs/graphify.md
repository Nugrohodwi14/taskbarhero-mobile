# Graphify lokal

[Graphify CLI](https://docs.graphify.com/open-source/installation) memetakan kode Kotlin tanpa akun atau API key. Versi yang dipakai untuk Rel Neon: `graphifyy==0.9.133`. Gunakan Python 3.11.5–3.14. Jalankan dari root repo setelah pindah branch atau mengambil perubahan yang ingin dipetakan.

## Windows (PowerShell)

```powershell
python -m venv .runtime/graphify
$graph = '.\.runtime\graphify\Scripts\graphify.exe'
.\.runtime\graphify\Scripts\python.exe -m pip install graphifyy==0.9.133
& $graph --version
& $graph extract . --code-only
& $graph cluster-only . --no-label
& $graph query 'GameSession Battle Progress'
```

## macOS atau Linux

```sh
python3 -m venv .runtime/graphify
.runtime/graphify/bin/python -m pip install graphifyy==0.9.133
.runtime/graphify/bin/graphify --version
.runtime/graphify/bin/graphify extract . --code-only
.runtime/graphify/bin/graphify cluster-only . --no-label
.runtime/graphify/bin/graphify query 'GameSession Battle Progress'
```

Setelah instalasi pertama, cukup ulangi tiga perintah terakhir untuk memperbarui dan mencari graph. Laporan ada di `graphify-out/GRAPH_REPORT.md`. Folder `.runtime/` dan `graphify-out/` bersifat lokal dan tidak masuk Git; perangkat lain membangun ulang dari commit yang sama. Jangan mengandalkan urutan komunitas atau graph yang belum diperbarui untuk memutuskan arsitektur. Konteks yang harus dibagikan tetap dicatat di [catatan tugas](tasks/README.md).
