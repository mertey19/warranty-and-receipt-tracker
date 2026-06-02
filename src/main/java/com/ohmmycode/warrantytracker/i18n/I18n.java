package com.ohmmycode.warrantytracker.i18n;

import com.ohmmycode.warrantytracker.model.ProductCategory;
import com.ohmmycode.warrantytracker.model.WarrantyStatus;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Central translation lookup. Loads UTF-8 {@code .properties} bundles from the {@code i18n} package
 * and resolves keys for the currently selected language.
 *
 * <p>The JVM default locale on the target machines is Turkish, which would normally make
 * {@code ResourceBundle.getBundle(.., Locale.ENGLISH)} fall back to the Turkish bundle for any
 * missing key. A no-fallback control is used so the candidate chain is strictly
 * {@code [selected, root]} — the English base bundle ({@code messages.properties}) is always the
 * final fallback regardless of the machine locale.</p>
 */
public final class I18n {

    private static final String BUNDLE = "i18n.messages";
    public static final String DEFAULT_LANGUAGE = "en";

    private static final ResourceBundle.Control NO_FALLBACK =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private static volatile Locale currentLocale = Locale.ENGLISH;
    private static volatile ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE, currentLocale, NO_FALLBACK);

    private I18n() {
    }

    /** Switches the active language. Unknown codes fall back to English. */
    public static void setLanguage(String language) {
        Locale locale = toLocale(language);
        currentLocale = locale;
        bundle = ResourceBundle.getBundle(BUNDLE, locale, NO_FALLBACK);
    }

    /** ISO code of the active language, e.g. {@code "en"} or {@code "tr"}. */
    public static String getLanguage() {
        return currentLocale.getLanguage();
    }

    public static Locale getLocale() {
        return currentLocale;
    }

    /** Returns the translation for {@code key}, or the key itself if it is missing. */
    public static String t(String key) {
        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            return key;
        }
    }

    /** Returns the translation for {@code key} with {@link MessageFormat} arguments applied. */
    public static String t(String key, Object... args) {
        return MessageFormat.format(t(key), args);
    }

    /** Localized display name for a product category. */
    public static String category(ProductCategory category) {
        return category == null ? "" : t("category." + category.name());
    }

    /** Localized display name for a warranty status. */
    public static String status(WarrantyStatus status) {
        return status == null ? "" : t("status." + status.name());
    }

    private static Locale toLocale(String language) {
        if (language == null) {
            return Locale.ENGLISH;
        }
        return switch (language.toLowerCase(Locale.ROOT)) {
            case "tr" -> Locale.of("tr");
            default -> Locale.ENGLISH;
        };
    }
}
