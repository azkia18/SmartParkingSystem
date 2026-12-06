# Smart Parking Management System

Aplikasi desktop berbasis Java Swing untuk mengelola operasional parkir kendaraan secara terstruktur menggunakan paradigma **Pemrograman Berorientasi Objek (PBO)**.

## Fitur Utama

### 1. Manajemen Kendaraan Masuk & Keluar
- Validasi dan normalisasi nomor polisi otomatis.
- Pencegahan duplikasi kendaraan yang masih parkir.
- Pencatatan waktu masuk dan keluar secara *real-time*.

### 2. Pemantauan Kapasitas & Peta Slot Visual
- Menampilkan 10 slot motor (`M01`–`M10`) dan 5 slot mobil (`C01`–`C05`).
- Indikator visual hijau untuk slot tersedia dan merah untuk slot terisi.

### 3. Perhitungan Tarif Polimorfik

Perhitungan durasi parkir menggunakan pembulatan ke atas dengan durasi minimum 1 jam.

| Jenis Kendaraan | Jam Pertama | Jam Berikutnya |
|---|---:|---:|
| Motor | Rp2.000 | Rp1.000/jam |
| Mobil | Rp5.000 | Rp2.000/jam |

### 4. Proses Pembayaran & Riwayat
- Validasi kecukupan pembayaran.
- Perhitungan kembalian otomatis.
- Pembebasan slot parkir setelah pembayaran.
- Pencatatan riwayat transaksi selesai.

### 5. Persistensi Data (CSV)
Penyimpanan otomatis status slot dan transaksi ke folder `data/` menggunakan:
- `slot.csv`
- `transaksi.csv`

Data tetap tersimpan meskipun aplikasi ditutup.

## Cara Menjalankan Proyek

### Menjalankan Aplikasi

1. Buka proyek `SmartParkingSystem` menggunakan **Apache NetBeans** dengan JDK 11 atau lebih baru.
2. Tekan **F6** (*Run Project*).
3. Alternatifnya, jalankan file `src/app/Main.java` untuk membuka antarmuka utama aplikasi.

### Menjalankan Pengujian

1. Buka `src/uji/UjiSkenarioParkir.java`.
2. Klik kanan pada file tersebut.
3. Pilih **Run File** atau tekan **Shift + F6**.
4. Aplikasi akan menjalankan 10 skenario pengujian otomatis.

## Teknologi

- Java
- Java Swing
- Object-Oriented Programming (OOP)
- CSV (Comma-Separated Values)
- Apache NetBeans

## Anggota Kelompok

- Shofa Nurjanah_257006111005
- Lutfi Fitriani_257006111011
- Azkia Nurul Pauziah_257006111056
