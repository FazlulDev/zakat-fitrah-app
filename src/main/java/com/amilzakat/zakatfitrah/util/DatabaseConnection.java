package com.amilzakat.zakatfitrah.util;

import org.h2.tools.RunScript;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class untuk mengelola koneksi ke database MySQL (db_zakat_fitrah).
 *
 * Konfigurasi default cocok untuk XAMPP standar (localhost, user root, tanpa password).
 * Nilai bisa dioverride tanpa mengubah kode:
 *   - System property : -Ddb.host=127.0.0.1 -Ddb.port=3306 -Ddb.name=db_zakat_fitrah
 *                       -Ddb.user=root -Ddb.password=secret
 *   - Environment var : DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD
 */
public final class DatabaseConnection {

    /** Jika DB_HOST diisi, aplikasi memakai MySQL. Jika kosong, memakai database bawaan (H2). */
    private static final String HOST = config("db.host", "DB_HOST", "");
    private static final String PORT = config("db.port", "DB_PORT", "3306");
    private static final String DB_NAME = config("db.name", "DB_NAME", "db_zakat_fitrah");
    private static final String USER = config("db.user", "DB_USER", "root");
    private static final String PASSWORD = config("db.password", "DB_PASSWORD", "");

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
            + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";

    private static Connection connection;

    private DatabaseConnection() {
        // utility class, tidak boleh di-instantiate
    }

    /**
     * Mengambil koneksi aktif ke database. Koneksi dibuat ulang bila belum ada
     * atau sudah tertutup. Koneksi ini dipakai bersama oleh seluruh DAO, jadi
     * jangan menutupnya dari kode pemanggil; gunakan {@link #closeConnection()}
     * saat aplikasi berhenti.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = HOST.isEmpty() ? openEmbedded()
                    : DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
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
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/schema-h2.sql");
             Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            RunScript.execute(db, reader);
        } catch (IOException e) {
            db.close();
            throw new SQLException("Gagal membaca skema database.", e);
        }
        return db;
    }

    /**
     * Menutup koneksi database jika sedang terbuka.
     */
    public static synchronized void closeConnection() {
        if (connection == null) {
            return;
        }
        try {
            if (!connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Gagal menutup koneksi: " + e.getMessage());
        } finally {
            connection = null;
        }
    }

    public static String getDatabaseName() {
        return DB_NAME;
    }

    private static String config(String systemProperty, String environmentVariable, String defaultValue) {
        String value = System.getProperty(systemProperty);
        if (value == null || value.isEmpty()) {
            value = System.getenv(environmentVariable);
        }
        return (value == null || value.isEmpty()) ? defaultValue : value;
    }
}
