package com.amilzakat.zakatfitrah.dao;

import com.amilzakat.zakatfitrah.model.MetodePembayaran;
import com.amilzakat.zakatfitrah.model.Pembayaran;
import com.amilzakat.zakatfitrah.model.StatusPembayaran;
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
 * Data Access Object untuk tabel `pembayaran`.
 * Implementasi F03 - Pencatatan Pembayaran Zakat dan F04 - Monitoring Status Pembayaran.
 *
 * Catatan desain (diperbarui):
 * - Maksimal SATU baris pembayaran per warga per periode (constraint UNIQUE
 *   di database). Kalau warga membayar lagi (misal tambahan jiwa) pada
 *   periode yang sama, baris yang sudah ada DIPERBARUI (diakumulasi) --
 *   BUKAN membuat baris baru.
 * - Status TIDAK diset manual. Selalu dihitung otomatis dengan
 *   membandingkan total jumlah_jiwa yang sudah dibayar terhadap jumlah
 *   anggota keluarga yang terdaftar (dikirim sebagai parameter dari
 *   pemanggil, karena data itu berasal dari tabel `warga`):
 *     - jumlah_jiwa terbayar == 0                           -> BELUM_BAYAR
 *     - 0 < jumlah_jiwa terbayar < jumlah anggota terdaftar  -> BELUM_LUNAS
 *     - jumlah_jiwa terbayar >= jumlah anggota terdaftar     -> LUNAS
 * - Status "Belum Bayar" tidak pernah tersimpan sebagai baris fisik --
 *   disimpulkan dari TIDAK ADANYA baris pembayaran (lihat monitoring()).
 */
public class PembayaranDAO {

    /**
     * Mencatat pembayaran. Kalau warga ini BELUM punya baris pembayaran pada
     * periode tersebut, akan dibuat baris baru. Kalau SUDAH ada, jumlah jiwa,
     * beras, dan uang pada pembayaranBaru akan DITAMBAHKAN (diakumulasi) ke
     * baris yang sudah ada -- bukan menimpa/menggantikan.
     *
     * Status akhir dihitung otomatis berdasarkan total jumlah_jiwa setelah
     * akumulasi, dibandingkan dengan jumlahAnggotaTerdaftar.
     *
     * @param pembayaranBaru         data pembayaran KALI INI (nilai tambahan, bukan total)
     * @param jumlahAnggotaTerdaftar jumlah anggota keluarga warga ybs (dari tabel warga)
     * @return id_pembayaran baris yang dibuat/diperbarui
     */
    public int catatPembayaran(Pembayaran pembayaranBaru, int jumlahAnggotaTerdaftar) throws SQLException {
        Pembayaran existing = cariByWargaDanPeriode(pembayaranBaru.getIdWarga(), pembayaranBaru.getIdPeriode());

        if (existing == null) {
            StatusPembayaran status = hitungStatus(pembayaranBaru.getJumlahJiwa(), jumlahAnggotaTerdaftar);
            return insertBaru(pembayaranBaru, status);
        } else {
            int totalJiwa = existing.getJumlahJiwa() + pembayaranBaru.getJumlahJiwa();
            BigDecimal totalBeras = nonNull(existing.getJumlahBeras()).add(nonNull(pembayaranBaru.getJumlahBeras()));
            BigDecimal totalUang  = nonNull(existing.getJumlahUang()).add(nonNull(pembayaranBaru.getJumlahUang()));
            MetodePembayaran metodeGabungan = gabungkanMetode(existing.getMetode(), pembayaranBaru.getMetode());
            StatusPembayaran status = hitungStatus(totalJiwa, jumlahAnggotaTerdaftar);

            updateAkumulasi(existing.getIdPembayaran(), pembayaranBaru.getTanggal(),
                    totalJiwa, metodeGabungan, totalBeras, totalUang, status);
            return existing.getIdPembayaran();
        }
    }

    /** Menghitung status otomatis berdasarkan perbandingan jiwa terbayar vs jiwa terdaftar. */
    private StatusPembayaran hitungStatus(int jumlahJiwaTerbayar, int jumlahAnggotaTerdaftar) {
        if (jumlahJiwaTerbayar <= 0) {
            return StatusPembayaran.BELUM_BAYAR;
        } else if (jumlahJiwaTerbayar < jumlahAnggotaTerdaftar) {
            return StatusPembayaran.BELUM_LUNAS;
        } else {
            return StatusPembayaran.LUNAS;
        }
    }

