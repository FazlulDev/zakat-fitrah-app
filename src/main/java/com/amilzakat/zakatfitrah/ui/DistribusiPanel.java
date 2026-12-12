package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.DistribusiDAO;
import com.amilzakat.zakatfitrah.dao.MustahikDAO;
import com.amilzakat.zakatfitrah.dao.PembayaranDAO;
import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.model.Distribusi;
import com.amilzakat.zakatfitrah.model.Mustahik;
import com.amilzakat.zakatfitrah.model.Pembayaran;
import com.amilzakat.zakatfitrah.model.Periode;
import com.amilzakat.zakatfitrah.ui.theme.BadgeRenderer;
import com.amilzakat.zakatfitrah.ui.theme.Components;
import com.amilzakat.zakatfitrah.ui.theme.FormDialog;
import com.amilzakat.zakatfitrah.ui.theme.StatCard;
import com.amilzakat.zakatfitrah.ui.theme.TableCard;
import com.amilzakat.zakatfitrah.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Modul distribusi zakat ke mustahik (F06).
 */
public class DistribusiPanel extends ModulePanel {

    private final DistribusiDAO distribusiDAO = new DistribusiDAO();
    private final MustahikDAO mustahikDAO = new MustahikDAO();
    private final PeriodeDAO periodeDAO = new PeriodeDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();

    private final JComboBox<Periode> periodeCombo = new JComboBox<>();
    private final DefaultTableModel tableModel = UIUtils.createTableModel(
            "ID", "Tanggal", "Mustahik", "Kategori", "Beras (kg)", "Uang", "Keterangan");
    private final JTable table = new JTable(tableModel);
    private final JLabel summaryLabel = new JLabel(" ");

    private final StatCard cardTransaksi = new StatCard("Transaksi", "send", Theme.INFO);
    private final StatCard cardBeras = new StatCard("Beras Tersalur", "rice", Theme.EMERALD);
    private final StatCard cardUang = new StatCard("Uang Tersalur", "coins", Theme.GOLD);
    private final StatCard cardSisa = new StatCard("Beras Tersisa", "dashboard", Theme.WARNING);

    private final TableCard tableCard;

    private List<Distribusi> currentData = new ArrayList<>();
    private boolean loadingPeriods;

