package storage;

import model.Kendaraan;
import model.Mobil;
import model.Motor;
import model.Pembayaran;
import model.SlotParkir;
import model.TransaksiParkir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Menyimpan dan memuat data parkir ke/dari file CSV.
 *
 * File yang dipakai (di dalam folder data):
 *  - transaksi.csv : semua transaksi (AKTIF, MENUNGGU_PEMBAYARAN, SELESAI)
 *  - slot.csv      : status ketersediaan setiap slot parkir
 */
public class PenyimpananParkir {

    private static final String FOLDER_DEFAULT = "data";
    private static final String HEADER_TRANSAKSI =
            "nomorTransaksi,jenisKendaraan,nomorPolisi,nomorSlot,"
            + "waktuMasuk,waktuKeluar,durasiJam,totalBiaya,status";
    private static final String HEADER_SLOT =
            "nomorSlot,jenisKendaraan,tersedia";

    private final Path fileTransaksi;
    private final Path fileSlot;

    // riwayat: transaksi berstatus SELESAI
    private final List<TransaksiParkir> daftarTransaksi = new ArrayList<>();

    public PenyimpananParkir() {
        this(FOLDER_DEFAULT);
    }

    public PenyimpananParkir(String folder) {
        if (folder == null || folder.trim().isEmpty()) {
            throw new IllegalArgumentException("Folder data tidak boleh kosong.");
        }
        Path dir = Paths.get(folder);
        this.fileTransaksi = dir.resolve("transaksi.csv");
        this.fileSlot = dir.resolve("slot.csv");
    }

    // ================= RIWAYAT (memori) =================

