package com.amilzakat.zakatfitrah.ui;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.math.BigDecimal;
import java.sql.Date;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Kumpulan helper untuk format angka/tanggal, dialog pesan, dan tabel Swing.
 */
public final class UIUtils {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final NumberFormat KG_FORMAT = NumberFormat.getNumberInstance(LOCALE_ID);

    static {
        KG_FORMAT.setMinimumFractionDigits(0);
        KG_FORMAT.setMaximumFractionDigits(2);
    }

    private UIUtils() {
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String message, Exception exception) {
        String detail = (exception == null || exception.getMessage() == null)
                ? "" : "\n\nDetail: " + exception.getMessage();
        JOptionPane.showMessageDialog(parent, message + detail, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static String text(String value) {
        return value == null ? "" : value;
    }

    public static String formatRupiah(BigDecimal value) {
        BigDecimal amount = value == null ? BigDecimal.ZERO : value;
        NumberFormat format = NumberFormat.getNumberInstance(LOCALE_ID);
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(0);
        return "Rp " + format.format(amount);
    }

    public static String formatKg(BigDecimal value) {
        return KG_FORMAT.format(value == null ? BigDecimal.ZERO : value);
    }

    /**
     * Format rupiah ringkas untuk kartu statistik: 1,2 jt / 3,4 M.
     */
    public static String formatRupiahCompact(BigDecimal value) {
        BigDecimal amount = value == null ? BigDecimal.ZERO : value;
        double number = amount.doubleValue();
        NumberFormat format = NumberFormat.getNumberInstance(LOCALE_ID);
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(1);
        if (Math.abs(number) >= 1_000_000_000d) {
            return "Rp " + format.format(number / 1_000_000_000d) + " M";
        }
        if (Math.abs(number) >= 1_000_000d) {
            return "Rp " + format.format(number / 1_000_000d) + " jt";
        }
        return formatRupiah(amount);
    }

    /**
     * Membaca angka dengan format Indonesia: titik sebagai pemisah ribuan,
     * koma sebagai pemisah desimal. Kosong dianggap 0.
     */
    public static BigDecimal parseBigDecimal(String text) {
        if (text == null || text.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        String cleaned = text.trim().replace(".", "").replace(',', '.');
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Angka tidak valid: \"" + text + "\". Contoh: 2,5 atau 45000");
        }
    }

    public static Date parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Tanggal wajib diisi (format yyyy-MM-dd).");
        }
        try {
            return Date.valueOf(LocalDate.parse(text.trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, contoh: 2026-03-20");
        }
    }

    public static String today() {
        return LocalDate.now().toString();
    }

    public static DefaultTableModel createTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void setupTable(JTable table) {
        table.setRowHeight(42);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new java.awt.Dimension(0, 0));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 38));
    }

    /**
     * Mengembalikan indeks baris pada model (bukan indeks tampilan) atau -1
     * bila tidak ada baris yang dipilih.
     */
    public static int selectedModelRow(JTable table) {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? -1 : table.convertRowIndexToModel(viewRow);
    }
}
