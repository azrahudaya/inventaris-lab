package id.ac.gunadarma.nicky.inventaris.ui;

import id.ac.gunadarma.nicky.inventaris.config.HibernateUtil;
import id.ac.gunadarma.nicky.inventaris.dao.BarangDao;
import id.ac.gunadarma.nicky.inventaris.dao.KategoriDao;
import id.ac.gunadarma.nicky.inventaris.model.Barang;
import id.ac.gunadarma.nicky.inventaris.model.Kategori;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Comparator;
import java.util.List;

public class BarangPanel extends JPanel {

    private final BarangDao barangDao = new BarangDao();
    private final KategoriDao kategoriDao = new KategoriDao();
    private final BarangTableModel model = new BarangTableModel();
    private final JTable tabel = new JTable(model);
    private final KotakCari cari = new KotakCari("Cari kode atau nama barang");
    private final JComboBox<Object> filter = new JComboBox<>();
    private final JLabel ringkasan = Theme.label("", Theme.SUBJUDUL, Theme.REDUP);
    private final JLabel status = Theme.label("Siap", Theme.FONT_KECIL, Theme.REDUP);
    private final Tombol tambah = new Tombol("Tambah barang", Tombol.Gaya.UTAMA);
    private final Tombol ubah = new Tombol("Ubah", Tombol.Gaya.NETRAL);
    private final Tombol hapus = new Tombol("Hapus", Tombol.Gaya.BAHAYA);
    private final JPanel kartu = new JPanel(new CardLayout());
    private final JLabel pesanGagal = Theme.label("", Theme.FONT, Theme.BAHAYA);
    private final Timer jedaCari = new Timer(260, e -> muatData());
    private Runnable onBerubah = () -> {
    };
    private boolean mengisiFilter;

    public BarangPanel() {
        jedaCari.setRepeats(false);
        setLayout(new BorderLayout());
        setBackground(Theme.KANVAS);
        setBorder(new EmptyBorder(22, 26, 16, 26));

        add(bentukKepala(), BorderLayout.NORTH);
        JPanel tengah = new JPanel(new BorderLayout(0, 14));
        tengah.setOpaque(false);
        tengah.add(bentukToolbar(), BorderLayout.NORTH);
        tengah.add(bentukIsi(), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);
        add(bentukStatus(), BorderLayout.SOUTH);

        bentukTabel();
        pasangAksi();
        muatUlang();
    }

    public void setOnBerubah(Runnable onBerubah) {
        this.onBerubah = onBerubah;
    }

    private JPanel bentukKepala() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(Theme.label("Barang", Theme.JUDUL, Theme.TINTA));
        kiri.add(Box.createVerticalStrut(2));
        kiri.add(ringkasan);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        kanan.add(tambah);
        kanan.add(ubah);
        kanan.add(hapus);

