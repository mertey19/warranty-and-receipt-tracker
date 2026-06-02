package com.ohmmycode.warrantytracker.ui;

import com.ohmmycode.warrantytracker.app.Main;
import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.ui.components.Sidebar;
import com.ohmmycode.warrantytracker.ui.components.StatusBadge;
import com.ohmmycode.warrantytracker.util.CurrencyFormatter;
import com.ohmmycode.warrantytracker.util.DateUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.nio.file.Path;
import java.util.function.Consumer;

public class ProductDetailView {

    private final Main.AppContext appContext;
    private final Consumer<Sidebar.NavItem> onNavigate;
    private final Consumer<Product> onEdit;
    private final VBox root;
    private Product product;

    private final Label titleLabel;
    private final Label daysLabel;
    private final HBox headerBox;
    private final GridPane detailsGrid;
    private final VBox timelineBox;
    private final ImageView imageView;
    private final Label imagePlaceholder;
    private final Label receiptInfo;
    private final Button openReceiptBtn;
    private final Button openLocationBtn;
    private final Button openImageBtn;

    public ProductDetailView(Main.AppContext appContext,
                             Consumer<Sidebar.NavItem> onNavigate,
                             Consumer<Product> onEdit) {
        this.appContext = appContext;
        this.onNavigate = onNavigate;
        this.onEdit = onEdit;

        root = new VBox(16);
        root.getStyleClass().add("product-detail-view");

        titleLabel = new Label();
        titleLabel.getStyleClass().add("view-title");
        titleLabel.setWrapText(true);

        daysLabel = new Label();
        daysLabel.getStyleClass().add("days-remaining");
        daysLabel.setWrapText(true);

        detailsGrid = new GridPane();
        detailsGrid.setHgap(16);
        detailsGrid.setVgap(10);

        timelineBox = new VBox(8);
        timelineBox.getStyleClass().add("timeline-box");

        imageView = new ImageView();
        imageView.setFitWidth(240);
        imageView.setFitHeight(180);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.getStyleClass().add("product-image-preview");

        imagePlaceholder = new Label(I18n.t("detail.image.none"));
        imagePlaceholder.getStyleClass().add("empty-state");
        imagePlaceholder.setWrapText(true);

        receiptInfo = new Label();
        receiptInfo.getStyleClass().add("list-meta");
        receiptInfo.setWrapText(true);

        Button backBtn = new Button(I18n.t("detail.back"));
        backBtn.getStyleClass().add("secondary-button");
        backBtn.setOnAction(e -> onNavigate.accept(Sidebar.NavItem.PRODUCTS));

        Button editBtn = new Button(I18n.t("detail.edit"));
        editBtn.getStyleClass().add("primary-button");
        editBtn.setOnAction(e -> {
            if (product != null) {
                onEdit.accept(product);
            }
        });

        Button deleteBtn = new Button(I18n.t("detail.delete"));
        deleteBtn.getStyleClass().add("danger-button");
        deleteBtn.setOnAction(e -> deleteProduct());

        openReceiptBtn = new Button(I18n.t("detail.openReceipt"));
        openReceiptBtn.getStyleClass().add("secondary-button");
        openReceiptBtn.setDisable(true);
        openReceiptBtn.setOnAction(e -> openFile(product != null ? product.getReceiptPath() : null,
                I18n.t("detail.noFile.message")));

        openLocationBtn = new Button(I18n.t("detail.openLocation"));
        openLocationBtn.getStyleClass().add("secondary-button");
        openLocationBtn.setDisable(true);
        openLocationBtn.setOnAction(e -> openLocation(product != null ? product.getReceiptPath() : null));

        openImageBtn = new Button(I18n.t("detail.openImage"));
        openImageBtn.getStyleClass().add("secondary-button");
        openImageBtn.setDisable(true);
        openImageBtn.setOnAction(e -> openFile(product != null ? product.getImagePath() : null,
                I18n.t("detail.noImage.message")));

        FlowPane actions = new FlowPane(12, 10, backBtn, editBtn, deleteBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        headerBox = new HBox(16, titleLabel, daysLabel);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(titleLabel, Priority.ALWAYS);

        VBox attachments = new VBox(12);
        attachments.getStyleClass().add("section-card");
        attachments.setPadding(new Insets(16));
        Label attachTitle = new Label(I18n.t("detail.attachments"));
        attachTitle.getStyleClass().add("section-title");
        FlowPane attachmentActions = new FlowPane(8, 8, openReceiptBtn, openLocationBtn, openImageBtn);
        attachmentActions.setAlignment(Pos.CENTER_LEFT);
        attachments.getChildren().addAll(attachTitle, imageView, imagePlaceholder, receiptInfo, attachmentActions);

        HBox content = new HBox(24);
        VBox left = new VBox(16, detailsGrid, timelineBox);
        HBox.setHgrow(left, Priority.ALWAYS);
        content.getChildren().addAll(left, attachments);

        ScrollPane scroll = new ScrollPane(new VBox(16, headerBox, actions, content));
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-pane");

        root.getChildren().add(scroll);
    }

    public VBox getRoot() {
        return root;
    }

    public void setProduct(Product product) {
        this.product = product;
        if (product == null) {
            titleLabel.setText("");
            daysLabel.setText("");
            detailsGrid.getChildren().clear();
            timelineBox.getChildren().clear();
            imageView.setImage(null);
            imageView.setVisible(false);
            imageView.setManaged(false);
            imagePlaceholder.setVisible(true);
            imagePlaceholder.setManaged(true);
            receiptInfo.setText(I18n.t("detail.receipt.none"));
            openReceiptBtn.setDisable(true);
            openLocationBtn.setDisable(true);
            openImageBtn.setDisable(true);
            return;
        }

        titleLabel.setText(product.getName());
        var status = appContext.getWarrantyService()
                .getStatus(product, appContext.getSettings().getExpiringThresholdDays());

        headerBox.getChildren().clear();
        headerBox.getChildren().addAll(titleLabel, new StatusBadge(status), daysLabel);

        long days = appContext.getWarrantyService().daysRemaining(product);
        if (days >= 0) {
            daysLabel.setText(I18n.t("detail.daysRemaining", String.valueOf(days)));
        } else {
            daysLabel.setText(I18n.t("detail.daysExpired", String.valueOf(Math.abs(days))));
        }

        buildDetailsGrid(product);
        buildTimeline(product);

        boolean hasImage = product.getImagePath() != null
                && appContext.getFileStorageService().fileExists(product.getImagePath());
        if (hasImage) {
            imageView.setImage(new Image(Path.of(product.getImagePath()).toUri().toString(), true));
            imageView.setVisible(true);
            imageView.setManaged(true);
            imagePlaceholder.setVisible(false);
            imagePlaceholder.setManaged(false);
        } else {
            imageView.setImage(null);
            imageView.setVisible(false);
            imageView.setManaged(false);
            imagePlaceholder.setVisible(true);
            imagePlaceholder.setManaged(true);
        }

        boolean hasReceipt = false;
        if (product.getReceiptPath() != null) {
            hasReceipt = appContext.getFileStorageService().fileExists(product.getReceiptPath());
            receiptInfo.setText(Path.of(product.getReceiptPath()).getFileName()
                    + (hasReceipt ? "" : " " + I18n.t("detail.receipt.missing")));
        } else {
            receiptInfo.setText(I18n.t("detail.receipt.none"));
        }
        openReceiptBtn.setDisable(!hasReceipt);
        openLocationBtn.setDisable(!hasReceipt);
        openImageBtn.setDisable(!hasImage);
    }

    private void buildDetailsGrid(Product product) {
        detailsGrid.getChildren().clear();
        int row = 0;
        addDetailRow(row++, I18n.t("detail.label.brand"), product.getBrand());
        addDetailRow(row++, I18n.t("detail.label.model"), product.getModel());
        addDetailRow(row++, I18n.t("detail.label.serial"), product.getSerialNumber());
        addDetailRow(row++, I18n.t("detail.label.category"), I18n.category(product.getCategory()));
        addDetailRow(row++, I18n.t("detail.label.store"), product.getStore());
        addDetailRow(row++, I18n.t("detail.label.purchaseDate"), DateUtils.formatDate(product.getPurchaseDate()));
        addDetailRow(row++, I18n.t("detail.label.warranty"),
                I18n.t("detail.warrantyMonths", String.valueOf(product.getWarrantyMonths())));
        addDetailRow(row++, I18n.t("detail.label.warrantyEnd"), DateUtils.formatDate(product.getWarrantyEndDate()));
        addDetailRow(row++, I18n.t("detail.label.price"), product.getPrice() != null
                ? CurrencyFormatter.format(product.getPrice(), product.getCurrency()) : I18n.t("common.none"));
        addDetailRow(row++, I18n.t("detail.label.notes"), product.getNotes());
    }

    private void addDetailRow(int row, String label, String value) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("detail-label");
        Label val = new Label(value != null && !value.isBlank() ? value : I18n.t("common.none"));
        val.getStyleClass().add("detail-value");
        val.setWrapText(true);
        detailsGrid.add(lbl, 0, row);
        detailsGrid.add(val, 1, row);
        GridPane.setHgrow(val, Priority.ALWAYS);
    }

