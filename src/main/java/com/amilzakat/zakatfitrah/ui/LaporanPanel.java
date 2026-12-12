package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.DistribusiDAO;
import com.amilzakat.zakatfitrah.dao.PembayaranDAO;
import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.dao.WargaDAO;
import com.amilzakat.zakatfitrah.model.Distribusi;
import com.amilzakat.zakatfitrah.model.Pembayaran;
import com.amilzakat.zakatfitrah.model.Periode;
import com.amilzakat.zakatfitrah.ui.theme.Components;
import com.amilzakat.zakatfitrah.ui.theme.RoundedPanel;
import com.amilzakat.zakatfitrah.ui.theme.StatCard;
import com.amilzakat.zakatfitrah.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Modul laporan dan cetak (F07, F08).
 */
public class LaporanPanel extends ModulePanel {

    private static final String[] JENIS_LAPORAN = {
            "Rekap Pembayaran",
            "Daftar Pembayaran",
            "Monitoring Belum Bayar",
            "Rekap Distribusi",
            "Daftar Distribusi"
    };

    private final PeriodeDAO periodeDAO = new PeriodeDAO();
    private final WargaDAO wargaDAO = new WargaDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();
    private final DistribusiDAO distribusiDAO = new DistribusiDAO();

    private final JComboBox<Periode> periodeCombo = new JComboBox<>();
    private final JComboBox<String> jenisCombo = new JComboBox<>(JENIS_LAPORAN);
    private final JTextArea reportArea = new JTextArea();
    private final JLabel saldoLabel = new JLabel(" ");

    private final StatCard cardBerasMasuk = new StatCard("Beras Terkumpul", "rice", Theme.EMERALD);
    private final StatCard cardUangMasuk = new StatCard("Uang Terkumpul", "coins", Theme.GOLD);
    private final StatCard cardBerasKeluar = new StatCard("Beras Tersalur", "send", Theme.INFO);
    private final StatCard cardUangKeluar = new StatCard("Uang Tersalur", "wallet", Theme.INFO);

    private boolean loadingPeriods;

    public LaporanPanel() {
        super();

        periodeCombo.setPreferredSize(new Dimension(150, 36));
        jenisCombo.setPreferredSize(new Dimension(190, 36));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.add(Components.text("Periode", Theme.font(Font.BOLD, 11.5f),
                Theme.TEXT_SECONDARY));
        filters.add(periodeCombo);
        filters.add(Box.createHorizontalStrut(4));
        filters.add(Components.text("Jenis", Theme.font(Font.BOLD, 11.5f),
                Theme.TEXT_SECONDARY));
        filters.add(jenisCombo);

        JButton tampil = Components.secondary("Tampilkan", "search");
        JButton cetak = Components.primary("Cetak / PDF", "printer");
        JButton simpan = Components.secondary("Simpan .txt", "download");

        RoundedPanel controlCard = Components.card();
        controlCard.add(Components.toolbar(filters, tampil, cetak, simpan), BorderLayout.CENTER);

        saldoLabel.setFont(Theme.font(Font.BOLD, 11.5f));
        saldoLabel.setForeground(Theme.EMERALD_DEEP);
        RoundedPanel saldoStrip = new RoundedPanel();
        saldoStrip.setLayout(new BorderLayout());
        saldoStrip.setFill(Theme.GREEN_SOFT);
        saldoStrip.setCardBorder(false);
        saldoStrip.setShadow(false);
        saldoStrip.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        saldoStrip.add(saldoLabel, BorderLayout.CENTER);

        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        reportArea.setEditable(false);
        reportArea.setBackground(Theme.CARD);
        reportArea.setForeground(Theme.TEXT);
        reportArea.setMargin(new java.awt.Insets(14, 16, 14, 16));
        reportArea.setLineWrap(false);
        reportArea.setText("Pilih periode dan jenis laporan, lalu tekan Tampilkan.");

        JScrollPane reportScroll = new JScrollPane(reportArea);
        reportScroll.setBorder(BorderFactory.createEmptyBorder());
        reportScroll.getViewport().setBackground(Theme.CARD);
        reportScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        reportScroll.getVerticalScrollBar().setUnitIncrement(16);

        RoundedPanel previewCard = Components.card();
        JPanel previewHeader = new JPanel();
        previewHeader.setOpaque(false);
        previewHeader.setLayout(new BoxLayout(previewHeader, BoxLayout.Y_AXIS));
        JLabel previewTitle = new JLabel("Pratinjau Laporan");
        previewTitle.setFont(Theme.font(Font.BOLD, 13.5f));
        previewTitle.setForeground(Theme.TEXT);
        previewTitle.setAlignmentX(LEFT_ALIGNMENT);
        JLabel previewHint = new JLabel("Siap dicetak ke printer atau disimpan sebagai berkas .txt");
        previewHint.setFont(Theme.SMALL);
        previewHint.setForeground(Theme.TEXT_MUTED);
        previewHint.setAlignmentX(LEFT_ALIGNMENT);
        previewHeader.add(previewTitle);
        previewHeader.add(Box.createVerticalStrut(3));
        previewHeader.add(previewHint);
        previewCard.add(previewHeader, BorderLayout.NORTH);
        previewCard.add(reportScroll, BorderLayout.CENTER);

        JPanel topArea = new JPanel(new BorderLayout(0, 12));
        topArea.setOpaque(false);
        topArea.add(controlCard, BorderLayout.NORTH);
        topArea.add(saldoStrip, BorderLayout.CENTER);

        JPanel main = new JPanel(new BorderLayout(0, 14));
        main.setOpaque(false);
        main.add(topArea, BorderLayout.NORTH);
        main.add(previewCard, BorderLayout.CENTER);

        buildStandardBody(
                Components.statsRow(cardBerasMasuk, cardUangMasuk, cardBerasKeluar, cardUangKeluar),
                new JPanel(),
                main);

        tampil.addActionListener(e -> generateReport());
        jenisCombo.addActionListener(e -> {
            if (!loadingPeriods && selectedPeriode() != null) {
                generateReport();
            }
        });
        periodeCombo.addActionListener(e -> {
            if (!loadingPeriods) {
                generateReport();
            }
        });
        cetak.addActionListener(e -> printReport());
        simpan.addActionListener(e -> saveReport());
    }

