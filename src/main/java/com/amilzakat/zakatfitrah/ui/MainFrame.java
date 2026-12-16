package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.model.Periode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * Jendela utama aplikasi. Terdiri dari:
 *   - Header: judul aplikasi + info periode aktif
 *   - Sidebar kiri: tombol navigasi ke setiap modul
 *   - Area konten (kanan): menampilkan panel modul yang dipilih
 *
 * Ditambah: kartu loading (LoadingPanel) yang tampil terlebih dahulu
 * lewat CardLayout, lalu bertukar mulus ke kartu utama tanpa window
 * berpindah/berkedip.
 */
public class MainFrame extends JFrame {

    // ---- Warna tema ----
    static final Color SIDEBAR_BG   = new Color(0x1B, 0x6C, 0x3A);  // hijau tua
    static final Color SIDEBAR_HOVER = new Color(0x14, 0x52, 0x2C);  // hijau lebih gelap
    static final Color HEADER_BG    = new Color(0x22, 0x8B, 0x4A);  // hijau terang
    static final Color CONTENT_BG   = new Color(0xEF, 0xF6, 0xF2);  // abu muda
    static final Color BTN_ACTIVE   = new Color(0xFF, 0xFF, 0xFF, 60); // putih transparan

    // ---- CardLayout untuk loading <-> tampilan utama ----
    private static final String CARD_LOADING = "loading";
    private static final String CARD_MAIN    = "main";

    private CardLayout cardLayout;
    private JPanel rootPanel;

    JPanel contentArea;
    JLabel labelPeriodeAktif;
    JButton btnAktif;

    private final PeriodeDAO periodeDAO = new PeriodeDAO();

    public MainFrame() {
        Tema.pasang();
        setTitle("Aplikasi Pengelolaan Zakat Fitrah");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        // Siapkan dua "kartu": loading dan tampilan utama (header+sidebar+konten)
        cardLayout = new CardLayout();
        rootPanel = new JPanel(cardLayout);

        LoadingPanel loadingPanel = new LoadingPanel();
        JPanel mainPanel = buatMainPanel();

        rootPanel.add(loadingPanel, CARD_LOADING);
        rootPanel.add(mainPanel, CARD_MAIN);

        setContentPane(rootPanel);
        cardLayout.show(rootPanel, CARD_LOADING);

        // Siapkan konten dashboard & data periode di belakang layar,
        // sementara kartu loading masih tampil di layar.
        tampilPanel(new DashboardPanel(this));
        refreshPeriodeAktif();

        // Setelah animasi loading selesai, baru pindah ke kartu utama.
        loadingPanel.startLoading(() -> cardLayout.show(rootPanel, CARD_MAIN));
    }

