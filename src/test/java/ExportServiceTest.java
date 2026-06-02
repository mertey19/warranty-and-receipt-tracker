package com.ohmmycode.warrantytracker;

import com.ohmmycode.warrantytracker.model.AppSettings;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.model.ProductCategory;
import com.ohmmycode.warrantytracker.repository.ActivityLogRepository;
import com.ohmmycode.warrantytracker.repository.DatabaseManager;
import com.ohmmycode.warrantytracker.repository.ProductRepository;
import com.ohmmycode.warrantytracker.service.ActivityLogService;
import com.ohmmycode.warrantytracker.service.ExportService;
import com.ohmmycode.warrantytracker.service.FileStorageService;
import com.ohmmycode.warrantytracker.service.WarrantyService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportServiceTest {

    @TempDir
    Path tempDir;

    private ExportService exportService;
    private AppSettings settings;

    @BeforeEach
    void setUp() throws Exception {
        DatabaseManager.resetInstance();
        DatabaseManager db = DatabaseManager.createForTesting(tempDir.resolve("test.db"));
        db.getConnection();

        Path attachments = tempDir.resolve("attachments");
        Path images = tempDir.resolve("images");
        Path exports = tempDir.resolve("exports");
        FileStorageService fileStorageService = new FileStorageService(attachments, images, exports);
        fileStorageService.initialize();
        ActivityLogService activityLogService = new ActivityLogService(
                new ActivityLogRepository(db));
        exportService = new ExportService(fileStorageService, new WarrantyService(), activityLogService);
        settings = new AppSettings();
    }

    @AfterEach
    void tearDown() throws Exception {
        DatabaseManager.resetInstance();
    }

    @Test
    void exportCsv_createsValidFile() throws Exception {
        Product product = new Product();
        product.setName("Phone");
        product.setBrand("BrandX");
        product.setModel("X1");
        product.setCategory(ProductCategory.PHONE);
        product.setStore("Store");
        product.setPurchaseDate(LocalDate.of(2024, 1, 1));
        product.setWarrantyMonths(24);
        product.setWarrantyEndDate(LocalDate.of(2026, 1, 1));
        product.setPrice(new BigDecimal("599.00"));
        product.setCurrency("USD");
        product.setNotes("Test note");

        Path csv = exportService.exportCsv(List.of(product), settings);
        String content = Files.readString(csv);

        assertTrue(content.contains("Name"));
        assertTrue(content.contains("Brand"));
        assertTrue(content.contains("Category"));
        assertTrue(content.contains("Phone"));
        assertTrue(content.contains("BrandX"));
        assertTrue(content.contains("2024-01-01"));
        assertTrue(content.contains("Test note"));
    }

    @Test
    void exportPdf_createsValidFile() throws Exception {
        Product product = new Product();
        product.setName("Laptop");
        product.setCategory(ProductCategory.COMPUTER);
        product.setPurchaseDate(LocalDate.of(2024, 3, 1));
        product.setWarrantyMonths(12);
        product.setWarrantyEndDate(LocalDate.of(2025, 3, 1));

        Path pdf = exportService.exportPdf(List.of(product), settings);
        assertTrue(Files.exists(pdf));
        assertTrue(Files.size(pdf) > 100);
    }
}
