package com.amilzakat.zakatfitrah.model;

/**
 * Status pembayaran zakat seorang warga untuk satu periode tertentu.
 *
 * BELUM_BAYAR  -> belum ada catatan pembayaran sama sekali (tidak ada baris di DB)
 * BELUM_LUNAS  -> sudah bayar sebagian, tapi jumlah jiwa yang dibayar masih
 *                 kurang dari jumlah anggota keluarga terdaftar
 * LUNAS        -> jumlah jiwa yang dibayar sudah mencapai/melebihi jumlah
 *                 anggota keluarga terdaftar
 */
public enum StatusPembayaran {
    BELUM_BAYAR("Belum Bayar"),
    BELUM_LUNAS("Belum Lunas"),
    LUNAS("Lunas");

    private final String label;

    StatusPembayaran(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static StatusPembayaran fromLabel(String label) {
        for (StatusPembayaran s : values()) {
            if (s.label.equalsIgnoreCase(label)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Status pembayaran tidak dikenal: " + label);
    }

    @Override
    public String toString() {
        return label;
    }
}