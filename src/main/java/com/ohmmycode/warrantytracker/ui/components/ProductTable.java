package com.ohmmycode.warrantytracker.ui.components;

import com.ohmmycode.warrantytracker.model.WarrantyStatus;
import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.model.AppSettings;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.service.WarrantyService;
import com.ohmmycode.warrantytracker.util.CurrencyFormatter;
import com.ohmmycode.warrantytracker.util.DateUtils;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.function.Consumer;

public class ProductTable extends TableView<ProductTable.ProductRow> {

    private final WarrantyService warrantyService;
    private final AppSettings settings;
    private Consumer<Product> onRowClick;

    public ProductTable(WarrantyService warrantyService, AppSettings settings) {
        this(warrantyService, settings, I18n.t("table.empty"));
    }

    public ProductTable(WarrantyService warrantyService, AppSettings settings, String emptyMessage) {
        this.warrantyService = warrantyService;
        this.settings = settings;
        getStyleClass().add("product-table");
        setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        setFixedCellSize(44);
        Label placeholder = new Label(emptyMessage);
        placeholder.getStyleClass().add("empty-state");
        placeholder.setWrapText(true);
        setPlaceholder(placeholder);
        buildColumns();
        setRowFactory(table -> {
            TableRow<ProductRow> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty() && onRowClick != null) {
                    onRowClick.accept(row.getItem().getProduct());
                }
            });
            return row;
        });
    }

    public void setOnRowDoubleClick(Consumer<Product> handler) {
        this.onRowClick = handler;
    }

    public void setProducts(java.util.List<Product> products) {
        ObservableList<ProductRow> rows = FXCollections.observableArrayList();
        for (Product product : products) {
            rows.add(new ProductRow(product));
        }
        setItems(rows);
    }

    private void buildColumns() {
        TableColumn<ProductRow, String> nameCol = new TableColumn<>(I18n.t("table.col.name"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<ProductRow, String> brandCol = new TableColumn<>(I18n.t("table.col.brand"));
        brandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));

        TableColumn<ProductRow, String> categoryCol = new TableColumn<>(I18n.t("table.col.category"));
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<ProductRow, String> purchaseCol = new TableColumn<>(I18n.t("table.col.purchase"));
        purchaseCol.setCellValueFactory(new PropertyValueFactory<>("purchaseDate"));

        TableColumn<ProductRow, String> warrantyCol = new TableColumn<>(I18n.t("table.col.warrantyEnd"));
        warrantyCol.setCellValueFactory(new PropertyValueFactory<>("warrantyEndDate"));

        TableColumn<ProductRow, WarrantyStatus> statusCol = new TableColumn<>(I18n.t("table.col.status"));
        statusCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getStatusValue()));
        statusCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(WarrantyStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(null);
                    setGraphic(new StatusBadge(status));
                }
            }
        });

        TableColumn<ProductRow, String> priceCol = new TableColumn<>(I18n.t("table.col.price"));
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        nameCol.setMinWidth(180);
        brandCol.setMinWidth(120);
        categoryCol.setMinWidth(130);
        purchaseCol.setMinWidth(120);
        warrantyCol.setMinWidth(130);
        statusCol.setMinWidth(140);
        priceCol.setMinWidth(110);

        getColumns().add(nameCol);
        getColumns().add(brandCol);
        getColumns().add(categoryCol);
        getColumns().add(purchaseCol);
        getColumns().add(warrantyCol);
        getColumns().add(statusCol);
        getColumns().add(priceCol);
    }

    public class ProductRow {
        private final Product product;
        private final SimpleStringProperty name = new SimpleStringProperty();
        private final SimpleStringProperty brand = new SimpleStringProperty();
        private final SimpleStringProperty category = new SimpleStringProperty();
        private final SimpleStringProperty purchaseDate = new SimpleStringProperty();
        private final SimpleStringProperty warrantyEndDate = new SimpleStringProperty();
        private final SimpleStringProperty price = new SimpleStringProperty();
        private final WarrantyStatus statusValue;

        public ProductRow(Product product) {
            this.product = product;
            name.set(product.getName());
            brand.set(product.getBrand() != null ? product.getBrand() : "");
            category.set(I18n.category(product.getCategory()));
            purchaseDate.set(DateUtils.formatDate(product.getPurchaseDate()));
            warrantyEndDate.set(DateUtils.formatDate(product.getWarrantyEndDate()));
            statusValue = warrantyService.getStatus(product, settings.getExpiringThresholdDays());
            price.set(product.getPrice() != null
                    ? CurrencyFormatter.format(product.getPrice(), product.getCurrency()) : "");
        }

        public Product getProduct() {
            return product;
        }

        public String getName() {
            return name.get();
        }

        public String getBrand() {
            return brand.get();
        }

        public String getCategory() {
            return category.get();
        }

        public String getPurchaseDate() {
            return purchaseDate.get();
        }

        public String getWarrantyEndDate() {
            return warrantyEndDate.get();
        }

        public WarrantyStatus getStatusValue() {
            return statusValue;
        }

        public String getPrice() {
            return price.get();
        }
    }
}
