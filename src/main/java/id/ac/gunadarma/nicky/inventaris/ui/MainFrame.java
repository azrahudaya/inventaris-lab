package id.ac.gunadarma.nicky.inventaris.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public class MainFrame extends JFrame {

    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final BarangPanel barangPanel = new BarangPanel();
    private final KategoriPanel kategoriPanel = new KategoriPanel();
    private final TombolNav navBarang = new TombolNav("Barang");
    private final TombolNav navKategori = new TombolNav("Kategori");

    public MainFrame() {
        setTitle("Inventaris Lab · Nicky Jonathan Purba · 51423102");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.KANVAS);
        setJMenuBar(bentukMenu());

        isi.setBackground(Theme.KANVAS);
        isi.add(barangPanel, "barang");
        isi.add(kategoriPanel, "kategori");

        add(bentukSidebar(), BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);

        barangPanel.setOnBerubah(kategoriPanel::muatUlang);
        kategoriPanel.setOnBerubah(barangPanel::muatUlang);

        navBarang.addActionListener(e -> pilih("barang"));
        navKategori.addActionListener(e -> pilih("kategori"));

        pilih("barang");
        setMinimumSize(new Dimension(1024, 660));
        setSize(1240, 780);
        setLocationRelativeTo(null);
    }

    private JPanel bentukSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.PERMUKAAN);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.GARIS));

        JPanel merek = new JPanel(new FlowLayout(FlowLayout.LEFT, 11, 0));
        merek.setOpaque(false);
        merek.setBorder(new EmptyBorder(22, 18, 24, 12));
        merek.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(Theme.label("Inventaris Lab", Theme.FONT_TEBAL.deriveFont(15f), Theme.TINTA));
        teks.add(Box.createVerticalStrut(1));
        teks.add(Theme.label("RPL 2 · Kelas 4IA13", Theme.FONT_KECIL, Theme.REDUP));

        merek.add(new Monogram());
        merek.add(teks);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(new EmptyBorder(0, 0, 0, 0));
        nav.add(navBarang);
        nav.add(Box.createVerticalStrut(2));
        nav.add(navKategori);
        nav.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JPanel identitas = new JPanel();
        identitas.setOpaque(false);
        identitas.setLayout(new BoxLayout(identitas, BoxLayout.Y_AXIS));
        identitas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.GARIS),
                new EmptyBorder(14, 20, 18, 16)));
        identitas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        identitas.add(Theme.label("Nicky Jonathan Purba", Theme.FONT_TEBAL.deriveFont(12.5f), Theme.TINTA));
        identitas.add(Box.createVerticalStrut(2));
        identitas.add(Theme.label("51423102", Theme.FONT_KECIL, Theme.REDUP));

        sidebar.add(merek);
        sidebar.add(nav);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(identitas);
        return sidebar;
    }

    private JMenuBar bentukMenu() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(Theme.PERMUKAAN);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.GARIS));

        JMenu berkas = new JMenu("Berkas");
        JMenuItem muat = new JMenuItem("Muat ulang data");
        muat.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));
        muat.addActionListener(e -> {
            barangPanel.muatUlang();
            kategoriPanel.muatUlang();
        });
        JMenuItem keluar = new JMenuItem("Keluar");
        keluar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        keluar.addActionListener(e -> {
            dispose();
            System.exit(0);
        });
        berkas.add(muat);
        berkas.addSeparator();
        berkas.add(keluar);

        JMenu bantuan = new JMenu("Bantuan");
        JMenuItem tentang = new JMenuItem("Tentang aplikasi");
        tentang.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        tentang.addActionListener(e -> new TentangDialog(this).setVisible(true));
        bantuan.add(tentang);

        bar.add(berkas);
        bar.add(bantuan);
        return bar;
    }

    private void pilih(String halaman) {
        kartu.show(isi, halaman);
        navBarang.setAktif("barang".equals(halaman));
        navKategori.setAktif("kategori".equals(halaman));
    }

    private static class Monogram extends JComponent {
        Monogram() {
            setPreferredSize(new Dimension(36, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.AKSEN);
            g2.fillRoundRect(0, 0, 36, 36, 10, 10);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.FONT_TEBAL.deriveFont(13f));
            g2.drawString("IL", 10, 24);
            g2.dispose();
        }
    }
}
