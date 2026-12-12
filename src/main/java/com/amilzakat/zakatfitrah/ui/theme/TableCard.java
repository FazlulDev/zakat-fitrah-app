package com.amilzakat.zakatfitrah.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import java.awt.CardLayout;
import java.awt.Color;

/**
 * Kartu berisi tabel dengan tampilan empty state otomatis.
 */
public class TableCard extends RoundedPanel {

    private final CardLayout cards = new CardLayout();
    private final JPanel holder = new JPanel(cards);

    public TableCard(JTable table, JPanel emptyState) {
        super();
        setLayout(new java.awt.BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(6, 6, 8, 6));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setViewportBorder(null);
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(true);
        scroll.getViewport().setBackground(Color.WHITE);

        holder.setOpaque(false);
        holder.add(scroll, "table");
        holder.add(emptyState, "empty");
        add(holder, java.awt.BorderLayout.CENTER);
    }

    public void setEmpty(boolean empty) {
        cards.show(holder, empty ? "empty" : "table");
    }
}
