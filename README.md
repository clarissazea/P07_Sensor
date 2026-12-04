# Accelerometer Dashboard (Android Native Java)

Aplikasi **Accelerometer Dashboard** adalah aplikasi Android berbasis Java Native (XML Views) yang berfokus pada pembacaan, visualisasi, dan deteksi guncangan menggunakan **Accelerometer Sensor (`Sensor.TYPE_ACCELEROMETER`)** secara real-time. Aplikasi ini dirancang untuk memenuhi tugas praktikum Android Sensor Framework dan dapat didemonstrasikan sepenuhnya menggunakan **Android Studio Emulator** tanpa memerlukan perangkat HP fisik.

---

## 📱 Fitur Utama Accelerometer

- **Real-Time 3-Axis Reading**: Membaca dan menampilkan nilai percepatan sumbu X, Y, dan Z dalam satuan $m/s^2$.
- **Percepatan Total ($a$)**: Menghitung besaran percepatan total dengan rumus:
  $$a = \sqrt{x^2 + y^2 + z^2}$$
- **Puncak Maksimum**: Mencatat percepatan tertinggi yang pernah terdeteksi selama sesi aktif.
- **Shake Detection (Deteksi Guncangan)**:
  - Menghitung percepatan bersih di atas gravitasi bumi: $a_{net} = |a - 9.81|$.
  - Apabila $a_{net} > 12.0 \text{ m/s}^2$ dan cooldown 1.5 detik terpenuhi, aplikasi mendeteksi guncangan.
  - Memberikan feedback visual berupa perubahan Chip Status menjadi **GUNCANGAN TERDETEKSI!** berwarna merah dan memunculkan Toast konfirmasi.
- **Reset Statistik**: Tombol untuk mengembalikan statistik puncak percepatan dan jumlah guncangan ke kondisi awal tanpa menghentikan listener sensor.
- **Manajemen Lifecycle**: Pendaftaran listener pada `onResume()` dan pelepasan listener pada `onPause()` untuk menghemat penggunaan daya baterai.

---

## 📂 Struktur Project

```text
P07_Sensor/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/clara/p07_sensor/
│   │       │   └── MainActivity.java       # Activity utama & logika Accelerometer
│   │       ├── res/
│   │       │   ├── drawable/               # Icon vector (ic_accelerometer, ic_refresh, ic_shake, dll)
│   │       │   ├── layout/
│   │       │   │   └── activity_main.xml   # UI Dashboard Accelerometer
│   │       │   ├── values/
│   │       │   │   ├── colors.xml          # Palette warna
│   │       │   │   ├── strings.xml         # Sumber daya teks (Bahasa Indonesia)
│   │       │   │   └── themes.xml          # Tema aplikasi Material3
│   │       │   └── values-night/
│   │       │       ├── colors.xml          # Palette warna night mode
│   │       │       └── themes.xml          # Tema night mode
│   │       └── AndroidManifest.xml         # Manifest aplikasi
│   └── build.gradle.kts                    # Konfigurasi Gradle module app
└── README.md                               # Dokumentasi lengkap
```

---

## 🛠️ Cara Menjalankan Aplikasi

1. Buka folder project `P07_Sensor` di **Android Studio**.
2. Lakukan Gradle Sync (**File -> Sync Project with Gradle Files**).
3. Pilih Virtual Device (Android Emulator) di toolbar atas (misal: Pixel 8 API 34/35).
4. Klik tombol **Run 'app'** (`Shift + F10`) atau tombol Play hijau.

---

## 🧪 Panduan Pengujian Accelerometer via Emulator (Virtual Sensors)

Pengujian dilakukan melalui panel **Extended Controls** pada Android Emulator:
1. Buka emulator yang sedang menjalankan aplikasi.
2. Klik ikon tiga titik (`...`) pada panel toolbar emulator di sebelah kanan.
3. Pilih menu **Virtual Sensors**.
4. Buka tab **Device Pose**.
5. Putar atau miringkan slider **Yaw**, **Pitch**, dan **Roll**.
6. **Hasil**: Nilai sumbu X, Y, Z, serta Percepatan Total pada dashboard aplikasi akan berubah secara real-time.
7. **Pengujian Shake**: Putar orientasi AVD secara cepat/mendadak. Status chip akan berubah menjadi **GUNCANGAN TERDETEKSI!** berwarna merah dan jumlah guncangan bertambah 1.

---

## 📋 Checklist Penilaian Tugas

- [x] Implements Accelerometer Sensor (`Sensor.TYPE_ACCELEROMETER`).
- [x] Menggunakan Java Native Android dengan pendekatan XML Views.
- [x] Pengelolaan Lifecycle (`onResume` dan `onPause`) dengan `SensorManager`.
- [x] Menghitung percepatan total dan menampilkan sumbu X, Y, Z real-time.
- [x] Shake Detection dengan threshold & cooldown 1.5 detik.
- [x] Feedback visual singkat saat guncangan terdeteksi.
- [x] Tombol Reset Statistik Dashboard.
- [x] Tampilan UI modern, rapi, dan responsif.

---

## 🎥 Panduan Demo Video (3 Menit)

1. **00:00 - 00:30 (Pendahuluan)**: Tunjukkan judul aplikasi "Accelerometer Dashboard", jelaskan tujuan aplikasi untuk membaca pergerakan & guncangan perangkat.
2. **00:30 - 01:30 (Pembacaan Sumbu Real-time)**: Buka Extended Controls -> Virtual Sensors -> Device Pose. Putar orientasi AVD dan perhatikan perubahan nilai sumbu X, Y, Z, serta Percepatan Total.
3. **01:30 - 02:15 (Pengujian Shake Detection)**: Miringkan/putar orientasi AVD secara mendadak untuk memicu Shake Detection. Tunjukkan perubahan Chip Status berwarna merah "GUNCANGAN TERDETEKSI!".
4. **02:15 - 03:00 (Reset Statistik & Penutup)**: Tekan tombol **Reset Statistik Accelerometer**, perhatikan Toast konfirmasi dan kembalinya data puncak ke 0.
