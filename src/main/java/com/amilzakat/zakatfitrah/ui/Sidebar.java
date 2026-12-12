package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.ui.theme.Icons;
import com.amilzakat.zakatfitrah.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Sidebar navigasi dengan brand, grup menu, indikator aktif, dan efek hover.
 */
public class Sidebar extends JPanel {

    public interface Listener {
        void onSelect(String key);
    }

    private static final Color NAV_MUTED = new Color(0xAFC5BA);
    private static final Color GROUP_LABEL = new Color(0x7FA395);

    private final Map<String, NavButton> buttons = new LinkedHashMap<>();
    private final Listener listener;
    private String activeKey;

    public Sidebar(Listener listener) {
        this.listener = listener;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setPreferredSize(new Dimension(252, 0));
        setBorder(BorderFactory.createEmptyBorder(24, 14, 18, 14));
        add(brand());
        add(Box.createVerticalStrut(26));
    }

    public void addGroup(String label) {
        if (getComponentCount() > 1) {
            add(Box.createVerticalStrut(18));
        }
        JLabel group = new JLabel(label);
        group.setFont(Theme.font(Font.BOLD, 9.5f));
        group.setForeground(GROUP_LABEL);
        group.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 0));
        group.setAlignmentX(LEFT_ALIGNMENT);
        group.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        add(group);
    }

    public void addItem(String key, String label, String icon) {
        NavButton button = new NavButton(key, label, icon);
        buttons.put(key, button);
        add(button);
        add(Box.createVerticalStrut(3));
    }

    public void addFooter(String databaseName) {
        add(Box.createVerticalGlue());

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setAlignmentX(LEFT_ALIGNMENT);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        footer.setBorder(BorderFactory.createEmptyBorder(16, 12, 0, 12));

        JPanel divider = new JPanel();
        divider.setBackground(Theme.alpha(Color.WHITE, 22));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(0, 1));
        add(divider);
        add(Box.createVerticalStrut(14));

        JLabel caption = new JLabel("DATABASE");
        caption.setFont(Theme.font(Font.BOLD, 9f));
        caption.setForeground(GROUP_LABEL);
        caption.setAlignmentX(LEFT_ALIGNMENT);

        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        JLabel dot = new JLabel(new DotIcon(Theme.GREEN));
        JLabel name = new JLabel(databaseName == null ? "tidak terhubung" : databaseName);
        name.setFont(Theme.font(Font.BOLD, 11.5f));
        name.setForeground(new Color(0xE2F3EC));
        name.setBorder(BorderFactory.createEmptyBorder(0, 7, 0, 0));
        row.add(dot);
        row.add(name);

        footer.add(caption);
        footer.add(row);
        add(footer);
    }

    public void setActive(String key) {
        this.activeKey = key;
        for (NavButton button : buttons.values()) {
            button.repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, Theme.EMERALD_DEEP,
                    0, getHeight(), Theme.EMERALD_DARK));
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setColor(Theme.alpha(Theme.GOLD, 10));
            g2.fillOval(-90, getHeight() - 180, 260, 260);
            g2.setColor(Theme.alpha(Color.WHITE, 5));
            g2.fillOval(getWidth() - 110, -80, 200, 200);
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }

    private JComponent brand() {
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        brand.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));

        JLabel mark = new JLabel(new BrandMark());
        mark.setAlignmentY(CENTER_ALIGNMENT);

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.setBorder(BorderFactory.createEmptyBorder(0, 11, 0, 0));

        JLabel name = new JLabel("Zakat Fitrah");
        name.setFont(Theme.font(Font.BOLD, 15.5f));
        name.setForeground(Color.WHITE);
        name.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("MANAGEMENT SYSTEM");
        subtitle.setFont(Theme.font(Font.BOLD, 8.5f));
        subtitle.setForeground(Theme.GOLD);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        texts.add(name);
        texts.add(Box.createVerticalStrut(3));
        texts.add(subtitle);

        brand.add(mark);
        brand.add(texts);
        return brand;
    }

    /** Marka geometris bergaya Islami. */
    private static final class BrandMark implements Icon {
        @Override
        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(Theme.alpha(Color.WHITE, 26));
                g2.fillRoundRect(0, 0, 40, 40, 12, 12);
                g2.setStroke(new BasicStroke(1.4f));
                g2.setColor(Theme.GOLD);
                g2.rotate(Math.PI / 4, 20, 20);
                g2.drawRoundRect(11, 11, 18, 18, 3, 3);
                g2.drawRoundRect(15, 15, 10, 10, 2, 2);
                g2.rotate(-Math.PI / 4, 20, 20);
                g2.fillOval(18, 18, 4, 4);
            } finally {
                g2.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return 40;
        }

        @Override
        public int getIconHeight() {
            return 40;
        }
    }

    /** Titik status hijau kecil. */
    private static final class DotIcon implements Icon {
        private final Color color;

        DotIcon(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.alpha(color, 50));
            g2.fillOval(x, y, 10, 10);
            g2.setColor(color);
            g2.fillOval(x + 2, y + 2, 6, 6);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 10;
        }

        @Override
        public int getIconHeight() {
            return 10;
        }
    }

    /** Satu item navigasi dengan animasi hover halus. */
    private final class NavButton extends JComponent {

        private final String key;
        private final String label;
        private final String iconName;
        private float hover;
        private boolean hovered;
        private Timer timer;

        NavButton(String key, String label, String iconName) {
            this.key = key;
            this.label = label;
            this.iconName = iconName;
            setAlignmentX(LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(210, 40));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setMinimumSize(new Dimension(120, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    animateHover(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    animateHover(false);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (contains(e.getPoint())) {
                        listener.onSelect(key);
                    }
                }
            });
        }

        private boolean isActive() {
            return key.equals(activeKey);
        }

        private void animateHover(boolean in) {
            if (timer != null && timer.isRunning()) {
                timer.stop();
            }
            timer = new Timer(16, e -> {
                hover = Math.max(0f, Math.min(1f, hover + (in ? 0.14f : -0.14f)));
                repaint();
                if ((in && hover >= 1f) || (!in && hover <= 0f)) {
                    ((Timer) e.getSource()).stop();
                }
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                if (isActive()) {
                    g2.setColor(Theme.alpha(Color.WHITE, 30));
                    g2.fillRoundRect(0, 0, w, h, 11, 11);
                } else if (hover > 0f) {
                    g2.setColor(Theme.alpha(Color.WHITE, (int) (18 * hover)));
                    g2.fillRoundRect(0, 0, w, h, 11, 11);
                }

                if (isActive()) {
                    g2.setColor(Theme.GOLD);
                    g2.fillRoundRect(0, 10, 3, h - 20, 2, 2);
                }

                Color fg = isActive() ? Color.WHITE : NAV_MUTED;
                if (!isActive() && hover > 0f) {
                    fg = blend(NAV_MUTED, Color.WHITE, hover * 0.6f);
                }

                Icon icon = Icons.of(iconName, 18,
                        isActive() ? Color.WHITE : (hover > 0f ? Color.WHITE
                                : new Color(0x8FAB9E)));
                icon.paintIcon(this, g2, 16, (h - 18) / 2);

                g2.setFont(Theme.font(Font.BOLD, 12.5f));
                g2.setColor(fg);
                FontMetrics fm = g2.getFontMetrics();
                int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(label, 46, textY);

                if (isActive()) {
                    g2.setColor(Theme.alpha(Theme.GOLD, 210));
                    g2.fillOval(w - 18, h / 2 - 2, 4, 4);
                }
            } finally {
                g2.dispose();
            }
        }

        private Color blend(Color from, Color to, float amount) {
            float a = Math.max(0f, Math.min(1f, amount));
            return new Color(
                    Math.round(from.getRed() + (to.getRed() - from.getRed()) * a),
                    Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * a),
                    Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * a));
        }
    }
}
