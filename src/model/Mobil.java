
package model;

// Kelas untuk jenis kendaraan mobil
public class Mobil extends Kendaraan {

    public Mobil(String nomorPolisi) {
        super(nomorPolisi);
    }

    @Override
    public String getJenisKendaraan() {
        return "Mobil";
    }
}