    @Override
    public void refreshData() throws SQLException {
        reloadPeriods();
        if (selectedPeriode() != null) {
            generateReport();
        }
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
                reportArea.setText("Belum ada periode zakat.");
                saldoLabel.setText("Belum ada data untuk dilaporkan.");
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

    private Periode selectedPeriode() {
        return periodeCombo.getSelectedItem() instanceof Periode p ? p : null;
    }

    private void generateReport() {
        if (loadingPeriods) {
            return;
        }
        Periode periode = selectedPeriode();
        if (periode == null) {
            UIUtils.info(this, "Pilih periode terlebih dahulu.");
            return;
        }
        try {
            String jenis = (String) jenisCombo.getSelectedItem();
            reportArea.setText(buildReport(periode, jenis));
            reportArea.setCaretPosition(0);
            updateSummary(periode);
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal membuat laporan.", e);
        }
    }

    private void updateSummary(Periode periode) throws SQLException {
        BigDecimal berasMasuk = BigDecimal.ZERO;
        BigDecimal uangMasuk = BigDecimal.ZERO;
        for (Pembayaran pembayaran : pembayaranDAO.findByPeriode(periode.getIdPeriode(), null)) {
            berasMasuk = berasMasuk.add(pembayaran.getJumlahBeras());
            uangMasuk = uangMasuk.add(pembayaran.getJumlahUang());
        }
        BigDecimal berasKeluar = BigDecimal.ZERO;
        BigDecimal uangKeluar = BigDecimal.ZERO;
        for (Distribusi distribusi : distribusiDAO.findByPeriode(periode.getIdPeriode())) {
            berasKeluar = berasKeluar.add(distribusi.getJumlahBeras());
            uangKeluar = uangKeluar.add(distribusi.getJumlahUang());
        }

        cardBerasMasuk.setValue(UIUtils.formatKg(berasMasuk) + " kg");
        cardUangMasuk.setValue(UIUtils.formatRupiahCompact(uangMasuk));
        cardBerasKeluar.setValue(UIUtils.formatKg(berasKeluar) + " kg");
        cardUangKeluar.setValue(UIUtils.formatRupiahCompact(uangKeluar));

        saldoLabel.setText(String.format(
                "Sisa zakat periode %d:  %s kg  dan  %s",
                periode.getTahun(),
                UIUtils.formatKg(berasMasuk.subtract(berasKeluar)),
                UIUtils.formatRupiah(uangMasuk.subtract(uangKeluar))));
    }

    private String buildReport(Periode periode, String jenis) throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("=====================================================================\n");
        sb.append("            SISTEM INFORMASI PENGELOLAAN ZAKAT FITRAH\n");
        sb.append("=====================================================================\n");
        sb.append("Laporan : ").append(jenis).append('\n');
        sb.append("Periode : ").append(periode.getTahun()).append('\n');
        sb.append("Dicetak : ").append(LocalDate.now()).append('\n');
        sb.append("---------------------------------------------------------------------\n");

        switch (jenis) {
            case "Daftar Pembayaran" -> appendDaftarPembayaran(sb, periode);
            case "Monitoring Belum Bayar" -> appendMonitoring(sb, periode);
            case "Rekap Distribusi" -> appendRekapDistribusi(sb, periode);
            case "Daftar Distribusi" -> appendDaftarDistribusi(sb, periode);
            default -> appendRekapPembayaran(sb, periode);
        }
        return sb.toString();
    }

