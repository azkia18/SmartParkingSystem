package app;

import model.*;
import service.*;
import java.time.LocalDateTime;
import storage.PenyimpananParkir;

public class PengujianParkir {

    public static void main(String[] args) {

        System.out.println("=== PENGUJIAN SMART PARKING ===");

        // 1. Pengujian pencarian slot
        LayananParkir layanan = new LayananParkir();

        Motor motor = new Motor("D1234ABC");
        Mobil mobil = new Mobil("D5678XYZ");

        SlotParkir slotMotor = layanan.cariSlotTersedia(motor);
        SlotParkir slotMobil = layanan.cariSlotTersedia(mobil);

        System.out.println("1. Slot motor: "
                + slotMotor.getNomorSlot());

        System.out.println("2. Slot mobil: "
                + slotMobil.getNomorSlot());

        // 2. Pengujian kapasitas
        System.out.println("3. Jumlah slot motor: "
                + layanan.jumlahSlotMotor());

        System.out.println("4. Jumlah slot mobil: "
                + layanan.jumlahSlotMobil());

        // 3. Pengujian tarif
        LayananTarif tarif = new LayananTarif();

        long biayaMotor = tarif.hitungTarif(3, 2000, 1000);
        long biayaMobil = tarif.hitungTarif(3, 5000, 2000);

        System.out.println("5. Tarif motor 3 jam: Rp"
                + biayaMotor);

        System.out.println("6. Tarif mobil 3 jam: Rp"
                + biayaMobil);

        // 4. Pengujian transaksi
        TransaksiParkir transaksi = new TransaksiParkir(
                "TRX001", motor, slotMotor
        );

        transaksi.catatWaktuKeluar();
        long durasi = transaksi.hitungDurasiJam();

        System.out.println("7. Durasi transaksi: "
                + durasi + " jam");

        // Menggunakan tarif sesuai durasi transaksi
        long totalBiaya = tarif.hitungTarif(
                durasi, 2000, 1000
        );

        transaksi.tetapkanTotalBiaya(totalBiaya);

        // 5. Pengujian pembayaran
        Pembayaran pembayaran = new Pembayaran(
                "PAY001", transaksi
        );

        boolean pembayaranKurang =
                pembayaran.prosesPembayaran(1000);

        System.out.println("8. Pembayaran kurang berhasil? "
                + pembayaranKurang);
        
        System.out.println("Status setelah pembayaran kurang: "
                + transaksi.getStatusTransaksi());

        boolean pembayaranCukup =
                pembayaran.prosesPembayaran(5000);

        System.out.println("9. Pembayaran cukup berhasil? "
                + pembayaranCukup);
        
        System.out.println("Status setelah pembayaran cukup: "
                + transaksi.getStatusTransaksi());

        System.out.println("10. Kembalian: Rp"
                + pembayaran.getKembalian());
                
        // 6. Pengujian pembulatan durasi parkir
        System.out.println("\n=== PENGUJIAN PEMBULATAN DURASI ===");

        LocalDateTime waktuMasuk = LocalDateTime.of(
                2026, 12, 2, 8, 0
        );

        // Skenario 1: 1 jam 10 menit
        TransaksiParkir tes1 = new TransaksiParkir("TES001", motor, slotMotor, waktuMasuk);
        tes1.catatWaktuKeluar(waktuMasuk.plusMinutes(70));
        System.out.println("1 jam 10 menit = " + tes1.hitungDurasiJam() + " jam");

        // Skenario 2: 2 jam 30 menit
        TransaksiParkir tes2 = new TransaksiParkir("TES002", motor, slotMotor, waktuMasuk);
        tes2.catatWaktuKeluar(waktuMasuk.plusMinutes(150));
        System.out.println("2 jam 30 menit = " + tes2.hitungDurasiJam() + " jam");

        // Skenario 3: tepat 3 jam
        TransaksiParkir tes3 = new TransaksiParkir("TES003", motor, slotMotor, waktuMasuk);
        tes3.catatWaktuKeluar(waktuMasuk.plusHours(3));
        System.out.println("Tepat 3 jam = " + tes3.hitungDurasiJam() + " jam");

        // Skenario 4: 3 jam 1 menit
        TransaksiParkir tes4 = new TransaksiParkir("TES004", motor, slotMotor, waktuMasuk);
        tes4.catatWaktuKeluar(waktuMasuk.plusMinutes(181));
        System.out.println("3 jam 1 menit = " + tes4.hitungDurasiJam() + " jam");
        
        // 7. Pengujian pengelolaan status slot parkir
        System.out.println("\n=== PENGUJIAN STATUS SLOT ===");

        // Membuat kendaraan dan slot untuk pengujian
        Motor motorTes = new Motor("D9999ABC"
        );

        SlotParkir slotTes = layanan.cariSlotTersedia(motorTes);

        // Memastikan slot tersedia sebelum digunakan
        System.out.println("1. Slot tersedia sebelum masuk: " + slotTes.isTersedia());

        // Kendaraan masuk dan menggunakan slot
        layanan.gunakanSlot(slotTes);

        System.out.println("2. Slot tersedia setelah kendaraan masuk: " + slotTes.isTersedia());

        // Membuat transaksi parkir
        TransaksiParkir transaksiTes = new TransaksiParkir("TRX002", motorTes, slotTes);

        // Mengatur waktu keluar dan biaya transaksi
        transaksiTes.catatWaktuKeluar();
        transaksiTes.hitungDurasiJam();
        transaksiTes.tetapkanTotalBiaya(2000);

        // Membuat pembayaran
        Pembayaran pembayaranTes = new Pembayaran(
                "PAY002", transaksiTes
        );

        // Mencoba membebaskan slot sebelum pembayaran
        try {
            layanan.bebaskanSlotSetelahPembayaran(pembayaranTes);
            System.out.println("3. Slot berhasil dibebaskan sebelum bayar.");
        }
        catch (IllegalStateException e) {
            System.out.println("3. Slot tidak dibebaskan sebelum bayar.");
        }

        // Melakukan pembayaran yang cukup
        pembayaranTes.prosesPembayaran(5000);

        // Membebaskan slot setelah pembayaran berhasil
        layanan.bebaskanSlotSetelahPembayaran(pembayaranTes);

        System.out.println("4. Status pembayaran berhasil: " + pembayaranTes.isStatusPembayaran());

        System.out.println("5. Slot tersedia setelah pembayaran: " + slotTes.isTersedia());
        
        // 8. Pengujian kapasitas parkir penuh
        System.out.println("\n=== PENGUJIAN KAPASITAS PENUH ===");

        // Mengisi seluruh slot motor yang masih tersedia
        int motorMasuk = 0;
        for (int i = 1; i <= 10; i++) {
            Motor motorBaru = new Motor("MTR" + i);
            SlotParkir slot = layanan.cariSlotTersedia(motorBaru);
            if (slot != null) {
                layanan.gunakanSlot(slot);
                motorMasuk++;
            }
        }
        System.out.println("Jumlah motor berhasil masuk: " + motorMasuk);

        // Mencoba memasukkan motor ke-11
        Motor motorKe11 = new Motor("MTR11");
        SlotParkir slotMotorTambahan = layanan.cariSlotTersedia(motorKe11);
        System.out.println("Motor ke-11 mendapatkan slot: " + (slotMotorTambahan != null));

        // Mengisi seluruh slot mobil yang masih tersedia
        int mobilMasuk = 0;
        for (int i = 1; i <= 5; i++) {
            Mobil mobilBaru = new Mobil("MBL" + i);
            SlotParkir slot = layanan.cariSlotTersedia(mobilBaru);
            if (slot != null) {
                layanan.gunakanSlot(slot);
                mobilMasuk++;
            }
        }
        System.out.println("Jumlah mobil berhasil masuk: " + mobilMasuk);

        // Mencoba memasukkan mobil ke-6
        Mobil mobilKe6 = new Mobil("MBL6");
        SlotParkir slotMobilTambahan = layanan.cariSlotTersedia(mobilKe6);
        System.out.println("Mobil ke-6 mendapatkan slot: " + (slotMobilTambahan != null));
        
        // 9. Pengujian penyimpanan riwayat transaksi
        System.out.println("\n=== PENGUJIAN RIWAYAT TRANSAKSI ===");

        PenyimpananParkir penyimpanan = new PenyimpananParkir();

        // Menyimpan transaksi yang sudah selesai
        penyimpanan.tambahTransaksi(transaksi);
        penyimpanan.tambahTransaksi(transaksiTes);
        System.out.println("Jumlah transaksi tersimpan: " + penyimpanan.jumlahTransaksi());

        System.out.println("Nomor transaksi pertama: " + penyimpanan.getDaftarTransaksi()
                .get(0).getNomorTransaksi());

        System.out.println("Nomor transaksi kedua: " + penyimpanan.getDaftarTransaksi()
                .get(1).getNomorTransaksi());
        
        // 10. Pengujian pembayaran ganda
        System.out.println("\n=== PENGUJIAN PEMBAYARAN GANDA ===");

        try {
            pembayaran.prosesPembayaran(5000);
            System.out.println("Pembayaran kedua berhasil.");
        }
        catch (IllegalStateException e) {
            System.out.println("Pembayaran kedua ditolak.");
        }
        System.out.println("Status pembayaran tetap berhasil: " + pembayaran.isStatusPembayaran());
        System.out.println("Kembalian tetap: Rp" + pembayaran.getKembalian());
        
        System.out.println("=== PENGUJIAN SELESAI ===");
    }
}