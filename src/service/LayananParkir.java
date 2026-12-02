package service;

import model.Kendaraan;
import model.SlotParkir;
import model.Pembayaran;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LayananParkir {

    private List<SlotParkir> daftarSlotParkir;

    public LayananParkir() {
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
    }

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
}