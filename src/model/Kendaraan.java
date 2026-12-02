package model;

public abstract class Kendaraan {
    private String nomorPlat;
    private String namaPemilik;

    public Kendaraan(String nomorPlat, String namaPemilik) {
        this.nomorPlat = nomorPlat;
        this.namaPemilik = namaPemilik;
    }

    public String getNomorPlat() {
        return nomorPlat;
    }

    public String getNamaPemilik() {
        return namaPemilik;
    }

    public void setNomorPlat(String nomorPlat) {
        this.nomorPlat = nomorPlat;
    }

    public void setNamaPemilik(String namaPemilik) {
        this.namaPemilik = namaPemilik;
    }

    public abstract String getJenisKendaraan();
}
