package model;

public class SlotParkir {
    private String nomorSlot;
    private String jenisKendaraan;
    private boolean tersedia;

    public SlotParkir(String nomorSlot, String jenisKendaraan) {
        this.nomorSlot = nomorSlot;
        this.jenisKendaraan = jenisKendaraan;
        this.tersedia = true;
    }

    public String getNomorSlot() {
        return nomorSlot;
    }

    public String getJenisKendaraan() {
        return jenisKendaraan;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }
}
