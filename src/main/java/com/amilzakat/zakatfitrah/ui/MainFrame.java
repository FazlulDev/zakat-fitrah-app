package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.model.Periode;
import com.amilzakat.zakatfitrah.ui.theme.Components;
import com.amilzakat.zakatfitrah.ui.theme.Icons;
import com.amilzakat.zakatfitrah.ui.theme.RoundedPanel;
import com.amilzakat.zakatfitrah.ui.theme.Theme;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Jendela utama: sidebar navigasi, header halaman, dan area konten.
 */
public class MainFrame extends JFrame {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final Map<String, PageEntry> pages = new LinkedHashMap<>();

    private final JLabel pageTitle = new JLabel();
    private final JLabel pageDescription = new JLabel();
    private final JLabel periodLabel = new JLabel("-");
    private final PeriodeDAO periodeDAO = new PeriodeDAO();

    private final Sidebar sidebar;

    private record PageEntry(String title, String description, JComponent panel) {
    }

    public MainFrame() {
        setTitle("Zakat Fitrah — Sistem Informasi Pengelolaan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1360, 860);
        setLocationRelativeTo(null);

        content.setBackground(Theme.BG);

        sidebar = new Sidebar(this::showPage);
        sidebar.addGroup("MENU UTAMA");
        sidebar.addItem("dashboard", "Dashboard", "dashboard");
        sidebar.addItem("warga", "Data Warga", "users");
        sidebar.addItem("periode", "Periode Zakat", "calendar");
        sidebar.addGroup("TRANSAKSI");
        sidebar.addItem("pembayaran", "Pembayaran", "wallet");
        sidebar.addItem("mustahik", "Mustahik", "gift");
        sidebar.addItem("distribusi", "Distribusi", "send");
        sidebar.addGroup("LAPORAN");
        sidebar.addItem("laporan", "Laporan", "report");
        sidebar.addFooter(DatabaseConnection.getDatabaseName());

        addPage("dashboard", new DashboardPanel(),
                "Dashboard", "Ringkasan kondisi zakat fitrah pada periode aktif.");
        addPage("warga", new WargaPanel(),
                "Data Warga", "Kelola data kepala keluarga dan jumlah anggota.");
        addPage("periode", new PeriodePanel(),
                "Periode Zakat", "Atur tahun zakat dan tentukan satu periode aktif.");
        addPage("pembayaran", new PembayaranPanel(),
                "Pembayaran", "Catat pembayaran zakat fitrah dan pantau status warga.");
        addPage("mustahik", new MustahikPanel(),
                "Mustahik", "Kelola penerima zakat berdasarkan delapan asnaf.");
        addPage("distribusi", new DistribusiPanel(),
                "Distribusi", "Salurkan zakat kepada mustahik dan pantau realisasinya.");
        addPage("laporan", new LaporanPanel(),
                "Laporan", "Cetak rekap pembayaran dan distribusi yang siap administrasi.");

        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(Theme.BG);
        shell.add(sidebar, BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG);
        main.add(header(), BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        shell.add(main, BorderLayout.CENTER);

        setContentPane(shell);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                DatabaseConnection.closeConnection();
            }
        });

        showPage("dashboard");
    }

    private void addPage(String key, JComponent panel, String title, String description) {
        content.add(panel, key);
        pages.put(key, new PageEntry(title, description, panel));
    }

    private JComponent header() {
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(Theme.CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 26, 14, 26)));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        pageTitle.setFont(Theme.font(Font.BOLD, 17f));
        pageTitle.setForeground(Theme.TEXT);
        pageTitle.setAlignmentX(LEFT_ALIGNMENT);
        pageDescription.setFont(Theme.SMALL);
        pageDescription.setForeground(Theme.TEXT_SECONDARY);
        pageDescription.setAlignmentX(LEFT_ALIGNMENT);
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(3));
        titles.add(pageDescription);
        header.add(titles, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        right.add(chip("calendar", periodLabel, Theme.EMERALD));
        LocalDate today = LocalDate.now();
        String dateText = today.format(DateTimeFormatter
                .ofPattern("EEEE, d MMMM yyyy", LOCALE_ID));
        right.add(chip("clock", new JLabel(dateText), Theme.GOLD));

        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel chip(String iconName, JLabel label, java.awt.Color iconColor) {
        RoundedPanel chip = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        chip.setArc(18);
        chip.setShadow(false);
        chip.setCardBorder(false);
        chip.setFill(Theme.BG_ALT);
        chip.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 13));
        chip.add(new JLabel(Icons.of(iconName, 14, iconColor)));
        label.setFont(Theme.font(Font.BOLD, 11.5f));
        label.setForeground(Theme.TEXT_SECONDARY);
        chip.add(label);
        return chip;
    }

    private void showPage(String key) {
        PageEntry page = pages.get(key);
        if (page == null) {
            return;
        }
        cardLayout.show(content, key);
        sidebar.setActive(key);
        pageTitle.setText(page.title());
        pageDescription.setText(page.description());

        if (page.panel() instanceof Refreshable refreshable) {
            try {
                refreshable.refreshData();
            } catch (SQLException e) {
                UIUtils.error(this, "Gagal memuat data " + page.title() + ".", e);
            }
        }
        refreshPeriod();
    }

    private void refreshPeriod() {
        try {
            Periode aktif = periodeDAO.findAktif();
            periodLabel.setText(aktif == null
                    ? "Belum ada periode aktif"
                    : "Periode aktif " + aktif.getTahun());
        } catch (SQLException e) {
            periodLabel.setText("Database tidak terhubung");
        }
    }
}
