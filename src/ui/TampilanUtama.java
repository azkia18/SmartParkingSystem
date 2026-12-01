
package ui;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Font;

// Kelas untuk tampilan utama aplikasi
public class TampilanUtama extends JFrame {

    public TampilanUtama() {

        setTitle("Smart Parking Management System");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel judul = new JLabel(
                "SMART PARKING MANAGEMENT SYSTEM",
                SwingConstants.CENTER
        );

        judul.setFont(new Font("Arial", Font.BOLD, 20));

        add(judul);
    }
}

