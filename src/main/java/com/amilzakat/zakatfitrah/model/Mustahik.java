package com.amilzakat.zakatfitrah.model;

/**
 * Representasi data penerima zakat (mustahik). Berkorespondensi dengan tabel `mustahik`.
 *
 * idWarga bersifat OPSIONAL (boleh null): diisi otomatis kalau mustahik ini
 * dipilih dari data warga yang sudah ada, supaya tidak perlu input ulang.
 * Tetap null kalau mustahik-nya bukan warga terdaftar di lingkungan ini.
 */
public class Mustahik {

    private int idMustahik;
    private Integer idWarga; // nullable
    private String nama;
    private String alamat;
    private KategoriMustahik kategori;

    public Mustahik() {
    }

    /** Constructor lama (tanpa idWarga) -- tetap dipertahankan agar kode lain tidak rusak. */
    public Mustahik(String nama, String alamat, KategoriMustahik kategori) {
        this.nama = nama;
        this.alamat = alamat;
        this.kategori = kategori;
    }

    /** Constructor baru: mustahik yang ditautkan ke data warga. */
    public Mustahik(Integer idWarga, String nama, String alamat, KategoriMustahik kategori) {
        this.idWarga = idWarga;
        this.nama = nama;
        this.alamat = alamat;
        this.kategori = kategori;
    }

    public Mustahik(int idMustahik, String nama, String alamat, KategoriMustahik kategori) {
        this.idMustahik = idMustahik;
        this.nama = nama;
        this.alamat = alamat;
        this.kategori = kategori;
    }

    /** Constructor lengkap, biasa dipakai saat membaca data dari database. */
    public Mustahik(int idMustahik, Integer idWarga, String nama, String alamat, KategoriMustahik kategori) {
        this.idMustahik = idMustahik;
        this.idWarga = idWarga;
        this.nama = nama;
        this.alamat = alamat;
        this.kategori = kategori;
    }

    public int getIdMustahik() {
        return idMustahik;
    }

    public void setIdMustahik(int idMustahik) {
        this.idMustahik = idMustahik;
    }

    /** Bisa null kalau mustahik ini tidak ditautkan ke warga manapun. */
    public Integer getIdWarga() {
        return idWarga;
    }

    public void setIdWarga(Integer idWarga) {
        this.idWarga = idWarga;
    }

    public boolean isTertautWarga() {
        return idWarga != null;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public KategoriMustahik getKategori() {
        return kategori;
    }

    public void setKategori(KategoriMustahik kategori) {
        this.kategori = kategori;
    }

    @Override
    public String toString() {
        return nama + " - " + (kategori != null ? kategori.getLabel() : "");
    }
}