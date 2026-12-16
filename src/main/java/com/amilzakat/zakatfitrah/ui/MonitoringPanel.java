package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.PembayaranDAO;
import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.model.Pembayaran;
import com.amilzakat.zakatfitrah.model.Periode;
import com.amilzakat.zakatfitrah.model.StatusPembayaran;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * F04 - Monitoring Status Pembayaran.
 * Menampilkan daftar seluruh warga + status pembayaran pada periode yang dipilih.
 * Bisa filter Lunas / Belum Bayar, dan cari by nama / no. rumah.
 */
public class MonitoringPanel extends JPanel {

    private final MainFrame mainFrame;
    private final PeriodeDAO periodeDAO     = new PeriodeDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();

    private JComboBox<Periode> cbPeriode;
    private JTextField tfCari;
    private JComboBox<String> cbFilter;
    private JTable tabel;
    private DefaultTableModel modelTabel;
    private JLabel lblRingkasan;
    private List<Pembayaran> semuaData;

    private static final String[] KOLOM = {"No. Rumah", "Nama KK", "Jiwa Terbayar", "Metode", "Beras (kg)", "Uang (Rp)", "Tgl Bayar", "Status"};

    public MonitoringPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 10));
        setBackground(MainFrame.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        add(buatHeader(), BorderLayout.NORTH);
        add(buatTabel(), BorderLayout.CENTER);
        add(buatFooter(), BorderLayout.SOUTH);

        muatPeriode();
    }

    private JPanel buatHeader() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 6, 0));

        JLabel lbl = new JLabel("Monitoring Status Pembayaran");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPanel.setOpaque(false);

        cbPeriode = new JComboBox<>();
        cbPeriode.setPreferredSize(new Dimension(130, 28));
        cbPeriode.addActionListener(e -> muatMonitoring());

        tfCari = new JTextField(18);
        tfCari.addActionListener(e -> terapkanFilter());

        cbFilter = new JComboBox<>(new String[]{"Semua", "Lunas", "Belum Lunas", "Belum Bayar"});
        cbFilter.addActionListener(e -> terapkanFilter());

        JButton btnCari = new JButton("🔍");
        btnCari.addActionListener(e -> terapkanFilter());

        filterPanel.add(new JLabel("Periode:")); filterPanel.add(cbPeriode);
        filterPanel.add(Box.createHorizontalStrut(10));
        filterPanel.add(new JLabel("Cari:")); filterPanel.add(tfCari); filterPanel.add(btnCari);
        filterPanel.add(Box.createHorizontalStrut(10));
        filterPanel.add(new JLabel("Filter:")); filterPanel.add(cbFilter);

        p.add(lbl, BorderLayout.NORTH);
        p.add(filterPanel, BorderLayout.SOUTH);
        return p;
    }

    private JScrollPane buatTabel() {
        modelTabel = new DefaultTableModel(KOLOM, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowHeight(26);
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Renderer warna kolom status
        tabel.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) {
                    if ("Lunas".equals(val)) { setForeground(new Color(0x27AE60)); setBackground(new Color(0xD5, 0xF5, 0xE3)); }
                    else if ("Belum Lunas".equals(val)) { setForeground(new Color(0xD35400)); setBackground(new Color(0xFD, 0xEB, 0xD0)); }
                    else { setForeground(new Color(0xE74C3C)); setBackground(new Color(0xFD, 0xED, 0xEC)); }
                }
                setFont(getFont().deriveFont(Font.BOLD));
                setHorizontalAlignment(CENTER);
                return this;
            }
        });

        tabel.getColumnModel().getColumn(0).setPreferredWidth(75);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabel.getColumnModel().getColumn(7).setPreferredWidth(90);

        return new JScrollPane(tabel);
    }

    private JPanel buatFooter() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        lblRingkasan = new JLabel(" ");
        lblRingkasan.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        lblRingkasan.setForeground(new Color(0x44, 0x44, 0x44));
        p.add(lblRingkasan, BorderLayout.WEST);
        return p;
    }

    private void muatPeriode() {
        try {
            List<Periode> list = periodeDAO.semua();
            cbPeriode.removeAllItems();
            for (Periode p : list) cbPeriode.addItem(p);
            // Default pilih yang aktif
            list.stream().filter(Periode::isAktif).findFirst()
                    .ifPresent(p -> cbPeriode.setSelectedItem(p));
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal memuat periode: " + e.getMessage());
        }
    }

    private void muatMonitoring() {
        Periode p = (Periode) cbPeriode.getSelectedItem();
        if (p == null) return;
        try {
            semuaData = pembayaranDAO.monitoring(p.getIdPeriode(), "");
            terapkanFilter();
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal memuat data: " + e.getMessage());
        }
    }

    private void terapkanFilter() {
        if (semuaData == null) return;
        String keyword = tfCari.getText().trim().toLowerCase();
        String filter  = (String) cbFilter.getSelectedItem();

        List<Pembayaran> filtered = semuaData.stream()
                .filter(p -> {
                    boolean cocokKeyword = keyword.isEmpty()
                            || p.getNamaKepalaKeluarga().toLowerCase().contains(keyword)
                            || p.getNoRumah().toLowerCase().contains(keyword);
                    boolean cocokFilter = "Semua".equals(filter)
                            || ("Lunas".equals(filter) && p.getStatus() == StatusPembayaran.LUNAS)
                            || ("Belum Lunas".equals(filter) && p.getStatus() == StatusPembayaran.BELUM_LUNAS)
                            || ("Belum Bayar".equals(filter) && p.getStatus() == StatusPembayaran.BELUM_BAYAR);
                    return cocokKeyword && cocokFilter;
                })
                .collect(Collectors.toList());

        modelTabel.setRowCount(0);
        for (Pembayaran pm : filtered) {
            // Lunas maupun Belum Lunas (sebagian) sudah punya catatan pembayaran -> tampilkan datanya
            boolean lunas = pm.getStatus() != StatusPembayaran.BELUM_BAYAR;
            modelTabel.addRow(new Object[]{
                    pm.getNoRumah(),
                    pm.getNamaKepalaKeluarga(),
                    pm.getJumlahJiwa() + " / " + pm.getJumlahAnggota(),
                    lunas && pm.getMetode() != null ? pm.getMetode().getLabel() : "-",
                    lunas ? pm.getJumlahBeras().stripTrailingZeros().toPlainString() : "-",
                    lunas ? String.format("%,.0f", pm.getJumlahUang()) : "-",
                    lunas && pm.getTanggal() != null ? pm.getTanggal().toString() : "-",
                    pm.getStatus().getLabel()
            });
        }

        long lunas = filtered.stream().filter(p -> p.getStatus() == StatusPembayaran.LUNAS).count();
        long sebagian = filtered.stream().filter(p -> p.getStatus() == StatusPembayaran.BELUM_LUNAS).count();
        long belum = filtered.stream().filter(p -> p.getStatus() == StatusPembayaran.BELUM_BAYAR).count();
        lblRingkasan.setText(String.format("  Total: %d warga  |  ✅ Lunas: %d  |  ⏳ Belum Lunas: %d  |  ❌ Belum Bayar: %d",
                filtered.size(), lunas, sebagian, belum));
    }
}
