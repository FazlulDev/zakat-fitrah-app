package com.amilzakat.zakatfitrah.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Renderer kolom status berupa badge/pil berwarna sesuai nilainya.
 */
public class BadgeRenderer extends JPanel implements TableCellRenderer {

    private final Pill pill = new Pill();

    public BadgeRenderer() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 8));
        add(pill);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        String text = value == null ? "" : value.toString();
        pill.setText(text);
        applyColors(pill, text);
        if (isSelected) {
            setBackground(Theme.GREEN_SOFT);
        } else {
            setBackground(row % 2 == 1 ? Theme.ROW_ALT : Theme.CARD);
        }
        return this;
    }

    public static void applyColors(JLabel label, String text) {
        String value = text == null ? "" : text.trim();
        Color fg;
        Color bg;
        switch (value) {
            case "Lunas", "Aktif" -> {
                fg = new Color(0x047857);
                bg = Theme.GREEN_SOFT;
            }
            case "Belum Bayar" -> {
                fg = new Color(0xB45309);
                bg = new Color(0xFEF3C7);
            }
            case "Tidak Aktif" -> {
                fg = Theme.TEXT_SECONDARY;
                bg = Theme.BG_ALT;
            }
            default -> {
                fg = new Color(0x047857);
                bg = new Color(0xECFDF5);
            }
        }
        label.setForeground(fg);
        label.putClientProperty("pill.background", bg);
    }

    /** Label berbentuk pil dengan latar membulat. */
    public static final class Pill extends JLabel {
        Pill() {
            setOpaque(false);
            setFont(Theme.font(java.awt.Font.BOLD, 11f));
            setBorder(BorderFactory.createEmptyBorder(3, 10, 4, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Object bg = getClientProperty("pill.background");
                g2.setColor(bg instanceof Color color ? color : Theme.BG_ALT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
