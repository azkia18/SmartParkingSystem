package uji;

import model.Mobil;
import model.Motor;
import model.Pembayaran;
import model.TransaksiParkir;
import service.LayananParkir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * 10 skenario uji untuk LayananParkir (tanpa library tambahan).
 * Setiap skenario memakai folder CSV sementara, jadi folder "data" asli aman.
 *
 * Asumsi tarif (sesuai Motor/Mobil): jam pertama + (jam berikutnya x tarif berikutnya)
 *   Motor : 2.000 + 1.000 per jam berikutnya
 *   Mobil : 5.000 + 2.000 per jam berikutnya
 * Jika LayananTarif punya aturan lain (batas harian, dll.), sesuaikan angka di S4-S6.
 */
public class UjiSkenarioParkir {

    private interface Aksi {
        void jalankan() throws Exception;
    }

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 5, 8, 0);
    private static final List<Path> folderSementara = new ArrayList<>();
    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) {
        jalankan(1, "Catat masuk motor valid + normalisasi plat", UjiSkenarioParkir::s1);
        jalankan(2, "Validasi: plat tidak valid & keluar tanpa transaksi", UjiSkenarioParkir::s2);
        jalankan(3, "Plat yang masih aktif tidak boleh masuk dua kali", UjiSkenarioParkir::s3);
        jalankan(4, "Tarif jam pertama (motor & mobil)", UjiSkenarioParkir::s4);
        jalankan(5, "Tarif jam berikutnya (3 jam)", UjiSkenarioParkir::s5);
        jalankan(6, "Pembulatan durasi ke atas", UjiSkenarioParkir::s6);
        jalankan(7, "Uang kurang: transaksi tetap menunggu pembayaran", UjiSkenarioParkir::s7);
        jalankan(8, "Bayar lunas: kembalian, slot bebas, masuk riwayat", UjiSkenarioParkir::s8);
        jalankan(9, "Area parkir penuh & slot dipakai ulang", UjiSkenarioParkir::s9);
        jalankan(10, "Data tersimpan ke CSV dan pulih saat dibuka ulang", UjiSkenarioParkir::s10);

        bersihkan();
        System.out.println("\nHasil: " + lulus + " lulus, " + gagal + " gagal dari 10 skenario.");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    // ================= SKENARIO =================

    private static void s1() {
        LayananParkir l = layananBaru();
        TransaksiParkir t = l.catatMasuk(new Motor(" d 1234 ab "), T0);

        sama("nomor transaksi", "TRX001", t.getNomorTransaksi());
        sama("plat dinormalisasi", "D1234AB", t.getKendaraan().getNomorPolisi());
        sama("slot pertama motor", "M01", t.getSlotParkir().getNomorSlot());
        sama("status", TransaksiParkir.STATUS_AKTIF, t.getStatusTransaksi());
        benar("slot terisi", !t.getSlotParkir().isTersedia());
        sama("slot motor tersedia", 9, l.jumlahSlotTersedia("Motor"));
        sama("slot mobil tersedia", 5, l.jumlahSlotTersedia("Mobil"));
    }

    private static void s2() {
        LayananParkir l = layananBaru();
        for (String plat : new String[]{"", "1234ABC", "DABC123", "ABC1234", "D12345AB"}) {
            lempar(IllegalArgumentException.class, "plat '" + plat + "'",
                    () -> l.catatMasuk(new Motor(plat), T0));
        }
        sama("tidak ada slot terpakai", 10, l.jumlahSlotTersedia("Motor"));

        lempar(IllegalStateException.class, "keluar tanpa transaksi",
                () -> l.catatKeluar("B9999", T0));
    }

    private static void s3() {
        LayananParkir l = layananBaru();
        l.catatMasuk(new Motor("B1234"), T0);

        lempar(IllegalStateException.class, "plat sama (motor)",
                () -> l.catatMasuk(new Motor("b 1234"), T0));
        lempar(IllegalStateException.class, "plat sama (jenis lain)",
                () -> l.catatMasuk(new Mobil("B1234"), T0));
        sama("hanya satu slot terpakai", 9, l.jumlahSlotTersedia("Motor"));
        sama("slot mobil tidak terpakai", 5, l.jumlahSlotTersedia("Mobil"));
    }

    private static void s4() {
        LayananParkir l = layananBaru();
        l.catatMasuk(new Motor("B1111"), T0);
        l.catatMasuk(new Mobil("D2222"), T0);

        TransaksiParkir motor = l.catatKeluar("B1111", T0.plusMinutes(30));
        sama("durasi motor", 1L, motor.getDurasiJam());
        sama("biaya motor 30 menit", 2000L, motor.getTotalBiaya());

        TransaksiParkir mobil = l.catatKeluar("D2222", T0.plusMinutes(30));
        sama("durasi mobil", 1L, mobil.getDurasiJam());
        sama("biaya mobil 30 menit", 5000L, mobil.getTotalBiaya());
    }

    private static void s5() {
        LayananParkir l = layananBaru();
        l.catatMasuk(new Motor("B3333"), T0);
        l.catatMasuk(new Mobil("D4444"), T0);

        TransaksiParkir motor = l.catatKeluar("B3333", T0.plusHours(3));
        sama("durasi motor", 3L, motor.getDurasiJam());
        sama("biaya motor 3 jam (2000+2x1000)", 4000L, motor.getTotalBiaya());

        TransaksiParkir mobil = l.catatKeluar("D4444", T0.plusHours(3));
        sama("durasi mobil", 3L, mobil.getDurasiJam());
        sama("biaya mobil 3 jam (5000+2x2000)", 9000L, mobil.getTotalBiaya());
    }

    private static void s6() {
        LayananParkir l = layananBaru();
        l.catatMasuk(new Motor("B5001"), T0);
        l.catatMasuk(new Motor("B5002"), T0);
        l.catatMasuk(new Mobil("D5003"), T0);

        TransaksiParkir a = l.catatKeluar("B5001", T0.plusHours(1));
        sama("tepat 1 jam -> 1 jam", 1L, a.getDurasiJam());
        sama("biaya tepat 1 jam", 2000L, a.getTotalBiaya());

        TransaksiParkir b = l.catatKeluar("B5002", T0.plusMinutes(61));
        sama("1 jam 1 menit -> 2 jam", 2L, b.getDurasiJam());
        sama("biaya 2 jam motor", 3000L, b.getTotalBiaya());

        TransaksiParkir c = l.catatKeluar("D5003", T0.plusMinutes(121));
        sama("2 jam 1 menit -> 3 jam", 3L, c.getDurasiJam());
        sama("biaya 3 jam mobil", 9000L, c.getTotalBiaya());
    }

    private static void s7() {
        LayananParkir l = layananBaru();
        l.catatMasuk(new Motor("B7777"), T0);
        TransaksiParkir t = l.catatKeluar("B7777", T0.plusHours(2)); // biaya 3000

        benar("uang kurang ditolak", !l.prosesPembayaran(t.getNomorTransaksi(), 2000));
        sama("status", TransaksiParkir.STATUS_MENUNGGU_PEMBAYARAN, t.getStatusTransaksi());
        benar("slot masih terisi", !t.getSlotParkir().isTersedia());
        sama("riwayat masih kosong", 0, l.getRiwayat().size());
        benar("pembayaran masih tertunda", l.getPembayaran(t.getNomorTransaksi()) != null);

        TransaksiParkir ulang = l.catatKeluar("B7777", T0.plusHours(5));
        benar("keluar ulang mengembalikan transaksi yang sama", ulang == t);
        sama("biaya tidak berubah", 3000L, ulang.getTotalBiaya());
    }

    private static void s8() {
        LayananParkir l = layananBaru();
        l.catatMasuk(new Motor("B8888"), T0);
        TransaksiParkir t = l.catatKeluar("B8888", T0.plusHours(2)); // biaya 3000
        Pembayaran p = l.getPembayaran(t.getNomorTransaksi());

        benar("pembayaran lunas", l.prosesPembayaran(t.getNomorTransaksi(), 5000));
        sama("kembalian", 2000L, p.getKembalian());
        sama("status", TransaksiParkir.STATUS_SELESAI, t.getStatusTransaksi());
        benar("slot dibebaskan", t.getSlotParkir().isTersedia());
        sama("riwayat bertambah", 1, l.getRiwayat().size());
        sama("transaksi aktif kosong", 0, l.getDaftarTransaksiAktif().size());
        benar("pembayaran tertunda dihapus", l.getPembayaran(t.getNomorTransaksi()) == null);

        lempar(IllegalStateException.class, "bayar transaksi yang sudah lunas",
                () -> l.prosesPembayaran(t.getNomorTransaksi(), 5000));

        TransaksiParkir baru = l.catatMasuk(new Motor("B8889"), T0.plusHours(3));
        sama("slot M01 dipakai ulang", "M01", baru.getSlotParkir().getNomorSlot());
    }

    private static void s9() {
        LayananParkir l = layananBaru();
        for (int i = 1; i <= 10; i++) {
            l.catatMasuk(new Motor("B" + (1000 + i)), T0);
        }
        sama("slot motor habis", 0, l.jumlahSlotTersedia("Motor"));

        String pesan = lempar(IllegalStateException.class, "motor ke-11",
                () -> l.catatMasuk(new Motor("B1011"), T0));
        benar("pesan menyebut penuh", pesan != null && pesan.contains("penuh"));

        TransaksiParkir mobil = l.catatMasuk(new Mobil("D5000"), T0);
        sama("mobil tetap bisa masuk (slot terpisah)", "C01", mobil.getSlotParkir().getNomorSlot());

        // satu motor keluar & bayar -> slot dipakai ulang
        l.catatKeluar("B1001", T0.plusHours(1));
        TransaksiParkir bayar = l.cariTransaksiAktif("B1001");
        benar("bayar motor pertama", l.prosesPembayaran(bayar.getNomorTransaksi(), 2000));
        TransaksiParkir ke11 = l.catatMasuk(new Motor("B1011"), T0.plusHours(1));
        sama("motor ke-11 mendapat slot yang dibebaskan", "M01", ke11.getSlotParkir().getNomorSlot());
    }

    private static void s10() {
        Path folder = folderBaru();
        LayananParkir a = new LayananParkir(folder.toString());

        a.catatMasuk(new Motor("B1001"), T0);          // TRX001 -> M01
        a.catatMasuk(new Mobil("D2002"), T0);          // TRX002 -> C01
        a.catatMasuk(new Motor("B3003"), T0);          // TRX003 -> M02

        TransaksiParkir t1 = a.catatKeluar("B1001", T0.plusHours(2)); // 3000
        benar("TRX001 lunas", a.prosesPembayaran(t1.getNomorTransaksi(), 5000));
        a.catatKeluar("B3003", T0.plusHours(1));       // TRX003 menunggu pembayaran (2000)

        // "restart" aplikasi: layanan baru membaca folder yang sama
        LayananParkir b = new LayananParkir(folder.toString());

        sama("riwayat pulih", 1, b.getRiwayat().size());
        TransaksiParkir riwayat = b.getRiwayat().get(0);
        sama("nomor riwayat", "TRX001", riwayat.getNomorTransaksi());
        sama("status riwayat", TransaksiParkir.STATUS_SELESAI, riwayat.getStatusTransaksi());
        sama("total riwayat", 3000L, riwayat.getTotalBiaya());
        sama("transaksi aktif pulih", 2, b.getDaftarTransaksiAktif().size());

        benar("M01 sudah bebas", b.getDaftarSlotParkir().get(0).isTersedia());
        benar("M02 masih terisi", !b.getDaftarSlotParkir().get(1).isTersedia());
        benar("C01 masih terisi", !b.getDaftarSlotParkir().get(10).isTersedia());

        TransaksiParkir menunggu = b.cariTransaksiAktif("B3003");
        sama("status menunggu pulih", TransaksiParkir.STATUS_MENUNGGU_PEMBAYARAN,
                menunggu.getStatusTransaksi());
        benar("pembayaran tertunda disiapkan ulang", b.getPembayaran("TRX003") != null);
        benar("TRX003 bisa dilunasi setelah restart", b.prosesPembayaran("TRX003", 2000));

        TransaksiParkir baru = b.catatMasuk(new Motor("B4004"), T0.plusHours(3));
        sama("nomor transaksi melanjutkan urutan", "TRX004", baru.getNomorTransaksi());
    }

    // ================= ALAT BANTU UJI =================

    private static void jalankan(int nomor, String nama, Runnable skenario) {
        try {
            skenario.run();
            lulus++;
            System.out.println("[PASS] S" + nomor + " - " + nama);
        } catch (Throwable e) {
            gagal++;
            System.out.println("[FAIL] S" + nomor + " - " + nama);
            System.out.println("       -> " + e);
        }
    }

    private static Path folderBaru() {
        try {
            Path p = Files.createTempDirectory("uji_parkir_");
            folderSementara.add(p);
            return p;
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membuat folder uji", e);
        }
    }

    private static LayananParkir layananBaru() {
        return new LayananParkir(folderBaru().toString());
    }

    private static void bersihkan() {
        for (Path p : folderSementara) {
            try (Stream<Path> s = Files.walk(p)) {
                s.sorted(Comparator.reverseOrder()).forEach(x -> x.toFile().delete());
            } catch (IOException e) {
                // abaikan: hanya pembersihan file sementara
            }
        }
    }

    private static void sama(String keterangan, Object harapan, Object aktual) {
        if (!Objects.equals(harapan, aktual)) {
            throw new AssertionError(keterangan + ": harapan <" + harapan
                    + "> tetapi aktual <" + aktual + ">");
        }
    }

    private static void benar(String keterangan, boolean kondisi) {
        if (!kondisi) {
            throw new AssertionError(keterangan + ": kondisi tidak terpenuhi");
        }
    }

    // memastikan aksi melempar exception bertipe tertentu; mengembalikan pesannya
    private static String lempar(Class<? extends Throwable> tipe, String keterangan, Aksi aksi) {
        try {
            aksi.jalankan();
        } catch (Throwable e) {
            if (tipe.isInstance(e)) {
                return e.getMessage();
            }
            throw new AssertionError(keterangan + ": harusnya " + tipe.getSimpleName()
                    + " tetapi muncul " + e);
        }
        throw new AssertionError(keterangan + ": harusnya melempar " + tipe.getSimpleName());
    }
}
