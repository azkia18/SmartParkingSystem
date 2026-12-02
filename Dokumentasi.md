# DOKUMENTASI PEKERJAAN ANGGOTA 1
## Smart Parking Management System

### 1. Deskripsi Pekerjaan

Anggota 1 bertanggung jawab dalam pengembangan dan penyempurnaan struktur class serta logika dasar sistem Smart Parking Management System menggunakan bahasa pemrograman Java.

Pekerjaan berfokus pada penerapan konsep Object-Oriented Programming (OOP), pengelolaan kendaraan dan slot parkir, pencatatan transaksi, perhitungan tarif, serta proses pembayaran.

### 2. Daftar Class dan Tanggung Jawabnya

| Class | Tanggung Jawab |
|---|---|
| `Kendaraan` | Menjadi abstract class yang menyimpan data umum kendaraan, seperti nomor plat dan nama pemilik. |
| `Motor` | Class turunan dari `Kendaraan` untuk merepresentasikan kendaraan motor. |
| `Mobil` | Class turunan dari `Kendaraan` untuk merepresentasikan kendaraan mobil. |
| `SlotParkir` | Mengelola informasi nomor slot, jenis kendaraan, dan status ketersediaan slot. |
| `TransaksiParkir` | Menyimpan data transaksi, waktu masuk, waktu keluar, durasi parkir, dan total biaya. |
| `Pembayaran` | Mengelola proses pembayaran, uang yang diterima, kembalian, dan status pembayaran. |
| `LayananParkir` | Mengelola pencarian slot, penggunaan slot, dan pembebasan slot setelah pembayaran berhasil. |
| `LayananTarif` | Menghitung biaya parkir berdasarkan durasi dan jenis kendaraan. |
| `PenyimpananParkir` | Menyimpan daftar transaksi parkir sebagai riwayat transaksi. |

### 3. Penerapan Konsep Object-Oriented Programming

Konsep OOP yang diterapkan dalam pengembangan sistem meliputi:

1. **Encapsulation**  
   Atribut pada class dibuat menggunakan access modifier `private` dan diakses melalui method getter maupun setter sesuai kebutuhan.

2. **Inheritance**  
   Class `Motor` dan `Mobil` mewarisi atribut serta perilaku dari abstract class `Kendaraan`.

3. **Abstraction**  
   Class `Kendaraan` dibuat sebagai abstract class dan memiliki method abstrak `getJenisKendaraan()` yang harus diimplementasikan oleh class turunannya.

4. **Polymorphism**  
   Method `getJenisKendaraan()` diimplementasikan secara berbeda oleh class `Motor` dan `Mobil` menggunakan `@Override`.

### 4. Aturan Bisnis Sistem

Aturan bisnis yang diterapkan dalam sistem adalah sebagai berikut:

- Kapasitas parkir terdiri dari 10 slot motor dan 5 slot mobil.
- Setiap jenis kendaraan hanya dapat menggunakan slot yang sesuai dengan jenisnya.
- Tarif motor adalah Rp2.000 untuk jam pertama dan Rp1.000 untuk setiap jam berikutnya.
- Tarif mobil adalah Rp5.000 untuk jam pertama dan Rp2.000 untuk setiap jam berikutnya.
- Durasi parkir dibulatkan ke atas apabila terdapat kelebihan waktu.
- Durasi parkir minimum yang ditagihkan adalah 1 jam.
- Pembayaran menggunakan uang tunai.
- Pembayaran yang jumlahnya kurang dari total biaya akan ditolak.
- Slot parkir hanya dapat dibebaskan setelah pembayaran berhasil.
- Transaksi yang telah selesai tetap disimpan sebagai riwayat.

### 5. Pengujian yang Telah Dilakukan

Pengujian dilakukan menggunakan class `PengujianParkir.java`.

| No. | Skenario Pengujian | Hasil |
|---|---|---|
| 1 | Pencarian slot motor dan mobil | Berhasil |
| 2 | Pemeriksaan kapasitas parkir | Berhasil |
| 3 | Perhitungan tarif motor dan mobil | Berhasil |
| 4 | Pencatatan dan perhitungan durasi transaksi | Berhasil |
| 5 | Validasi pembayaran kurang dan pembayaran cukup | Berhasil |
| 6 | Pembulatan durasi parkir | Berhasil |
| 7 | Perubahan status slot parkir | Berhasil |
| 8 | Pengujian kapasitas parkir penuh | Berhasil |
| 9 | Penyimpanan riwayat transaksi | Berhasil |
| 10 | Pencegahan pembayaran ganda | Berhasil |

### 6. Hasil Akhir

Berdasarkan pengembangan dan pengujian yang telah dilakukan, struktur class dan logika dasar Smart Parking Management System telah berhasil dibuat dan diuji.

Seluruh skenario pengujian yang dilakukan menunjukkan hasil sesuai dengan aturan bisnis yang telah ditentukan. Selain itu, project berhasil melalui proses Clean and Build serta aplikasi utama berhasil dijalankan tanpa error.

Pekerjaan selanjutnya adalah melakukan integrasi dengan bagian layanan dan antarmuka pengguna agar seluruh komponen sistem dapat berjalan secara terpadu.