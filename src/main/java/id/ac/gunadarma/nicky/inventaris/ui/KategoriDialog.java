package id.ac.gunadarma.nicky.inventaris.ui;

import id.ac.gunadarma.nicky.inventaris.dao.KategoriDao;
import id.ac.gunadarma.nicky.inventaris.model.Kategori;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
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

public class KategoriDialog extends JDialog {

    private final KategoriDao kategoriDao;
    private final Kategori awal;
    private final JTextField nama = Theme.field();
    private final JTextArea keterangan = new JTextArea(3, 24);
    private final JLabel pesan = new JLabel(" ");
    private Kategori hasil;

    public KategoriDialog(Window induk, KategoriDao kategoriDao, Kategori awal) {
        super(induk, awal == null ? "Tambah kategori" : "Ubah kategori", ModalityType.APPLICATION_MODAL);
        this.kategoriDao = kategoriDao;
        this.awal = awal;

        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.PERMUKAAN);
        add(bentukForm(), BorderLayout.CENTER);
        add(bentukAksi(), BorderLayout.SOUTH);

        if (awal != null) {
            nama.setText(awal.getNama());
            keterangan.setText(awal.getKeterangan() == null ? "" : awal.getKeterangan());
        }
        nama.addActionListener(e -> simpan());
        setSize(new Dimension(480, 350));
        setResizable(false);
        setLocationRelativeTo(induk);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        SwingUtilities.invokeLater(nama::requestFocusInWindow);
    }

    public Kategori hasil() {
        return hasil;
    }

    private JPanel bentukForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.PERMUKAAN);
        panel.setBorder(new EmptyBorder(22, 26, 10, 26));

        keterangan.setFont(Theme.FONT);
        keterangan.setForeground(Theme.TINTA);
        keterangan.setLineWrap(true);
        keterangan.setWrapStyleWord(true);
        keterangan.setBorder(new EmptyBorder(7, 10, 7, 10));

        JScrollPane gulung = new JScrollPane(keterangan);
        gulung.setBorder(BorderFactory.createLineBorder(Theme.GARIS));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 4, 0);

        c.gridy = 0;
        panel.add(Theme.label("Nama kategori", Theme.FONT_LABEL, Theme.REDUP), c);
        c.gridy = 1;
        c.insets = new Insets(0, 0, 14, 0);
        panel.add(nama, c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 4, 0);
        panel.add(Theme.label("Keterangan", Theme.FONT_LABEL, Theme.REDUP), c);
        c.gridy = 3;
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        panel.add(gulung, c);

        c.gridy = 4;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weighty = 0;
        c.insets = new Insets(8, 0, 0, 0);
        pesan.setFont(Theme.FONT_KECIL);
        pesan.setForeground(Theme.BAHAYA);
        panel.add(pesan, c);
        return panel;
    }

    private JPanel bentukAksi() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.PERMUKAAN);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.GARIS),
                new EmptyBorder(14, 26, 16, 26)));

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

    private void simpan() {
        pesan.setText(" ");
        String isiNama = nama.getText().trim();
        if (isiNama.isEmpty()) {
            pesan.setText("Nama kategori wajib diisi.");
            nama.requestFocusInWindow();
            return;
        }
        if (kategoriDao.namaDipakai(isiNama, awal == null ? null : awal.getId())) {
            pesan.setText("Nama kategori sudah dipakai.");
            nama.requestFocusInWindow();
            return;
        }
        Kategori kategori = awal == null ? new Kategori() : awal;
        kategori.setNama(isiNama);
        kategori.setKeterangan(keterangan.getText().trim());
        hasil = kategori;
        dispose();
    }
}
