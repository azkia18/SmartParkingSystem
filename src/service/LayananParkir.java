package service;

import model.Kendaraan;
import model.SlotParkir;
import model.Pembayaran;
import model.TransaksiParkir;
import storage.PenyimpananParkir;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LayananParkir {

    private List<SlotParkir> daftarSlotParkir;
    // transaksi yang belum selesai (AKTIF atau MENUNGGU_PEMBAYARAN)
    private List<TransaksiParkir> daftarTransaksiAktif = new ArrayList<>();
    // pembayaran yang disiapkan untuk transaksi MENUNGGU_PEMBAYARAN
    private Map<String, Pembayaran> pembayaranTertunda = new HashMap<>();
    private LayananTarif layananTarif = new LayananTarif();
    private PenyimpananParkir penyimpanan;
    private int urutanTransaksi = 0;
    private int urutanPembayaran = 0;

    // memakai folder default "data"
    public LayananParkir() {
        this(new PenyimpananParkir());
    }

    // berguna untuk pengujian: pakai folder terpisah agar data asli aman
    public LayananParkir(String folderData) {
        this(new PenyimpananParkir(folderData));
    }

    public LayananParkir(PenyimpananParkir penyimpanan) {
        if (penyimpanan == null) {
            throw new IllegalArgumentException("Penyimpanan tidak boleh kosong.");
        }
        this.penyimpanan = penyimpanan;
        daftarSlotParkir = new ArrayList<>();

        // Membuat 10 slot khusus motor
        for (int i = 1; i <= 10; i++) {
            daftarSlotParkir.add(
                    new SlotParkir(String.format("M%02d", i), "Motor")
            );
        }

        // Membuat 5 slot khusus mobil
        for (int i = 1; i <= 5; i++) {
            daftarSlotParkir.add(
                    new SlotParkir(String.format("C%02d", i), "Mobil")
            );
        }

        muatData();
    }

    // ================= PENYIMPANAN CSV =================

    // dipanggil sekali saat layanan dibuat: pulihkan data dari CSV
    private void muatData() {
        daftarTransaksiAktif.addAll(penyimpanan.muat(daftarSlotParkir));

        int maksimum = 0;
        for (TransaksiParkir t : penyimpanan.getDaftarTransaksi()) {
            maksimum = Math.max(maksimum, nomorUrut(t.getNomorTransaksi()));
        }
        for (TransaksiParkir t : daftarTransaksiAktif) {
            maksimum = Math.max(maksimum, nomorUrut(t.getNomorTransaksi()));
        }
        urutanTransaksi = maksimum;

        // setiap transaksi riwayat sudah pernah punya satu pembayaran
        urutanPembayaran = penyimpanan.jumlahTransaksi();

        // siapkan lagi pembayaran untuk transaksi yang menunggu dibayar
        for (TransaksiParkir t : daftarTransaksiAktif) {
            if (TransaksiParkir.STATUS_MENUNGGU_PEMBAYARAN
                    .equals(t.getStatusTransaksi())) {
                urutanPembayaran++;
                pembayaranTertunda.put(t.getNomorTransaksi(),
                        new Pembayaran(String.format("PAY%03d", urutanPembayaran), t));
            }
        }
    }

    // "TRX012" -> 12
    private int nomorUrut(String nomorTransaksi) {
        try {
            return Integer.parseInt(nomorTransaksi.replaceAll("\\D", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // dipanggil setiap ada perubahan data
    private void simpan() {
        penyimpanan.simpanSemua(daftarTransaksiAktif, daftarSlotParkir);
    }

    // ================= SLOT =================

    public SlotParkir cariSlotTersedia(Kendaraan kendaraan) {

        if (kendaraan == null) {
            throw new IllegalArgumentException(
                    "Kendaraan tidak boleh kosong."
            );
        }

        for (SlotParkir slot : daftarSlotParkir) {

            if (slot.isTersedia()
                    && slot.getJenisKendaraan().equalsIgnoreCase(
                            kendaraan.getJenisKendaraan())) {
                return slot;
            }
        }

        return null;
    }

    public List<SlotParkir> getDaftarSlotParkir() {
        return Collections.unmodifiableList(daftarSlotParkir);
    }

    public int jumlahSlotMotor() {
        return 10;
    }

    public int jumlahSlotMobil() {
        return 5;
    }

    public void gunakanSlot(SlotParkir slot) {
        if (slot == null) {
            throw new IllegalArgumentException("Slot parkir tidak boleh kosong.");
        }
        if (!daftarSlotParkir.contains(slot)) {
            throw new IllegalArgumentException("Slot tidak terdaftar.");
        }
        if (!slot.isTersedia()) {
            throw new IllegalStateException("Slot sudah terisi.");
        }
        slot.setTersedia(false);
    }

    public void bebaskanSlotSetelahPembayaran(Pembayaran pembayaran) {
        if (pembayaran == null) {
            throw new IllegalArgumentException("Pembayaran tidak boleh kosong.");
        }
        if (!pembayaran.isStatusPembayaran()) {
            throw new IllegalStateException("Slot tidak dapat dibebaskan sebelum pembayaran berhasil.");
        }
        SlotParkir slot = pembayaran.getTransaksiParkir()
                .getSlotParkir();
        if (!daftarSlotParkir.contains(slot)) {
            throw new IllegalArgumentException("Slot tidak terdaftar.");
        }
        slot.setTersedia(true);
    }

    // ================= ALUR UTAMA =================

    private String normalisasiPlat(String plat) {
        if (plat == null) {
            return "";
        }
        return plat.trim().toUpperCase().replaceAll("\\s+", "");
    }

    public TransaksiParkir catatMasuk(Kendaraan kendaraan) {
        return catatMasuk(kendaraan, LocalDateTime.now());
    }

    public TransaksiParkir catatMasuk(Kendaraan kendaraan, LocalDateTime waktuMasuk) {
        if (kendaraan == null) {
            throw new IllegalArgumentException("Data kendaraan tidak boleh kosong.");
        }

        String plat = normalisasiPlat(kendaraan.getNomorPolisi());
        if (!plat.matches("^[A-Z]{1,2}\\d{1,4}[A-Z]{0,3}$")) {
            throw new IllegalArgumentException(
                    "Nomor polisi tidak valid. Contoh: D1234AB");
        }
        kendaraan.setNomorPolisi(plat);

        if (cariTransaksiAktif(plat) != null) {
            throw new IllegalStateException(
                    "Nomor polisi " + plat + " masih memiliki transaksi aktif.");
        }

        SlotParkir slot = cariSlotTersedia(kendaraan);
        if (slot == null) {
            throw new IllegalStateException("Area parkir "
                    + kendaraan.getJenisKendaraan() + " penuh.");
        }

        gunakanSlot(slot);
        urutanTransaksi++;
        TransaksiParkir transaksi = new TransaksiParkir(
                String.format("TRX%03d", urutanTransaksi), kendaraan, slot, waktuMasuk);
        daftarTransaksiAktif.add(transaksi);
        simpan();
        return transaksi;
    }

    public TransaksiParkir cariTransaksiAktif(String nomorPolisi) {
        String plat = normalisasiPlat(nomorPolisi);
        for (TransaksiParkir t : daftarTransaksiAktif) {
            if (t.getKendaraan().getNomorPolisi().equals(plat)) {
                return t;
            }
        }
        return null;
    }

    public TransaksiParkir catatKeluar(String nomorPolisi) {
        return catatKeluar(nomorPolisi, LocalDateTime.now());
    }

    public TransaksiParkir catatKeluar(String nomorPolisi, LocalDateTime waktuKeluar) {
        TransaksiParkir transaksi = cariTransaksiAktif(nomorPolisi);
        if (transaksi == null) {
            throw new IllegalStateException(
                    "Kendaraan tidak memiliki transaksi parkir aktif.");
        }

        // Sudah pernah dihitung (menunggu pembayaran): tampilkan lagi saja
        if (TransaksiParkir.STATUS_MENUNGGU_PEMBAYARAN
                .equals(transaksi.getStatusTransaksi())) {
            return transaksi;
        }

        transaksi.catatWaktuKeluar(waktuKeluar);
        long durasi = transaksi.hitungDurasiJam();
        transaksi.tetapkanTotalBiaya(
                layananTarif.hitungTarif(durasi, transaksi.getKendaraan()));

        urutanPembayaran++;
        pembayaranTertunda.put(transaksi.getNomorTransaksi(),
                new Pembayaran(String.format("PAY%03d", urutanPembayaran), transaksi));
        simpan();
        return transaksi;
    }

    // return true jika lunas; false jika uang kurang
    public boolean prosesPembayaran(String nomorTransaksi, long uangDiterima) {
        Pembayaran pembayaran = pembayaranTertunda.get(nomorTransaksi);
        if (pembayaran == null) {
            throw new IllegalStateException(
                    "Transaksi tidak ditemukan atau belum menunggu pembayaran.");
        }

        if (!pembayaran.prosesPembayaran(uangDiterima)) {
            return false;
        }

        bebaskanSlotSetelahPembayaran(pembayaran);
        TransaksiParkir transaksi = pembayaran.getTransaksiParkir();
        daftarTransaksiAktif.remove(transaksi);
        pembayaranTertunda.remove(nomorTransaksi);
        penyimpanan.tambahTransaksi(transaksi);
        simpan();
        return true;
    }

    public Pembayaran getPembayaran(String nomorTransaksi) {
        return pembayaranTertunda.get(nomorTransaksi);
    }

    // ================= DASHBOARD =================

    public int jumlahSlotTersedia(String jenis) {
        int n = 0;
        for (SlotParkir s : daftarSlotParkir) {
            if (s.getJenisKendaraan().equalsIgnoreCase(jenis) && s.isTersedia()) {
                n++;
            }
        }
        return n;
    }

    public int jumlahSlotTotal(String jenis) {
        int n = 0;
        for (SlotParkir s : daftarSlotParkir) {
            if (s.getJenisKendaraan().equalsIgnoreCase(jenis)) {
                n++;
            }
        }
        return n;
    }

    public List<TransaksiParkir> getRiwayat() {
        return penyimpanan.getDaftarTransaksi();
    }
    public List<TransaksiParkir> getDaftarTransaksiAktif() {
    return Collections.unmodifiableList(daftarTransaksiAktif);
    }
}
