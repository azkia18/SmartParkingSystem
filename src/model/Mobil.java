package model;

import java.io.Serializable;

public class Mobil extends Kendaraan implements Serializable {

    private static final long serialVersionUID = 1L;

    public Mobil(String nomorPlat, String namaPemilik) {
        super(nomorPlat, namaPemilik);
    }

    @Override
    public String getJenisKendaraan() {
        return "Mobil";
    }
}