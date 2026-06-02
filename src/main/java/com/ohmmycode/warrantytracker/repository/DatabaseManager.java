package com.ohmmycode.warrantytracker.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final Logger log = LoggerFactory.getLogger(DatabaseManager.class);

    private static DatabaseManager instance;

    private final Path dbPath;
    private Connection connection;

    public DatabaseManager(Path dbPath) {
        this.dbPath = dbPath;
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager(Path.of("data", "app.db"));
        }
        return instance;
    }

    public static synchronized DatabaseManager createForTesting(Path dbPath) {
        return new DatabaseManager(dbPath);
    }

    public static synchronized void resetInstance() {
        if (instance != null) {
            try {
                instance.close();
            } catch (SQLException ignored) {
                // test cleanup
            }
            instance = null;
        }
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            ensureParentDirectory();
            String url = "jdbc:sqlite:" + dbPath.toAbsolutePath();
            connection = DriverManager.getConnection(url);
            connection.setAutoCommit(true);
            initializeSchema();
        }
        return connection;
    }

    private void ensureParentDirectory() throws SQLException {
        try {
            Path parent = dbPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new SQLException("Unable to create database directory", e);
        }
    }

    private void initializeSchema() throws SQLException {
        try (Statement stmt = getConnection().createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS products (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        brand TEXT,
                        model TEXT,
                        serial_number TEXT,
                        category TEXT NOT NULL,
                        store TEXT,
                        purchase_date TEXT NOT NULL,
                        warranty_months INTEGER NOT NULL,
                        warranty_end_date TEXT NOT NULL,
                        price REAL,
                        currency TEXT,
                        notes TEXT,
                        receipt_path TEXT,
                        image_path TEXT,
                        created_at TEXT NOT NULL,
                        updated_at TEXT NOT NULL
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS activity_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        action TEXT NOT NULL,
                        details TEXT,
                        created_at TEXT NOT NULL
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS settings (
                        key TEXT PRIMARY KEY,
                        value TEXT NOT NULL
                    )
                    """);
        }
        log.debug("Database schema initialized at {}", dbPath);
    }

    public Path getDbPath() {
        return dbPath;
    }

    public synchronized void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
            connection = null;
        }
    }
}
