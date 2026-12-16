package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.WargaDAO;
import com.amilzakat.zakatfitrah.model.Warga;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

/**
 * Dialog untuk memilih salah satu data warga yang sudah ada, untuk dijadikan
 * mustahik -- supaya nama & alamat tidak perlu diketik ulang.
 *
 * Menampilkan seluruh data warga dalam tabel, dilengkapi kolom pencarian
 * (nama / no. rumah) untuk memfilter kalau datanya banyak.
 *
 * Cara pakai:
 *   Warga w = PilihWargaDialog.tampilkan(parentComponent);
 *   if (w != null) {
 *       // user memilih warga w
 *   }
 */
public class PilihWargaDialog extends JDialog {

    private final WargaDAO wargaDAO = new WargaDAO();

    private JTable tabel;
    private DefaultTableModel modelTabel;
    private JTextField tfCari;
    private List<Warga> dataWarga;
    private Warga terpilih;

    private static final String[] KOLOM = {"Blok", "No. Rumah", "Nama Kepala Keluarga"};

    /** Warga yang disembunyikan karena sudah menjadi mustahik (berdasarkan id warga / nama). */
    private java.util.Set<Integer> idWargaTerpakai = new java.util.HashSet<>();
    private java.util.Set<String> namaTerpakai = new java.util.HashSet<>();

    private PilihWargaDialog(Window owner, java.util.Set<Integer> idTerpakai, java.util.Set<String> namaDipakai) {
        super(owner, "Pilih dari Data Warga", ModalityType.APPLICATION_MODAL);
        if (idTerpakai != null) this.idWargaTerpakai = idTerpakai;
        if (namaDipakai != null) this.namaTerpakai = namaDipakai;
        setSize(540, 430);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);
        add(buatTabel(), BorderLayout.CENTER);
        add(buatFooter(), BorderLayout.SOUTH);

        muatData("");
    }

    private JPanel buatHeader() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(16, 16, 10, 16));

        JLabel lbl = new JLabel("Pilih warga yang akan dijadikan mustahik (yang sudah terdaftar tidak ditampilkan):");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel cariPanel = new JPanel(new BorderLayout(6, 0));
        tfCari = new JTextField();
        tfCari.putClientProperty("JTextField.placeholderText", "Cari nama / no rumah...");
        tfCari.addActionListener(e -> muatData(tfCari.getText().trim()));

        JButton btnCari = new JButton("🔍 Cari");
        btnCari.addActionListener(e -> muatData(tfCari.getText().trim()));

        cariPanel.add(tfCari, BorderLayout.CENTER);
        cariPanel.add(btnCari, BorderLayout.EAST);

        p.add(lbl, BorderLayout.NORTH);
        p.add(cariPanel, BorderLayout.SOUTH);
        return p;
    }

    private JScrollPane buatTabel() {
        modelTabel = new DefaultTableModel(KOLOM, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowHeight(26);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabel.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(260);

        // Klik dua kali pada baris = langsung pilih (mempercepat alur kerja)
        tabel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    pilihBarisTerpilih();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(new EmptyBorder(0, 16, 0, 16));
        return scroll;
    }

    private JPanel buatFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        JButton btnBatal = new JButton("Batal");
        JButton btnPilih = new JButton("Pilih Warga Ini");
        btnPilih.setBackground(new Color(0x27AE60));
        btnPilih.setForeground(Color.WHITE);
        btnPilih.setFocusPainted(false);

        btnBatal.addActionListener(e -> { terpilih = null; dispose(); });
        btnPilih.addActionListener(e -> pilihBarisTerpilih());

        p.add(btnBatal);
        p.add(btnPilih);
        return p;
    }

    private void pilihBarisTerpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            MainFrame.showError(this, "Pilih salah satu warga terlebih dahulu.");
            return;
        }
        terpilih = dataWarga.get(row);
        dispose();
    }

    private void muatData(String keyword) {
        try {
            List<Warga> hasil = keyword.isEmpty() ? wargaDAO.semua() : wargaDAO.cari(keyword);
            dataWarga = new java.util.ArrayList<>();
            for (Warga w : hasil) {
                String nama = w.getNamaKepalaKeluarga() == null ? "" : w.getNamaKepalaKeluarga().trim().toLowerCase();
                if (!idWargaTerpakai.contains(w.getIdWarga()) && !namaTerpakai.contains(nama)) dataWarga.add(w);
            }
            modelTabel.setRowCount(0);
            for (Warga w : dataWarga) {
                modelTabel.addRow(new Object[]{w.getBlok(), w.getNoRumah(), w.getNamaKepalaKeluarga()});
            }
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal memuat data warga: " + e.getMessage());
        }
    }

    /**
     * Menampilkan dialog pemilihan warga secara modal.
     *
     * @param parent komponen pemanggil (biasanya dialog form mustahik)
     * @return Warga yang dipilih, atau null jika dibatalkan
     */
    public static Warga tampilkan(Component parent) {
        return tampilkan(parent, null, null);
    }

    /** Versi yang menyembunyikan warga yang sudah menjadi mustahik (cegah nama ganda). */
    public static Warga tampilkan(Component parent, java.util.Set<Integer> idWargaTerpakai, java.util.Set<String> namaTerpakai) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        PilihWargaDialog dlg = new PilihWargaDialog(owner, idWargaTerpakai, namaTerpakai);
        dlg.setVisible(true);
        return dlg.terpilih;
    }
}