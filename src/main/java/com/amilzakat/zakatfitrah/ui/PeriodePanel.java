package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.model.Periode;
import com.amilzakat.zakatfitrah.model.StatusPeriode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * F02 - Kelola Periode Zakat.
 * Amil dapat menambah periode per tahun dan menentukan periode aktif.
 */
public class PeriodePanel extends JPanel {

    private final MainFrame mainFrame;
    private final PeriodeDAO periodeDAO = new PeriodeDAO();

    private JTable tabel;
    private DefaultTableModel modelTabel;
    private List<Periode> dataPeriode;

    private static final String[] KOLOM = {"Tahun", "Status"};

    public PeriodePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(MainFrame.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        add(buatHeader(), BorderLayout.NORTH);
        add(buatTabel(), BorderLayout.CENTER);
        add(buatTombol(), BorderLayout.SOUTH);

        muatData();
    }

    private JPanel buatHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 14, 0));
        JLabel lbl = new JLabel("Kelola Periode Zakat");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        p.add(lbl, BorderLayout.WEST);
        return p;
    }

    private JScrollPane buatTabel() {
        modelTabel = new DefaultTableModel(KOLOM, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowHeight(28);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        tabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));

        // Warna baris Aktif
        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel,
                                                           boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel && dataPeriode != null && row < dataPeriode.size()
                        && dataPeriode.get(row).isAktif()) {
                    setBackground(new Color(0xD5, 0xF5, 0xE3));
                    setForeground(new Color(0x1E, 0x88, 0x45));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (!sel) {
                    setBackground(Color.WHITE);
                    setForeground(Color.BLACK);
                    setFont(getFont().deriveFont(Font.PLAIN));
                }
                return this;
            }
        });

        tabel.getColumnModel().getColumn(0).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(120);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setPreferredSize(new Dimension(0, 280));
        return scroll;
    }

    private JPanel buatTombol() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        p.setOpaque(false);

        JButton btnTambah  = tombol("➕ Tambah Periode", new Color(0x27AE60));
        JButton btnAktifkan = tombol("✅ Jadikan Aktif",  new Color(0x2980B9));
        JButton btnHapus   = tombol("🗑 Hapus",          new Color(0xE74C3C));

        btnTambah.addActionListener(e -> dialogTambah());
        btnAktifkan.addActionListener(e -> jadikanAktif());
        btnHapus.addActionListener(e -> hapus());

        p.add(btnTambah); p.add(btnAktifkan); p.add(btnHapus);
        return p;
    }

    private JButton tombol(String teks, Color warna) {
        JButton btn = new JButton(teks);
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.putClientProperty("JButton.margin", new Insets(10,20, 10, 20));
        btn.setMargin(new Insets(4, 10, 4, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void muatData() {
        try {
            dataPeriode = periodeDAO.semua();
            modelTabel.setRowCount(0);
            for (Periode p : dataPeriode) {
                modelTabel.addRow(new Object[]{p.getTahun(), p.getStatus().getLabel()});
            }
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal memuat data periode:\n" + e.getMessage());
        }
    }

    private Periode getTerpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0) { MainFrame.showError(this, "Pilih periode terlebih dahulu."); return null; }
        return dataPeriode.get(row);
    }

    private void dialogTambah() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Tambah Periode", true);
        dlg.setSize(300, 180);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(new EmptyBorder(18, 18, 10, 18));

        int tahunSekarang = java.time.Year.now().getValue();
        JSpinner spTahun = new JSpinner(new SpinnerNumberModel(tahunSekarang, 2000, 2100, 1));
        spTahun.setEditor(new JSpinner.NumberEditor(spTahun, "#"));
        JCheckBox cbAktif = new JCheckBox("Jadikan Aktif");

        form.add(new JLabel("Tahun:")); form.add(spTahun);
        form.add(new JLabel(""));       form.add(cbAktif);

        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnBatal  = new JButton("Batal");
        btnSimpan.setBackground(new Color(0x27AE60)); btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);
        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            int tahun = (int) spTahun.getValue();
            StatusPeriode status = cbAktif.isSelected() ? StatusPeriode.AKTIF : StatusPeriode.TIDAK_AKTIF;
            try {
                periodeDAO.tambah(new Periode(tahun, status));
                MainFrame.showInfo(dlg, "Periode " + tahun + " berhasil ditambahkan.");
                dlg.dispose();
                muatData();
                mainFrame.refreshPeriodeAktif();
            } catch (SQLException ex) {
                MainFrame.showError(dlg, "Gagal: " + ex.getMessage());
            }
        });
        btnP.add(btnBatal); btnP.add(btnSimpan);

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnP, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void jadikanAktif() {
        Periode p = getTerpilih();
        if (p == null) return;
        if (p.isAktif()) { MainFrame.showInfo(this, "Periode ini sudah aktif."); return; }
        if (!MainFrame.konfirmasi(this, "Jadikan periode " + p.getTahun() + " sebagai periode aktif?")) return;
        try {
            periodeDAO.jadikanAktif(p.getIdPeriode());
            muatData();
            mainFrame.refreshPeriodeAktif();
            MainFrame.showInfo(this, "Periode " + p.getTahun() + " sekarang aktif.");
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal: " + e.getMessage());
        }
    }

    private void hapus() {
        Periode p = getTerpilih();
        if (p == null) return;
        if (p.isAktif()) { MainFrame.showError(this, "Tidak bisa menghapus periode yang sedang aktif."); return; }
        if (!MainFrame.konfirmasi(this, "Hapus periode " + p.getTahun() + "?\n" +
                "Seluruh data pembayaran & distribusi pada periode ini juga akan terhapus.")) return;
        try {
            periodeDAO.hapus(p.getIdPeriode());
            muatData();
            MainFrame.showInfo(this, "Periode berhasil dihapus.");
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal: " + e.getMessage());
        }
    }
}
