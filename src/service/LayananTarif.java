package service;

import model.Kendaraan;

public class LayananTarif {

    public long hitungTarif(long durasiJam, long tarifJamPertama, long tarifJamBerikutnya) {
        if (durasiJam <= 0) {
            throw new IllegalArgumentException("Durasi parkir harus lebih dari 0.");
        }

        long totalTarif = tarifJamPertama;

        if (durasiJam > 1) {
            totalTarif += (durasiJam - 1) * tarifJamBerikutnya;
        }

        return totalTarif;
    }

    // Overload: tarif diambil dari objek kendaraan (polymorphism)
    public long hitungTarif(long durasiJam, Kendaraan kendaraan) {
        if (kendaraan == null) {
            throw new IllegalArgumentException("Kendaraan tidak boleh kosong.");
        }
        return hitungTarif(durasiJam,
                kendaraan.getTarifJamPertama(),
                kendaraan.getTarifJamBerikutnya());
    }
}
