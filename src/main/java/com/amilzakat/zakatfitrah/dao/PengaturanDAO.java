package com.amilzakat.zakatfitrah.dao;

import com.amilzakat.zakatfitrah.model.Pengaturan;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object untuk tabel `pengaturan_lembaga`.
 * Tabel ini hanya punya SATU baris (id=1) -- singleton config.
 */
public class PengaturanDAO {

    /**
     * Mengambil pengaturan lembaga. Kalau baris belum ada sama sekali
     * (kasus jarang, misal migrasi belum jalan sempurna), otomatis dibuat
     * dengan nilai default supaya aplikasi tidak error.
     */
    public Pengaturan ambil() throws SQLException {
        String sql = "SELECT * FROM pengaturan_lembaga WHERE id = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapRow(rs);
            }
        }
        // Baris belum ada -- buat default lalu kembalikan
        buatDefault();
        return ambil();
    }

    private void buatDefault() throws SQLException {
        String sql = "INSERT INTO pengaturan_lembaga (id, nama_lembaga_1, nama_lembaga_2, alamat) "
                + "VALUES (1, 'PANITIA AMIL ZAKAT (PAZ)', '', '') "
                + "ON DUPLICATE KEY UPDATE id = id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    /** Menyimpan (upsert) seluruh pengaturan lembaga. */
    public void simpan(Pengaturan p) throws SQLException {
        String sql = "INSERT INTO pengaturan_lembaga "
                + "(id, nama_lembaga_1, nama_lembaga_2, alamat, logo, catatan_tambahan, "
                + " nama_ketua, jabatan_ketua, nama_bendahara, jabatan_bendahara) "
                + "VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "nama_lembaga_1=VALUES(nama_lembaga_1), nama_lembaga_2=VALUES(nama_lembaga_2), "
                + "alamat=VALUES(alamat), logo=VALUES(logo), catatan_tambahan=VALUES(catatan_tambahan), "
                + "nama_ketua=VALUES(nama_ketua), jabatan_ketua=VALUES(jabatan_ketua), "
                + "nama_bendahara=VALUES(nama_bendahara), jabatan_bendahara=VALUES(jabatan_bendahara)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaLembaga1());
            ps.setString(2, p.getNamaLembaga2());
            ps.setString(3, p.getAlamat());
            ps.setBytes(4, p.getLogo());
            ps.setString(5, p.getCatatanTambahan());
            ps.setString(6, p.getNamaKetua());
            ps.setString(7, p.getJabatanKetua());
            ps.setString(8, p.getNamaBendahara());
            ps.setString(9, p.getJabatanBendahara());
            ps.executeUpdate();
        }
    }

    private Pengaturan mapRow(ResultSet rs) throws SQLException {
        return new Pengaturan(
                rs.getString("nama_lembaga_1"),
                rs.getString("nama_lembaga_2"),
                rs.getString("alamat"),
                rs.getBytes("logo"),
                rs.getString("catatan_tambahan"),
                rs.getString("nama_ketua"),
                rs.getString("jabatan_ketua"),
                rs.getString("nama_bendahara"),
                rs.getString("jabatan_bendahara")
        );
    }
}