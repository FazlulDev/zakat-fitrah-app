package com.amilzakat.zakatfitrah.ui.theme;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Memuat ikon SVG dari {@code src/main/resources/icons} lalu mewarnainya
 * sesuai kebutuhan. Hasil di-cache agar hemat memori dan tetap tajam.
 */
public final class Icons {

    private static final Map<String, Icon> CACHE = new HashMap<>();

    private Icons() {
    }

    public static Icon of(String name, int size, Color color) {
        String key = name + "|" + size + "|" + color.getRGB();
        return CACHE.computeIfAbsent(key, ignored -> tint(name, size, color));
    }

    private static Icon tint(String name, int size, Color color) {
        try {
            FlatSVGIcon svg = new FlatSVGIcon("icons/" + name + ".svg", size, size);
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = image.createGraphics();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                svg.paintIcon(new JLabel(), g2, 0, 0);
                g2.setComposite(AlphaComposite.SrcIn);
                g2.setColor(color);
                g2.fillRect(0, 0, size, size);
            } finally {
                g2.dispose();
            }
            return new ImageIcon(image);
        } catch (Exception e) {
            return new EmptyIcon(size);
        }
    }

    /** Ikon kosong sebagai fallback bila berkas SVG tidak ditemukan. */
    private static final class EmptyIcon implements Icon {
        private final int size;

        EmptyIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            // tidak menggambar apa pun
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
}
