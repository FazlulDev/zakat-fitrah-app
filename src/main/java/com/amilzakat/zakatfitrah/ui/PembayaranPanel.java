package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.PembayaranDAO;
import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.dao.WargaDAO;
import com.amilzakat.zakatfitrah.model.Pembayaran;
import com.amilzakat.zakatfitrah.model.Periode;
import com.amilzakat.zakatfitrah.model.Warga;
import com.amilzakat.zakatfitrah.ui.theme.BadgeRenderer;
import com.amilzakat.zakatfitrah.ui.theme.Components;
import com.amilzakat.zakatfitrah.ui.theme.FormDialog;
import com.amilzakat.zakatfitrah.ui.theme.StatCard;
import com.amilzakat.zakatfitrah.ui.theme.TableCard;
import com.amilzakat.zakatfitrah.ui.theme.Theme;
import com.amilzakat.zakatfitrah.util.AppConstants;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Modul pencatatan pembayaran (F03) dan monitoring status (F04).
 */
public class PembayaranPanel extends ModulePanel {

    private final PeriodeDAO periodeDAO = new PeriodeDAO();
    private final WargaDAO wargaDAO = new WargaDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();

    private final JComboBox<Periode> periodeCombo = new JComboBox<>();
    private final JTextField searchField = Components.searchField("Cari nama atau no rumah...");
    private final JCheckBox belumCheck = new JCheckBox("Hanya belum bayar");
    private final DefaultTableModel tableModel = UIUtils.createTableModel(
            "ID", "No Rumah", "Nama Kepala Keluarga", "Tanggal", "Jiwa",
            "Metode", "Beras (kg)", "Uang", "Status");
    private final JTable table = new JTable(tableModel);

    private final StatCard cardLunas = new StatCard("Sudah Bayar", "check", Theme.SUCCESS);
    private final StatCard cardBelum = new StatCard("Belum Bayar", "clock", Theme.WARNING);
    private final StatCard cardBeras = new StatCard("Beras Diterima", "rice", Theme.EMERALD);
    private final StatCard cardUang = new StatCard("Uang Diterima", "coins", Theme.GOLD);

    private final TableCard tableCard;

    private List<Pembayaran> currentData = new ArrayList<>();
    private boolean loadingPeriods;

    public PembayaranPanel() {
        super();

        Components.styleTable(table);
        tableCard = new TableCard(table, Components.emptyState(
                "wallet", "Belum ada pembayaran",
                "Catat pembayaran pertama atau ubah filter pencarian."));
        table.removeColumn(table.getColumnModel().getColumn(0));
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setCellRenderer(new BadgeRenderer());

        periodeCombo.setPreferredSize(new Dimension(140, 36));
        searchField.setPreferredSize(new Dimension(210, 36));
        belumCheck.setOpaque(false);
        belumCheck.setFont(Theme.BODY);
        belumCheck.setForeground(Theme.TEXT_SECONDARY);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.add(periodeCombo);
        filters.add(searchField);
        filters.add(belumCheck);

        JButton edit = Components.secondary("Edit", "edit");
        JButton delete = Components.danger("Hapus", "trash");
        JButton refresh = Components.iconButton("refresh", "Muat ulang data");
        JButton add = Components.primary("Catat Pembayaran", "plus");

        JPanel toolbar = Components.toolbar(filters, edit, delete, refresh, add);
        buildStandardBody(
                Components.statsRow(cardLunas, cardBelum, cardBeras, cardUang),
                toolbar,
                tableCard);

        periodeCombo.addActionListener(e -> {
            if (!loadingPeriods) {
                reloadTable();
            }
        });
        searchField.addActionListener(e -> reloadTable());
        belumCheck.addActionListener(e -> reloadTable());
        refresh.addActionListener(e -> reloadTable());
        add.addActionListener(e -> openForm(null, null));
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
    }

