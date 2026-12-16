package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.dao.DistribusiDAO;
import com.amilzakat.zakatfitrah.dao.PembayaranDAO;
import com.amilzakat.zakatfitrah.dao.PeriodeDAO;
import com.amilzakat.zakatfitrah.dao.WargaDAO;
import com.amilzakat.zakatfitrah.model.Distribusi;
import com.amilzakat.zakatfitrah.model.KategoriMustahik;
import com.amilzakat.zakatfitrah.model.Pembayaran;
import com.amilzakat.zakatfitrah.model.Periode;
import com.amilzakat.zakatfitrah.model.StatusPembayaran;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Panel Dashboard — tampil pertama kali saat aplikasi dibuka.
 * Menampilkan ringkasan periode aktif dalam bentuk kartu statistik dan grafik:
 *   - Status pembayaran (donat), status per blok (batang bertumpuk)
 *   - Tren pembayaran per tanggal (garis)
 *   - Beras & uang: terkumpul vs tersalur vs sisa (batang)
 *   - Penyaluran per kategori mustahik (donat)
 */
public class DashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private final PeriodeDAO periodeDAO     = new PeriodeDAO();
    private final WargaDAO wargaDAO         = new WargaDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();
    private final DistribusiDAO distribusiDAO = new DistribusiDAO();

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(MainFrame.CONTENT_BG);
        setBorder(new EmptyBorder(22, 28, 22, 28));

        JLabel lblJudul = new JLabel("Dashboard");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJudul.setBorder(new EmptyBorder(0, 0, 16, 0));
        add(lblJudul, BorderLayout.NORTH);

        try {
            Periode aktif = periodeDAO.cariAktif();
            int totalWarga = wargaDAO.semua().size();
            if (aktif == null) {
                add(pesan("Belum ada periode aktif",
                        "Buka menu Periode Zakat lalu jadikan salah satu periode sebagai Aktif agar statistik dan grafik muncul.",
                        totalWarga), BorderLayout.CENTER);
            } else {
                add(isiDashboard(aktif, totalWarga), BorderLayout.CENTER);
            }
        } catch (SQLException e) {
            add(pesan("Gagal memuat data dari database",
                    "Pastikan aplikasi tidak terbuka di jendela lain. Jika memakai MySQL, pastikan server menyala dan pengaturan DB_* benar.\n"
                            + "Detail: " + e.getMessage(), -1), BorderLayout.CENTER);
        }
    }

    private JPanel isiDashboard(Periode aktif, int totalWarga) throws SQLException {
        List<Pembayaran> data = pembayaranDAO.monitoring(aktif.getIdPeriode(), "");
        List<Distribusi> dist = distribusiDAO.semuaByPeriode(aktif.getIdPeriode());

        int lunas = 0, belumLunas = 0, belumBayar = 0, jiwaTerbayar = 0;
        BigDecimal beras = BigDecimal.ZERO, uang = BigDecimal.ZERO;
        Map<String, int[]> perBlok = new TreeMap<>();          // [lunas, belumLunas, belumBayar]
        Map<String, Integer> perTanggal = new TreeMap<>();
        for (Pembayaran p : data) {
            String blok = p.getBlok() == null || p.getBlok().isBlank() ? "-" : p.getBlok();
            int[] b = perBlok.computeIfAbsent(blok, k -> new int[3]);
            switch (p.getStatus()) {
                case LUNAS -> { lunas++; b[0]++; }
                case BELUM_LUNAS -> { belumLunas++; b[1]++; }
                default -> { belumBayar++; b[2]++; }
            }
            if (p.getStatus() != StatusPembayaran.BELUM_BAYAR) {
                jiwaTerbayar += p.getJumlahJiwa();
                if (p.getJumlahBeras() != null) beras = beras.add(p.getJumlahBeras());
                if (p.getJumlahUang() != null) uang = uang.add(p.getJumlahUang());
                if (p.getTanggal() != null) perTanggal.merge(p.getTanggal().toString(), 1, Integer::sum);
            }
        }

        BigDecimal berasSalur = BigDecimal.ZERO, uangSalur = BigDecimal.ZERO;
        Map<KategoriMustahik, Integer> perKategori = new LinkedHashMap<>();
        for (KategoriMustahik k : KategoriMustahik.values()) perKategori.put(k, 0);
        for (Distribusi d : dist) {
            if (d.getJumlahBeras() != null) berasSalur = berasSalur.add(d.getJumlahBeras());
            if (d.getJumlahUang() != null) uangSalur = uangSalur.add(d.getJumlahUang());
            if (d.getKategoriMustahik() != null) perKategori.merge(d.getKategoriMustahik(), 1, Integer::sum);
        }

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        // ---- Kartu ringkasan ----
        JPanel cards = new JPanel(new GridLayout(2, 4, 14, 14));
        cards.setOpaque(false);
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        cards.add(kartu("Periode Aktif", String.valueOf(aktif.getTahun()), new Color(0x2980B9), "📅"));
        cards.add(kartu("Total Warga", String.valueOf(totalWarga), new Color(0x2980B9), "👥"));
        cards.add(kartu("Sudah Lunas", lunas + " warga", new Color(0x27AE60), "✅"));
        cards.add(kartu("Belum Lunas", belumLunas + " warga", new Color(0xE67E22), "⏳"));
        cards.add(kartu("Belum Bayar", belumBayar + " warga", new Color(0xE74C3C), "❌"));
        cards.add(kartu("Beras Terkumpul", angkaBeras(beras) + " kg", new Color(0x8E44AD), "🌾"));
        cards.add(kartu("Uang Terkumpul", "Rp " + String.format("%,.0f", uang), new Color(0x16A085), "💰"));
        cards.add(kartu("Telah Disalurkan", angkaBeras(berasSalur) + " kg · Rp " + String.format("%,.0f", uangSalur),
                new Color(0x7F8C8D), "📦"));
        isi.add(cards);
        isi.add(Box.createVerticalStrut(18));

        // ---- Grafik ----
        Grafik.Donat status = new Grafik.Donat("Status Pembayaran", "Jumlah keluarga periode " + aktif.getTahun(),
                "keluarga", "keluarga")
                .tambah("Lunas", lunas, Grafik.HIJAU)
                .tambah("Belum Lunas", belumLunas, Grafik.ORANYE)
                .tambah("Belum Bayar", belumBayar, Grafik.MERAH);

        List<String> blokNama = new java.util.ArrayList<>(perBlok.keySet());
        double[] bl = new double[blokNama.size()], bb = new double[blokNama.size()], bn = new double[blokNama.size()];
        for (int i = 0; i < blokNama.size(); i++) {
            int[] v = perBlok.get(blokNama.get(i));
            bl[i] = v[0]; bb[i] = v[1]; bn[i] = v[2];
            blokNama.set(i, "Blok " + blokNama.get(i));
        }
        Grafik.Batang blok = new Grafik.Batang("Status per Blok", "Jumlah keluarga di tiap blok", true, v -> String.format("%.0f", v))
                .kategori(blokNama)
                .seri("Lunas", Grafik.HIJAU, bl).seri("Belum Lunas", Grafik.ORANYE, bb).seri("Belum Bayar", Grafik.MERAH, bn);

        Grafik.Garis tren = new Grafik.Garis("Tren Pembayaran", "Jumlah keluarga per tanggal pembayaran (terakhir)",
                Grafik.TOSCA, "keluarga");
        for (Map.Entry<String, Integer> e : perTanggal.entrySet()) tren.tambah(pendekTanggal(e.getKey()), e.getValue());

        Grafik.Donat kategori = new Grafik.Donat("Penyaluran per Kategori", "Jumlah penyaluran ke tiap golongan mustahik",
                "penyaluran", "kali");
        Color[] warnaKat = {Grafik.MERAH, Grafik.ORANYE, Grafik.EMAS, Grafik.BIRU, Grafik.UNGU, Grafik.TOSCA, Grafik.HIJAU, Grafik.ABU};
        int ki = 0;
        for (Map.Entry<KategoriMustahik, Integer> e : perKategori.entrySet()) kategori.tambah(e.getKey().getLabel(), e.getValue(), warnaKat[ki++]);

        double b1 = beras.doubleValue(), b2 = berasSalur.doubleValue();
        Grafik.Batang berasChart = new Grafik.Batang("Beras (kg)", "Terkumpul, tersalur, dan sisa", false, Grafik::angka)
                .kategori("Beras")
                .seri("Terkumpul", Grafik.UNGU, b1).seri("Tersalur", Grafik.ABU, b2).seri("Sisa", Grafik.HIJAU, Math.max(0, b1 - b2));
        double u1 = uang.doubleValue(), u2 = uangSalur.doubleValue();
        Grafik.Batang uangChart = new Grafik.Batang("Uang (Rp)", "Terkumpul, tersalur, dan sisa", false, Grafik::rupiahRingkas)
                .kategori("Uang")
                .seri("Terkumpul", Grafik.TOSCA, u1).seri("Tersalur", Grafik.ABU, u2).seri("Sisa", Grafik.HIJAU, Math.max(0, u1 - u2));

        JPanel grid = new JPanel(new GridLayout(0, 2, 14, 14));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.add(status); grid.add(blok);
        grid.add(tren);   grid.add(kategori);
        grid.add(berasChart); grid.add(uangChart);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 3 * 304));
        isi.add(grid);

        JLabel ket = new JLabel(String.format("Jiwa terbayar: %d  ·  Arahkan kursor ke grafik untuk melihat detail", jiwaTerbayar));
        ket.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        ket.setForeground(new Color(0x7A8B83));
        ket.setBorder(new EmptyBorder(10, 4, 0, 0));
        ket.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(ket);
        return isi;
    }

    private static String angkaBeras(BigDecimal b) {
        return b.stripTrailingZeros().toPlainString();
    }

    private static String pendekTanggal(String iso) {   // 2026-03-21 -> 21/03
        String[] p = iso.split("-");
        return p.length == 3 ? p[2] + "/" + p[1] : iso;
    }

    /** Kartu pesan (periode belum aktif / gagal memuat database). */
    private JPanel pesan(String judul, String isi, int totalWarga) {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel a = new JLabel("⚠️  " + judul);
        a.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        a.setForeground(new Color(0xC0392B));
        box.add(a);
        box.add(Box.createVerticalStrut(8));
        for (String baris : isi.split("\n")) {
            JLabel l = new JLabel("<html><body style='width:560px'>" + baris.replace("<", "&lt;") + "</body></html>");
            l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            box.add(l);
            box.add(Box.createVerticalStrut(4));
        }
        if (totalWarga >= 0) {
            box.add(Box.createVerticalStrut(10));
            JLabel w = new JLabel("Total warga terdaftar: " + totalWarga);
            w.setFont(new Font("Segoe UI", Font.BOLD, 13));
            box.add(w);
        }
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(box, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel kartu(String judul, String nilai, Color warna, String ikon) {
        float[][] h = new float[1][];
        JPanel kartu = new JPanel(new BorderLayout(0, 8)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.halus(g);
                int w = getWidth(), t = getHeight() - 6, y = Math.round(5 * (1 - h[0][0]));
                g2.setColor(new Color(11, 79, 58, 25));
                g2.fillRoundRect(3, 8, w - 6, t - 2, 22, 22);
                g2.setPaint(new GradientPaint(0, 0, Color.WHITE, w, t, Tema.campur(Color.WHITE, warna, .10f + .12f * h[0][0])));
                g2.fillRoundRect(0, y, w - 1, t, 22, 22);
                g2.setColor(warna);
                g2.fillRoundRect(20, y + t - 7, 36 + Math.round((w - 76) * h[0][0]), 4, 4, 4);
                g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 45));
                Tema.bintang(g2, w - 34, y + 34, 13 + Math.round(4 * h[0][0]));
                g2.dispose();
            }
        };
        h[0] = Tema.hover(kartu);
        kartu.setOpaque(false);
        kartu.setBorder(new EmptyBorder(16, 20, 22, 20));

        JLabel lblIkon = new JLabel(ikon + "  " + judul);
        lblIkon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        lblIkon.setForeground(new Color(0x4F, 0x66, 0x5C));

        JLabel lblNilai = new JLabel(nilai);
        lblNilai.setFont(new Font("Segoe UI", Font.BOLD, nilai.length() > 14 ? 17 : nilai.length() > 10 ? 21 : 26));
        lblNilai.setForeground(warna.darker());

        // Angka jumlah warga dihitung naik; teks akhirnya sama persis dengan nilai asli.
        if (nilai.matches("\\d{1,6} warga") || (judul.equals("Total Warga") && nilai.matches("\\d{1,6}"))) {
            int target = Integer.parseInt(nilai.split(" ")[0]);
            String akhiran = nilai.endsWith(" warga") ? " warga" : "";
            int[] n = {0};
            javax.swing.Timer t = new javax.swing.Timer(30, null);
            t.addActionListener(e -> {
                n[0]++;
                lblNilai.setText(target * n[0] / 20 + akhiran);
                if (n[0] == 20) t.stop();
            });
            lblNilai.setText("0" + akhiran);
            t.start();
        }

        kartu.add(lblIkon, BorderLayout.NORTH);
        kartu.add(lblNilai, BorderLayout.CENTER);
        return kartu;
    }
}
