package com.ohmmycode.warrantytracker.repository;

import com.ohmmycode.warrantytracker.model.AppSettings;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class SettingsRepository {

    private final DatabaseManager databaseManager;

    public SettingsRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public AppSettings load() throws SQLException {
        Map<String, String> values = new HashMap<>();
        String sql = "SELECT key, value FROM settings";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                values.put(rs.getString("key"), rs.getString("value"));
            }
        }

        AppSettings settings = new AppSettings();
        settings.setDefaultCurrency(values.getOrDefault(
                AppSettings.KEY_DEFAULT_CURRENCY, AppSettings.DEFAULT_CURRENCY));
        settings.setExpiringThresholdDays(parseInt(values.get(AppSettings.KEY_EXPIRING_THRESHOLD_DAYS),
                AppSettings.DEFAULT_EXPIRING_THRESHOLD_DAYS));
        settings.setAttachmentFolder(values.get(AppSettings.KEY_ATTACHMENT_FOLDER));
        settings.setTheme(values.getOrDefault(AppSettings.KEY_THEME, AppSettings.DEFAULT_THEME));
        settings.setAutoOpenExport(parseBoolean(values.get(AppSettings.KEY_AUTO_OPEN_EXPORT),
                AppSettings.DEFAULT_AUTO_OPEN_EXPORT));
        settings.setShowStartupReminder(parseBoolean(values.get(AppSettings.KEY_SHOW_STARTUP_REMINDER),
                AppSettings.DEFAULT_SHOW_STARTUP_REMINDER));
        settings.setLanguage(values.getOrDefault(AppSettings.KEY_LANGUAGE, AppSettings.DEFAULT_LANGUAGE));
        return settings;
    }

    public void save(AppSettings settings) throws SQLException {
        saveValue(AppSettings.KEY_DEFAULT_CURRENCY, settings.getDefaultCurrency());
        saveValue(AppSettings.KEY_EXPIRING_THRESHOLD_DAYS,
                String.valueOf(settings.getExpiringThresholdDays()));
        if (settings.getAttachmentFolder() == null || settings.getAttachmentFolder().isBlank()) {
            deleteValue(AppSettings.KEY_ATTACHMENT_FOLDER);
        } else {
            saveValue(AppSettings.KEY_ATTACHMENT_FOLDER, settings.getAttachmentFolder());
        }
        saveValue(AppSettings.KEY_THEME, settings.getTheme());
        saveValue(AppSettings.KEY_AUTO_OPEN_EXPORT, String.valueOf(settings.isAutoOpenExport()));
        saveValue(AppSettings.KEY_SHOW_STARTUP_REMINDER,
                String.valueOf(settings.isShowStartupReminder()));
        saveValue(AppSettings.KEY_LANGUAGE, settings.getLanguage());
    }

    private void saveValue(String key, String value) throws SQLException {
        String sql = """
                INSERT INTO settings (key, value) VALUES (?, ?)
                ON CONFLICT(key) DO UPDATE SET value = excluded.value
                """;
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
        }
    }

    private void deleteValue(String key) throws SQLException {
        String sql = "DELETE FROM settings WHERE key = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.executeUpdate();
        }
    }

    private int parseInt(String value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private boolean parseBoolean(String value, boolean defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }
}
