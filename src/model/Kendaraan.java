package model;

public abstract class Kendaraan {

    private String nomorPolisi;

    public Kendaraan(String nomorPolisi) {
        this.nomorPolisi = nomorPolisi;
    }

    public String getNomorPolisi() {
        return nomorPolisi;
    }

    public void setNomorPolisi(String nomorPolisi) {
        this.nomorPolisi = nomorPolisi;
    }

    public abstract String getJenisKendaraan();

    // Polymorphism: setiap jenis kendaraan punya tarif sendiri
    public abstract long getTarifJamPertama();

    public abstract long getTarifJamBerikutnya();
}
