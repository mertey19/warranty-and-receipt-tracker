package com.ohmmycode.warrantytracker.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CurrencyFormatter {

    private static final Map<String, NumberFormat> CACHE = new ConcurrentHashMap<>();

    private CurrencyFormatter() {
    }

    public static String format(BigDecimal amount, String currencyCode) {
        if (amount == null) {
            return "";
        }
        String code = currencyCode != null && !currencyCode.isBlank() ? currencyCode : "USD";
        NumberFormat formatter = CACHE.computeIfAbsent(code, CurrencyFormatter::createFormatter);
        return formatter.format(amount);
    }

    private static NumberFormat createFormatter(String currencyCode) {
        try {
            NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
            format.setCurrency(Currency.getInstance(currencyCode));
            return format;
        } catch (IllegalArgumentException ex) {
            NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
            format.setCurrency(Currency.getInstance("USD"));
            return format;
        }
    }
}
