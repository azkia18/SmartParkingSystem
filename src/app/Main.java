
package app;

import ui.TampilanUtama;
import javax.swing.SwingUtilities;

// Kelas utama untuk menjalankan aplikasi
public class Main {

    public static void main(String[] args) {

        // Menjalankan tampilan utama aplikasi
        SwingUtilities.invokeLater(() -> {
            TampilanUtama tampilan = new TampilanUtama();
            tampilan.setVisible(true);
        });

    }
}

