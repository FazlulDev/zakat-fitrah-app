package com.amilzakat.zakatfitrah.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representasi transaksi penyaluran (distribusi) zakat kepada seorang
 * mustahik pada periode tertentu. Berkorespondensi dengan tabel `distribusi`.
 *
 * Field di bagian "data tampilan" BUKAN kolom database — diisi oleh DAO
 * lewat query JOIN, supaya GUI (JTable) bisa langsung menampilkan nama
 * mustahik / kategori / tahun tanpa query tambahan.
 */
public class Distribusi {

    private int idDistribusi;
    private int idMustahik;
    private int idPeriode;
    private LocalDate tanggal;
    private BigDecimal jumlahBeras;
    private BigDecimal jumlahUang;
    private String keterangan;

    // ---- Data tampilan (hasil JOIN, tidak disimpan langsung oleh class ini) ----
    private String namaMustahik;
    private KategoriMustahik kategoriMustahik;
    private int tahun;

    public Distribusi() {
    }

    /** Constructor untuk transaksi baru (sebelum disimpan, id belum ada). */
    public Distribusi(int idMustahik, int idPeriode, LocalDate tanggal,
                       BigDecimal jumlahBeras, BigDecimal jumlahUang, String keterangan) {
        this.idMustahik = idMustahik;
        this.idPeriode = idPeriode;
        this.tanggal = tanggal;
        this.jumlahBeras = jumlahBeras;
        this.jumlahUang = jumlahUang;
        this.keterangan = keterangan;
    }

    /** Constructor lengkap, biasa dipakai saat membaca data dari database. */
    public Distribusi(int idDistribusi, int idMustahik, int idPeriode, LocalDate tanggal,
                       BigDecimal jumlahBeras, BigDecimal jumlahUang, String keterangan) {
        this.idDistribusi = idDistribusi;
        this.idMustahik = idMustahik;
        this.idPeriode = idPeriode;
        this.tanggal = tanggal;
        this.jumlahBeras = jumlahBeras;
        this.jumlahUang = jumlahUang;
        this.keterangan = keterangan;
    }

    public int getIdDistribusi() {
        return idDistribusi;
    }

    public void setIdDistribusi(int idDistribusi) {
        this.idDistribusi = idDistribusi;
    }

    public int getIdMustahik() {
        return idMustahik;
    }

    public void setIdMustahik(int idMustahik) {
        this.idMustahik = idMustahik;
    }

    public int getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode(int idPeriode) {
        this.idPeriode = idPeriode;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public BigDecimal getJumlahBeras() {
        return jumlahBeras;
    }

    public void setJumlahBeras(BigDecimal jumlahBeras) {
        this.jumlahBeras = jumlahBeras;
    }

    public BigDecimal getJumlahUang() {
        return jumlahUang;
    }

    public void setJumlahUang(BigDecimal jumlahUang) {
        this.jumlahUang = jumlahUang;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public String getNamaMustahik() {
        return namaMustahik;
    }

    public void setNamaMustahik(String namaMustahik) {
        this.namaMustahik = namaMustahik;
    }

    public KategoriMustahik getKategoriMustahik() {
        return kategoriMustahik;
    }

    public void setKategoriMustahik(KategoriMustahik kategoriMustahik) {
        this.kategoriMustahik = kategoriMustahik;
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        this.tahun = tahun;
    }

    @Override
    public String toString() {
        return "Distribusi[" + namaMustahik + ", " + tahun + ", Rp" + jumlahUang + "]";
    }
}
