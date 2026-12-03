
package service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Kendaraan;
import model.TempatParkir;
import model.TiketParkir;
import storage.PenyimpananParkir;

public class LayananParkir {

    private List<TempatParkir> daftarTempatParkir;
    private List<TiketParkir> daftarTiketAktif;
    private PenyimpananParkir penyimpanan;
    private LayananTarif layananTarif;

    public LayananParkir() {
        daftarTempatParkir = new ArrayList<>();
        daftarTiketAktif = new ArrayList<>();
        penyimpanan = new PenyimpananParkir();
        layananTarif = new LayananTarif();
    }

    public void tambahTempatParkir(TempatParkir tempat) {
        daftarTempatParkir.add(tempat);
    }

    public TempatParkir cariTempatTersedia(Kendaraan kendaraan) {
        for (TempatParkir tempat : daftarTempatParkir) {
            if (tempat.isTersedia()
                    && tempat.getJenisKendaraan().equalsIgnoreCase(
                            kendaraan.getJenisKendaraan())) {
                return tempat;
            }
        }
        return null;
    }

    public TiketParkir kendaraanMasuk(Kendaraan kendaraan, String nomorTiket) {
        TempatParkir tempat = cariTempatTersedia(kendaraan);

        if (tempat == null) {
            return null;
        }

        tempat.setTersedia(false);

        TiketParkir tiket = new TiketParkir(nomorTiket, kendaraan, tempat);
        daftarTiketAktif.add(tiket);
        penyimpanan.tambahTiket(tiket);

        return tiket;
    }

    public long hitungTarif(TiketParkir tiket) {
        long menit = Duration.between(
                tiket.getWaktuMasuk(), LocalDateTime.now()
        ).toMinutes();

        long jam = Math.max(1, (menit + 59) / 60);

        return layananTarif.hitungTarif(
                jam,
                tarifJamPertama(tiket.getKendaraan()),
                tarifJamBerikutnya(tiket.getKendaraan())
        );
    }

    private long tarifJamPertama(Kendaraan kendaraan) {
        if (kendaraan.getJenisKendaraan().equalsIgnoreCase("Motor")) {
            return 2000;
        }
        return 5000;
    }

    private long tarifJamBerikutnya(Kendaraan kendaraan) {
        if (kendaraan.getJenisKendaraan().equalsIgnoreCase("Motor")) {
            return 1000;
        }
        return 2000;
    }

    public long prosesPembayaran(TiketParkir tiket, long uangDibayar) {
        if (tiket == null || tiket.isSudahBayar()) {
            return -1;
        }

        long total = hitungTarif(tiket);
        
        if (uangDibayar < total) {
            return -1;
        }

        tiket.setWaktuKeluar(LocalDateTime.now());
        tiket.setTotalBayar(total);
        tiket.setSudahBayar(true);

        tiket.getTempatParkir().setTersedia(true);
        daftarTiketAktif.remove(tiket);
        
        penyimpanan.simpanData();
        
        return uangDibayar - total;
    }

    public List<TiketParkir> getDaftarTiketAktif() {
        return daftarTiketAktif;
    }

    public List<TiketParkir> getRiwayatParkir() {
        return penyimpanan.getDaftarTiket();
    }

    public List<TempatParkir> getDaftarTempatParkir() {
        return daftarTempatParkir;
    }
}
