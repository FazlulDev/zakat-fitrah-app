package com.amilzakat.zakatfitrah.model;

import java.sql.Timestamp;

/**
 * Representasi data warga (kepala keluarga) yang terdaftar.
 * Berkorespondensi dengan tabel `warga`.
 *
 * Catatan: 'alamat' TIDAK diinput manual -- dihitung otomatis dari
 * blok + no. rumah lewat method hitungAlamat(). WargaDAO memanggil
 * method ini sebelum menyimpan, jadi kolom 'alamat' di database selalu
 * konsisten dengan blok & no. rumah terbaru.
 */
public class Warga {

    /** Nama komplek, tetap untuk seluruh warga di aplikasi ini. */
    public static final String NAMA_KOMPLEK = ""; // isi jika ingin nama komplek ikut di alamat

    /** Daftar blok yang tersedia, dipakai untuk mengisi dropdown di form. */
    public static final String[] DAFTAR_BLOK = {"A", "B", "C"};

    private int idWarga;
    private String noRumah;
    private String blok;
    private String namaKepalaKeluarga;
    private int jumlahAnggota;
    private String alamat;
    private String noHp;
    private Timestamp createdAt;

    public Warga() {
    }

    /** Constructor untuk data baru (id belum ada, akan di-generate database). */
    public Warga(String noRumah, String blok, String namaKepalaKeluarga, int jumlahAnggota, String noHp) {
        this.noRumah = noRumah;
        this.blok = blok;
        this.namaKepalaKeluarga = namaKepalaKeluarga;
        this.jumlahAnggota = jumlahAnggota;
        this.noHp = noHp;
        this.alamat = hitungAlamat();
    }

    /** Constructor lengkap, biasa dipakai saat membaca data dari database. */
    public Warga(int idWarga, String noRumah, String blok, String namaKepalaKeluarga, int jumlahAnggota,
                 String alamat, String noHp, Timestamp createdAt) {
        this.idWarga = idWarga;
        this.noRumah = noRumah;
        this.blok = blok;
        this.namaKepalaKeluarga = namaKepalaKeluarga;
        this.jumlahAnggota = jumlahAnggota;
        this.alamat = alamat;
        this.noHp = noHp;
        this.createdAt = createdAt;
    }

    /** Menghitung ulang alamat dari blok + no. rumah. Format: "Blok X - No. Y" */
    public String hitungAlamat() {
        return (NAMA_KOMPLEK.isEmpty() ? "" : NAMA_KOMPLEK + " - ") + "Blok " + blok + " - No. " + noRumah;
    }

    public int getIdWarga() {
        return idWarga;
    }

    public void setIdWarga(int idWarga) {
        this.idWarga = idWarga;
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

    public void setNamaKepalaKeluarga(String namaKepalaKeluarga) {
        this.namaKepalaKeluarga = namaKepalaKeluarga;
    }

    public int getJumlahAnggota() {
        return jumlahAnggota;
    }

    public void setJumlahAnggota(int jumlahAnggota) {
        this.jumlahAnggota = jumlahAnggota;
    }

    /** Alamat lengkap (otomatis). Selalu diperbarui oleh WargaDAO sebelum disimpan. */
    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return namaKepalaKeluarga + " (Blok " + blok + " No. " + noRumah + ")";
    }
}