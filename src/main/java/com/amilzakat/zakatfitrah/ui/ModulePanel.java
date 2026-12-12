package com.amilzakat.zakatfitrah.ui;

import com.amilzakat.zakatfitrah.ui.theme.RoundedPanel;
import com.amilzakat.zakatfitrah.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Window;
import java.sql.SQLException;

/**
 * Kerangka halaman modul: padding dan jarak isi yang seragam. Judul dan
 * deskripsi halaman ditampilkan oleh header utama aplikasi.
 */
public abstract class ModulePanel extends JPanel implements Refreshable {

    protected final JPanel body = new JPanel(new BorderLayout(0, 16));

    protected ModulePanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));
        body.setOpaque(false);
        add(body, BorderLayout.CENTER);
    }

    /** Area isi standar: statistik di atas, toolbar + tabel di bawahnya. */
    protected void buildStandardBody(JPanel stats, JPanel toolbar, RoundedPanel tableCard) {
        body.removeAll();

        JPanel tableSection = new JPanel(new BorderLayout(0, 12));
        tableSection.setOpaque(false);
        JPanel filterCard = new JPanel(new BorderLayout());
        filterCard.setOpaque(false);
        filterCard.add(toolbar, BorderLayout.CENTER);
        tableSection.add(filterCard, BorderLayout.NORTH);
        tableSection.add(tableCard, BorderLayout.CENTER);

        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setOpaque(false);
        main.add(stats, BorderLayout.NORTH);
        main.add(tableSection, BorderLayout.CENTER);

        body.add(main, BorderLayout.CENTER);
        body.revalidate();
        body.repaint();
    }

    protected void buildStandardBody(JPanel stats, JPanel toolbar, JPanel content) {
        body.removeAll();

        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setOpaque(false);
        main.add(stats, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        body.add(main, BorderLayout.CENTER);
        body.revalidate();
        body.repaint();
    }

    protected Window window() {
        return SwingUtilities.getWindowAncestor(this);
    }

    protected void reloadSilently() {
        try {
            refreshData();
        } catch (SQLException e) {
            UIUtils.error(this, "Gagal memuat data dari database.", e);
        }
    }
}
