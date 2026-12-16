package com.amilzakat.zakatfitrah.model;

/**
 * Metode pembayaran zakat fitrah: bisa berupa beras, uang, atau gabungan keduanya.
 */
public enum MetodePembayaran {
    BERAS("Beras"),
    UANG("Uang"),
    BERAS_DAN_UANG("Beras dan Uang");

    private final String label;

    MetodePembayaran(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static MetodePembayaran fromLabel(String label) {
        for (MetodePembayaran m : values()) {
            if (m.label.equalsIgnoreCase(label)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Metode pembayaran tidak dikenal: " + label);
    }

    @Override
    public String toString() {
        return label;
    }
}
