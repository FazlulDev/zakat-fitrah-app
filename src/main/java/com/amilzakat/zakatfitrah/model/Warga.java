package com.amilzakat.zakatfitrah.model;

/**
 * Data warga / kepala keluarga yang menunaikan zakat fitrah.
 */
public class Warga {

    private int idWarga;
    private String noRumah;
    private String namaKepalaKeluarga;
    private int jumlahAnggota = 1;
    private String alamat;
    private String noHp;

    public Warga() {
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

    @Override
    public String toString() {
        String rumah = noRumah == null ? "" : noRumah;
        String nama = namaKepalaKeluarga == null ? "" : namaKepalaKeluarga;
        return rumah + " - " + nama;
    }
}
