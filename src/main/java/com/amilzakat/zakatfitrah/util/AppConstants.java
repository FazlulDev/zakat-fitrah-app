package com.amilzakat.zakatfitrah.util;

import java.math.BigDecimal;

/**
 * Konstanta yang dipakai bersama oleh lapisan DAO dan GUI.
 * Nilai enum di sini harus sama dengan definisi ENUM di database/schema.sql.
 */
public final class AppConstants {

    private AppConstants() {
    }

    public static final String[] METODE_PEMBAYARAN = {
            "Beras", "Uang", "Beras dan Uang"
    };

    public static final String[] STATUS_PERIODE = {
            "Aktif", "Tidak Aktif"
    };

    /** Delapan asnaf penerima zakat. */
    public static final String[] KATEGORI_MUSTAHIK = {
            "Fakir", "Miskin", "Amil", "Muallaf", "Riqab", "Gharim", "Fisabilillah", "Ibnu Sabil"
    };

    public static final BigDecimal ZAKAT_BERAS_PER_JIWA = new BigDecimal("2.5");

    public static final String STATUS_LUNAS = "Lunas";
    public static final String STATUS_BELUM_BAYAR = "Belum Bayar";
}
