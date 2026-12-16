package com.amilzakat.zakatfitrah.dao;

import com.amilzakat.zakatfitrah.model.KategoriMustahik;
import com.amilzakat.zakatfitrah.model.Mustahik;
import com.amilzakat.zakatfitrah.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel `mustahik`.
 * Implementasi F05 - Kelola Data Mustahik.
 *
 * id_warga bersifat opsional (boleh NULL) -- diisi kalau mustahik dipilih
 * dari data warga yang sudah ada, kosong kalau input manual.
 */
public class MustahikDAO {

    /** Cek apakah nama sudah dipakai mustahik lain (tanpa membedakan huruf besar/kecil & spasi pinggir). */
    public boolean namaSudahAda(String nama, int kecualiIdMustahik) throws SQLException {
        String sql = "SELECT COUNT(*) FROM mustahik WHERE LOWER(TRIM(nama)) = LOWER(TRIM(?)) AND id_mustahik <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setInt(2, kecualiIdMustahik);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void pastikanNamaUnik(String nama, int kecualiId) throws SQLException {
        if (namaSudahAda(nama, kecualiId)) {
            throw new SQLException("Mustahik dengan nama \"" + nama.trim() + "\" sudah ada. Nama tidak boleh ganda.");
        }
    }

    public int tambah(Mustahik m) throws SQLException {
        pastikanNamaUnik(m.getNama(), 0);
        String sql = "INSERT INTO mustahik (id_warga, nama, alamat, kategori) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (m.getIdWarga() != null) {
                ps.setInt(1, m.getIdWarga());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, m.getNama());
            ps.setString(3, m.getAlamat());
            ps.setString(4, m.getKategori().getLabel());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean ubah(Mustahik m) throws SQLException {
        pastikanNamaUnik(m.getNama(), m.getIdMustahik());
        String sql = "UPDATE mustahik SET id_warga=?, nama=?, alamat=?, kategori=? WHERE id_mustahik=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (m.getIdWarga() != null) {
                ps.setInt(1, m.getIdWarga());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, m.getNama());
            ps.setString(3, m.getAlamat());
            ps.setString(4, m.getKategori().getLabel());
            ps.setInt(5, m.getIdMustahik());
            return ps.executeUpdate() > 0;
        }
    }

    /** Menghapus mustahik. Catatan: ON DELETE CASCADE akan menghapus juga riwayat distribusinya. */
    public boolean hapus(int idMustahik) throws SQLException {
        String sql = "DELETE FROM mustahik WHERE id_mustahik=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMustahik);
            return ps.executeUpdate() > 0;
        }
    }

    public Mustahik cariById(int idMustahik) throws SQLException {
        String sql = "SELECT * FROM mustahik WHERE id_mustahik=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMustahik);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Mustahik> semua() throws SQLException {
        List<Mustahik> list = new ArrayList<>();
        String sql = "SELECT * FROM mustahik ORDER BY nama";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Mencari mustahik berdasarkan nama. */
    public List<Mustahik> cari(String keyword) throws SQLException {
        List<Mustahik> list = new ArrayList<>();
        String sql = "SELECT * FROM mustahik WHERE nama LIKE ? ORDER BY nama";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Mustahik mapRow(ResultSet rs) throws SQLException {
        // Kolom id_warga bisa belum ada pada database lama -> anggap tidak tertaut.
        Integer idWarga = null;
        try {
            int raw = rs.getInt("id_warga");
            idWarga = rs.wasNull() ? null : raw;
        } catch (SQLException e) {
            idWarga = null;
        }

        int id = rs.getInt("id_mustahik");
        String label = rs.getString("kategori");
        KategoriMustahik kategori;
        try {
            kategori = KategoriMustahik.fromLabel(label == null ? "" : label.trim());
        } catch (IllegalArgumentException e) {
            throw new SQLException("Kategori mustahik tidak dikenal di database: '" + label
                    + "' (id_mustahik " + id + "). Gunakan: Fakir, Miskin, Amil, Muallaf, Riqab, Gharim, Fisabilillah, Ibnu Sabil.");
        }

        return new Mustahik(id, idWarga, rs.getString("nama"), rs.getString("alamat"), kategori);
    }
}
