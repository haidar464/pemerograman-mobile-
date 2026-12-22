# MotoCare

Aplikasi Android untuk mengelola perawatan sepeda motor. Catat servis, pantau kilometer, dan dapatkan pengingat otomatis sebelum komponen motor waktunya diganti.

> Rawat motormu, tenang di jalan.

![Pratinjau UI MotoCare](docs/preview-ui.png)

## Fitur

- **Akun pengguna**: registrasi dan login. Kata sandi disimpan dalam bentuk hash, bukan teks asli.
- **Manajemen motor**: tambah, ganti, dan hapus motor. Satu akun bisa punya lebih dari satu motor.
- **Dashboard kondisi motor**: speedometer yang menunjukkan persentase sisa umur komponen, plus odometer kilometer.
- **Jadwal perawatan otomatis**: oli mesin, kampas rem, rantai / CVT, busi, dan ban. Interval kilometer dan bulan bisa diatur sendiri.
- **Catat servis**: tanggal, kilometer, jenis servis, biaya, dan catatan. Jadwal berikutnya dihitung ulang otomatis.
- **Riwayat servis**: daftar servis dengan filter per jenis dan total biaya perawatan.
- **Notifikasi pengingat**: berjalan di latar belakang dan tetap aktif walau aplikasi ditutup.
- **Halaman akun**: statistik jumlah motor, servis, dan total biaya, serta ubah nama dan keluar.
- **Antarmuka bertema otomotif**: mode gelap, tombol gradasi, dan animasi saat berpindah layar.

## Teknologi

| Bagian | Teknologi |
|---|---|
| Bahasa | Java |
| UI | XML layout, Material Components |
| Database | Room (SQLite lokal) |
| Pengingat | WorkManager dan NotificationManager |
| Arsitektur | Activity + Room DAO dengan satu database lokal |
| Min SDK | API 26 (Android 8.0) |

## Cara kerja singkat

1. Pengguna mendaftar atau login, lalu menambahkan motor.
2. Saat motor disimpan, aplikasi membuat jadwal perawatan bawaan untuk lima komponen.
3. Beranda menghitung sisa kilometer dan sisa hari tiap komponen. Skor kondisi motor diambil dari komponen yang paling mendesak.
4. Setelah servis di bengkel, pengguna mencatatnya. Kilometer motor naik dan jadwal berikutnya dihitung dari kilometer servis ditambah interval.
5. WorkManager memeriksa jadwal setiap 12 jam. Bila sisa kurang dari 200 km atau 7 hari, aplikasi mengirim notifikasi dan menyimpannya ke riwayat notifikasi.

## Struktur database

Lima tabel yang saling berelasi dengan foreign key dan cascade delete:

```
pengguna ──< motor ──< riwayat_servis
                  └──< jadwal_servis ──< notifikasi
```

| Tabel | Isi |
|---|---|
| `pengguna` | nama, email, password hash |
| `motor` | merek, tipe, plat nomor, tahun, kilometer saat ini |
| `riwayat_servis` | tanggal, kilometer, jenis servis, biaya, catatan |
| `jadwal_servis` | interval km dan bulan, kilometer dan tanggal servis berikutnya, status aktif |
| `notifikasi` | pesan, waktu kirim, status (Terkirim atau Dibaca) |

## Struktur proyek

```
app/src/main/
├── java/com/example/motocare/
│   ├── AppDatabase.java        # konfigurasi Room
│   ├── Pengguna / Motor / RiwayatServis / JadwalServis / Notifikasi   # entity
│   ├── *Dao.java               # akses data
│   ├── MainActivity.java       # beranda
│   ├── LoginActivity / DaftarActivity / AkunActivity
│   ├── MotorSayaActivity / MotorActivity
│   ├── ServisActivity / RiwayatActivity / PengingatActivity / NotifikasiActivity
│   ├── PengingatWorker.java    # pemeriksaan jadwal di latar belakang
│   ├── GaugeView.java          # speedometer kustom
│   └── Ui.java / Dialogs.java / Util.java   # helper
└── res/
    ├── layout/                 # tampilan XML
    ├── drawable/               # ikon vektor dan background
    └── values/                 # warna, tema gelap, style
```

## Cara menjalankan

1. Clone repo ini:
   ```bash
   git clone https://github.com/<username>/MotoCare.git
   ```
2. Buka folder proyek dengan **Android Studio**, lalu tunggu Gradle sync selesai.
3. Pastikan dependency berikut ada di `app/build.gradle.kts`:
   ```kotlin
   implementation("androidx.room:room-runtime:2.6.1")
   annotationProcessor("androidx.room:room-compiler:2.6.1")
   implementation("androidx.work:work-runtime:2.9.1")
   ```
4. Jalankan di emulator atau perangkat Android (API 26 ke atas) lewat tombol **Run**.
5. Izinkan notifikasi saat diminta (Android 13 ke atas) agar pengingat tampil.

Untuk melihat isi database saat aplikasi berjalan: **View > Tool Windows > App Inspection > Database Inspector**, lalu pilih `motocare.db`.

## Desain

Rancangan UI/UX dibuat di Figma dengan tema gelap otomotif. Palet warna utama:

| Warna | Kode | Dipakai untuk |
|---|---|---|
| Merah balap | `#E53935` | aksi utama dan peringatan |
| Oranye | `#FF6D00` | ujung gradasi tombol |
| Hijau | `#2ECC71` | kondisi aman |
| Kuning | `#FFB300` | kondisi mulai dekat jadwal |
| Latar | `#0E1014` | background aplikasi |

## Rencana pengembangan

- Layar statistik biaya dengan grafik per bulan
- Cadangan dan sinkronisasi data ke cloud
- Foto nota servis
- Ekspor riwayat servis ke PDF

## Pembuat

Dibuat oleh **Haidar**, mahasiswa Sistem dan Teknologi Informasi, Fakultas Teknik dan Ilmu Komputer, Universitas Muhammadiyah Kotabumi.

Proyek ini dibuat untuk keperluan tugas kuliah pengembangan aplikasi mobile.
