# Sistem Informasi Pengelolaan Zakat Fitrah

Aplikasi desktop untuk membantu amil zakat (lingkungan perumahan/masjid/gampong)
mendata warga, mencatat pembayaran zakat fitrah, memantau status, mengelola
distribusi ke mustahik, dan membuat laporan.

**Stack:** Java 17 + Swing (FlatLaf) + JFreeChart + H2 / MySQL (JDBC) + Maven

---

## Unduh & Pakai di Windows

1. Buka halaman **Releases** repository ini, lalu unduh file `ZakatFitrah-*.exe`
   (installer Windows, sudah menyertakan Java Runtime).
2. Jalankan installer, lalu buka aplikasi dari menu Start / shortcut desktop.
3. Tidak perlu memasang Java, XAMPP, atau MySQL. Data tersimpan otomatis di
   `%APPDATA%\ZakatFitrah` (salin folder ini untuk backup).

Opsional memakai MySQL: import `database/schema.sql`, lalu atur `DB_HOST`
(dan bila perlu `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`).

> Ingin menjalankan dari source? Lihat bagian **Build & jalankan** di bawah.

Tampilan menggunakan tema **Modern Islamic Fintech Administration**: sidebar
grup menu, header halaman, kartu statistik, badge status, tabel modern, dialog
form dengan validasi inline, serta grafik dashboard yang membaca data asli.

---

## Status Pembangunan

- [x] Tahap 1 — Struktur project Maven + Database schema + Koneksi DB
- [x] Tahap 2 — Model classes (`Warga`, `Periode`, `Pembayaran`, `Mustahik`, `Distribusi`)
- [x] Tahap 3 — DAO classes (CRUD + monitoring)
- [x] Tahap 4 — GUI Main Frame & Menu (tab per modul)
- [x] Tahap 5 — Modul Kelola Data Warga (F01)
- [x] Tahap 6 — Modul Kelola Periode Zakat (F02)
- [x] Tahap 7 — Modul Pembayaran (F03) & Monitoring (F04)
- [x] Tahap 8 — Modul Mustahik (F05) & Distribusi (F06)
- [x] Tahap 9 — Laporan & Cetak (F07, F08)

---

## Menjalankan dari source

Butuh JDK 17+ dan Maven.

### Build & jalankan
```bash
mvn clean compile exec:java
```

Atau buat jar yang bisa dijalankan langsung:
```bash
mvn clean package
java -jar target/zakat-fitrah-app.jar
```

### Membuka di NetBeans
File → Open Project → pilih folder `zakat-fitrah-app` (NetBeans mengenali
project Maven otomatis).

---

## Fitur

| Modul | Keterangan |
|-------|------------|
| **Dashboard** | Sambutan periode aktif, 10 kartu statistik, grafik status pembayaran & distribusi per asnaf (JFreeChart), dan 6 aktivitas pembayaran terbaru |
| **Data Warga** | Statistik KK/jiwa, cari, tambah/edit/hapus warga (no rumah, kepala keluarga, jumlah anggota, alamat, no HP) |
| **Periode Zakat** | Banner periode berjalan, badge status, tambah/edit/hapus, dan penetapan satu periode aktif |
| **Pembayaran** | Ringkasan lunas/belum, filter periode, cari, filter **hanya belum bayar**, serta form pembayaran beras/uang |
| **Mustahik** | Statistik mustahik, filter kategori asnaf, cari, tambah/edit/hapus |
| **Distribusi** | Ringkasan terkumpul vs tersalur, sisa beras/uang, dan pencatatan penyaluran per mustahik |
| **Laporan** | Statistik terkumpul/tersalur, sisa zakat, pratinjau laporan; cetak (termasuk *Print to PDF*) atau simpan `.txt` |

Seluruh angka pada dashboard, kartu statistik, dan grafik berasal dari database;
tidak ada data contoh atau statistik palsu.

### Catatan input angka dan tanggal
- Angka memakai format Indonesia: `2,5` atau `45000` (titik = pemisah ribuan).
- Tanggal memakai format `yyyy-MM-dd`, contoh `2026-03-20`.
- Satu warga hanya boleh punya satu catatan pembayaran per periode (dijaga
  oleh constraint database dan validasi aplikasi).

---

## Struktur Project

```
zakat-fitrah-app/
├── pom.xml
├── database/
│   ├── schema.sql
│   └── migration_v2_mustahik.sql
├── src/main/resources/icons/          ikon SVG (nav, aksi, statistik)
└── src/main/java/com/amilzakat/zakatfitrah/
    ├── Main.java
    ├── model/      Warga, Periode, Pembayaran, Mustahik, Distribusi
    ├── dao/        WargaDAO, PeriodeDAO, PembayaranDAO, MustahikDAO, DistribusiDAO
    ├── ui/         MainFrame, Sidebar, ModulePanel, DashboardPanel,
    │               WargaPanel, PeriodePanel, PembayaranPanel,
    │               MustahikPanel, DistribusiPanel, LaporanPanel,
    │               UIUtils, Refreshable
    │   └── theme/  Theme, Components, RoundedPanel, StatCard, TableCard,
    │               BadgeRenderer, FormDialog, Icons
    └── util/       DatabaseConnection, AppConstants
```

## Catatan desain

- **FlatLaf** sebagai Look and Feel modern, dengan token warna emerald/gold,
  tipografi Plus Jakarta Sans → Inter → Segoe UI (fallback otomatis).
- **Komponen reusable** di `ui/theme` sehingga semua halaman memakai kartu,
  tombol, badge, tabel, empty state, dan dialog yang sama.
- **JFreeChart** hanya dipakai untuk grafik dashboard dan selalu memakai data
  periode aktif dari database.
- Navigasi memakai sidebar dengan grup menu; satu panel dimuat ulang setiap kali
  dipilih agar data selalu segar.
