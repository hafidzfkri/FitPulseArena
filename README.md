# FitPulse Arena

> *"Train with Purpose. Compete with Yourself."*

**FitPulse Arena** adalah aplikasi kebugaran berbasis **Android Native** (Kotlin, XML Views, ViewBinding, Material Design 3) yang dirancang untuk membantu pengguna merencanakan program latihan, mencatat set dan repetisi secara real-time, memantau progres mingguan, serta membangun konsistensi latihan melalui pendekatan *offline-first* pada fitur intinya.

---

## Latar Belakang & Konsep

Banyak pemula kesulitan menjaga konsistensi latihan karena belum memiliki panduan program yang terstruktur, sering lupa mencatat beban dan repetisi sesi sebelumnya, serta tidak memiliki timer istirahat yang terintegrasi dengan pencatatan set. **FitPulse Arena** menggabungkan katalog latihan, sesi latihan terpandu, timer istirahat otomatis dengan umpan balik suara, dan sistem gamifikasi (*Experience Points* / XP, Level, *streak* harian, dan *milestone*) dalam satu aplikasi ringan yang tetap berjalan penuh tanpa koneksi internet.

---

## Fitur Utama

### 1. Beranda (`HomeFragment`)
- Sapaan personal berdasarkan waktu dan nama profil pengguna.
- Badge **Level** pengguna yang dihitung otomatis dari total XP.
- Kartu **Hero Program Hari Ini** untuk memulai latihan utama dengan satu ketukan.
- **Ring Progres Mingguan** yang menampilkan perbandingan sesi selesai terhadap target mingguan (`4/5 sesi minggu ini`).
- Tiga tile metrik ringkas (*streak*, estimasi beban/kalori, sesi bulan ini) serta pintasan ke **Catatan Pelatih** dan **Peta Lokasi Gym**.

### 2. Latih (`TrainFragment`) & Rincian (`WorkoutDetailFragment`)
- **4 Program Latihan Preset** (`PresetWorkoutsData`): *Push Day*, *Pull Day*, *Leg Day*, dan *Full Body*.
- **Perpustakaan Gerakan** berbasis Room Database dengan 10 gerakan awal yang otomatis diisi saat aplikasi pertama kali dijalankan (`ExerciseLibraryHelper.ensureSeeded()`).
- Pencarian real-time (`search`), 4 chip filter kategori fokus otot, dan dialog tambah gerakan kustom (`dialog_add_exercise.xml`).
- Halaman rincian (`WorkoutDetailFragment`) untuk meninjau daftar gerakan, target set, repetisi, dan estimasi durasi sebelum memulai sesi.

### 3. Sesi Latihan Aktif (`ActiveWorkoutActivity`) & Ringkasan (`WorkoutSummaryActivity`)
- Kontrol cepat `+/-` untuk beban (kg) dan jumlah repetisi dengan validasi input oleh `WorkoutSessionCalculator`.
- Indikator titik set dinamis dan daftar log set sementara selama sesi berjalan.
- **Audio Cue Sintetis WAV**: dibangkitkan langsung di memori dalam format PCM 16-bit oleh `NadaGenerator` dan disimpan sementara di `cacheDir` untuk diputar menggunakan `SoundPool` (tanpa file MP3 eksternal).
- **Timer Istirahat Otomatis**: menggunakan `CountDownTimer` lengkap dengan lingkaran progres, tombol **Jeda / Lanjut**, dan **Lewati Istirahat**.
- Penyimpanan state aman saat rotasi layar melalui `onSaveInstanceState`.
- Halaman **Ringkasan Latihan** menampilkan animasi angka XP naik (`MotionHelper.animateCountUp()`), total set, durasi menit, dan tombol bagikan pencapaian (`Intent.ACTION_SEND`).

### 4. Progres (`ProgressFragment`)
- **Grafik Batang 8 Minggu Terakhir** dengan animasi tumbuh dari bawah (`MotionHelper.growBarsFromBottom()`).
- Statistik *streak* hari beruntun, sesi bulan ini, dan level saat ini yang dihitung oleh `ProgressionHelper.evaluate()`.
- **4 Lencana Pencapaian (*Milestone*)** beserta daftar **Riwayat Sesi Selesai** yang diperbarui otomatis secara reaktif melalui Kotlin `Flow`.

### 5. Profil & Pengaturan (`ProfileFragment`)
- Avatar inisial, nama atlet, bar progres XP, serta tile **Tinggi**, **Berat**, **Target Mingguan**, dan kalkulasi **Body Mass Index (BMI)** otomatis oleh `ProfileValidator`.
- Dialog ubah biodata (`dialog_edit_profile.xml`) dengan validasi rentang angka realistis (berat 20–300 kg, tinggi 100–250 cm).
- Pengaturan cepat fokus otot (*Upper*, *Lower*, *Core*), durasi istirahat bawaan (30–120 detik), dan auto-start rest.
- Switch **Mode Gelap / Terang** (`values/` & `values-night/`), pilihan **Bahasa Indonesia / English** (`values/` & `values-en/`), switch pengingat latihan, dan tombol reset data lokal.