    private void reloadTable() {
        try {
            loadTable();
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal memuat data pembayaran.", e);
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
            cardLunas.setValue("-");
            cardBelum.setValue("-");
            cardBeras.setValue("-");
            cardUang.setValue("-");
            tableCard.setEmpty(true);
            return;
        }

        String keyword = searchField.getText().trim();
        List<Pembayaran> list = belumCheck.isSelected()
                ? pembayaranDAO.monitoring(periode.getIdPeriode(), keyword)
                : pembayaranDAO.findByPeriode(periode.getIdPeriode(), keyword);
        currentData = list;

        for (Pembayaran pembayaran : list) {
            tableModel.addRow(new Object[]{
                    pembayaran.getIdPembayaran(),
                    UIUtils.text(pembayaran.getNoRumah()),
                    UIUtils.text(pembayaran.getNamaKepalaKeluarga()),
                    pembayaran.getTanggal() == null ? "" : pembayaran.getTanggal().toString(),
                    pembayaran.getJumlahJiwa(),
                    UIUtils.text(pembayaran.getMetode()),
                    UIUtils.formatKg(pembayaran.getJumlahBeras()),
                    UIUtils.formatRupiah(pembayaran.getJumlahUang()),
                    pembayaran.getStatus()
            });
        }
        tableCard.setEmpty(list.isEmpty());
        updateSummary(periode);
    }

    private void updateSummary(Periode periode) throws SQLException {
        List<Pembayaran> semua = pembayaranDAO.findByPeriode(periode.getIdPeriode(), null);
        BigDecimal beras = BigDecimal.ZERO;
        BigDecimal uang = BigDecimal.ZERO;
        for (Pembayaran pembayaran : semua) {
            beras = beras.add(pembayaran.getJumlahBeras());
            uang = uang.add(pembayaran.getJumlahUang());
        }
        int totalWarga = wargaDAO.count();
        cardLunas.setValue(semua.size() + " KK");
        cardBelum.setValue(Math.max(0, totalWarga - semua.size()) + " KK");
        cardBeras.setValue(UIUtils.formatKg(beras) + " kg");
        cardUang.setValue(UIUtils.formatRupiahCompact(uang));
    }

    private Periode selectedPeriode() {
        return periodeCombo.getSelectedItem() instanceof Periode p ? p : null;
    }

    private void editSelected() {
        int row = UIUtils.selectedModelRow(table);
        if (row < 0 || row >= currentData.size()) {
            UIUtils.info(this, "Pilih data pembayaran yang ingin diedit.");
            return;
        }
        Pembayaran selected = currentData.get(row);
        if (selected.getIdPembayaran() == 0) {
            openForm(null, selected);
            return;
        }
        try {
            Pembayaran fresh = pembayaranDAO.findById(selected.getIdPembayaran());
            if (fresh != null) {
                openForm(fresh, null);
            }
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal mengambil data pembayaran.", e);
        }
    }

    private void deleteSelected() {
        int row = UIUtils.selectedModelRow(table);
        if (row < 0 || row >= currentData.size()) {
            UIUtils.info(this, "Pilih data pembayaran yang ingin dihapus.");
            return;
        }
        Pembayaran selected = currentData.get(row);
        if (selected.getIdPembayaran() == 0) {
            UIUtils.info(this, "Baris ini adalah warga yang belum membayar, belum ada data untuk dihapus.");
            return;
        }
        if (!UIUtils.confirm(this, "Hapus catatan pembayaran warga \""
                + UIUtils.text(selected.getNamaKepalaKeluarga()) + "\"?")) {
            return;
        }
        try {
            pembayaranDAO.delete(selected.getIdPembayaran());
            refreshData();
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal menghapus pembayaran.", e);
        }
    }

