
package model;

import java.time.LocalDateTime;
import java.io.Serializable;

// Kelas untuk menyimpan data tiket parkir
public class TiketParkir implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nomorTiket;
    private Kendaraan kendaraan;
    private TempatParkir tempatParkir;
    private LocalDateTime waktuMasuk;
    private LocalDateTime waktuKeluar;
    private long totalBayar;
    private boolean sudahBayar;

    // Konstruktor tiket parkir
    public TiketParkir(String nomorTiket,
            Kendaraan kendaraan,
            TempatParkir tempatParkir) {

        this.nomorTiket = nomorTiket;
        this.kendaraan = kendaraan;
        this.tempatParkir = tempatParkir;
        this.waktuMasuk = LocalDateTime.now();
        this.waktuKeluar = null;
        this.totalBayar = 0;
        this.sudahBayar = false;
    }

    public String getNomorTiket() {
        return nomorTiket;
    }

    public Kendaraan getKendaraan() {
        return kendaraan;
    }

    public TempatParkir getTempatParkir() {
        return tempatParkir;
    }

    public LocalDateTime getWaktuMasuk() {
        return waktuMasuk;
    }

    public LocalDateTime getWaktuKeluar() {
        return waktuKeluar;
    }

    public long getTotalBayar() {
        return totalBayar;
    }

    public boolean isSudahBayar() {
        return sudahBayar;
    }

    // Mencatat kendaraan keluar
    public void setWaktuKeluar(LocalDateTime waktuKeluar) {
        this.waktuKeluar = waktuKeluar;
    }

    // Menyimpan total pembayaran
    public void setTotalBayar(long totalBayar) {
        this.totalBayar = totalBayar;
    }

    // Mengubah status pembayaran
    public void setSudahBayar(boolean sudahBayar) {
        this.sudahBayar = sudahBayar;
    }
}
