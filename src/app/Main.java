package app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.TampilanUtama;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            TampilanUtama tampilan = new TampilanUtama();
            tampilan.setVisible(true);
        });
    }
}
