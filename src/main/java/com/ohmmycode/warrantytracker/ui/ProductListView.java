package com.ohmmycode.warrantytracker.ui;

import com.ohmmycode.warrantytracker.app.Main;
import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.model.WarrantyStatus;
import com.ohmmycode.warrantytracker.service.ProductService;
import com.ohmmycode.warrantytracker.ui.components.ProductTable;
import com.ohmmycode.warrantytracker.ui.components.Sidebar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.function.Consumer;

public class ProductListView {

    private final Main.AppContext appContext;
    private final Consumer<Product> onProductClick;
    private final Consumer<Sidebar.NavItem> onNavigate;
    private final VBox root;
    private final ProductTable productTable;
    private final TextField searchField;
    private final ComboBox<ProductService.ProductCategoryFilter> categoryFilter;
    private final ComboBox<StatusFilter> statusFilter;
    private final ComboBox<ProductService.SortField> sortField;
    private final ComboBox<Boolean> sortOrder;
    private final Label resultLabel;
    private final Button viewButton;
    private boolean suppressRefresh;

    public ProductListView(Main.AppContext appContext,
                           Consumer<Product> onProductClick,
                           Consumer<Sidebar.NavItem> onNavigate) {
        this.appContext = appContext;
        this.onProductClick = onProductClick;
        this.onNavigate = onNavigate;

        root = new VBox(16);
        root.getStyleClass().add("product-list-view");

        Label title = new Label(I18n.t("list.title"));
        title.getStyleClass().add("view-title");

        resultLabel = new Label();
        resultLabel.getStyleClass().add("list-meta");

        Button addButton = new Button(I18n.t("list.add"));
        addButton.getStyleClass().add("primary-button");
        addButton.setOnAction(e -> onNavigate.accept(Sidebar.NavItem.ADD_PRODUCT));

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        HBox header = new HBox(12, title, headerSpacer, resultLabel, addButton);
        header.setAlignment(Pos.CENTER_LEFT);

        FlowPane toolbar = new FlowPane(10, 10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("filter-bar");

        searchField = new TextField();
        searchField.setPromptText(I18n.t("list.search.prompt"));
        searchField.getStyleClass().add("search-field");
        searchField.setPrefWidth(320);
        searchField.setMinWidth(240);
        searchField.textProperty().addListener((obs, old, val) -> refresh());

        categoryFilter = new ComboBox<>();
        categoryFilter.getItems().addAll(ProductService.ProductCategoryFilter.values());
        categoryFilter.setValue(ProductService.ProductCategoryFilter.ALL);
        categoryFilter.getStyleClass().add("form-input");
        categoryFilter.setPrefWidth(170);
        categoryFilter.setConverter(new StringConverter<>() {
            @Override
            public String toString(ProductService.ProductCategoryFilter filter) {
                if (filter == null || filter == ProductService.ProductCategoryFilter.ALL) {
                    return I18n.t("filter.allCategories");
                }
                return I18n.category(filter.getCategory());
            }

            @Override
            public ProductService.ProductCategoryFilter fromString(String string) {
                return null;
            }
        });
        categoryFilter.setOnAction(e -> refresh());

        statusFilter = new ComboBox<>();
        StatusFilter allStatuses = new StatusFilter(null);
        statusFilter.getItems().add(allStatuses);
        for (WarrantyStatus status : WarrantyStatus.values()) {
            statusFilter.getItems().add(new StatusFilter(status));
        }
        statusFilter.setValue(allStatuses);
        statusFilter.getStyleClass().add("form-input");
        statusFilter.setPrefWidth(160);
        statusFilter.setConverter(new StringConverter<>() {
            @Override
            public String toString(StatusFilter filter) {
                return filter == null || filter.status() == null
                        ? I18n.t("filter.allStatuses") : I18n.status(filter.status());
            }

            @Override
            public StatusFilter fromString(String string) {
                return null;
            }
        });
        statusFilter.setOnAction(e -> refresh());

        sortField = new ComboBox<>();
        sortField.getItems().addAll(ProductService.SortField.values());
        sortField.setValue(ProductService.SortField.PURCHASE_DATE);
        sortField.getStyleClass().add("form-input");
        sortField.setPrefWidth(180);
        sortField.setConverter(new StringConverter<>() {
            @Override
            public String toString(ProductService.SortField field) {
                return field == null ? "" : I18n.t("sort." + field.name());
            }

            @Override
            public ProductService.SortField fromString(String string) {
                return null;
            }
        });
        sortField.setOnAction(e -> refresh());

        sortOrder = new ComboBox<>();
        sortOrder.getItems().addAll(Boolean.FALSE, Boolean.TRUE);
        sortOrder.setValue(Boolean.FALSE);
        sortOrder.getStyleClass().add("form-input");
        sortOrder.setPrefWidth(140);
        sortOrder.setConverter(new StringConverter<>() {
            @Override
            public String toString(Boolean ascending) {
                return Boolean.TRUE.equals(ascending) ? I18n.t("sort.ascending") : I18n.t("sort.descending");
            }

            @Override
            public Boolean fromString(String string) {
                return Boolean.FALSE;
            }
        });
        sortOrder.setOnAction(e -> refresh());

        Button clearButton = new Button(I18n.t("list.clearFilters"));
        clearButton.getStyleClass().add("secondary-button");
        clearButton.setOnAction(e -> clearFilters());

        toolbar.getChildren().addAll(searchField, categoryFilter, statusFilter,
                sortField, sortOrder, clearButton);

        productTable = new ProductTable(appContext.getWarrantyService(), appContext.getSettings(),
                I18n.t("list.empty"));
        productTable.setOnRowDoubleClick(onProductClick);
        VBox.setVgrow(productTable, Priority.ALWAYS);

        viewButton = new Button(I18n.t("list.viewSelected"));
        viewButton.getStyleClass().add("secondary-button");
        viewButton.setDisable(true);
        productTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, row) -> viewButton.setDisable(row == null));
        viewButton.setOnAction(e -> {
            ProductTable.ProductRow row = productTable.getSelectionModel().getSelectedItem();
            if (row != null) {
                onProductClick.accept(row.getProduct());
            }
        });

        HBox footer = new HBox(12, viewButton);
        footer.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(header, toolbar, productTable, footer);
    }

    public VBox getRoot() {
        return root;
    }

    public void refresh() {
        if (suppressRefresh) {
            return;
        }
        try {
            boolean ascending = Boolean.TRUE.equals(sortOrder.getValue());
            StatusFilter selectedStatus = statusFilter.getValue();
            var products = appContext.getProductService().search(
                    searchField.getText(),
                    categoryFilter.getValue(),
                    selectedStatus != null ? selectedStatus.status() : null,
                    sortField.getValue(),
                    ascending,
                    appContext.getSettings());
            productTable.setProducts(products);
            resultLabel.setText(I18n.t("list.resultCount", String.valueOf(products.size())));
        } catch (Exception e) {
            MainWindow.showError(I18n.t("list.error.title"), I18n.t("list.error.load", e.getMessage()));
        }
    }

    private void clearFilters() {
        suppressRefresh = true;
        searchField.clear();
        categoryFilter.setValue(ProductService.ProductCategoryFilter.ALL);
        statusFilter.setValue(statusFilter.getItems().get(0));
        sortField.setValue(ProductService.SortField.PURCHASE_DATE);
        sortOrder.setValue(Boolean.FALSE);
        suppressRefresh = false;
        refresh();
    }

    private record StatusFilter(WarrantyStatus status) {
    }
}
