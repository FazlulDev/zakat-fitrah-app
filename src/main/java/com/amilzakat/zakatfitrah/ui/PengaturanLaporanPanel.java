package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.PengaturanDAO;
import com.amilzakat.zakatfitrah.model.Pengaturan;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

import javax.imageio.ImageIO;

/**
 * Halaman "Pengaturan Laporan" -- tempat mengedit identitas lembaga
 * (nama, alamat, logo), catatan tambahan, dan info penandatangan yang
 * dipakai di kop surat & bagian bawah laporan (Pembayaran & Distribusi).
 *
 * Semua laporan membaca data ini secara dinamis dari database, sehingga
 * aplikasi bisa dipakai organisasi/komplek lain cukup dengan mengganti
 * pengaturan di sini -- tanpa perlu ubah kode program sama sekali.
 */
public class PengaturanLaporanPanel extends JPanel {

    private final MainFrame mainFrame;
    private final PengaturanDAO pengaturanDAO = new PengaturanDAO();

    private JTextField tfNamaLembaga1;
    private JTextField tfNamaLembaga2;
    private JTextArea taAlamat;
    private JLabel lblPreviewLogo;
    private JTextArea taCatatan;
    private JTextField tfNamaKetua, tfJabatanKetua;
    private JTextField tfNamaBendahara, tfJabatanBendahara;

    private byte[] logoTerpilih; // buffer logo yang sedang diedit (belum tentu sudah disimpan)