    public void tambahTransaksi(TransaksiParkir transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh kosong.");
        }
        daftarTransaksi.add(transaksi);
    }

    public List<TransaksiParkir> getDaftarTransaksi() {
        return Collections.unmodifiableList(daftarTransaksi);
    }

    public int jumlahTransaksi() {
        return daftarTransaksi.size();
    }

    // ================= SIMPAN =================

    /**
     * Menulis seluruh data ke CSV: riwayat + transaksi yang belum selesai,
     * serta status semua slot. Dipanggil setiap ada perubahan data.
     */
    public void simpanSemua(List<TransaksiParkir> transaksiAktif,
                            List<SlotParkir> daftarSlot) {
        List<String> barisTransaksi = new ArrayList<>();
        barisTransaksi.add(HEADER_TRANSAKSI);
        for (TransaksiParkir t : daftarTransaksi) {
            barisTransaksi.add(keBaris(t));
        }
        for (TransaksiParkir t : transaksiAktif) {
            barisTransaksi.add(keBaris(t));
        }

        List<String> barisSlot = new ArrayList<>();
        barisSlot.add(HEADER_SLOT);
        for (SlotParkir s : daftarSlot) {
            barisSlot.add(s.getNomorSlot() + "," + s.getJenisKendaraan()
                    + "," + s.isTersedia());
        }

        tulis(fileTransaksi, barisTransaksi);
        tulis(fileSlot, barisSlot);
    }

    private String keBaris(TransaksiParkir t) {
        return String.join(",",
                t.getNomorTransaksi(),
                t.getKendaraan().getJenisKendaraan(),
                t.getKendaraan().getNomorPolisi(),
                t.getSlotParkir().getNomorSlot(),
                t.getWaktuMasuk().toString(),
                t.getWaktuKeluar() == null ? "" : t.getWaktuKeluar().toString(),
                String.valueOf(t.getDurasiJam()),
                String.valueOf(t.getTotalBiaya()),
                t.getStatusTransaksi());
    }

    // tulis ke file sementara dulu, lalu ganti file asli (anti file rusak)
    private void tulis(Path tujuan, List<String> baris) {
        try {
            Path dir = tujuan.toAbsolutePath().getParent();
            Files.createDirectories(dir);
            Path sementara = dir.resolve(tujuan.getFileName() + ".tmp");
            Files.write(sementara, baris, StandardCharsets.UTF_8);
            Files.move(sementara, tujuan, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Gagal menyimpan data ke " + tujuan + ": " + e.getMessage(), e);
        }
    }

    // ================= MUAT =================

    /**
     * Memuat data dari CSV. Status slot langsung diterapkan ke daftarSlot,
     * transaksi SELESAI masuk ke riwayat, dan transaksi yang belum selesai
     * dikembalikan sebagai daftar.
     */
    public List<TransaksiParkir> muat(List<SlotParkir> daftarSlot) {
        daftarTransaksi.clear();
        List<TransaksiParkir> aktif = new ArrayList<>();

        muatSlot(daftarSlot);

        if (Files.exists(fileTransaksi)) {
            List<String> baris = baca(fileTransaksi);
            for (int i = 1; i < baris.size(); i++) { // baris 0 = header
                String isi = baris.get(i).trim();
                if (isi.isEmpty()) {
                    continue;
                }
                try {
                    TransaksiParkir t = keTransaksi(isi, daftarSlot);
                    if (TransaksiParkir.STATUS_SELESAI
                            .equals(t.getStatusTransaksi())) {
                        daftarTransaksi.add(t);
                    } else {
                        aktif.add(t);
                    }
                } catch (RuntimeException e) {
                    System.err.println("Baris transaksi.csv ke-" + (i + 1)
                            + " dilewati: " + e.getMessage());
                }
            }
        }

        // konsistensi: slot milik transaksi belum selesai pasti terisi
        for (TransaksiParkir t : aktif) {
            t.getSlotParkir().setTersedia(false);
        }
        return aktif;
    }

    private void muatSlot(List<SlotParkir> daftarSlot) {
        if (!Files.exists(fileSlot)) {
            return;
        }
        List<String> baris = baca(fileSlot);
        for (int i = 1; i < baris.size(); i++) {
            String[] k = baris.get(i).trim().split(",", -1);
            if (k.length < 3) {
                continue;
            }
            SlotParkir slot = cariSlot(daftarSlot, k[0]);
            if (slot != null) {
                slot.setTersedia(Boolean.parseBoolean(k[2]));
            }
        }
    }

    private TransaksiParkir keTransaksi(String baris, List<SlotParkir> daftarSlot) {
        String[] k = baris.split(",", -1);
        if (k.length != 9) {
            throw new IllegalArgumentException("jumlah kolom tidak sesuai");
        }

        Kendaraan kendaraan;
        if ("Motor".equalsIgnoreCase(k[1])) {
            kendaraan = new Motor(k[2]);
        } else if ("Mobil".equalsIgnoreCase(k[1])) {
            kendaraan = new Mobil(k[2]);
        } else {
            throw new IllegalArgumentException("jenis kendaraan tidak dikenal: " + k[1]);
        }

        SlotParkir slot = cariSlot(daftarSlot, k[3]);
        if (slot == null) {
            throw new IllegalArgumentException("slot tidak ditemukan: " + k[3]);
        }

        TransaksiParkir t = new TransaksiParkir(
                k[0], kendaraan, slot, LocalDateTime.parse(k[4]));

        String status = k[8];
        if (TransaksiParkir.STATUS_AKTIF.equals(status)) {
            return t;
        }
        if (!TransaksiParkir.STATUS_MENUNGGU_PEMBAYARAN.equals(status)
                && !TransaksiParkir.STATUS_SELESAI.equals(status)) {
            throw new IllegalArgumentException("status tidak dikenal: " + status);
        }

        // pulihkan lewat method publik milik model
        t.catatWaktuKeluar(LocalDateTime.parse(k[5]));
        t.hitungDurasiJam();
        long total = Long.parseLong(k[7]);
        t.tetapkanTotalBiaya(total);

        if (TransaksiParkir.STATUS_SELESAI.equals(status)) {
            // selesaikanTransaksi() hanya bisa lewat Pembayaran
            new Pembayaran("RESTORE", t).prosesPembayaran(total);
        }
        return t;
    }

    private SlotParkir cariSlot(List<SlotParkir> daftarSlot, String nomor) {
        for (SlotParkir s : daftarSlot) {
            if (s.getNomorSlot().equals(nomor)) {
                return s;
            }
        }
        return null;
    }

    private List<String> baca(Path file) {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Gagal membaca file " + file + ": " + e.getMessage(), e);
        }
    }
}
