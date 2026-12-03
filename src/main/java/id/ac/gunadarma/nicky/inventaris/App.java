package id.ac.gunadarma.nicky.inventaris;

import id.ac.gunadarma.nicky.inventaris.config.HibernateUtil;
import id.ac.gunadarma.nicky.inventaris.config.SeedData;
import id.ac.gunadarma.nicky.inventaris.ui.MainFrame;
import id.ac.gunadarma.nicky.inventaris.ui.Theme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.File;

public final class App {

    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::mulai);
    }

    private static void mulai() {
        Theme.pasang();
        try {
            new File("data").mkdirs();
            SeedData.jalankan();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    HibernateUtil.shutdown();
                } catch (Throwable ignored) {
                    // JVM sedang berhenti, kegagalan penutupan tidak perlu dilaporkan.
                }
            }));
            new MainFrame().setVisible(true);
        } catch (Throwable e) {
            Throwable akar = e;
            while (akar.getCause() != null && akar.getCause() != akar) {
                akar = akar.getCause();
            }
            JOptionPane.showMessageDialog(null,
                    "Aplikasi gagal terhubung ke database.\n\n"
                            + akar.getClass().getSimpleName() + ": " + akar.getMessage()
                            + "\n\nJalankan dengan -Ddb=mysql untuk MySQL, atau hapus folder data "
                            + "agar database H2 dibuat ulang.",
                    "Inventaris Lab gagal dimulai", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    static {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Look and feel diatur ulang oleh Theme.pasang().
        }
    }
}
