# Guitar Tuner Android

Aplikasi penyetem gitar standar berbasis mikrofon Android.

- Deteksi nada dan frekuensi secara real-time.
- Tuning standar gitar: E2, A2, D3, G3, B3, E4.
- Indikator cents untuk membantu menyetem terlalu tinggi/rendah.
- Izin mikrofon diminta saat aplikasi pertama kali dibuka.

## Build lokal
JDK 17, Android SDK 35, Gradle 8.9:
`gradle -p guitar-tuner assembleDebug`

APK: `guitar-tuner/app/build/outputs/apk/debug/app-debug.apk`