    /** Kalau metode pembayaran lama & baru berbeda, otomatis jadi "Beras dan Uang". */
    private MetodePembayaran gabungkanMetode(MetodePembayaran lama, MetodePembayaran baru) {
        if (lama == baru) return lama;
        return MetodePembayaran.BERAS_DAN_UANG;
    }

    private BigDecimal nonNull(BigDecimal nilai) {
        return nilai != null ? nilai : BigDecimal.ZERO;
    }

    private int insertBaru(Pembayaran p, StatusPembayaran status) throws SQLException {
        String sql = "INSERT INTO pembayaran "
                + "(id_warga, id_periode, tanggal, jumlah_jiwa, metode, jumlah_beras, jumlah_uang, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, p.getIdWarga());
            ps.setInt(2, p.getIdPeriode());
            ps.setDate(3, Date.valueOf(p.getTanggal()));
            ps.setInt(4, p.getJumlahJiwa());
            ps.setString(5, p.getMetode().getLabel());
            ps.setBigDecimal(6, nonNull(p.getJumlahBeras()));
            ps.setBigDecimal(7, nonNull(p.getJumlahUang()));
            ps.setString(8, status.getLabel());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    private void updateAkumulasi(int idPembayaran, java.time.LocalDate tanggalTerbaru,
                                  int totalJiwa, MetodePembayaran metode,
                                  BigDecimal totalBeras, BigDecimal totalUang,
                                  StatusPembayaran status) throws SQLException {
        String sql = "UPDATE pembayaran SET tanggal=?, jumlah_jiwa=?, metode=?, jumlah_beras=?, jumlah_uang=?, status=? "
                + "WHERE id_pembayaran=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tanggalTerbaru));
            ps.setInt(2, totalJiwa);
            ps.setString(3, metode.getLabel());
            ps.setBigDecimal(4, totalBeras);
            ps.setBigDecimal(5, totalUang);
            ps.setString(6, status.getLabel());
            ps.setInt(7, idPembayaran);
            ps.executeUpdate();
        }
    }

