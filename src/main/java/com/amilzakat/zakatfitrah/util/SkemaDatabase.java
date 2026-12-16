package com.amilzakat.zakatfitrah.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Menyamakan skema database lama dengan yang dibutuhkan kode aplikasi.
 * Aman dijalankan berulang kali: hanya menambah yang belum ada, tidak menghapus data.
 *
 * Mengatasi database hasil import schema.sql versi lama yang tidak punya:
 *   - kolom warga.blok
 *   - kolom mustahik.id_warga
 *   - nilai status 'Belum Lunas' pada pembayaran
 *   - tabel pengaturan_lembaga
 */
public final class SkemaDatabase {

    private SkemaDatabase() { }

    private static volatile String errorTerakhir;

    /** Pesan kegagalan migrasi terakhir (null jika berhasil/belum dijalankan). */
    public static String errorTerakhir() { return errorTerakhir; }

    /** @return daftar perubahan yang dilakukan (kosong jika skema sudah lengkap). */
    public static List<String> pastikan() throws SQLException {
        try {
            List<String> hasil = jalankanMigrasi();
            errorTerakhir = null;
            return hasil;
        } catch (SQLException e) {
            errorTerakhir = e.getMessage();
            throw e;
        }
    }

    private static List<String> jalankanMigrasi() throws SQLException {
        List<String> log = new ArrayList<>();
        if (DatabaseConnection.isEmbedded()) {
            return log; // database bawaan sudah dibuat dengan skema terbaru
        }
        Connection c = DatabaseConnection.getConnection();

        if (tipeKolom(c, "warga", "blok") == null) {
            jalankan(c, "ALTER TABLE warga ADD COLUMN blok VARCHAR(10) NOT NULL DEFAULT '-' AFTER no_rumah");
            log.add("Kolom warga.blok ditambahkan");
        }

        if (tipeKolom(c, "mustahik", "id_warga") == null) {
            jalankan(c, "ALTER TABLE mustahik ADD COLUMN id_warga INT NULL AFTER id_mustahik");
            try {
                jalankan(c, "ALTER TABLE mustahik ADD CONSTRAINT fk_mustahik_warga "
                        + "FOREIGN KEY (id_warga) REFERENCES warga(id_warga) ON DELETE SET NULL");
            } catch (SQLException e) {
                System.err.println("FK mustahik->warga dilewati: " + e.getMessage());
            }
            log.add("Kolom mustahik.id_warga ditambahkan");
        }

        String statusTipe = tipeKolom(c, "pembayaran", "status");
        if (statusTipe != null && !statusTipe.contains("Belum Lunas")) {
            jalankan(c, "ALTER TABLE pembayaran MODIFY status "
                    + "ENUM('Belum Bayar','Belum Lunas','Lunas') NOT NULL DEFAULT 'Lunas'");
            log.add("Status 'Belum Lunas' ditambahkan ke pembayaran.status");
        }

        String katTipe = tipeKolom(c, "mustahik", "kategori");
        if (katTipe != null && katTipe.toLowerCase().startsWith("enum(")) {
            java.util.LinkedHashSet<String> nilai = new java.util.LinkedHashSet<>();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("'((?:[^']|'')*)'").matcher(katTipe);
            while (m.find()) nilai.add(m.group(1));
            int sebelum = nilai.size();
            for (String k : new String[]{"Fakir", "Miskin", "Amil", "Muallaf", "Riqab", "Gharim", "Fisabilillah", "Ibnu Sabil"}) {
                if (nilai.stream().noneMatch(v -> v.equalsIgnoreCase(k))) nilai.add(k);
            }
            if (nilai.size() != sebelum) {
                StringBuilder sb = new StringBuilder();
                for (String v : nilai) sb.append(sb.length() == 0 ? "" : ",").append('\'').append(v).append('\'');
                jalankan(c, "ALTER TABLE mustahik MODIFY kategori ENUM(" + sb + ") NOT NULL");
                log.add("Kategori mustahik dilengkapi menjadi 8 asnaf");
            }
        }

        boolean tabelBaru = tipeKolom(c, "pengaturan_lembaga", "id") == null;
        if (tabelBaru) {
            jalankan(c, "CREATE TABLE IF NOT EXISTS pengaturan_lembaga ("
                    + "id INT PRIMARY KEY, "
                    + "nama_lembaga_1 VARCHAR(150) NOT NULL DEFAULT '', "
                    + "nama_lembaga_2 VARCHAR(150) NOT NULL DEFAULT '', "
                    + "alamat VARCHAR(255) NOT NULL DEFAULT '', "
                    + "logo LONGBLOB NULL, catatan_tambahan TEXT NULL, "
                    + "nama_ketua VARCHAR(100) NULL, jabatan_ketua VARCHAR(100) NULL, "
                    + "nama_bendahara VARCHAR(100) NULL, jabatan_bendahara VARCHAR(100) NULL"
                    + ") ENGINE=InnoDB");
            jalankan(c, "INSERT INTO pengaturan_lembaga (id, nama_lembaga_1, nama_lembaga_2, alamat, "
                    + "jabatan_ketua, jabatan_bendahara) VALUES (1, 'PANITIA AMIL ZAKAT (PAZ)', "
                    + "'', '', "
                    + "'Ketua PAZ', 'Bendahara PAZ') ON DUPLICATE KEY UPDATE id = id");
            log.add("Tabel pengaturan_lembaga dibuat");
        }

        for (String l : log) System.out.println("[Skema] " + l);
        return log;
    }

    /** Mengembalikan COLUMN_TYPE kolom, atau null jika tabel/kolom tidak ada. */
    private static String tipeKolom(Connection c, String tabel, String kolom) throws SQLException {
        String sql = "SELECT COLUMN_TYPE FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tabel);
            ps.setString(2, kolom);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private static void jalankan(Connection c, String sql) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.executeUpdate(sql);
        }
    }
}
