# Caturir ♟

Caturir adalah game catur dua pemain yang dapat dijalankan di browser dan sebagai aplikasi desktop Windows.

## Menjalankan versi web

Project menggunakan Vite dan library [chess.js](https://github.com/jhlywa/chess.js).

```bash
npm install
npm run dev
```

## Build versi web

```bash
npm run build
```

Hasil build web berada di folder `dist/`.

## Menjalankan sebagai aplikasi desktop

Aplikasi desktop menggunakan Electron.

```bash
npm install
npm run dist:win
```

Installer Windows akan dibuat di folder `release/`.

## Build otomatis melalui GitHub Actions

Workflow **Build Caturir for Windows** berjalan otomatis ketika file aplikasi yang relevan diubah dan di-push ke branch `main`.

Untuk menjalankan build secara manual:
1. Buka tab **Actions** di repositori GitHub.
2. Pilih **Build Caturir for Windows**.
3. Klik **Run workflow**.
4. Tunggu sampai proses build selesai.
5. Buka hasil workflow dan unduh artifact **Caturir-Windows-Installer**.

Artifact berisi installer Windows `.exe` dan tersedia selama 30 hari.

## Fitur game

- Aturan catur standar dan validasi langkah legal
- Rokade, en passant, promosi pion, skak, dan skakmat
- Urungkan langkah, balik papan, dan salin PGN
- Tampilan responsif

## Teknologi

- HTML, CSS, JavaScript
- chess.js
- Vite
- Electron
- GitHub Actions
