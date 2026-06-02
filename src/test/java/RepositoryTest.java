package com.ohmmycode.warrantytracker;

import com.ohmmycode.warrantytracker.model.AppSettings;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.model.ProductCategory;
import com.ohmmycode.warrantytracker.repository.ActivityLogRepository;
import com.ohmmycode.warrantytracker.repository.DatabaseManager;
import com.ohmmycode.warrantytracker.repository.ProductRepository;
import com.ohmmycode.warrantytracker.repository.SettingsRepository;
import com.ohmmycode.warrantytracker.service.ActivityLogService;
import com.ohmmycode.warrantytracker.service.DashboardService;
import com.ohmmycode.warrantytracker.service.FileStorageService;
import com.ohmmycode.warrantytracker.service.ProductService;
import com.ohmmycode.warrantytracker.service.WarrantyService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryTest {

    @TempDir
    Path tempDir;

    private DatabaseManager databaseManager;
    private ProductRepository productRepository;
    private SettingsRepository settingsRepository;
    private ProductService productService;

    @BeforeEach
    void setUp() throws Exception {
        DatabaseManager.resetInstance();
        databaseManager = DatabaseManager.createForTesting(tempDir.resolve("test.db"));
        databaseManager.getConnection();

        productRepository = new ProductRepository(databaseManager);
        settingsRepository = new SettingsRepository(databaseManager);

        Path attachments = tempDir.resolve("attachments");
        Path images = tempDir.resolve("images");
        Path exports = tempDir.resolve("exports");
        FileStorageService fileStorageService = new FileStorageService(attachments, images, exports);
        fileStorageService.initialize();
        ActivityLogService activityLogService = new ActivityLogService(
                new ActivityLogRepository(databaseManager));
        productService = new ProductService(productRepository, new WarrantyService(),
                fileStorageService, activityLogService);
    }

    @AfterEach
    void tearDown() throws Exception {
        databaseManager.close();
        DatabaseManager.resetInstance();
    }

    @Test
    void productCrud_lifecycle() throws Exception {
        Product product = new Product();
        product.setName("Monitor");
        product.setCategory(ProductCategory.ELECTRONICS);
        product.setPurchaseDate(LocalDate.of(2024, 5, 1));
        product.setWarrantyMonths(24);
        product.setPrice(new BigDecimal("299.99"));
        product.setCurrency("USD");

        Product saved = productService.create(product, null, null, new AppSettings());
        assertTrue(saved.getId() > 0);

        Optional<Product> found = productRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Monitor", found.get().getName());

        found.get().setName("Updated Monitor");
        productRepository.save(found.get());

        Optional<Product> updated = productRepository.findById(saved.getId());
        assertEquals("Updated Monitor", updated.get().getName());

        productService.delete(saved.getId());
        assertTrue(productRepository.findById(saved.getId()).isEmpty());
    }

    @Test
    void settings_saveAndLoad() throws Exception {
        AppSettings settings = new AppSettings();
        settings.setDefaultCurrency("EUR");
        settings.setExpiringThresholdDays(45);
        settings.setAttachmentFolder(tempDir.resolve("attachments-custom").toString());
        settings.setTheme("light");
        settingsRepository.save(settings);

        AppSettings loaded = settingsRepository.load();
        assertEquals("EUR", loaded.getDefaultCurrency());
        assertEquals(45, loaded.getExpiringThresholdDays());
        assertEquals(tempDir.resolve("attachments-custom").toString(), loaded.getAttachmentFolder());
        assertEquals("light", loaded.getTheme());

        loaded.setAttachmentFolder(null);
        settingsRepository.save(loaded);

        AppSettings cleared = settingsRepository.load();
        assertNull(cleared.getAttachmentFolder());
    }

    @Test
    void dashboardStats_calculatedCorrectly() throws Exception {
        Product active = new Product();
        active.setName("Active Item");
        active.setPurchaseDate(LocalDate.now().minusMonths(6));
        active.setWarrantyMonths(24);
        productService.create(active, null, null, new AppSettings());

        Product expiring = new Product();
        expiring.setName("Expiring Item");
        expiring.setPurchaseDate(LocalDate.now().minusMonths(23));
        expiring.setWarrantyMonths(24);
        productService.create(expiring, null, null, new AppSettings());

        DashboardService dashboardService = new DashboardService(productRepository, new WarrantyService());
        var stats = dashboardService.getStats(new AppSettings());

        assertEquals(2, stats.totalProducts());
        assertTrue(stats.activeWarranties() + stats.expiringSoon() + stats.expired() == 2);
    }
}