    /** Merakit tampilan utama (header + sidebar + area konten) dalam satu panel. */
    private JPanel buatMainPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(buatHeader(), BorderLayout.NORTH);
        panel.add(buatSidebar(), BorderLayout.WEST);
        panel.add(buatContentArea(), BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // Header
    // =========================================================================
    private JPanel buatHeader() {
        JPanel header = Tema.latar(new BorderLayout(), Tema.ZAMRUD, Tema.DAUN, false);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        header.setPreferredSize(new Dimension(0, 65));

        // Kiri: judul
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel lblJudul = new JLabel("AmilPro");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Sistem Pengelolaan Zakat Fitrah");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(new Color(230, 230, 230));

        titlePanel.add(lblJudul);
        titlePanel.add(lblSub);

        // Kanan: periode aktif
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        labelPeriodeAktif = new JLabel("Periode: -");
        labelPeriodeAktif.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        labelPeriodeAktif.setForeground(Color.WHITE);

        rightPanel.add(labelPeriodeAktif);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    // =========================================================================
    // Sidebar
    // =========================================================================
    private JPanel buatSidebar() {
        JPanel sidebar = Tema.latar(null, new Color(0x0B4F3A), new Color(0x062E22), true);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(new EmptyBorder(10, 0, 10, 0));

        sidebar.add(menuButton("🏠  Dashboard",        "dashboard"));
        sidebar.add(menuButton("👥  Data Warga",       "warga"));
        sidebar.add(menuButton("📅  Periode Zakat",    "periode"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(separator("TRANSAKSI"));
        sidebar.add(menuButton("💳  Pembayaran",       "pembayaran"));
        sidebar.add(menuButton("📊  Monitoring",       "monitoring"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(separator("DISTRIBUSI"));
        sidebar.add(menuButton("🤲  Data Mustahik",    "mustahik"));
        sidebar.add(menuButton("📦  Distribusi Zakat", "distribusi"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(separator("LAPORAN"));
        sidebar.add(menuButton("📄  Lap. Pembayaran",  "laporan_bayar"));
        sidebar.add(menuButton("📋  Lap. Distribusi",  "laporan_dist"));
        sidebar.add(menuButton("⚙️  Pengaturan Laporan", "pengaturan"));

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JButton menuButton(String teks, String id) {
        JButton btn = new JButton(teks);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.setPreferredSize(new Dimension(210, 36));
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btn.setForeground(Color.white);
        btn.setBackground(SIDEBAR_BG);
        btn.setBorder(new EmptyBorder(0, 18, 0, 0));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(SIDEBAR_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(SIDEBAR_BG);
            }
        });

        btn.addActionListener(e -> navigasi(id));
        btn.putClientProperty("menu", id);
        btn.setUI(new Tema.Tombol());
        return btn;
    }

    private JLabel separator(String teks) {
        JLabel lbl = new JLabel("  " + teks);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(new Color(180, 220, 180));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        lbl.setBorder(new EmptyBorder(4, 10, 2, 0));
        return lbl;
    }

    // =========================================================================
    // Area konten
    // =========================================================================
    private JScrollPane buatContentArea() {
        contentArea = new Tema.Konten();
        contentArea.setBackground(CONTENT_BG);

        JScrollPane scroll = new JScrollPane(contentArea);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    // =========================================================================
    // Navigasi
    // =========================================================================
    public void navigasi(String id) {
        Tema.menuAktif = id;
        repaint();
        switch (id) {
            case "dashboard"    -> tampilPanel(new DashboardPanel(this));
            case "warga"        -> tampilPanel(new WargaPanel(this));
            case "periode"      -> tampilPanel(new PeriodePanel(this));
            case "pembayaran"   -> tampilPanel(new PembayaranPanel(this));
            case "monitoring"   -> tampilPanel(new MonitoringPanel(this));
            case "mustahik"     -> tampilPanel(new MustahikPanel(this));
            case "distribusi"   -> tampilPanel(new DistribusiPanel(this));
            case "laporan_bayar"-> tampilPanel(new LaporanPembayaranPanel(this));
            case "laporan_dist" -> tampilPanel(new LaporanDistribusiPanel(this));
            case "pengaturan"   -> tampilPanel(new PengaturanLaporanPanel(this));
        }
    }

    public void tampilPanel(JPanel panel) {
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        Tema.hias(panel);
        ((Tema.Konten) contentArea).mulai();
        contentArea.revalidate();
        contentArea.repaint();
    }

    // =========================================================================
    // Utilitas untuk child panel
    // =========================================================================
    public void refreshPeriodeAktif() {
        try {
            Periode p = periodeDAO.cariAktif();
            if (p != null) {
                labelPeriodeAktif.setText("Periode Aktif: " + p.getTahun());
            } else {
                labelPeriodeAktif.setText("Periode Aktif: (belum diset)");
            }
        } catch (SQLException e) {
            labelPeriodeAktif.setText("Periode Aktif: error");
        }
    }

    /** Memunculkan dialog error standar. */
    public static void showError(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Memunculkan dialog info standar. */
    public static void showInfo(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Mengembalikan true jika user menekan "Ya". */
    public static boolean konfirmasi(Component parent, String pesan) {
        return JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}