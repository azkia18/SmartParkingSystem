package model;

import java.io.Serializable;

public class Motor extends Kendaraan implements Serializable {

    private static final long serialVersionUID = 1L;

    public Motor(String nomorPlat, String namaPemilik) {
        super(nomorPlat, namaPemilik);
    }

    @Override
    public String getJenisKendaraan() {
        return "Motor";
    }
}
