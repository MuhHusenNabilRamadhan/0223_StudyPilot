```Progress Week 9 : Penyusunan Dokumen SRS```

<img width="788" height="573" alt="Cuplikan layar 2026-11-20 202800" src="https://github.com/user-attachments/assets/cd7b52a0-04b4-4c66-a0cb-feaae23f426b" />

```Progress Week 10 : Perancangan Skema Database, ERD dan RAT```

<img width="1525" height="773" alt="image" src="https://github.com/user-attachments/assets/8002f4a0-7e54-42d2-a248-8b1025d67f1e" />

```Progress Week 11 ```

<img width="491" height="745" alt="image" src="https://github.com/user-attachments/assets/218b0aee-3be1-4556-8eab-eb31c3a8b492" />
<img width="292" height="607" alt="image" src="https://github.com/user-attachments/assets/b3ac268d-73c0-417c-a247-55f9bea9a936" />


- **Finalisasi SRS**
- **Struktur Folder Android** (`<hash>`): Pembagian package MVVM (`apiservice`, `modeldata`, `repositori`, `uicontroller/route`, `view`, `viewmodel`, `util`) 
- **Konfigurasi Gradle & Dependency** (`<hash>`): Version catalog (`libs.versions.toml`) dan `build.gradle.kts` untuk Retrofit, OkHttp, kotlinx-serialization, Navigation Compose, DataStore, Coil, serta `BASE_URL` lewat BuildConfig.
- **Konfigurasi Jaringan Android** (`<hash>`): Izin INTERNET dan network security config untuk akses HTTP ke server lokal saat development.
- **Scaffold Backend Laravel** (`<hash>`): Instalasi Laravel + Sanctum(Auth), route `/api/v1` sesuai SRS, `config/studypilot.php` (upload, AI, OCR, RAG, adaptive), `.env` MySQL XAMPP, dan respons error API dalam format JSON.

```Progress Week 12```

- Resource Android: Membuat dan menyesuaikan colors.xml, dimens.xml, dan strings.xml untuk kebutuhan tampilan aplikasi StudyPilot.
- Color Palette: Menambahkan palet warna utama StudyPilot sebagai dasar konsistensi desain antarmuka.
- Dimens: Mengatur ukuran teks, spacing, padding, corner radius, tombol, ikon, dan komponen UI.
- Strings: Menambahkan kumpulan teks aplikasi untuk kebutuhan autentikasi, dashboard, manajemen materi, AI, Practice, Quiz, Evaluasi, Rekomendasi, Riwayat, dan Progress.
- Konfigurasi Gradle & Dependency: Memperbarui build.gradle.kts untuk konfigurasi modul aplikasi serta libs.versions.toml untuk pengelolaan versi plugin dan dependency.

```Progress Week 13```

- **Model Data:** Membuat dan mengelompokkan model data aplikasi StudyPilot pada package `modeldata` untuk kebutuhan pertukaran data antara aplikasi dan backend.
- **Data Request & Response:** Menambahkan struktur data seperti `ApiResponse`, `DataUser`, `DataMataKuliah`, `DataMateri`, `DataTopik`, `DataChat`, `DataQuiz`, `DataEvaluasi`, `DataPractice`, `DataRekomendasi`, dan model data lainnya.
- **Remote:** Membuat konfigurasi komunikasi API dengan backend melalui `ApiConfig`, `AuthInterceptor`, serta package `service` untuk pengelolaan layanan jaringan.
- **Local:** Membuat `SessionManager.kt` untuk mengelola penyimpanan sesi pengguna pada aplikasi StudyPilot.

```Progress Weekt 14```

- **Dependency Injection (DI):** Membuat dan mengatur dependency injection pada package `di` melalui `AplikasiStudyPilot.kt` dan `ContainerApp.kt` untuk mengelola serta menyediakan dependency yang dibutuhkan aplikasi StudyPilot.
- **Local:** Menambahkan `SessionManager.kt` untuk mengelola penyimpanan dan sesi pengguna pada aplikasi.
- **Remote:** Membuat konfigurasi komunikasi API melalui `ApiConfig.kt` serta `AuthInterceptor.kt` untuk mengatur koneksi Retrofit dan autentikasi pada setiap request ke backend.
- **Util:** Menambahkan berbagai helper aplikasi, meliputi `ErrorHandler.kt` untuk penanganan error, `FileUploadHelper.kt` untuk upload file, `FormatTeks.kt` untuk pemformatan teks, `JsonConfig.kt` untuk konfigurasi JSON, dan `ValidasiInput.kt` untuk validasi input.
- **Theme:** Menambahkan konfigurasi tampilan aplikasi melalui package `theme`, meliputi pengaturan warna, tema, dan tipografi.

