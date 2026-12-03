
package storage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import model.TiketParkir;

public class PenyimpananParkir {

    private List<TiketParkir> daftarTiket;
    private final String lokasiFile = "data/riwayat-parkir.dat";

    public PenyimpananParkir() {
        daftarTiket = muatData();
    }

    @SuppressWarnings("unchecked")
    private List<TiketParkir> muatData() {
        File file = new File(lokasiFile);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream input =
                     new ObjectInputStream(new FileInputStream(file))) {

            return (List<TiketParkir>) input.readObject();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Gagal memuat data: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void simpanData() {
        File file = new File(lokasiFile);

        File folder = file.getParentFile();
        if (folder != null && !folder.exists()) {
            folder.mkdirs();
        }

        try (ObjectOutputStream output =
                     new ObjectOutputStream(new FileOutputStream(file))) {

            output.writeObject(daftarTiket);

        } catch (IOException e) {
            System.out.println("Gagal menyimpan data: " + e.getMessage());
        }
    }

    public void tambahTiket(TiketParkir tiket) {
        daftarTiket.add(tiket);
        simpanData();
    }

    public List<TiketParkir> getDaftarTiket() {
        return daftarTiket;
    }

    public void hapusTiket(TiketParkir tiket) {
        daftarTiket.remove(tiket);
        simpanData();
    }

    public int jumlahTiket() {
        return daftarTiket.size();
    }
}
