package com.amilzakat.zakatfitrah.model;

/**
 * Pengaturan identitas lembaga yang dipakai di kop surat laporan.
 * Hanya ada SATU baris data ini di seluruh aplikasi (singleton config).
 * Bisa diedit lewat menu "Pengaturan Laporan" tanpa perlu ubah kode.
 */
public class Pengaturan {

    private String namaLembaga1;
    private String namaLembaga2;
    private String alamat;
    private byte[] logo; // null jika belum ada logo
    private String catatanTambahan;
    private String namaKetua;
    private String jabatanKetua;
    private String namaBendahara;
    private String jabatanBendahara;

    public Pengaturan() {
    }

    public Pengaturan(String namaLembaga1, String namaLembaga2, String alamat, byte[] logo,
                       String catatanTambahan, String namaKetua, String jabatanKetua,
                       String namaBendahara, String jabatanBendahara) {
        this.namaLembaga1 = namaLembaga1;
        this.namaLembaga2 = namaLembaga2;
        this.alamat = alamat;
        this.logo = logo;
        this.catatanTambahan = catatanTambahan;
        this.namaKetua = namaKetua;
        this.jabatanKetua = jabatanKetua;
        this.namaBendahara = namaBendahara;
        this.jabatanBendahara = jabatanBendahara;
    }

    public String getNamaLembaga1() {
        return namaLembaga1;
    }

    public void setNamaLembaga1(String namaLembaga1) {
        this.namaLembaga1 = namaLembaga1;
    }

    public String getNamaLembaga2() {
        return namaLembaga2;
    }

    public void setNamaLembaga2(String namaLembaga2) {
        this.namaLembaga2 = namaLembaga2;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public byte[] getLogo() {
        return logo;
    }

    public void setLogo(byte[] logo) {
        this.logo = logo;
    }

    public boolean adaLogo() {
        return logo != null && logo.length > 0;
    }

    public String getCatatanTambahan() {
        return catatanTambahan;
    }

    public void setCatatanTambahan(String catatanTambahan) {
        this.catatanTambahan = catatanTambahan;
    }

    public String getNamaKetua() {
        return namaKetua;
    }

    public void setNamaKetua(String namaKetua) {
        this.namaKetua = namaKetua;
    }

    public String getJabatanKetua() {
        return jabatanKetua;
    }

    public void setJabatanKetua(String jabatanKetua) {
        this.jabatanKetua = jabatanKetua;
    }

    public String getNamaBendahara() {
        return namaBendahara;
    }

    public void setNamaBendahara(String namaBendahara) {
        this.namaBendahara = namaBendahara;
    }

    public String getJabatanBendahara() {
        return jabatanBendahara;
    }

    public void setJabatanBendahara(String jabatanBendahara) {
        this.jabatanBendahara = jabatanBendahara;
    }
}