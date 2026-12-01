
package model;

// Kelas untuk jenis kendaraan motor
public class Motor extends Kendaraan {

    // Konstruktor
    public Motor(String nomorPlat, String namaPemilik) {
        super(nomorPlat, namaPemilik);
    }

    // Menampilkan jenis kendaraan
    @Override
    public String getJenisKendaraan() {
        return "Motor";
    }
}

