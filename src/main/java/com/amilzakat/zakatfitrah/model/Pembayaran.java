package com.amilzakat.zakatfitrah.model;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * Catatan pembayaran zakat fitrah seorang warga pada satu periode.
 * Beberapa field hanya untuk tampilan (hasil JOIN), bukan kolom tabel pembayaran.
 */
public class Pembayaran {

    private int idPembayaran;
    private int idWarga;
    private int idPeriode;
    private Date tanggal;
    private int jumlahJiwa = 1;
    private String metode;
    private BigDecimal jumlahBeras = BigDecimal.ZERO;
    private BigDecimal jumlahUang = BigDecimal.ZERO;
    private String status = "Lunas";

    // Field tampilan (hasil JOIN)
    private String noRumah;
    private String namaKepalaKeluarga;
    private int tahun;

    public Pembayaran() {
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(int idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public int getIdWarga() {
        return idWarga;
    }

    public void setIdWarga(int idWarga) {
        this.idWarga = idWarga;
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

    public int getJumlahJiwa() {
        return jumlahJiwa;
    }

    public void setJumlahJiwa(int jumlahJiwa) {
        this.jumlahJiwa = jumlahJiwa;
    }

    public String getMetode() {
        return metode;
    }

    public void setMetode(String metode) {
        this.metode = metode;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNoRumah() {
        return noRumah;
    }

    public void setNoRumah(String noRumah) {
        this.noRumah = noRumah;
    }

    public String getNamaKepalaKeluarga() {
        return namaKepalaKeluarga;
    }

    public void setNamaKepalaKeluarga(String namaKepalaKeluarga) {
        this.namaKepalaKeluarga = namaKepalaKeluarga;
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        this.tahun = tahun;
    }
}
