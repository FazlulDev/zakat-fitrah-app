package com.amilzakat.zakatfitrah.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Panel loading yang ditampilkan sebagai "kartu" pertama di dalam MainFrame
 * (via CardLayout), sebelum berpindah ke kartu utama (header+sidebar+dashboard).
 *
 * Tidak menggunakan window terpisah, sehingga transisi loading -> dashboard
 * berlangsung mulus tanpa window berkedip/berganti.
 */
public class LoadingPanel extends JPanel {

    private JProgressBar progressBar;
    private JLabel statusLabel;

    private final String[] loadingSteps = {
            "Menyiapkan aplikasi...",
            "Menghubungkan ke database...",
            "Memuat data periode zakat...",
            "Memuat data warga...",
            "Menyiapkan tampilan dashboard...",
            "Selesai."
    };

    public LoadingPanel() {
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 25, 30));

        // ---- Bagian atas: logo + judul ----
        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel("", SwingConstants.CENTER);
        iconLabel.setIcon(loadLogoIcon("/images/logo_zakat.png", 180, 165));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("AmilPro", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Sagoe UI", Font.BOLD, 35));
        titleLabel.setForeground(new Color(0x1A1A1A));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Solusi Digital Pengelolaan Zakat Fitrah", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitleLabel.setForeground(new Color(0x4A4A4A));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));

        topPanel.add(Box.createVerticalGlue());
        topPanel.add(iconLabel);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(titleLabel);
        topPanel.add(subtitleLabel);
        topPanel.add(Box.createVerticalGlue());

        // ---- Bagian bawah: progress bar + status + credit ----
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(false);
        progressBar.setPreferredSize(new Dimension(260, 8));
        progressBar.setMaximumSize(new Dimension(260, 8));
        progressBar.setForeground(new Color(0x14964F));
        progressBar.setBackground(new Color(0xE0E0E0));
        progressBar.setBorder(BorderFactory.createEmptyBorder());
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new JLabel(loadingSteps[0], SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(0x4A4A4A));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JLabel creditLabel = new JLabel("by Fazlul", SwingConstants.CENTER);
        creditLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        creditLabel.setForeground(new Color(0x9E9E9E));
        creditLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        creditLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        bottomPanel.add(progressBar);
        bottomPanel.add(statusLabel);
        bottomPanel.add(creditLabel);

        add(topPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private ImageIcon loadLogoIcon(String resourcePath, int width, int height) {
        java.net.URL imgUrl = getClass().getResource(resourcePath);
        if (imgUrl == null) {
            System.err.println("Logo tidak ditemukan di classpath: " + resourcePath);
            return new ImageIcon(new java.awt.image.BufferedImage(
                    width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB));
        }
        ImageIcon original = new ImageIcon(imgUrl);
        Image scaled = original.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    /**
     * Menjalankan animasi loading (progress bar + teks status berganti),
     * lalu memanggil onFinished ketika selesai (di Event Dispatch Thread).
     * Panel ini TIDAK menutup dirinya sendiri -- yang memutuskan kapan
     * pindah ke kartu lain adalah pemanggil, lewat callback onFinished.
     */
    public void startLoading(Runnable onFinished) {
        Timer timer = new Timer(400, null);
        final int[] step = {0};
        final int totalSteps = loadingSteps.length;

        timer.addActionListener(e -> {
            step[0]++;
            int progress = (int) (((double) step[0] / totalSteps) * 100);
            progressBar.setValue(progress);

            if (step[0] < totalSteps) {
                statusLabel.setText(loadingSteps[step[0]]);
            }

            if (step[0] >= totalSteps) {
                ((Timer) e.getSource()).stop();
                if (onFinished != null) {
                    onFinished.run();
                }
            }
        });
        timer.setInitialDelay(300);
        timer.start();
    }
}