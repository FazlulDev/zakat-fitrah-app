package com.amilzakat.zakatfitrah;

import com.amilzakat.zakatfitrah.ui.MainFrame;
import com.amilzakat.zakatfitrah.ui.theme.Theme;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Entry point aplikasi.
 * Memastikan koneksi database tersedia, lalu membuka jendela utama Swing.
 */
public class Main {

    public static void main(String[] args) {
        Theme.install();

        try {
            Connection connection = DatabaseConnection.getConnection();
            if (connection == null || connection.isClosed()) {
                throw new SQLException("Koneksi database tidak tersedia.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Database tidak bisa dibuka.\n\n"
                            + "Pastikan aplikasi belum terbuka di jendela lain.\n"
                            + "Jika memakai MySQL, pastikan server berjalan dan pengaturan DB_* benar.\n\n"
                            + "Detail: " + e.getMessage(),
                    "Koneksi Database Gagal",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
