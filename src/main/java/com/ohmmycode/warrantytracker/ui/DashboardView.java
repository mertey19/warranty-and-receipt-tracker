package com.ohmmycode.warrantytracker.ui;

import com.ohmmycode.warrantytracker.app.Main;
import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.model.ProductCategory;
import com.ohmmycode.warrantytracker.service.DashboardService;
import com.ohmmycode.warrantytracker.ui.components.Sidebar;
import com.ohmmycode.warrantytracker.ui.components.StatusBadge;
import com.ohmmycode.warrantytracker.util.CurrencyFormatter;
import com.ohmmycode.warrantytracker.util.DateUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Map;
import java.util.function.Consumer;

public class DashboardView {

    private final Main.AppContext appContext;
    private final Consumer<Product> onProductClick;
    private final Consumer<Sidebar.NavItem> onNavigate;
    private final VBox root;
    private final GridPane statsGrid;
    private final VBox recentBox;
    private final VBox expiringBox;
    private final VBox categoryBox;
    private final Label warningLabel;

    public DashboardView(Main.AppContext appContext,
                         Consumer<Product> onProductClick,
                         Consumer<Sidebar.NavItem> onNavigate) {
        this.appContext = appContext;
        this.onProductClick = onProductClick;
        this.onNavigate = onNavigate;

        root = new VBox(20);
        root.getStyleClass().add("dashboard-view");

        Label title = new Label(I18n.t("dashboard.title"));
        title.getStyleClass().add("view-title");

        warningLabel = new Label();
        warningLabel.getStyleClass().add("warning-banner");
        warningLabel.setVisible(false);
        warningLabel.setManaged(false);

        statsGrid = new GridPane();
        statsGrid.setHgap(16);
        statsGrid.setVgap(16);

        recentBox = sectionBox(I18n.t("dashboard.recentlyAdded"));
        expiringBox = sectionBox(I18n.t("dashboard.nextExpirations"));
        categoryBox = sectionBox(I18n.t("dashboard.productsByCategory"));

        HBox listsRow = new HBox(16, recentBox, expiringBox);
        HBox.setHgrow(recentBox, Priority.ALWAYS);
        HBox.setHgrow(expiringBox, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane();
        VBox content = new VBox(20, title, warningLabel, statsGrid, listsRow, categoryBox);
        content.setPadding(new Insets(0));
        scroll.setContent(content);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-pane");

        root.getChildren().add(scroll);
    }

    public VBox getRoot() {
        return root;
    }

    public void refresh() {
        try {
            DashboardService.DashboardStats stats =
                    appContext.getDashboardService().getStats(appContext.getSettings());
            buildStatsCards(stats);
            buildRecentList(stats.recentlyAdded());
            buildExpiringList(stats.nextExpirations());
            buildCategoryChart(stats.categoryCounts());

            if (stats.expiringSoon() > 0) {
                warningLabel.setText(I18n.t("dashboard.warning", stats.expiringSoon()));
                warningLabel.setVisible(true);
                warningLabel.setManaged(true);
            } else {
                warningLabel.setVisible(false);
                warningLabel.setManaged(false);
            }
        } catch (Exception e) {
            MainWindow.showError(I18n.t("dashboard.error.title"),
                    I18n.t("dashboard.error.load", e.getMessage()));
        }
    }

    private void buildStatsCards(DashboardService.DashboardStats stats) {
        statsGrid.getChildren().clear();
        addStatCard(0, I18n.t("dashboard.stat.total"), String.valueOf(stats.totalProducts()), "stat-total");
        addStatCard(1, I18n.t("dashboard.stat.active"), String.valueOf(stats.activeWarranties()), "stat-active");
        addStatCard(2, I18n.t("dashboard.stat.expiring"), String.valueOf(stats.expiringSoon()), "stat-expiring");
        addStatCard(3, I18n.t("dashboard.stat.expired"), String.valueOf(stats.expired()), "stat-expired");
        addStatCard(4, I18n.t("dashboard.stat.totalValue"), CurrencyFormatter.format(
                stats.totalPurchaseValue(), appContext.getSettings().getDefaultCurrency()), "stat-total-value");
    }

    private void addStatCard(int index, String label, String value, String styleClass) {
        VBox card = new VBox(8);
        card.getStyleClass().addAll("stat-card", styleClass);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER_LEFT);

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");

        Label titleLabel = new Label(label);
        titleLabel.getStyleClass().add("stat-label");

        card.getChildren().addAll(valueLabel, titleLabel);
        statsGrid.add(card, index % 3, index / 3);
    }

    private void buildRecentList(java.util.List<Product> products) {
        recentBox.getChildren().set(1, listContent(products, I18n.t("dashboard.empty.noProducts")));
    }

    private void buildExpiringList(java.util.List<Product> products) {
        expiringBox.getChildren().set(1, listContent(products, I18n.t("dashboard.empty.noExpirations")));
    }

    private VBox listContent(java.util.List<Product> products, String emptyMessage) {
        VBox box = new VBox(8);
        if (products.isEmpty()) {
            Label empty = new Label(emptyMessage);
            empty.getStyleClass().add("empty-state");
            Button addBtn = new Button(I18n.t("dashboard.addProduct"));
            addBtn.getStyleClass().add("primary-button");
            addBtn.setOnAction(e -> onNavigate.accept(Sidebar.NavItem.ADD_PRODUCT));
            box.getChildren().addAll(empty, addBtn);
            return box;
        }
        for (Product product : products) {
            HBox row = new HBox(12);
            row.getStyleClass().add("list-row");
            row.setAlignment(Pos.CENTER_LEFT);

            VBox info = new VBox(2);
            Label name = new Label(product.getName());
            name.getStyleClass().add("list-title");
            Label meta = new Label(DateUtils.formatDate(product.getWarrantyEndDate()));
            meta.getStyleClass().add("list-meta");
            info.getChildren().addAll(name, meta);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            StatusBadge badge = new StatusBadge(appContext.getWarrantyService()
                    .getStatus(product, appContext.getSettings().getExpiringThresholdDays()));

            Button viewBtn = new Button(I18n.t("dashboard.view"));
            viewBtn.getStyleClass().add("secondary-button");
            viewBtn.setOnAction(e -> onProductClick.accept(product));

            row.getChildren().addAll(info, spacer, badge, viewBtn);
            box.getChildren().add(row);
        }
        return box;
    }

    private void buildCategoryChart(Map<ProductCategory, Integer> counts) {
        VBox box = new VBox(8);
        int max = counts.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        for (ProductCategory category : ProductCategory.values()) {
            int count = counts.getOrDefault(category, 0);
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);

            Label label = new Label(I18n.category(category));
            label.setMinWidth(140);

            Region bar = new Region();
            bar.getStyleClass().add("category-bar");
            bar.setPrefHeight(16);
            double width = max == 0 ? 0 : (count * 200.0 / max);
            bar.setPrefWidth(Math.max(width, count > 0 ? 20 : 0));

            Label countLabel = new Label(String.valueOf(count));
            countLabel.getStyleClass().add("list-meta");

            row.getChildren().addAll(label, bar, countLabel);
            box.getChildren().add(row);
        }
        categoryBox.getChildren().set(1, box);
    }

    private VBox sectionBox(String title) {
        VBox box = new VBox(12);
        box.getStyleClass().add("section-card");
        box.setPadding(new Insets(16));
        Label label = new Label(title);
        label.getStyleClass().add("section-title");
        VBox content = new VBox();
        box.getChildren().addAll(label, content);
        return box;
    }
}
