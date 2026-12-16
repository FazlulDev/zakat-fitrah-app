package com.amilzakat.zakatfitrah.dao;

import com.amilzakat.zakatfitrah.model.Distribusi;
import com.amilzakat.zakatfitrah.model.KategoriMustahik;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel `distribusi`.
 * Implementasi F06 - Distribusi Zakat dan F08 - Laporan Distribusi.
 */
public class DistribusiDAO {

    /** Apakah mustahik ini sudah tercatat menerima distribusi pada periode tersebut. */
    public boolean sudahMenerima(int idMustahik, int idPeriode) throws SQLException {
        String sql = "SELECT COUNT(*) FROM distribusi WHERE id_mustahik = ? AND id_periode = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMustahik);
            ps.setInt(2, idPeriode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int tambah(Distribusi d) throws SQLException {
        if (sudahMenerima(d.getIdMustahik(), d.getIdPeriode())) {
            throw new SQLException("Mustahik ini sudah tercatat menerima distribusi pada periode tersebut. Nama tidak boleh ganda.");
        }
        String sql = "INSERT INTO distribusi (id_mustahik, id_periode, tanggal, jumlah_beras, jumlah_uang, keterangan) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getIdMustahik());
            ps.setInt(2, d.getIdPeriode());
            ps.setDate(3, Date.valueOf(d.getTanggal()));
            ps.setBigDecimal(4, d.getJumlahBeras() != null ? d.getJumlahBeras() : BigDecimal.ZERO);
            ps.setBigDecimal(5, d.getJumlahUang() != null ? d.getJumlahUang() : BigDecimal.ZERO);
            ps.setString(6, d.getKeterangan());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean ubah(Distribusi d) throws SQLException {
        String sql = "UPDATE distribusi SET id_mustahik=?, id_periode=?, tanggal=?, jumlah_beras=?, jumlah_uang=?, keterangan=? "
                + "WHERE id_distribusi=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getIdMustahik());
            ps.setInt(2, d.getIdPeriode());
            ps.setDate(3, Date.valueOf(d.getTanggal()));
            ps.setBigDecimal(4, d.getJumlahBeras() != null ? d.getJumlahBeras() : BigDecimal.ZERO);
            ps.setBigDecimal(5, d.getJumlahUang() != null ? d.getJumlahUang() : BigDecimal.ZERO);
            ps.setString(6, d.getKeterangan());
            ps.setInt(7, d.getIdDistribusi());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(int idDistribusi) throws SQLException {
        String sql = "DELETE FROM distribusi WHERE id_distribusi=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDistribusi);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * F08 - Mengambil seluruh riwayat distribusi pada satu periode, lengkap
     * dengan nama & kategori mustahik (hasil JOIN) untuk ditampilkan di laporan.
     */
    public List<Distribusi> semuaByPeriode(int idPeriode) throws SQLException {
        List<Distribusi> list = new ArrayList<>();
        String sql = "SELECT d.*, m.nama AS nama_mustahik, m.kategori, pr.tahun "
                + "FROM distribusi d "
                + "JOIN mustahik m ON m.id_mustahik = d.id_mustahik "
                + "JOIN periode pr ON pr.id_periode = d.id_periode "
                + "WHERE d.id_periode = ? "
                + "ORDER BY d.tanggal DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeriode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Mengambil seluruh riwayat distribusi dari semua periode (lengkap dengan info mustahik). */
    public List<Distribusi> semua() throws SQLException {
        List<Distribusi> list = new ArrayList<>();
        String sql = "SELECT d.*, m.nama AS nama_mustahik, m.kategori, pr.tahun "
                + "FROM distribusi d "
                + "JOIN mustahik m ON m.id_mustahik = d.id_mustahik "
                + "JOIN periode pr ON pr.id_periode = d.id_periode "
                + "ORDER BY d.tanggal DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Distribusi mapRow(ResultSet rs) throws SQLException {
        Distribusi d = new Distribusi(
                rs.getInt("id_distribusi"),
                rs.getInt("id_mustahik"),
                rs.getInt("id_periode"),
                rs.getDate("tanggal").toLocalDate(),
                rs.getBigDecimal("jumlah_beras"),
                rs.getBigDecimal("jumlah_uang"),
                rs.getString("keterangan")
        );
        d.setNamaMustahik(rs.getString("nama_mustahik"));
        d.setKategoriMustahik(KategoriMustahik.fromLabel(rs.getString("kategori")));
        d.setTahun(rs.getInt("tahun"));
        return d;
    }
}
