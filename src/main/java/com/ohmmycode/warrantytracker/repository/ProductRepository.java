package com.ohmmycode.warrantytracker.repository;

import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.model.ProductCategory;
import com.ohmmycode.warrantytracker.util.DateUtils;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductRepository {

    private final DatabaseManager databaseManager;

    public ProductRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public Product save(Product product) throws SQLException {
        if (product.getId() == null) {
            return insert(product);
        }
        return update(product);
    }

    private Product insert(Product product) throws SQLException {
        String sql = """
                INSERT INTO products (name, brand, model, serial_number, category, store,
                    purchase_date, warranty_months, warranty_end_date, price, currency,
                    notes, receipt_path, image_path, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        LocalDateTime now = LocalDateTime.now();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindProduct(ps, product, now);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    product.setId(keys.getLong(1));
                }
            }
            product.setCreatedAt(now);
            product.setUpdatedAt(now);
            return product;
        }
    }

    private Product update(Product product) throws SQLException {
        String sql = """
                UPDATE products SET name=?, brand=?, model=?, serial_number=?, category=?,
                    store=?, purchase_date=?, warranty_months=?, warranty_end_date=?,
                    price=?, currency=?, notes=?, receipt_path=?, image_path=?, updated_at=?
                WHERE id=?
                """;

        LocalDateTime now = LocalDateTime.now();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = bindProductFields(ps, product);
            ps.setString(i++, now.toString());
            ps.setLong(i, product.getId());
            ps.executeUpdate();
            product.setUpdatedAt(now);
            return product;
        }
    }

    private void bindProduct(PreparedStatement ps, Product product, LocalDateTime now) throws SQLException {
        int i = bindProductFields(ps, product);
        ps.setString(i++, now.toString());
        ps.setString(i, now.toString());
    }

    private int bindProductFields(PreparedStatement ps, Product product) throws SQLException {
        ps.setString(1, product.getName());
        ps.setString(2, product.getBrand());
        ps.setString(3, product.getModel());
        ps.setString(4, product.getSerialNumber());
        ps.setString(5, product.getCategory().name());
        ps.setString(6, product.getStore());
        ps.setString(7, DateUtils.formatIso(product.getPurchaseDate()));
        ps.setInt(8, product.getWarrantyMonths());
        ps.setString(9, DateUtils.formatIso(product.getWarrantyEndDate()));
        ps.setBigDecimal(10, product.getPrice());
        ps.setString(11, product.getCurrency());
        ps.setString(12, product.getNotes());
        ps.setString(13, product.getReceiptPath());
        ps.setString(14, product.getImagePath());
        return 15;
    }

    public Optional<Product> findById(long id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Product> findAll() throws SQLException {
        String sql = "SELECT * FROM products ORDER BY created_at DESC";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Product> products = new ArrayList<>();
            while (rs.next()) {
                products.add(mapRow(rs));
            }
            return products;
        }
    }

    public void deleteById(long id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public List<Product> findExpiringBefore(LocalDate date) throws SQLException {
        String sql = """
                SELECT * FROM products
                WHERE warranty_end_date <= ?
                ORDER BY warranty_end_date ASC
                """;
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, DateUtils.formatIso(date));
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
                return products;
            }
        }
    }

    public List<Product> findRecentlyAdded(int limit) throws SQLException {
        String sql = "SELECT * FROM products ORDER BY created_at DESC LIMIT ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
                return products;
            }
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        product.setBrand(rs.getString("brand"));
        product.setModel(rs.getString("model"));
        product.setSerialNumber(rs.getString("serial_number"));
        product.setCategory(ProductCategory.fromString(rs.getString("category")));
        product.setStore(rs.getString("store"));
        product.setPurchaseDate(DateUtils.parseIso(rs.getString("purchase_date")));
        product.setWarrantyMonths(rs.getInt("warranty_months"));
        product.setWarrantyEndDate(DateUtils.parseIso(rs.getString("warranty_end_date")));
        BigDecimal price = rs.getBigDecimal("price");
        product.setPrice(price);
        product.setCurrency(rs.getString("currency"));
        product.setNotes(rs.getString("notes"));
        product.setReceiptPath(rs.getString("receipt_path"));
        product.setImagePath(rs.getString("image_path"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) {
            product.setCreatedAt(LocalDateTime.parse(createdAt));
        }
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) {
            product.setUpdatedAt(LocalDateTime.parse(updatedAt));
        }
        return product;
    }
}
