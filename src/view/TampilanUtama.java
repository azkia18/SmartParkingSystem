package view;

import model.Mobil;
import model.Motor;
import model.Kendaraan;
import model.Pembayaran;
import model.SlotParkir;
import model.TransaksiParkir;
import service.LayananParkir;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class TampilanUtama extends JFrame {

    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    // ---------- Palet warna ----------
    private static final Color LATAR       = new Color(0xF1F5F9);
    private static final Color KARTU       = Color.WHITE;
    private static final Color GARIS       = new Color(0xE2E8F0);
    private static final Color TEKS        = new Color(0x0F172A);
    private static final Color TEKS_REDUP  = new Color(0x64748B);
    private static final Color UTAMA       = new Color(0x2563EB);
    private static final Color UTAMA_GELAP = new Color(0x1E3A8A);
    private static final Color HIJAU       = new Color(0x16A34A);
    private static final Color ORANYE      = new Color(0xEA580C);
    private static final Color UNGU        = new Color(0x7C3AED);
    private static final Color ZEBRA       = new Color(0xF8FAFC);
    private static final Color PILIH       = new Color(0xDBEAFE);

    private static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_TEBAL = new Font("Segoe UI", Font.BOLD, 13);

    private final LayananParkir layanan = new LayananParkir();

    private final JTextField txtPlat = new JTextField(12);
    private final JComboBox<String> cmbJenis =
            new JComboBox<>(new String[]{"Motor", "Mobil"});
    private final TombolModern btnMasuk =
            new TombolModern("Catat Masuk", UTAMA, true);
    private final TombolModern btnKeluar =
            new TombolModern("Keluar & Bayar", ORANYE, true);

    private final KartuStatistik kartuMotor =
            new KartuStatistik("Slot motor tersedia", UTAMA);
    private final KartuStatistik kartuMobil =
            new KartuStatistik("Slot mobil tersedia", HIJAU);
    private final KartuStatistik kartuAktif =
            new KartuStatistik("Kendaraan sedang parkir", UNGU);

    private final JPanel panelSlotMotor = new JPanel(new GridLayout(1, 10, 8, 8));
    private final JPanel panelSlotMobil = new JPanel(new GridLayout(1, 5, 8, 8));

    private final DefaultTableModel modelAktif = buatModel(
            "No. Transaksi", "Plat", "Jenis", "Slot", "Masuk", "Status", "Biaya");
    private final DefaultTableModel modelRiwayat = buatModel(
            "No. Transaksi", "Plat", "Jenis", "Slot", "Masuk", "Keluar",
            "Durasi (jam)", "Total");
    private final JTable tabelAktif = new JTable(modelAktif);
    private final JTable tabelRiwayat = new JTable(modelRiwayat);

    public TampilanUtama() {
        super("Smart Parking Management System");
        bangunTampilan();
        pasangAksi();
        refresh();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 820);
        setMinimumSize(new Dimension(900, 720));
        setLocationRelativeTo(null);
    }

    // ================= MEMBANGUN TAMPILAN =================

    private void bangunTampilan() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(LATAR);

        root.add(buatHeader(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 20, 16, 20));

        // Kartu statistik
        JPanel statistik = new JPanel(new GridLayout(1, 3, 14, 0));
        statistik.setOpaque(false);
        statistik.add(kartuMotor);
        statistik.add(kartuMobil);
        statistik.add(kartuAktif);
        isi.add(statistik, BorderLayout.NORTH);

        // Tab
        JTabbedPane tab = new JTabbedPane();
        tab.setUI(new TabModernUI());
        tab.setFont(FONT_TEBAL);
        tab.setOpaque(false);
        tab.setBackground(LATAR);
        tab.addTab("Parkir", buatTabParkir());
        tab.addTab("Riwayat Transaksi", buatTabRiwayat());
        isi.add(tab, BorderLayout.CENTER);

        root.add(isi, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, UTAMA_GELAP,
                        getWidth(), 0, UTAMA));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        // lencana "P"
        JLabel lencana = new JLabel("P", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0,
                        getWidth(), getHeight(), 14, 14));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lencana.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lencana.setForeground(UTAMA);
        lencana.setPreferredSize(new Dimension(44, 44));

        JLabel judul = new JLabel("Smart Parking");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        judul.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Sistem manajemen parkir kendaraan");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(0xBFDBFE));

        JPanel teks = new JPanel(new GridLayout(2, 1, 0, 1));
        teks.setOpaque(false);
        teks.add(judul);
        teks.add(sub);

        header.add(lencana, BorderLayout.WEST);
        header.add(teks, BorderLayout.CENTER);
        return header;
    }

    private JPanel buatTabParkir() {
        // Form kendaraan
        txtPlat.setFont(FONT);
        txtPlat.setForeground(TEKS);
        txtPlat.setPreferredSize(new Dimension(180, 38));
        txtPlat.setBorder(BorderFactory.createCompoundBorder(
                new BorderBulat(GARIS, 10),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        cmbJenis.setFont(FONT);
        cmbJenis.setPreferredSize(new Dimension(110, 38));

        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        baris.setOpaque(false);
        baris.add(labelField("Nomor polisi"));
        baris.add(txtPlat);
        baris.add(labelField("Jenis"));
        baris.add(cmbJenis);
        baris.add(btnMasuk);
        baris.add(btnKeluar);

        KartuPanel kartuForm = new KartuPanel(new BorderLayout(0, 10));
        kartuForm.add(judulBagian("Input Kendaraan"), BorderLayout.NORTH);
        kartuForm.add(baris, BorderLayout.CENTER);

        // Peta slot
        panelSlotMotor.setOpaque(false);
        panelSlotMobil.setOpaque(false);

        JPanel blokMotor = new JPanel(new BorderLayout(0, 6));
        blokMotor.setOpaque(false);
        blokMotor.add(labelField("Motor"), BorderLayout.NORTH);
        blokMotor.add(panelSlotMotor, BorderLayout.CENTER);

        JPanel blokMobil = new JPanel(new BorderLayout(0, 6));
        blokMobil.setOpaque(false);
        blokMobil.add(labelField("Mobil"), BorderLayout.NORTH);
        blokMobil.add(panelSlotMobil, BorderLayout.CENTER);

        JPanel susunanSlot = new JPanel(new GridLayout(2, 1, 0, 8));
        susunanSlot.setOpaque(false);
        susunanSlot.add(blokMotor);
        susunanSlot.add(blokMobil);

        KartuPanel kartuSlot = new KartuPanel(new BorderLayout(0, 10));
        JPanel atasSlot = new JPanel(new BorderLayout());
        atasSlot.setOpaque(false);
        atasSlot.add(judulBagian("Peta Slot Parkir"), BorderLayout.WEST);
        atasSlot.add(buatLegenda(), BorderLayout.EAST);
        kartuSlot.add(atasSlot, BorderLayout.NORTH);
        kartuSlot.add(susunanSlot, BorderLayout.CENTER);

        // Tabel kendaraan aktif
        gayaTabel(tabelAktif);
        pasangRenderer(tabelAktif, new int[]{}, new int[]{6});
        tabelAktif.getColumnModel().getColumn(5)
                .setCellRenderer(new RendererStatus());
        KartuPanel kartuTabel = new KartuPanel(new BorderLayout(0, 10));
        kartuTabel.add(judulBagian("Kendaraan yang Sedang Parkir"),
                BorderLayout.NORTH);
        kartuTabel.add(bungkusTabel(tabelAktif), BorderLayout.CENTER);

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(kartuForm, BorderLayout.NORTH);
        atas.add(kartuSlot, BorderLayout.CENTER);

        JPanel tabParkir = new JPanel(new BorderLayout(0, 10));
        tabParkir.setOpaque(false);
        tabParkir.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        tabParkir.add(atas, BorderLayout.NORTH);
        tabParkir.add(kartuTabel, BorderLayout.CENTER);
        return tabParkir;
    }

    private JPanel buatTabRiwayat() {
        gayaTabel(tabelRiwayat);
        pasangRenderer(tabelRiwayat, new int[]{6}, new int[]{7});

        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 10));
        kartu.add(judulBagian("Riwayat Transaksi"), BorderLayout.NORTH);
        kartu.add(bungkusTabel(tabelRiwayat), BorderLayout.CENTER);

        JPanel tabRiwayat = new JPanel(new BorderLayout());
        tabRiwayat.setOpaque(false);
        tabRiwayat.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        tabRiwayat.add(kartu, BorderLayout.CENTER);
        return tabRiwayat;
    }

    private JPanel buatLegenda() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        p.setOpaque(false);
        p.add(itemLegenda("Kosong", new Color(0x22C55E)));
        p.add(itemLegenda("Terisi", new Color(0xEF4444)));
        return p;
    }

    private JLabel itemLegenda(String teks, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(TEKS_REDUP);
        l.setIconTextGap(6);
        l.setIcon(new javax.swing.Icon() {
            public int getIconWidth() { return 12; }
            public int getIconHeight() { return 12; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(warna);
                g2.fillRoundRect(x, y, 12, 12, 4, 4);
                g2.dispose();
            }
        });
        return l;
    }

    private void pasangAksi() {
        btnMasuk.addActionListener(e -> aksiMasuk());
        txtPlat.addActionListener(e -> aksiMasuk());
        btnKeluar.addActionListener(e -> aksiKeluar());

        // klik baris tabel -> isi kolom plat
        tabelAktif.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabelAktif.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0) {
                txtPlat.setText(
                        String.valueOf(modelAktif.getValueAt(baris, 1)));
            }
        });
    }

    // ================= AKSI =================

    private void aksiMasuk() {
        try {
            String plat = txtPlat.getText();
            Kendaraan kendaraan = "Mobil".equals(cmbJenis.getSelectedItem())
                    ? new Mobil(plat) : new Motor(plat);

            TransaksiParkir t = layanan.catatMasuk(kendaraan);
            txtPlat.setText("");
            refresh();
            info("Kendaraan " + t.getKendaraan().getNomorPolisi()
                    + " masuk.\nNo. transaksi: " + t.getNomorTransaksi()
                    + "\nSlot: " + t.getSlotParkir().getNomorSlot()
                    + "\nWaktu masuk: " + t.getWaktuMasuk().format(FORMAT_WAKTU));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            error(ex.getMessage());
        }
    }

    private void aksiKeluar() {
        String plat = txtPlat.getText();
        if (plat.trim().isEmpty()) {
            error("Isi nomor polisi atau pilih kendaraan dari tabel.");
            return;
        }
        try {
            TransaksiParkir t = layanan.catatKeluar(plat);
            Pembayaran pembayaran = layanan.getPembayaran(t.getNomorTransaksi());
            refresh();
            lakukanPembayaran(t, pembayaran);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            error(ex.getMessage());
        }
    }

    private void lakukanPembayaran(TransaksiParkir t, Pembayaran pembayaran) {
        String ringkasan = "No. transaksi : " + t.getNomorTransaksi()
                + "\nNomor polisi  : " + t.getKendaraan().getNomorPolisi()
                + "\nSlot          : " + t.getSlotParkir().getNomorSlot()
                + "\nMasuk         : " + t.getWaktuMasuk().format(FORMAT_WAKTU)
                + "\nKeluar        : " + t.getWaktuKeluar().format(FORMAT_WAKTU)
                + "\nDurasi        : " + t.getDurasiJam() + " jam"
                + "\nTOTAL BIAYA   : " + rupiah(t.getTotalBiaya())
                + "\n\nMasukkan uang diterima:";

        while (true) {
            String input = JOptionPane.showInputDialog(
                    this, ringkasan, "Pembayaran", JOptionPane.QUESTION_MESSAGE);

            if (input == null) {
                info("Pembayaran ditunda. Kendaraan berstatus MENUNGGU_PEMBAYARAN;"
                        + "\nklik \"Keluar & Bayar\" lagi untuk melanjutkan.");
                return;
            }

            long uang;
            try {
                uang = Long.parseLong(input.replaceAll("[.,\\s]", ""));
            } catch (NumberFormatException ex) {
                error("Masukkan nominal berupa angka.");
                continue;
            }

            if (layanan.prosesPembayaran(t.getNomorTransaksi(), uang)) {
                txtPlat.setText("");
                refresh();
                info("Pembayaran berhasil.\nUang diterima: " + rupiah(uang)
                        + "\nKembalian: " + rupiah(pembayaran.getKembalian()));
                return;
            }
            error("Uang kurang. Total biaya " + rupiah(t.getTotalBiaya()) + ".");
        }
    }

    // ================= MENYEGARKAN TAMPILAN =================

    private void refresh() {
        // dashboard
        kartuMotor.setNilai(layanan.jumlahSlotTersedia("Motor")
                + " / " + layanan.jumlahSlotTotal("Motor"));
        kartuMobil.setNilai(layanan.jumlahSlotTersedia("Mobil")
                + " / " + layanan.jumlahSlotTotal("Mobil"));
        kartuAktif.setNilai(String.valueOf(layanan.getDaftarTransaksiAktif().size()));

        // peta slot
        panelSlotMotor.removeAll();
        panelSlotMobil.removeAll();
        for (SlotParkir s : layanan.getDaftarSlotParkir()) {
            KotakSlot kotak = new KotakSlot(s.getNomorSlot(), s.isTersedia());
            if ("Motor".equalsIgnoreCase(s.getJenisKendaraan())) {
                panelSlotMotor.add(kotak);
            } else {
                panelSlotMobil.add(kotak);
            }
        }
        panelSlotMotor.revalidate();
        panelSlotMotor.repaint();
        panelSlotMobil.revalidate();
        panelSlotMobil.repaint();

        // tabel aktif
        modelAktif.setRowCount(0);
        for (TransaksiParkir t : layanan.getDaftarTransaksiAktif()) {
            modelAktif.addRow(new Object[]{
                t.getNomorTransaksi(),
                t.getKendaraan().getNomorPolisi(),
                t.getKendaraan().getJenisKendaraan(),
                t.getSlotParkir().getNomorSlot(),
                t.getWaktuMasuk().format(FORMAT_WAKTU),
                t.getStatusTransaksi(),
                t.getTotalBiaya() > 0 ? rupiah(t.getTotalBiaya()) : "-"
            });
        }

        // tabel riwayat
        modelRiwayat.setRowCount(0);
        List<TransaksiParkir> riwayat = layanan.getRiwayat();
        for (TransaksiParkir t : riwayat) {
            modelRiwayat.addRow(new Object[]{
                t.getNomorTransaksi(),
                t.getKendaraan().getNomorPolisi(),
                t.getKendaraan().getJenisKendaraan(),
                t.getSlotParkir().getNomorSlot(),
                t.getWaktuMasuk().format(FORMAT_WAKTU),
                t.getWaktuKeluar().format(FORMAT_WAKTU),
                t.getDurasiJam(),
                rupiah(t.getTotalBiaya())
            });
        }
    }

    // ================= UTILITAS =================

    private static DefaultTableModel buatModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static String rupiah(long nominal) {
        return "Rp" + NumberFormat.getInstance(
                Locale.forLanguageTag("id-ID")).format(nominal);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan",
                JOptionPane.WARNING_MESSAGE);
    }

    private static JLabel judulBagian(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l.setForeground(TEKS);
        return l;
    }

    private static JLabel labelField(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(FONT_TEBAL);
        l.setForeground(TEKS_REDUP);
        return l;
    }

    private static JScrollPane bungkusTabel(JTable tabel) {
        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(new BorderBulat(GARIS, 10));
        sp.getViewport().setBackground(KARTU);
        sp.getVerticalScrollBar().setUI(new ScrollTipisUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setBackground(KARTU);
        sp.getVerticalScrollBar().setOpaque(true);
        return sp;
    }

    private static void gayaTabel(JTable t) {
        t.setFont(FONT);
        t.setForeground(TEKS);
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setBackground(KARTU);
        t.setSelectionBackground(PILIH);
        t.setSelectionForeground(TEKS);
        t.setFocusable(false);

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(10, 38));
        h.setDefaultRenderer(new RendererHeader());
    }

    /** Pasang renderer zebra; kolom tengah/kanan diatur per kolom. */
    private static void pasangRenderer(JTable t, int[] kolomTengah,
                                       int[] kolomKanan) {
        RendererSel kiri = new RendererSel(SwingConstants.LEFT);
        RendererSel tengah = new RendererSel(SwingConstants.CENTER);
        RendererSel kanan = new RendererSel(SwingConstants.RIGHT);
        t.setDefaultRenderer(Object.class, kiri);
        t.setDefaultRenderer(Integer.class, kiri);
        t.setDefaultRenderer(Long.class, kiri);
        t.setDefaultRenderer(Double.class, kiri);
        for (int k : kolomTengah) {
            t.getColumnModel().getColumn(k).setCellRenderer(tengah);
        }
        for (int k : kolomKanan) {
            t.getColumnModel().getColumn(k).setCellRenderer(kanan);
        }
    }

    // ================= KOMPONEN KUSTOM =================

    /** Panel putih dengan sudut membulat. */
    private static class KartuPanel extends JPanel {
        KartuPanel(java.awt.LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(KARTU);
            g2.fill(new RoundRectangle2D.Float(0, 0,
                    getWidth() - 1, getHeight() - 1, 16, 16));
            g2.setColor(GARIS);
            g2.draw(new RoundRectangle2D.Float(0, 0,
                    getWidth() - 1, getHeight() - 1, 16, 16));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Kartu angka untuk dashboard. */
    private static class KartuStatistik extends JPanel {
        private final Color aksen;
        private final JLabel lblNilai = new JLabel("-");

        KartuStatistik(String keterangan, Color aksen) {
            super(new BorderLayout(0, 2));
            this.aksen = aksen;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 16));

            JLabel lblKet = new JLabel(keterangan);
            lblKet.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblKet.setForeground(TEKS_REDUP);

            lblNilai.setFont(new Font("Segoe UI", Font.BOLD, 24));
            lblNilai.setForeground(TEKS);

            add(lblKet, BorderLayout.NORTH);
            add(lblNilai, BorderLayout.CENTER);
        }

        void setNilai(String nilai) {
            lblNilai.setText(nilai);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D bentuk = new RoundRectangle2D.Float(0, 0,
                    getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(KARTU);
            g2.fill(bentuk);
            g2.setClip(bentuk);
            g2.setColor(aksen);
            g2.fillRect(0, 0, 6, getHeight());
            g2.setClip(null);
            g2.setColor(GARIS);
            g2.draw(bentuk);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Satu kotak slot parkir (hijau = kosong, merah = terisi). */
    private static class KotakSlot extends JPanel {
        private final String kode;
        private final boolean tersedia;

        KotakSlot(String kode, boolean tersedia) {
            this.kode = kode;
            this.tersedia = tersedia;
            setOpaque(false);
            setPreferredSize(new Dimension(50, 50));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color isi = tersedia ? new Color(0xDCFCE7) : new Color(0xFEE2E2);
            Color tepi = tersedia ? new Color(0x86EFAC) : new Color(0xFCA5A5);
            Color teks = tersedia ? new Color(0x166534) : new Color(0x991B1B);

            RoundRectangle2D bentuk = new RoundRectangle2D.Float(0, 0,
                    getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(isi);
            g2.fill(bentuk);
            g2.setColor(tepi);
            g2.draw(bentuk);

            g2.setColor(teks);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(kode, (getWidth() - fm.stringWidth(kode)) / 2,
                    getHeight() / 2 - 2);

            String status = tersedia ? "Kosong" : "Terisi";
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            fm = g2.getFontMetrics();
            g2.drawString(status, (getWidth() - fm.stringWidth(status)) / 2,
                    getHeight() / 2 + 14);
            g2.dispose();
        }
    }

    /** Tombol membulat dengan efek hover. */
    private static class TombolModern extends JButton {
        private final Color warna;
        private final boolean terisi;

        TombolModern(String teks, Color warna, boolean terisi) {
            super(teks);
            this.warna = warna;
            this.terisi = terisi;
            setFont(FONT_TEBAL);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = warna;
            if (getModel().isPressed()) {
                c = warna.darker().darker();
            } else if (getModel().isRollover()) {
                c = warna.darker();
            }
            g2.setColor(c);
            g2.fill(new RoundRectangle2D.Float(0, 0,
                    getWidth(), getHeight(), 10, 10));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Border tipis dengan sudut membulat. */
    private static class BorderBulat extends AbstractBorder {
        private final Color warna;
        private final int radius;

        BorderBulat(Color warna, int radius) {
            this.warna = warna;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y,
                                int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.draw(new RoundRectangle2D.Float(x, y, w - 1, h - 1,
                    radius, radius));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 2, 2);
        }
    }

    /** Header tabel yang bersih. */
    private static class RendererHeader extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table,
                Object value, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, false, false,
                    row, col);
            setFont(FONT_TEBAL);
            setForeground(TEKS_REDUP);
            setBackground(ZEBRA);
            int rata = SwingConstants.LEFT;
            TableCellRenderer r = table.getColumnModel().getColumn(col)
                    .getCellRenderer();
            if (r instanceof DefaultTableCellRenderer) {
                rata = ((DefaultTableCellRenderer) r).getHorizontalAlignment();
            }
            setHorizontalAlignment(rata);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    /** Sel tabel dengan baris selang-seling. */
    private static class RendererSel extends DefaultTableCellRenderer {
        RendererSel(int rata) {
            setHorizontalAlignment(rata);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table,
                Object value, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, false,
                    row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setForeground(TEKS);
            if (!sel) {
                setBackground(row % 2 == 0 ? KARTU : ZEBRA);
            }
            return this;
        }
    }

    /** Kolom status berwarna. */
    private static class RendererStatus extends RendererSel {
        RendererStatus() {
            super(SwingConstants.LEFT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table,
                Object value, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, focus,
                    row, col);
            String s = String.valueOf(value);
            setText(s.replace('_', ' '));
            setFont(FONT_TEBAL);
            setForeground(s.toUpperCase().contains("MENUNGGU") ? ORANYE : HIJAU);
            return this;
        }
    }

    /** Scrollbar tipis tanpa tombol panah. */
    private static class ScrollTipisUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xCBD5E1);
            trackColor = KARTU;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return tombolKosong();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return tombolKosong();
        }

        private JButton tombolKosong() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(KARTU);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    /** Tab minimalis dengan garis bawah untuk tab aktif. */
    private static class TabModernUI extends BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(8, 18, 8, 18);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(0, 0, 0, 0);
            contentBorderInsets = new Insets(0, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement,
                int tabIndex, int x, int y, int w, int h, boolean isSelected) {
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement,
                int tabIndex, int x, int y, int w, int h, boolean isSelected) {
            if (isSelected) {
                g.setColor(UTAMA);
                g.fillRect(x + 6, y + h - 3, w - 12, 3);
            }
        }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement,
                int selectedIndex) {
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement,
                Rectangle[] rects, int tabIndex, Rectangle iconRect,
                Rectangle textRect, boolean isSelected) {
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font,
                FontMetrics metrics, int tabIndex, String title,
                Rectangle textRect, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(font);
            g2.setColor(isSelected ? UTAMA : TEKS_REDUP);
            g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
        }
    }

    // ================= MAIN =================

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            UIManager.put("defaultFont", FONT);
            UIManager.put("OptionPane.messageFont", FONT);
            UIManager.put("OptionPane.buttonFont", FONT_TEBAL);
        } catch (Exception ignored) {
            // pakai tampilan bawaan jika Nimbus tidak tersedia
        }
        SwingUtilities.invokeLater(() -> new TampilanUtama().setVisible(true));
    }
}
