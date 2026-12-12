package com.amilzakat.zakatfitrah.dao;

import com.amilzakat.zakatfitrah.model.Warga;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel warga.
 */
public class WargaDAO {

    public List<Warga> findAll() throws SQLException {
        String sql = "SELECT * FROM warga ORDER BY no_rumah";
        List<Warga> result = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    public List<Warga> search(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String sql = "SELECT * FROM warga "
                + "WHERE nama_kepala_keluarga LIKE ? OR no_rumah LIKE ? "
                + "ORDER BY no_rumah";
        List<Warga> result = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            String like = "%" + keyword.trim() + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    public Warga findById(int id) throws SQLException {
        String sql = "SELECT * FROM warga WHERE id_warga = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Warga warga) throws SQLException {
        String sql = "INSERT INTO warga (no_rumah, nama_kepala_keluarga, jumlah_anggota, alamat, no_hp) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, warga);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    warga.setIdWarga(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public void update(Warga warga) throws SQLException {
        String sql = "UPDATE warga SET no_rumah = ?, nama_kepala_keluarga = ?, jumlah_anggota = ?, "
                + "alamat = ?, no_hp = ? WHERE id_warga = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            bind(ps, warga);
            ps.setInt(6, warga.getIdWarga());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM warga WHERE id_warga = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM warga";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int totalJiwa() throws SQLException {
        String sql = "SELECT COALESCE(SUM(jumlah_anggota), 0) FROM warga";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void bind(PreparedStatement ps, Warga warga) throws SQLException {
        ps.setString(1, warga.getNoRumah());
        ps.setString(2, warga.getNamaKepalaKeluarga());
        ps.setInt(3, warga.getJumlahAnggota());
        ps.setString(4, warga.getAlamat());
        ps.setString(5, warga.getNoHp());
    }

    private Warga map(ResultSet rs) throws SQLException {
        Warga warga = new Warga();
        warga.setIdWarga(rs.getInt("id_warga"));
        warga.setNoRumah(rs.getString("no_rumah"));
        warga.setNamaKepalaKeluarga(rs.getString("nama_kepala_keluarga"));
        warga.setJumlahAnggota(rs.getInt("jumlah_anggota"));
        warga.setAlamat(rs.getString("alamat"));
        warga.setNoHp(rs.getString("no_hp"));
        return warga;
    }
}
