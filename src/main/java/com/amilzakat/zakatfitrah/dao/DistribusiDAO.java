package com.amilzakat.zakatfitrah.dao;

import com.amilzakat.zakatfitrah.model.Distribusi;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel distribusi (penyaluran zakat ke mustahik).
 */
public class DistribusiDAO {

    private static final String BASE_SELECT =
            "SELECT d.*, m.nama AS nama_mustahik, m.kategori, pr.tahun "
            + "FROM distribusi d "
            + "JOIN mustahik m ON m.id_mustahik = d.id_mustahik "
            + "JOIN periode pr ON pr.id_periode = d.id_periode ";

    public List<Distribusi> findByPeriode(int idPeriode) throws SQLException {
        String sql = BASE_SELECT + "WHERE d.id_periode = ? ORDER BY d.tanggal, d.id_distribusi";
        List<Distribusi> result = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPeriode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    public Distribusi findById(int id) throws SQLException {
        String sql = BASE_SELECT + "WHERE d.id_distribusi = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Distribusi distribusi) throws SQLException {
        String sql = "INSERT INTO distribusi (id_mustahik, id_periode, tanggal, jumlah_beras, "
                + "jumlah_uang, keterangan) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, distribusi);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    distribusi.setIdDistribusi(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public void update(Distribusi distribusi) throws SQLException {
        String sql = "UPDATE distribusi SET id_mustahik = ?, id_periode = ?, tanggal = ?, "
                + "jumlah_beras = ?, jumlah_uang = ?, keterangan = ? WHERE id_distribusi = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            bind(ps, distribusi);
            ps.setInt(7, distribusi.getIdDistribusi());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM distribusi WHERE id_distribusi = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, Distribusi distribusi) throws SQLException {
        ps.setInt(1, distribusi.getIdMustahik());
        ps.setInt(2, distribusi.getIdPeriode());
        ps.setDate(3, distribusi.getTanggal());
        ps.setBigDecimal(4, distribusi.getJumlahBeras());
        ps.setBigDecimal(5, distribusi.getJumlahUang());
        ps.setString(6, distribusi.getKeterangan());
    }

    private Distribusi map(ResultSet rs) throws SQLException {
        Distribusi distribusi = new Distribusi();
        distribusi.setIdDistribusi(rs.getInt("id_distribusi"));
        distribusi.setIdMustahik(rs.getInt("id_mustahik"));
        distribusi.setIdPeriode(rs.getInt("id_periode"));
        distribusi.setTanggal(rs.getDate("tanggal"));
        BigDecimal beras = rs.getBigDecimal("jumlah_beras");
        BigDecimal uang = rs.getBigDecimal("jumlah_uang");
        distribusi.setJumlahBeras(beras);
        distribusi.setJumlahUang(uang);
        distribusi.setKeterangan(rs.getString("keterangan"));
        distribusi.setNamaMustahik(rs.getString("nama_mustahik"));
        distribusi.setKategori(rs.getString("kategori"));
        distribusi.setTahun(rs.getInt("tahun"));
        return distribusi;
    }
}
