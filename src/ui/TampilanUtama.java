
package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

import model.Kendaraan;
import model.Mobil;
import model.Motor;
import model.TiketParkir;
import model.TempatParkir;
import service.LayananParkir;

public class TampilanUtama extends JFrame {

    private LayananParkir layananParkir;

    private JTextField inputPlat;
    private JTextField inputPemilik;
    private JTextField inputUang;

    private JComboBox<String> pilihanJenis;
    private JComboBox<TiketParkir> pilihanTiket;

    private JLabel labelTotal;
    private DefaultTableModel modelTabel;

    private final DateTimeFormatter formatTanggal =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public TampilanUtama() {

        layananParkir = new LayananParkir();

        // Membuat slot parkir motor dan mobil
        for (int i = 1; i <= 10; i++) {
            layananParkir.tambahTempatParkir(
                    new TempatParkir("M-" + i, "Motor"));

            layananParkir.tambahTempatParkir(
                    new TempatParkir("A-" + i, "Mobil"));
        }

        // Memulihkan tiket yang belum dibayar

        setTitle("Smart Parking Management System");
        setSize(900, 600);
        setMinimumSize(new Dimension(750, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tab = new JTabbedPane();

        tab.addTab("Kendaraan Masuk", buatPanelMasuk());
        tab.addTab("Pembayaran", buatPanelPembayaran());
        tab.addTab("Riwayat Parkir", buatPanelRiwayat());

        add(tab);

        perbaruiPilihanTiket();
        perbaruiRiwayat();
    }

    // ================= KENDARAAN MASUK =================

    private JPanel buatPanelMasuk() {

        JPanel panel = new JPanel(new GridLayout(5, 2, 12, 18));

        panel.setBorder(
                BorderFactory.createEmptyBorder(35, 55, 35, 55));

        JLabel judul = new JLabel("FORM KENDARAAN MASUK");
        judul.setFont(new Font("Arial", Font.BOLD, 22));

        inputPlat = new JTextField();
        inputPemilik = new JTextField();

        pilihanJenis = new JComboBox<>(
                new String[]{"Motor", "Mobil"});

        JButton tombolMasuk =
                new JButton("Simpan Kendaraan Masuk");

        panel.add(judul);
        panel.add(new JLabel(""));

        panel.add(new JLabel("Nomor Plat:"));
        panel.add(inputPlat);

        panel.add(new JLabel("Nama Pemilik:"));
        panel.add(inputPemilik);

        panel.add(new JLabel("Jenis Kendaraan:"));
        panel.add(pilihanJenis);

        panel.add(new JLabel(""));
        panel.add(tombolMasuk);

        tombolMasuk.addActionListener(e -> kendaraanMasuk());

        return panel;
    }

    private void kendaraanMasuk() {

        String plat = inputPlat.getText().trim().toUpperCase();
        String pemilik = inputPemilik.getText().trim();

        String jenis = pilihanJenis.getSelectedItem().toString();

        if (plat.isEmpty() || pemilik.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Nomor plat dan nama pemilik wajib diisi.");

            return;
        }

        Kendaraan kendaraan;

        if (jenis.equals("Motor")) {
            kendaraan = new Motor(plat, pemilik);
        } else {
            kendaraan = new Mobil(plat, pemilik);
        }

        String nomorTiket =
                "TKT-" + System.currentTimeMillis();

        TiketParkir tiket =
                layananParkir.kendaraanMasuk(
                        kendaraan, nomorTiket);

        if (tiket == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Slot parkir untuk kendaraan ini sudah penuh.");

            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Kendaraan berhasil masuk!\n"
                + "Nomor tiket: " + tiket.getNomorTiket()
                + "\nNomor slot: "
                + tiket.getTempatParkir().getNomorTempat());

        inputPlat.setText("");
        inputPemilik.setText("");

        perbaruiPilihanTiket();
        perbaruiRiwayat();
    }

    // ================= PEMBAYARAN =================

    private JPanel buatPanelPembayaran() {

        JPanel panel = new JPanel(new GridLayout(5, 2, 12, 18));

        panel.setBorder(
                BorderFactory.createEmptyBorder(35, 55, 35, 55));

        JLabel judul = new JLabel("PEMBAYARAN PARKIR");
        judul.setFont(new Font("Arial", Font.BOLD, 22));

        pilihanTiket = new JComboBox<>();

        inputUang = new JTextField();

        labelTotal = new JLabel("Total: -");

        JButton tombolHitung =
                new JButton("Hitung Tarif");

        JButton tombolBayar =
                new JButton("Bayar Parkir");

        panel.add(judul);
        panel.add(new JLabel(""));

        panel.add(new JLabel("Pilih Tiket:"));
        panel.add(pilihanTiket);

        panel.add(new JLabel("Uang Dibayar (Rp):"));
        panel.add(inputUang);

        panel.add(tombolHitung);
        panel.add(labelTotal);

        panel.add(new JLabel(""));
        panel.add(tombolBayar);

        pilihanTiket.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index,
                        isSelected, cellHasFocus);

                if (value instanceof TiketParkir) {

                    TiketParkir tiket = (TiketParkir) value;

                    setText(
                            tiket.getNomorTiket()
                            + " - "
                            + tiket.getKendaraan().getNomorPlat()
                            + " - "
                            + tiket.getTempatParkir().getNomorTempat());
                }

                return this;
            }
        });

        tombolHitung.addActionListener(
                e -> hitungPembayaran());

        tombolBayar.addActionListener(
                e -> bayarParkir());

        return panel;
    }

    private void hitungPembayaran() {

        TiketParkir tiket =
                (TiketParkir) pilihanTiket.getSelectedItem();

        if (tiket == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Belum ada kendaraan yang perlu dibayar.");

            return;
        }

        long total = layananParkir.hitungTarif(tiket);

        labelTotal.setText("Total: Rp" + total);
    }

    private void bayarParkir() {

        TiketParkir tiket =
                (TiketParkir) pilihanTiket.getSelectedItem();

        if (tiket == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih tiket terlebih dahulu.");

            return;
        }

        // Menerima angka dengan atau tanpa titik dan koma
        String nominal = inputUang.getText()
                .trim()
                .replaceAll("[^0-9]", "");

        if (nominal.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan nominal pembayaran dalam angka.");

            return;
        }

        try {

            long uang = Long.parseLong(nominal);

            long total = layananParkir.hitungTarif(tiket);

            if (uang < total) {

                JOptionPane.showMessageDialog(
                        this,
                        "Uang pembayaran kurang!\n"
                        + "Total yang harus dibayar: Rp" + total);

                return;
            }

            long kembalian =
                    layananParkir.prosesPembayaran(tiket, uang);

            if (kembalian < 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Pembayaran gagal.");

                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Pembayaran berhasil!\n"
                    + "Total: Rp" + total
                    + "\nKembalian: Rp" + kembalian
                    + "\nSlot parkir tersedia kembali.");

            inputUang.setText("");
            labelTotal.setText("Total: -");

            perbaruiPilihanTiket();
            perbaruiRiwayat();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Nominal terlalu besar atau tidak valid.");
        }
    }

    // ================= RIWAYAT PARKIR =================

    private JPanel buatPanelRiwayat() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] kolom = {
            "Nomor Tiket",
            "Nomor Plat",
            "Jenis",
            "Slot",
            "Waktu Masuk",
            "Waktu Keluar",
            "Total Bayar",
            "Status"
        };

        modelTabel = new DefaultTableModel(kolom, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabel = new JTable(modelTabel);

        JScrollPane scroll = new JScrollPane(tabel);

        JButton tombolRefresh =
                new JButton("Perbarui Riwayat");

        tombolRefresh.addActionListener(
                e -> perbaruiRiwayat());

        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(tombolRefresh, BorderLayout.SOUTH);

        return panel;
    }

    private void perbaruiPilihanTiket() {

        pilihanTiket.removeAllItems();

        for (TiketParkir tiket :
                layananParkir.getDaftarTiketAktif()) {

            pilihanTiket.addItem(tiket);
        }

        labelTotal.setText("Total: -");
    }

    private void perbaruiRiwayat() {

        modelTabel.setRowCount(0);

        for (TiketParkir tiket :
                layananParkir.getRiwayatParkir()) {

            String waktuMasuk =
                    tiket.getWaktuMasuk().format(formatTanggal);

            String waktuKeluar = "-";

            if (tiket.getWaktuKeluar() != null) {

                waktuKeluar =
                        tiket.getWaktuKeluar().format(formatTanggal);
            }

            modelTabel.addRow(new Object[]{

                tiket.getNomorTiket(),

                tiket.getKendaraan().getNomorPlat(),

                tiket.getKendaraan().getJenisKendaraan(),

                tiket.getTempatParkir().getNomorTempat(),

                waktuMasuk,

                waktuKeluar,

                tiket.isSudahBayar()
                        ? "Rp" + tiket.getTotalBayar()
                        : "-",

                tiket.isSudahBayar()
                        ? "Lunas"
                        : "Belum Bayar"
            });
        }
    }
}
