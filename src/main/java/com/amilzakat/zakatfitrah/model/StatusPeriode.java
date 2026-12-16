package com.amilzakat.zakatfitrah.model;

/**
 * Status periode zakat: hanya satu periode yang boleh "Aktif" pada satu waktu.
 */
public enum StatusPeriode {
    AKTIF("Aktif"),
    TIDAK_AKTIF("Tidak Aktif");

    private final String label;

    StatusPeriode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Mengubah teks dari database (mis. "Aktif") menjadi enum yang sesuai.
     */
    public static StatusPeriode fromLabel(String label) {
        for (StatusPeriode s : values()) {
            if (s.label.equalsIgnoreCase(label)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Status periode tidak dikenal: " + label);
    }

    @Override
    public String toString() {
        return label;
    }
}
