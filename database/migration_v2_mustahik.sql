-- =====================================================================
-- MIGRASI v2: lengkapi kategori mustahik menjadi delapan asnaf
-- Jalankan HANYA jika database db_zakat_fitrah sudah dibuat dengan
-- schema.sql versi lama (5 kategori). Database baru tidak perlu ini.
-- =====================================================================

USE db_zakat_fitrah;

ALTER TABLE mustahik
    MODIFY COLUMN kategori ENUM('Fakir', 'Miskin', 'Amil', 'Muallaf', 'Riqab',
                                'Gharim', 'Fisabilillah', 'Ibnu Sabil') NOT NULL;
