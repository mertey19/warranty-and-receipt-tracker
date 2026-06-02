package com.ohmmycode.warrantytracker.service;

import com.ohmmycode.warrantytracker.model.AppSettings;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.model.ProductCategory;
import com.ohmmycode.warrantytracker.model.WarrantyStatus;
import com.ohmmycode.warrantytracker.repository.ProductRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class DashboardService {

    private final ProductRepository productRepository;
    private final WarrantyService warrantyService;

    public DashboardService(ProductRepository productRepository, WarrantyService warrantyService) {
        this.productRepository = productRepository;
        this.warrantyService = warrantyService;
    }

    public DashboardStats getStats(AppSettings settings) throws SQLException {
        List<Product> products = productRepository.findAll();
        int total = products.size();
        int active = 0;
        int expiringSoon = 0;
        int expired = 0;
        BigDecimal totalValue = BigDecimal.ZERO;

        Map<ProductCategory, Integer> categoryCounts = new EnumMap<>(ProductCategory.class);
        for (ProductCategory category : ProductCategory.values()) {
            categoryCounts.put(category, 0);
        }

        for (Product product : products) {
            WarrantyStatus status = warrantyService.getStatus(product, settings.getExpiringThresholdDays());
            switch (status) {
                case ACTIVE -> active++;
                case EXPIRING_SOON -> expiringSoon++;
                case EXPIRED -> expired++;
            }
            if (product.getPrice() != null) {
                totalValue = totalValue.add(product.getPrice());
            }
            categoryCounts.merge(product.getCategory(), 1, Integer::sum);
        }

        List<Product> recentlyAdded = productRepository.findRecentlyAdded(5);
        List<Product> nextExpirations = products.stream()
                .filter(p -> warrantyService.getStatus(p, settings.getExpiringThresholdDays())
                        != WarrantyStatus.EXPIRED)
                .sorted(Comparator.comparing(Product::getWarrantyEndDate))
                .limit(5)
                .toList();

        return new DashboardStats(total, active, expiringSoon, expired, totalValue,
                categoryCounts, recentlyAdded, nextExpirations);
    }

    public record DashboardStats(
            int totalProducts,
            int activeWarranties,
            int expiringSoon,
            int expired,
            BigDecimal totalPurchaseValue,
            Map<ProductCategory, Integer> categoryCounts,
            List<Product> recentlyAdded,
            List<Product> nextExpirations
    ) {
    }
}
