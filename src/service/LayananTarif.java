
package service;

// Kelas untuk menghitung tarif parkir
public class LayananTarif {

    // Menghitung tarif parkir progresif
    public long hitungTarif(long durasiJam,
            long tarifJamPertama,
            long tarifJamBerikutnya) {

        // Jika kendaraan parkir kurang dari atau sama dengan 0 jam
        if (durasiJam <= 0) {
            return 0;
        }

        // Menghitung tarif jam pertama
        long totalTarif = tarifJamPertama;

        // Menghitung tarif jam berikutnya
        if (durasiJam > 1) {
            totalTarif += (durasiJam - 1)
                    * tarifJamBerikutnya;
        }

        return totalTarif;
    }
}
