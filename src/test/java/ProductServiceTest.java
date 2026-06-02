package com.ohmmycode.warrantytracker;

import com.ohmmycode.warrantytracker.exception.ProductValidationException;
import com.ohmmycode.warrantytracker.model.AppSettings;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.repository.ActivityLogRepository;
import com.ohmmycode.warrantytracker.repository.DatabaseManager;
import com.ohmmycode.warrantytracker.repository.ProductRepository;
import com.ohmmycode.warrantytracker.service.ActivityLogService;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductServiceTest {

    @TempDir
    Path tempDir;

    private DatabaseManager databaseManager;
    private ProductService productService;
    private AppSettings settings;

    @BeforeEach
    void setUp() throws Exception {
        DatabaseManager.resetInstance();
        databaseManager = DatabaseManager.createForTesting(tempDir.resolve("test.db"));
        databaseManager.getConnection();

        Path attachments = tempDir.resolve("attachments");
        Path images = tempDir.resolve("images");
        Path exports = tempDir.resolve("exports");

        ProductRepository productRepository = new ProductRepository(databaseManager);
        ActivityLogRepository activityLogRepository = new ActivityLogRepository(databaseManager);
        WarrantyService warrantyService = new WarrantyService();
        FileStorageService fileStorageService = new FileStorageService(attachments, images, exports);
        fileStorageService.initialize();
        ActivityLogService activityLogService = new ActivityLogService(activityLogRepository);
        productService = new ProductService(productRepository, warrantyService,
                fileStorageService, activityLogService);
        settings = new AppSettings();
    }

    @AfterEach
    void tearDown() throws Exception {
        databaseManager.close();
        DatabaseManager.resetInstance();
    }

    @Test
    void create_validProduct_succeeds() throws Exception {
        Product product = sampleProduct();
        Product saved = productService.create(product, null, null, settings);
        assertNotNull(saved.getId());
        assertEquals(LocalDate.of(2025, 6, 1), saved.getWarrantyEndDate());
    }

    @Test
    void create_missingName_throwsValidationException() {
        Product product = sampleProduct();
        product.setName("");
        assertThrows(ProductValidationException.class,
                () -> productService.create(product, null, null, settings));
    }

    @Test
    void create_negativePrice_throwsValidationException() {
        Product product = sampleProduct();
        product.setPrice(new BigDecimal("-1"));
        assertThrows(ProductValidationException.class,
                () -> productService.create(product, null, null, settings));
    }

    @Test
    void create_zeroWarrantyMonths_throwsValidationException() {
        Product product = sampleProduct();
        product.setWarrantyMonths(0);
        assertThrows(ProductValidationException.class,
                () -> productService.create(product, null, null, settings));
    }

    @Test
    void create_blankDefaultCurrency_usesUsdFallback() throws Exception {
        Product product = sampleProduct();
        product.setCurrency("");
        settings.setDefaultCurrency("");

        Product saved = productService.create(product, null, null, settings);

        assertEquals(AppSettings.DEFAULT_CURRENCY, saved.getCurrency());
    }

    private Product sampleProduct() {
        Product product = new Product();
        product.setName("Test Laptop");
        product.setPurchaseDate(LocalDate.of(2024, 6, 1));
        product.setWarrantyMonths(12);
        product.setPrice(new BigDecimal("999.99"));
        return product;
    }
}
