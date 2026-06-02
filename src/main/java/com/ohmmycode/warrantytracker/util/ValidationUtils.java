package com.ohmmycode.warrantytracker.util;

import com.ohmmycode.warrantytracker.exception.ProductValidationException;
import com.ohmmycode.warrantytracker.model.Product;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static void validateProduct(Product product, Path receiptSource, Path imageSource)
            throws ProductValidationException {
        List<String> errors = new ArrayList<>();

        if (product.getName() == null || product.getName().isBlank()) {
            errors.add("Product name is required.");
        }
        if (product.getPurchaseDate() == null) {
            errors.add("Purchase date is required.");
        }
        if (product.getWarrantyMonths() <= 0) {
            errors.add("Warranty months must be a positive number.");
        }
        if (product.getPrice() != null && product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            errors.add("Price cannot be negative.");
        }
        if (receiptSource != null && !Files.exists(receiptSource)) {
            errors.add("Selected receipt file does not exist.");
        }
        if (imageSource != null && !Files.exists(imageSource)) {
            errors.add("Selected image file does not exist.");
        }

        if (!errors.isEmpty()) {
            throw new ProductValidationException(errors);
        }
    }
}
