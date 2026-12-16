package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.DistribusiDAO;
import com.amilzakat.zakatfitrah.dao.MustahikDAO;
import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.model.Distribusi;
import com.amilzakat.zakatfitrah.model.Mustahik;
import com.amilzakat.zakatfitrah.model.Periode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * F06 - Distribusi Zakat kepada Mustahik.
 */
public class DistribusiPanel extends JPanel {

    private final MainFrame mainFrame;
    private final PeriodeDAO periodeDAO     = new PeriodeDAO();
    private final MustahikDAO mustahikDAO   = new MustahikDAO();
    private final DistribusiDAO distribusiDAO = new DistribusiDAO();

    private JComboBox<Periode> cbPeriode;
    private JTable tabel;
    private DefaultTableModel modelTabel;
    private List<Distribusi> dataDistribusi;
    private JLabel lblRingkasan;

    public DistribusiPanel(MainFrame mainFrame) {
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

        JLabel lbl = new JLabel("Distribusi Zakat");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        baris.setOpaque(false);
        cbPeriode = new JComboBox<>();
        cbPeriode.setPreferredSize(new Dimension(130, 28));
        cbPeriode.addActionListener(e -> muatDistribusi());

        JButton btnTambah = tombol("➕ Catat Distribusi", new Color(0x27AE60));
        JButton btnHapus  = tombol("🗑 Hapus",           new Color(0xE74C3C));
        btnTambah.addActionListener(e -> dialogCatat());
        btnHapus.addActionListener(e -> hapus());

        baris.add(new JLabel("Periode:")); baris.add(cbPeriode);
        baris.add(Box.createHorizontalStrut(12));
        baris.add(btnTambah); baris.add(btnHapus);

        p.add(lbl, BorderLayout.NORTH);
        p.add(baris, BorderLayout.SOUTH);
        return p;
    }