### 6. Catatan Pelatih (`TrainingTipsActivity`) & Peta Lokasi Gym (`GymSpotMapActivity`)
- **Catatan Pelatih (REST API)**: Terhubung ke [JSONPlaceholder](https://jsonplaceholder.typicode.com/) menggunakan Retrofit (`GET /users`, `GET /posts`, `GET /users/{id}/posts`, `POST /posts`, `DELETE /posts/{id}`), dilengkapi filter pelatih, form kirim tips baru, dialog baca detail, dan konfirmasi hapus.
- **Peta Lokasi Gym (GPS & Google Maps)**: Meminta izin lokasi runtime, mengambil koordinat GPS pengguna melalui `FusedLocationProviderClient`, dan menampilkan 1 pin posisi pengguna + 3 pin lokasi gym simulasi di sekitarnya (dengan *fallback* koordinat Jakarta `-6.200000, 106.816666` bila GPS tidak tersedia).

---

## Struktur Arsitektur (`com.example.fitpulsearena`)

| Lapisan | File Utama | Tanggung Jawab |
| :--- | :--- | :--- |
| **App & Navigasi** | `FitPulseApp.kt`, `MainActivity.kt` | Inisialisasi tema/bahasa saat start dan wadah 4 tab utama (`BottomNavigationView`). |
| **UI (Fragments)** | `HomeFragment.kt`, `TrainFragment.kt`, `ProgressFragment.kt`, `ProfileFragment.kt`, `WorkoutDetailFragment.kt` | Menampilkan XML Layout via ViewBinding dan mengamati data Room `Flow`. |
| **UI (Activities)** | `ActiveWorkoutActivity.kt`, `WorkoutSummaryActivity.kt`, `TrainingTipsActivity.kt`, `GymSpotMapActivity.kt` | Alur fokus layar penuh (latihan aktif, ringkasan, REST API, dan peta GPS). |
| **Adapters** | `ExerciseAdapter.kt`, `SessionHistoryAdapter.kt`, `PostAdapter.kt` | Menghubungkan data daftar gerakan, riwayat sesi, dan feed tips ke `RecyclerView`. |
| **Domain Helpers** | `WorkoutSessionCalculator.kt`, `ProgressionHelper.kt`, `ProfileValidator.kt`, `ExerciseLibraryHelper.kt`, `WorkoutDetailResolver.kt`, `TipsAndGymSpotHelper.kt`, `PresetWorkoutsData.kt`, `MotionHelper.kt`, `NadaGenerator.kt` | Logika murni (kalkulasi XP, streak, BMI, filter, animasi GPU yang menghormati *Reduced Motion*, dan sintesis audio WAV). |
| **Data & API** | `Entities.kt`, `FitPulseDao.kt`, `FitPulseDatabase.kt`, `ProfilePrefsManager.kt`, `SettingsManager.kt`, `RetrofitClient.kt`, `ApiService.kt` | Penyimpanan SQLite Room (`fitpulse_arena.db`), `SharedPreferences`, dan klien HTTP Retrofit. |

---

## Skema Database Lokal (`fitpulse_arena.db`)

- **Tabel `exercises` (`ExerciseEntity`)**: `id`, `name`, `category`, `targetMuscle`, `equipment`, `difficulty`, `defaultSets`, `defaultReps`, `instructions`.
- **Tabel `workout_sessions` (`WorkoutSessionEntity`)**: `id`, `workoutTitle`, `dateLabel`, `dateKey` (`yyyy-MM-dd`), `durationMinutes`, `completedSets`, `xpEarned`, `isCompleted`, `timestampMillis`.

---

## Teknologi & Versi Dependensi

- **Bahasa & Build**: Kotlin `2.0.21`, Android Gradle Plugin `8.7.3`, KSP `2.0.21-1.0.28`, JDK `17`
- **Konfigurasi SDK**: `minSdk = 24` (Android 7.0 Nougat), `compileSdk = 35`, `targetSdk = 35` (Android 15)
- **Antarmuka**: XML Views (18 file layout di `res/layout/`), Material Components `1.12.0`, ViewBinding
- **Penyimpanan & Asinkron**: Jetpack Room `2.6.1`, Kotlin Coroutines `1.9.0` + `Flow`, `SharedPreferences`
- **Jaringan & Lokasi**: Retrofit `2.11.0`, Gson `2.11.0`, OkHttp Logging Interceptor `4.12.0`, Google Play Services Maps `19.0.0`, Play Services Location `21.3.0`
- **Pengujian**: 10 file unit test JUnit di `app/src/test/java/com/example/fitpulsearena/`

---

## Cara Menjalankan Project

1. **Clone repository:**
   ```bash
   git clone https://github.com/hafidzfkri/FitPulseArena.git
   cd FitPulseArena
   ```
2. **Konfigurasi Google Maps API Key:**
   Buat atau buka file `local.properties` di root project (file ini diabaikan oleh `.gitignore` agar kunci API tidak ikut terunggah), lalu tambahkan:
   ```properties
   MAPS_API_KEY=ISI_API_KEY_GOOGLE_MAPS_ANDA
   ```
3. **Jalankan build & pengujian:**
   Buka project di **Android Studio** atau jalankan lewat terminal:
   ```bash
   ./gradlew testDebugUnitTest
   ./gradlew assembleDebug
   ```

---

## Catatan Implementasi

- Fitur **Catatan Pelatih** menggunakan REST API simulasi publik **JSONPlaceholder**, sehingga permintaan `POST` dan `DELETE` mengembalikan respons HTTP sukses untuk verifikasi alur client-server tanpa penyimpanan permanen di server eksternal.
- Fitur **Peta Lokasi Gym** menampilkan 3 titik tempat latihan simulasi berbasis offset koordinat di sekitar lokasi GPS pengguna.
- Saklar **Pengingat Latihan** di tab Profil saat ini menyimpan preferensi status secara lokal di `SharedPreferences` tanpa penjadwalan notifikasi latar belakang (`WorkManager`/`AlarmManager`).
