**Progress Mingguan**

**Minggu 1 (15 November 2026 - 22 November 2026)**

- Inisialisasi Repositori & Deskripsi Proyek (`HASH`): Initial commit dan penulisan deskripsi proyek pada README.
- Penyusunan SRS Bab 1: Introduction (`HASH`): Tujuan dokumen, konvensi dokumen, target pembaca, cakupan proyek, referensi, serta singkatan.

**Minggu 2 (23 November 2026 - 29 November 2026)**

- Penyusunan SRS Bab 2: Overall Description (`HASH`): Gambaran produk, fitur utama, kelas pengguna, lingkungan operasi, batasan desain dan implementasi, serta asumsi dan dependensi.
- Penyusunan SRS Bab 3: System Features (`HASH`): Kebutuhan fungsional autentikasi (JWT dan refresh token), siklus, log harian, gejala kustom, pengingat, profil, prediksi haid dan masa subur, serta ekspor CSV.

**Minggu 3 (30 November 2026 - 4 December 2026)**

- Penyelesaian SRS Bab 4: External Interface Requirements (`HASH`): Antarmuka pengguna, perangkat keras, perangkat lunak, dan komunikasi.
- Penyelesaian SRS Bab 5 & 6: Nonfunctional dan Other Requirements (`HASH`): Kebutuhan kinerja, keamanan, kualitas perangkat lunak, kebutuhan database, serta glosarium.
- Revisi SRS (`HASH`): Perbaikan SRS berdasarkan masukan instruktur dan finalisasi dokumen.

### 📅 Minggu 4 (5 December 2026 - 13 December 2026)

- Inisialisasi Backend & Database (`HASH`, `HASH`, `HASH`): Setup project Node.js dengan Express, konfigurasi environment `.env.example`, koneksi MySQL, dan skema database (users, refresh_tokens, cycles, daily_logs, reminders, custom_symptoms, log_symptom).
- Utilitas & Middleware (`HASH`, `HASH`, `HASH`, `HASH`): Fungsi validasi, pembuat access token dan refresh token, pembungkus handler async, pengecekan kepemilikan data, dan middleware autentikasi JWT.
- Autentikasi (`HASH`): Endpoint register, login, refresh token, dan logout dengan JWT dan refresh token yang disimpan di database.
- CRUDS Siklus (`HASH`): Tambah, lihat, ubah, hapus, dan cari siklus berdasarkan bulan dan tahun, dengan validasi tanggal dan perhitungan panjang siklus.
- CRUDS Gejala Kustom (`HASH`): Tambah, lihat, ubah, hapus, dan cari gejala dengan validasi nama unik per pengguna.
- CRUDS Log Harian (`HASH`): Tambah, lihat, ubah, hapus, dan filter log berdasarkan tanggal atau gejala, dengan relasi gejala melalui tabel log_symptom.
- Pengingat & Profil (`HASH`, `HASH`): Lihat dan ubah pengingat, serta lihat profil, ubah profil, dan ganti password.
- Server Utama (`HASH`): Pemasangan seluruh route, otorisasi per akun, dan penanganan error.