    private void buildTimeline(Product product) {
        timelineBox.getChildren().clear();
        Label title = new Label(I18n.t("detail.timeline.title"));
        title.getStyleClass().add("section-title");

        HBox timeline = new HBox(0);
        timeline.setAlignment(Pos.CENTER_LEFT);
        timeline.getStyleClass().add("warranty-timeline");

        VBox start = timelinePoint(I18n.t("detail.timeline.purchase"), DateUtils.formatDate(product.getPurchaseDate()));
        Region line = new Region();
        line.getStyleClass().add("timeline-line");
        HBox.setHgrow(line, Priority.ALWAYS);
        VBox end = timelinePoint(I18n.t("detail.timeline.warrantyEnd"), DateUtils.formatDate(product.getWarrantyEndDate()));

        timeline.getChildren().addAll(start, line, end);
        timelineBox.getChildren().addAll(title, timeline);
    }

    private VBox timelinePoint(String label, String date) {
        VBox box = new VBox(4);
        box.setAlignment(Pos.CENTER);
        Label lbl = new Label(label);
        lbl.getStyleClass().add("timeline-label");
        Label dt = new Label(date);
        dt.getStyleClass().add("timeline-date");
        box.getChildren().addAll(lbl, dt);
        return box;
    }

    private void deleteProduct() {
        if (product == null) {
            return;
        }
        if (!MainWindow.confirm(I18n.t("detail.delete.title"),
                I18n.t("detail.delete.confirm", product.getName()))) {
            return;
        }
        try {
            appContext.getProductService().delete(product.getId());
            onNavigate.accept(Sidebar.NavItem.PRODUCTS);
        } catch (Exception e) {
            MainWindow.showError(I18n.t("detail.delete.error.title"),
                    I18n.t("detail.delete.error", e.getMessage()));
        }
    }

    private void openFile(String path, String emptyMessage) {
        if (path == null || path.isBlank()) {
            MainWindow.showError(I18n.t("detail.noFile.title"), emptyMessage);
            return;
        }
        try {
            appContext.getFileStorageService().openFile(path);
        } catch (Exception e) {
            MainWindow.showError(I18n.t("detail.open.error.title"), e.getMessage());
        }
    }

    private void openLocation(String path) {
        if (path == null || path.isBlank()) {
            MainWindow.showError(I18n.t("detail.noFile.title"), I18n.t("detail.noFile.message"));
            return;
        }
        try {
            appContext.getFileStorageService().openFileLocation(path);
        } catch (Exception e) {
            MainWindow.showError(I18n.t("detail.open.error.title"), e.getMessage());
        }
    }
}
