
package service;

public class LayananTarif {

    public long hitungTarif(long durasiJam,
                            long tarifJamPertama,
                            long tarifJamBerikutnya) {

        // Durasi parkir minimal dihitung 1 jam.
        if (durasiJam < 1) {
            durasiJam = 1;
        }

        long totalTarif = tarifJamPertama;

        if (durasiJam > 1) {
            totalTarif += (durasiJam - 1) * tarifJamBerikutnya;
        }

        return totalTarif;
    }
}