    private void appendRekapPembayaran(StringBuilder sb, Periode periode) throws SQLException {
        List<Pembayaran> list = pembayaranDAO.findByPeriode(periode.getIdPeriode(), null);
        int totalWarga = wargaDAO.count();
        int jiwa = 0;
        BigDecimal beras = BigDecimal.ZERO;
        BigDecimal uang = BigDecimal.ZERO;
        for (Pembayaran pembayaran : list) {
            jiwa += pembayaran.getJumlahJiwa();
            beras = beras.add(pembayaran.getJumlahBeras());
            uang = uang.add(pembayaran.getJumlahUang());
        }
        sb.append(String.format("Jumlah warga terdata        : %d KK%n", totalWarga));
        sb.append(String.format("Sudah membayar (Lunas)      : %d KK%n", list.size()));
        sb.append(String.format("Belum membayar              : %d KK%n",
                Math.max(0, totalWarga - list.size())));
        sb.append(String.format("Total jiwa dibayar          : %d jiwa%n", jiwa));
        sb.append(String.format("Total beras diterima        : %s kg%n", UIUtils.formatKg(beras)));
        sb.append(String.format("Total uang diterima         : %s%n", UIUtils.formatRupiah(uang)));
    }

    private void appendDaftarPembayaran(StringBuilder sb, Periode periode) throws SQLException {
        List<Pembayaran> list = pembayaranDAO.findByPeriode(periode.getIdPeriode(), null);
        sb.append(String.format("%-4s %-8s %-22s %-11s %5s %-15s %10s %14s%n",
                "No", "Rumah", "Nama", "Tanggal", "Jiwa", "Metode", "Beras(kg)", "Uang"));
        sb.append("------------------------------------------------------------------------------------\n");
        int no = 1;
        for (Pembayaran pembayaran : list) {
            sb.append(String.format("%-4d %-8s %-22s %-11s %5d %-15s %10s %14s%n",
                    no++,
                    fit(pembayaran.getNoRumah(), 8),
                    fit(pembayaran.getNamaKepalaKeluarga(), 22),
                    pembayaran.getTanggal() == null ? "" : pembayaran.getTanggal().toString(),
                    pembayaran.getJumlahJiwa(),
                    fit(pembayaran.getMetode(), 15),
                    UIUtils.formatKg(pembayaran.getJumlahBeras()),
                    UIUtils.formatRupiah(pembayaran.getJumlahUang())));
        }
        sb.append("------------------------------------------------------------------------------------\n");
        sb.append(String.format("Jumlah data: %d%n", list.size()));
    }

    private void appendMonitoring(StringBuilder sb, Periode periode) throws SQLException {
        List<Pembayaran> list = pembayaranDAO.monitoring(periode.getIdPeriode(), null);
        sb.append(String.format("Jumlah warga belum membayar : %d KK%n%n", list.size()));
        sb.append(String.format("%-4s %-8s %-25s %6s%n", "No", "Rumah", "Nama", "Jiwa"));
        sb.append("------------------------------------------------------\n");
        int no = 1;
        for (Pembayaran pembayaran : list) {
            sb.append(String.format("%-4d %-8s %-25s %6d%n",
                    no++,
                    fit(pembayaran.getNoRumah(), 8),
                    fit(pembayaran.getNamaKepalaKeluarga(), 25),
                    pembayaran.getJumlahJiwa()));
        }
    }

