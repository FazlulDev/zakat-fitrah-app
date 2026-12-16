package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.DistribusiDAO;
import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.model.Distribusi;
import com.amilzakat.zakatfitrah.model.Periode;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.PrinterException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.util.List;

/**
 * F08 - Laporan Distribusi Zakat Fitrah.
 * Menampilkan laporan dengan kop surat Panitia Amil Zakat (PAZ), tabel per
 * mustahik (Nama, Kategori, Beras, Uang, Keterangan), baris total, dan
 * export PDF siap cetak -- format konsisten dengan Laporan Pembayaran.
 */
public class LaporanDistribusiPanel extends JPanel {

    // ---- Identitas kop surat (sama dengan LaporanPembayaranPanel) ----
    private String NAMA_LEMBAGA_1 = "PANITIA AMIL ZAKAT (PAZ)";
    private String NAMA_LEMBAGA_2 = "";
    private String ALAMAT_LEMBAGA = "";
    private static final String LOGO_RESOURCE = "/images/logo_paz.png";

    private final MainFrame mainFrame;
    private final PeriodeDAO periodeDAO       = new PeriodeDAO();
    private final DistribusiDAO distribusiDAO = new DistribusiDAO();

    JComboBox<Periode> cbPeriode;
    JTable tabel;
    DefaultTableModel modelTabel;
    List<Distribusi> dataLaporan;
    JLabel lblRingkasan;

    private BigDecimal totalBeras = BigDecimal.ZERO;
    private BigDecimal totalUang  = BigDecimal.ZERO;

