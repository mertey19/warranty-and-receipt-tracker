package com.ohmmycode.warrantytracker.service;

import com.ohmmycode.warrantytracker.exception.ProductValidationException;
import com.ohmmycode.warrantytracker.model.AppSettings;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.model.ProductCategory;
import com.ohmmycode.warrantytracker.model.WarrantyStatus;
import com.ohmmycode.warrantytracker.repository.ProductRepository;
import com.ohmmycode.warrantytracker.util.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final WarrantyService warrantyService;
    private final FileStorageService fileStorageService;
    private final ActivityLogService activityLogService;

    public ProductService(ProductRepository productRepository,
                          WarrantyService warrantyService,
                          FileStorageService fileStorageService,
                          ActivityLogService activityLogService) {
        this.productRepository = productRepository;
        this.warrantyService = warrantyService;
        this.fileStorageService = fileStorageService;
        this.activityLogService = activityLogService;
    }

    public Product create(Product product, Path receiptSource, Path imageSource, AppSettings settings)
            throws ProductValidationException, SQLException {
        ValidationUtils.validateProduct(product, receiptSource, imageSource);
        applyDefaults(product, settings);
        product.setWarrantyEndDate(warrantyService.calculateEndDate(
                product.getPurchaseDate(), product.getWarrantyMonths()));

        if (receiptSource != null) {
            try {
                product.setReceiptPath(fileStorageService.copyReceipt(receiptSource));
            } catch (Exception e) {
                throw new ProductValidationException("Failed to copy receipt: " + e.getMessage());
            }
        }
        if (imageSource != null) {
            try {
                product.setImagePath(fileStorageService.copyImage(imageSource));
            } catch (Exception e) {
                throw new ProductValidationException("Failed to copy image: " + e.getMessage());
            }
        }

        Product saved = productRepository.save(product);
        activityLogService.log("CREATE", "Created product: " + saved.getName());
        log.info("Product created: id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    public Product update(Product product, Path receiptSource, Path imageSource, AppSettings settings)
            throws ProductValidationException, SQLException {
        ValidationUtils.validateProduct(product, receiptSource, imageSource);
        applyDefaults(product, settings);
        product.setWarrantyEndDate(warrantyService.calculateEndDate(
                product.getPurchaseDate(), product.getWarrantyMonths()));

        if (receiptSource != null) {
            try {
                product.setReceiptPath(fileStorageService.copyReceipt(receiptSource));
            } catch (Exception e) {
                throw new ProductValidationException("Failed to copy receipt: " + e.getMessage());
            }
        }
        if (imageSource != null) {
            try {
                product.setImagePath(fileStorageService.copyImage(imageSource));
            } catch (Exception e) {
                throw new ProductValidationException("Failed to copy image: " + e.getMessage());
            }
        }

        Product saved = productRepository.save(product);
        activityLogService.log("UPDATE", "Updated product: " + saved.getName());
        log.info("Product updated: id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    public void delete(long id) throws SQLException {
        Optional<Product> product = productRepository.findById(id);
        if (product.isEmpty()) {
            throw new SQLException("Product not found: " + id);
        }
        productRepository.deleteById(id);
        activityLogService.log("DELETE", "Deleted product: " + product.get().getName());
        log.info("Product deleted: id={}", id);
    }

    public Optional<Product> findById(long id) throws SQLException {
        return productRepository.findById(id);
    }

    public List<Product> findAll() throws SQLException {
        return productRepository.findAll();
    }

    public List<Product> search(String query, ProductCategoryFilter categoryFilter,
                                WarrantyStatus statusFilter, SortField sortField,
                                boolean ascending, AppSettings settings) throws SQLException {
        List<Product> products = new ArrayList<>(productRepository.findAll());
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);

        products.removeIf(p -> {
            if (!normalizedQuery.isEmpty()) {
                String haystack = String.join(" ",
                        nullSafe(p.getName()),
                        nullSafe(p.getBrand()),
                        nullSafe(p.getModel()),
                        nullSafe(p.getSerialNumber())).toLowerCase(Locale.ROOT);
                if (!haystack.contains(normalizedQuery)) {
                    return true;
                }
            }
            if (categoryFilter != null && categoryFilter != ProductCategoryFilter.ALL
                    && p.getCategory() != categoryFilter.getCategory()) {
                return true;
            }
            if (statusFilter != null) {
                WarrantyStatus status = warrantyService.getStatus(p, settings.getExpiringThresholdDays());
                return status != statusFilter;
            }
            return false;
        });

        Comparator<Product> comparator = switch (sortField != null ? sortField : SortField.PURCHASE_DATE) {
            case WARRANTY_END_DATE -> Comparator.comparing(Product::getWarrantyEndDate,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            case PRICE -> Comparator.comparing(Product::getPrice,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            case NAME -> Comparator.comparing(Product::getName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case PURCHASE_DATE -> Comparator.comparing(Product::getPurchaseDate,
                    Comparator.nullsLast(Comparator.naturalOrder()));
        };
        if (!ascending) {
            comparator = comparator.reversed();
        }
        products.sort(comparator);
        return products;
    }

    private void applyDefaults(Product product, AppSettings settings) {
        if (product.getCategory() == null) {
            product.setCategory(ProductCategory.OTHER);
        }
        if (product.getCurrency() == null || product.getCurrency().isBlank()) {
            String defaultCurrency = settings.getDefaultCurrency();
            product.setCurrency(defaultCurrency == null || defaultCurrency.isBlank()
                    ? AppSettings.DEFAULT_CURRENCY : defaultCurrency.trim().toUpperCase(Locale.ROOT));
        } else {
            product.setCurrency(product.getCurrency().trim().toUpperCase(Locale.ROOT));
        }
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    public enum SortField {
        PURCHASE_DATE,
        WARRANTY_END_DATE,
        PRICE,
        NAME
    }

    public enum ProductCategoryFilter {
        ALL(null),
        ELECTRONICS(com.ohmmycode.warrantytracker.model.ProductCategory.ELECTRONICS),
        PHONE(com.ohmmycode.warrantytracker.model.ProductCategory.PHONE),
        COMPUTER(com.ohmmycode.warrantytracker.model.ProductCategory.COMPUTER),
        ACCESSORIES(com.ohmmycode.warrantytracker.model.ProductCategory.ACCESSORIES),
        HOME_APPLIANCE(com.ohmmycode.warrantytracker.model.ProductCategory.HOME_APPLIANCE),
        GAMING(com.ohmmycode.warrantytracker.model.ProductCategory.GAMING),
        OTHER(com.ohmmycode.warrantytracker.model.ProductCategory.OTHER);

        private final com.ohmmycode.warrantytracker.model.ProductCategory category;

        ProductCategoryFilter(com.ohmmycode.warrantytracker.model.ProductCategory category) {
            this.category = category;
        }

        public com.ohmmycode.warrantytracker.model.ProductCategory getCategory() {
            return category;
        }
    }
}
