
package service;

import model.Kendaraan;
import model.TempatParkir;
import java.util.ArrayList;
import java.util.List;

// Kelas untuk mengelola layanan parkir
public class LayananParkir {

    private List<TempatParkir> daftarTempatParkir;

    // Konstruktor
    public LayananParkir() {
        daftarTempatParkir = new ArrayList<>();
    }

    // Menambahkan tempat parkir
    public void tambahTempatParkir(TempatParkir tempat) {
        daftarTempatParkir.add(tempat);
    }

    // Mencari tempat parkir yang tersedia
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

    // Mengambil seluruh daftar tempat parkir
    public List<TempatParkir> getDaftarTempatParkir() {
        return daftarTempatParkir;
    }
}

