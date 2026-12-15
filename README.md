# Hemora

**Aplikasi Android Pengelolaan Layanan Donor Darah: Stok, Permintaan, Jadwal, dan Riwayat Donor**

| Informasi | Keterangan |
|---|---|
| Mata kuliah | Pengembangan Aplikasi Mobile (Project Akhir 2026) |
| Pembuat | Muhamad Irfan Al Arib (20240140171) |
| Platform | Android (Kotlin, Jetpack Compose), minSdk 26 (Android 8.0) |
| Repositori API | [0171_API_Hemora](https://github.com/irfanalarib/0171_API_Hemora) |
| Dokumen acuan | [SRS Hemora](docs/Hemora_SRS_0171.pdf) |
| Status | Implementasi berjalan: autentikasi, beranda per peran, profil, stok darah, dan data pendonor selesai |

---

## Daftar Isi

1. [Ringkasan](#1-ringkasan)
2. [Tujuan](#2-tujuan)
3. [Ruang Lingkup](#3-ruang-lingkup)
4. [Pengguna](#4-pengguna)
5. [Alur Singkat](#5-alur-singkat)
6. [Teknologi](#6-teknologi)
7. [Status Fitur terhadap Pedoman PAM 2026](#7-status-fitur-terhadap-pedoman-pam-2026)
8. [Status Fitur per Use Case](#8-status-fitur-per-use-case)
9. [Matriks CRUDS](#9-matriks-cruds)
10. [Entitas Basis Data](#10-entitas-basis-data)
11. [Struktur Proyek](#11-struktur-proyek)
12. [Cara Menjalankan](#12-cara-menjalankan)
13. [Progress Mingguan](#13-progress-mingguan)
14. [Rencana Pengerjaan](#14-rencana-pengerjaan)

---

## 1. Ringkasan

Hemora adalah aplikasi Android untuk mengelola layanan donor darah yang menghubungkan tiga peran: **Admin**, **Pendonor**, dan **Pemohon**. Pemohon (misalnya keluarga pasien) mengajukan permintaan darah beserta foto surat pengantar. Admin memverifikasi permintaan tersebut dan menyalurkan darah sesuai stok yang tersedia. Pendonor dapat membuat jadwal donor pribadi dan memantau riwayat serta status jeda donornya. Setiap donor yang berhasil dicatat Admin otomatis menambah stok darah.

## 2. Tujuan

1. Mencatat stok darah per golongan secara terpusat, dengan peringatan saat stok menipis.
2. Memudahkan Pemohon mengajukan dan memantau status permintaan darah.
3. Menyalurkan darah sesuai stok yang tersedia sehingga stok tidak pernah minus.
4. Membantu Pendonor mengatur jadwal donor dengan memperhatikan jeda antar-donor [60 hari] (acuan Permenkes Nomor 91 Tahun 2015).

## 3. Ruang Lingkup

**Termasuk**

- Register (Pendonor dan Pemohon), login, refresh token, dan logout
- Tiga peran: Admin, Pendonor, dan Pemohon, dengan hak akses berbeda
- Pengelolaan dan verifikasi data pendonor, serta pembaruan profil Pendonor dan Pemohon
- Pengelolaan stok darah per golongan dengan peringatan stok menipis
- Permintaan darah dengan surat pengantar dan penyaluran sesuai stok tersedia
- Jadwal donor kegiatan (Admin) dan jadwal donor pribadi (Pendonor)
- Riwayat donor yang otomatis memperbarui stok dan tanggal donor terakhir
- Penyimpanan dan pembacaan file lokal (surat pengantar dan dokumen pendonor)

**Tidak termasuk**

- Registrasi mandiri akun Admin (akun Admin dibuat langsung di database)
- Penyerahan darah secara fisik (dilakukan di luar aplikasi)
- Penggunaan Room Database

## 4. Pengguna

| Peran | Cara akun dibuat | Kegunaan |
|---|---|---|
| Admin | Dibuat langsung di database (tanpa daftar) | Kelola data pendonor, stok darah, jadwal donor, dan riwayat donor. Verifikasi pendonor dan permintaan darah |
| Pendonor | Daftar lewat aplikasi, golongan darah wajib, status awal `menunggu` | Perbarui profil, lihat permintaan aktif, buat jadwal donor pribadi, lihat riwayat dan status jeda |
| Pemohon | Daftar lewat aplikasi, golongan darah opsional, akun langsung aktif | Perbarui profil, lihat stok darah, kelola permintaan darah beserta surat pengantar |

Login memakai satu halaman untuk ketiga peran. Setelah masuk, aplikasi membaca peran dari respons login lalu menampilkan menu sesuai peran.

## 5. Alur Singkat

**Alur Pendonor**

1. Pendonor mendaftar. Status awal akun adalah **menunggu**.
2. Admin memverifikasi data pendonor sehingga statusnya menjadi **terverifikasi**.
3. Pendonor terverifikasi dapat membuat jadwal donor pribadi jika sudah melewati jeda [60 hari] sejak donor terakhir.
4. Setelah donor, Admin mencatat riwayat donor. Jika hasilnya **berhasil**, stok darah bertambah dan tanggal donor terakhir diperbarui.

**Alur Pemohon**

1. Pemohon membuat permintaan darah (golongan darah, jumlah kantong, lokasi, foto surat pengantar). Status awal adalah **menunggu**.
2. Admin menyetujui atau menolak permintaan. Saat disetujui, jumlah yang disalurkan adalah nilai terkecil antara jumlah yang diminta dan stok yang tersedia, lalu stok berkurang.
3. Setelah darah diserahkan di luar aplikasi, Admin menandai permintaan sebagai **terpenuhi**.
4. Pemohon melihat status permintaan beserta jumlah yang diminta dan yang disalurkan.

Alur status permintaan: `menunggu` → `disetujui` / `ditolak`, lalu `disetujui` → `terpenuhi`.

## 6. Teknologi

| Bagian | Teknologi |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Navigasi | Navigation Compose |
| State management | MVVM (ViewModel + Repository) |
| REST client dan JSON | Retrofit + kotlinx.serialization, OkHttp (interceptor token dan logging) |
| Backend | Node.js + Express ([0171_API_Hemora](https://github.com/irfanalarib/0171_API_Hemora)) |
| Database | MySQL |
| Autentikasi | JWT (access token [15 menit] dan refresh token [7 hari]), kata sandi di-hash dengan bcrypt |
| Penyimpanan sesi | SharedPreferences (access token, refresh token, peran, nama) |
| File storage | Penyimpanan lokal aplikasi (app-specific storage). Surat pengantar juga diunggah ke server agar dapat dibuka Admin |

## 7. Status Fitur terhadap Pedoman PAM 2026

Keterangan: ⏳ Belum dikerjakan · 🔄 Sedang dikerjakan · ✅ Selesai

| Ketentuan pedoman | Implementasi | Status |
|---|---|---|
| Login, register, JWT, refresh token | Layar Login dan Register, endpoint autentikasi, refresh token otomatis saat access token kedaluwarsa (OkHttp Authenticator) | ✅ |
| Otorisasi berbasis peran | Peran Admin, Pendonor, Pemohon. Menu berbeda per peran, backend menolak akses yang bukan haknya (403) | ✅ |
| Navigasi multi-halaman | Navigation Compose | ✅ |
| State management MVVM | ViewModel + Repository per fitur | ✅ |
| Minimal 4 entitas saling terhubung | 7 tabel: admin, pendonor, pemohon, stok_darah, permintaan_darah, jadwal_donor, riwayat_donor | 🔄 |
| Minimal 5 fitur CRUDS penuh | Selesai: Stok Darah, Data Pendonor. Berikutnya: Permintaan Darah, Jadwal Donor, Riwayat Donor | 🔄 |
| REST API dan parsing JSON | Request ke backend sendiri dan parsing JSON | ✅ |
| Database MySQL | MySQL, tanpa Room | ✅ |
| File storage lokal | Simpan dan buka surat pengantar serta dokumen pendonor | ⏳ |
| UI hanya Jetpack Compose | Seluruh layar dibuat dengan Compose | ✅ |
| README berisi status fitur dan progress mingguan | Dokumen ini | ✅ |

## 8. Status Fitur per Use Case

Keterangan: ⏳ Belum dikerjakan · 🔄 Sedang dikerjakan · ✅ Selesai

| Kode | Use Case | Aktor | Status |
|---|---|---|---|
| UC-01 | Register | Pendonor, Pemohon | ✅ |
| UC-02 | Login | Admin, Pendonor, Pemohon | ✅ |
| UC-03 | Logout | Admin, Pendonor, Pemohon | ✅ |
| UC-04 | Perbarui Profil | Pendonor, Pemohon | ✅ |
| UC-05 | Lihat dan Cari Permintaan Darah Aktif | Pendonor | ⏳ |
| UC-06 | Lihat dan Buat Jadwal Donor | Pendonor | ⏳ |
| UC-07 | Lihat Riwayat Donor dan Status Jeda | Pendonor | 🔄 |
| UC-08 | Lihat dan Cari Stok Darah | Pemohon | ✅ |
| UC-09 | Kelola Permintaan Darah | Pemohon | ⏳ |
| UC-10 | Unggah Surat Pengantar | Pemohon | ⏳ |
| UC-11 | Simpan dan Buka File Lokal | Pendonor, Pemohon, Admin | ⏳ |
| UC-12 | Kelola Data Pendonor | Admin | ✅ |
| UC-13 | Verifikasi Pendonor | Admin | ✅ |
| UC-14 | Kelola Stok Darah | Admin | ✅ |
| UC-15 | Verifikasi Permintaan Darah | Admin | ⏳ |
| UC-16 | Kelola Jadwal Donor | Admin | ⏳ |
| UC-17 | Kelola Riwayat Donor | Admin | ⏳ |

UC-07 sebagian selesai: status jeda donor sudah tampil di Beranda Pendonor, halaman riwayat belum dibuat.

## 9. Matriks CRUDS

Endpoint dengan prefix `/api`:

| Fitur | Create | Read | Update | Delete | Search | Status |
|---|---|---|---|---|---|---|
| Data Pendonor | `POST /pendonor` | `GET /pendonor`, `GET /pendonor/{id}` | `PUT /pendonor/{id}` | `DELETE /pendonor/{id}` | `?cari=&golongan=&status=` | ✅ |
| Stok Darah | `POST /stok` | `GET /stok`, `GET /stok/{id}` | `PUT /stok/{id}` | `DELETE /stok/{id}` | `?cari=` | ✅ |
| Permintaan Darah | `POST /permintaan` | `GET /permintaan` | `PUT /permintaan/{id}` | `DELETE /permintaan/{id}` | `?q=`, `?status=` | ⏳ |
| Jadwal Donor | `POST /jadwal` | `GET /jadwal` | `PUT /jadwal/{id}` | `DELETE /jadwal/{id}` | `?q=` | ⏳ |
| Riwayat Donor | `POST /riwayat` | `GET /riwayat` | `PUT /riwayat/{id}` | `DELETE /riwayat/{id}` | `?q=` | ⏳ |

Endpoint tambahan: verifikasi pendonor (`PUT /pendonor/{id}/verifikasi`, selesai), persetujuan, penolakan, dan penandaan terpenuhi untuk permintaan darah, serta unduh surat pengantar. Daftar lengkap ada di repositori API.

**Hak akses:**

- Admin mengelola Data Pendonor, Stok Darah, Jadwal Donor, dan Riwayat Donor.
- Pemohon hanya dapat melihat dan mencari stok darah.
- Pemohon hanya dapat mengubah atau menghapus permintaannya sendiri selama statusnya masih `menunggu`.
- Pendonor membuat jadwal pribadi dan hanya melihat riwayat miliknya.
- Data yang masih dirujuk tabel lain tidak dapat dihapus.

## 10. Entitas Basis Data

| Tabel | Isi utama | Relasi |
|---|---|---|
| `admin` | nama lengkap, email, kata sandi hash, no telepon | 1 admin memverifikasi banyak `permintaan_darah`, membuat banyak `jadwal_donor`, mencatat banyak `riwayat_donor` |
| `pendonor` | nama lengkap, email, kata sandi hash, golongan darah, status verifikasi, tanggal donor terakhir | 1 pendonor punya banyak `jadwal_donor` (pribadi) dan `riwayat_donor` |
| `pemohon` | nama lengkap, email, kata sandi hash, golongan darah (opsional), no telepon | 1 pemohon punya banyak `permintaan_darah` |
| `stok_darah` | golongan darah (unik), jumlah kantong, batas minimum | Tanpa foreign key, terhubung secara logika lewat golongan darah |
| `permintaan_darah` | golongan darah, jumlah kantong, jumlah disalurkan, lokasi, path surat, status | Milik 1 `pemohon`, diverifikasi 1 `admin` |
| `jadwal_donor` | lokasi, alamat, tanggal, waktu, kuota, status | Dibuat 1 `admin` (kegiatan) atau 1 `pendonor` (pribadi) |
| `riwayat_donor` | golongan darah, jumlah kantong, tanggal donor, status hasil | Milik 1 `pendonor`, dapat merujuk 1 `jadwal_donor` dan 1 `permintaan_darah` |

Refresh token bersifat stateless (JWT) sehingga tidak disimpan dalam tabel.

**Aturan Penyaluran Sesuai Stok:** jumlah disalurkan = nilai terkecil antara jumlah diminta dan stok tersedia. Proses ini dijalankan dalam satu transaksi. Jika stok golongan darah yang diminta 0, permintaan tidak dapat disetujui.

## 11. Struktur Proyek

Struktur folder (MVVM, mengikuti pola praktikum):

```
0171_Hemora/
├── app/src/main/java/com/example/hemora/
│   ├── apiservice/      # Interface Retrofit per fitur (auth, profil, stok, pendonor)
│   ├── modeldata/       # Data class request dan response
│   ├── repositori/      # ContainerApp, SessionManager, dan repository per fitur
│   ├── uicontroller/    # PetaNavigasi dan folder route/ (Destinasi tiap halaman)
│   ├── ui/theme/        # Warna, tipografi, tema
│   ├── util/            # Validasi input dan format waktu
│   ├── view/            # Halaman dan komponen Jetpack Compose
│   ├── viewmodel/       # ViewModel per fitur dan PenyediaViewModel
│   └── MainActivity.kt
├── docs/
│   ├── Hemora_SRS_0171.pdf
│   └── diagram/         # Use Case, Activity Diagram, ERD
└── README.md
```

## 12. Cara Menjalankan

1. Jalankan backend [0171_API_Hemora](https://github.com/irfanalarib/0171_API_Hemora) sesuai petunjuk di repositori tersebut (server berjalan di port 3000).
2. Buka folder proyek ini di Android Studio, lalu tunggu Gradle Sync selesai.
3. Jalankan aplikasi di emulator. Aplikasi mengakses API melalui `http://10.0.2.2:3000/api/` (alamat localhost laptop dari emulator), diatur di `repositori/ContainerApp.kt`.
4. Akun Admin untuk demo: `admin@hemora.com` / `admin12345`. Akun Pendonor dan Pemohon dibuat lewat halaman Register.

## 13. Progress Mingguan

Kewajiban pedoman: minimal satu progress per minggu, disertai commit.

### Minggu 1 (16 November 2026 – 22 November 2026)

- **Penentuan Tema dan Konsep Aplikasi** (`-`): Penentuan tema donor darah, peran pengguna, dan fitur utama.
- **Rancangan Awal Data dan Alur** (`-`): Perancangan entitas, relasi, peran, dan alur pengguna.

### Minggu 2 (23 November 2026 – 29 November 2026)

- **Penyusunan SRS** (`-`): Penyusunan SRS Bab 1 sampai Bab 6, Glossary, Analysis Models, dan Issues List.
- **Diagram Perancangan** (`-`): Use Case Diagram, Activity Diagram 3 swimlane, ERD, dan Kamus Data.
- **Inisialisasi Proyek Android** (`e1bdd6e`): Pembuatan repositori dan proyek Android Studio awal (Kotlin, Jetpack Compose, minSdk 26).
- **Dokumentasi Perancangan** (`ab03c25`): Penambahan README, SRS, dan diagram perancangan.

### Minggu 3 (30 November 2026 – 6 Desember 2026)

- **Pembaruan SRS** (`e4d3cc9`): Revisi SRS ke versi 0.3 (kamus data, use case, activity diagram, dan aturan bisnis).
- **Setup Dependensi dan Izin** (`8bc64ae`–`b225652`): Penambahan plugin serialization, dependensi Compose, Navigation, Retrofit, dan OkHttp, serta izin internet, network state, dan cleartext traffic di AndroidManifest.
- **Resource Dimensi** (`7704219`, `8daa708`): Penambahan `dimens.xml` berisi ukuran padding.

### Minggu 4 (7 Desember 2026 – 13 Desember 2026)

- **String Resource** (`02b570e`–`fb30642`): Seluruh teks aplikasi dipindahkan ke `strings.xml` per halaman (tanpa hardcode).
- **Lapisan Data Autentikasi** (`09ca2bb`–`69e4c41`): Model DataAuth, ServiceApiAuth, RepositoryAuth, SessionManager, ContainerApp, interceptor Bearer token, dan refresh token otomatis saat respons 401.
- **Tema dan Logo** (`ee12813`–`1fe165e`): Warna tema Hemora, skema warna tanpa warna dinamis, dan logo aplikasi.
- **Validasi dan Data Pilihan** (`c28fd27`–`9af3104`): Validators.kt serta pilihan golongan darah dan peran.
- **Navigasi, ViewModel, dan Komponen** (`9a5c8e2`–`cb2c201`): Destinasi Login, Register, dan Beranda, HemoraTopAppBar, LoginViewModel, RegisterViewModel, BerandaViewModel, dan PenyediaViewModel.
- **Halaman Login, Register, dan Beranda** (`0849072`–`db44a99`): Halaman Login dengan tampilkan sandi, Register dengan pilihan jenis akun dan golongan darah, Beranda sementara dengan Keluar, serta peta navigasi.
- **Validasi Input Pengguna** (`66c9872`–`898aa50`): Validasi nama, email, nomor telepon (hanya angka), dan kata sandi minimal 8 karakter di Login dan Register.

### Minggu 5 (14 Desember 2026 – 20 Desember 2026)

- **Beranda per Peran dan Profil** (`0e32b75`–`6e4693d`): Model, service, dan repository profil, kartu status verifikasi dan jeda donor 60 hari untuk Pendonor, kartu menu sesuai peran, serta halaman Perbarui Profil untuk Pendonor dan Pemohon.
- **Stok Darah (CRUDS)** (`f269b5e`–`bcb7d1c`): Daftar dan pencarian stok untuk Pemohon, kelola stok (tambah, detail, ubah, hapus dengan konfirmasi) untuk Admin, label Stok Menipis, dan peringatan stok menipis di Dashboard Admin.
- **Data Pendonor (CRUDS) dan Verifikasi** (`83eb450`–`9a347be`): Daftar pendonor dengan pencarian nama/email serta filter golongan darah dan status verifikasi, tambah pendonor dengan kata sandi awal, detail, ubah, hapus, dan verifikasi/tolak pendonor.

## 14. Rencana Pengerjaan

Target: minimal 30 commit, dikerjakan bertahap. Pekerjaan backend ada di repositori [0171_API_Hemora](https://github.com/irfanalarib/0171_API_Hemora).

Keterangan: ⏳ Belum dikerjakan · 🔄 Sedang dikerjakan · ✅ Selesai

| No | Kelompok pekerjaan | Perkiraan commit | Target minggu | Status |
|---|---|---|---|---|
| 1 | Setup proyek Android (minSdk 26, dependensi, izin internet) | 2 | 3 | ✅ |
| 2 | Tema Material 3 dan komponen reusable | 2 | 3 | ✅ |
| 3 | Model data, Retrofit, dan ApiService | 2 | 3 | ✅ |
| 4 | Penyimpanan token dan interceptor refresh token | 2 | 3 | ✅ |
| 5 | Navigation Compose dan rute per peran | 2 | 3 | ✅ |
| 6 | Login dan Register (ViewModel, layar, validasi) | 3 | 4 | ✅ |
| 7 | Perbarui profil dan logout | 2 | 4 | ✅ |
| 8 | Dashboard per peran dan peringatan stok menipis | 2 | 4 | ✅ |
| 9 | CRUDS Data Pendonor dan verifikasi pendonor | 3 | 4 | ✅ |
| 10 | CRUDS Stok Darah | 2 | 4 | ✅ |
| 11 | CRUDS Permintaan Darah dan unggah surat pengantar | 3 | 5 | ⏳ |
| 12 | Verifikasi permintaan darah (Admin) | 2 | 5 | ⏳ |
| 13 | Jadwal Donor (Admin) dan jadwal pribadi (Pendonor) | 3 | 5 | ⏳ |
| 14 | Riwayat Donor dan status jeda | 3 | 6 | 🔄 |
| 15 | Lihat dan cari permintaan aktif dan stok darah | 2 | 6 | 🔄 |
| 16 | File storage lokal (simpan dan buka file) | 2 | 6 | ⏳ |
| 17 | Validasi input, penanganan error, dan penyempurnaan UI | 2 | 6 | 🔄 |
| 18 | Pengujian dan perbaikan bug | 2 | 6 | ⏳ |
| 19 | README final: status fitur dan cara menjalankan | 1 | 7 | ⏳ |

**Jadwal minggu:**

| Minggu | Tanggal |
|---|---|
| 3 | 30 November – 6 Desember 2026 |
| 4 | 7 – 13 Desember 2026 |
| 5 | 14 – 20 Desember 2026 |
| 6 | 21 – 27 Desember 2026 |
| 7 | 28 – 29 Desember 2026 (batas pengumpulan) |