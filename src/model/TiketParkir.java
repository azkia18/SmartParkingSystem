
package model;

import java.time.LocalDateTime;

// Kelas untuk menyimpan data tiket parkir
public class TiketParkir {

    private String nomorTiket;
    private Kendaraan kendaraan;
    private TempatParkir tempatParkir;
    private LocalDateTime waktuMasuk;

    // Konstruktor
    public TiketParkir(String nomorTiket, Kendaraan kendaraan,
            TempatParkir tempatParkir) {

        this.nomorTiket = nomorTiket;
        this.kendaraan = kendaraan;
        this.tempatParkir = tempatParkir;
        this.waktuMasuk = LocalDateTime.now();
    }

    // Mengambil nomor tiket
    public String getNomorTiket() {
        return nomorTiket;
    }

    // Mengambil data kendaraan
    public Kendaraan getKendaraan() {
        return kendaraan;
    }

    // Mengambil data tempat parkir
    public TempatParkir getTempatParkir() {
        return tempatParkir;
    }

    // Mengambil waktu masuk
    public LocalDateTime getWaktuMasuk() {
        return waktuMasuk;
    }
}

