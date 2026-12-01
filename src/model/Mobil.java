package model;

// Kelas untuk jenis kendaraan mobil
public class Mobil extends Kendaraan {

    public Mobil(String nomorPlat, String namaPemilik) {
        super(nomorPlat, namaPemilik);
    }

    @Override
    public String getJenisKendaraan() {
        return "Mobil";
    }
}

