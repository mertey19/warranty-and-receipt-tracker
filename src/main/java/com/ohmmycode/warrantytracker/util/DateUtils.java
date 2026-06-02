package com.ohmmycode.warrantytracker.util;

import com.ohmmycode.warrantytracker.i18n.I18n;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;

public final class DateUtils {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private DateUtils() {
    }

    public static LocalDate calculateWarrantyEndDate(LocalDate purchaseDate, int warrantyMonths) {
        if (purchaseDate == null) {
            return null;
        }
        return purchaseDate.plusMonths(warrantyMonths);
    }

    public static long daysUntil(LocalDate targetDate) {
        if (targetDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), targetDate);
    }

    public static String formatDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        return date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(I18n.getLocale()));
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return dateTime.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                .withLocale(I18n.getLocale()));
    }

    public static String formatIso(LocalDate date) {
        if (date == null) {
            return "";
        }
        return date.format(ISO);
    }

    public static LocalDate parseIso(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value, ISO);
    }
}
