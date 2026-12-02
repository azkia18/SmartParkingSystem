package model;

// Kelas untuk jenis kendaraan motor
public class Motor extends Kendaraan {
    public Motor(String nomorPlat, String namaPemilik) {
        super(nomorPlat, namaPemilik);
    }

    @Override
    public String getJenisKendaraan() {
        return "Motor";
    }
}

