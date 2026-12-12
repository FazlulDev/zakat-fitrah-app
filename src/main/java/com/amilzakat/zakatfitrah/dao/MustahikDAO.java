package com.amilzakat.zakatfitrah.dao;

import com.amilzakat.zakatfitrah.model.Mustahik;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel mustahik (penerima zakat).
 */
public class MustahikDAO {

    public List<Mustahik> findAll() throws SQLException {
        String sql = "SELECT * FROM mustahik ORDER BY nama";
        List<Mustahik> result = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    public List<Mustahik> search(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String sql = "SELECT * FROM mustahik WHERE nama LIKE ? OR LOWER(CONCAT(kategori, '')) LIKE LOWER(?) ORDER BY nama";
        List<Mustahik> result = new ArrayList<>();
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

    public Mustahik findById(int id) throws SQLException {
        String sql = "SELECT * FROM mustahik WHERE id_mustahik = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Mustahik mustahik) throws SQLException {
        String sql = "INSERT INTO mustahik (nama, alamat, kategori) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, mustahik);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    mustahik.setIdMustahik(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public void update(Mustahik mustahik) throws SQLException {
        String sql = "UPDATE mustahik SET nama = ?, alamat = ?, kategori = ? WHERE id_mustahik = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            bind(ps, mustahik);
            ps.setInt(4, mustahik.getIdMustahik());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM mustahik WHERE id_mustahik = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM mustahik";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void bind(PreparedStatement ps, Mustahik mustahik) throws SQLException {
        ps.setString(1, mustahik.getNama());
        ps.setString(2, mustahik.getAlamat());
        ps.setString(3, mustahik.getKategori());
    }

    private Mustahik map(ResultSet rs) throws SQLException {
        Mustahik mustahik = new Mustahik();
        mustahik.setIdMustahik(rs.getInt("id_mustahik"));
        mustahik.setNama(rs.getString("nama"));
        mustahik.setAlamat(rs.getString("alamat"));
        mustahik.setKategori(rs.getString("kategori"));
        return mustahik;
    }
}