    private JScrollPane buatTabel() {
        modelTabel = new DefaultTableModel(
                new String[]{"Tgl Distribusi", "Mustahik", "Kategori", "Beras (kg)", "Uang (Rp)", "Keterangan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowHeight(26);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabel.getColumnModel().getColumn(1).setPreferredWidth(160);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(180);
        return new JScrollPane(tabel);
    }

    private JPanel buatFooter() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        lblRingkasan = new JLabel(" ");
        lblRingkasan.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        p.add(lblRingkasan, BorderLayout.WEST);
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

    private void muatPeriode() {
        try {
            List<Periode> list = periodeDAO.semua();
            cbPeriode.removeAllItems();
            for (Periode p : list) cbPeriode.addItem(p);
            list.stream().filter(Periode::isAktif).findFirst()
                    .ifPresent(p -> cbPeriode.setSelectedItem(p));
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal memuat periode: " + e.getMessage());
        }
    }

    private void muatDistribusi() {
        Periode p = (Periode) cbPeriode.getSelectedItem();
        if (p == null) return;
        try {
            dataDistribusi = distribusiDAO.semuaByPeriode(p.getIdPeriode());
            modelTabel.setRowCount(0);
            BigDecimal totalBeras = BigDecimal.ZERO;
            BigDecimal totalUang  = BigDecimal.ZERO;
            for (Distribusi d : dataDistribusi) {
                modelTabel.addRow(new Object[]{
                        d.getTanggal().toString(),
                        d.getNamaMustahik(),
                        d.getKategoriMustahik().getLabel(),
                        d.getJumlahBeras().stripTrailingZeros().toPlainString(),
                        String.format("%,.0f", d.getJumlahUang()),
                        d.getKeterangan()
                });
                totalBeras = totalBeras.add(d.getJumlahBeras());
                totalUang  = totalUang.add(d.getJumlahUang());
            }
            lblRingkasan.setText(String.format("  Total distribusi: %d penerima  |  Beras: %s kg  |  Uang: Rp %,.0f",
                    dataDistribusi.size(), totalBeras.stripTrailingZeros().toPlainString(), totalUang));
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal memuat distribusi: " + e.getMessage());
        }
    }

    private void dialogCatat() {
        Periode periode = (Periode) cbPeriode.getSelectedItem();
        if (periode == null) { MainFrame.showError(this, "Pilih periode terlebih dahulu."); return; }

        List<Mustahik> listMustahik;
        try { listMustahik = mustahikDAO.semua(); }
        catch (SQLException e) { MainFrame.showError(this, "Gagal memuat mustahik: " + e.getMessage()); return; }
        if (listMustahik.isEmpty()) { MainFrame.showError(this, "Belum ada data mustahik. Tambahkan dulu di menu Mustahik."); return; }

        // Sembunyikan mustahik yang sudah menerima distribusi pada periode ini (id maupun nama sama),
        // serta buang nama ganda pada data lama, agar tidak ada nama dobel di distribusi.
        java.util.Set<Integer> sudahId = new java.util.HashSet<>();
        java.util.Set<String> sudahNama = new java.util.HashSet<>();
        try {
            for (Distribusi dd : distribusiDAO.semuaByPeriode(periode.getIdPeriode())) {
                sudahId.add(dd.getIdMustahik());
                if (dd.getNamaMustahik() != null) sudahNama.add(dd.getNamaMustahik().trim().toLowerCase());
            }
        } catch (SQLException e) { MainFrame.showError(this, "Gagal memeriksa distribusi: " + e.getMessage()); return; }
        List<Mustahik> tersedia = new java.util.ArrayList<>();
        for (Mustahik mm : listMustahik) {
            String nm = mm.getNama() == null ? "" : mm.getNama().trim().toLowerCase();
            if (sudahId.contains(mm.getIdMustahik()) || sudahNama.contains(nm)) continue;
            sudahNama.add(nm);
            tersedia.add(mm);
        }
        if (tersedia.isEmpty()) {
            MainFrame.showInfo(this, "Semua mustahik sudah menerima distribusi pada periode " + periode.getTahun()
                    + ".\nTambahkan mustahik baru di menu Data Mustahik jika masih ada penerima lain.");
            return;
        }
        listMustahik = tersedia;

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Catat Distribusi Zakat", true);
        dlg.setSize(420, 320);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.setBorder(new EmptyBorder(16, 16, 8, 16));

        JComboBox<Mustahik> cbMustahik = new JComboBox<>(listMustahik.toArray(new Mustahik[0]));
        JLabel lblPeriode = new JLabel(String.valueOf(periode.getTahun()));
        JTextField tfBeras = new JTextField("0");
        JTextField tfUang  = new JTextField("0");
        JTextField tfKet   = new JTextField();

        form.add(new JLabel("Periode:"));      form.add(lblPeriode);
        form.add(new JLabel("Mustahik:"));    form.add(cbMustahik);
        form.add(new JLabel("Beras(kg):"));   form.add(tfBeras);
        form.add(new JLabel("Uang(Rp):"));    form.add(tfUang);
        form.add(new JLabel("Keterangan:"));   form.add(tfKet);

        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSimpan = new JButton("Simpan"); JButton btnBatal = new JButton("Batal");
        btnSimpan.setBackground(new Color(0x27AE60)); btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);
        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                Mustahik m = (Mustahik) cbMustahik.getSelectedItem();
                BigDecimal beras = new BigDecimal(tfBeras.getText().replace(",", ".").trim());
                BigDecimal uang  = new BigDecimal(tfUang.getText().replace(",", ".").trim());
                Distribusi d = new Distribusi(m.getIdMustahik(), periode.getIdPeriode(),
                        LocalDate.now(), beras, uang, tfKet.getText().trim());
                distribusiDAO.tambah(d);
                MainFrame.showInfo(dlg, "Distribusi berhasil dicatat.");
                dlg.dispose();
                muatDistribusi();
            } catch (NumberFormatException ex) {
                MainFrame.showError(dlg, "Format angka tidak valid.");
            } catch (SQLException ex) {
                MainFrame.showError(dlg, "Gagal: " + ex.getMessage());
            }
        });
        btnP.add(btnBatal); btnP.add(btnSimpan);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnP, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void hapus() {
        int row = tabel.getSelectedRow();
        if (row < 0) { MainFrame.showError(this, "Pilih data distribusi terlebih dahulu."); return; }
        if (!MainFrame.konfirmasi(this, "Hapus catatan distribusi ini?")) return;
        try {
            distribusiDAO.hapus(dataDistribusi.get(row).getIdDistribusi());
            muatDistribusi();
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal: " + e.getMessage());
        }
    }
}
