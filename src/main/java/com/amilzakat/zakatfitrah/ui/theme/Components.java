package com.amilzakat.zakatfitrah.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;

/**
 * Komponen dasar yang dipakai ulang di seluruh aplikasi sehingga warna,
 * ukuran, dan perilaku konsisten.
 */
public final class Components {

    private Components() {
    }

    public static JLabel text(String value, Font font, Color color) {
        JLabel label = new JLabel(value);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    // ---- Tombol ----------------------------------------------------------

    public static JButton primary(String text, String iconName) {
        return baseButton(text, iconName, Theme.EMERALD, Color.WHITE, "roundRect");
    }

    public static JButton secondary(String text, String iconName) {
        return baseButton(text, iconName, Theme.CARD, Theme.TEXT, "roundRect");
    }

    public static JButton danger(String text, String iconName) {
        JButton button = baseButton(text, iconName, Theme.CARD, Theme.DANGER, "roundRect");
        button.putClientProperty("JButton.hoverBackground", new Color(0xFEF2F2));
        return button;
    }

    public static JButton ghost(String text, String iconName) {
        return baseButton(text, iconName, null, Theme.TEXT_SECONDARY, "borderless");
    }

    public static JButton iconButton(String iconName, String tooltip) {
        JButton button = new JButton(Icons.of(iconName, 17, Theme.TEXT_SECONDARY));
        button.setToolTipText(tooltip);
        button.setPreferredSize(new Dimension(34, 34));
        button.setMaximumSize(new Dimension(34, 34));
        button.setMargin(new Insets(0, 0, 0, 0));
        button.putClientProperty("JButton.buttonType", "borderless");
        button.putClientProperty("JButton.arc", 10);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusable(false);
        return button;
    }

    private static JButton baseButton(String text, String iconName, Color background,
                                      Color foreground, String type) {
        JButton button = new JButton(text);
        button.setFont(Theme.font(Font.BOLD, 12.5f));
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(8, 15, 8, 15));
        button.putClientProperty("JButton.buttonType", type);
        button.setIconTextGap(8);
        if (background != null) {
            button.setBackground(background);
        }
        if (iconName != null) {
            button.setIcon(Icons.of(iconName, 15, foreground));
        }
        return button;
    }

    // ---- Input -----------------------------------------------------------

    public static JTextField searchField(String placeholder) {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(250, 36));
        field.setMaximumSize(new Dimension(320, 36));
        field.putClientProperty("JTextField.placeholderText", placeholder);
        field.putClientProperty("JTextField.leadingIcon",
                Icons.of("search", 15, Theme.TEXT_MUTED));
        field.putClientProperty("JTextField.showClearButton", true);
        field.putClientProperty("JTextField.padding", new Insets(4, 8, 4, 8));
        return field;
    }

    // ---- Kartu & baris ---------------------------------------------------

    public static RoundedPanel card() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        return card;
    }

    public static JPanel statsRow(StatCard... cards) {
        JPanel row = new JPanel(new GridLayout(1, cards.length, 14, 0));
        row.setOpaque(false);
        for (StatCard card : cards) {
            row.add(card);
        }
        row.setPreferredSize(new Dimension(0, 122));
        return row;
    }

    public static JPanel toolbar(JComponent left, JComponent... right) {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        if (left != null) {
            toolbar.add(left, BorderLayout.WEST);
        }
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        for (JComponent component : right) {
            actions.add(component);
        }
        toolbar.add(actions, BorderLayout.EAST);
        return toolbar;
    }

    public static JPanel chip(String iconName, Color iconColor, String text) {
        RoundedPanel chip = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        chip.setArc(18);
        chip.setShadow(false);
        chip.setCardBorder(false);
        chip.setFill(Theme.BG_ALT);
        chip.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        if (iconName != null) {
            JLabel icon = new JLabel(Icons.of(iconName, 14, iconColor));
            chip.add(icon);
        }
        JLabel label = text(text, Theme.font(Font.BOLD, 11.5f), Theme.TEXT_SECONDARY);
        chip.add(label);
        return chip;
    }

    public static JPanel emptyState(String iconName, String title, String message) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel icon = new JLabel(Icons.of(iconName, 26, Theme.EMERALD));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel iconCircle = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0)) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.GREEN_SOFT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setAlignmentX(Component.CENTER_ALIGNMENT);
        iconCircle.setPreferredSize(new Dimension(58, 58));
        iconCircle.setMaximumSize(new Dimension(58, 58));
        iconCircle.add(icon);

        panel.add(Box.createVerticalGlue());
        panel.add(iconCircle);
        panel.add(Box.createVerticalStrut(12));

        JLabel titleLabel = text(title, Theme.font(Font.BOLD, 14f), Theme.TEXT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);

        JLabel messageLabel = text("<html><div style='text-align:center;'>" + message + "</div></html>",
                Theme.SMALL, Theme.TEXT_MUTED);
        messageLabel.setHorizontalAlignment(JLabel.CENTER);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalStrut(4));
        panel.add(messageLabel);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    // ---- Tabel -----------------------------------------------------------

    public static void styleTable(JTable table) {
        table.setRowHeight(42);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(Theme.BODY);
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.CARD);
        table.setGridColor(Theme.BORDER);
        table.setRowMargin(0);
        table.setFocusable(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setFont(Theme.font(Font.BOLD, 10.5f));
        table.getTableHeader().setForeground(Theme.TEXT_SECONDARY);
        table.getTableHeader().setBackground(Theme.CARD);
        table.setDefaultRenderer(Object.class, textRenderer());
        table.setDefaultRenderer(Number.class, textRenderer());
    }

    public static TableCellRenderer textRenderer() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                setFont(Theme.BODY);
                if (isSelected) {
                    setBackground(Theme.GREEN_SOFT);
                    setForeground(Theme.TEXT);
                } else {
                    setBackground(row % 2 == 1 ? Theme.ROW_ALT : Theme.CARD);
                    setForeground(Theme.TEXT);
                }
                return this;
            }
        };
        renderer.setOpaque(true);
        return renderer;
    }
}
