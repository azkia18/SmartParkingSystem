
package model;

import java.time.LocalDateTime;

public class Pembayaran {

    private String nomorPembayaran;
    private TransaksiParkir transaksiParkir;
    private long totalBayar;
    private long uangDiterima;
    private long kembalian;
    private boolean statusPembayaran;
    private LocalDateTime waktuPembayaran;

    public Pembayaran(
            String nomorPembayaran,
            TransaksiParkir transaksiParkir) {

        if (transaksiParkir == null) {
            throw new IllegalArgumentException(
                    "Transaksi parkir tidak boleh kosong."
            );
        }

        if (transaksiParkir.getTotalBiaya() <= 0) {
            throw new IllegalArgumentException(
                    "Total biaya transaksi belum valid."
            );
        }

        this.nomorPembayaran = nomorPembayaran;
        this.transaksiParkir = transaksiParkir;
        this.totalBayar = transaksiParkir.getTotalBiaya();
        this.uangDiterima = 0;
        this.kembalian = 0;
        this.statusPembayaran = false;
        this.waktuPembayaran = null;
    }

    public String getNomorPembayaran() {
        return nomorPembayaran;
    }

    public TransaksiParkir getTransaksiParkir() {
        return transaksiParkir;
    }

    public long getTotalBayar() {
        return totalBayar;
    }

    public long getUangDiterima() {
        return uangDiterima;
    }

    public long getKembalian() {
        return kembalian;
    }

    public boolean isStatusPembayaran() {
        return statusPembayaran;
    }

    public LocalDateTime getWaktuPembayaran() {
        return waktuPembayaran;
    }

    public boolean prosesPembayaran(long uang) {

        if (statusPembayaran) {
            throw new IllegalStateException(
                    "Pembayaran sudah berhasil."
            );
        }

        if (uang < totalBayar) {
            return false;
        }

        // Menyelesaikan transaksi setelah pembayaran mencukupi
        transaksiParkir.selesaikanTransaksi();

        this.uangDiterima = uang;
        this.kembalian = uang - totalBayar;
        this.statusPembayaran = true;
        this.waktuPembayaran = LocalDateTime.now();

        return true;
    }
}