    private void appendRekapDistribusi(StringBuilder sb, Periode periode) throws SQLException {
        List<Distribusi> list = distribusiDAO.findByPeriode(periode.getIdPeriode());
        BigDecimal beras = BigDecimal.ZERO;
        BigDecimal uang = BigDecimal.ZERO;
        for (Distribusi distribusi : list) {
            beras = beras.add(distribusi.getJumlahBeras());
            uang = uang.add(distribusi.getJumlahUang());
        }
        sb.append(String.format("Jumlah transaksi distribusi : %d%n", list.size()));
        sb.append(String.format("Total beras disalurkan      : %s kg%n", UIUtils.formatKg(beras)));
        sb.append(String.format("Total uang disalurkan       : %s%n", UIUtils.formatRupiah(uang)));

        List<String> kategori = new ArrayList<>();
        for (Distribusi distribusi : list) {
            String k = UIUtils.text(distribusi.getKategori());
            if (!kategori.contains(k)) {
                kategori.add(k);
            }
        }
        Collections.sort(kategori);

        sb.append("\nRincian per kategori mustahik:\n");
        sb.append(String.format("%-20s %5s %14s %16s%n", "Kategori", "Jml", "Beras(kg)", "Uang"));
        sb.append("-------------------------------------------------------------\n");
        for (String k : kategori) {
            int jumlah = 0;
            BigDecimal totalBeras = BigDecimal.ZERO;
            BigDecimal totalUang = BigDecimal.ZERO;
            for (Distribusi distribusi : list) {
                if (k.equals(UIUtils.text(distribusi.getKategori()))) {
                    jumlah++;
                    totalBeras = totalBeras.add(distribusi.getJumlahBeras());
                    totalUang = totalUang.add(distribusi.getJumlahUang());
                }
            }
            sb.append(String.format("%-20s %5d %14s %16s%n",
                    k, jumlah, UIUtils.formatKg(totalBeras), UIUtils.formatRupiah(totalUang)));
        }
    }

    private void appendDaftarDistribusi(StringBuilder sb, Periode periode) throws SQLException {
        List<Distribusi> list = distribusiDAO.findByPeriode(periode.getIdPeriode());
        sb.append(String.format("%-4s %-11s %-22s %-14s %10s %14s%n",
                "No", "Tanggal", "Mustahik", "Kategori", "Beras(kg)", "Uang"));
        sb.append("--------------------------------------------------------------------------------\n");
        int no = 1;
        for (Distribusi distribusi : list) {
            sb.append(String.format("%-4d %-11s %-22s %-14s %10s %14s%n",
                    no++,
                    distribusi.getTanggal() == null ? "" : distribusi.getTanggal().toString(),
                    fit(distribusi.getNamaMustahik(), 22),
                    fit(distribusi.getKategori(), 14),
                    UIUtils.formatKg(distribusi.getJumlahBeras()),
                    UIUtils.formatRupiah(distribusi.getJumlahUang())));
        }
        sb.append("--------------------------------------------------------------------------------\n");
        sb.append(String.format("Jumlah data: %d%n", list.size()));
    }

    private void printReport() {
        if (reportArea.getText().trim().isEmpty()) {
            UIUtils.info(this, "Tampilkan laporan terlebih dahulu.");
            return;
        }
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Laporan Zakat Fitrah");
        job.setPrintable(new ReportPrintable(reportArea.getText()));
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException e) {
                UIUtils.error(this, "Gagal mencetak laporan.", e);
            }
        }
    }

    private void saveReport() {
        String text = reportArea.getText();
        if (text.trim().isEmpty()) {
            UIUtils.info(this, "Tampilkan laporan terlebih dahulu.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan");
        chooser.setSelectedFile(new File("laporan-zakat-fitrah.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(chooser.getSelectedFile()), StandardCharsets.UTF_8)) {
            writer.write(text);
            UIUtils.info(this, "Laporan disimpan ke:\n" + chooser.getSelectedFile().getAbsolutePath());
        } catch (IOException e) {
            UIUtils.error(this, "Gagal menyimpan laporan.", e);
        }
    }

    private static String fit(String value, int max) {
        String text = UIUtils.text(value);
        return text.length() <= max ? text : text.substring(0, max);
    }

    /**
     * Pencetak laporan berbasis teks dengan pagination sederhana.
     */
    private static final class ReportPrintable implements Printable {

        private final String[] lines;
        private final Font font = new Font(Font.MONOSPACED, Font.PLAIN, 9);

        ReportPrintable(String text) {
            this.lines = text.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        }

        @Override
        public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
            if (pageIndex < 0) {
                return Printable.NO_SUCH_PAGE;
            }
            Graphics2D g2 = (Graphics2D) graphics;
            g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            g2.setFont(font);

            int lineHeight = g2.getFontMetrics().getHeight();
            int linesPerPage = Math.max(1, (int) (pageFormat.getImageableHeight() / lineHeight));
            int start = pageIndex * linesPerPage;
            if (start >= lines.length) {
                return Printable.NO_SUCH_PAGE;
            }

            int y = g2.getFontMetrics().getAscent();
            for (int i = start; i < lines.length && i < start + linesPerPage; i++) {
                g2.drawString(lines[i], 0, y);
                y += lineHeight;
            }
            return Printable.PAGE_EXISTS;
        }
    }
}
