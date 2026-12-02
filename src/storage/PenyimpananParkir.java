package storage;

import model.TransaksiParkir;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PenyimpananParkir {

    private List<TransaksiParkir> daftarTransaksi;

    public PenyimpananParkir() {
        daftarTransaksi = new ArrayList<>();
    }

    public void tambahTransaksi(TransaksiParkir transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh kosong.");
        }
        daftarTransaksi.add(transaksi);
    }

    public List<TransaksiParkir> getDaftarTransaksi() {
        return Collections.unmodifiableList(daftarTransaksi);
    }

    public int jumlahTransaksi() {
        return daftarTransaksi.size();
    }
}