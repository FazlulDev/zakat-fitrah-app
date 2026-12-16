package com.amilzakat.zakatfitrah.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representasi transaksi pembayaran zakat fitrah oleh seorang warga
 * untuk satu periode tertentu. Berkorespondensi dengan tabel `pembayaran`.
 *
 * Field di bagian "data tampilan" BUKAN kolom database — field tersebut
 * hanya diisi oleh DAO lewat query JOIN, supaya GUI (JTable) bisa langsung
 * menampilkan nama warga / blok / tahun tanpa query tambahan.
 */
public class Pembayaran {

    private int idPembayaran;
    private int idWarga;
    private int idPeriode;
    private LocalDate tanggal;
    private int jumlahJiwa;
    private MetodePembayaran metode;
    private BigDecimal jumlahBeras;
    private BigDecimal jumlahUang;
    private StatusPembayaran status;

    // ---- Data tampilan (hasil JOIN, tidak disimpan langsung oleh class ini) ----
    private String noRumah;
    private String blok;
    private String namaKepalaKeluarga;
    private int tahun;
    private int jumlahAnggota; // jumlah anggota keluarga terdaftar (untuk monitoring: terbayar / terdaftar)

    public Pembayaran() {
    }

    /** Constructor untuk transaksi baru (sebelum disimpan, id belum ada). */
    public Pembayaran(int idWarga, int idPeriode, LocalDate tanggal, int jumlahJiwa,
                       MetodePembayaran metode, BigDecimal jumlahBeras, BigDecimal jumlahUang,
                       StatusPembayaran status) {
        this.idWarga = idWarga;
        this.idPeriode = idPeriode;
        this.tanggal = tanggal;
        this.jumlahJiwa = jumlahJiwa;
        this.metode = metode;
        this.jumlahBeras = jumlahBeras;
        this.jumlahUang = jumlahUang;
        this.status = status;
    }

    /** Constructor lengkap, biasa dipakai saat membaca data dari database. */
    public Pembayaran(int idPembayaran, int idWarga, int idPeriode, LocalDate tanggal, int jumlahJiwa,
                       MetodePembayaran metode, BigDecimal jumlahBeras, BigDecimal jumlahUang,
                       StatusPembayaran status) {
        this.idPembayaran = idPembayaran;
        this.idWarga = idWarga;
        this.idPeriode = idPeriode;
        this.tanggal = tanggal;
        this.jumlahJiwa = jumlahJiwa;
        this.metode = metode;
        this.jumlahBeras = jumlahBeras;
        this.jumlahUang = jumlahUang;
        this.status = status;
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

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public int getJumlahJiwa() {
        return jumlahJiwa;
    }

    public void setJumlahJiwa(int jumlahJiwa) {
        this.jumlahJiwa = jumlahJiwa;
    }

    public MetodePembayaran getMetode() {
        return metode;
    }

    public void setMetode(MetodePembayaran metode) {
        this.metode = metode;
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

    public StatusPembayaran getStatus() {
        return status;
    }

    public void setStatus(StatusPembayaran status) {
        this.status = status;
    }

    public String getNoRumah() {
        return noRumah;
    }

    public void setNoRumah(String noRumah) {
        this.noRumah = noRumah;
    }

    public String getBlok() {
        return blok;
    }

    public void setBlok(String blok) {
        this.blok = blok;
    }

    public String getNamaKepalaKeluarga() {
        return namaKepalaKeluarga;
    }

    public int getJumlahAnggota() { return jumlahAnggota; }

    public void setJumlahAnggota(int jumlahAnggota) { this.jumlahAnggota = jumlahAnggota; }

    public void setNamaKepalaKeluarga(String namaKepalaKeluarga) {
        this.namaKepalaKeluarga = namaKepalaKeluarga;
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        this.tahun = tahun;
    }

    @Override
    public String toString() {
        return "Pembayaran[" + namaKepalaKeluarga + ", " + tahun + ", " + status + "]";
    }
}