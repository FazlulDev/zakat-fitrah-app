package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.MustahikDAO;
import com.amilzakat.zakatfitrah.model.KategoriMustahik;
import com.amilzakat.zakatfitrah.model.Mustahik;
import com.amilzakat.zakatfitrah.model.Warga;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * F05 - Kelola Data Mustahik (penerima zakat).
 *
 * Mustahik bisa diisi dengan dua cara:
 *   1. Pilih dari Data Warga yang sudah ada (nama & alamat otomatis terisi,
 *      id_warga tersimpan sebagai penanda -- lebih cepat, tidak input ulang).
 *   2. Isi manual (untuk mustahik yang bukan warga terdaftar).
 */
public class MustahikPanel extends JPanel {

    private final MainFrame mainFrame;
    private final MustahikDAO mustahikDAO = new MustahikDAO();

    private JTable tabel;
    private DefaultTableModel modelTabel;
    private JTextField tfCari;
    private List<Mustahik> dataMustahik;

    public MustahikPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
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

        JLabel lbl = new JLabel("Kelola Data Mustahik");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        tfCari = new JTextField(20);
        JButton btnCari = new JButton("🔍 Cari");
        btnCari.addActionListener(e -> muatData(tfCari.getText().trim()));
        tfCari.addActionListener(e -> muatData(tfCari.getText().trim()));
        kanan.add(new JLabel("Cari nama:")); kanan.add(tfCari); kanan.add(btnCari);

