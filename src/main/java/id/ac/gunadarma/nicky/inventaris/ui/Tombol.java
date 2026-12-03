package id.ac.gunadarma.nicky.inventaris.ui;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Tombol extends JButton {

    public enum Gaya {
        UTAMA, NETRAL, BAHAYA
    }

    private final Gaya gaya;
    private final Color warnaTeks;
    private boolean hover;

    public Tombol(String teks, Gaya gaya) {
        super(teks);
        this.gaya = gaya;
        setFont(Theme.FONT_TEBAL.deriveFont(12.5f));
        warnaTeks = gaya == Gaya.UTAMA ? Color.WHITE : gaya == Gaya.BAHAYA ? Theme.BAHAYA : Theme.TINTA;
        setForeground(warnaTeks);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(8, 15, 8, 15));
        addPropertyChangeListener("enabled", e -> setForeground(
                isEnabled() ? warnaTeks : new Color(0x9AA09B)));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension ukuran = super.getPreferredSize();
        ukuran.height = Math.max(ukuran.height, 34);
        return ukuran;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        Color isi;
        if (!isEnabled()) {
            isi = new Color(0xEDEFEC);
        } else if (gaya == Gaya.UTAMA) {
            isi = hover ? Theme.AKSEN_GELAP : Theme.AKSEN;
        } else if (gaya == Gaya.BAHAYA) {
            isi = hover ? Theme.BAHAYA_MUDA : Theme.PERMUKAAN;
        } else {
            isi = hover ? Theme.KANVAS : Theme.PERMUKAAN;
        }
        g2.setColor(isi);
        g2.fillRoundRect(0, 0, w, h, 10, 10);

        if (gaya != Gaya.UTAMA) {
            g2.setColor(gaya == Gaya.BAHAYA ? Theme.BAHAYA_GARIS : Theme.GARIS);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
        }
        if (hasFocus()) {
            g2.setColor(Theme.AKSEN);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(3, 3, w - 7, h - 7, 7, 7);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
