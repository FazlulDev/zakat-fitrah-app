package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.DistribusiDAO;
import com.amilzakat.zakatfitrah.dao.MustahikDAO;
import com.amilzakat.zakatfitrah.dao.PembayaranDAO;
import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.dao.WargaDAO;
import com.amilzakat.zakatfitrah.model.Distribusi;
import com.amilzakat.zakatfitrah.model.Pembayaran;
import com.amilzakat.zakatfitrah.model.Periode;
import com.amilzakat.zakatfitrah.ui.theme.BadgeRenderer;
import com.amilzakat.zakatfitrah.ui.theme.Components;
import com.amilzakat.zakatfitrah.ui.theme.RoundedPanel;
import com.amilzakat.zakatfitrah.ui.theme.StatCard;
import com.amilzakat.zakatfitrah.ui.theme.TableCard;
import com.amilzakat.zakatfitrah.ui.theme.Theme;
import com.amilzakat.zakatfitrah.util.AppConstants;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PieLabelLinkStyle;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.RingPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dashboard: ringkasan periode aktif, kartu statistik, grafik, dan aktivitas.
 * Semua angka dan grafik berasal dari database, bukan data contoh.
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private final WargaDAO wargaDAO = new WargaDAO();
    private final PeriodeDAO periodeDAO = new PeriodeDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();
    private final MustahikDAO mustahikDAO = new MustahikDAO();
    private final DistribusiDAO distribusiDAO = new DistribusiDAO();

    private final JLabel welcomeYear = new JLabel("-");
    private final JLabel welcomeStatus = new JLabel("Memuat data periode...");

    private final StatCard cardPeriode = new StatCard("Periode Aktif", "calendar", Theme.EMERALD);
    private final StatCard cardWarga = new StatCard("Data Warga", "users", Theme.EMERALD);
    private final StatCard cardJiwa = new StatCard("Total Jiwa", "users", Theme.INFO);
    private final StatCard cardLunas = new StatCard("Sudah Bayar", "check", Theme.SUCCESS);
    private final StatCard cardBelum = new StatCard("Belum Bayar", "clock", Theme.WARNING);
    private final StatCard cardBeras = new StatCard("Beras Diterima", "rice", Theme.EMERALD);
    private final StatCard cardUang = new StatCard("Uang Diterima", "coins", Theme.GOLD);
    private final StatCard cardMustahik = new StatCard("Mustahik Terdata", "gift", Theme.INFO);
    private final StatCard cardBerasDist = new StatCard("Beras Tersalur", "send", Theme.EMERALD);
    private final StatCard cardUangDist = new StatCard("Uang Tersalur", "coins", Theme.INFO);

    private final JPanel statusChartHolder = new JPanel(new BorderLayout());
    private final JPanel distribusiChartHolder = new JPanel(new BorderLayout());

    private final DefaultTableModel recentModel = new DefaultTableModel(
            new String[]{"Tanggal", "No Rumah", "Warga", "Metode", "Beras", "Uang", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable recentTable = new JTable(recentModel);
    private final TableCard recentCard;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        JPanel canvas = new JPanel(new GridBagLayout());
        canvas.setOpaque(false);
        canvas.setBorder(BorderFactory.createEmptyBorder(22, 26, 26, 26));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 0, 16, 0);

        gc.gridy = 0;
        canvas.add(welcomeCard(), gc);

        gc.gridy = 1;
        canvas.add(statsGrid(), gc);

        gc.gridy = 2;
        canvas.add(chartsRow(), gc);

        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 0, 0);
        Components.styleTable(recentTable);
        recentTable.setAutoCreateRowSorter(false);
        recentTable.getColumnModel().getColumn(6).setCellRenderer(new BadgeRenderer());
        recentCard = new TableCard(recentTable,
                Components.emptyState("wallet", "Belum ada pembayaran",
                        "Pembayaran yang dicatat akan muncul di sini."));
        canvas.add(recentActivityCard(), gc);

        gc.gridy = 4;
        gc.weighty = 1;
        canvas.add(Box.createGlue(), gc);

        JScrollPane scroll = new JScrollPane(canvas);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(true);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        statusChartHolder.setOpaque(false);
        distribusiChartHolder.setOpaque(false);
    }

    // ---- Bagian tampilan -------------------------------------------------

    private JPanel welcomeCard() {
        JPanel card = new JPanel(new BorderLayout(24, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    int w = getWidth();
                    int h = getHeight();
                    g2.setPaint(new GradientPaint(0, 0, Theme.EMERALD, w, h, Theme.EMERALD_DEEP));
                    g2.fillRoundRect(0, 0, w - 1, h - 1, 18, 18);

                    g2.setStroke(new BasicStroke(1.2f));
                    g2.setColor(Theme.alpha(Theme.GOLD, 40));
                    g2.drawOval(w - 190, h / 2 - 130, 260, 260);
                    g2.setColor(Theme.alpha(Color.WHITE, 22));
                    g2.drawOval(w - 150, h / 2 - 90, 180, 180);
                    g2.setColor(Theme.alpha(Color.WHITE, 8));
                    g2.fillOval(w - 110, h / 2 - 50, 100, 100);
                } finally {
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));
        card.setPreferredSize(new Dimension(0, 148));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("SISTEM INFORMASI ZAKAT FITRAH");
        eyebrow.setFont(Theme.font(Font.BOLD, 9.5f));
        eyebrow.setForeground(Theme.GOLD);
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel("Selamat Datang di Zakat Fitrah");
        title.setFont(Theme.WELCOME_TITLE);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Kelola pembayaran, data warga, dan distribusi zakat dalam satu sistem.");
        subtitle.setFont(Theme.font(Font.PLAIN, 12.5f));
        subtitle.setForeground(new Color(0xC7E9DC));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        left.add(eyebrow);
        left.add(Box.createVerticalStrut(9));
        left.add(title);
        left.add(Box.createVerticalStrut(7));
        left.add(subtitle);

        RoundedPanel periodBox = new RoundedPanel();
        periodBox.setLayout(new BoxLayout(periodBox, BoxLayout.Y_AXIS));
        periodBox.setFill(Theme.alpha(Color.WHITE, 20));
        periodBox.setCardBorder(false);
        periodBox.setShadow(false);
        periodBox.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        periodBox.setPreferredSize(new Dimension(210, 96));

        JLabel periodCaption = new JLabel("PERIODE AKTIF");
        periodCaption.setFont(Theme.font(Font.BOLD, 9f));
        periodCaption.setForeground(new Color(0xB6E3D2));
        periodCaption.setAlignmentX(LEFT_ALIGNMENT);

        welcomeYear.setFont(Theme.font(Font.BOLD, 30f));
        welcomeYear.setForeground(Color.WHITE);
        welcomeYear.setAlignmentX(LEFT_ALIGNMENT);

        welcomeStatus.setFont(Theme.font(Font.PLAIN, 10.5f));
        welcomeStatus.setForeground(new Color(0xC7E9DC));
        welcomeStatus.setAlignmentX(LEFT_ALIGNMENT);

        periodBox.add(periodCaption);
        periodBox.add(Box.createVerticalStrut(2));
        periodBox.add(welcomeYear);
        periodBox.add(welcomeStatus);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(periodBox, BorderLayout.EAST);

        card.add(left, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private JPanel statsGrid() {
        JPanel grid = new JPanel(new GridLayout(0, 5, 14, 14));
        grid.setOpaque(false);
        grid.add(cardPeriode);
        grid.add(cardWarga);
        grid.add(cardJiwa);
        grid.add(cardLunas);
        grid.add(cardBelum);
        grid.add(cardBeras);
        grid.add(cardUang);
        grid.add(cardMustahik);
        grid.add(cardBerasDist);
        grid.add(cardUangDist);
        grid.setPreferredSize(new Dimension(0, 258));
        return grid;
    }

    private JPanel chartsRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 306));
        row.add(chartCard("Status Pembayaran",
                "Perbandingan warga yang sudah dan belum membayar", statusChartHolder));
        row.add(chartCard("Distribusi per Asnaf",
                "Jumlah transaksi penyaluran pada periode aktif", distribusiChartHolder));
        return row;
    }

    private JPanel chartCard(String title, String subtitle, JPanel holder) {
        RoundedPanel card = Components.card();
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.BOLD, 13.5f));
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.SMALL);
        subtitleLabel.setForeground(Theme.TEXT_MUTED);
        subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);

        header.add(titleLabel);
        header.add(Box.createVerticalStrut(3));
        header.add(subtitleLabel);

        card.add(header, BorderLayout.NORTH);
        card.add(holder, BorderLayout.CENTER);
        return card;
    }

    private JPanel recentActivityCard() {
        RoundedPanel card = Components.card();
        card.setPreferredSize(new Dimension(0, 336));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Aktivitas Pembayaran Terbaru");
        title.setFont(Theme.font(Font.BOLD, 13.5f));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Enam transaksi terakhir pada periode aktif");
        subtitle.setFont(Theme.SMALL);
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(3));
        header.add(subtitle);

        card.add(header, BorderLayout.NORTH);
        card.add(recentCard, BorderLayout.CENTER);
        return card;
    }

    // ---- Data ------------------------------------------------------------

    @Override
    public void refreshData() throws SQLException {
        int totalWarga = wargaDAO.count();
        cardWarga.setValue(String.valueOf(totalWarga));
        cardJiwa.setValue(String.valueOf(wargaDAO.totalJiwa()));
        cardMustahik.setValue(String.valueOf(mustahikDAO.count()));

        Periode aktif = periodeDAO.findAktif();
        if (aktif == null) {
            welcomeYear.setText("—");
            welcomeStatus.setText("Belum ada periode aktif");
            resetPeriodCards();
            showChartPlaceholder(statusChartHolder, "calendar", "Belum ada periode aktif",
                    "Aktifkan periode pada menu Periode Zakat.");
            showChartPlaceholder(distribusiChartHolder, "send", "Belum ada distribusi",
                    "Data penyaluran akan tampil setelah periode aktif dibuat.");
            recentModel.setRowCount(0);
            recentCard.setEmpty(true);
            return;
        }

        cardPeriode.setValue(String.valueOf(aktif.getTahun()));
        welcomeYear.setText(String.valueOf(aktif.getTahun()));
        welcomeStatus.setText("Data mengacu pada periode ini");

        List<Pembayaran> pembayaran = pembayaranDAO.findByPeriode(aktif.getIdPeriode(), null);
        BigDecimal beras = BigDecimal.ZERO;
        BigDecimal uang = BigDecimal.ZERO;
        for (Pembayaran p : pembayaran) {
            beras = beras.add(p.getJumlahBeras());
            uang = uang.add(p.getJumlahUang());
        }
        int lunas = pembayaran.size();
        int belum = Math.max(0, totalWarga - lunas);

        cardLunas.setValue(lunas + " KK");
        cardBelum.setValue(belum + " KK");
        cardBeras.setValue(UIUtils.formatKg(beras) + " kg");
        cardUang.setValue(UIUtils.formatRupiahCompact(uang));

        List<Distribusi> distribusi = distribusiDAO.findByPeriode(aktif.getIdPeriode());
        BigDecimal berasDist = BigDecimal.ZERO;
        BigDecimal uangDist = BigDecimal.ZERO;
        for (Distribusi d : distribusi) {
            berasDist = berasDist.add(d.getJumlahBeras());
            uangDist = uangDist.add(d.getJumlahUang());
        }
        cardBerasDist.setValue(UIUtils.formatKg(berasDist) + " kg");
        cardUangDist.setValue(UIUtils.formatRupiahCompact(uangDist));

        updateStatusChart(lunas, belum);
        updateDistribusiChart(distribusi);
        updateRecent(pembayaran);
    }

    private void resetPeriodCards() {
        cardPeriode.setValue("-");
        cardLunas.setValue("-");
        cardBelum.setValue("-");
        cardBeras.setValue("-");
        cardUang.setValue("-");
        cardBerasDist.setValue("-");
        cardUangDist.setValue("-");
    }

    private void updateStatusChart(int lunas, int belum) {
        if (lunas + belum == 0) {
            showChartPlaceholder(statusChartHolder, "users", "Belum ada data warga",
                    "Tambahkan data warga untuk melihat status pembayaran.");
            return;
        }
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        dataset.setValue("Sudah bayar", lunas);
        dataset.setValue("Belum bayar", belum);

        JFreeChart chart = ChartFactory.createRingChart(null, dataset, false, true, false);
        chart.setBackgroundPaint(Theme.CARD);
        chart.setBorderVisible(false);
        chart.setPadding(new RectangleInsets(0, 0, 0, 0));

        RingPlot plot = (RingPlot) chart.getPlot();
        plot.setBackgroundPaint(Theme.CARD);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setSectionDepth(0.36);
        plot.setSeparatorsVisible(false);
        plot.setSectionPaint("Sudah bayar", Theme.GREEN);
        plot.setSectionPaint("Belum bayar", new Color(0xE2E8F0));
        plot.setLabelFont(Theme.font(Font.PLAIN, 11f));
        plot.setLabelPaint(Theme.TEXT_SECONDARY);
        plot.setLabelBackgroundPaint(Theme.CARD);
        plot.setLabelOutlinePaint(null);
        plot.setLabelShadowPaint(null);
        plot.setLabelLinkPaint(Theme.BORDER);
        plot.setLabelLinkStyle(PieLabelLinkStyle.QUAD_CURVE);
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator(
                "{0}: {1} KK",
                NumberFormat.getIntegerInstance(LOCALE_ID),
                NumberFormat.getPercentInstance(LOCALE_ID)));
        plot.setInteriorGap(0.04);

        replaceChart(statusChartHolder, chart);
    }

    private void updateDistribusiChart(List<Distribusi> distribusi) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String kategori : AppConstants.KATEGORI_MUSTAHIK) {
            counts.put(kategori, 0);
        }
        for (Distribusi d : distribusi) {
            String kategori = d.getKategori() == null ? "Lainnya" : d.getKategori();
            counts.merge(kategori, 1, Integer::sum);
        }
        boolean hasData = counts.values().stream().anyMatch(value -> value > 0);
        if (!hasData) {
            showChartPlaceholder(distribusiChartHolder, "send", "Belum ada distribusi",
                    "Catat penyaluran zakat pada menu Distribusi.");
            return;
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > 0) {
                dataset.addValue(entry.getValue(), "Transaksi", entry.getKey());
            }
        }

        JFreeChart chart = ChartFactory.createBarChart(null, null, null, dataset,
                PlotOrientation.HORIZONTAL, false, false, false);
        chart.setBackgroundPaint(Theme.CARD);
        chart.setBorderVisible(false);
        chart.setPadding(new RectangleInsets(0, 2, 0, 2));

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Theme.CARD);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(Theme.BORDER);
        plot.setDomainGridlinesVisible(false);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setSeriesPaint(0, Theme.EMERALD);
        renderer.setMaximumBarWidth(0.09);
        renderer.setDrawBarOutline(false);

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelFont(Theme.font(Font.PLAIN, 10.5f));
        domainAxis.setTickLabelPaint(Theme.TEXT_SECONDARY);
        domainAxis.setAxisLinePaint(Theme.BORDER);
        domainAxis.setTickMarksVisible(false);

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        rangeAxis.setTickLabelFont(Theme.font(Font.PLAIN, 10f));
        rangeAxis.setTickLabelPaint(Theme.TEXT_MUTED);
        rangeAxis.setAxisLinePaint(Theme.BORDER);
        rangeAxis.setTickMarksVisible(false);

        replaceChart(distribusiChartHolder, chart);
    }

    private void replaceChart(JPanel holder, JFreeChart chart) {
        ChartPanel panel = new ChartPanel(chart);
        panel.setOpaque(false);
        panel.setBackground(Theme.CARD);
        panel.setMouseZoomable(false);
        panel.setDomainZoomable(false);
        panel.setRangeZoomable(false);
        panel.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        panel.setPreferredSize(new Dimension(320, 230));

        holder.removeAll();
        holder.add(panel, BorderLayout.CENTER);
        holder.revalidate();
        holder.repaint();
    }

    private void showChartPlaceholder(JPanel holder, String icon, String title, String message) {
        holder.removeAll();
        holder.add(Components.emptyState(icon, title, message), BorderLayout.CENTER);
        holder.revalidate();
        holder.repaint();
    }

    private void updateRecent(List<Pembayaran> pembayaran) {
        List<Pembayaran> sorted = new ArrayList<>(pembayaran);
        sorted.sort(Comparator.comparing(Pembayaran::getTanggal,
                        Comparator.nullsLast(Comparator.<java.sql.Date>naturalOrder()))
                .reversed());

        recentModel.setRowCount(0);
        int limit = Math.min(6, sorted.size());
        for (int i = 0; i < limit; i++) {
            Pembayaran p = sorted.get(i);
            recentModel.addRow(new Object[]{
                    p.getTanggal() == null ? "" : p.getTanggal().toString(),
                    UIUtils.text(p.getNoRumah()),
                    UIUtils.text(p.getNamaKepalaKeluarga()),
                    UIUtils.text(p.getMetode()),
                    UIUtils.formatKg(p.getJumlahBeras()) + " kg",
                    UIUtils.formatRupiah(p.getJumlahUang()),
                    p.getStatus()
            });
        }
        recentCard.setEmpty(sorted.isEmpty());
    }
}
