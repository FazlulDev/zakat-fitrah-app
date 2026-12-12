package com.amilzakat.zakatfitrah.dao;

import com.amilzakat.zakatfitrah.model.Periode;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel periode (periode zakat per tahun).
 */
public class PeriodeDAO {

    public List<Periode> findAll() throws SQLException {
        String sql = "SELECT * FROM periode ORDER BY tahun DESC";
        List<Periode> result = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    public Periode findById(int id) throws SQLException {
        String sql = "SELECT * FROM periode WHERE id_periode = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Periode findAktif() throws SQLException {
        String sql = "SELECT * FROM periode WHERE status = 'Aktif' LIMIT 1";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? map(rs) : null;
        }
    }

    public int insert(Periode periode) throws SQLException {
        String sql = "INSERT INTO periode (tahun, status) VALUES (?, ?)";
        int id = 0;
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, periode.getTahun());
            ps.setString(2, periode.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    id = rs.getInt(1);
                }
            }
        }
        if (id > 0) {
            periode.setIdPeriode(id);
            if (periode.isAktif()) {
                setAktif(id);
            }
        }
        return id;
    }

    public void update(Periode periode) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        boolean autoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            String sql = "UPDATE periode SET tahun = ?, status = ? WHERE id_periode = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, periode.getTahun());
                ps.setString(2, periode.getStatus());
                ps.setInt(3, periode.getIdPeriode());
                ps.executeUpdate();
            }
            if (periode.isAktif()) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE periode SET status = 'Tidak Aktif' WHERE id_periode <> ?")) {
                    ps.setInt(1, periode.getIdPeriode());
                    ps.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommit);
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM periode WHERE id_periode = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Menjadikan satu periode aktif dan menonaktifkan periode lainnya.
     */
    public void setAktif(int id) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        boolean autoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE periode SET status = 'Tidak Aktif'")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE periode SET status = 'Aktif' WHERE id_periode = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommit);
        }
    }

    private Periode map(ResultSet rs) throws SQLException {
        Periode periode = new Periode();
        periode.setIdPeriode(rs.getInt("id_periode"));
        periode.setTahun(rs.getInt("tahun"));
        periode.setStatus(rs.getString("status"));
        return periode;
    }
}
