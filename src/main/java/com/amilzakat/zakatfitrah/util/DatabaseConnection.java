package com.amilzakat.zakatfitrah.util;

import org.h2.tools.RunScript;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class untuk mengelola koneksi database: H2 bawaan (default) atau MySQL (jika DB_HOST diisi).
 * Konfigurasi default: cocok untuk XAMPP standar (localhost, user root, tanpa password).
 *
 * Jika konfigurasi MySQL kamu berbeda (port, user, password lain),
 * ubah konstanta URL / USER / PASSWORD di bawah ini.
 */
public class DatabaseConnection {

    /** Jika DB_HOST diisi, aplikasi memakai MySQL. Jika kosong, memakai database bawaan (H2). */
    private static final String HOST = config("db.host", "DB_HOST", "");
    private static final String PORT = config("db.port", "DB_PORT", "3306");
    private static final String DB_NAME = config("db.name", "DB_NAME", "db_zakat_fitrah");

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
            + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";

    private static final String USER = config("db.user", "DB_USER", "root");
    private static final String PASSWORD = config("db.password", "DB_PASSWORD", "");

    private static String config(String prop, String env, String def) {
        String v = System.getProperty(prop);
        if (v == null || v.isEmpty()) {
            v = System.getenv(env);
        }
        return (v == null || v.isEmpty()) ? def : v;
    }

    /** @return true jika memakai database bawaan (H2), false jika MySQL. */
    public static boolean isEmbedded() {
        return HOST.isEmpty();
    }

    private static Connection connection;
    private static boolean sedangMigrasi = false;

    private DatabaseConnection() {
        // utility class, tidak boleh di-instantiate
    }

    /**
     * Mengambil koneksi aktif ke database. Membuat koneksi baru jika belum ada
     * atau koneksi sebelumnya sudah tertutup.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = isEmbedded() ? openEmbedded()
                        : DriverManager.getConnection(URL, USER, PASSWORD);
                // Samakan skema database lama dengan kode (sekali per koneksi baru).
                if (!sedangMigrasi) {
                    sedangMigrasi = true;
                    try {
                        SkemaDatabase.pastikan();
                    } catch (SQLException ex) {
                        System.err.println("Migrasi skema gagal: " + ex.getMessage());
                    } finally {
                        sedangMigrasi = false;
                    }
                }
            } catch (SQLException e) {
                System.err.println("Gagal terhubung ke database '" + DB_NAME + "': " + e.getMessage());
                throw e;
            }
        }
        return connection;
    }

    private static void jalankanSkrip(Connection db, String resource) throws SQLException, IOException {
        try (InputStream in = DatabaseConnection.class.getResourceAsStream(resource);
             Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            RunScript.execute(db, reader);
        }
    }

    private static Connection openEmbedded() throws SQLException {
        String base = System.getenv("APPDATA");
        if (base == null || base.isEmpty()) {
            base = System.getProperty("user.home");
        }
        String file = Path.of(base, "ZakatFitrah", DB_NAME).toAbsolutePath().toString()
                .replace('\\', '/');
        Connection db = DriverManager.getConnection(
                "jdbc:h2:file:" + file + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;IGNORECASE=TRUE", "sa", "");
        try {
            jalankanSkrip(db, "/schema-h2.sql");
            // Database dari versi 1.0.x belum punya kolom blok: naikkan strukturnya.
            try (Statement st = db.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM information_schema.columns "
                         + "WHERE LOWER(table_name) = 'warga' AND LOWER(column_name) = 'blok'")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    jalankanSkrip(db, "/upgrade-h2.sql");
                }
            }
        } catch (IOException e) {
            db.close();
            throw new SQLException("Gagal membaca skema database.", e);
        }
        return db;
    }

    /**
     * Menutup koneksi database jika sedang terbuka.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Gagal menutup koneksi: " + e.getMessage());
        }
    }
}
