package com.amilzakat.zakatfitrah.model;

/**
 * Periode zakat fitrah (satu periode per tahun).
 */
public class Periode {

    private int idPeriode;
    private int tahun;
    private String status = "Tidak Aktif";

    public Periode() {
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isAktif() {
        return status != null && "Aktif".equalsIgnoreCase(status.trim());
    }

    @Override
    public String toString() {
        return tahun + (isAktif() ? " (Aktif)" : "");
    }
}
