# FitPulse Arena

> *"Train with Purpose. Compete with Yourself."*

**FitPulse Arena** adalah aplikasi kebugaran berbasis **Android Native** (Kotlin + XML Views + ViewBinding + Material Design 3) yang membantu pengguna merencanakan program latihan, mencatat set dan repetisi secara real-time, memantau progres mingguan, serta melacak konsistensi latihan dengan pendekatan *offline-first* pada fitur intinya.

---

## Fitur Utama

- **Beranda (`HomeFragment`)**: Sapaan personal, chip level pengguna, kartu hero program latihan hari ini, ring progres target mingguan, ringkasan metrik cepat, serta pintasan ke Catatan Pelatih dan Peta Lokasi Gym.
- **Latih (`TrainFragment`)**: 4 program latihan preset (*Push Day*, *Pull Day*, *Leg Day*, *Full Body*), perpustakaan gerakan berbasis Room Database dengan pencarian real-time, filter fokus otot, dan dialog tambah gerakan kustom.
- **Rincian & Sesi Latihan Aktif (`WorkoutDetailFragment` & `ActiveWorkoutActivity`)**: Pratinjau gerakan sebelum latihan, pengaturan beban (kg) dan repetisi (`+/-`), indikator titik set, log set per sesi, audio cue sintetis WAV (`NadaGenerator` + `SoundPool`), serta timer istirahat otomatis (`CountDownTimer`) dengan kontrol Jeda/Lanjut dan Lewati.
- **Ringkasan Latihan (`WorkoutSummaryActivity`)**: Animasi angka XP yang diperoleh, ringkasan durasi dan total set, serta fitur bagikan pencapaian (`Intent.ACTION_SEND`).
- **Progres (`ProgressFragment`)**: Grafik batang aktivitas 8 minggu terakhir, statistik *streak* harian dan level, 4 lencana pencapaian (*milestone*), dan daftar riwayat sesi selesai secara reaktif melalui Kotlin `Flow`.
- **Profil & Pengaturan (`ProfileFragment`)**: Biodata atlet, perhitungan *Body Mass Index* (BMI) otomatis, pengaturan fokus latihan dan durasi istirahat bawaan, switch **Mode Gelap/Terang**, pilihan **Bahasa (Indonesia / English)**, status pengingat latihan, dan reset data lokal.
- **Catatan Pelatih (`TrainingTipsActivity`)**: Integrasi REST API menggunakan Retrofit (`GET`, `POST`, `DELETE`) ke server simulasi publik [JSONPlaceholder](https://jsonplaceholder.typicode.com/).
- **Peta Lokasi Gym Terdekat (`GymSpotMapActivity`)**: Integrasi Google Maps SDK dan `FusedLocationProviderClient` dengan izin lokasi runtime, menampilkan posisi GPS pengguna beserta 3 titik simulasi tempat latihan di sekitarnya (dengan *fallback* koordinat Jakarta bila GPS tidak tersedia).

---

## Teknologi & Arsitektur

- **Bahasa & Build**: Kotlin `2.0.21`, Android Gradle Plugin `8.7.3`, KSP `2.0.21-1.0.28`, JDK 17
- **SDK**: `minSdk = 24` (Android 7.0 Nougat), `compileSdk = 35`, `targetSdk = 35` (Android 15)
- **UI**: XML Layouts (18 layout), Material Components `1.12.0`, ViewBinding, animasi terpusat di `MotionHelper` (menghormati `ANIMATOR_DURATION_SCALE`)
- **Penyimpanan Lokal**: Jetpack Room `2.6.1` (`fitpulse_arena.db`), Kotlin Coroutines `1.9.0` + `Flow`, `SharedPreferences` (`ProfilePrefsManager`, `SettingsManager`)
- **Jaringan & Lokasi**: Retrofit `2.11.0`, Gson `2.11.0`, OkHttp Logging Interceptor `4.12.0`, Google Play Services Maps `19.0.0` & Location `21.3.0`
- **Pengujian**: Unit test JUnit (`app/src/test/java/com/example/fitpulsearena/`)

---

## Cara Menjalankan Project

1. **Clone repository:**
   ```bash
   git clone https://github.com/hafidzfkri/FitPulseArena.git
   cd FitPulseArena
   ```
2. **Konfigurasi Google Maps API Key:**
   Buat atau buka file `local.properties` di root project (file ini diabaikan oleh `.gitignore`), lalu tambahkan:
   ```properties
   MAPS_API_KEY=ISI_API_KEY_GOOGLE_MAPS_ANDA
   ```
3. **Buka di Android Studio** atau jalankan build & unit test lewat terminal:
   ```bash
   ./gradlew testDebugUnitTest
   ./gradlew assembleDebug
   ```
