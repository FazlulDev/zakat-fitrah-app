package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.model.Periode;
import com.amilzakat.zakatfitrah.ui.theme.BadgeRenderer;
import com.amilzakat.zakatfitrah.ui.theme.Components;
import com.amilzakat.zakatfitrah.ui.theme.FormDialog;
import com.amilzakat.zakatfitrah.ui.theme.RoundedPanel;
import com.amilzakat.zakatfitrah.ui.theme.StatCard;
import com.amilzakat.zakatfitrah.ui.theme.TableCard;
import com.amilzakat.zakatfitrah.ui.theme.Theme;
import com.amilzakat.zakatfitrah.util.AppConstants;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Modul kelola periode zakat (F02).
 */
public class PeriodePanel extends ModulePanel {

    private final PeriodeDAO periodeDAO = new PeriodeDAO();
    private final DefaultTableModel tableModel = UIUtils.createTableModel("ID", "Tahun", "Status");
    private final JTable table = new JTable(tableModel);

    private final StatCard cardTotal = new StatCard("Total Periode", "calendar", Theme.INFO);
    private final StatCard cardAktif = new StatCard("Periode Aktif", "check", Theme.SUCCESS);
    private final JLabel bannerYear = new JLabel("-");

    private final TableCard tableCard;

    public PeriodePanel() {
        super();

        Components.styleTable(table);
        tableCard = new TableCard(table, Components.emptyState(
                "calendar", "Belum ada periode",
                "Tambahkan periode zakat untuk mulai mencatat transaksi."));
        table.removeColumn(table.getColumnModel().getColumn(0));
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        table.getColumnModel().getColumn(1).setCellRenderer(new BadgeRenderer());

        JButton edit = Components.secondary("Edit", "edit");
        JButton setAktif = Components.secondary("Set Aktif", "check");
        JButton delete = Components.danger("Hapus", "trash");
        JButton refresh = Components.iconButton("refresh", "Muat ulang data");
        JButton add = Components.primary("Tambah Periode", "plus");

        JPanel toolbar = Components.toolbar(
                Components.text("Hanya satu periode yang dapat aktif pada satu waktu.",
                        Theme.SMALL, Theme.TEXT_MUTED),
                edit, delete, setAktif, refresh, add);

        buildStandardBody(statsWithBanner(), toolbar, tableCard);

        add.addActionListener(e -> showForm(null));
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        setAktif.addActionListener(e -> setSelectedAktif());
        refresh.addActionListener(e -> reloadSilently());
    }

    private JPanel statsWithBanner() {
        JPanel row = new JPanel(new GridLayout(1, 3, 14, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 122));
        row.add(cardTotal);
        row.add(cardAktif);
        row.add(activeBanner());
        return row;
    }

