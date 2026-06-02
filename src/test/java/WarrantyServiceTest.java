package com.ohmmycode.warrantytracker;

import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.model.WarrantyStatus;
import com.ohmmycode.warrantytracker.service.WarrantyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WarrantyServiceTest {

    private WarrantyService warrantyService;

    @BeforeEach
    void setUp() {
        warrantyService = new WarrantyService();
    }

    @Test
    void calculateEndDate_addsMonthsCorrectly() {
        LocalDate purchase = LocalDate.of(2024, 1, 15);
        LocalDate end = warrantyService.calculateEndDate(purchase, 12);
        assertEquals(LocalDate.of(2025, 1, 15), end);
    }

    @Test
    void getStatus_activeWhenMoreThanThresholdDaysAway() {
        Product product = new Product();
        product.setWarrantyEndDate(LocalDate.now().plusDays(60));
        assertEquals(WarrantyStatus.ACTIVE, warrantyService.getStatus(product, 30));
    }

    @Test
    void getStatus_expiringSoonWithinThreshold() {
        Product product = new Product();
        product.setWarrantyEndDate(LocalDate.now().plusDays(15));
        assertEquals(WarrantyStatus.EXPIRING_SOON, warrantyService.getStatus(product, 30));
    }

    @Test
    void getStatus_expiredWhenPastEndDate() {
        Product product = new Product();
        product.setWarrantyEndDate(LocalDate.now().minusDays(1));
        assertEquals(WarrantyStatus.EXPIRED, warrantyService.getStatus(product, 30));
    }

    @Test
    void daysRemaining_calculatesCorrectly() {
        Product product = new Product();
        product.setWarrantyEndDate(LocalDate.now().plusDays(10));
        assertEquals(10, warrantyService.daysRemaining(product));
    }
}
