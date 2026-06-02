package com.ohmmycode.warrantytracker.service;

import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.model.WarrantyStatus;
import com.ohmmycode.warrantytracker.util.DateUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class WarrantyService {

    public LocalDate calculateEndDate(LocalDate purchaseDate, int warrantyMonths) {
        return DateUtils.calculateWarrantyEndDate(purchaseDate, warrantyMonths);
    }

    public WarrantyStatus getStatus(Product product, int expiringThresholdDays) {
        return getStatus(product.getWarrantyEndDate(), expiringThresholdDays);
    }

    public WarrantyStatus getStatus(LocalDate warrantyEndDate, int expiringThresholdDays) {
        if (warrantyEndDate == null) {
            return WarrantyStatus.EXPIRED;
        }
        LocalDate today = LocalDate.now();
        if (warrantyEndDate.isBefore(today)) {
            return WarrantyStatus.EXPIRED;
        }
        LocalDate thresholdDate = today.plusDays(expiringThresholdDays);
        if (!warrantyEndDate.isAfter(thresholdDate)) {
            return WarrantyStatus.EXPIRING_SOON;
        }
        return WarrantyStatus.ACTIVE;
    }

    public long daysRemaining(Product product) {
        return DateUtils.daysUntil(product.getWarrantyEndDate());
    }

    public List<Product> getExpiringSoon(List<Product> products, int expiringThresholdDays) {
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (getStatus(product, expiringThresholdDays) == WarrantyStatus.EXPIRING_SOON) {
                result.add(product);
            }
        }
        result.sort(Comparator.comparing(Product::getWarrantyEndDate));
        return result;
    }

    public List<Product> getExpired(List<Product> products) {
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (getStatus(product, 0) == WarrantyStatus.EXPIRED) {
                result.add(product);
            }
        }
        result.sort(Comparator.comparing(Product::getWarrantyEndDate).reversed());
        return result;
    }

    public List<Product> getActive(List<Product> products, int expiringThresholdDays) {
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (getStatus(product, expiringThresholdDays) == WarrantyStatus.ACTIVE) {
                result.add(product);
            }
        }
        return result;
    }

    public List<Product> getReminders(List<Product> products, int expiringThresholdDays) {
        List<Product> reminders = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (Product product : products) {
            long days = DateUtils.daysUntil(product.getWarrantyEndDate());
            if (days >= 0 && days <= expiringThresholdDays) {
                reminders.add(product);
            } else if (days >= 0 && days <= 7) {
                reminders.add(product);
            }
        }
        reminders.sort(Comparator.comparing(Product::getWarrantyEndDate));
        return reminders;
    }

    public List<Product> getStartupReminders(List<Product> products, int expiringThresholdDays) {
        List<Product> reminders = new ArrayList<>();
        for (Product product : products) {
            long days = daysRemaining(product);
            WarrantyStatus status = getStatus(product, expiringThresholdDays);
            if (status == WarrantyStatus.EXPIRING_SOON || (days >= 0 && days <= 7)) {
                reminders.add(product);
            }
        }
        reminders.sort(Comparator.comparing(Product::getWarrantyEndDate));
        return reminders;
    }
}
