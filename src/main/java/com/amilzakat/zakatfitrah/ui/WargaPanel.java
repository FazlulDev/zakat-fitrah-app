package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.WargaDAO;
import com.amilzakat.zakatfitrah.model.Warga;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * F01 - Kelola Data Warga .
 * Menampilkan daftar warga dalam tabel; amil bisa tambah, ubah, hapus, cari.
 *
 * Catatan: alamat TIDAK diinput manual -- cukup pilih Blok (dropdown) dan
 * isi No. Rumah, alamat lengkap otomatis terbentuk (format:
 * "Blok X - No. Y").
 */
public class WargaPanel extends JPanel {

    private final MainFrame mainFrame;
    private final WargaDAO wargaDAO = new WargaDAO();

    JTable tabel;
    DefaultTableModel modelTabel;
    JTextField tfCari;
    List<Warga> dataWarga;

    private static final String[] KOLOM = {"Blok", "No. Rumah", "Nama Kepala Keluarga", "Jml Anggota", "Alamat", "No. HP"};

    public WargaPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 0));
        setBackground(MainFrame.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        add(buatHeader(), BorderLayout.NORTH);
        add(buatTabel(), BorderLayout.CENTER);
        add(buatTombol(), BorderLayout.SOUTH);

        muatData("");
    }

    private JPanel buatHeader() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 14, 0));

        JLabel lbl = new JLabel("Kelola Data Warga");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        tfCari = new JTextField(20);
        tfCari.putClientProperty("JTextField.placeholderText", "Cari nama / no rumah / blok...");
        JButton btnCari = new JButton("🔍 Cari");
        btnCari.addActionListener(e -> muatData(tfCari.getText().trim()));
        tfCari.addActionListener(e -> muatData(tfCari.getText().trim()));

        kanan.add(new JLabel("Cari:"));
        kanan.add(tfCari);
        kanan.add(btnCari);

        p.add(lbl, BorderLayout.WEST);
        p.add(kanan, BorderLayout.EAST);
        return p;
    }

    private JScrollPane buatTabel() {
        modelTabel = new DefaultTableModel(KOLOM, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(26);
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));

        tabel.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(180);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(80);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(220);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(120);

        return new JScrollPane(tabel);
    }

    private JPanel buatTombol() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        p.setOpaque(false);

        JButton btnTambah = tombol("➕ Tambah", new Color(0x27AE60));
        JButton btnUbah   = tombol("✏️ Ubah",   new Color(0x2980B9));
        JButton btnHapus  = tombol("🗑 Hapus",  new Color(0xE74C3C));
        JButton btnRefresh = tombol("🔄 Refresh", new Color(0x7F8C8D));

        btnTambah.addActionListener(e -> dialogTambahUbah(null));
        btnUbah.addActionListener(e -> {
            Warga w = getWargaTerpilih();
            if (w != null) dialogTambahUbah(w);
        });
        btnHapus.addActionListener(e -> hapus());
        btnRefresh.addActionListener(e -> { tfCari.setText(""); muatData(""); });

        p.add(btnTambah); p.add(btnUbah); p.add(btnHapus); p.add(btnRefresh);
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

    private void muatData(String keyword) {
        try {
            dataWarga = keyword.isEmpty() ? wargaDAO.semua() : wargaDAO.cari(keyword);
            modelTabel.setRowCount(0);
            for (Warga w : dataWarga) {
                modelTabel.addRow(new Object[]{
                        w.getBlok(),
                        w.getNoRumah(),
                        w.getNamaKepalaKeluarga(),
                        w.getJumlahAnggota(),
                        w.getAlamat(),
                        w.getNoHp()
                });
            }
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal memuat data warga:\n" + e.getMessage());
        }
    }

    private Warga getWargaTerpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0) { MainFrame.showError(this, "Pilih warga terlebih dahulu."); return null; }
        return dataWarga.get(row);
    }

    private void dialogTambahUbah(Warga warga) {
        boolean isEdit = (warga != null);
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Ubah Data Warga" : "Tambah Warga Baru", true);
        dlg.setSize(430, 360);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(new EmptyBorder(18, 18, 6, 18));

        JComboBox<String> cbBlok = new JComboBox<>(Warga.DAFTAR_BLOK);
        if (isEdit) cbBlok.setSelectedItem(warga.getBlok());

        JTextField tfNoRumah  = new JTextField(isEdit ? warga.getNoRumah() : "");
        JTextField tfNama     = new JTextField(isEdit ? warga.getNamaKepalaKeluarga() : "");
        JSpinner  spJmlAngg  = new JSpinner(new SpinnerNumberModel(isEdit ? warga.getJumlahAnggota() : 1, 1, 50, 1));
        JTextField tfNoHp     = new JTextField(isEdit ? warga.getNoHp() : "");

        form.add(new JLabel("Blok*:"));        form.add(cbBlok);
        form.add(new JLabel("No. Rumah*:"));   form.add(tfNoRumah);
        form.add(new JLabel("Nama KK*:"));     form.add(tfNama);
        form.add(new JLabel("Jml Anggota*:")); form.add(spJmlAngg);
        form.add(new JLabel("No. HP:"));       form.add(tfNoHp);

        // Preview alamat otomatis, ikut berubah live saat Blok / No. Rumah diganti
        JLabel lblPreviewAlamat = new JLabel();
        lblPreviewAlamat.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblPreviewAlamat.setForeground(new Color(0x555555));
        lblPreviewAlamat.setBorder(new EmptyBorder(4, 18, 10, 18));

        Runnable updatePreview = () -> {
            String blok = (String) cbBlok.getSelectedItem();
            String noRumah = tfNoRumah.getText().trim();
            lblPreviewAlamat.setText("Alamat: " + (Warga.NAMA_KOMPLEK.isEmpty() ? "" : Warga.NAMA_KOMPLEK + " - ") + "Blok " + blok
                    + " - No. " + (noRumah.isEmpty() ? "…" : noRumah));
        };
        updatePreview.run();

        cbBlok.addActionListener(e -> updatePreview.run());
        tfNoRumah.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updatePreview.run(); }
            public void removeUpdate(DocumentEvent e) { updatePreview.run(); }
            public void changedUpdate(DocumentEvent e) { updatePreview.run(); }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSimpan  = new JButton("Simpan");
        JButton btnBatal   = new JButton("Batal");
        btnSimpan.setBackground(new Color(0x27AE60));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);
        btnPanel.add(btnBatal); btnPanel.add(btnSimpan);

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            String noRumah = tfNoRumah.getText().trim();
            String nama    = tfNama.getText().trim();
            String blok    = (String) cbBlok.getSelectedItem();
            if (noRumah.isEmpty() || nama.isEmpty()) {
                MainFrame.showError(dlg, "No. Rumah dan Nama KK wajib diisi."); return;
            }
            try {
                if (isEdit) {
                    warga.setNoRumah(noRumah);
                    warga.setBlok(blok);
                    warga.setNamaKepalaKeluarga(nama);
                    warga.setJumlahAnggota((int) spJmlAngg.getValue());
                    warga.setNoHp(tfNoHp.getText().trim());
                    wargaDAO.ubah(warga); // alamat dihitung ulang otomatis di dalam DAO
                    MainFrame.showInfo(dlg, "Data warga berhasil diubah.");
                } else {
                    Warga baru = new Warga(noRumah, blok, nama,
                            (int) spJmlAngg.getValue(),
                            tfNoHp.getText().trim());
                    wargaDAO.tambah(baru);
                    MainFrame.showInfo(dlg, "Warga berhasil ditambahkan.");
                }
                dlg.dispose();
                muatData("");
            } catch (SQLException ex) {
                MainFrame.showError(dlg, "Gagal menyimpan: " + ex.getMessage());
            }
        });

        dlg.add(form, BorderLayout.CENTER);

        // Bungkus preview alamat + tombol jadi satu di SOUTH
        JPanel southWrap = new JPanel(new BorderLayout());
        southWrap.add(lblPreviewAlamat, BorderLayout.NORTH);
        southWrap.add(btnPanel, BorderLayout.SOUTH);
        dlg.add(southWrap, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    private void hapus() {
        Warga w = getWargaTerpilih();
        if (w == null) return;
        if (!MainFrame.konfirmasi(this, "Hapus warga \"" + w.getNamaKepalaKeluarga() + "\"?\n" +
                "Seluruh riwayat pembayarannya juga akan dihapus.")) return;
        try {
            wargaDAO.hapus(w.getIdWarga());
            MainFrame.showInfo(this, "Warga berhasil dihapus.");
            muatData("");
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal menghapus: " + e.getMessage());
        }
    }
}