    /**
     * Mengoreksi/mengubah detail pembayaran yang sudah tercatat secara langsung
     * (bukan akumulasi -- ini menimpa nilai lama sepenuhnya). Dipakai kalau amil
     * perlu koreksi data yang salah input, bukan untuk mencatat pembayaran baru.
     * Status dihitung ulang otomatis berdasarkan jumlahAnggotaTerdaftar.
     */
    public boolean ubah(Pembayaran p, int jumlahAnggotaTerdaftar) throws SQLException {
        StatusPembayaran status = hitungStatus(p.getJumlahJiwa(), jumlahAnggotaTerdaftar);
        String sql = "UPDATE pembayaran SET tanggal=?, jumlah_jiwa=?, metode=?, jumlah_beras=?, jumlah_uang=?, status=? "
                + "WHERE id_pembayaran=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(p.getTanggal()));
            ps.setInt(2, p.getJumlahJiwa());
            ps.setString(3, p.getMetode().getLabel());
            ps.setBigDecimal(4, nonNull(p.getJumlahBeras()));
            ps.setBigDecimal(5, nonNull(p.getJumlahUang()));
            ps.setString(6, status.getLabel());
            ps.setInt(7, p.getIdPembayaran());
            return ps.executeUpdate() > 0;
        }
    }

    /** Menghapus catatan pembayaran (mengembalikan warga ke status "Belum Bayar"). */
    public boolean hapus(int idPembayaran) throws SQLException {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }

    /** Mengecek apakah seorang warga sudah membayar (sebagian/penuh) pada periode tertentu. Null jika belum sama sekali. */
    public Pembayaran cariByWargaDanPeriode(int idWarga, int idPeriode) throws SQLException {
        String sql = "SELECT p.*, w.no_rumah, w.blok, w.nama_kepala_keluarga, pr.tahun "
                + "FROM pembayaran p "
                + "JOIN warga w ON w.id_warga = p.id_warga "
                + "JOIN periode pr ON pr.id_periode = p.id_periode "
                + "WHERE p.id_warga=? AND p.id_periode=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idWarga);
            ps.setInt(2, idPeriode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowLengkap(rs);
                }
            }
        }
        return null;
    }

    /**
     * F04 - Monitoring status pembayaran seluruh warga pada satu periode.
     * Mengembalikan SATU baris untuk SETIAP warga (bukan hanya yang sudah bayar):
     * jika warga belum membayar sama sekali, status akan otomatis menjadi
     * BELUM_BAYAR dan idPembayaran = 0. Kalau sudah bayar sebagian, status
     * yang tersimpan di database (BELUM_LUNAS/LUNAS) akan ditampilkan apa adanya.
     *
     * @param idPeriode periode zakat yang ingin dipantau
     * @param keyword   filter pencarian nama/no rumah; null atau "" untuk semua warga
     */
    public List<Pembayaran> monitoring(int idPeriode, String keyword) throws SQLException {
        List<Pembayaran> list = new ArrayList<>();
        String sql = "SELECT w.id_warga, w.no_rumah, w.blok, w.nama_kepala_keluarga, w.jumlah_anggota, "
                + "pr.tahun, "
                + "p.id_pembayaran, p.tanggal, p.jumlah_jiwa, p.metode, p.jumlah_beras, p.jumlah_uang, p.status "
                + "FROM warga w "
                + "JOIN periode pr ON pr.id_periode = ? "
                + "LEFT JOIN pembayaran p ON p.id_warga = w.id_warga AND p.id_periode = pr.id_periode "
                + "WHERE w.nama_kepala_keluarga LIKE ? OR w.no_rumah LIKE ? "
                + "ORDER BY w.blok, w.no_rumah";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + (keyword == null ? "" : keyword) + "%";
            ps.setInt(1, idPeriode);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowMonitoring(rs, idPeriode));
                }
            }
        }
        return list;
    }

    /** Map baris hasil JOIN penuh (dipakai oleh cariByWargaDanPeriode — pasti ada datanya). */
    private Pembayaran mapRowLengkap(ResultSet rs) throws SQLException {
        Pembayaran p = new Pembayaran(
                rs.getInt("id_pembayaran"),
                rs.getInt("id_warga"),
                rs.getInt("id_periode"),
                rs.getDate("tanggal").toLocalDate(),
                rs.getInt("jumlah_jiwa"),
                MetodePembayaran.fromLabel(rs.getString("metode")),
                rs.getBigDecimal("jumlah_beras"),
                rs.getBigDecimal("jumlah_uang"),
                StatusPembayaran.fromLabel(rs.getString("status"))
        );
        p.setNoRumah(rs.getString("no_rumah"));
        p.setBlok(rs.getString("blok"));
        p.setNamaKepalaKeluarga(rs.getString("nama_kepala_keluarga"));
        p.setTahun(rs.getInt("tahun"));
        return p;
    }

    /**
     * Map baris hasil LEFT JOIN untuk monitoring — kolom dari tabel `pembayaran`
     * bisa jadi NULL jika warga belum membayar sama sekali.
     */
    private Pembayaran mapRowMonitoring(ResultSet rs, int idPeriode) throws SQLException {
        Pembayaran p = new Pembayaran();
        p.setIdWarga(rs.getInt("id_warga"));
        p.setIdPeriode(idPeriode);
        p.setNoRumah(rs.getString("no_rumah"));
        p.setBlok(rs.getString("blok"));
        p.setNamaKepalaKeluarga(rs.getString("nama_kepala_keluarga"));
        p.setTahun(rs.getInt("tahun"));
        p.setJumlahAnggota(rs.getInt("jumlah_anggota"));

        int idPembayaran = rs.getInt("id_pembayaran");
        boolean sudahBayar = !rs.wasNull();

        if (sudahBayar) {
            p.setIdPembayaran(idPembayaran);
            p.setTanggal(rs.getDate("tanggal").toLocalDate());
            p.setJumlahJiwa(rs.getInt("jumlah_jiwa"));
            p.setMetode(MetodePembayaran.fromLabel(rs.getString("metode")));
            p.setJumlahBeras(rs.getBigDecimal("jumlah_beras"));
            p.setJumlahUang(rs.getBigDecimal("jumlah_uang"));
            p.setStatus(StatusPembayaran.fromLabel(rs.getString("status")));
        } else {
            // Warga belum membayar sama sekali pada periode ini.
            p.setIdPembayaran(0);
            p.setJumlahJiwa(0);
            p.setJumlahBeras(BigDecimal.ZERO);
            p.setJumlahUang(BigDecimal.ZERO);
            p.setStatus(StatusPembayaran.BELUM_BAYAR);
        }
        return p;
    }
}