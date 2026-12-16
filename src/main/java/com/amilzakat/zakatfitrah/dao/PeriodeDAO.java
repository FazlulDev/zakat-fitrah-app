package com.amilzakat.zakatfitrah.dao;

import com.amilzakat.zakatfitrah.model.Periode;
import com.amilzakat.zakatfitrah.model.StatusPeriode;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel `periode`.
 * Implementasi F02 - Kelola Periode Zakat.
 *
 * Aturan bisnis: hanya satu periode yang boleh berstatus "Aktif" pada satu waktu.
 * DAO ini menjaga aturan tersebut otomatis setiap kali ada periode yang diaktifkan.
 */
public class PeriodeDAO {

    public int tambah(Periode periode) throws SQLException {
        if (periode.getStatus() == StatusPeriode.AKTIF) {
            nonaktifkanSemua();
        }
        String sql = "INSERT INTO periode (tahun, status) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, periode.getTahun());
            ps.setString(2, periode.getStatus().getLabel());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean ubah(Periode periode) throws SQLException {
        if (periode.getStatus() == StatusPeriode.AKTIF) {
            nonaktifkanSemua();
        }
        String sql = "UPDATE periode SET tahun=?, status=? WHERE id_periode=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, periode.getTahun());
            ps.setString(2, periode.getStatus().getLabel());
            ps.setInt(3, periode.getIdPeriode());
            return ps.executeUpdate() > 0;
        }
    }

    /** Menjadikan satu periode sebagai periode aktif; otomatis menonaktifkan periode lainnya. */
    public boolean jadikanAktif(int idPeriode) throws SQLException {
        nonaktifkanSemua();
        String sql = "UPDATE periode SET status='Aktif' WHERE id_periode=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeriode);
            return ps.executeUpdate() > 0;
        }
    }

    private void nonaktifkanSemua() throws SQLException {
        String sql = "UPDATE periode SET status='Tidak Aktif'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    /**
     * Menghapus periode. Catatan: karena ON DELETE CASCADE, seluruh riwayat
     * pembayaran & distribusi pada periode ini juga akan terhapus.
     */
    public boolean hapus(int idPeriode) throws SQLException {
        String sql = "DELETE FROM periode WHERE id_periode=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeriode);
            return ps.executeUpdate() > 0;
        }
    }

    /** Mengambil periode yang sedang aktif, atau null jika belum ada yang diaktifkan. */
    public Periode cariAktif() throws SQLException {
        String sql = "SELECT * FROM periode WHERE status='Aktif' LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapRow(rs);
            }
        }
        return null;
    }

    public Periode cariById(int idPeriode) throws SQLException {
        String sql = "SELECT * FROM periode WHERE id_periode=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeriode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /** Mengambil seluruh periode, diurutkan dari tahun terbaru. */
    public List<Periode> semua() throws SQLException {
        List<Periode> list = new ArrayList<>();
        String sql = "SELECT * FROM periode ORDER BY tahun DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Periode mapRow(ResultSet rs) throws SQLException {
        return new Periode(
                rs.getInt("id_periode"),
                rs.getInt("tahun"),
                StatusPeriode.fromLabel(rs.getString("status"))
        );
    }
}
