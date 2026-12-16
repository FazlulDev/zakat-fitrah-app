package com.amilzakat.zakatfitrah.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Panel generik untuk menampilkan pesan "Modul dalam pengembangan".
 * Sudah tidak dipakai secara aktif (semua panel modul sudah dibuat),
 * tapi tetap tersedia sebagai fallback.
 */
public class PlaceholderPanel extends JPanel {

    public PlaceholderPanel(String namaModul) {
        setLayout(new BorderLayout());
        setBackground(MainFrame.CONTENT_BG);
        setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        JLabel lblIkon = new JLabel("🚧");
        lblIkon.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        lblIkon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblJudul = new JLabel(namaModul);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblJudul.setForeground(new Color(0x55, 0x55, 0x55));
        lblJudul.setAlignmentX(Component.CENTER_ALIGNMENT);

        center.add(Box.createVerticalGlue());
        center.add(lblIkon);
        center.add(Box.createVerticalStrut(12));
        center.add(lblJudul);
        center.add(Box.createVerticalGlue());

        add(center, BorderLayout.CENTER);
    }
}
