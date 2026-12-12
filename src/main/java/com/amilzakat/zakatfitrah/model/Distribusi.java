package com.amilzakat.zakatfitrah.model;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * Penyaluran zakat fitrah kepada seorang mustahik pada satu periode.
 * Beberapa field hanya untuk tampilan (hasil JOIN).
 */
public class Distribusi {

    private int idDistribusi;
    private int idMustahik;
    private int idPeriode;
    private Date tanggal;
    private BigDecimal jumlahBeras = BigDecimal.ZERO;
    private BigDecimal jumlahUang = BigDecimal.ZERO;
    private String keterangan;

    // Field tampilan (hasil JOIN)
    private String namaMustahik;
    private String kategori;
    private int tahun;

    public Distribusi() {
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

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }

    public BigDecimal getJumlahBeras() {
        return jumlahBeras;
    }

    public void setJumlahBeras(BigDecimal jumlahBeras) {
        this.jumlahBeras = jumlahBeras == null ? BigDecimal.ZERO : jumlahBeras;
    }

    public BigDecimal getJumlahUang() {
        return jumlahUang;
    }

    public void setJumlahUang(BigDecimal jumlahUang) {
        this.jumlahUang = jumlahUang == null ? BigDecimal.ZERO : jumlahUang;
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

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        this.tahun = tahun;
    }
}
