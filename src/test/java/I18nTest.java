package com.ohmmycode.warrantytracker;

import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.model.ProductCategory;
import com.ohmmycode.warrantytracker.model.WarrantyStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class I18nTest {

    @AfterEach
    void resetLanguage() {
        I18n.setLanguage(I18n.DEFAULT_LANGUAGE);
    }

    @Test
    void englishReturnsEnglishStrings() {
        I18n.setLanguage("en");
        assertEquals("en", I18n.getLanguage());
        assertEquals("Dashboard", I18n.t("nav.DASHBOARD"));
        assertEquals("Settings", I18n.t("nav.SETTINGS"));
    }

    @Test
    void turkishReturnsTurkishStrings() {
        I18n.setLanguage("tr");
        assertEquals("tr", I18n.getLanguage());
        assertEquals("Panel", I18n.t("nav.DASHBOARD"));
        assertEquals("Ayarlar", I18n.t("nav.SETTINGS"));
    }

    /**
     * The JVM default locale on the target machines is Turkish. Selecting English must NOT fall
     * back to the Turkish bundle for any key — guards the no-fallback ResourceBundle control.
     */
    @Test
    void englishDoesNotLeakIntoTurkishOnTurkishDefaultLocale() {
        I18n.setLanguage("tr");
        assertEquals("Aktif", I18n.t("status.ACTIVE"));
        I18n.setLanguage("en");
        assertEquals("Active", I18n.t("status.ACTIVE"));
    }

    @Test
    void missingKeyReturnsKeyItself() {
        I18n.setLanguage("en");
        assertEquals("this.key.does.not.exist", I18n.t("this.key.does.not.exist"));
    }

    @Test
    void parameterizedMessagesFormatArguments() {
        I18n.setLanguage("en");
        assertEquals("5 days remaining", I18n.t("detail.daysRemaining", "5"));
        I18n.setLanguage("tr");
        assertEquals("5 gün kaldı", I18n.t("detail.daysRemaining", "5"));
    }

    @Test
    void enumHelpersResolveLocalizedNames() {
        I18n.setLanguage("tr");
        assertEquals("Telefon", I18n.category(ProductCategory.PHONE));
        assertEquals("Süresi Doldu", I18n.status(WarrantyStatus.EXPIRED));
        I18n.setLanguage("en");
        assertEquals("Phone", I18n.category(ProductCategory.PHONE));
        assertEquals("Expired", I18n.status(WarrantyStatus.EXPIRED));
    }

    @Test
    void unknownLanguageFallsBackToEnglish() {
        I18n.setLanguage("xx");
        assertEquals("en", I18n.getLanguage());
        assertEquals("Products", I18n.t("nav.PRODUCTS"));
    }
}
