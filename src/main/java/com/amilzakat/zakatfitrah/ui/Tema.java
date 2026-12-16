package com.amilzakat.zakatfitrah.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/** Lapisan tampilan saja: tidak menyentuh data, listener aksi, maupun alur aplikasi. */
final class Tema {
    static final Color ZAMRUD = new Color(0x0B4F3A), DAUN = new Color(0x16855B),
            EMAS = new Color(0xE7B94C), LATAR = new Color(0xEFF6F2), GARIS = new Color(0xCBDDD4);
    static String menuAktif = "dashboard";

    static Color campur(Color a, Color b, float t) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    static Graphics2D halus(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    /** Bintang delapan sudut (dua persegi bertumpuk). */
    static void bintang(Graphics2D g, int x, int y, int r) {
        Graphics2D s = (Graphics2D) g.create();
        s.translate(x, y);
        for (int i = 0; i < 2; i++) {
            s.drawRect(-r, -r, r * 2, r * 2);
            s.rotate(Math.PI / 4);
        }
        s.dispose();
    }

    static JPanel latar(LayoutManager lm, Color a, Color b, boolean tegak) {
        return new JPanel(lm) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = halus(g);
                int w = getWidth(), h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, a, tegak ? 0 : w, tegak ? h : 0, b));
                g2.fillRect(0, 0, w, h);
                g2.setColor(new Color(255, 255, 255, 22));
                if (tegak) for (int x = 20; x < w; x += 56) bintang(g2, x, h - 30, 18);
                else for (int i = 0; i < 6; i++) bintang(g2, w / 2 - 120 + i * 64, h / 2, 22);
                if (!tegak) { g2.setColor(EMAS); g2.fillRect(0, h - 3, w, 3); }
                g2.dispose();
            }
        };
    }

    /** Menganimasikan nilai 0..1 saat kursor masuk/keluar. */
    static float[] hover(JComponent c) {
        float[] v = {0};
        boolean[] di = {false};
        javax.swing.Timer t = new javax.swing.Timer(15, null);
        t.addActionListener(e -> {
            v[0] = Math.max(0, Math.min(1, v[0] + (di[0] ? .12f : -.12f)));
            c.repaint();
            if (v[0] == (di[0] ? 1 : 0)) t.stop();
        });
        c.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { di[0] = true; t.start(); }
            public void mouseExited(MouseEvent e) { di[0] = false; t.start(); }
        });
        return v;
    }

    static class Tombol extends BasicButtonUI {
        private float[] h;

        public void installUI(JComponent c) {
            super.installUI(c);
            AbstractButton b = (AbstractButton) c;
            b.setOpaque(false);
            b.setRolloverEnabled(true);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            if (b.getClientProperty("menu") == null) b.setBorder(new EmptyBorder(8, 16, 8, 16));
            h = hover(c);
        }

        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            Graphics2D g2 = halus(g);
            int w = c.getWidth(), t = c.getHeight();
            Object menu = c.getClientProperty("menu");
            if (menu != null) {
                boolean aktif = menu.equals(menuAktif);
                int a = aktif ? 50 : (int) (28 * h[0]);
                g2.setColor(new Color(255, 255, 255, a));
                g2.fillRoundRect(8, 3, w - 16, t - 6, 16, 16);
                if (aktif) { g2.setColor(EMAS); g2.fillRoundRect(8, 10, 5, t - 20, 5, 5); }
                g2.translate(Math.round(5 * h[0]), 0);
            } else {
                Color dasar = c.getBackground();
                // Tombol tanpa warna khusus diberi hijau muda yang lembut.
                if (dasar instanceof javax.swing.plaf.UIResource) dasar = new Color(0xDCEDE4);
                if (!b.isEnabled()) dasar = new Color(0xD5DAD8);
                if (b.getModel().isPressed()) dasar = dasar.darker();
                g2.setColor(campur(dasar, Color.WHITE, .18f * h[0]));
                int turun = b.getModel().isPressed() ? 1 : 0;
                g2.fillRoundRect(0, turun, w, t - 2, 14, 14);
                if (b.isFocusOwner()) { g2.setColor(EMAS); g2.drawRoundRect(1, 1, w - 3, t - 4, 12, 12); }
            }
            super.paint(g2, c);
            g2.dispose();
        }
    }

    static class Gulir extends BasicScrollBarUI {
        protected void configureScrollBarColors() { thumbColor = new Color(0x9CC3B0); trackColor = LATAR; }
        protected JButton createDecreaseButton(int o) { return nol(); }
        protected JButton createIncreaseButton(int o) { return nol(); }
        private JButton nol() { JButton b = new JButton(); b.setPreferredSize(new Dimension()); return b; }
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = halus(g);
            g2.setColor(isThumbRollover() ? DAUN : thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    static class Bingkai extends AbstractBorder {
        public Insets getBorderInsets(Component c) { return new Insets(6, 10, 6, 10); }
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = halus(g);
            boolean f = c.isFocusOwner();
            g2.setColor(f ? DAUN : GARIS);
            g2.setStroke(new BasicStroke(f ? 2f : 1f));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 10, 10);
            g2.dispose();
        }
    }

    private static TableCellRenderer bungkus(TableCellRenderer asli, int[] sorot) {
        return (t, v, sel, foc, r, k) -> {
            if (asli instanceof DefaultTableCellRenderer d) { d.setBackground(null); d.setForeground(null); }
            Component c = asli.getTableCellRendererComponent(t, v, sel, false, r, k);
            // Warna status dari panel dipertahankan; hanya sel putih yang diberi belang/sorot.
            if (!sel && (c.getBackground().equals(t.getBackground()) || c.getBackground().equals(Color.WHITE))) {
                c.setBackground(r == sorot[0] ? new Color(0xFFF1CC) : r % 2 == 0 ? Color.WHITE : new Color(0xF4F9F6));
            }
            return c;
        };
    }

    private static void tabel(JTable t) {
        t.setRowHeight(Math.max(t.getRowHeight(), 34));
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(0xE3EDE8));
        t.setSelectionBackground(DAUN);
        t.setSelectionForeground(Color.WHITE);
        int[] sorot = {-1};
        t.setDefaultRenderer(Object.class, bungkus(t.getDefaultRenderer(Object.class), sorot));
        for (int i = 0; i < t.getColumnCount(); i++) {
            TableColumn k = t.getColumnModel().getColumn(i);
            if (k.getCellRenderer() != null) k.setCellRenderer(bungkus(k.getCellRenderer(), sorot));
        }
        MouseAdapter m = new MouseAdapter() {
            public void mouseMoved(MouseEvent e) { sorot[0] = t.rowAtPoint(e.getPoint()); t.repaint(); }
            public void mouseExited(MouseEvent e) { sorot[0] = -1; t.repaint(); }
        };
        t.addMouseListener(m);
        t.addMouseMotionListener(m);
        JTableHeader kepala = t.getTableHeader();
        if (kepala == null) return;
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setBackground(ZAMRUD);
        r.setForeground(Color.WHITE);
        r.setFont(new Font("Segoe UI", Font.BOLD, 12));
        r.setBorder(new EmptyBorder(9, 8, 9, 8));
        kepala.setDefaultRenderer(r);
    }

    /** Menelusuri komponen dan mempercantiknya. Aman dipanggil berulang. */
    static void hias(Component c) {
        if (c instanceof JComponent j) {
            if (j.getClientProperty("dihias") != null) return;
            if (j.getClass() == JButton.class) {
                JButton b = (JButton) j;
                if (!(b.getParent() instanceof JScrollBar || b.getParent() instanceof JComboBox)) b.setUI(new Tombol());
            } else if (j instanceof JTextField f && !(f.getParent() instanceof JComboBox)
                    && !(f.getParent() instanceof JSpinner.DefaultEditor)) {
                f.setBorder(new Bingkai());
                f.addFocusListener(new FocusAdapter() {
                    public void focusGained(FocusEvent e) { f.repaint(); }
                    public void focusLost(FocusEvent e) { f.repaint(); }
                });
            } else if (j instanceof JTable t) tabel(t);
            else if (j instanceof JScrollBar s) {
                s.setUI(new Gulir());
                s.setPreferredSize(new Dimension(11, 11));
            } else if (j instanceof JScrollPane s) {
                hias(s.getVerticalScrollBar());
                hias(s.getHorizontalScrollBar());
                s.getViewport().setBackground(Color.WHITE);
            } else if (j instanceof JLabel l && l.getFont().getSize() >= 17 && l.getForeground().getRed() < 80
                    && l.getForeground().getGreen() < 80) l.setForeground(ZAMRUD);
            j.putClientProperty("dihias", true);
        }
        if (c instanceof Container k) for (Component anak : k.getComponents()) hias(anak);
    }

    /** Dialog (pilih warga, konfirmasi, info) ikut dihias saat dibuka. */
    static void pasang() {
        UIManager.put("OptionPane.background", LATAR);
        UIManager.put("Panel.background", LATAR);
        UIManager.put("ToolTip.background", new Color(0xFFF6DC));
        Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
            if (e.getID() == WindowEvent.WINDOW_OPENED && e.getSource() instanceof JDialog d) hias(d);
        }, AWTEvent.WINDOW_EVENT_MASK);
    }

    /** Area konten dengan animasi geser halus saat ganti halaman. */
    static class Konten extends JPanel {
        private int geser;
        private final javax.swing.Timer t = new javax.swing.Timer(15, null);
        Konten() {
            super(new BorderLayout());
            t.addActionListener(e -> {
                geser = geser * 3 / 4;
                if (geser == 0) t.stop();
                repaint();
            });
        }
        void mulai() { geser = 40; t.restart(); }
        protected void paintChildren(Graphics g) {
            Graphics g2 = g.create();
            g2.translate(0, geser);
            super.paintChildren(g2);
            g2.dispose();
        }
    }
}
