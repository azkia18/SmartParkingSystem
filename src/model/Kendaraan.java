
package model;

// Kelas induk untuk semua jenis kendaraan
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

    public abstract String getJenisKendaraan();
}
