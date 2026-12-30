# Hemora

**Aplikasi Android Pengelolaan Layanan Donor Darah: Stok, Permintaan, Jadwal, dan Riwayat Donor**

| Informasi | Keterangan |
|---|---|
| Mata kuliah | Pengembangan Aplikasi Mobile (Project Akhir 2026) |
| Pembuat | Muhamad Irfan Al Arib (20240140171) |
| Platform | Android (Kotlin, Jetpack Compose), minSdk 26 (Android 8.0) |
| Repositori API | [0171_API_Hemora](https://github.com/irfanalarib/0171_API_Hemora) |
| Dokumen acuan | [SRS Hemora](docs/Hemora_SRS_0171.pdf) |
| Status | Seluruh use case UC-01 sampai UC-17 sudah diimplementasikan, desain baru sudah diterapkan di seluruh halaman, dan uji alur akhir tiga peran sudah selesai |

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

Hemora adalah aplikasi Android untuk mengelola layanan donor darah yang menghubungkan tiga peran: **Admin**, **Pendonor**, dan **Pemohon**. Pemohon (misalnya keluarga pasien) mengajukan permintaan darah beserta foto surat pengantar. Admin memverifikasi permintaan tersebut dan menyalurkan darah sesuai stok yang tersedia. Pendonor dapat membuat jadwal donor pribadi, memantau riwayat serta status jeda donornya, dan menyimpan dokumen donor di perangkat. Setiap donor yang berhasil dicatat Admin otomatis menambah stok darah.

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
- Pendaftaran peserta pada jadwal kegiatan (kuota bersifat informasi, status jadwal diatur manual oleh Admin)
- Penyerahan darah secara fisik (dilakukan di luar aplikasi)
- Penggunaan Room Database

## 4. Pengguna

| Peran | Cara akun dibuat | Kegunaan |
|---|---|---|
| Admin | Dibuat langsung di database (tanpa daftar) | Kelola data pendonor, stok darah, jadwal donor, dan riwayat donor. Verifikasi pendonor dan permintaan darah |
| Pendonor | Daftar lewat aplikasi, golongan darah wajib, status awal `menunggu` | Perbarui profil, lihat permintaan aktif, buat jadwal donor pribadi, lihat riwayat dan status jeda, simpan dokumen di perangkat |
| Pemohon | Daftar lewat aplikasi, golongan darah opsional, akun langsung aktif | Perbarui profil, lihat stok darah, kelola permintaan darah beserta surat pengantar |

Login memakai satu halaman untuk ketiga peran. Setelah masuk, aplikasi membaca peran dari respons login lalu menampilkan menu sesuai peran.

## 5. Alur Singkat

**Alur Pendonor**

1. Pendonor mendaftar. Status awal akun adalah **menunggu**.
2. Admin memverifikasi data pendonor sehingga statusnya menjadi **terverifikasi**.
3. Pendonor terverifikasi dapat membuat jadwal donor pribadi jika sudah melewati jeda [60 hari] sejak donor terakhir.
4. Setelah donor, Admin mencatat riwayat donor (dapat dikaitkan dengan jadwal kegiatan atau permintaan darah). Jika hasilnya **berhasil**, stok darah bertambah dan tanggal donor terakhir diperbarui.

**Alur Pemohon**

1. Pemohon membuat permintaan darah (golongan darah, jumlah kantong, lokasi, foto surat pengantar). Status awal adalah **menunggu**.
2. Admin menyetujui atau menolak permintaan. Saat disetujui, jumlah yang disalurkan adalah nilai terkecil antara jumlah yang diminta dan stok yang tersedia, lalu stok berkurang.
3. Setelah darah diserahkan di luar aplikasi, Admin menandai permintaan sebagai **terpenuhi**.
4. Pemohon melihat status permintaan beserta jumlah yang diminta dan yang disalurkan.

Alur status permintaan: `menunggu` → `disetujui` / `ditolak`, lalu `disetujui` → `terpenuhi`.

## 6. Teknologi

| Bagian | Teknologi |
|---|---|
| UI | Jetpack Compose, Material 3 (termasuk DatePicker, TimePicker, dropdown, dan ModalBottomSheet) |
| Navigasi | Navigation Compose |
| State management | MVVM (ViewModel + Repository) |
| REST client dan JSON | Retrofit + kotlinx.serialization, OkHttp (interceptor token, refresh token otomatis, logging BASIC) |
| Backend | Node.js + Express ([0171_API_Hemora](https://github.com/irfanalarib/0171_API_Hemora)) |
| Database | MySQL |
| Autentikasi | JWT (access token [15 menit] dan refresh token [7 hari]), kata sandi di-hash dengan bcrypt |
| Penyimpanan sesi | SharedPreferences (access token, refresh token, peran, nama) |
| File storage | Penyimpanan lokal aplikasi (app-specific storage). Surat pengantar disalin lalu diunggah ke server agar dapat dibuka Admin. Dokumen Pendonor (JPG/PNG/PDF) hanya disimpan di perangkat, dipisah per akun, dan dibuka di dalam aplikasi |

## 7. Status Fitur terhadap Pedoman PAM 2026

Keterangan: ⏳ Belum selesai · ✅ Selesai

| Ketentuan pedoman | Implementasi | Status |
|---|---|---|
| Login, register, JWT, refresh token | Layar Login dan Register, endpoint autentikasi, refresh token otomatis saat access token kedaluwarsa (OkHttp Authenticator) | ✅ |
| Otorisasi berbasis peran | Peran Admin, Pendonor, Pemohon. Menu berbeda per peran, backend menolak akses yang bukan haknya (403) | ✅ |
| Navigasi multi-halaman | Navigation Compose | ✅ |
| State management MVVM | ViewModel + Repository per fitur | ✅ |
| Minimal 4 entitas saling terhubung | 7 tabel: admin, pendonor, pemohon, stok_darah, permintaan_darah, jadwal_donor, riwayat_donor | ✅ |
| Minimal 5 fitur CRUDS penuh | Stok Darah, Data Pendonor, Permintaan Darah, Jadwal Donor, Riwayat Donor | ✅ |
| REST API dan parsing JSON | Request ke backend sendiri, parsing JSON, dan pesan error dari server | ✅ |
| Database MySQL | MySQL, tanpa Room | ✅ |
| File storage lokal | Surat pengantar (salin, unggah, unduh ulang jika hilang) dan dokumen Pendonor (simpan, buka, hapus, terpisah per akun) | ✅ |
| UI hanya Jetpack Compose | Seluruh layar dibuat dengan Compose | ✅ |
| README berisi status fitur dan progress mingguan | Dokumen ini | ✅ |

## 8. Status Fitur per Use Case

Keterangan: ⏳ Belum selesai · ✅ Selesai

| Kode | Use Case | Aktor | Status |
|---|---|---|---|
| UC-01 | Register | Pendonor, Pemohon | ✅ |
| UC-02 | Login | Admin, Pendonor, Pemohon | ✅ |
| UC-03 | Logout | Admin, Pendonor, Pemohon | ✅ |
| UC-04 | Perbarui Profil | Pendonor, Pemohon | ✅ |
| UC-05 | Lihat dan Cari Permintaan Darah Aktif | Pendonor | ✅ |
| UC-06 | Lihat dan Buat Jadwal Donor | Pendonor | ✅ |
| UC-07 | Lihat Riwayat Donor dan Status Jeda | Pendonor | ✅ |
| UC-08 | Lihat dan Cari Stok Darah | Pemohon | ✅ |
| UC-09 | Kelola Permintaan Darah | Pemohon | ✅ |
| UC-10 | Unggah Surat Pengantar | Pemohon | ✅ |
| UC-11 | Simpan dan Buka File Lokal | Pendonor, Pemohon, Admin | ✅ |
| UC-12 | Kelola Data Pendonor | Admin | ✅ |
| UC-13 | Verifikasi Pendonor | Admin | ✅ |
| UC-14 | Kelola Stok Darah | Admin | ✅ |
| UC-15 | Verifikasi Permintaan Darah | Admin | ✅ |
| UC-16 | Kelola Jadwal Donor | Admin | ✅ |
| UC-17 | Kelola Riwayat Donor | Admin | ✅ |

Status jeda donor ditampilkan di Beranda Pendonor, sedangkan daftar riwayat ada di menu Riwayat Donor.

## 9. Matriks CRUDS

Endpoint dengan prefix `/api`:

| Fitur | Create | Read | Update | Delete | Search | Status |
|---|---|---|---|---|---|---|
| Data Pendonor | `POST /pendonor` | `GET /pendonor`, `GET /pendonor/{id}` | `PUT /pendonor/{id}` | `DELETE /pendonor/{id}` | `?cari=&golongan=&status=` | ✅ |
| Stok Darah | `POST /stok` | `GET /stok`, `GET /stok/{id}` | `PUT /stok/{id}` | `DELETE /stok/{id}` | `?cari=` | ✅ |
| Permintaan Darah | `POST /permintaan` (multipart) | `GET /permintaan`, `GET /permintaan/{id}` | `PUT /permintaan/{id}` (multipart) | `DELETE /permintaan/{id}` | `?cari=&status=` | ✅ |
| Jadwal Donor | `POST /jadwal` | `GET /jadwal`, `GET /jadwal/{id}` | `PUT /jadwal/{id}` | `DELETE /jadwal/{id}` | `?cari=&status=` | ✅ |
| Riwayat Donor | `POST /riwayat` | `GET /riwayat`, `GET /riwayat/{id}` | `PUT /riwayat/{id}` | `DELETE /riwayat/{id}` | `?cari=&status=` | ✅ |

Pencarian di aplikasi menyaring daftar yang sudah dimuat dari API (pola UCP2). Parameter `?cari=` juga tersedia di API.

Endpoint tambahan: verifikasi pendonor (`PUT /pendonor/{id}/verifikasi`), permintaan aktif untuk Pendonor (`GET /permintaan/aktif`), persetujuan, penolakan, dan penandaan terpenuhi (`PUT /permintaan/{id}/setujui`, `/tolak`, `/terpenuhi`), serta unduh surat pengantar (`GET /permintaan/{id}/surat`). Daftar lengkap ada di repositori API.

**Hak akses:**

- Admin mengelola Data Pendonor, Stok Darah, Jadwal Donor, dan Riwayat Donor, serta memverifikasi permintaan darah.
- Pemohon hanya dapat melihat dan mencari stok darah.
- Pemohon hanya dapat mengubah atau menghapus permintaannya sendiri selama statusnya masih `menunggu`. Admin hanya dapat menghapus permintaan berstatus `ditolak`.
- Pendonor melihat jadwal kegiatan, serta membuat, mengubah, dan menghapus jadwal pribadi miliknya. Pendonor hanya melihat riwayat miliknya.
- Data yang masih dirujuk tabel lain tidak dapat dihapus (pesan dari server ditampilkan di aplikasi).

## 10. Entitas Basis Data

| Tabel | Isi utama | Relasi |
|---|---|---|
| `admin` | nama lengkap, email, kata sandi hash, no telepon | 1 admin memverifikasi banyak `permintaan_darah`, membuat banyak `jadwal_donor`, mencatat banyak `riwayat_donor` |
| `pendonor` | nama lengkap, email, kata sandi hash, golongan darah, status verifikasi, tanggal donor terakhir | 1 pendonor punya banyak `jadwal_donor` (pribadi) dan `riwayat_donor` |
| `pemohon` | nama lengkap, email, kata sandi hash, golongan darah (opsional), no telepon | 1 pemohon punya banyak `permintaan_darah` |
| `stok_darah` | golongan darah (unik), jumlah kantong, batas minimum | Tanpa foreign key, terhubung secara logika lewat golongan darah |
| `permintaan_darah` | golongan darah, jumlah kantong, jumlah disalurkan, lokasi, path surat, status | Milik 1 `pemohon`, diverifikasi 1 `admin` |
| `jadwal_donor` | lokasi, alamat, tanggal, waktu, kuota, status | Dibuat 1 `admin` (kegiatan) atau 1 `pendonor` (pribadi) |
| `riwayat_donor` | golongan darah, jumlah kantong, tanggal donor, status hasil | Milik 1 `pendonor`, dapat merujuk 1 `jadwal_donor` (jadwal terkait) dan 1 `permintaan_darah` (permintaan terkait) |

Refresh token bersifat stateless (JWT) sehingga tidak disimpan dalam tabel. Dokumen Pendonor tidak memiliki tabel karena hanya disimpan di perangkat.

**Aturan Penyaluran Sesuai Stok:** jumlah disalurkan = nilai terkecil antara jumlah diminta dan stok tersedia. Proses ini dijalankan dalam satu transaksi. Jika stok golongan darah yang diminta 0, permintaan tidak dapat disetujui.

## 11. Struktur Proyek

Pola MVVM mengikuti praktikum. Folder `view`, `viewmodel`, dan `uicontroller/route` dikelompokkan **per fitur sesuai use case SRS**, bukan per peran, karena beberapa halaman dipakai lebih dari satu peran. Perbedaan per peran diatur lewat parameter (misalnya `untukAdmin` dan `bisaKelola`) yang diisi di `uicontroller/PetaNavigasi.kt`. Rute khusus Admin memakai awalan `Kelola`.

```
0171_Hemora/
├── app/src/main/java/com/example/hemora/
│   ├── apiservice/      # Interface Retrofit per fitur (auth, profil, stok, pendonor, permintaan, riwayat, jadwal)
│   ├── modeldata/       # Data class request dan response
│   ├── repositori/      # ContainerApp, SessionManager, PenyimpananLokal, PenyimpananDokumen, repository per fitur
│   ├── uicontroller/
│   │   ├── PetaNavigasi.kt
│   │   └── route/       # DestinasiNavigasi dan folder Destinasi per fitur
│   ├── ui/theme/        # Warna, tipografi, tema
│   ├── util/            # Validasi input, format waktu dan tanggal, pembaca pesan error API
│   ├── view/
│   │   ├── komponen/    # Komponen bersama (TopAppBar merah dengan slot pencarian, header auth, tombol pil, kotak cari, pengatur jumlah, chip golongan, pil status, kotak ringkasan, dropdown, DatePicker, TimePicker, loading/error)
│   │   └── <fitur>/     # Halaman, kartu, dan form per fitur
│   ├── viewmodel/
│   │   ├── PenyediaViewModel.kt
│   │   └── <fitur>/     # ViewModel per fitur
│   └── MainActivity.kt
├── docs/
│   ├── Hemora_SRS_0171.pdf
│   └── diagram/         # Use Case, Activity Diagram, ERD
└── README.md
```

Folder `<fitur>` sama di ketiga lapisan:

| Folder fitur | Use case | Pendonor | Pemohon | Admin |
|---|---|---|---|---|
| `auth` | UC-01 Register, UC-02 Login, UC-03 Logout (diawali Layar Awal) | ✓ | ✓ | Login dan Logout |
| `beranda` | Beranda sesuai peran | ✓ | ✓ | ✓ (Dashboard Admin) |
| `profil` | UC-04 Perbarui Profil | ✓ | ✓ | — |
| `stok` | UC-08 Lihat dan Cari Stok Darah, UC-14 Kelola Stok Darah | — | Lihat dan cari | Kelola |
| `pendonor` | UC-12 Kelola Data Pendonor, UC-13 Verifikasi Pendonor | — | — | ✓ |
| `permintaan` | UC-05 Permintaan Aktif, UC-09 Kelola Permintaan, UC-10 Unggah Surat, UC-15 Verifikasi Permintaan | Permintaan aktif | Permintaan saya dan surat | Verifikasi |
| `jadwal` | UC-06 Lihat dan Buat Jadwal, UC-16 Kelola Jadwal | Lihat dan jadwal pribadi | — | Kelola |
| `riwayat` | UC-07 Riwayat dan Status Jeda, UC-17 Kelola Riwayat | Riwayat saya | — | Kelola |
| `dokumen` | UC-11 Simpan dan Buka File Lokal | Dokumen pribadi | Buka surat | Buka surat |

## 12. Cara Menjalankan

1. Jalankan backend [0171_API_Hemora](https://github.com/irfanalarib/0171_API_Hemora) sesuai petunjuk di repositori tersebut (server berjalan di port 3000).
2. Buka folder proyek ini di Android Studio, lalu tunggu Gradle Sync selesai.
3. Jalankan aplikasi di emulator. Aplikasi mengakses API melalui `http://10.0.2.2:3000/api/` (alamat localhost laptop dari emulator), diatur di `repositori/ContainerApp.kt`.
4. Akun Admin untuk demo: `admin@hemora.com` / `admin12345`. Akun Pendonor dan Pemohon dibuat lewat halaman Register (Pendonor juga dapat ditambahkan Admin lewat menu Data Pendonor).
5. Untuk menguji unggah surat dan dokumen, masukkan file JPG/PNG/PDF ke folder Download emulator, misalnya dengan `adb push file.png /sdcard/Download/`.
6. Untuk mengulang pengujian dari data kosong: jalankan ulang `database/hemora.sql` lalu `database/seed_admin.sql` di repositori API, kosongkan folder `uploads/surat`, lalu hapus data aplikasi dengan `adb shell pm clear com.example.hemora`.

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
- **Dokumentasi Progress** (`8e043dc`): Pelengkapan progress Minggu 3 sampai 5 dan status fitur di README.
- **Lapisan Data Permintaan Darah** (`ef4ace6`–`33f8e8c`): Model permintaan, ServiceApiPermintaan dengan multipart dan unduh surat, RepositoryPermintaan, PenyimpananLokal untuk salin dan simpan surat, serta ViewModel daftar, tambah, detail, dan ubah permintaan.

### Minggu 6 (21 Desember 2026 – 27 Desember 2026)

- **Permintaan Darah Pemohon** (`c201074`–`030dae5`): Daftar dan pencarian permintaan, buat permintaan dengan foto surat pengantar (JPG/PNG maksimal 2 MB), detail, buka surat di dalam aplikasi, ubah dan ganti surat, serta hapus saat status menunggu.
- **Verifikasi Permintaan dan Permintaan Aktif** (`622a8ef`–`18d89c8`): Admin menyetujui permintaan sesuai stok tersedia (jumlah diminta dan disalurkan tampil di dialog), menolak, menandai terpenuhi, dan menghapus permintaan ditolak. Pendonor melihat dan mencari permintaan aktif tanpa data pribadi Pemohon.
- **Lapisan Data Riwayat Donor** (`040016c`–`d4e611e`): Model, ServiceApiRiwayat, RepositoryRiwayat, dan helper pembaca pesan error dari API.
- **Riwayat Donor (CRUDS)** (`5349389`–`2823b71`): Admin mencatat riwayat dengan pilihan pendonor terverifikasi, status hasil berhasil/gagal/tidak layak, validasi tanggal, detail, ubah, dan hapus. Penolakan karena jeda, stok belum tersedia, atau stok minus ditampilkan sesuai pesan server. Pendonor melihat riwayat miliknya.
- **Jadwal Donor (CRUDS)** (`61b2aa8`–`677cb3f`): Admin mengelola jadwal kegiatan (kuota dan status), Pendonor melihat jadwal kegiatan serta membuat, mengubah, dan menghapus jadwal pribadi dengan pemeriksaan verifikasi dan jeda 60 hari.
- **Dokumen Saya** (`6ac29e9`–`1392e5c`): Pendonor menyimpan dokumen JPG/PNG/PDF di penyimpanan aplikasi, membuka gambar dan PDF di dalam aplikasi, serta menghapus dokumen.
- **Keamanan Logging** (`0e3b30e`): Logging OkHttp diubah ke BASIC agar kata sandi dan token tidak tercetak di Logcat.
- **Penyempurnaan Form Jadwal** (`ca012d8`–`ea4a5b1`): Komponen dropdown, DatePicker, dan TimePicker 24 jam. Tanggal jadwal dipilih lewat kalender (tanggal yang sudah lewat tidak dapat dipilih), waktu lewat TimePicker berformat HH:MM, dan status jadwal lewat dropdown. Validasi di ViewModel dan API tetap berlaku.
- **Dokumen per Akun** (`57090db`, `16da2f0`): Folder dokumen dipisah per akun Pendonor berdasarkan id pengguna dari token, sehingga akun lain di perangkat yang sama tidak melihat dokumen tersebut.
- **Penyempurnaan Form Riwayat** (`bbad940`–`35c71e3`): Pendonor, status hasil, jadwal terkait (jadwal kegiatan dan jadwal pribadi pendonor yang dipilih, tanpa yang dibatalkan), dan permintaan terkait (disetujui atau terpenuhi) dipilih lewat dropdown. Tanggal donor dipilih lewat kalender (tanggal sesudah hari ini tidak dapat dipilih).

### Minggu 7 (28 Desember 2026 – 29 Desember 2026)

- **Resource Desain** (`f71f71a`–`9ad2a20`): Logo putih untuk header, string dan ukuran baru untuk layar awal, login, register, dan beranda, warna utama merah dengan latar putih, serta warna label status.
- **Layar Awal, Login, dan Register** (`4092092`–`3f5ddfc`): Komponen header lengkung, tombol, kartu peran, dan chip pilihan. Layar Awal (merah penuh dengan logo putih, tombol Masuk dan Daftar) menjadi halaman pertama sebelum login. Login memakai header merah melengkung, sedangkan Register memakai kartu jenis akun dan chip golongan darah.
- **Beranda dan Komponen Bersama** (`bf05f96`–`68384fc`): Pil status, kartu menu tegak 3 kolom dengan ikon lingkaran, ringkasan stok di Beranda Pemohon, header melengkung dan slogan, TopAppBar merah untuk semua halaman, warna pil per status, baris detail berikon, dan tetes golongan darah.
- **Tampilan Stok Darah** (`8238219`–`58fec1f`): Kartu daftar stok dengan tetes golongan dan pil Stok Menipis, rincian stok berikon, serta kotak pencarian membulat.
- **Tampilan Permintaan Darah** (`c177065`–`6afe29b`): String keterangan status, jumlah disalurkan, dan kuota, serta ukuran blok tanggal dan kepala profil. Kartu permintaan memakai tetes golongan dan pil status, rincian permintaan memakai kotak status, pencarian membulat, dan kartu Permintaan Aktif tidak dapat diklik.
- **Tampilan Jadwal Donor** (`ec80ced`–`70ff63a`): Kartu jadwal dengan blok tanggal, pil status, dan baris berikon, rincian jadwal, serta kotak pencarian membulat.
- **Tampilan Riwayat Donor dan Data Pendonor** (`4a48f3c`–`b514aa5`): Kartu dan rincian riwayat dengan pil hasil, kartu dan rincian pendonor dengan pil verifikasi, kotak pencarian membulat, dan bayangan kartu tetap tampil saat kartu tidak dapat diklik.
- **Penyeragaman Form, Profil, dan Dokumen** (`b22bc76`–`1b485d4`): Golongan darah dipilih lewat chip (terkunci saat ubah stok), field dan tombol membulat di form stok, pendonor, permintaan, riwayat, dan jadwal, kepala profil, kotak info dan kartu putih di halaman Dokumen, serta sudut dropdown, tanggal, dan waktu yang seragam.
- **Struktur Package per Fitur** (`865fb77`–`edd69ad`): Folder `view`, `viewmodel`, dan `uicontroller/route` dikelompokkan per fitur (auth, beranda, profil, dokumen, stok, pendonor, permintaan, jadwal, riwayat), dan komponen bersama dipindahkan ke `view/komponen`. Pemindahan dilakukan dengan Refactor → Move, sehingga logika kode dan nama rute tidak berubah.

### Minggu 8 (30 Desember 2026): penyempurnaan setelah batas pengumpulan

Seluruh perubahan di minggu ini mengubah tampilan (`view`, `strings.xml`, `dimens.xml`, tema), ditambah perubahan kecil di `BerandaViewModel` dan `PenyediaViewModel` untuk memuat ringkasan permintaan aktif dan daftar stok Dashboard. Logika CRUDS, validasi, pencarian, dan API tidak berubah, kecuali perbaikan jadwal di repositori API (`47eab36`).

- **Fondasi Komponen Desain Baru** (`4ebd994`–`e512497`): Ukuran dan teks komponen baru, latar abu muda dan warna chip, TopAppBar merah bersudut bawah membulat dengan slot konten bawah untuk kotak pencarian, tombol pil dan tombol pil di bawah layar (menggantikan FAB), kotak pencarian pil, pengatur jumlah kantong dengan tombol − dan +, kartu menu pil dua kolom, dan kotak ringkasan.
- **Layar Awal, Login, dan Register** (`d2ad685`–`f1eb996`): Header auth membulat berisi logo, judul, dan subjudul, lingkaran dekoratif di belakang logo layar awal, serta form Login dan Register di dalam kartu yang menumpang di atas header.
- **Beranda Tiga Peran** (`18d66e7`–`12f6bbb`): Header merah berisi sapaan dan tombol Keluar. Pendonor melihat tiga kotak ringkasan (golongan, status verifikasi, donor terakhir), kartu jeda donor dengan sisa hari dan garis kemajuan, serta tiga permintaan aktif teratas tanpa data pribadi Pemohon. Pemohon melihat kartu stok terkini per golongan dan golongan darah akunnya. Admin melihat kartu peringatan stok menipis.
- **Tampilan Stok Darah** (`e7a6f0e`, `2f661d5`, `a58f684`): Daftar stok berupa tabel dengan kolom golongan, jumlah tersedia beserta waktu terakhir diperbarui, batas minimum, dan label Stok Menipis (REQ-30, REQ-35). Pencarian dipindah ke header, tombol tambah dan ubah berupa tombol pil, serta format waktu singkat agar kolom tetap rapi.
- **Tampilan Permintaan Darah** (`bd2574e`–`9bff904`): Pencarian di header, tombol pil Buat Permintaan dan Ubah Data, jumlah kantong diatur dengan tombol − dan + (minimal 1), serta konfirmasi persetujuan berupa lembar dari bawah yang menampilkan jumlah diminta, stok tersedia, jumlah disalurkan, dan sisa stok setelah disetujui.
- **Tampilan Jadwal Donor** (`3661412`, `5c078c0`): Pencarian di header, daftar dikelompokkan menjadi jadwal kegiatan dan jadwal pribadi, serta tombol pil tambah dan ubah.
- **Tampilan Riwayat Donor** (`329f2c1`–`3a27aa5`): Pencarian di header, tombol pil tambah dan ubah, serta jumlah kantong dengan tombol − dan + yang hanya aktif untuk hasil Berhasil (selain Berhasil otomatis 0).
- **Tampilan Data Pendonor, Dokumen, dan Profil** (`6d24d6e`–`f5adb2e`): Pencarian pendonor di header dengan filter tetap di bawahnya, tombol pil tambah dan ubah, tombol pil Tambah Dokumen, serta kepala profil di dalam header merah.
- **Pembersihan Komponen** (`d8a99e4`): Penghapusan header lengkung, pemisah, dan fungsi warna status lama yang tidak dipakai lagi setelah desain baru.
- **Perbaikan Dashboard Stok** (`5c7f501`): Kartu Dashboard Admin tidak lagi menulis "aman" saat belum ada data stok atau ada golongan yang belum tercatat. Bug ini ditemukan saat uji alur akhir.
- **Uji Alur Akhir Tiga Peran** (`-`): Pengujian dari database kosong dalam 10 fase (register dan login, verifikasi pendonor, stok, profil, permintaan, verifikasi permintaan, permintaan aktif dan jadwal, riwayat dan jeda 60 hari, dokumen, serta hapus data). Hasil yang dipastikan: persetujuan sesuai stok (5 diminta dengan stok 2 menghasilkan 2 disalurkan dan stok 0), persetujuan tidak dapat dilakukan saat stok 0, riwayat ditolak jika stok golongan belum tersedia (REQ-79), Pendonor tidak melihat jadwal kegiatan yang dibatalkan (REQ-66), riwayat dan jadwal pribadi ditolak selama masa jeda, dokumen terpisah per akun, dan pendonor yang masih memiliki riwayat tidak dapat dihapus.

## 14. Rencana Pengerjaan

Target: minimal 30 commit, dikerjakan bertahap. Pekerjaan backend ada di repositori [0171_API_Hemora](https://github.com/irfanalarib/0171_API_Hemora).

Keterangan: ⏳ Belum selesai · ✅ Selesai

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
| 11 | CRUDS Permintaan Darah dan unggah surat pengantar | 3 | 5 | ✅ |
| 12 | Verifikasi permintaan darah (Admin) | 2 | 5 | ✅ |
| 13 | Jadwal Donor (Admin) dan jadwal pribadi (Pendonor) | 3 | 5 | ✅ |
| 14 | Riwayat Donor dan status jeda | 3 | 6 | ✅ |
| 15 | Lihat dan cari permintaan aktif dan stok darah | 2 | 6 | ✅ |
| 16 | File storage lokal (simpan dan buka file) | 2 | 6 | ✅ |
| 17 | Validasi input, penanganan error, dan penyempurnaan UI | 2 | 7 | ✅ |
| 18 | Pengujian dan perbaikan bug | 2 | 7 | ✅ (uji per fitur di Minggu 6–7, uji alur akhir tiga peran di Minggu 8) |
| 19 | README final: status fitur dan cara menjalankan | 1 | 7 | ✅ (diperbarui di Minggu 8) |
| 20 | Struktur package per fitur | 6 | 7 | ✅ |
| 21 | Penerapan desain baru seluruh halaman | 30 | 8 | ✅ |

**Jadwal minggu:**

| Minggu | Tanggal |
|---|---|
| 3 | 30 November – 6 Desember 2026 |
| 4 | 7 – 13 Desember 2026 |
| 5 | 14 – 20 Desember 2026 |
| 6 | 21 – 27 Desember 2026 |
| 7 | 28 – 29 Desember 2026 |
| 8 | 30 Desember 2026 |