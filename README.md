# Sistem Informasi Pengelolaan Zakat Fitrah

Aplikasi desktop untuk membantu amil zakat (lingkungan perumahan/masjid/gampong)
mendata warga, mencatat pembayaran zakat fitrah, memantau status, dan
mengelola distribusi ke mustahik.

**Stack:** Java Swing + H2 / MySQL (JDBC) + PDFBox + Maven

---

## Unduh & Pakai di Windows

1. Buka halaman **Releases** repository ini, lalu unduh file `ZakatFitrah-*.exe`
   (installer Windows 64-bit, sudah menyertakan Java Runtime).
2. Jalankan installer. Jika muncul SmartScreen, pilih **More info → Run anyway**.
3. Tidak perlu memasang Java, XAMPP, atau MySQL. Data tersimpan otomatis di
   `%APPDATA%\ZakatFitrah` (salin folder ini untuk backup).

Opsional memakai MySQL: import `database/schema.sql`, lalu atur `DB_HOST`
(dan bila perlu `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`).

Build dari source: butuh JDK 21 dan Maven, lalu `mvn clean package`.

---

## ✅ Status: SELESAI (Semua Tahap)

- [x] Tahap 1 — Struktur project Maven + Database schema + Koneksi DB
- [x] Tahap 2 — Model classes (Warga, Periode, Pembayaran, Mustahik, Distribusi + 4 enum)
- [x] Tahap 3 — DAO classes (CRUD semua entitas)
- [x] Tahap 4 — GUI Main Frame & Menu (sidebar navigasi + Dashboard)
- [x] Tahap 5 — F01 Kelola Data Warga
- [x] Tahap 6 — F02 Kelola Periode Zakat
- [x] Tahap 7 — F03 Pencatatan Pembayaran + F04 Monitoring
- [x] Tahap 8 — F05 Data Mustahik + F06 Distribusi Zakat
- [x] Tahap 9 — F07 Laporan Pembayaran + F08 Laporan Distribusi

---

## Persiapan & Menjalankan

### 1. Pastikan XAMPP berjalan
Buka XAMPP Control Panel → start **Apache** dan **MySQL**.

### 2. Import database
Buka **phpMyAdmin** (`http://localhost/phpmyadmin`) lalu import file:
```
database/schema.sql
```
Atau via terminal:
```bash
mysql -u root < database/schema.sql
```
Ini membuat database `db_zakat_fitrah` beserta 6 tabel dan seed data awal.

> **Sudah punya database dari schema lama?** Tidak perlu import ulang. Saat aplikasi dibuka,
> `SkemaDatabase` otomatis menambahkan kolom/tabel yang kurang (`warga.blok`, `mustahik.id_warga`,
> status `Belum Lunas`, tabel `pengaturan_lembaga`) tanpa menghapus data. Pastikan user MySQL punya hak `ALTER`/`CREATE`.
> Warga lama akan berblok `-`; ubah lewat menu Data Warga.

### 3. Buka project di IDE
- **NetBeans:** File → Open Project → pilih folder `zakat-fitrah-app`
- **VS Code / IntelliJ:** Open folder (Maven project dikenali otomatis)

### 4. Jalankan
```bash
mvn clean compile exec:java
```
Atau build jar siap pakai:
```bash
mvn clean package
java -jar target/zakat-fitrah-app.jar
```

---

## Fitur Lengkap

| Menu | Fitur |
|------|-------|
| Dashboard | Kartu statistik + 6 grafik: status pembayaran (donat), status per blok, tren pembayaran harian, penyaluran per kategori, beras & uang terkumpul vs tersalur |
| Data Warga | Tambah, ubah, hapus, cari warga |
| Periode Zakat | Tambah periode tahunan, set periode aktif |
| Pembayaran | Cari warga → catat pembayaran (beras/uang/kombinasi) → status jadi Lunas |
| Monitoring | Lihat status semua warga, filter Lunas/Belum Lunas/Belum Bayar, cari nama/no. rumah |
| Data Mustahik | Tambah, ubah, hapus penerima zakat (Fakir, Miskin, Muallaf, Fisabilillah, Ibnu Sabil) |
| Distribusi | Catat penyaluran zakat ke mustahik per periode |
| Lap. Pembayaran | Tabel laporan + Cetak (print dialog) + Export CSV |
| Lap. Distribusi | Tabel laporan + Cetak (print dialog) + Export CSV + Export PDF |
| Pengaturan Laporan | Nama lembaga, alamat, logo, catatan, ketua & bendahara untuk kop dan tanda tangan semua laporan |

---

## Struktur Project

```
zakat-fitrah-app/
├── pom.xml
├── database/
│   └── schema.sql
└── src/main/java/com/amilzakat/zakatfitrah/
    ├── Main.java
    ├── model/
    │   ├── Warga.java
    │   ├── Periode.java
    │   ├── Pembayaran.java
    │   ├── Mustahik.java
    │   ├── Distribusi.java
    │   ├── StatusPeriode.java
    │   ├── StatusPembayaran.java
    │   ├── MetodePembayaran.java
    │   └── KategoriMustahik.java
    ├── dao/
    │   ├── WargaDAO.java
    │   ├── PeriodeDAO.java
    │   ├── PembayaranDAO.java
    │   ├── MustahikDAO.java
    │   └── DistribusiDAO.java
    ├── ui/
    │   ├── MainFrame.java
    │   ├── DashboardPanel.java
    │   ├── WargaPanel.java
    │   ├── PeriodePanel.java
    │   ├── PembayaranPanel.java
    │   ├── MonitoringPanel.java
    │   ├── MustahikPanel.java
    │   ├── DistribusiPanel.java
    │   ├── LaporanPembayaranPanel.java
    │   ├── LaporanDistribusiPanel.java
    │   └── PlaceholderPanel.java
    └── util/
        └── DatabaseConnection.java
```
