package model;

public class Mobil extends Kendaraan {

    public Mobil(String nomorPolisi) {
        super(nomorPolisi);
    }

    @Override
    public String getJenisKendaraan() {
        return "Mobil";
    }

    @Override
    public long getTarifJamPertama() {
        return 5000;
    }

    @Override
    public long getTarifJamBerikutnya() {
        return 2000;
    }
}
