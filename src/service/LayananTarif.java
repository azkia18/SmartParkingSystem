package service;

public class LayananTarif {

    public long hitungTarif(long durasiJam, long tarifJamPertama, long tarifJamBerikutnya) {
        if (durasiJam <= 0) {
            throw new IllegalArgumentException("Durasi parkir harus lebih dari 0.");
        }

        long totalTarif = tarifJamPertama;

        if (durasiJam > 1) {
            totalTarif += (durasiJam - 1)
                    * tarifJamBerikutnya;
        }

        return totalTarif;
    }
}