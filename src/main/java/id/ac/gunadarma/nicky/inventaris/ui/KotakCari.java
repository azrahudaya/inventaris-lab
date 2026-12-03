package id.ac.gunadarma.nicky.inventaris.ui;

import javax.swing.JTextField;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/** Field teks dengan placeholder yang hilang saat field difokuskan. */
public class KotakCari extends JTextField {

    private final String placeholder;

    public KotakCari(String placeholder) {
        this.placeholder = placeholder;
        setFont(Theme.FONT);
        setForeground(Theme.TINTA);
        setBackground(Theme.PERMUKAAN);
        setCaretColor(Theme.TINTA);
        setBorder(Theme.kotak(Theme.GARIS));
        Theme.cincinFokus(this, Theme.kotak(Theme.GARIS), Theme.kotak(Theme.AKSEN));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Theme.REDUP);
            g2.setFont(getFont());
            Insets inset = getInsets();
            int y = (getHeight() + g2.getFontMetrics().getAscent()
                    - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(placeholder, inset.left, y);
            g2.dispose();
        }
    }
}