    private JComponent activeBanner() {
        RoundedPanel banner = new RoundedPanel();
        banner.setLayout(new BorderLayout(14, 0));
        banner.setFill(Theme.GREEN_SOFT);
        banner.setCardBorder(false);
        banner.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel icon = new JLabel(com.amilzakat.zakatfitrah.ui.theme.Icons.of(
                "check", 22, Theme.EMERALD));
        banner.add(icon, BorderLayout.WEST);

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));

        JLabel caption = new JLabel("PERIODE BERJALAN");
        caption.setFont(Theme.font(Font.BOLD, 9.5f));
        caption.setForeground(Theme.EMERALD);
        caption.setAlignmentX(LEFT_ALIGNMENT);

        bannerYear.setFont(Theme.font(Font.BOLD, 20f));
        bannerYear.setForeground(Theme.EMERALD_DEEP);
        bannerYear.setAlignmentX(LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Menjadi acuan seluruh modul");
        hint.setFont(Theme.SMALL);
        hint.setForeground(Theme.EMERALD);
        hint.setAlignmentX(LEFT_ALIGNMENT);

        texts.add(caption);
        texts.add(Box.createVerticalStrut(2));
        texts.add(bannerYear);
        texts.add(hint);
        banner.add(texts, BorderLayout.CENTER);
        return banner;
    }

    @Override
    public void refreshData() throws SQLException {
        List<Periode> list = periodeDAO.findAll();
        tableModel.setRowCount(0);
        Periode aktif = null;
        for (Periode periode : list) {
            if (periode.isAktif()) {
                aktif = periode;
            }
            tableModel.addRow(new Object[]{
                    periode.getIdPeriode(),
                    periode.getTahun(),
                    periode.getStatus()
            });
        }
        cardTotal.setValue(String.valueOf(list.size()));
        cardAktif.setValue(aktif == null ? "-" : String.valueOf(aktif.getTahun()));
        bannerYear.setText(aktif == null ? "Belum diatur" : String.valueOf(aktif.getTahun()));
        tableCard.setEmpty(list.isEmpty());
    }

    private void editSelected() {
        int row = UIUtils.selectedModelRow(table);
        if (row < 0) {
            UIUtils.info(this, "Pilih periode yang ingin diedit.");
            return;
        }
        int id = ((Number) tableModel.getValueAt(row, 0)).intValue();
        try {
            Periode periode = periodeDAO.findById(id);
            if (periode != null) {
                showForm(periode);
            }
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal mengambil data periode.", e);
        }
    }

    private void deleteSelected() {
        int row = UIUtils.selectedModelRow(table);
        if (row < 0) {
            UIUtils.info(this, "Pilih periode yang ingin dihapus.");
            return;
        }
        int id = ((Number) tableModel.getValueAt(row, 0)).intValue();
        String tahun = String.valueOf(tableModel.getValueAt(row, 1));
        if (!UIUtils.confirm(this, "Hapus periode tahun " + tahun + "?\n"
                + "Seluruh pembayaran dan distribusi pada periode ini juga akan terhapus.")) {
            return;
        }
        try {
            periodeDAO.delete(id);
            refreshData();
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal menghapus periode.", e);
        }
    }

    private void setSelectedAktif() {
        int row = UIUtils.selectedModelRow(table);
        if (row < 0) {
            UIUtils.info(this, "Pilih periode yang ingin dijadikan aktif.");
            return;
        }
        int id = ((Number) tableModel.getValueAt(row, 0)).intValue();
        String tahun = String.valueOf(tableModel.getValueAt(row, 1));
        if (!UIUtils.confirm(this, "Jadikan periode " + tahun + " sebagai periode aktif?\n"
                + "Periode lain akan otomatis dinonaktifkan.")) {
            return;
        }
        try {
            periodeDAO.setAktif(id);
            refreshData();
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal mengubah periode aktif.", e);
        }
    }

    private void showForm(Periode existing) {
        JSpinner tahunSpinner = new JSpinner(new SpinnerNumberModel(
                existing == null ? LocalDate.now().getYear() : existing.getTahun(), 2000, 2100, 1));
        JComboBox<String> statusCombo = new JComboBox<>(AppConstants.STATUS_PERIODE);
        statusCombo.setSelectedItem(existing == null ? "Tidak Aktif" : existing.getStatus());

        FormDialog dialog = new FormDialog(window(),
                existing == null ? "Tambah Periode" : "Edit Periode",
                "Satu periode mewakili satu tahun pengelolaan zakat fitrah.");
        dialog.addField("Tahun *", tahunSpinner);
        dialog.addField("Status", statusCombo,
                "Menetapkan status aktif akan menonaktifkan periode lainnya.");

        dialog.setSubmitHandler(() -> {
            Periode periode = existing == null ? new Periode() : existing;
            periode.setTahun(((Number) tahunSpinner.getValue()).intValue());
            periode.setStatus((String) statusCombo.getSelectedItem());

            try {
                if (existing == null) {
                    periodeDAO.insert(periode);
                } else {
                    periodeDAO.update(periode);
                }
                refreshData();
                return null;
            } catch (SQLException e) {
                return "Gagal menyimpan periode. Pastikan tahun belum dipakai.";
            }
        });
        dialog.showDialog();
    }
}
