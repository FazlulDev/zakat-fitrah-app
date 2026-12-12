package com.amilzakat.zakatfitrah.ui.theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * Panel kartu dengan sudut membulat, border halus, dan bayangan lembut.
 */
public class RoundedPanel extends JPanel {

    private Color fill = Theme.CARD;
    private int arc = Theme.RADIUS;
    private boolean shadow = true;
    private boolean border = true;

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    public RoundedPanel() {
        this(null);
    }

    public void setFill(Color fill) {
        this.fill = fill;
        repaint();
    }

    public void setArc(int arc) {
        this.arc = arc;
        repaint();
    }

    public void setShadow(boolean shadow) {
        this.shadow = shadow;
        repaint();
    }

    public void setCardBorder(boolean border) {
        this.border = border;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (shadow) {
                g2.setColor(Theme.alpha(Theme.TEXT, 8));
                g2.fillRoundRect(0, 3, w - 1, h - 4, arc, arc);
                g2.setColor(Theme.alpha(Theme.TEXT, 6));
                g2.fillRoundRect(1, 5, w - 2, h - 6, arc, arc);
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 1, w - 1, h - 5, arc, arc);

            if (border) {
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 1, w - 2, h - 6, arc, arc);
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
