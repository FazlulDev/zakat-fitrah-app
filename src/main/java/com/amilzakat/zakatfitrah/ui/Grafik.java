package com.amilzakat.zakatfitrah.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;

/**
 * Komponen grafik ringan (tanpa library tambahan) untuk Dashboard:
 *   - Donat   : proporsi (mis. status pembayaran)
 *   - Batang  : batang berkelompok / bertumpuk per kategori
 *   - Garis   : tren per waktu
 * Semua berupa kartu putih bersudut bulat dengan judul, animasi tumbuh, dan tooltip saat kursor di atas data.
 */
final class Grafik {

    private Grafik() { }

    static final Color HIJAU = new Color(0x27AE60), ORANYE = new Color(0xE67E22), MERAH = new Color(0xE74C3C),
            BIRU = new Color(0x2980B9), UNGU = new Color(0x8E44AD), TOSCA = new Color(0x16A085),
            ABU = new Color(0x95A5A6), EMAS = new Color(0xE7B94C);
    private static final Color TEKS = new Color(0x2D3B35), TEKS_REDUP = new Color(0x7A8B83), GARIS = new Color(0xE3EDE8);

    static String ribuan(double v) { return String.format("%,.0f", v); }
    /** 3.500.000 -> "Rp 3,5 jt"; di bawah 1 juta ditulis penuh. */
    static String rupiahRingkas(double v) {
        if (v >= 1_000_000) {
            double jt = v / 1_000_000;
            return "Rp " + (jt == Math.rint(jt) ? String.format("%.0f", jt) : String.format("%.1f", jt)) + " jt";
        }
        return "Rp " + ribuan(v);
    }
    static String angka(double v) { return v == Math.rint(v) ? String.format("%,.0f", v) : String.format("%,.1f", v); }

    // =====================================================================
    // Dasar: kartu + animasi + tooltip
    // =====================================================================
    abstract static class Kartu extends JPanel {
        private final String judul, subjudul;
        protected float p = 0f;                      // progres animasi 0..1
        protected final List<Object[]> zona = new ArrayList<>(); // {Shape, String tooltip}

        Kartu(String judul, String subjudul) {
            this.judul = judul;
            this.subjudul = subjudul;
            setOpaque(false);
            setPreferredSize(new Dimension(420, 290));
            setToolTipText("");
            Timer t = new Timer(16, null);
            t.addActionListener(e -> {
                p = Math.min(1f, p + 0.06f);
                repaint();
                if (p >= 1f) t.stop();
            });
            addHierarchyListener(e -> { if (isShowing() && p == 0f && !t.isRunning()) t.start(); });
            addMouseMotionListener(new MouseAdapter() {
                @Override public void mouseMoved(MouseEvent e) { setCursor(Cursor.getPredefinedCursor(
                        tooltipDi(e.getPoint()) != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR)); }
            });
        }

        private String tooltipDi(Point pt) {
            for (int i = zona.size() - 1; i >= 0; i--) {
                if (((Shape) zona.get(i)[0]).contains(pt)) return (String) zona.get(i)[1];
            }
            return null;
        }

