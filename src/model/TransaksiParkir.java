
package model;

import java.time.Duration;
import java.time.LocalDateTime;

public class TransaksiParkir {

    public static final String STATUS_AKTIF = "AKTIF";
    public static final String STATUS_MENUNGGU_PEMBAYARAN =
            "MENUNGGU_PEMBAYARAN";
    public static final String STATUS_SELESAI = "SELESAI";

    private String nomorTransaksi;
    private Kendaraan kendaraan;
    private SlotParkir slotParkir;
    private LocalDateTime waktuMasuk;
    private LocalDateTime waktuKeluar;
    private long durasiJam;
    private long totalBiaya;
    private String statusTransaksi;

    public TransaksiParkir(
            String nomorTransaksi,
            Kendaraan kendaraan,
            SlotParkir slotParkir) {

        this(nomorTransaksi, kendaraan, slotParkir,
                LocalDateTime.now());
    }

    public TransaksiParkir(
            String nomorTransaksi,
            Kendaraan kendaraan,
            SlotParkir slotParkir,
            LocalDateTime waktuMasuk) {

        if (kendaraan == null || slotParkir == null
                || waktuMasuk == null) {
            throw new IllegalArgumentException(
                    "Data transaksi tidak boleh kosong."
            );
        }

        this.nomorTransaksi = nomorTransaksi;
        this.kendaraan = kendaraan;
        this.slotParkir = slotParkir;
        this.waktuMasuk = waktuMasuk;
        this.waktuKeluar = null;
        this.durasiJam = 0;
        this.totalBiaya = 0;
        this.statusTransaksi = STATUS_AKTIF;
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

    public String getStatusTransaksi() {
        return statusTransaksi;
    }

    public void catatWaktuKeluar() {
        catatWaktuKeluar(LocalDateTime.now());
    }

    public void catatWaktuKeluar(LocalDateTime waktuKeluar) {

        if (!STATUS_AKTIF.equals(statusTransaksi)) {
            throw new IllegalStateException(
                    "Transaksi tidak dalam status aktif."
            );
        }

        if (waktuKeluar == null
                || waktuKeluar.isBefore(this.waktuMasuk)) {
            throw new IllegalArgumentException(
                    "Waktu keluar tidak valid."
            );
        }

        this.waktuKeluar = waktuKeluar;
        this.statusTransaksi = STATUS_MENUNGGU_PEMBAYARAN;
    }

    public long hitungDurasiJam() {

        if (waktuKeluar == null) {
            throw new IllegalStateException(
                    "Waktu keluar belum tercatat."
            );
        }

        Duration durasi = Duration.between(
                waktuMasuk, waktuKeluar
        );

        if (durasi.isNegative()) {
            throw new IllegalStateException(
                    "Durasi parkir tidak valid."
            );
        }

        long totalDetik = durasi.getSeconds();

        if (durasi.getNano() > 0) {
            totalDetik++;
        }

        durasiJam = Math.max(
                1, (totalDetik + 3599) / 3600
        );

        return durasiJam;
    }

    public void tetapkanTotalBiaya(long totalBiaya) {

        if (waktuKeluar == null || durasiJam <= 0) {
            throw new IllegalStateException(
                    "Durasi parkir belum dihitung."
            );
        }

        if (totalBiaya < 0) {
            throw new IllegalArgumentException(
                    "Biaya tidak boleh negatif."
            );
        }

        this.totalBiaya = totalBiaya;
    }

    void selesaikanTransaksi() {

        if (!STATUS_MENUNGGU_PEMBAYARAN.equals(statusTransaksi)) {
            throw new IllegalStateException(
                    "Transaksi belum siap diselesaikan."
            );
        }

        if (waktuKeluar == null
                || durasiJam <= 0
                || totalBiaya <= 0) {
            throw new IllegalStateException(
                    "Data transaksi belum lengkap."
            );
        }

        this.statusTransaksi = STATUS_SELESAI;
    }
}
