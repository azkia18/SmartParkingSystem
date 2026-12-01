
package model;

// Kelas untuk menyimpan data tempat parkir
public class TempatParkir {

    private String nomorTempat;
    private String jenisKendaraan;
    private boolean tersedia;

    // Konstruktor
    public TempatParkir(String nomorTempat, String jenisKendaraan) {
        this.nomorTempat = nomorTempat;
        this.jenisKendaraan = jenisKendaraan;
        this.tersedia = true;
    }

    // Mengambil nomor tempat parkir
    public String getNomorTempat() {
        return nomorTempat;
    }

    // Mengambil jenis kendaraan
    public String getJenisKendaraan() {
        return jenisKendaraan;
    }

    // Mengecek ketersediaan tempat parkir
    public boolean isTersedia() {
        return tersedia;
    }

    // Mengubah status ketersediaan
    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }
}

