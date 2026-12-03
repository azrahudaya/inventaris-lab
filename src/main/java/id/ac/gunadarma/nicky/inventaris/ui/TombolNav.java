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

/**
 * Tombol navigasi sidebar. Bar aksen di tepi kiri menandai halaman aktif,
 * bukan hiasan.
 */
public class TombolNav extends JButton {

    private boolean aktif;
    private boolean hover;

    public TombolNav(String teks) {
        super(teks);
        setHorizontalAlignment(LEFT);
        setFont(Theme.FONT.deriveFont(13f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 18, 9, 12));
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

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
        setFont(Theme.FONT.deriveFont(aktif ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 13f));
        setForeground(aktif ? Theme.AKSEN_GELAP : Theme.REDUP);
        repaint();
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (aktif) {
            g2.setColor(Theme.AKSEN_MUDA);
            g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 8, 8);
            g2.setColor(Theme.AKSEN);
            g2.setStroke(new BasicStroke(3f));
            g2.drawLine(0, 6, 0, getHeight() - 6);
        } else if (hover) {
            g2.setColor(new Color(0xF0F1EE));
            g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 8, 8);
        }
        if (hasFocus()) {
            g2.setColor(Theme.AKSEN);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(9, 3, getWidth() - 19, getHeight() - 7, 7, 7);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