    public DistribusiPanel() {
        super();

        Components.styleTable(table);
        tableCard = new TableCard(table, Components.emptyState(
                "send", "Belum ada distribusi",
                "Catat penyaluran zakat pada periode yang dipilih."));
        table.removeColumn(table.getColumnModel().getColumn(0));
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(2).setCellRenderer(new BadgeRenderer());
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(180);

        periodeCombo.setPreferredSize(new Dimension(150, 36));

        JButton edit = Components.secondary("Edit", "edit");
        JButton delete = Components.danger("Hapus", "trash");
        JButton refresh = Components.iconButton("refresh", "Muat ulang data");
        JButton add = Components.primary("Tambah Distribusi", "plus");

        JPanel toolbar = Components.toolbar(periodeCombo, edit, delete, refresh, add);

        summaryLabel.setFont(Theme.SMALL);
        summaryLabel.setForeground(Theme.TEXT_SECONDARY);
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 0, 0));

        JPanel tableSection = new JPanel(new BorderLayout(0, 8));
        tableSection.setOpaque(false);
        tableSection.add(tableCard, BorderLayout.CENTER);
        tableSection.add(summaryLabel, BorderLayout.SOUTH);

        buildStandardBody(
                Components.statsRow(cardTransaksi, cardBeras, cardUang, cardSisa),
                toolbar,
                tableSection);

        periodeCombo.addActionListener(e -> {
            if (!loadingPeriods) {
                reloadTable();
            }
        });
        refresh.addActionListener(e -> reloadTable());
        add.addActionListener(e -> showForm(null));
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
    }

    private void reloadTable() {
        try {
            loadTable();
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal memuat data distribusi.", e);
        }
    }

    @Override
    public void refreshData() throws SQLException {
        reloadPeriods();
        loadTable();
    }

    private void reloadPeriods() throws SQLException {
        Integer selectedId = periodeCombo.getSelectedItem() instanceof Periode p
                ? p.getIdPeriode() : null;
        List<Periode> list = periodeDAO.findAll();

        loadingPeriods = true;
        try {
            periodeCombo.removeAllItems();
            for (Periode p : list) {
                periodeCombo.addItem(p);
            }
            if (list.isEmpty()) {
                return;
            }
            boolean found = false;
            if (selectedId != null) {
                for (int i = 0; i < periodeCombo.getItemCount(); i++) {
                    if (periodeCombo.getItemAt(i).getIdPeriode() == selectedId) {
                        periodeCombo.setSelectedIndex(i);
                        found = true;
                        break;
                    }
                }
            }
            if (!found) {
                Periode aktif = null;
                for (Periode p : list) {
                    if (p.isAktif()) {
                        aktif = p;
                    }
                }
                periodeCombo.setSelectedItem(aktif != null ? aktif : list.get(0));
            }
        } finally {
            loadingPeriods = false;
        }
    }

    private void loadTable() throws SQLException {
        Periode periode = selectedPeriode();
        tableModel.setRowCount(0);
        if (periode == null) {
            currentData = new ArrayList<>();
            cardTransaksi.setValue("-");
            cardBeras.setValue("-");
            cardUang.setValue("-");
            cardSisa.setValue("-");
            summaryLabel.setText("Belum ada periode zakat. Tambahkan periode terlebih dahulu.");
            tableCard.setEmpty(true);
            return;
        }

        List<Distribusi> list = distribusiDAO.findByPeriode(periode.getIdPeriode());
        currentData = list;
        BigDecimal beras = BigDecimal.ZERO;
        BigDecimal uang = BigDecimal.ZERO;
        for (Distribusi distribusi : list) {
            tableModel.addRow(new Object[]{
                    distribusi.getIdDistribusi(),
                    distribusi.getTanggal() == null ? "" : distribusi.getTanggal().toString(),
                    UIUtils.text(distribusi.getNamaMustahik()),
                    UIUtils.text(distribusi.getKategori()),
                    UIUtils.formatKg(distribusi.getJumlahBeras()),
                    UIUtils.formatRupiah(distribusi.getJumlahUang()),
                    UIUtils.text(distribusi.getKeterangan())
            });
            beras = beras.add(distribusi.getJumlahBeras());
            uang = uang.add(distribusi.getJumlahUang());
        }
        tableCard.setEmpty(list.isEmpty());
        updateSummary(periode, beras, uang);
    }

    private void updateSummary(Periode periode, BigDecimal tersalurBeras,
                               BigDecimal tersalurUang) throws SQLException {
        BigDecimal terkumpulBeras = BigDecimal.ZERO;
        BigDecimal terkumpulUang = BigDecimal.ZERO;
        for (Pembayaran pembayaran : pembayaranDAO.findByPeriode(periode.getIdPeriode(), null)) {
            terkumpulBeras = terkumpulBeras.add(pembayaran.getJumlahBeras());
            terkumpulUang = terkumpulUang.add(pembayaran.getJumlahUang());
        }
        BigDecimal sisaBeras = terkumpulBeras.subtract(tersalurBeras);
        BigDecimal sisaUang = terkumpulUang.subtract(tersalurUang);

        cardTransaksi.setValue(String.valueOf(currentData.size()));
        cardBeras.setValue(UIUtils.formatKg(tersalurBeras) + " kg");
        cardUang.setValue(UIUtils.formatRupiahCompact(tersalurUang));
        cardSisa.setValue(UIUtils.formatKg(sisaBeras) + " kg");

        summaryLabel.setText(String.format(
                "Terkumpul: %s kg / %s   •   Tersalur: %s kg / %s   •   Sisa: %s kg / %s",
                UIUtils.formatKg(terkumpulBeras), UIUtils.formatRupiah(terkumpulUang),
                UIUtils.formatKg(tersalurBeras), UIUtils.formatRupiah(tersalurUang),
                UIUtils.formatKg(sisaBeras), UIUtils.formatRupiah(sisaUang)));
    }

    private Periode selectedPeriode() {
        return periodeCombo.getSelectedItem() instanceof Periode p ? p : null;
    }

    private void editSelected() {
        int row = UIUtils.selectedModelRow(table);
        if (row < 0 || row >= currentData.size()) {
            UIUtils.info(this, "Pilih data distribusi yang ingin diedit.");
            return;
        }
        try {
            Distribusi fresh = distribusiDAO.findById(currentData.get(row).getIdDistribusi());
            if (fresh != null) {
                showForm(fresh);
            }
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal mengambil data distribusi.", e);
        }
    }

    private void deleteSelected() {
        int row = UIUtils.selectedModelRow(table);
        if (row < 0 || row >= currentData.size()) {
            UIUtils.info(this, "Pilih data distribusi yang ingin dihapus.");
            return;
        }
        Distribusi selected = currentData.get(row);
        if (!UIUtils.confirm(this, "Hapus distribusi untuk \""
                + UIUtils.text(selected.getNamaMustahik()) + "\"?")) {
            return;
        }
        try {
            distribusiDAO.delete(selected.getIdDistribusi());
            refreshData();
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal menghapus distribusi.", e);
        }
    }

    private void showForm(Distribusi existing) {
        Periode periode = selectedPeriode();
        if (periode == null) {
            UIUtils.info(this, "Pilih periode terlebih dahulu.");
            return;
        }

        List<Mustahik> mustahikList;
        try {
            mustahikList = mustahikDAO.findAll();
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal memuat data mustahik.", e);
            return;
        }
        if (mustahikList.isEmpty()) {
            UIUtils.info(this, "Belum ada data mustahik. Tambahkan data mustahik terlebih dahulu.");
            return;
        }

        JComboBox<Mustahik> mustahikCombo = new JComboBox<>(mustahikList.toArray(new Mustahik[0]));
        if (existing != null) {
            for (int i = 0; i < mustahikCombo.getItemCount(); i++) {
                if (mustahikCombo.getItemAt(i).getIdMustahik() == existing.getIdMustahik()) {
                    mustahikCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        JTextField tanggalField = new JTextField(
                existing != null && existing.getTanggal() != null
                        ? existing.getTanggal().toString() : UIUtils.today());
        JTextField berasField = new JTextField(
                existing != null ? UIUtils.formatKg(existing.getJumlahBeras()) : "");
        JTextField uangField = new JTextField(
                existing != null ? UIUtils.formatKg(existing.getJumlahUang()) : "");
        JTextField keteranganField = new JTextField(
                existing == null ? "" : UIUtils.text(existing.getKeterangan()));

        FormDialog dialog = new FormDialog(window(),
                existing == null ? "Tambah Distribusi" : "Edit Distribusi",
                "Periode " + periode.getTahun() + " • " + periode);
        dialog.addField("Mustahik *", mustahikCombo);
        dialog.addField("Tanggal (yyyy-MM-dd) *", tanggalField);
        dialog.addField("Jumlah Beras (kg)", berasField, "Contoh: 2,5");
        dialog.addField("Jumlah Uang (Rp)", uangField, "Contoh: 45000");
        dialog.addField("Keterangan", keteranganField);
        dialog.addNote("Isi minimal salah satu: beras atau uang.");

        dialog.setSubmitHandler(() -> {
            Mustahik mustahik = (Mustahik) mustahikCombo.getSelectedItem();
            if (mustahik == null) {
                return "Pilih mustahik terlebih dahulu.";
            }

            Date tanggal;
            BigDecimal beras;
            BigDecimal uang;
            try {
                tanggal = UIUtils.parseDate(tanggalField.getText());
                beras = UIUtils.parseBigDecimal(berasField.getText());
                uang = UIUtils.parseBigDecimal(uangField.getText());
            } catch (IllegalArgumentException e) {
                return e.getMessage();
            }
            if (beras.signum() < 0 || uang.signum() < 0) {
                return "Jumlah beras dan uang tidak boleh negatif.";
            }
            if (beras.signum() == 0 && uang.signum() == 0) {
                return "Isi minimal salah satu: jumlah beras atau jumlah uang.";
            }

            Distribusi distribusi = existing == null ? new Distribusi() : existing;
            distribusi.setIdMustahik(mustahik.getIdMustahik());
            distribusi.setIdPeriode(periode.getIdPeriode());
            distribusi.setTanggal(tanggal);
            distribusi.setJumlahBeras(beras);
            distribusi.setJumlahUang(uang);
            distribusi.setKeterangan(keteranganField.getText().trim());

            try {
                if (existing == null) {
                    distribusiDAO.insert(distribusi);
                } else {
                    distribusiDAO.update(distribusi);
                }
                refreshData();
                return null;
            } catch (SQLException e) {
                return "Gagal menyimpan data distribusi: " + e.getMessage();
            }
        });
        dialog.showDialog();
    }
}