        @Override public String getToolTipText(MouseEvent e) { return tooltipDi(e.getPoint()); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(11, 79, 58, 22));
            g2.fillRoundRect(3, 6, w - 6, h - 8, 22, 22);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, w - 1, h - 6, 22, 22);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.setColor(TEKS);
            g2.drawString(judul, 20, 28);
            if (subjudul != null) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.setColor(TEKS_REDUP);
                g2.drawString(subjudul, 20, 45);
            }
            zona.clear();
            Rectangle area = new Rectangle(20, 58, w - 40, h - 58 - 20);
            gambar(g2, area, ease(p));
            g2.dispose();
        }

        protected abstract void gambar(Graphics2D g, Rectangle area, float t);

        static float ease(float x) { return 1 - (1 - x) * (1 - x) * (1 - x); }

        protected void kosong(Graphics2D g, Rectangle a, String pesan) {
            g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g.setColor(TEKS_REDUP);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(pesan, a.x + (a.width - fm.stringWidth(pesan)) / 2, a.y + a.height / 2);
        }
    }

    // =====================================================================
    // Donat
    // =====================================================================
    static final class Donat extends Kartu {
        private final List<String> label = new ArrayList<>();
        private final List<Double> nilai = new ArrayList<>();
        private final List<Color> warna = new ArrayList<>();
        private final String satuan;
        private final String teksTengah;

        Donat(String judul, String subjudul, String teksTengah, String satuan) {
            super(judul, subjudul);
            this.teksTengah = teksTengah;
            this.satuan = satuan;
        }

        Donat tambah(String l, double v, Color c) { label.add(l); nilai.add(v); warna.add(c); return this; }

        @Override protected void gambar(Graphics2D g, Rectangle a, float t) {
            double total = nilai.stream().mapToDouble(Double::doubleValue).sum();
            if (total <= 0) { kosong(g, a, "Belum ada data"); return; }

            int d = Math.min(a.height, a.width / 2 + 20);
            int cx = a.x + 8, cy = a.y + (a.height - d) / 2;
            float tebal = d * 0.22f;
            double mulai = 90;
            for (int i = 0; i < nilai.size(); i++) {
                double sapuan = -360.0 * nilai.get(i) / total * t;
                if (nilai.get(i) <= 0) continue;
                g.setColor(warna.get(i));
                g.setStroke(new BasicStroke(tebal, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
                double jarak = tebal / 2;
                Arc2D arc = new Arc2D.Double(cx + jarak, cy + jarak, d - tebal, d - tebal, mulai, sapuan, Arc2D.OPEN);
                g.draw(arc);
                // zona tooltip: sektor penuh (bukan hanya garis)
                Arc2D pie = new Arc2D.Double(cx, cy, d, d, mulai, -360.0 * nilai.get(i) / total, Arc2D.PIE);
                Shape lubang = new Ellipse2D.Double(cx + tebal, cy + tebal, d - 2 * tebal, d - 2 * tebal);
                java.awt.geom.Area ar = new java.awt.geom.Area(pie);
                ar.subtract(new java.awt.geom.Area(lubang));
                zona.add(new Object[]{ar, label.get(i) + ": " + angka(nilai.get(i)) + " " + satuan
                        + String.format(" (%.0f%%)", nilai.get(i) * 100 / total)});
                mulai += sapuan;
            }
            g.setStroke(new BasicStroke(1f));
            // teks tengah
            g.setColor(TEKS);
            g.setFont(new Font("Segoe UI", Font.BOLD, 24));
            String big = angka(total * t);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(big, cx + (d - fm.stringWidth(big)) / 2, cy + d / 2 + 4);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g.setColor(TEKS_REDUP);
            fm = g.getFontMetrics();
            g.drawString(teksTengah, cx + (d - fm.stringWidth(teksTengah)) / 2, cy + d / 2 + 22);

            // legenda
            int lx = cx + d + 26, ly = a.y + Math.max(10, (a.height - nilai.size() * 30) / 2);
            for (int i = 0; i < nilai.size(); i++) {
                g.setColor(warna.get(i));
                g.fill(new RoundRectangle2D.Double(lx, ly + i * 30, 12, 12, 4, 4));
                g.setColor(TEKS);
                g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g.drawString(label.get(i), lx + 20, ly + i * 30 + 11);
                g.setColor(TEKS_REDUP);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g.drawString(angka(nilai.get(i)) + " " + satuan + String.format("  ·  %.0f%%", nilai.get(i) * 100 / total),
                        lx + 20, ly + i * 30 + 25);
            }
        }
    }

    // =====================================================================
    // Batang (berkelompok / bertumpuk)
    // =====================================================================
    static final class Batang extends Kartu {
        private final List<String> kategori = new ArrayList<>();
        private final List<String> namaSeri = new ArrayList<>();
        private final List<Color> warnaSeri = new ArrayList<>();
        private final List<double[]> nilaiSeri = new ArrayList<>();
        private final boolean bertumpuk;
        private final DoubleFunction<String> format;

        Batang(String judul, String subjudul, boolean bertumpuk, DoubleFunction<String> format) {
            super(judul, subjudul);
            this.bertumpuk = bertumpuk;
            this.format = format;
        }

        Batang kategori(String... k) { for (String s : k) kategori.add(s); return this; }
        Batang kategori(List<String> k) { kategori.addAll(k); return this; }
        Batang seri(String nama, Color c, double... v) { namaSeri.add(nama); warnaSeri.add(c); nilaiSeri.add(v); return this; }

        private static double bulatkanAtas(double max) {
            if (max <= 0) return 1;
            double pangkat = Math.pow(10, Math.floor(Math.log10(max)));
            double f = max / pangkat;
            double n = f <= 1 ? 1 : f <= 2 ? 2 : f <= 5 ? 5 : 10;
            return n * pangkat;
        }

        @Override protected void gambar(Graphics2D g, Rectangle a, float t) {
            if (kategori.isEmpty() || nilaiSeri.isEmpty()) { kosong(g, a, "Belum ada data"); return; }
            double max = 0;
            for (int k = 0; k < kategori.size(); k++) {
                double jum = 0;
                for (double[] s : nilaiSeri) {
                    if (bertumpuk) jum += s[k]; else max = Math.max(max, s[k]);
                }
                if (bertumpuk) max = Math.max(max, jum);
            }
            if (max <= 0) { kosong(g, a, "Belum ada data"); return; }
            double puncak = bulatkanAtas(max);

            // legenda (atas)
            int lx = a.x;
            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            FontMetrics fm = g.getFontMetrics();
            for (int i = 0; i < namaSeri.size(); i++) {
                g.setColor(warnaSeri.get(i));
                g.fill(new RoundRectangle2D.Double(lx, a.y + 1, 10, 10, 3, 3));
                g.setColor(TEKS_REDUP);
                g.drawString(namaSeri.get(i), lx + 15, a.y + 10);
                lx += 15 + fm.stringWidth(namaSeri.get(i)) + 18;
            }

            int labelKiri = fm.stringWidth(format.apply(puncak)) + 10;
            int x0 = a.x + labelKiri, x1 = a.x + a.width;
            int yAtas = a.y + 22, yBawah = a.y + a.height - 22;
            for (int i = 0; i <= 4; i++) {
                int y = yBawah - (yBawah - yAtas) * i / 4;
                g.setColor(GARIS);
                g.drawLine(x0, y, x1, y);
                g.setColor(TEKS_REDUP);
                String s = format.apply(puncak * i / 4);
                g.drawString(s, x0 - 6 - fm.stringWidth(s), y + 4);
            }

            int n = kategori.size();
            double lebarGrup = (double) (x1 - x0) / n;
            double lebarBatang = bertumpuk ? Math.min(46, lebarGrup * 0.55)
                    : Math.min(30, lebarGrup * 0.7 / nilaiSeri.size());
            for (int k = 0; k < n; k++) {
                double gx = x0 + lebarGrup * k;
                double awal = gx + (lebarGrup - (bertumpuk ? lebarBatang : lebarBatang * nilaiSeri.size())) / 2;
                double alas = yBawah;
                for (int s = 0; s < nilaiSeri.size(); s++) {
                    double v = nilaiSeri.get(s)[k];
                    double tinggi = (yBawah - yAtas) * v / puncak * t;
                    double bx = bertumpuk ? awal : awal + s * lebarBatang;
                    double by = bertumpuk ? alas - tinggi : yBawah - tinggi;
                    if (v > 0) {
                        g.setColor(warnaSeri.get(s));
                        Shape batang = new RoundRectangle2D.Double(bx + 1, by, lebarBatang - 2, Math.max(tinggi, 1), 6, 6);
                        g.fill(batang);
                        zona.add(new Object[]{new Rectangle2D(bx, by, lebarBatang, tinggi),
                                kategori.get(k) + " · " + namaSeri.get(s) + ": " + format.apply(v)});
                        if (!bertumpuk && tinggi > 0 && t >= 1f) {
                            g.setColor(TEKS);
                            g.setFont(new Font("Segoe UI", Font.BOLD, 10));
                            String vs = format.apply(v);
                            int sw = g.getFontMetrics().stringWidth(vs);
                            if (sw <= lebarBatang + 14)
                                g.drawString(vs, (int) (bx + (lebarBatang - sw) / 2), (int) by - 4);
                            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                        }
                    }
                    if (bertumpuk) alas -= tinggi;
                }
                g.setColor(TEKS);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                String kt = kategori.get(k);
                while (kt.length() > 3 && g.getFontMetrics().stringWidth(kt) > lebarGrup - 4) kt = kt.substring(0, kt.length() - 2) + "…";
                g.drawString(kt, (int) (gx + (lebarGrup - g.getFontMetrics().stringWidth(kt)) / 2), yBawah + 16);
            }
        }
    }

    /** Rectangle2D.Double tanpa import tambahan di kode pemanggil. */
    private static final class Rectangle2D extends java.awt.geom.Rectangle2D.Double {
        Rectangle2D(double x, double y, double w, double h) { super(x, y, Math.max(w, 1), Math.max(h, 1)); }
    }

    // =====================================================================
    // Garis (tren)
    // =====================================================================
    static final class Garis extends Kartu {
        private final List<String> titik = new ArrayList<>();
        private final List<Double> nilai = new ArrayList<>();
        private final Color warna;
        private final String satuan;

        Garis(String judul, String subjudul, Color warna, String satuan) {
            super(judul, subjudul);
            this.warna = warna;
            this.satuan = satuan;
        }

        Garis tambah(String label, double v) { titik.add(label); nilai.add(v); return this; }

        @Override protected void gambar(Graphics2D g, Rectangle a, float t) {
            if (titik.isEmpty()) { kosong(g, a, "Belum ada pembayaran tercatat"); return; }
            double max = nilai.stream().mapToDouble(Double::doubleValue).max().orElse(1);
            double puncak = Batang.bulatkanAtas(max);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            FontMetrics fm = g.getFontMetrics();
            int x0 = a.x + fm.stringWidth(angka(puncak)) + 10, x1 = a.x + a.width - 8;
            int yAtas = a.y + 8, yBawah = a.y + a.height - 22;
            for (int i = 0; i <= 4; i++) {
                int y = yBawah - (yBawah - yAtas) * i / 4;
                g.setColor(GARIS);
                g.drawLine(x0, y, x1, y);
                g.setColor(TEKS_REDUP);
                String s = angka(puncak * i / 4);
                g.drawString(s, x0 - 6 - fm.stringWidth(s), y + 4);
            }
            int n = titik.size();
            double[] px = new double[n], py = new double[n];
            for (int i = 0; i < n; i++) {
                px[i] = n == 1 ? (x0 + x1) / 2.0 : x0 + 14 + (x1 - x0 - 28.0) * i / (n - 1);
                py[i] = yBawah - (yBawah - yAtas) * nilai.get(i) / puncak * t;
            }
            Path2D garis = new Path2D.Double();
            Path2D area = new Path2D.Double();
            area.moveTo(px[0], yBawah);
            for (int i = 0; i < n; i++) {
                if (i == 0) garis.moveTo(px[i], py[i]); else garis.lineTo(px[i], py[i]);
                area.lineTo(px[i], py[i]);
            }
            area.lineTo(px[n - 1], yBawah);
            area.closePath();
            g.setPaint(new GradientPaint(0, yAtas, new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 70),
                    0, yBawah, new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 0)));
            g.fill(area);
            g.setColor(warna);
            g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(garis);
            g.setStroke(new BasicStroke(1f));

            int langkah = Math.max(1, (int) Math.ceil(n / 7.0));
            for (int i = 0; i < n; i++) {
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(px[i] - 5, py[i] - 5, 10, 10));
                g.setColor(warna);
                g.setStroke(new BasicStroke(2f));
                g.draw(new Ellipse2D.Double(px[i] - 5, py[i] - 5, 10, 10));
                g.setStroke(new BasicStroke(1f));
                zona.add(new Object[]{new Ellipse2D.Double(px[i] - 12, py[i] - 12, 24, 24),
                        titik.get(i) + ": " + angka(nilai.get(i)) + " " + satuan});
                if (i % langkah == 0 || i == n - 1) {
                    g.setColor(TEKS_REDUP);
                    g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                    String lb = titik.get(i);
                    g.drawString(lb, (int) (px[i] - g.getFontMetrics().stringWidth(lb) / 2.0), yBawah + 16);
                }
            }
        }
    }
}
