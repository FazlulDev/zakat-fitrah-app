package com.amilzakat.zakatfitrah.dao;

import com.amilzakat.zakatfitrah.model.Pembayaran;
import com.amilzakat.zakatfitrah.util.AppConstants;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel pembayaran, termasuk monitoring warga yang belum membayar.
 */
public class PembayaranDAO {

    private static final String BASE_SELECT =
            "SELECT p.*, w.no_rumah, w.nama_kepala_keluarga, pr.tahun "
            + "FROM pembayaran p "
            + "JOIN warga w ON w.id_warga = p.id_warga "
            + "JOIN periode pr ON pr.id_periode = p.id_periode ";

    public List<Pembayaran> findByPeriode(int idPeriode, String keyword) throws SQLException {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        String sql = BASE_SELECT + "WHERE p.id_periode = ?"
                + (hasKeyword ? " AND (w.nama_kepala_keluarga LIKE ? OR w.no_rumah LIKE ?)" : "")
                + " ORDER BY w.no_rumah";
        List<Pembayaran> result = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPeriode);
            if (hasKeyword) {
                String like = "%" + keyword.trim() + "%";
                ps.setString(2, like);
                ps.setString(3, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    /**
     * Daftar warga yang belum memiliki catatan pembayaran pada periode tertentu.
     * Baris hasil diberi idPembayaran = 0 dan status "Belum Bayar".
     */
    public List<Pembayaran> monitoring(int idPeriode, String keyword) throws SQLException {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        String sql = "SELECT w.id_warga, w.no_rumah, w.nama_kepala_keluarga, w.jumlah_anggota, pr.tahun "
                + "FROM warga w "
                + "CROSS JOIN periode pr "
                + "LEFT JOIN pembayaran p ON p.id_warga = w.id_warga AND p.id_periode = pr.id_periode "
                + "WHERE pr.id_periode = ? AND p.id_pembayaran IS NULL"
                + (hasKeyword ? " AND (w.nama_kepala_keluarga LIKE ? OR w.no_rumah LIKE ?)" : "")
                + " ORDER BY w.no_rumah";
        List<Pembayaran> result = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPeriode);
            if (hasKeyword) {
                String like = "%" + keyword.trim() + "%";
                ps.setString(2, like);
                ps.setString(3, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pembayaran p = new Pembayaran();
                    p.setIdPembayaran(0);
                    p.setIdWarga(rs.getInt("id_warga"));
                    p.setIdPeriode(idPeriode);
                    p.setNoRumah(rs.getString("no_rumah"));
                    p.setNamaKepalaKeluarga(rs.getString("nama_kepala_keluarga"));
                    p.setTahun(rs.getInt("tahun"));
                    p.setJumlahJiwa(rs.getInt("jumlah_anggota"));
                    p.setMetode("");
                    p.setStatus(AppConstants.STATUS_BELUM_BAYAR);
                    result.add(p);
                }
            }
        }
        return result;
    }

    public Pembayaran findById(int id) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.id_pembayaran = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Pembayaran pembayaran) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_warga, id_periode, tanggal, jumlah_jiwa, metode, "
                + "jumlah_beras, jumlah_uang, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, pembayaran);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    pembayaran.setIdPembayaran(id);
                    return id;
                }
            }
        }
        return 0;
    }

    public void update(Pembayaran pembayaran) throws SQLException {
        String sql = "UPDATE pembayaran SET id_warga = ?, id_periode = ?, tanggal = ?, jumlah_jiwa = ?, "
                + "metode = ?, jumlah_beras = ?, jumlah_uang = ?, status = ? WHERE id_pembayaran = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            bind(ps, pembayaran);
            ps.setInt(9, pembayaran.getIdPembayaran());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public boolean exists(int idWarga, int idPeriode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pembayaran "
                + "WHERE id_warga = ? AND id_periode = ? AND id_pembayaran <> ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idWarga);
            ps.setInt(2, idPeriode);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void bind(PreparedStatement ps, Pembayaran pembayaran) throws SQLException {
        ps.setInt(1, pembayaran.getIdWarga());
        ps.setInt(2, pembayaran.getIdPeriode());
        ps.setDate(3, pembayaran.getTanggal());
        ps.setInt(4, pembayaran.getJumlahJiwa());
        ps.setString(5, pembayaran.getMetode());
        ps.setBigDecimal(6, pembayaran.getJumlahBeras());
        ps.setBigDecimal(7, pembayaran.getJumlahUang());
        ps.setString(8, pembayaran.getStatus());
    }

    private Pembayaran map(ResultSet rs) throws SQLException {
        Pembayaran pembayaran = new Pembayaran();
        pembayaran.setIdPembayaran(rs.getInt("id_pembayaran"));
        pembayaran.setIdWarga(rs.getInt("id_warga"));
        pembayaran.setIdPeriode(rs.getInt("id_periode"));
        pembayaran.setTanggal(rs.getDate("tanggal"));
        pembayaran.setJumlahJiwa(rs.getInt("jumlah_jiwa"));
        pembayaran.setMetode(rs.getString("metode"));
        BigDecimal beras = rs.getBigDecimal("jumlah_beras");
        BigDecimal uang = rs.getBigDecimal("jumlah_uang");
        pembayaran.setJumlahBeras(beras);
        pembayaran.setJumlahUang(uang);
        pembayaran.setStatus(rs.getString("status"));
        pembayaran.setNoRumah(rs.getString("no_rumah"));
        pembayaran.setNamaKepalaKeluarga(rs.getString("nama_kepala_keluarga"));
        pembayaran.setTahun(rs.getInt("tahun"));
        return pembayaran;
    }
}
