-- =====================================================================
-- DATABASE: db_zakat_fitrah
-- Sistem Informasi Pengelolaan Zakat Fitrah
-- Jalankan script ini di phpMyAdmin (XAMPP) atau via: mysql -u root -p < schema.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS db_zakat_fitrah
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE db_zakat_fitrah;

-- ---------------------------------------------------------------------
-- Tabel: warga
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS warga (
    id_warga              INT AUTO_INCREMENT PRIMARY KEY,
    no_rumah               VARCHAR(20)  NOT NULL,
    nama_kepala_keluarga    VARCHAR(100) NOT NULL,
    jumlah_anggota          INT NOT NULL DEFAULT 1,
    alamat                  VARCHAR(255),
    no_hp                   VARCHAR(20),
    created_at              TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabel: periode  (periode zakat per tahun)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS periode (
    id_periode    INT AUTO_INCREMENT PRIMARY KEY,
    tahun         INT NOT NULL UNIQUE,
    status        ENUM('Aktif', 'Tidak Aktif') NOT NULL DEFAULT 'Tidak Aktif'
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabel: pembayaran
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pembayaran (
    id_pembayaran   INT AUTO_INCREMENT PRIMARY KEY,
    id_warga        INT NOT NULL,
    id_periode      INT NOT NULL,
    tanggal         DATE NOT NULL,
    jumlah_jiwa     INT NOT NULL DEFAULT 1,
    metode          ENUM('Beras', 'Uang', 'Beras dan Uang') NOT NULL,
    jumlah_beras    DECIMAL(10,2) DEFAULT 0,
    jumlah_uang     DECIMAL(12,2) DEFAULT 0,
    status          ENUM('Belum Bayar', 'Lunas') NOT NULL DEFAULT 'Lunas',
    CONSTRAINT fk_pembayaran_warga FOREIGN KEY (id_warga) REFERENCES warga(id_warga) ON DELETE CASCADE,
    CONSTRAINT fk_pembayaran_periode FOREIGN KEY (id_periode) REFERENCES periode(id_periode) ON DELETE CASCADE,
    CONSTRAINT unique_warga_periode UNIQUE (id_warga, id_periode)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabel: mustahik
-- Kategori memakai delapan asnaf penerima zakat.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS mustahik (
    id_mustahik   INT AUTO_INCREMENT PRIMARY KEY,
    nama          VARCHAR(100) NOT NULL,
    alamat        VARCHAR(255),
    kategori      ENUM('Fakir', 'Miskin', 'Amil', 'Muallaf', 'Riqab',
                       'Gharim', 'Fisabilillah', 'Ibnu Sabil') NOT NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabel: distribusi
-- Catatan: id_periode (tidak ada di PRD awal) agar distribusi
-- bisa dikelompokkan per tahun zakat.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS distribusi (
    id_distribusi   INT AUTO_INCREMENT PRIMARY KEY,
    id_mustahik     INT NOT NULL,
    id_periode      INT NOT NULL,
    tanggal         DATE NOT NULL,
    jumlah_beras    DECIMAL(10,2) DEFAULT 0,
    jumlah_uang     DECIMAL(12,2) DEFAULT 0,
    keterangan      VARCHAR(255),
    CONSTRAINT fk_distribusi_mustahik FOREIGN KEY (id_mustahik) REFERENCES mustahik(id_mustahik) ON DELETE CASCADE,
    CONSTRAINT fk_distribusi_periode FOREIGN KEY (id_periode) REFERENCES periode(id_periode) ON DELETE CASCADE
) ENGINE=InnoDB;
