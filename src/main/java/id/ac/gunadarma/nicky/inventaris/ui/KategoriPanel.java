package id.ac.gunadarma.nicky.inventaris.ui;

import id.ac.gunadarma.nicky.inventaris.config.HibernateUtil;
import id.ac.gunadarma.nicky.inventaris.dao.KategoriDao;
import id.ac.gunadarma.nicky.inventaris.model.Kategori;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class KategoriPanel extends JPanel {

    private final KategoriDao kategoriDao = new KategoriDao();
    private final KategoriTableModel model = new KategoriTableModel();
    private final JTable tabel = new JTable(model);
    private final JLabel ringkasan = Theme.label("", Theme.SUBJUDUL, Theme.REDUP);
    private final JLabel status = Theme.label("Siap", Theme.FONT_KECIL, Theme.REDUP);
    private final Tombol tambah = new Tombol("Tambah kategori", Tombol.Gaya.UTAMA);
    private final Tombol ubah = new Tombol("Ubah", Tombol.Gaya.NETRAL);
    private final Tombol hapus = new Tombol("Hapus", Tombol.Gaya.BAHAYA);
    private final JPanel kartu = new JPanel(new CardLayout());
    private final JLabel pesanGagal = Theme.label("", Theme.FONT, Theme.BAHAYA);
    private Runnable onBerubah = () -> {
    };

    public KategoriPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.KANVAS);
        setBorder(new EmptyBorder(22, 26, 16, 26));

        add(bentukKepala(), BorderLayout.NORTH);
        add(bentukIsi(), BorderLayout.CENTER);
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
        kiri.add(Theme.label("Kategori", Theme.JUDUL, Theme.TINTA));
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

    private JPanel bentukIsi() {
        kartu.setOpaque(false);

        JPanel tabelPanel = new JPanel(new BorderLayout());
        tabelPanel.setOpaque(false);
        tabelPanel.add(Tabel.bungkus(tabel), BorderLayout.CENTER);
        kartu.add(tabelPanel, "tabel");

        JPanel kosong = new JPanel();
        kosong.setOpaque(false);
        kosong.setLayout(new BoxLayout(kosong, BoxLayout.Y_AXIS));
        kosong.setBorder(new EmptyBorder(48, 0, 0, 0));
        JLabel judul = Theme.label("Belum ada kategori", Theme.FONT_TEBAL.deriveFont(15f), Theme.TINTA);
        judul.setAlignmentX(CENTER_ALIGNMENT);
        JLabel petunjuk = Theme.label("Kategori dipakai untuk mengelompokkan barang.",
                Theme.FONT, Theme.REDUP);
        petunjuk.setAlignmentX(CENTER_ALIGNMENT);
        Tombol aksi = new Tombol("Tambah kategori", Tombol.Gaya.NETRAL);
        aksi.setAlignmentX(CENTER_ALIGNMENT);
        aksi.addActionListener(e -> tambah());
        kosong.add(judul);
        kosong.add(Box.createVerticalStrut(6));
        kosong.add(petunjuk);
        kosong.add(Box.createVerticalStrut(16));
        kosong.add(aksi);
        kartu.add(kosong, "kosong");

        JPanel memuat = new JPanel(new BorderLayout());
        memuat.setOpaque(false);
        memuat.add(Theme.label("Memuat data kategori...", Theme.FONT, Theme.REDUP), BorderLayout.CENTER);
        kartu.add(memuat, "memuat");

        JPanel gagal = new JPanel();
        gagal.setOpaque(false);
        gagal.setLayout(new BoxLayout(gagal, BoxLayout.Y_AXIS));
        gagal.setBorder(new EmptyBorder(40, 0, 0, 0));
        JLabel judulGagal = Theme.label("Data gagal dimuat", Theme.FONT_TEBAL, Theme.TINTA);
        judulGagal.setAlignmentX(CENTER_ALIGNMENT);
        pesanGagal.setAlignmentX(CENTER_ALIGNMENT);
        JLabel saran = Theme.label("Periksa koneksi database lalu coba lagi.", Theme.FONT, Theme.REDUP);
        saran.setAlignmentX(CENTER_ALIGNMENT);
        Tombol ulang = new Tombol("Coba lagi", Tombol.Gaya.NETRAL);
        ulang.setAlignmentX(CENTER_ALIGNMENT);
        ulang.addActionListener(e -> muatUlang());
        gagal.add(judulGagal);
        gagal.add(Box.createVerticalStrut(6));
        gagal.add(pesanGagal);
        gagal.add(Box.createVerticalStrut(4));
        gagal.add(saran);
        gagal.add(Box.createVerticalStrut(14));
        gagal.add(ulang);
        kartu.add(gagal, "gagal");

        return kartu;
    }

    private JPanel bentukStatus() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.GARIS),
                new EmptyBorder(9, 2, 0, 2)));
        panel.add(status, BorderLayout.WEST);
        panel.add(Theme.label(HibernateUtil.engine().toUpperCase() + " · data/inventaris",
                Theme.FONT_KECIL, Theme.REDUP), BorderLayout.EAST);
        return panel;
    }

    private void bentukTabel() {
        Tabel.bentuk(tabel);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(220);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(460);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(90);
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

    private void pasangAksi() {
        tambah.addActionListener(e -> tambah());
        ubah.addActionListener(e -> ubah());
        hapus.addActionListener(e -> hapus());

        tabel.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "hapusBaris");
        tabel.getActionMap().put("hapusBaris", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hapus();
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
    }

    public void muatUlang() {
        tampilKartu("memuat");
        status.setText("Memuat data...");
        new SwingWorker<List<KategoriDao.Baris>, Void>() {
            @Override
            protected List<KategoriDao.Baris> doInBackground() {
                return kategoriDao.daftar();
            }

            @Override
            protected void done() {
                try {
                    List<KategoriDao.Baris> hasil = get();
                    model.setData(hasil);
                    tabel.clearSelection();
                    perbaruiTombol();
                    ringkasan.setText(hasil.size() + " kategori");
                    tampilKartu(hasil.isEmpty() ? "kosong" : "tabel");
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
        KategoriDialog dialog = new KategoriDialog(
                SwingUtilities.getWindowAncestor(this), kategoriDao, null);
        dialog.setVisible(true);
        Kategori baru = dialog.hasil();
        if (baru == null) {
            return;
        }
        try {
            kategoriDao.simpan(baru);
            muatUlang();
            onBerubah.run();
            status.setText("Kategori " + baru.getNama() + " ditambahkan");
        } catch (RuntimeException e) {
            galat("Kategori gagal disimpan", e);
        }
    }

    private void ubah() {
        Kategori dipilih = kategoriTerpilih();
        if (dipilih == null) {
            return;
        }
        KategoriDialog dialog = new KategoriDialog(
                SwingUtilities.getWindowAncestor(this), kategoriDao, dipilih);
        dialog.setVisible(true);
        Kategori hasil = dialog.hasil();
        if (hasil == null) {
            return;
        }
        try {
            kategoriDao.ubah(hasil);
            muatUlang();
            onBerubah.run();
            status.setText("Kategori " + hasil.getNama() + " diperbarui");
        } catch (RuntimeException e) {
            galat("Perubahan gagal disimpan", e);
        }
    }

    private void hapus() {
        Kategori dipilih = kategoriTerpilih();
        if (dipilih == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus kategori " + dipilih.getNama() + "?",
                "Hapus kategori", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            kategoriDao.hapus(dipilih.getId());
            muatUlang();
            onBerubah.run();
            status.setText("Kategori " + dipilih.getNama() + " dihapus");
        } catch (IllegalStateException e) {
            status.setText("Kategori masih dipakai");
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Tidak bisa dihapus", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            galat("Kategori gagal dihapus", e);
        }
    }

    private Kategori kategoriTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            status.setText("Pilih kategori dulu");
            return null;
        }
        return model.baris(tabel.convertRowIndexToModel(baris)).kategori();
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
