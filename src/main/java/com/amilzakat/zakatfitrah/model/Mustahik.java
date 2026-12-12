package com.amilzakat.zakatfitrah.model;

/**
 * Penerima zakat fitrah (mustahik) beserta kategorinya.
 */
public class Mustahik {

    private int idMustahik;
    private String nama;
    private String alamat;
    private String kategori;

    public Mustahik() {
    }

    public int getIdMustahik() {
        return idMustahik;
    }

    public void setIdMustahik(int idMustahik) {
        this.idMustahik = idMustahik;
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

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    @Override
    public String toString() {
        return (nama == null ? "" : nama) + " (" + (kategori == null ? "" : kategori) + ")";
    }
}
