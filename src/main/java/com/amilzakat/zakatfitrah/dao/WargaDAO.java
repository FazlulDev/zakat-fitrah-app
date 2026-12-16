package com.amilzakat.zakatfitrah.dao;

import com.amilzakat.zakatfitrah.model.Warga;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel `warga`.
 * Implementasi F01 - Kelola Data Warga.
 *
 * Catatan: kolom 'alamat' selalu dihitung ulang (warga.hitungAlamat())
 * sebelum INSERT/UPDATE, sehingga tetap sinkron dengan blok & no. rumah
 * meskipun keduanya diubah setelah data pertama kali dibuat.
 */
public class WargaDAO {

    /** Menambah warga baru. Mengembalikan id_warga hasil generate database. */
    public int tambah(Warga warga) throws SQLException {
        warga.setAlamat(warga.hitungAlamat());

        String sql = "INSERT INTO warga (no_rumah, blok, nama_kepala_keluarga, jumlah_anggota, alamat, no_hp) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, warga.getNoRumah());
            ps.setString(2, warga.getBlok());
            ps.setString(3, warga.getNamaKepalaKeluarga());
            ps.setInt(4, warga.getJumlahAnggota());
            ps.setString(5, warga.getAlamat());
            ps.setString(6, warga.getNoHp());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    /** Mengubah data warga yang sudah ada (berdasarkan id_warga). */
    public boolean ubah(Warga warga) throws SQLException {
        warga.setAlamat(warga.hitungAlamat());

        String sql = "UPDATE warga SET no_rumah=?, blok=?, nama_kepala_keluarga=?, jumlah_anggota=?, alamat=?, no_hp=? "
                + "WHERE id_warga=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, warga.getNoRumah());
            ps.setString(2, warga.getBlok());
            ps.setString(3, warga.getNamaKepalaKeluarga());
            ps.setInt(4, warga.getJumlahAnggota());
            ps.setString(5, warga.getAlamat());
            ps.setString(6, warga.getNoHp());
            ps.setInt(7, warga.getIdWarga());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Menghapus warga. Catatan: karena ada FOREIGN KEY ON DELETE CASCADE,
     * seluruh riwayat pembayaran warga ini juga akan terhapus otomatis.
     * Mustahik yang tertaut ke warga ini akan tetap ada (id_warga jadi NULL).
     */
    public boolean hapus(int idWarga) throws SQLException {
        String sql = "DELETE FROM warga WHERE id_warga=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idWarga);
            return ps.executeUpdate() > 0;
        }
    }

    public Warga cariById(int idWarga) throws SQLException {
        String sql = "SELECT * FROM warga WHERE id_warga=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idWarga);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /** Mengambil seluruh data warga, diurutkan berdasarkan blok lalu nomor rumah. */
    public List<Warga> semua() throws SQLException {
        List<Warga> list = new ArrayList<>();
        String sql = "SELECT * FROM warga ORDER BY blok, no_rumah";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * Mencari warga berdasarkan nama kepala keluarga, nomor rumah, ATAU blok.
     * Dipakai untuk fitur pencarian di F03 (pencatatan pembayaran), F04 (monitoring),
     * dan dialog "Pilih dari Data Warga" di menu Mustahik.
     */
    public List<Warga> cari(String keyword) throws SQLException {
        List<Warga> list = new ArrayList<>();
        String sql = "SELECT * FROM warga WHERE nama_kepala_keluarga LIKE ? OR no_rumah LIKE ? OR blok LIKE ? "
                + "ORDER BY blok, no_rumah";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Warga mapRow(ResultSet rs) throws SQLException {
        return new Warga(
                rs.getInt("id_warga"),
                rs.getString("no_rumah"),
                rs.getString("blok"),
                rs.getString("nama_kepala_keluarga"),
                rs.getInt("jumlah_anggota"),
                rs.getString("alamat"),
                rs.getString("no_hp"),
                rs.getTimestamp("created_at")
        );
    }
}