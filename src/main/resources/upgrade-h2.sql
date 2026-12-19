-- Peningkatan database bawaan dari versi 1.0.x ke 1.1.0 (dijalankan sekali, jika kolom blok belum ada)
ALTER TABLE warga ADD COLUMN IF NOT EXISTS blok VARCHAR(10) NOT NULL DEFAULT '-' AFTER no_rumah;
ALTER TABLE pembayaran ALTER COLUMN status ENUM('Belum Bayar', 'Belum Lunas', 'Lunas') NOT NULL DEFAULT 'Lunas';
ALTER TABLE mustahik ADD COLUMN IF NOT EXISTS id_warga INT NULL AFTER id_mustahik;
ALTER TABLE mustahik ADD CONSTRAINT IF NOT EXISTS fk_mustahik_warga FOREIGN KEY (id_warga) REFERENCES warga(id_warga) ON DELETE SET NULL;
