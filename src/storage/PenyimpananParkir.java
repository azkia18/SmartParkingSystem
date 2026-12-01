
package storage;

import model.TiketParkir;
import java.util.ArrayList;
import java.util.List;

// Kelas untuk menyimpan data parkir
public class PenyimpananParkir {

    private List<TiketParkir> daftarTiket;

    // Konstruktor
    public PenyimpananParkir() {
        daftarTiket = new ArrayList<>();
    }

    // Menambahkan tiket parkir
    public void tambahTiket(TiketParkir tiket) {
        daftarTiket.add(tiket);
    }

    // Mengambil seluruh data tiket
    public List<TiketParkir> getDaftarTiket() {
        return daftarTiket;
    }

    // Menghapus tiket parkir
    public void hapusTiket(TiketParkir tiket) {
        daftarTiket.remove(tiket);
    }

    // Menghitung jumlah tiket
    public int jumlahTiket() {
        return daftarTiket.size();
    }
}

