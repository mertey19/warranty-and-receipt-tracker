package com.ohmmycode.warrantytracker.model;

public class AppSettings {

    public static final String KEY_DEFAULT_CURRENCY = "default_currency";
    public static final String KEY_EXPIRING_THRESHOLD_DAYS = "expiring_threshold_days";
    public static final String KEY_ATTACHMENT_FOLDER = "attachment_folder";
    public static final String KEY_THEME = "theme";
    public static final String KEY_AUTO_OPEN_EXPORT = "auto_open_export";
    public static final String KEY_SHOW_STARTUP_REMINDER = "show_startup_reminder";
    public static final String KEY_LANGUAGE = "language";

    public static final String DEFAULT_CURRENCY = "USD";
    public static final int DEFAULT_EXPIRING_THRESHOLD_DAYS = 30;
    public static final String DEFAULT_THEME = "dark";
    public static final boolean DEFAULT_AUTO_OPEN_EXPORT = true;
    public static final boolean DEFAULT_SHOW_STARTUP_REMINDER = true;
    public static final String DEFAULT_LANGUAGE = "en";

    private String defaultCurrency = DEFAULT_CURRENCY;
    private int expiringThresholdDays = DEFAULT_EXPIRING_THRESHOLD_DAYS;
    private String attachmentFolder;
    private String theme = DEFAULT_THEME;
    private boolean autoOpenExport = DEFAULT_AUTO_OPEN_EXPORT;
    private boolean showStartupReminder = DEFAULT_SHOW_STARTUP_REMINDER;
    private String language = DEFAULT_LANGUAGE;

    public String getDefaultCurrency() {
        return defaultCurrency;
    }

    public void setDefaultCurrency(String defaultCurrency) {
        this.defaultCurrency = defaultCurrency;
    }

    public int getExpiringThresholdDays() {
        return expiringThresholdDays;
    }

    public void setExpiringThresholdDays(int expiringThresholdDays) {
        this.expiringThresholdDays = expiringThresholdDays;
    }

    public String getAttachmentFolder() {
        return attachmentFolder;
    }

    public void setAttachmentFolder(String attachmentFolder) {
        this.attachmentFolder = attachmentFolder;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public boolean isAutoOpenExport() {
        return autoOpenExport;
    }

    public void setAutoOpenExport(boolean autoOpenExport) {
        this.autoOpenExport = autoOpenExport;
    }

    public boolean isShowStartupReminder() {
        return showStartupReminder;
    }

    public void setShowStartupReminder(boolean showStartupReminder) {
        this.showStartupReminder = showStartupReminder;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}
