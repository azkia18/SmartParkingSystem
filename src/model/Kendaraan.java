
package model;

import java.io.Serializable;

public abstract class Kendaraan implements Serializable {

    private static final long serialVersionUID = 1L;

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
