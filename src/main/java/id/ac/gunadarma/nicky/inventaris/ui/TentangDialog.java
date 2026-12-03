package id.ac.gunadarma.nicky.inventaris.ui;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;

public class TentangDialog extends JDialog {

    public TentangDialog(Window induk) {
        super(induk, "Tentang Inventaris Lab", ModalityType.APPLICATION_MODAL);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.PERMUKAAN);

        JPanel isi = new JPanel();
        isi.setBackground(Theme.PERMUKAAN);
        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
        isi.setBorder(new EmptyBorder(28, 30, 10, 30));

        Monogram monogram = new Monogram();
        monogram.setAlignmentX(CENTER_ALIGNMENT);

        JLabel nama = Theme.label("Inventaris Lab", Theme.JUDUL, Theme.TINTA);
        nama.setAlignmentX(CENTER_ALIGNMENT);
        JLabel deskripsi = Theme.label("Pencatatan barang laboratorium, dari data sampai laporan stok.",
                Theme.FONT, Theme.REDUP);
        deskripsi.setAlignmentX(CENTER_ALIGNMENT);

        JPanel garis = new JPanel();
        garis.setBackground(Theme.GARIS);
        garis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        garis.setPreferredSize(new Dimension(10, 1));

        JLabel pemilik = Theme.label("Nicky Jonathan Purba", Theme.FONT_TEBAL.deriveFont(14f), Theme.TINTA);
        pemilik.setAlignmentX(CENTER_ALIGNMENT);
        JLabel npm = Theme.label("51423102 · Kelas 4IA13", Theme.FONT, Theme.REDUP);
        npm.setAlignmentX(CENTER_ALIGNMENT);
        JLabel praktikum = Theme.label("Mata Praktikum Rekayasa Perangkat Lunak 2",
                Theme.FONT_KECIL, Theme.REDUP);
        praktikum.setAlignmentX(CENTER_ALIGNMENT);
        JLabel teknologi = Theme.label("Java Swing · Hibernate ORM 6.6 · H2 / MySQL",
                Theme.FONT_KECIL, Theme.REDUP);
        teknologi.setAlignmentX(CENTER_ALIGNMENT);

        isi.add(monogram);
        isi.add(javax.swing.Box.createVerticalStrut(14));
        isi.add(nama);
        isi.add(javax.swing.Box.createVerticalStrut(6));
        isi.add(deskripsi);
        isi.add(javax.swing.Box.createVerticalStrut(18));
        isi.add(garis);
        isi.add(javax.swing.Box.createVerticalStrut(18));
        isi.add(pemilik);
        isi.add(javax.swing.Box.createVerticalStrut(4));
        isi.add(npm);
        isi.add(javax.swing.Box.createVerticalStrut(10));
        isi.add(praktikum);
        isi.add(javax.swing.Box.createVerticalStrut(2));
        isi.add(teknologi);
        isi.add(javax.swing.Box.createVerticalStrut(18));

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        aksi.setBackground(Theme.PERMUKAAN);
        aksi.setBorder(new EmptyBorder(0, 0, 18, 0));
        JButton tutup = new Tombol("Tutup", Tombol.Gaya.NETRAL);
        tutup.addActionListener(e -> dispose());
        aksi.add(tutup);

        add(isi, BorderLayout.CENTER);
        add(aksi, BorderLayout.SOUTH);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setSize(new Dimension(460, 400));
        setResizable(false);
        setLocationRelativeTo(induk);
    }

    private static class Monogram extends JComponent {
        Monogram() {
            setPreferredSize(new Dimension(52, 52));
            setMaximumSize(new Dimension(52, 52));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.AKSEN);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.FONT_TEBAL.deriveFont(18f));
            String teks = "IL";
            int lebar = g2.getFontMetrics().stringWidth(teks);
            int tinggi = g2.getFontMetrics().getAscent();
            g2.drawString(teks, (getWidth() - lebar) / 2,
                    (getHeight() + tinggi) / 2 - 3);
            g2.dispose();
        }
    }
}
