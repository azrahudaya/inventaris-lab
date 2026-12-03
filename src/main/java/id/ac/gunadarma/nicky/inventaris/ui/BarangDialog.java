package id.ac.gunadarma.nicky.inventaris.ui;

import id.ac.gunadarma.nicky.inventaris.dao.BarangDao;
import id.ac.gunadarma.nicky.inventaris.model.Barang;
import id.ac.gunadarma.nicky.inventaris.model.Kategori;
import id.ac.gunadarma.nicky.inventaris.model.Kondisi;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class BarangDialog extends JDialog {

    private final BarangDao barangDao;
    private final Barang awal;
    private final JTextField kode = Theme.field();
    private final JTextField nama = Theme.field();
    private final JComboBox<Kategori> kategori = new JComboBox<>();
    private final JSpinner stok = new JSpinner(new SpinnerNumberModel(0, 0, 9999, 1));
    private final JTextField satuan = Theme.field();
    private final JTextField lokasi = Theme.field();
    private final JComboBox<Kondisi> kondisi = new JComboBox<>(Kondisi.values());
    private final KotakCari tanggal = new KotakCari("yyyy-mm-dd");
    private final JLabel pesan = new JLabel(" ");
    private Barang hasil;

    public BarangDialog(Window induk, BarangDao barangDao, List<Kategori> daftarKategori, Barang awal) {
        super(induk, awal == null ? "Tambah barang" : "Ubah barang", ModalityType.APPLICATION_MODAL);
        this.barangDao = barangDao;
        this.awal = awal;

        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.PERMUKAAN);
        add(bentukForm(daftarKategori), BorderLayout.CENTER);
        add(bentukAksi(), BorderLayout.SOUTH);

        isiData();
        setSize(new Dimension(620, 470));
        setResizable(false);
        setLocationRelativeTo(induk);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> simpan(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        SwingUtilities.invokeLater(kode::requestFocusInWindow);
    }

    public Barang hasil() {
        return hasil;
    }

    private JPanel bentukForm(List<Kategori> daftarKategori) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.PERMUKAAN);
        panel.setBorder(new EmptyBorder(22, 26, 8, 26));

        daftarKategori.forEach(kategori::addItem);
        Theme.gayaCombo(kategori);
        Theme.gayaCombo(kondisi);
        kategori.setPreferredSize(new Dimension(200, 34));
        kondisi.setPreferredSize(new Dimension(200, 34));
        stok.setBorder(Theme.kotak(Theme.GARIS));
        Theme.cincinFokus(stok, Theme.kotak(Theme.GARIS), Theme.kotak(Theme.AKSEN));

        pasangan(panel, 0, 0, "Kode barang", kode);
        pasangan(panel, 1, 0, "Nama barang", nama);
        pasangan(panel, 0, 1, "Kategori", kategori);
        pasangan(panel, 1, 1, "Stok tersedia", panelStok());
        pasangan(panel, 0, 2, "Lokasi penyimpanan", lokasi);
        pasangan(panel, 1, 2, "Kondisi", kondisi);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 6;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 0, 4, 0);
        panel.add(Theme.label("Tanggal masuk", Theme.FONT_LABEL, Theme.REDUP), c);

        c.gridy = 7;
        JPanel barisTanggal = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisTanggal.setOpaque(false);
        tanggal.setPreferredSize(new Dimension(170, 34));
        barisTanggal.add(tanggal);
        barisTanggal.add(Theme.label("  kosongkan untuk memakai tanggal hari ini",
                Theme.FONT_KECIL, Theme.REDUP));
        panel.add(barisTanggal, c);

        c.gridy = 8;
        c.insets = new Insets(8, 0, 0, 0);
        pesan.setFont(Theme.FONT_KECIL);
        pesan.setForeground(Theme.BAHAYA);
        panel.add(pesan, c);

        c.gridy = 9;
        c.weighty = 1;
        JPanel pengisi = new JPanel();
        pengisi.setOpaque(false);
        panel.add(pengisi, c);
        return panel;
    }

    private void pasangan(JPanel panel, int kolom, int baris, String label, JComponent komponen) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = kolom;
        c.gridy = baris * 2;
        c.weightx = 0.5;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 4, 12);
        panel.add(Theme.label(label, Theme.FONT_LABEL, Theme.REDUP), c);

        c.gridy = baris * 2 + 1;
        c.insets = new Insets(0, 0, 14, 12);
        panel.add(komponen, c);
    }

    private JPanel panelStok() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        satuan.setPreferredSize(new Dimension(90, 34));
        panel.add(stok, BorderLayout.CENTER);
        panel.add(satuan, BorderLayout.EAST);
        return panel;
    }

    private JPanel bentukAksi() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.PERMUKAAN);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.GARIS),
                new EmptyBorder(14, 26, 16, 26)));

        panel.add(Theme.label("Inventaris Lab", Theme.FONT_KECIL, Theme.REDUP), BorderLayout.WEST);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        Tombol batal = new Tombol("Batal", Tombol.Gaya.NETRAL);
        batal.addActionListener(e -> dispose());
        Tombol simpan = new Tombol("Simpan", Tombol.Gaya.UTAMA);
        simpan.addActionListener(e -> simpan());
        tombol.add(batal);
        tombol.add(simpan);
        panel.add(tombol, BorderLayout.EAST);
        return panel;
    }

    private void isiData() {
        satuan.setText("unit");
        if (awal != null) {
            kode.setText(awal.getKode());
            nama.setText(awal.getNama());
            kategori.setSelectedItem(awal.getKategori());
            stok.setValue(awal.getStok());
            satuan.setText(awal.getSatuan());
            lokasi.setText(awal.getLokasi() == null ? "" : awal.getLokasi());
            kondisi.setSelectedItem(awal.getKondisi());
            tanggal.setText(awal.getTanggalMasuk() == null ? "" : awal.getTanggalMasuk().toString());
        }
    }

    private void simpan() {
        pesan.setText(" ");
        String isiKode = kode.getText().trim().toUpperCase();
        if (isiKode.isEmpty()) {
            tolak("Kode barang wajib diisi.", kode);
            return;
        }
        if (!isiKode.matches("[A-Z0-9-]{2,20}")) {
            tolak("Kode 2 sampai 20 karakter, hanya huruf, angka, dan tanda minus.", kode);
            return;
        }
        if (barangDao.kodeDipakai(isiKode, awal == null ? null : awal.getId())) {
            tolak("Kode " + isiKode + " sudah dipakai barang lain.", kode);
            return;
        }
        String isiNama = nama.getText().trim();
        if (isiNama.isEmpty()) {
            tolak("Nama barang wajib diisi.", nama);
            return;
        }
        if (kategori.getSelectedItem() == null) {
            tolak("Pilih kategori dulu. Tambahkan kategori bila belum ada.", kategori);
            return;
        }
        String isiSatuan = satuan.getText().trim();
        if (isiSatuan.isEmpty()) {
            tolak("Satuan wajib diisi, misalnya unit atau roll.", satuan);
            return;
        }

        LocalDate isiTanggal;
        String teksTanggal = tanggal.getText().trim();
        if (teksTanggal.isEmpty()) {
            isiTanggal = LocalDate.now();
        } else {
            try {
                isiTanggal = LocalDate.parse(teksTanggal);
            } catch (DateTimeParseException e) {
                tolak("Tanggal harus dalam format yyyy-mm-dd, misalnya 2025-08-17.", tanggal);
                return;
            }
        }

        Barang barang = awal == null ? new Barang() : awal;
        barang.setKode(isiKode);
        barang.setNama(isiNama);
        barang.setKategori((Kategori) kategori.getSelectedItem());
        barang.setStok((Integer) stok.getValue());
        barang.setSatuan(isiSatuan);
        barang.setLokasi(lokasi.getText().trim());
        barang.setKondisi((Kondisi) kondisi.getSelectedItem());
        barang.setTanggalMasuk(isiTanggal);

        hasil = barang;
        dispose();
    }

    private void tolak(String teks, JComponent fokus) {
        pesan.setText(teks);
        fokus.requestFocusInWindow();
    }
}
