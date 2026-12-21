# Caturir ♟

Caturir adalah game catur dua pemain yang dapat dimainkan di browser dan sebagai aplikasi Android.

## Fitur permainan

- Aturan catur standar dan validasi langkah legal melalui chess.js
- Rokade, en passant, promosi pion, skak, dan skakmat
- Urungkan langkah dan mulai permainan baru
- Balik papan
- Riwayat langkah dan salin PGN
- Tampilan responsif untuk layar HP

## Menjalankan versi web

```bash
npm install
npm run dev
```

## Membuat APK Android secara lokal

Persyaratan: Node.js 22, JDK 17, Android SDK, dan Gradle 8.9.

```bash
npm install
npm run build:android
gradle -p android assembleDebug
```

APK debug berada di:

`android/app/build/outputs/apk/debug/app-debug.apk`

## Build otomatis dengan GitHub Actions

Setiap push ke branch `main` yang mengubah file game, konfigurasi, atau folder Android akan menjalankan workflow **Build Caturir Android APK**.

Untuk menjalankan secara manual:
1. Buka tab **Actions** pada repositori.
2. Pilih **Build Caturir Android APK**.
3. Klik **Run workflow**.
4. Tunggu sampai status build menjadi hijau.
5. Buka hasil run dan unduh artifact **Caturir-Android-APK**.
6. Ekstrak ZIP, lalu pasang file `app-debug.apk` di perangkat Android.

Artifact APK tersedia selama 30 hari. APK debug cocok untuk pengujian dan pemasangan pribadi; distribusi resmi ke Play Store memerlukan APK/AAB release yang ditandatangani dengan kunci rilis.

## Teknologi

- HTML, CSS, JavaScript
- chess.js
- Vite
- Android WebView dan AndroidX WebKit
- Gradle
- GitHub Actions
