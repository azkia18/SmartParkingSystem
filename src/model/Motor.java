package model;

public class Motor extends Kendaraan {

    public Motor(String nomorPolisi) {
        super(nomorPolisi);
    }

    @Override
    public String getJenisKendaraan() {
        return "Motor";
    }

    @Override
    public long getTarifJamPertama() {
        return 2000;
    }

    @Override
    public long getTarifJamBerikutnya() {
        return 1000;
    }
}