    private void openForm(Pembayaran existing, Pembayaran prefill) {
        Periode periode = selectedPeriode();
        if (periode == null) {
            UIUtils.info(this, "Pilih periode terlebih dahulu.");
            return;
        }

        List<Warga> wargaList;
        try {
            wargaList = wargaDAO.findAll();
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal memuat data warga.", e);
            return;
        }
        if (wargaList.isEmpty()) {
            UIUtils.info(this, "Belum ada data warga. Tambahkan data warga terlebih dahulu.");
            return;
        }

        JComboBox<Warga> wargaCombo = new JComboBox<>(wargaList.toArray(new Warga[0]));
        int initialWargaId = existing != null ? existing.getIdWarga()
                : (prefill != null ? prefill.getIdWarga() : -1);
        if (initialWargaId > 0) {
            for (int i = 0; i < wargaCombo.getItemCount(); i++) {
                if (wargaCombo.getItemAt(i).getIdWarga() == initialWargaId) {
                    wargaCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        wargaCombo.setEnabled(existing == null);

        String initialTanggal = existing != null && existing.getTanggal() != null
                ? existing.getTanggal().toString() : UIUtils.today();
        JTextField tanggalField = new JTextField(initialTanggal);

        int initialJiwa = existing != null ? existing.getJumlahJiwa()
                : (prefill != null ? Math.max(1, prefill.getJumlahJiwa()) : 1);
        JSpinner jiwaSpinner = new JSpinner(new SpinnerNumberModel(initialJiwa, 1, 100, 1));

        JComboBox<String> metodeCombo = new JComboBox<>(AppConstants.METODE_PEMBAYARAN);
        if (existing != null && existing.getMetode() != null
                && !existing.getMetode().isEmpty()) {
            metodeCombo.setSelectedItem(existing.getMetode());
        }

        JTextField berasField = new JTextField(
                existing != null ? UIUtils.formatKg(existing.getJumlahBeras()) : "");
        JTextField uangField = new JTextField(
                existing != null ? UIUtils.formatKg(existing.getJumlahUang()) : "");

        FormDialog dialog = new FormDialog(window(),
                existing == null ? "Catat Pembayaran Zakat" : "Edit Pembayaran Zakat",
                "Periode " + periode.getTahun() + " • " + periode);
        dialog.addField("Warga *", wargaCombo);
        dialog.addField("Tanggal (yyyy-MM-dd) *", tanggalField);
        dialog.addField("Jumlah Jiwa *", jiwaSpinner);
        dialog.addField("Metode Pembayaran *", metodeCombo);
        dialog.addField("Jumlah Beras (kg)", berasField, "Contoh: 2,5");
        dialog.addField("Jumlah Uang (Rp)", uangField, "Contoh: 45000");
        dialog.addNote("Isi minimal salah satu: beras atau uang. Patokan zakat fitrah "
                + "2,5 kg beras atau setara uang per jiwa.");

        wargaCombo.addActionListener(e -> {
            if (existing == null) {
                Warga selected = (Warga) wargaCombo.getSelectedItem();
                if (selected != null) {
                    jiwaSpinner.setValue(Math.max(1, selected.getJumlahAnggota()));
                }
            }
        });

        dialog.setSubmitHandler(() -> {
            Warga warga = (Warga) wargaCombo.getSelectedItem();
            if (warga == null) {
                return "Pilih warga terlebih dahulu.";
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

            try {
                int excludeId = existing == null ? 0 : existing.getIdPembayaran();
                if (pembayaranDAO.exists(warga.getIdWarga(), periode.getIdPeriode(), excludeId)) {
                    return "Warga ini sudah tercatat membayar pada periode "
                            + periode.getTahun() + ".";
                }

                Pembayaran pembayaran = existing == null ? new Pembayaran() : existing;
                pembayaran.setIdWarga(warga.getIdWarga());
                pembayaran.setIdPeriode(periode.getIdPeriode());
                pembayaran.setTanggal(tanggal);
                pembayaran.setJumlahJiwa(((Number) jiwaSpinner.getValue()).intValue());
                pembayaran.setMetode((String) metodeCombo.getSelectedItem());
                pembayaran.setJumlahBeras(beras);
                pembayaran.setJumlahUang(uang);
                pembayaran.setStatus(AppConstants.STATUS_LUNAS);

                if (existing == null) {
                    pembayaranDAO.insert(pembayaran);
                } else {
                    pembayaranDAO.update(pembayaran);
                }
                refreshData();
                return null;
            } catch (SQLException e) {
                return "Gagal menyimpan data pembayaran: " + e.getMessage();
            }
        });
        dialog.showDialog();
    }
}
