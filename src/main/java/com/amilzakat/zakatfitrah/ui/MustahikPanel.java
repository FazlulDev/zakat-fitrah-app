package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.MustahikDAO;
import com.amilzakat.zakatfitrah.model.Mustahik;
import com.amilzakat.zakatfitrah.ui.theme.BadgeRenderer;
import com.amilzakat.zakatfitrah.ui.theme.Components;
import com.amilzakat.zakatfitrah.ui.theme.FormDialog;
import com.amilzakat.zakatfitrah.ui.theme.StatCard;
import com.amilzakat.zakatfitrah.ui.theme.TableCard;
import com.amilzakat.zakatfitrah.ui.theme.Theme;
import com.amilzakat.zakatfitrah.util.AppConstants;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Modul kelola data mustahik (F05).
 */
public class MustahikPanel extends ModulePanel {

    private static final String SEMUA_KATEGORI = "Semua Kategori";

    private final MustahikDAO mustahikDAO = new MustahikDAO();
    private final DefaultTableModel tableModel = UIUtils.createTableModel(
            "ID", "Nama", "Kategori", "Alamat");
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = Components.searchField("Cari nama atau kategori...");
    private final JComboBox<String> kategoriFilter = new JComboBox<>();

    private final StatCard cardTotal = new StatCard("Total Mustahik", "gift", Theme.EMERALD);
    private final StatCard cardKategori = new StatCard("Kategori Terisi", "dashboard", Theme.INFO);
    private final StatCard cardPrioritas = new StatCard("Fakir & Miskin", "users", Theme.GOLD);

    private final TableCard tableCard;

    public MustahikPanel() {
        super();

        Components.styleTable(table);
        tableCard = new TableCard(table, Components.emptyState(
                "gift", "Belum ada data mustahik",
                "Tambahkan penerima zakat untuk mulai mencatat distribusi."));
        table.removeColumn(table.getColumnModel().getColumn(0));
        table.getColumnModel().getColumn(0).setPreferredWidth(240);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(1).setCellRenderer(new BadgeRenderer());
        table.getColumnModel().getColumn(2).setPreferredWidth(320);

        kategoriFilter.addItem(SEMUA_KATEGORI);
        for (String kategori : AppConstants.KATEGORI_MUSTAHIK) {
            kategoriFilter.addItem(kategori);
        }
        kategoriFilter.setPreferredSize(new Dimension(160, 36));
        searchField.setPreferredSize(new Dimension(220, 36));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.add(kategoriFilter);
        filters.add(searchField);

        JButton edit = Components.secondary("Edit", "edit");
        JButton delete = Components.danger("Hapus", "trash");
        JButton refresh = Components.iconButton("refresh", "Muat ulang data");
        JButton add = Components.primary("Tambah Mustahik", "plus");

        JPanel toolbar = Components.toolbar(filters, edit, delete, refresh, add);
        buildStandardBody(
                Components.statsRow(cardTotal, cardKategori, cardPrioritas),
                toolbar,
                tableCard);

        kategoriFilter.addActionListener(e -> reloadSilently());
        searchField.addActionListener(e -> reloadSilently());
        add.addActionListener(e -> showForm(null));
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        refresh.addActionListener(e -> reloadSilently());
    }

