package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.WargaDAO;
import com.amilzakat.zakatfitrah.model.Warga;
import com.amilzakat.zakatfitrah.ui.theme.Components;
import com.amilzakat.zakatfitrah.ui.theme.FormDialog;
import com.amilzakat.zakatfitrah.ui.theme.StatCard;
import com.amilzakat.zakatfitrah.ui.theme.TableCard;
import com.amilzakat.zakatfitrah.ui.theme.Theme;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

/**
 * Modul kelola data warga (F01).
 */
public class WargaPanel extends ModulePanel {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private final WargaDAO wargaDAO = new WargaDAO();
    private final DefaultTableModel tableModel = UIUtils.createTableModel(
            "ID", "No Rumah", "Nama Kepala Keluarga", "Jml Anggota", "Alamat", "No HP");
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = Components.searchField("Cari nama atau no rumah...");

    private final StatCard cardKk = new StatCard("Kepala Keluarga", "users", Theme.EMERALD);
    private final StatCard cardJiwa = new StatCard("Total Jiwa", "users", Theme.INFO);
    private final StatCard cardRata = new StatCard("Rata-rata / KK", "dashboard", Theme.GOLD);

    private final TableCard tableCard;

    public WargaPanel() {
        super();

        Components.styleTable(table);
        tableCard = new TableCard(table, Components.emptyState(
                "users", "Belum ada data warga",
                "Tambahkan kepala keluarga untuk mulai mencatat zakat fitrah."));
        table.removeColumn(table.getColumnModel().getColumn(0));
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(240);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);

        searchField.setPreferredSize(new Dimension(250, 36));

        JButton edit = Components.secondary("Edit", "edit");
        JButton delete = Components.danger("Hapus", "trash");
        JButton refresh = Components.iconButton("refresh", "Muat ulang data");
        JButton add = Components.primary("Tambah Warga", "plus");

        JPanel toolbar = Components.toolbar(searchField, edit, delete, refresh, add);
        buildStandardBody(
                Components.statsRow(cardKk, cardJiwa, cardRata),
                toolbar,
                tableCard);

        searchField.addActionListener(e -> reloadSilently());
        add.addActionListener(e -> showForm(null));
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        refresh.addActionListener(e -> reloadSilently());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelected();
                }
            }
        });
    }

    @Override
    public void refreshData() throws SQLException {
        String keyword = searchField.getText().trim();
        List<Warga> list = keyword.isEmpty() ? wargaDAO.findAll() : wargaDAO.search(keyword);

        tableModel.setRowCount(0);
        int jiwa = 0;
        for (Warga warga : list) {
            jiwa += warga.getJumlahAnggota();
            tableModel.addRow(new Object[]{
                    warga.getIdWarga(),
                    UIUtils.text(warga.getNoRumah()),
                    UIUtils.text(warga.getNamaKepalaKeluarga()),
                    warga.getJumlahAnggota(),
                    UIUtils.text(warga.getAlamat()),
                    UIUtils.text(warga.getNoHp())
            });
        }

        cardKk.setValue(String.valueOf(list.size()));
        cardJiwa.setValue(String.valueOf(jiwa));
        cardRata.setValue(list.isEmpty() ? "0"
                : String.format(LOCALE_ID, "%.1f", jiwa / (double) list.size()));
        tableCard.setEmpty(list.isEmpty());
    }

    private void editSelected() {
        int row = UIUtils.selectedModelRow(table);
        if (row < 0) {
            UIUtils.info(this, "Pilih data warga yang ingin diedit.");
            return;
        }
        int id = ((Number) tableModel.getValueAt(row, 0)).intValue();
        try {
            Warga warga = wargaDAO.findById(id);
            if (warga != null) {
                showForm(warga);
            }
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal mengambil data warga.", e);
        }
    }

    private void deleteSelected() {
        int row = UIUtils.selectedModelRow(table);
        if (row < 0) {
            UIUtils.info(this, "Pilih data warga yang ingin dihapus.");
            return;
        }
        int id = ((Number) tableModel.getValueAt(row, 0)).intValue();
        String nama = String.valueOf(tableModel.getValueAt(row, 2));
        if (!UIUtils.confirm(this, "Hapus data warga \"" + nama + "\"?\n"
                + "Seluruh riwayat pembayaran warga ini juga akan terhapus.")) {
            return;
        }
        try {
            wargaDAO.delete(id);
            refreshData();
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal menghapus data warga.", e);
        }
    }

    private void showForm(Warga existing) {
        JTextField noRumahField = new JTextField(
                existing == null ? "" : UIUtils.text(existing.getNoRumah()));
        JTextField namaField = new JTextField(
                existing == null ? "" : UIUtils.text(existing.getNamaKepalaKeluarga()));
        JSpinner anggotaSpinner = new JSpinner(new SpinnerNumberModel(
                existing == null ? 1 : existing.getJumlahAnggota(), 1, 100, 1));
        JTextField alamatField = new JTextField(
                existing == null ? "" : UIUtils.text(existing.getAlamat()));
        JTextField hpField = new JTextField(
                existing == null ? "" : UIUtils.text(existing.getNoHp()));

        FormDialog dialog = new FormDialog(window(),
                existing == null ? "Tambah Data Warga" : "Edit Data Warga",
                "Data ini menjadi dasar perhitungan zakat fitrah keluarga.");
        dialog.addField("No Rumah *", noRumahField);
        dialog.addField("Nama Kepala Keluarga *", namaField);
        dialog.addField("Jumlah Anggota Keluarga", anggotaSpinner,
                "Termasuk kepala keluarga.");
        dialog.addField("Alamat", alamatField);
        dialog.addField("No HP", hpField);

        dialog.setSubmitHandler(() -> {
            String noRumah = noRumahField.getText().trim();
            String nama = namaField.getText().trim();
            if (noRumah.isEmpty() || nama.isEmpty()) {
                return "No Rumah dan Nama Kepala Keluarga wajib diisi.";
            }

            Warga warga = existing == null ? new Warga() : existing;
            warga.setNoRumah(noRumah);
            warga.setNamaKepalaKeluarga(nama);
            warga.setJumlahAnggota(((Number) anggotaSpinner.getValue()).intValue());
            warga.setAlamat(alamatField.getText().trim());
            warga.setNoHp(hpField.getText().trim());

            try {
                if (existing == null) {
                    wargaDAO.insert(warga);
                } else {
                    wargaDAO.update(warga);
                }
                refreshData();
                return null;
            } catch (SQLException e) {
                return "Gagal menyimpan data warga: " + e.getMessage();
            }
        });
        dialog.showDialog();
    }
}