```Progress Week 15```

- **Penyempurnaan Backend:** Melakukan pemeriksaan dan perbaikan backend StudyPilot menggunakan Laravel untuk memastikan fitur dan layanan API berjalan sesuai kebutuhan aplikasi.
- **Konfigurasi API:** Menyesuaikan konfigurasi backend, termasuk pengaturan koneksi database, autentikasi, dan integrasi layanan AI menggunakan Gemini API.
- **Pengujian Endpoint:** Memvalidasi endpoint utama, meliputi autentikasi, mata kuliah, topik, materi, AI Chat, Practice, Quiz, Evaluasi, dan Dashboard.
- **Perbaikan Fitur AI:** Menyempurnakan layanan Rule-Based AI dan Contextual AI agar dapat memproses permintaan serta menyimpan riwayat percakapan dengan baik.
- **Pengujian dan Validasi:** Melakukan pengujian fungsional serta pemeriksaan kode untuk mengidentifikasi dan memperbaiki kesalahan pada backend.

[**Repository Backend:**  
https://github.com/MuhHusenNabilRamadhan/0223_API_StudyPilot](https://github.com/MuhHusenNabilRamadhan/0223_API_StudyPilot.git)

### Progress Week 16

- **Status Pemrosesan Materi:** Menambahkan custom `KSerializer` pada `StatusPemrosesan.kt` agar nilai `"siap"` dari backend Laravel otomatis dipetakan ke `StatusPemrosesan.SELESAI`, sehingga indikator loading berhenti dan tombol **Tanya AI** serta **Latihan / Quiz** langsung aktif.
- **Practice & Quiz (Integrasi AI):** Menyelaraskan `@SerialName` pada DTO `DataPractice.kt` dan `DataQuiz.kt` (baik *request* maupun *response*, termasuk konversi otomatis `opsi_jawaban` menjadi opsi pilihan ganda A–D) agar sesuai dengan `AktivitasResource.php` dan `SoalResource.php`. Pembuatan soal sudah terhubung ke backend (`QuestionGeneratorService` & `AiProviderService` / Gemini API).
- **Stabilitas Backend & AI Provider:** Memperbaiki `AiProviderService.php` dengan menurunkan `connectTimeout` (10s) dan `timeout` (25s) untuk mencegah error `Maximum execution time of 120 seconds exceeded`, serta membersihkan typo sintaks agar koneksi ke Gemini API tertangani dengan rapi.
- **Rule-Based AI (`RuleEngineService`):** Memperluas deteksi intent (termasuk variasi imbuhan seperti *"materinya"*, *"terbaru"*, *"matkul"*, *"aktivitas"*) dan mengubah respons `jawabMateri()` serta `jawabRiwayat()` agar langsung membaca daftar judul materi, topik, mata kuliah, status pemrosesan, dan 5 aktivitas terbaru dari database.
- **Dashboard & Riwayat:** Menyesuaikan integrasi data Dashboard (ringkasan progres belajar, materi terakhir, penguasaan topik, dan rekomendasi) serta pemetaan riwayat aktivitas (Practice, Quiz, Evaluasi) dan percakapan AI dari backend Laravel.
- **DTO / Model Data, ViewModel & Repository:** Menyelaraskan struktur DTO Android dengan format respons API Laravel (`success`, `message`, dan `data`), mempertahankan struktur rekomendasi pada `KartuBelajar`, serta memastikan pengelolaan state loading/sukses/gagal berjalan baik di `RepositoryDashboard` dan ViewModel terkait.
- **UI, Navigasi & Audit API:** Mempertahankan alur navigasi dari `DetailMateriScreen` ke `PracticeScreen`/`QuizScreen` dan tampilan filter riwayat. Audit kontrak komunikasi Android–Laravel selesai dengan konfigurasi `ApiConfig.kt` dan `ApiResponse.kt` tetap dipertahankan.