        p.add(lbl, BorderLayout.WEST);
        p.add(kanan, BorderLayout.EAST);
        return p;
    }

    private JScrollPane buatTabel() {
        modelTabel = new DefaultTableModel(new String[]{"ID", "Nama", "Alamat", "Kategori", "Sumber"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowHeight(26);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabel.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(170);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(200);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(90);
        return new JScrollPane(tabel);
    }

    private JPanel buatTombol() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        p.setOpaque(false);
        JButton btnTambah = tombol("➕ Tambah", new Color(0x27AE60));
        JButton btnUbah   = tombol("✏️ Ubah",   new Color(0x2980B9));
        JButton btnHapus  = tombol("🗑 Hapus",  new Color(0xE74C3C));
        btnTambah.addActionListener(e -> dialogTambahUbah(null));
        btnUbah.addActionListener(e -> { Mustahik m = getTerpilih(); if (m != null) dialogTambahUbah(m); });
        btnHapus.addActionListener(e -> hapus());
        p.add(btnTambah); p.add(btnUbah); p.add(btnHapus);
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
            dataMustahik = keyword.isEmpty() ? mustahikDAO.semua() : mustahikDAO.cari(keyword);
            modelTabel.setRowCount(0);
            for (Mustahik m : dataMustahik) {
                String sumber = m.isTertautWarga() ? "Data Warga" : "Manual";
                modelTabel.addRow(new Object[]{
                        m.getIdMustahik(), m.getNama(), m.getAlamat(), m.getKategori().getLabel(), sumber
                });
            }
        } catch (SQLException | RuntimeException e) {
            String pesan = "Gagal memuat data mustahik:\n" + e.getMessage();
            String m = String.valueOf(e.getMessage());
            if (m.contains("Unknown column") || m.contains("doesn't exist")) {
                pesan += "\n\nStruktur database belum sesuai. Tutup lalu buka ulang aplikasi (migrasi otomatis),"
                        + "\natau import ulang database/schema.sql."
                        + (com.amilzakat.zakatfitrah.util.SkemaDatabase.errorTerakhir() != null
                        ? "\nPenyebab migrasi gagal: " + com.amilzakat.zakatfitrah.util.SkemaDatabase.errorTerakhir() : "");
            }
            MainFrame.showError(this, pesan);
        }
    }

    private Mustahik getTerpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0) { MainFrame.showError(this, "Pilih mustahik terlebih dahulu."); return null; }
        return dataMustahik.get(row);
    }

    private void dialogTambahUbah(Mustahik mustahik) {
        boolean isEdit = (mustahik != null);
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Ubah Mustahik" : "Tambah Mustahik", true);
        dlg.setSize(420, 330);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        // idWarga saat ini (bisa berubah kalau user pilih/ganti dari dialog picker)
        final Integer[] idWargaTerpilih = { isEdit ? mustahik.getIdWarga() : null };

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(16, 16, 8, 16));

        // ---- Tombol & label sumber data ----
        JPanel sumberPanel = new JPanel(new BorderLayout(8, 0));
        sumberPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sumberPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JButton btnPilihWarga = new JButton("📋 Pilih dari Data Warga");
        btnPilihWarga.setFocusPainted(false);
        btnPilihWarga.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lblSumber = new JLabel(
                idWargaTerpilih[0] != null ? "✅ Ditautkan dengan data warga" : "Input manual (bukan dari data warga)"
        );
        lblSumber.setFont(new Font("Segoe UI Emoji", Font.ITALIC, 11));
        lblSumber.setForeground(idWargaTerpilih[0] != null ? new Color(0x27AE60) : new Color(0x888888));

        sumberPanel.add(btnPilihWarga, BorderLayout.WEST);
        sumberPanel.add(lblSumber, BorderLayout.CENTER);

        // ---- Field form ----
        JPanel fieldPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        fieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldPanel.setBorder(new EmptyBorder(14, 0, 0, 0));

        JTextField tfNama   = new JTextField(isEdit ? mustahik.getNama() : "");
        JTextField tfAlamat = new JTextField(isEdit ? mustahik.getAlamat() : "");
        JComboBox<KategoriMustahik> cbKategori = new JComboBox<>(KategoriMustahik.values());
        if (isEdit) cbKategori.setSelectedItem(mustahik.getKategori());

        fieldPanel.add(new JLabel("Nama*:"));     fieldPanel.add(tfNama);
        fieldPanel.add(new JLabel("Alamat:"));    fieldPanel.add(tfAlamat);
        fieldPanel.add(new JLabel("Kategori*:")); fieldPanel.add(cbKategori);

        // Kalau user pilih dari data warga -> nama & alamat auto-terisi (tetap bisa diedit manual)
        btnPilihWarga.addActionListener(e -> {
            java.util.Set<Integer> idTerpakai = new java.util.HashSet<>();
            java.util.Set<String> namaTerpakai = new java.util.HashSet<>();
            try {
                for (Mustahik mm : mustahikDAO.semua()) {
                    if (isEdit && mm.getIdMustahik() == mustahik.getIdMustahik()) continue; // diri sendiri boleh
                    if (mm.getIdWarga() != null) idTerpakai.add(mm.getIdWarga());
                    if (mm.getNama() != null) namaTerpakai.add(mm.getNama().trim().toLowerCase());
                }
            } catch (SQLException ex) {
                MainFrame.showError(dlg, "Gagal memeriksa data mustahik: " + ex.getMessage());
                return;
            }
            Warga w = PilihWargaDialog.tampilkan(dlg, idTerpakai, namaTerpakai);
            if (w != null) {
                tfNama.setText(w.getNamaKepalaKeluarga());
                tfAlamat.setText(w.getAlamat());
                idWargaTerpilih[0] = w.getIdWarga();
                lblSumber.setText("✅ Ditautkan dengan warga: " + w.getNamaKepalaKeluarga());
                lblSumber.setForeground(new Color(0x27AE60));
            }
        });

        form.add(sumberPanel);
        form.add(fieldPanel);

        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSimpan = new JButton("Simpan"); JButton btnBatal = new JButton("Batal");
        btnSimpan.setBackground(new Color(0x27AE60)); btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);
        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            String nama = tfNama.getText().trim();
            if (nama.isEmpty()) { MainFrame.showError(dlg, "Nama wajib diisi."); return; }
            KategoriMustahik kat = (KategoriMustahik) cbKategori.getSelectedItem();
            try {
                if (isEdit) {
                    mustahik.setNama(nama);
                    mustahik.setAlamat(tfAlamat.getText().trim());
                    mustahik.setKategori(kat);
                    mustahik.setIdWarga(idWargaTerpilih[0]);
                    mustahikDAO.ubah(mustahik);
                } else {
                    Mustahik baru = new Mustahik(idWargaTerpilih[0], nama, tfAlamat.getText().trim(), kat);
                    mustahikDAO.tambah(baru);
                }
                dlg.dispose(); muatData("");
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
        Mustahik m = getTerpilih();
        if (m == null) return;
        if (!MainFrame.konfirmasi(this, "Hapus mustahik \"" + m.getNama() + "\"?\nRiwayat distribusinya juga akan dihapus.")) return;
        try {
            mustahikDAO.hapus(m.getIdMustahik());
            muatData("");
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal: " + e.getMessage());
        }
    }
}