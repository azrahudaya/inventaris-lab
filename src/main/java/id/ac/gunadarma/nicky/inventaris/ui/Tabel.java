package id.ac.gunadarma.nicky.inventaris.ui;

import id.ac.gunadarma.nicky.inventaris.model.Kondisi;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public final class Tabel {

    private static final Border SEL = new EmptyBorder(0, 12, 0, 12);
    private static final Border SEL_GARIS = BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, Theme.GARIS), SEL);

    private Tabel() {
    }

    public static void bentuk(JTable tabel) {
        tabel.setFont(Theme.FONT);
        tabel.setForeground(Theme.TINTA);
        tabel.setBackground(Theme.PERMUKAAN);
        tabel.setRowHeight(38);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setFillsViewportHeight(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setSelectionBackground(Theme.AKSEN_SELEKSI);
        tabel.setSelectionForeground(Theme.TINTA);
        tabel.setFocusable(true);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        tabel.setDefaultRenderer(Object.class, new Sel());
        tabel.setDefaultRenderer(Integer.class, new Sel());
        tabel.setDefaultRenderer(Long.class, new Sel());
        tabel.setDefaultRenderer(java.time.LocalDate.class, new Sel());

        JTableHeader header = tabel.getTableHeader();
        header.setDefaultRenderer(new Kepala());
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);
        header.setBackground(Theme.PERMUKAAN);
        header.setForeground(Theme.REDUP);
    }

    public static JScrollPane bungkus(JTable tabel) {
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.GARIS));
        scroll.getViewport().setBackground(Theme.PERMUKAAN);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    public static TableCellRenderer kode() {
        Sel sel = new Sel();
        sel.setFont(Theme.MONO);
        return sel;
    }

    public static TableCellRenderer kondisi() {
        return new SelPil();
    }

    public static TableCellRenderer kanan() {
        Sel sel = new Sel();
        sel.setHorizontalAlignment(SwingConstants.RIGHT);
        return sel;
    }

    private static class Sel extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih,
                                                       boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, dipilih, false, baris, kolom);
            setBorder(SEL_GARIS);
            setFont(Theme.FONT);
            if (dipilih) {
                setBackground(Theme.AKSEN_SELEKSI);
                setForeground(Theme.TINTA);
            } else {
                setBackground(baris % 2 == 1 ? Theme.BARIS_ALT : Theme.PERMUKAAN);
                setForeground(Theme.TINTA);
            }
            return this;
        }
    }

    private static class Kepala extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih,
                                                       boolean fokus, int baris, int kolom) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    tabel, nilai, false, false, baris, kolom);
            label.setFont(Theme.FONT_LABEL);
            label.setForeground(Theme.REDUP);
            label.setBackground(Theme.PERMUKAAN);
            label.setOpaque(true);
            label.setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(0, 0, 1, 0, Theme.GARIS),
                    new EmptyBorder(0, 12, 0, 12)));
            return label;
        }
    }

    private static class SelPil implements TableCellRenderer {

        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        private final Pil pil = new Pil();

        SelPil() {
            panel.setOpaque(true);
            panel.setBorder(new EmptyBorder(0, 12, 0, 12));
            panel.add(pil);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih,
                                                       boolean fokus, int baris, int kolom) {
            Kondisi kondisi = (Kondisi) nilai;
            pil.setText(kondisi.getLabel());
            pil.warnai(kondisi);
            panel.setBackground(dipilih ? Theme.AKSEN_SELEKSI
                    : baris % 2 == 1 ? Theme.BARIS_ALT : Theme.PERMUKAAN);
            return panel;
        }
    }

    private static class Pil extends JLabel {
        private Color latar = Theme.AKSEN_MUDA;

        Pil() {
            super("", SwingConstants.CENTER);
            setFont(Theme.FONT_KECIL);
            setBorder(new EmptyBorder(3, 9, 3, 9));
            setOpaque(false);
        }

        void warnai(Kondisi kondisi) {
            switch (kondisi) {
                case BAIK -> {
                    latar = Theme.AKSEN_MUDA;
                    setForeground(Theme.AKSEN_GELAP);
                }
                case RUSAK_RINGAN -> {
                    latar = Theme.PERINGATAN_MUDA;
                    setForeground(Theme.PERINGATAN);
                }
                default -> {
                    latar = Theme.BAHAYA_MUDA;
                    setForeground(Theme.BAHAYA);
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static Font fontMono() {
        return Theme.MONO;
    }
}