    @Override
    public void refreshData() throws SQLException {
        String keyword = searchField.getText().trim();
        List<Mustahik> list = keyword.isEmpty() ? mustahikDAO.findAll() : mustahikDAO.search(keyword);

        String filter = (String) kategoriFilter.getSelectedItem();
        List<Mustahik> filtered = new ArrayList<>();
        for (Mustahik mustahik : list) {
            if (filter == null || SEMUA_KATEGORI.equals(filter)
                    || filter.equals(mustahik.getKategori())) {
                filtered.add(mustahik);
            }
        }

        tableModel.setRowCount(0);
        for (Mustahik mustahik : filtered) {
            tableModel.addRow(new Object[]{
                    mustahik.getIdMustahik(),
                    UIUtils.text(mustahik.getNama()),
                    UIUtils.text(mustahik.getKategori()),
                    UIUtils.text(mustahik.getAlamat())
            });
        }
        tableCard.setEmpty(filtered.isEmpty());

        // Statistik dihitung dari seluruh mustahik (bukan hasil filter).
        List<Mustahik> semua = keyword.isEmpty() ? list : mustahikDAO.findAll();
        Set<String> kategori = new LinkedHashSet<>();
        int prioritas = 0;
        for (Mustahik mustahik : semua) {
            if (mustahik.getKategori() != null) {
                kategori.add(mustahik.getKategori());
            }
            if ("Fakir".equals(mustahik.getKategori()) || "Miskin".equals(mustahik.getKategori())) {
                prioritas++;
            }
        }
        cardTotal.setValue(String.valueOf(semua.size()));
        cardKategori.setValue(kategori.size() + " / 8");
        cardPrioritas.setValue(String.valueOf(prioritas) + " orang");
    }

    private void editSelected() {
        int row = UIUtils.selectedModelRow(table);
        if (row < 0) {
            UIUtils.info(this, "Pilih data mustahik yang ingin diedit.");
            return;
        }
        int id = ((Number) tableModel.getValueAt(row, 0)).intValue();
        try {
            Mustahik mustahik = mustahikDAO.findById(id);
            if (mustahik != null) {
                showForm(mustahik);
            }
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal mengambil data mustahik.", e);
        }
    }

    private void deleteSelected() {
        int row = UIUtils.selectedModelRow(table);
        if (row < 0) {
            UIUtils.info(this, "Pilih data mustahik yang ingin dihapus.");
            return;
        }
        int id = ((Number) tableModel.getValueAt(row, 0)).intValue();
        String nama = String.valueOf(tableModel.getValueAt(row, 1));
        if (!UIUtils.confirm(this, "Hapus data mustahik \"" + nama + "\"?\n"
                + "Riwayat distribusi untuk mustahik ini juga akan terhapus.")) {
            return;
        }
        try {
            mustahikDAO.delete(id);
            refreshData();
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal menghapus data mustahik.", e);
        }
    }

    private void showForm(Mustahik existing) {
        JTextField namaField = new JTextField(
                existing == null ? "" : UIUtils.text(existing.getNama()));
        JComboBox<String> kategoriCombo = new JComboBox<>(AppConstants.KATEGORI_MUSTAHIK);
        if (existing != null && existing.getKategori() != null) {
            kategoriCombo.setSelectedItem(existing.getKategori());
        }
        JTextField alamatField = new JTextField(
                existing == null ? "" : UIUtils.text(existing.getAlamat()));

        FormDialog dialog = new FormDialog(window(),
                existing == null ? "Tambah Mustahik" : "Edit Mustahik",
                "Penerima zakat dikelompokkan menurut delapan asnaf.");
        dialog.addField("Nama *", namaField);
        dialog.addField("Kategori Asnaf *", kategoriCombo);
        dialog.addField("Alamat", alamatField);

        dialog.setSubmitHandler(() -> {
            String nama = namaField.getText().trim();
            if (nama.isEmpty()) {
                return "Nama mustahik wajib diisi.";
            }

            Mustahik mustahik = existing == null ? new Mustahik() : existing;
            mustahik.setNama(nama);
            mustahik.setKategori((String) kategoriCombo.getSelectedItem());
            mustahik.setAlamat(alamatField.getText().trim());

            try {
                if (existing == null) {
                    mustahikDAO.insert(mustahik);
                } else {
                    mustahikDAO.update(mustahik);
                }
                refreshData();
                return null;
            } catch (SQLException e) {
                return "Gagal menyimpan data mustahik: " + e.getMessage();
            }
        });
        dialog.showDialog();
    }
}
