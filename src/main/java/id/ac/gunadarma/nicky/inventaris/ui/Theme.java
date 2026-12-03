package id.ac.gunadarma.nicky.inventaris.ui;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Arrays;
import java.util.List;

/**
 * Warna, font, dan gaya komponen dipusatkan di sini supaya seluruh layar
 * memakai satu bahasa visual. Palet: netral hangat, satu aksen hijau tua.
 */
public final class Theme {

    public static final Color KANVAS = new Color(0xF4F5F2);
    public static final Color PERMUKAAN = new Color(0xFFFFFF);
    public static final Color TINTA = new Color(0x1A1D1F);
    public static final Color REDUP = new Color(0x6A716C);
    public static final Color GARIS = new Color(0xE1E4DF);
    public static final Color AKSEN = new Color(0x1F6F5C);
    public static final Color AKSEN_GELAP = new Color(0x175647);
    public static final Color AKSEN_MUDA = new Color(0xE6F0EC);
    public static final Color AKSEN_SELEKSI = new Color(0xD8E9E2);
    public static final Color BARIS_ALT = new Color(0xFAFBF9);
    public static final Color PERINGATAN = new Color(0x8A5314);
    public static final Color PERINGATAN_MUDA = new Color(0xF7EEDF);
    public static final Color BAHAYA = new Color(0xA33A2E);
    public static final Color BAHAYA_MUDA = new Color(0xFBEDEA);
    public static final Color BAHAYA_GARIS = new Color(0xE7C4BE);

    public static final Font FONT = new Font(keluargaTeks(), Font.PLAIN, 13);
    public static final Font FONT_KECIL = FONT.deriveFont(11.5f);
    public static final Font FONT_TEBAL = FONT.deriveFont(Font.BOLD);
    public static final Font FONT_LABEL = FONT.deriveFont(Font.BOLD, 12f);
    public static final Font JUDUL = FONT.deriveFont(Font.BOLD, 21f);
    public static final Font SUBJUDUL = FONT.deriveFont(12.5f);
    public static final Font MONO = new Font(keluargaMono(), Font.PLAIN, 12);

    private Theme() {
    }

    public static void pasang() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
            // Nimbus selalu ada di JDK; fallback ke tampilan default kalau gagal.
        }
        UIManager.put("control", new ColorUIResource(KANVAS));
        UIManager.put("info", new ColorUIResource(PERMUKAAN));
        UIManager.put("nimbusBase", new ColorUIResource(AKSEN_GELAP));
        UIManager.put("nimbusBlueGrey", new ColorUIResource(GARIS));
        UIManager.put("nimbusLightBackground", new ColorUIResource(PERMUKAAN));
        UIManager.put("nimbusFocus", new ColorUIResource(AKSEN));
        UIManager.put("nimbusSelectionBackground", new ColorUIResource(AKSEN_MUDA));
        UIManager.put("text", new ColorUIResource(TINTA));

        UIManager.put("defaultFont", FONT);
        UIManager.put("Label.font", FONT);
        UIManager.put("Button.font", FONT_TEBAL);
        UIManager.put("ToggleButton.font", FONT);
        UIManager.put("RadioButton.font", FONT);
        UIManager.put("CheckBox.font", FONT);
        UIManager.put("TextField.font", FONT);
        UIManager.put("TextArea.font", FONT);
        UIManager.put("ComboBox.font", FONT);
        UIManager.put("Spinner.font", FONT);
        UIManager.put("Table.font", FONT);
        UIManager.put("TableHeader.font", FONT_LABEL);
        UIManager.put("Menu.font", FONT);
        UIManager.put("MenuItem.font", FONT);
        UIManager.put("MenuBar.font", FONT);
        UIManager.put("OptionPane.font", FONT);
        UIManager.put("OptionPane.messageFont", FONT);
        UIManager.put("OptionPane.buttonFont", FONT_TEBAL);
        UIManager.put("ToolTip.font", FONT_KECIL);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Panel.background", new ColorUIResource(KANVAS));
        UIManager.put("OptionPane.background", new ColorUIResource(PERMUKAAN));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TINTA));
    }

    public static JLabel label(String teks, Font font, Color warna) {
        JLabel label = new JLabel(teks);
        label.setFont(font);
        label.setForeground(warna);
        return label;
    }

    public static JTextField field() {
        JTextField field = new JTextField();
        field.setFont(FONT);
        field.setForeground(TINTA);
        field.setBackground(PERMUKAAN);
        field.setCaretColor(TINTA);
        field.setBorder(kotak(GARIS));
        cincinFokus(field, kotak(GARIS), kotak(AKSEN));
        return field;
    }

    public static <T extends JComponent> void cincinFokus(T komponen, Border biasa, Border fokus) {
        komponen.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                komponen.setBorder(fokus);
            }

            @Override
            public void focusLost(FocusEvent e) {
                komponen.setBorder(biasa);
            }
        });
    }

    public static Border kotak(Color warna) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(warna),
                new EmptyBorder(7, 10, 7, 10));
    }

    public static void gayaCombo(JComboBox<?> combo) {
        combo.setFont(FONT);
        combo.setForeground(TINTA);
        combo.setBackground(PERMUKAAN);
        combo.setBorder(kotak(GARIS));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cincinFokus(combo, kotak(GARIS), kotak(AKSEN));
    }

    private static String keluargaTeks() {
        List<String> tersedia = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String kandidat : new String[]{"Segoe UI", "Inter", "Noto Sans", "DejaVu Sans", "SansSerif"}) {
            if (tersedia.contains(kandidat)) {
                return kandidat;
            }
        }
        return Font.SANS_SERIF;
    }

    private static String keluargaMono() {
        List<String> tersedia = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String kandidat : new String[]{"Consolas", "Cascadia Mono", "JetBrains Mono", "DejaVu Sans Mono", "Monospaced"}) {
            if (tersedia.contains(kandidat)) {
                return kandidat;
            }
        }
        return Font.MONOSPACED;
    }
}
