package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.PembayaranDAO;
import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.dao.WargaDAO;
import com.amilzakat.zakatfitrah.model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * F03 - Pencatatan Pembayaran Zakat Fitrah.
 * Amil mencari warga, memilih, lalu mencatat pembayaran.
 *
 * Status TIDAK dipilih manual -- selalu dihitung otomatis oleh PembayaranDAO
 * berdasarkan perbandingan total jumlah jiwa yang sudah dibayar terhadap
 * jumlah anggota keluarga terdaftar. Kalau warga membayar lagi (tambahan)
 * pada periode yang sama, jumlahnya diakumulasi ke catatan yang sudah ada
 * (tidak membuat baris baru).
 */
public class PembayaranPanel extends JPanel {

    private static final BigDecimal BERAS_PER_JIWA = new BigDecimal("2.5");

    private final MainFrame mainFrame;
    private final WargaDAO wargaDAO         = new WargaDAO();
    private final PeriodeDAO periodeDAO     = new PeriodeDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();

    JLabel lblPeriodeAktif;
    JTextField tfCariWarga;
    JTable tabelWarga;
    DefaultTableModel modelWarga;
    List<Warga> dataWarga;
    Periode periodeAktif;

    public PembayaranPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 10));
        setBackground(MainFrame.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        add(buatHeader(), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);

        muatPeriodeAktif();
        muatWarga("");
    }

    private JPanel buatHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel lbl = new JLabel("Pencatatan Pembayaran Zakat Fitrah");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));

        lblPeriodeAktif = new JLabel("Periode: memuat...");
        lblPeriodeAktif.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        lblPeriodeAktif.setForeground(new Color(0x27AE60));

        p.add(lbl, BorderLayout.WEST);
        p.add(lblPeriodeAktif, BorderLayout.EAST);
        return p;
    }

    private JPanel buatKonten() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);

        // Baris cari
        JPanel cariPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        cariPanel.setOpaque(false);
        tfCariWarga = new JTextField(24);
        JButton btnCari = new JButton("🔍 Cari");
        btnCari.addActionListener(e -> muatWarga(tfCariWarga.getText().trim()));
        tfCariWarga.addActionListener(e -> muatWarga(tfCariWarga.getText().trim()));
        cariPanel.add(new JLabel("Cari warga (nama / no. rumah):"));
        cariPanel.add(tfCariWarga);
        cariPanel.add(btnCari);

        // Tabel warga
        modelWarga = new DefaultTableModel(
                new String[]{"No. Rumah", "Nama KK", "Jml Anggota", "Terbayar", "Status Bayar"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelWarga = new JTable(modelWarga);
        tabelWarga.setRowHeight(26);
        tabelWarga.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelWarga.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabelWarga.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Renderer warna status: Lunas = hijau, Belum Lunas = oranye, Belum Bayar = merah
        tabelWarga.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String status = String.valueOf(val);
                if (StatusPembayaran.LUNAS.getLabel().equals(status)) {
                    setForeground(new Color(0x27AE60));
                } else if (StatusPembayaran.BELUM_LUNAS.getLabel().equals(status)) {
                    setForeground(new Color(0xE67E22));
                } else {
                    setForeground(new Color(0xE74C3C));
                }
                setFont(getFont().deriveFont(Font.BOLD));
                if (sel) setForeground(Color.WHITE);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(tabelWarga);

        // Tombol catat pembayaran
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnCatat = tombol("💳 Catat Pembayaran", new Color(0x27AE60));
        JButton btnHapus = tombol("🗑 Hapus Pembayaran",  new Color(0xE74C3C));
        btnCatat.addActionListener(e -> dialogCatatPembayaran());
        btnHapus.addActionListener(e -> hapusPembayaran());
        btnPanel.add(btnCatat); btnPanel.add(btnHapus);

        p.add(cariPanel, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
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

    private void muatPeriodeAktif() {
        try {
            periodeAktif = periodeDAO.cariAktif();
            if (periodeAktif != null) {
                lblPeriodeAktif.setText("📅 Periode Aktif: " + periodeAktif.getTahun());
            } else {
                lblPeriodeAktif.setText("⚠️ Belum ada periode aktif!");
                lblPeriodeAktif.setForeground(new Color(0xE74C3C));
            }
        } catch (SQLException e) {
            lblPeriodeAktif.setText("Error memuat periode");
        }
    }

    private void muatWarga(String keyword) {
        if (periodeAktif == null) return;
        try {
            dataWarga = keyword.isEmpty() ? wargaDAO.semua() : wargaDAO.cari(keyword);
            modelWarga.setRowCount(0);
            for (Warga w : dataWarga) {
                Pembayaran p = pembayaranDAO.cariByWargaDanPeriode(w.getIdWarga(), periodeAktif.getIdPeriode());
                int terbayar = (p != null) ? p.getJumlahJiwa() : 0;
                StatusPembayaran status = (p != null) ? p.getStatus() : StatusPembayaran.BELUM_BAYAR;
                modelWarga.addRow(new Object[]{
                        w.getNoRumah(), w.getNamaKepalaKeluarga(), w.getJumlahAnggota(),
                        terbayar + " / " + w.getJumlahAnggota() + " jiwa",
                        status.getLabel()
                });
            }
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal memuat data: " + e.getMessage());
        }
    }

    private void dialogCatatPembayaran() {
        if (periodeAktif == null) {
            MainFrame.showError(this, "Tidak ada periode aktif. Silakan set periode aktif terlebih dahulu.");
            return;
        }
        int row = tabelWarga.getSelectedRow();
        if (row < 0) { MainFrame.showError(this, "Pilih warga terlebih dahulu."); return; }

        Warga warga = dataWarga.get(row);
        Pembayaran existing;
        try {
            existing = pembayaranDAO.cariByWargaDanPeriode(warga.getIdWarga(), periodeAktif.getIdPeriode());
        } catch (SQLException e) {
            MainFrame.showError(this, "Error: " + e.getMessage()); return;
        }

        int sudahDibayar = (existing != null) ? existing.getJumlahJiwa() : 0;
        int sisaJiwa = warga.getJumlahAnggota() - sudahDibayar;

        if (sisaJiwa <= 0) {
            MainFrame.showInfo(this, warga.getNamaKepalaKeluarga() + " sudah LUNAS ("
                    + sudahDibayar + "/" + warga.getJumlahAnggota() + " jiwa) untuk periode "
                    + periodeAktif.getTahun() + ".");
            return;
        }

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Catat Pembayaran Zakat", true);
        dlg.setSize(430, 400);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        // ---- Info progres di bagian atas ----
        JLabel lblProgres = new JLabel("Sudah dibayar: " + sudahDibayar + " dari "
                + warga.getJumlahAnggota() + " jiwa" + (existing != null ? " (akan diakumulasi)" : ""));
        lblProgres.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblProgres.setForeground(new Color(0x555555));
        lblProgres.setBorder(new EmptyBorder(14, 16, 0, 16));

        JPanel form = new JPanel(new GridLayout(7, 2, 8, 8));
        form.setBorder(new EmptyBorder(12, 16, 8, 16));

        JLabel lblNama   = new JLabel(warga.getNamaKepalaKeluarga());
        lblNama.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        JLabel lblPeriode = new JLabel(String.valueOf(periodeAktif.getTahun()));
        JSpinner spJiwa  = new JSpinner(new SpinnerNumberModel(sisaJiwa, 1, sisaJiwa, 1));
        JComboBox<MetodePembayaran> cbMetode = new JComboBox<>(MetodePembayaran.values());
        JTextField tfBeras = new JTextField(hitungSaranBeras(sisaJiwa).toPlainString());
        JTextField tfUang  = new JTextField("0");

        // Update field beras/uang sesuai metode yang dipilih
        cbMetode.addActionListener(e -> {
            MetodePembayaran m = (MetodePembayaran) cbMetode.getSelectedItem();
            if (m == MetodePembayaran.BERAS) {
                tfBeras.setEnabled(true); tfUang.setEnabled(false); tfUang.setText("0");
            } else if (m == MetodePembayaran.UANG) {
                tfBeras.setEnabled(false); tfBeras.setText("0"); tfUang.setEnabled(true);
            } else {
                tfBeras.setEnabled(true); tfUang.setEnabled(true);
            }
        });

        // Saran otomatis jumlah beras mengikuti jumlah jiwa yang diisi kali ini
        ChangeListener saranBerasListener = e -> {
            MetodePembayaran m = (MetodePembayaran) cbMetode.getSelectedItem();
            if (m != MetodePembayaran.UANG) {
                int jiwaKaliIni = (int) spJiwa.getValue();
                tfBeras.setText(hitungSaranBeras(jiwaKaliIni).toPlainString());
            }
        };
        spJiwa.addChangeListener(saranBerasListener);

        form.add(new JLabel("Warga:"));            form.add(lblNama);
        form.add(new JLabel("Periode:"));          form.add(lblPeriode);
        form.add(new JLabel("Jumlah Jiwa (kali ini):")); form.add(spJiwa);
        form.add(new JLabel("Metode:"));           form.add(cbMetode);
        form.add(new JLabel("Beras (kg):"));       form.add(tfBeras);
        form.add(new JLabel("Uang (Rp):"));        form.add(tfUang);
        form.add(new JLabel(""));                  form.add(new JLabel("* saran beras = 2.5 kg/jiwa"));

        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSimpan = new JButton("Simpan"); JButton btnBatal = new JButton("Batal");
        btnSimpan.setBackground(new Color(0x27AE60)); btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);
        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                BigDecimal beras = new BigDecimal(tfBeras.getText().replace(",", ".").trim());
                BigDecimal uang  = new BigDecimal(tfUang.getText().replace(",", ".").trim());
                MetodePembayaran metode = (MetodePembayaran) cbMetode.getSelectedItem();
                int jiwaKaliIni = (int) spJiwa.getValue();

                // status diisi placeholder -- DAO yang menentukan status final otomatis
                Pembayaran pBaru = new Pembayaran(
                        warga.getIdWarga(), periodeAktif.getIdPeriode(),
                        LocalDate.now(), jiwaKaliIni,
                        metode, beras, uang, StatusPembayaran.BELUM_BAYAR);

                pembayaranDAO.catatPembayaran(pBaru, warga.getJumlahAnggota());

                int totalSetelahIni = sudahDibayar + jiwaKaliIni;
                String statusAkhir = (totalSetelahIni >= warga.getJumlahAnggota()) ? "LUNAS ✅" : "BELUM LUNAS ⏳";
                MainFrame.showInfo(dlg, "Pembayaran dicatat.\nTotal: " + totalSetelahIni + "/"
                        + warga.getJumlahAnggota() + " jiwa\nStatus: " + statusAkhir);
                dlg.dispose();
                muatWarga(tfCariWarga.getText().trim());
            } catch (NumberFormatException ex) {
                MainFrame.showError(dlg, "Format angka beras/uang tidak valid.");
            } catch (SQLException ex) {
                MainFrame.showError(dlg, "Gagal menyimpan: " + ex.getMessage());
            }
        });
        btnP.add(btnBatal); btnP.add(btnSimpan);

        dlg.add(lblProgres, BorderLayout.NORTH);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnP, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private BigDecimal hitungSaranBeras(int jumlahJiwa) {
        return BERAS_PER_JIWA.multiply(BigDecimal.valueOf(jumlahJiwa)).setScale(2, RoundingMode.HALF_UP);
    }

    private void hapusPembayaran() {
        if (periodeAktif == null) return;
        int row = tabelWarga.getSelectedRow();
        if (row < 0) { MainFrame.showError(this, "Pilih warga terlebih dahulu."); return; }
        Warga warga = dataWarga.get(row);
        try {
            Pembayaran p = pembayaranDAO.cariByWargaDanPeriode(warga.getIdWarga(), periodeAktif.getIdPeriode());
            if (p == null) { MainFrame.showInfo(this, "Warga ini belum memiliki catatan pembayaran."); return; }
            if (!MainFrame.konfirmasi(this, "Hapus SELURUH catatan pembayaran " + warga.getNamaKepalaKeluarga()
                    + "?\n(Termasuk akumulasi " + p.getJumlahJiwa() + " jiwa yang sudah tercatat)")) return;
            pembayaranDAO.hapus(p.getIdPembayaran());
            muatWarga(tfCariWarga.getText().trim());
            MainFrame.showInfo(this, "Pembayaran berhasil dihapus.");
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal: " + e.getMessage());
        }
    }
}