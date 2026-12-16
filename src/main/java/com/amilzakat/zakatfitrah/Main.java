package com.amilzakat.zakatfitrah;

import com.amilzakat.zakatfitrah.ui.MainFrame;
import com.amilzakat.zakatfitrah.util.SkemaDatabase;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        // Samakan skema database lama dengan kebutuhan kode (aman diulang).
        // Jika gagal (mis. MySQL belum menyala), aplikasi tetap terbuka dan
        // Dashboard menampilkan petunjuk perbaikan.
        try {
            SkemaDatabase.pastikan();
        } catch (Exception e) {
            System.err.println("Pemeriksaan skema database gagal: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
