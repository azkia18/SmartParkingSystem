
package model;

// Kelas untuk jenis kendaraan motor
public class Motor extends Kendaraan {

    public Motor(String nomorPolisi) {
        super(nomorPolisi);
    }

    @Override
    public String getJenisKendaraan() {
        return "Motor";
    }
}