        panel.add(kiri, BorderLayout.WEST);
        panel.add(kanan, BorderLayout.EAST);
        return panel;
    }

    private JPanel bentukToolbar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);

        cari.setPreferredSize(new Dimension(300, 34));
        filter.setPreferredSize(new Dimension(200, 34));
        Theme.gayaCombo(filter);

        panel.add(cari);
        panel.add(filter);
        return panel;
    }

    private JPanel bentukIsi() {
        kartu.setOpaque(false);

        JPanel tabelPanel = new JPanel(new BorderLayout());
        tabelPanel.setOpaque(false);
        tabelPanel.add(Tabel.bungkus(tabel), BorderLayout.CENTER);
        kartu.add(tabelPanel, "tabel");

        kartu.add(papanKosong("Belum ada barang",
                "Data inventaris masih kosong. Mulai dari satu barang, sisanya gampang.",
                "Tambah barang", e -> tambah()), "kosong");

        kartu.add(papanKosong("Tidak ada barang yang cocok",
                "Kata kunci atau kategori ini belum menemukan apa pun.",
                "Reset filter", e -> resetFilter()), "cari");

        JPanel memuat = new JPanel(new BorderLayout());
        memuat.setOpaque(false);
        memuat.add(Theme.label("Memuat data barang...", Theme.FONT, Theme.REDUP), BorderLayout.CENTER);
        kartu.add(memuat, "memuat");

        JPanel gagal = new JPanel();
        gagal.setOpaque(false);
        gagal.setLayout(new BoxLayout(gagal, BoxLayout.Y_AXIS));
        gagal.setBorder(new EmptyBorder(40, 0, 0, 0));
        pesanGagal.setAlignmentX(CENTER_ALIGNMENT);
        JLabel judul = Theme.label("Data gagal dimuat", Theme.FONT_TEBAL, Theme.TINTA);
        judul.setAlignmentX(CENTER_ALIGNMENT);
        JLabel saran = Theme.label("Periksa koneksi database lalu coba lagi.", Theme.FONT, Theme.REDUP);
        saran.setAlignmentX(CENTER_ALIGNMENT);
        Tombol ulang = new Tombol("Coba lagi", Tombol.Gaya.NETRAL);
        ulang.setAlignmentX(CENTER_ALIGNMENT);
        ulang.addActionListener(e -> muatUlang());
        gagal.add(judul);
        gagal.add(Box.createVerticalStrut(6));
        gagal.add(pesanGagal);
        gagal.add(Box.createVerticalStrut(4));
        gagal.add(saran);
        gagal.add(Box.createVerticalStrut(14));
        gagal.add(ulang);
        kartu.add(gagal, "gagal");

        return kartu;
    }

    private JPanel papanKosong(String judul, String petunjuk, String labelTombol,
                               java.awt.event.ActionListener aksi) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(48, 0, 0, 0));

        JLabel judulLabel = Theme.label(judul, Theme.FONT_TEBAL.deriveFont(15f), Theme.TINTA);
        judulLabel.setAlignmentX(CENTER_ALIGNMENT);
        JLabel petunjukLabel = Theme.label(petunjuk, Theme.FONT, Theme.REDUP);
        petunjukLabel.setAlignmentX(CENTER_ALIGNMENT);
        Tombol tombol = new Tombol(labelTombol, Tombol.Gaya.NETRAL);
        tombol.setAlignmentX(CENTER_ALIGNMENT);
        tombol.addActionListener(aksi);

        panel.add(judulLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(petunjukLabel);
        panel.add(Box.createVerticalStrut(16));
        panel.add(tombol);
        return panel;
    }

    private JPanel bentukStatus() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.GARIS),
                new EmptyBorder(9, 2, 0, 2)));
        panel.add(status, BorderLayout.WEST);
        panel.add(Theme.label(infoDatabase(), Theme.FONT_KECIL, Theme.REDUP), BorderLayout.EAST);
        return panel;
    }

    private String infoDatabase() {
        return HibernateUtil.engine().toUpperCase() + " · data/inventaris";
    }

    private void bentukTabel() {
        Tabel.bentuk(tabel);
        tabel.setAutoCreateRowSorter(true);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(80);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(240);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(70);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(140);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(0).setCellRenderer(Tabel.kode());
        tabel.getColumnModel().getColumn(3).setCellRenderer(Tabel.kanan());
        tabel.getColumnModel().getColumn(4).setCellRenderer(Tabel.kondisi());

        TableRowSorter<BarangTableModel> sorter = new TableRowSorter<>(model);
        sorter.setComparator(3, Comparator.comparingInt(nilai -> stokAngka(nilai.toString())));
        tabel.setRowSorter(sorter);

        tabel.getSelectionModel().addListSelectionListener(e -> perbaruiTombol());
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabel.getSelectedRow() >= 0) {
                    ubah();
                }
            }
        });
        perbaruiTombol();
    }

    private int stokAngka(String teks) {
        try {
            return Integer.parseInt(teks.split(" ")[0]);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void pasangAksi() {
        tambah.addActionListener(e -> tambah());
        ubah.addActionListener(e -> ubah());
        hapus.addActionListener(e -> hapus());

        cari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                jedaCari.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                jedaCari.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                jedaCari.restart();
            }
        });
        filter.addActionListener(e -> {
            if (!mengisiFilter) {
                muatData();
            }
        });

        tabel.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "hapusBaris");
        tabel.getActionMap().put("hapusBaris", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hapus();
            }
        });
        tabel.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "ubahBaris");
        tabel.getActionMap().put("ubahBaris", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ubah();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "tambahBaru");
        getActionMap().put("tambahBaru", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tambah();
            }
        });
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "cariFokus");
        getActionMap().put("cariFokus", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cari.requestFocusInWindow();
                cari.selectAll();
            }
        });
    }

    public void muatUlang() {
        muatKategori();
        muatData();
    }

    private void muatKategori() {
        Long terpilih = idFilter();
        List<Kategori> semua = kategoriDao.semua();
        mengisiFilter = true;
        DefaultComboBoxModel<Object> isi = new DefaultComboBoxModel<>();
        isi.addElement("Semua kategori");
        semua.forEach(isi::addElement);
        filter.setModel(isi);
        filter.setSelectedIndex(0);
        if (terpilih != null) {
            for (int i = 0; i < isi.getSize(); i++) {
                if (isi.getElementAt(i) instanceof Kategori k && k.getId().equals(terpilih)) {
                    filter.setSelectedIndex(i);
                    break;
                }
            }
        }
        mengisiFilter = false;
    }

    private Long idFilter() {
        Object dipilih = filter.getSelectedItem();
        return dipilih instanceof Kategori kategori ? kategori.getId() : null;
    }

    private void muatData() {
        tampilKartu("memuat");
        status.setText("Memuat data...");
        String kata = cari.getText().trim();
        Long kategoriId = idFilter();
        boolean tersaring = !kata.isEmpty() || kategoriId != null;

        new SwingWorker<List<Barang>, Void>() {
            @Override
            protected List<Barang> doInBackground() {
                return barangDao.cari(kata, kategoriId);
            }

            @Override
            protected void done() {
                try {
                    List<Barang> hasil = get();
                    model.setData(hasil);
                    tabel.clearSelection();
                    perbaruiTombol();
                    ringkasan.setText(hasil.size() + " barang"
                            + (tersaring ? " dari hasil filter" : " tercatat"));
                    tampilKartu(hasil.isEmpty() ? (tersaring ? "cari" : "kosong") : "tabel");
                    status.setText(hasil.isEmpty() ? "Tidak ada data" : "Siap");
                } catch (Exception e) {
                    pesanGagal.setText(pesanAkar(e));
                    tampilKartu("gagal");
                    status.setText("Gagal memuat data");
                }
            }
        }.execute();
    }

    private void tambah() {
        List<Kategori> kategori = kategoriDao.semua();
        if (kategori.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada kategori. Tambahkan kategori dulu di halaman Kategori.",
                    "Kategori kosong", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        BarangDialog dialog = new BarangDialog(
                SwingUtilities.getWindowAncestor(this), barangDao, kategori, null);
        dialog.setVisible(true);
        Barang baru = dialog.hasil();
        if (baru == null) {
            return;
        }
        try {
            barangDao.simpan(baru);
            muatUlang();
            onBerubah.run();
            status.setText("Barang " + baru.getKode() + " ditambahkan");
        } catch (RuntimeException e) {
            galat("Barang gagal disimpan", e);
        }
    }

    private void ubah() {
        Barang dipilih = barangTerpilih();
        if (dipilih == null) {
            return;
        }
        List<Kategori> kategori = kategoriDao.semua();
        BarangDialog dialog = new BarangDialog(
                SwingUtilities.getWindowAncestor(this), barangDao, kategori, dipilih);
        dialog.setVisible(true);
        Barang hasil = dialog.hasil();
        if (hasil == null) {
            return;
        }
        try {
            barangDao.ubah(hasil);
            muatUlang();
            onBerubah.run();
            status.setText("Barang " + hasil.getKode() + " diperbarui");
        } catch (RuntimeException e) {
            galat("Perubahan gagal disimpan", e);
        }
    }

    private void hapus() {
        Barang dipilih = barangTerpilih();
        if (dipilih == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus " + dipilih.getNama() + " (" + dipilih.getKode() + ")?",
                "Hapus barang", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            barangDao.hapus(dipilih.getId());
            muatUlang();
            onBerubah.run();
            status.setText("Barang " + dipilih.getKode() + " dihapus");
        } catch (RuntimeException e) {
            galat("Barang gagal dihapus", e);
        }
    }

    private Barang barangTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            status.setText("Pilih barang dulu");
            return null;
        }
        return model.baris(tabel.convertRowIndexToModel(baris));
    }

    private void resetFilter() {
        mengisiFilter = true;
        cari.setText("");
        filter.setSelectedIndex(0);
        mengisiFilter = false;
        muatData();
    }

    private void perbaruiTombol() {
        boolean ada = tabel.getSelectedRow() >= 0;
        ubah.setEnabled(ada);
        hapus.setEnabled(ada);
    }

    private void tampilKartu(String nama) {
        ((CardLayout) kartu.getLayout()).show(kartu, nama);
    }

    private void galat(String judul, Throwable e) {
        status.setText(judul);
        JOptionPane.showMessageDialog(this, pesanAkar(e), judul, JOptionPane.ERROR_MESSAGE);
    }

    private String pesanAkar(Throwable e) {
        Throwable akar = e;
        while (akar.getCause() != null && akar.getCause() != akar) {
            akar = akar.getCause();
        }
        String pesan = akar.getMessage();
        return pesan == null || pesan.isBlank() ? akar.getClass().getSimpleName() : pesan;
    }
}