    public LaporanDistribusiPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 10));
        setBackground(MainFrame.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        muatPengaturan();
        add(buatKopSurat(), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);

        muatPeriode();
    }

    // =========================================================================
    // Kop surat (letterhead)
    // =========================================================================
    private JPanel buatKopSurat() {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(0, 0, 12, 0));

        JPanel kop = new JPanel(new BorderLayout(14, 0));
        kop.setOpaque(false);
        kop.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0x1B6C3A)),
                new EmptyBorder(0, 0, 10, 0)));

        JLabel lblLogo = new JLabel(loadLogoIcon(LOGO_RESOURCE, 62, 62));
        kop.add(lblLogo, BorderLayout.WEST);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));

        JLabel l1 = new JLabel(NAMA_LEMBAGA_1);
        l1.setFont(new Font("Segoe UI", Font.BOLD, 17));
        l1.setForeground(new Color(0x1B6C3A));

        JLabel l2 = new JLabel(NAMA_LEMBAGA_2);
        l2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l2.setForeground(new Color(0x1B6C3A));

        JLabel l3 = new JLabel(ALAMAT_LEMBAGA);
        l3.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l3.setForeground(new Color(0x555555));

        teks.add(l1); teks.add(l2); teks.add(Box.createVerticalStrut(2)); teks.add(l3);
        kop.add(teks, BorderLayout.CENTER);

        JLabel judul = new JLabel("LAPORAN DISTRIBUSI ZAKAT FITRAH", SwingConstants.CENTER);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 15));
        judul.setBorder(new EmptyBorder(10, 0, 0, 0));
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);

        wrap.add(kop);
        wrap.add(judul);
        return wrap;
    }

    private ImageIcon loadLogoIcon(String resourcePath, int width, int height) {
        if (logoKustom != null) {
            ImageIcon kustom = new ImageIcon(logoKustom);
            if (kustom.getIconWidth() > 0) {
                return new ImageIcon(kustom.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));
            }
        }
        java.net.URL url = getClass().getResource(resourcePath);
        if (url == null) {
            return new ImageIcon(new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB));
        }
        ImageIcon original = new ImageIcon(url);
        Image scaled = original.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    // =========================================================================
    // Konten (filter + tabel + footer)
    // =========================================================================
    private JPanel buatKonten() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);

        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        baris.setOpaque(false);

        cbPeriode = new JComboBox<>();
        cbPeriode.setPreferredSize(new Dimension(130, 28));
        cbPeriode.addActionListener(e -> muatLaporan());

        JButton btnCetak  = tombol("🖨️ Cetak",      new Color(0x2980B9));
        JButton btnPdf    = tombol("📄 Export PDF", new Color(0xC0392B));
        JButton btnExport = tombol("💾 Export CSV", new Color(0x8E44AD));
        btnCetak.addActionListener(e -> cetak());
        btnPdf.addActionListener(e -> exportPdf());
        btnExport.addActionListener(e -> exportCsv());

        baris.add(new JLabel("Periode:")); baris.add(cbPeriode);
        baris.add(Box.createHorizontalStrut(16));
        baris.add(btnCetak); baris.add(btnPdf); baris.add(btnExport);

        p.add(baris, BorderLayout.NORTH);
        p.add(buatTabel(), BorderLayout.CENTER);
        p.add(buatFooter(), BorderLayout.SOUTH);
        return p;
    }

    private JScrollPane buatTabel() {
        modelTabel = new DefaultTableModel(
                new String[]{"No", "Nama Mustahik", "Kategori", "Beras (Kg)", "Uang (Rp)", "Keterangan"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowHeight(26);
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabel.getColumnModel().getColumn(0).setPreferredWidth(35);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(180);

        // Baris "JUMLAH" ditebalkan, kolom lain rata tengah
        tabel.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(col == 1 || col == 5 ? LEFT : CENTER);
                setFont(getFont().deriveFont(Font.PLAIN));
                setForeground(Color.BLACK);
                setBackground(Color.WHITE);

                Object namaCell = t.getValueAt(row, 1);
                if ("JUMLAH".equals(namaCell)) {
                    setFont(getFont().deriveFont(Font.BOLD));
                    setBackground(new Color(0xF0F0F0));
                }
                if (sel) { setForeground(Color.WHITE); setBackground(t.getSelectionBackground()); }
                return this;
            }
        });

        return new JScrollPane(tabel);
    }

    private JPanel buatFooter() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(8, 0, 0, 0));
        lblRingkasan = new JLabel(" ");
        lblRingkasan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRingkasan.setForeground(new Color(0x22, 0x8B, 0x4A));
        p.add(lblRingkasan, BorderLayout.WEST);
        return p;
    }

    private JButton tombol(String teks, Color warna) {
        JButton btn = new JButton(teks);
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btn.setMargin(new Insets(4, 10, 4, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // =========================================================================
    // Muat data
    // =========================================================================
    private void muatPeriode() {
        try {
            List<Periode> list = periodeDAO.semua();
            cbPeriode.removeAllItems();
            for (Periode p : list) cbPeriode.addItem(p);
            list.stream().filter(Periode::isAktif).findFirst()
                    .ifPresent(p -> cbPeriode.setSelectedItem(p));
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal memuat periode: " + e.getMessage());
        }
    }

    private void muatLaporan() {
        Periode periode = (Periode) cbPeriode.getSelectedItem();
        if (periode == null) return;
        try {
            dataLaporan = distribusiDAO.semuaByPeriode(periode.getIdPeriode());
            modelTabel.setRowCount(0);
            totalBeras = BigDecimal.ZERO;
            totalUang  = BigDecimal.ZERO;
            int no = 1;

            for (Distribusi d : dataLaporan) {
                totalBeras = totalBeras.add(d.getJumlahBeras());
                totalUang  = totalUang.add(d.getJumlahUang());
                modelTabel.addRow(new Object[]{
                        no++,
                        d.getNamaMustahik(),
                        d.getKategoriMustahik().getLabel(),
                        d.getJumlahBeras().stripTrailingZeros().toPlainString(),
                        String.format("%,.0f", d.getJumlahUang()),
                        d.getKeterangan() != null ? d.getKeterangan() : ""
                });
            }

            // Baris total, konsisten dengan format Laporan Pembayaran
            modelTabel.addRow(new Object[]{"", "JUMLAH", "",
                    totalBeras.stripTrailingZeros().toPlainString(), String.format("%,.0f", totalUang), ""});

            lblRingkasan.setText(String.format(
                    "  %d penerima  |  Total Beras: %s kg  |  Total Uang: Rp %,.0f",
                    dataLaporan.size(), totalBeras.stripTrailingZeros().toPlainString(), totalUang));
        } catch (SQLException e) {
            MainFrame.showError(this, "Gagal memuat laporan: " + e.getMessage());
        }
    }

    // =========================================================================
    // Cetak & Export CSV
    // =========================================================================
    private void cetak() {
        try {
            boolean ok = tabel.print(JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat(NAMA_LEMBAGA_1 + " - " + NAMA_LEMBAGA_2),
                    new MessageFormat("Halaman {0}"));
            if (ok) MainFrame.showInfo(this, "Laporan berhasil dicetak.");
        } catch (PrinterException e) {
            MainFrame.showError(this, "Gagal mencetak: " + e.getMessage());
        }
    }

    private void exportCsv() {
        if (dataLaporan == null || dataLaporan.isEmpty()) {
            MainFrame.showError(this, "Tidak ada data untuk diekspor."); return;
        }
        JFileChooser fc = new JFileChooser();
        Periode periode = (Periode) cbPeriode.getSelectedItem();
        fc.setSelectedFile(new java.io.File("laporan_distribusi_" + (periode != null ? periode.getTahun() : "all") + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (FileWriter fw = new FileWriter(fc.getSelectedFile())) {
            fw.write("No,Nama Mustahik,Kategori,Beras (Kg),Uang (Rp),Keterangan\n");
            int no = 1;
            for (Distribusi d : dataLaporan) {
                fw.write(String.format("%d,%s,%s,%s,%s,%s\n",
                        no++, d.getNamaMustahik(), d.getKategoriMustahik().getLabel(),
                        d.getJumlahBeras().toPlainString(), d.getJumlahUang().toPlainString(),
                        d.getKeterangan() != null ? d.getKeterangan().replace(",", ";") : ""));
            }
            fw.write(String.format(",JUMLAH,,%s,%s,\n", totalBeras.toPlainString(), totalUang.toPlainString()));
            MainFrame.showInfo(this, "Berhasil diekspor ke:\n" + fc.getSelectedFile().getAbsolutePath());
        } catch (Exception e) {
            MainFrame.showError(this, "Gagal ekspor: " + e.getMessage());
        }
    }


    // =========================================================================
    // Identitas lembaga dari menu "Pengaturan Laporan" (fallback ke nilai bawaan)
    // =========================================================================
    private byte[] logoKustom;
    private String catatanTambahan = "", namaKetua = "", jabatanKetua = "Ketua", namaBendahara = "", jabatanBendahara = "Bendahara";

    private void muatPengaturan() {
        try {
            com.amilzakat.zakatfitrah.model.Pengaturan pg = new com.amilzakat.zakatfitrah.dao.PengaturanDAO().ambil();
            if (notBlank(pg.getNamaLembaga1())) NAMA_LEMBAGA_1 = pg.getNamaLembaga1().trim();
            NAMA_LEMBAGA_2 = pg.getNamaLembaga2() == null ? "" : pg.getNamaLembaga2().trim();
            if (notBlank(pg.getAlamat())) ALAMAT_LEMBAGA = pg.getAlamat().trim();
            if (pg.adaLogo()) logoKustom = pg.getLogo();
            if (notBlank(pg.getCatatanTambahan())) catatanTambahan = pg.getCatatanTambahan().trim();
            if (notBlank(pg.getNamaKetua())) namaKetua = pg.getNamaKetua().trim();
            if (notBlank(pg.getJabatanKetua())) jabatanKetua = pg.getJabatanKetua().trim();
            if (notBlank(pg.getNamaBendahara())) namaBendahara = pg.getNamaBendahara().trim();
            if (notBlank(pg.getJabatanBendahara())) jabatanBendahara = pg.getJabatanBendahara().trim();
        } catch (Exception e) {
            // Tabel/koneksi bermasalah: pakai identitas bawaan agar laporan tetap bisa dibuka.
            System.err.println("Pengaturan lembaga tidak dimuat: " + e.getMessage());
        }
    }

    private static boolean notBlank(String s) { return s != null && !s.isBlank(); }

    /** Font PDF standar (Helvetica) hanya mendukung Latin-1; karakter lain diganti '?' agar PDF tidak gagal dibuat. */
    private static String aman(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (char ch : s.toCharArray()) sb.append(ch >= 32 && ch <= 255 ? ch : (ch == '\n' || ch == '\r' || ch == '\t' ? ' ' : '?'));
        return sb.toString();
    }

    /** Catatan tambahan + kolom tanda tangan di bagian bawah PDF. */
    private void gambarPenutup(PDPageContentStream cs, PDFont fontBold, PDFont fontNormal,
                               float lebarHalaman, float y) throws IOException {
        if (!catatanTambahan.isEmpty()) {
            cs.beginText(); cs.setFont(fontBold, 8.5f); cs.newLineAtOffset(MARGIN, y); cs.showText("Catatan:"); cs.endText();
            y -= 12;
            for (String baris : catatanTambahan.split("\\R")) {
                StringBuilder cur = new StringBuilder();
                for (String kata : baris.split(" ")) {
                    if (cur.length() + kata.length() + 1 > 105) {
                        cs.beginText(); cs.setFont(fontNormal, 8.5f); cs.newLineAtOffset(MARGIN, y); cs.showText(aman(cur.toString())); cs.endText();
                        y -= 11; cur.setLength(0);
                    }
                    if (cur.length() > 0) cur.append(' ');
                    cur.append(kata);
                }
                cs.beginText(); cs.setFont(fontNormal, 8.5f); cs.newLineAtOffset(MARGIN, y); cs.showText(aman(cur.toString())); cs.endText();
                y -= 11;
            }
            y -= 10;
        }
        float xKiri = MARGIN + 30, xKanan = lebarHalaman - MARGIN - 170;
        String[][] ttd = {{jabatanKetua, namaKetua}, {jabatanBendahara, namaBendahara}};
        float[] xs = {xKiri, xKanan};
        for (int i = 0; i < 2; i++) {
            cs.beginText(); cs.setFont(fontNormal, 9); cs.newLineAtOffset(xs[i], y); cs.showText(aman(ttd[i][0])); cs.endText();
            String nama = ttd[i][1].isEmpty() ? "(................................)" : aman(ttd[i][1]);
            cs.beginText(); cs.setFont(fontBold, 9); cs.newLineAtOffset(xs[i], y - 48); cs.showText(nama); cs.endText();
        }
    }

    // =========================================================================
    // Export PDF (Apache PDFBox) — kop surat + tabel, siap cetak
    // =========================================================================
    private static final float MARGIN = 40f;
    private static final float[] LEBAR_KOLOM = {30, 150, 85, 65, 75, 130}; // No, Nama, Kategori, Beras, Uang, Keterangan
    private static final float TINGGI_BARIS = 18f;

    private void exportPdf() {
        if (dataLaporan == null || dataLaporan.isEmpty()) {
            MainFrame.showError(this, "Tidak ada data untuk diekspor."); return;
        }
        Periode periode = (Periode) cbPeriode.getSelectedItem();

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("laporan_distribusi_" + (periode != null ? periode.getTahun() : "all") + ".pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try (PDDocument doc = new PDDocument()) {
            PDFont fontBold   = PDType1Font.HELVETICA_BOLD;
            PDFont fontNormal = PDType1Font.HELVETICA;

            PDImageXObject logo = muatLogoPdf(doc);

            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(doc, page);
            float lebarHalaman = page.getMediaBox().getWidth();
            float y = page.getMediaBox().getHeight() - MARGIN;

            y = gambarKopSurat(cs, logo, fontBold, fontNormal, lebarHalaman, y, periode);
            y = gambarHeaderTabel(cs, fontBold, MARGIN, y);

            int no = 1;
            for (Distribusi d : dataLaporan) {
                if (y < MARGIN + TINGGI_BARIS * 3) {
                    cs.close();
                    page = new PDPage(PDRectangle.A4);
                    doc.addPage(page);
                    cs = new PDPageContentStream(doc, page);
                    y = page.getMediaBox().getHeight() - MARGIN;
                    y = gambarHeaderTabel(cs, fontBold, MARGIN, y);
                }
                String[] nilai = {
                        String.valueOf(no++),
                        d.getNamaMustahik(),
                        d.getKategoriMustahik().getLabel(),
                        d.getJumlahBeras().stripTrailingZeros().toPlainString(),
                        String.format("%,.0f", d.getJumlahUang()),
                        d.getKeterangan() != null ? d.getKeterangan() : ""
                };
                gambarBarisTabel(cs, fontNormal, MARGIN, y, nilai);
                y -= TINGGI_BARIS;
            }

            // Baris total
            String[] baristotal = {"", "JUMLAH", "",
                    totalBeras.stripTrailingZeros().toPlainString(), String.format("%,.0f", totalUang), ""};
            gambarBarisTabel(cs, fontBold, MARGIN, y, baristotal);
            y -= TINGGI_BARIS;

            // Catatan & tanda tangan dari Pengaturan Laporan
            if (y < MARGIN + 130) {
                cs.close();
                page = new PDPage(PDRectangle.A4);
                doc.addPage(page);
                cs = new PDPageContentStream(doc, page);
                y = page.getMediaBox().getHeight() - MARGIN;
            }
            gambarPenutup(cs, fontBold, fontNormal, lebarHalaman, y - 14);

            cs.close();
            doc.save(fc.getSelectedFile());
            MainFrame.showInfo(this, "PDF berhasil disimpan ke:\n" + fc.getSelectedFile().getAbsolutePath());
        } catch (IOException | IllegalArgumentException e) {
            MainFrame.showError(this, "Gagal membuat PDF: " + e.getMessage());
        }
    }

    /** Memuat logo dari classpath sebagai PDImageXObject untuk ditempel di PDF. */
    private PDImageXObject muatLogoPdf(PDDocument doc) {
        try (InputStream in = logoKustom != null
                ? new java.io.ByteArrayInputStream(logoKustom) : getClass().getResourceAsStream(LOGO_RESOURCE)) {
            if (in == null) return null;
            BufferedImage img = ImageIO.read(in);
            return LosslessFactory.createFromImage(doc, img);
        } catch (IOException e) {
            return null;
        }
    }

    private float gambarKopSurat(PDPageContentStream cs, PDImageXObject logo, PDFont fontBold, PDFont fontNormal,
                                  float lebarHalaman, float y, Periode periode) throws IOException {
        float logoSize = 46f;
        if (logo != null) {
            cs.drawImage(logo, MARGIN, y - logoSize + 10, logoSize, logoSize);
        }

        float xTeks = MARGIN + logoSize + 12;
        cs.beginText();
        cs.setFont(fontBold, 13);
        cs.newLineAtOffset(xTeks, y - 8);
        cs.showText(aman(NAMA_LEMBAGA_1));
        cs.endText();

        cs.beginText();
        cs.setFont(fontBold, 12);
        cs.newLineAtOffset(xTeks, y - 23);
        cs.showText(aman(NAMA_LEMBAGA_2));
        cs.endText();

        cs.beginText();
        cs.setFont(fontNormal, 8.5f);
        cs.newLineAtOffset(xTeks, y - 36);
        cs.showText(aman(ALAMAT_LEMBAGA));
        cs.endText();

        y -= 50;
        cs.setLineWidth(1.2f);
        cs.moveTo(MARGIN, y);
        cs.lineTo(lebarHalaman - MARGIN, y);
        cs.stroke();
        y -= 16;

        String judul = "LAPORAN DISTRIBUSI ZAKAT FITRAH"
                + (periode != null ? " - PERIODE " + periode.getTahun() : "");
        float lebarJudul = fontBold.getStringWidth(judul) / 1000 * 12;
        cs.beginText();
        cs.setFont(fontBold, 12);
        cs.newLineAtOffset((lebarHalaman - lebarJudul) / 2, y);
        cs.showText(judul);
        cs.endText();

        y -= 18;
        return y;
    }

    private float gambarHeaderTabel(PDPageContentStream cs, PDFont fontBold, float x, float y) throws IOException {
        String[] header = {"No", "Nama Mustahik", "Kategori", "Beras (Kg)", "Uang (Rp)", "Keterangan"};
        gambarBarisTabel(cs, fontBold, x, y, header);
        return y - TINGGI_BARIS;
    }

    /** Menggambar satu baris tabel (garis kotak + teks per kolom). */
    private void gambarBarisTabel(PDPageContentStream cs, PDFont font, float x, float y, String[] nilai) throws IOException {
        float xCur = x;
        float tinggi = TINGGI_BARIS;

        for (int i = 0; i < LEBAR_KOLOM.length; i++) {
            float lebar = LEBAR_KOLOM[i];
            cs.setLineWidth(0.6f);
            cs.addRect(xCur, y - tinggi + 4, lebar, tinggi);
            cs.stroke();

            String teks = i < nilai.length && nilai[i] != null ? nilai[i] : "";
            cs.beginText();
            cs.setFont(font, 8.5f);
            cs.newLineAtOffset(xCur + 3, y - tinggi + 8);
            cs.showText(teks.length() > 30 ? teks.substring(0, 30) : teks);
            cs.endText();

            xCur += lebar;
        }
    }
}