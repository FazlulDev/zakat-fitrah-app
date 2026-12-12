package com.amilzakat.zakatfitrah.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Kartu statistik: ikon beraksen, label kecil, dan nilai besar.
 */
public class StatCard extends RoundedPanel {

    private final JLabel valueLabel = new JLabel("-");

    public StatCard(String caption, String iconName, Color accent) {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 14, 16));

        JPanel iconTile = new IconTile(iconName, accent);
        iconTile.setAlignmentX(LEFT_ALIGNMENT);
        add(iconTile);
        add(Box.createVerticalStrut(12));

        JLabel captionLabel = new JLabel(caption.toUpperCase());
        captionLabel.setFont(Theme.font(java.awt.Font.BOLD, 10f));
        captionLabel.setForeground(Theme.TEXT_MUTED);
        captionLabel.setAlignmentX(LEFT_ALIGNMENT);
        add(captionLabel);
        add(Box.createVerticalStrut(4));

        valueLabel.setFont(Theme.CARD_VALUE);
        valueLabel.setForeground(Theme.TEXT);
        valueLabel.setAlignmentX(LEFT_ALIGNMENT);
        add(valueLabel);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    /** Kotak ikon kecil dengan latar lembut dan ikon berwarna aksen. */
    private static final class IconTile extends JPanel {
        private final String iconName;
        private final Color accent;

        IconTile(String iconName, Color accent) {
            this.iconName = iconName;
            this.accent = accent;
            setOpaque(false);
            setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
            setPreferredSize(new Dimension(34, 34));
            setMaximumSize(new Dimension(34, 34));
            setMinimumSize(new Dimension(34, 34));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.alpha(accent, 26));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(Theme.alpha(accent, 48));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                var icon = Icons.of(iconName, 18, accent);
                int x = (getWidth() - icon.getIconWidth()) / 2;
                int y = (getHeight() - icon.getIconHeight()) / 2;
                icon.paintIcon(this, g2, x, y);
            } finally {
                g2.dispose();
            }
        }
    }
}
