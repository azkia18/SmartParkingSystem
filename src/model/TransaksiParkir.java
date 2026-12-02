package model;

import java.time.Duration;
import java.time.LocalDateTime;

public class TransaksiParkir {
    private String nomorTransaksi;
    private Kendaraan kendaraan;
    private SlotParkir slotParkir;
    private LocalDateTime waktuMasuk;
    private LocalDateTime waktuKeluar;
    private long durasiJam;
    private long totalBiaya;

    public TransaksiParkir(String nomorTransaksi, Kendaraan kendaraan, SlotParkir slotParkir) {
        this(nomorTransaksi, kendaraan, slotParkir,
                LocalDateTime.now());
    }

    public TransaksiParkir(String nomorTransaksi, Kendaraan kendaraan, SlotParkir slotParkir, LocalDateTime waktuMasuk) {
        if (kendaraan == null || slotParkir == null || waktuMasuk == null) {
            throw new IllegalArgumentException("Data transaksi tidak boleh kosong."
            );
        }
        this.nomorTransaksi = nomorTransaksi;
        this.kendaraan = kendaraan;
        this.slotParkir = slotParkir;
        this.waktuMasuk = waktuMasuk;
        this.waktuKeluar = null;
        this.durasiJam = 0;
        this.totalBiaya = 0;
    }

    public String getNomorTransaksi() {
        return nomorTransaksi;
    }

    public Kendaraan getKendaraan() {
        return kendaraan;
    }

    public SlotParkir getSlotParkir() {
        return slotParkir;
    }

    public LocalDateTime getWaktuMasuk() {
        return waktuMasuk;
    }

    public LocalDateTime getWaktuKeluar() {
        return waktuKeluar;
    }

    public long getDurasiJam() {
        return durasiJam;
    }

    public long getTotalBiaya() {
        return totalBiaya;
    }

    public void catatWaktuKeluar() {
        catatWaktuKeluar(LocalDateTime.now());
    }

    public void catatWaktuKeluar(LocalDateTime waktuKeluar) {
        if (this.waktuKeluar != null) {
            throw new IllegalStateException("Waktu keluar sudah tercatat.");
        }

        if (waktuKeluar == null || waktuKeluar.isBefore(this.waktuMasuk)) {
            throw new IllegalArgumentException("Waktu keluar tidak valid.");
        }

        this.waktuKeluar = waktuKeluar;
    }


    public long hitungDurasiJam() {
        if (waktuKeluar == null) {
            throw new IllegalStateException("Waktu keluar belum tercatat.");
        }

        Duration durasi = Duration.between(
                waktuMasuk, waktuKeluar
        );

        // Hanya menolak waktu keluar yang lebih awal
        if (durasi.isNegative()) {
            throw new IllegalStateException("Durasi parkir tidak valid.");
        }
        long totalDetik = durasi.getSeconds();

        if (durasi.getNano() > 0) {
            totalDetik++;
        }

        // Minimal tagihan 1 jam dan pembulatan ke atas
        durasiJam = Math.max(
                1, (totalDetik + 3599) / 3600
        );
        return durasiJam;
    }


    public void tetapkanTotalBiaya(long totalBiaya) {
        if (waktuKeluar == null || durasiJam <= 0) {
            throw new IllegalStateException("Durasi parkir belum dihitung.");
        }

        if (totalBiaya < 0) {
            throw new IllegalArgumentException("Biaya tidak boleh negatif.");
        }

        this.totalBiaya = totalBiaya;
    }
}