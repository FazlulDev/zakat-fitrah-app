package com.amilzakat.zakatfitrah.model;

/**
 * Representasi periode zakat tahunan. Berkorespondensi dengan tabel `periode`.
 * Hanya satu periode yang sebaiknya berstatus AKTIF pada satu waktu
 * (aturan ini akan dijaga di lapisan DAO/Service, bukan di model).
 */
public class Periode {

    private int idPeriode;
    private int tahun;
    private StatusPeriode status;

    public Periode() {
    }

    public Periode(int tahun, StatusPeriode status) {
        this.tahun = tahun;
        this.status = status;
    }

    public Periode(int idPeriode, int tahun, StatusPeriode status) {
        this.idPeriode = idPeriode;
        this.tahun = tahun;
        this.status = status;
    }

    public int getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode(int idPeriode) {
        this.idPeriode = idPeriode;
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        this.tahun = tahun;
    }

    public StatusPeriode getStatus() {
        return status;
    }

    public void setStatus(StatusPeriode status) {
        this.status = status;
    }

    public boolean isAktif() {
        return status == StatusPeriode.AKTIF;
    }

    @Override
    public String toString() {
        return tahun + (isAktif() ? " (Aktif)" : "");
    }
}
