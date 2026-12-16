package com.amilzakat.zakatfitrah.model;

/**
 * Kategori penerima zakat (mustahik) (8 golongan asnaf).
 */
public enum KategoriMustahik {
    FAKIR("Fakir"),
    MISKIN("Miskin"),
    AMIL("Amil"),
    MUALLAF("Muallaf"),
    RIQAB("Riqab"),
    GHARIM("Gharim"),
    FISABILILLAH("Fisabilillah"),
    IBNU_SABIL("Ibnu Sabil");

    private final String label;

    KategoriMustahik(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static KategoriMustahik fromLabel(String label) {
        for (KategoriMustahik k : values()) {
            if (k.label.equalsIgnoreCase(label)) {
                return k;
            }
        }
        throw new IllegalArgumentException("Kategori mustahik tidak dikenal: " + label);
    }

    @Override
    public String toString() {
        return label;
    }
}