    public PengaturanLaporanPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 12));
        setBackground(MainFrame.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        add(buatHeader(), BorderLayout.NORTH);
        add(buatFormScroll(), BorderLayout.CENTER);
        add(buatTombolSimpan(), BorderLayout.SOUTH);

        muatData();
    }

    private JPanel buatHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel lbl = new JLabel("Pengaturan Laporan");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JLabel sub = new JLabel("Identitas lembaga ini akan tampil di kop surat semua laporan (Pembayaran & Distribusi).");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(0x777777));

        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.add(lbl);
        wrap.add(sub);
        p.add(wrap, BorderLayout.WEST);
        return p;
    }

    private JScrollPane buatFormScroll() {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));

        container.add(buatSeksiIdentitas());
        container.add(Box.createVerticalStrut(14));
        container.add(buatSeksiLogo());
        container.add(Box.createVerticalStrut(14));
        container.add(buatSeksiCatatan());
        container.add(Box.createVerticalStrut(14));
        container.add(buatSeksiPenandatangan());

        JScrollPane scroll = new JScrollPane(container);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel seksi(String judul) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(), judul,
                TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 13)));
        return p;
    }

    // ---- Seksi 1: Identitas lembaga ----
    private JPanel buatSeksiIdentitas() {
        JPanel p = seksi("Identitas Lembaga");
        p.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tfNamaLembaga1 = new JTextField(30);
        tfNamaLembaga2 = new JTextField(30);
        taAlamat = new JTextArea(3, 30);
        taAlamat.setLineWrap(true);
        taAlamat.setWrapStyleWord(true);
        JScrollPane alamatScroll = new JScrollPane(taAlamat);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        p.add(new JLabel("Nama Lembaga (baris 1):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        p.add(tfNamaLembaga1, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        p.add(new JLabel("Nama Lembaga (baris 2):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        p.add(tfNamaLembaga2, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        p.add(new JLabel("Alamat:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        p.add(alamatScroll, gbc);

        return p;
    }

    // ---- Seksi 2: Logo ----
    private JPanel buatSeksiLogo() {
        JPanel p = seksi("Logo Lembaga");
        p.setLayout(new BorderLayout(12, 0));

        lblPreviewLogo = new JLabel();
        lblPreviewLogo.setPreferredSize(new Dimension(90, 90));
        lblPreviewLogo.setHorizontalAlignment(SwingConstants.CENTER);
        lblPreviewLogo.setBorder(BorderFactory.createLineBorder(new Color(0xDDDDDD)));

        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombolPanel.setOpaque(false);
        JButton btnUpload = new JButton("📁 Upload Logo Baru");
        JButton btnHapus  = new JButton("🗑 Hapus Logo");
        btnUpload.addActionListener(e -> pilihLogoBaru());
        btnHapus.addActionListener(e -> {
            logoTerpilih = null;
            lblPreviewLogo.setIcon(null);
            lblPreviewLogo.setText("Tanpa Logo");
        });
        tombolPanel.add(btnUpload);
        tombolPanel.add(btnHapus);

        p.add(lblPreviewLogo, BorderLayout.WEST);
        p.add(tombolPanel, BorderLayout.CENTER);
        return p;
    }

    // ---- Seksi 3: Catatan tambahan ----
    private JPanel buatSeksiCatatan() {
        JPanel p = seksi("Catatan Tambahan pada Laporan (opsional)");
        p.setLayout(new BorderLayout());
        taCatatan = new JTextArea(3, 30);
        taCatatan.setLineWrap(true);
        taCatatan.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(taCatatan);
        scroll.setPreferredSize(new Dimension(400, 70));

        JLabel keterangan = new JLabel("Teks ini akan muncul di bagian bawah laporan, sebelum bagian tanda tangan.");
        keterangan.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        keterangan.setForeground(new Color(0x888888));
        keterangan.setBorder(new EmptyBorder(4, 0, 0, 0));

        p.add(scroll, BorderLayout.CENTER);
        p.add(keterangan, BorderLayout.SOUTH);
        return p;
    }

    // ---- Seksi 4: Penandatangan ----
    private JPanel buatSeksiPenandatangan() {
        JPanel p = seksi("Penandatangan Laporan");
        p.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tfNamaKetua = new JTextField(20);
        tfJabatanKetua = new JTextField("Ketua", 15);
        tfNamaBendahara = new JTextField(20);
        tfJabatanBendahara = new JTextField("Bendahara", 15);

        gbc.gridx = 0; gbc.gridy = 0;
        p.add(new JLabel("Jabatan Penandatangan 1:"), gbc);
        gbc.gridx = 1;
        p.add(tfJabatanKetua, gbc);
        gbc.gridx = 2;
        p.add(new JLabel("Nama:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        p.add(tfNamaKetua, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        p.add(new JLabel("Jabatan Penandatangan 2:"), gbc);
        gbc.gridx = 1;
        p.add(tfJabatanBendahara, gbc);
        gbc.gridx = 2;
        p.add(new JLabel("Nama:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        p.add(tfNamaBendahara, gbc);

        JLabel keterangan = new JLabel("Kosongkan nama kalau tidak ingin bagian tanda tangan ini muncul di laporan.");
        keterangan.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        keterangan.setForeground(new Color(0x888888));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        p.add(keterangan, gbc);

        return p;
    }

    private JPanel buatTombolSimpan() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.setOpaque(false);
        JButton btnSimpan = new JButton("💾 Simpan Pengaturan");
        btnSimpan.setBackground(new Color(0x27AE60));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);
        btnSimpan.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btnSimpan.setBorder(new EmptyBorder(8, 18, 8, 18));
        btnSimpan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSimpan.addActionListener(e -> simpan());
        p.add(btnSimpan);
        return p;
    }

    private void muatData() {
        try {
            Pengaturan p = pengaturanDAO.ambil();
            tfNamaLembaga1.setText(nonNull(p.getNamaLembaga1()));
            tfNamaLembaga2.setText(nonNull(p.getNamaLembaga2()));
            taAlamat.setText(nonNull(p.getAlamat()));
            taCatatan.setText(nonNull(p.getCatatanTambahan()));
            tfNamaKetua.setText(nonNull(p.getNamaKetua()));
            tfJabatanKetua.setText(p.getJabatanKetua() != null ? p.getJabatanKetua() : "Ketua");
            tfNamaBendahara.setText(nonNull(p.getNamaBendahara()));
            tfJabatanBendahara.setText(p.getJabatanBendahara() != null ? p.getJabatanBendahara() : "Bendahara");

            logoTerpilih = p.getLogo();
            tampilkanPreviewLogo();
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal memuat pengaturan: " + e.getMessage());
        }
    }

    private String nonNull(String s) {
        return s != null ? s : "";
    }

    private void tampilkanPreviewLogo() {
        if (logoTerpilih == null || logoTerpilih.length == 0) {
            lblPreviewLogo.setIcon(null);
            lblPreviewLogo.setText("Tanpa Logo");
            return;
        }
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(logoTerpilih));
            Image scaled = img.getScaledInstance(84, 84, Image.SCALE_SMOOTH);
            lblPreviewLogo.setIcon(new ImageIcon(scaled));
            lblPreviewLogo.setText(null);
        } catch (Exception e) {
            lblPreviewLogo.setIcon(null);
            lblPreviewLogo.setText("Gagal baca");
        }
    }

    private void pilihLogoBaru() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Gambar (PNG, JPG)", "png", "jpg", "jpeg"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        try {
            BufferedImage img = ImageIO.read(file);
            if (img == null) {
                MainFrame.showError(this, "File yang dipilih bukan gambar yang valid.");
                return;
            }
            // Logo di laporan cuma ditampilkan kecil (~60-90px), jadi diperkecil
            // dulu sebelum disimpan -- supaya ukuran filenya jauh lebih ringan
            // dan tidak melebihi batas ukuran paket data MySQL (max_allowed_packet).
            BufferedImage resized = perkecilGambar(img, 300);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(resized, "png", baos);
            logoTerpilih = baos.toByteArray();

            if (logoTerpilih.length > 900_000) {
                MainFrame.showError(this, "Logo masih terlalu besar setelah dikecilkan ("
                        + (logoTerpilih.length / 1024) + " KB). Coba pilih gambar lain yang lebih sederhana.");
                logoTerpilih = null;
                tampilkanPreviewLogo();
                return;
            }

            tampilkanPreviewLogo();
        } catch (IOException e) {
            MainFrame.showError(this, "Gagal membaca file gambar: " + e.getMessage());
        }
    }

    /** Mengecilkan gambar supaya sisi terpanjangnya tidak lebih dari maksDimensi, menjaga rasio aspek. */
    private BufferedImage perkecilGambar(BufferedImage asli, int maksDimensi) {
        int lebarAsli = asli.getWidth();
        int tinggiAsli = asli.getHeight();
        if (lebarAsli <= maksDimensi && tinggiAsli <= maksDimensi) {
            return asli; // sudah cukup kecil, tidak perlu diubah
        }

        double skala = Math.min((double) maksDimensi / lebarAsli, (double) maksDimensi / tinggiAsli);
        int lebarBaru = Math.max(1, (int) Math.round(lebarAsli * skala));
        int tinggiBaru = Math.max(1, (int) Math.round(tinggiAsli * skala));

        BufferedImage hasil = new BufferedImage(lebarBaru, tinggiBaru, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = hasil.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(asli, 0, 0, lebarBaru, tinggiBaru, null);
        g2.dispose();
        return hasil;
    }

    private void simpan() {
        if (tfNamaLembaga1.getText().trim().isEmpty()) {
            MainFrame.showError(this, "Nama Lembaga (baris 1) wajib diisi.");
            return;
        }
        try {
            Pengaturan p = new Pengaturan(
                    tfNamaLembaga1.getText().trim(),
                    tfNamaLembaga2.getText().trim(),
                    taAlamat.getText().trim(),
                    logoTerpilih,
                    taCatatan.getText().trim(),
                    tfNamaKetua.getText().trim(),
                    tfJabatanKetua.getText().trim().isEmpty() ? "Ketua" : tfJabatanKetua.getText().trim(),
                    tfNamaBendahara.getText().trim(),
                    tfJabatanBendahara.getText().trim().isEmpty() ? "Bendahara" : tfJabatanBendahara.getText().trim()
            );
            pengaturanDAO.simpan(p);
            MainFrame.showInfo(this, "Pengaturan laporan berhasil disimpan.\nPerubahan akan langsung terlihat di menu Laporan.");
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal menyimpan: " + e.getMessage());
        }
    }
}