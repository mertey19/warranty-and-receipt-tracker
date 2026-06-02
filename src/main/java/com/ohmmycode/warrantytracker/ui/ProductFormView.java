package com.ohmmycode.warrantytracker.ui;

import com.ohmmycode.warrantytracker.app.Main;
import com.ohmmycode.warrantytracker.exception.ProductValidationException;
import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.model.ProductCategory;
import com.ohmmycode.warrantytracker.ui.components.FormField;
import com.ohmmycode.warrantytracker.ui.components.Sidebar;
import com.ohmmycode.warrantytracker.util.DateUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Locale;
import java.util.function.Consumer;

public class ProductFormView {

    private final Main.AppContext appContext;
    private final Consumer<Product> onSaved;
    private final Consumer<Sidebar.NavItem> onNavigate;
    private final VBox root;

    private Product editingProduct;
    private Path receiptSource;
    private Path imageSource;

    private final FormField nameField;
    private final FormField brandField;
    private final FormField modelField;
    private final FormField serialField;
    private final FormField storeField;
    private final FormField priceField;
    private final FormField currencyField;
    private final ComboBox<ProductCategory> categoryBox;
    private final DatePicker purchaseDatePicker;
    private final Spinner<Integer> warrantySpinner;
    private final Label warrantyEndLabel;
    private final TextArea notesArea;
    private final Label receiptLabel;
    private final Label imageLabel;
    private final Label titleLabel;

    public ProductFormView(Main.AppContext appContext,
                           Product product,
                           Consumer<Product> onSaved,
                           Consumer<Sidebar.NavItem> onNavigate) {
        this.appContext = appContext;
        this.onSaved = onSaved;
        this.onNavigate = onNavigate;
        this.editingProduct = product;

        root = new VBox(16);
        root.getStyleClass().add("product-form-view");

        titleLabel = new Label(I18n.t("form.add.title"));
        titleLabel.getStyleClass().add("view-title");

        nameField = new FormField(I18n.t("form.label.name"), true);
        brandField = new FormField(I18n.t("form.label.brand"));
        modelField = new FormField(I18n.t("form.label.model"));
        serialField = new FormField(I18n.t("form.label.serial"));
        storeField = new FormField(I18n.t("form.label.store"));

        categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(ProductCategory.values());
        categoryBox.setValue(ProductCategory.OTHER);
        categoryBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(ProductCategory category) {
                return I18n.category(category);
            }

            @Override
            public ProductCategory fromString(String string) {
                return null;
            }
        });
        categoryBox.getStyleClass().add("form-input");
        categoryBox.setMaxWidth(Double.MAX_VALUE);

        purchaseDatePicker = new DatePicker(LocalDate.now());
        purchaseDatePicker.getStyleClass().add("form-input");
        purchaseDatePicker.setMaxWidth(Double.MAX_VALUE);
        purchaseDatePicker.valueProperty().addListener((obs, o, n) -> updateWarrantyEnd());

        warrantySpinner = new Spinner<>(1, 120, 12);
        warrantySpinner.setEditable(true);
        warrantySpinner.getStyleClass().add("form-input");
        warrantySpinner.setMaxWidth(Double.MAX_VALUE);
        warrantySpinner.valueProperty().addListener((obs, o, n) -> updateWarrantyEnd());

        warrantyEndLabel = new Label();
        warrantyEndLabel.getStyleClass().add("computed-label");
        warrantyEndLabel.setMaxWidth(Double.MAX_VALUE);

        priceField = new FormField(I18n.t("form.label.price"));
        currencyField = new FormField(I18n.t("form.label.currency"));
        currencyField.setText(appContext.getSettings().getDefaultCurrency());

        notesArea = new TextArea();
        notesArea.setPromptText(I18n.t("form.notes.prompt"));
        notesArea.setPrefRowCount(3);
        notesArea.getStyleClass().add("form-input");
        notesArea.setMaxWidth(Double.MAX_VALUE);

        receiptLabel = new Label(I18n.t("form.receipt.none"));
        receiptLabel.getStyleClass().add("file-label");
        receiptLabel.setWrapText(true);
        imageLabel = new Label(I18n.t("form.image.none"));
        imageLabel.getStyleClass().add("file-label");
        imageLabel.setWrapText(true);

        Button selectReceiptBtn = new Button(I18n.t("form.selectReceipt"));
        selectReceiptBtn.getStyleClass().add("secondary-button");
        selectReceiptBtn.setOnAction(e -> selectFile(true));

        Button selectImageBtn = new Button(I18n.t("form.selectImage"));
        selectImageBtn.getStyleClass().add("secondary-button");
        selectImageBtn.setOnAction(e -> selectFile(false));

        GridPane detailsGrid = createFormGrid();
        addField(detailsGrid, 0, 0, nameField);
        addField(detailsGrid, 1, 0, labeledControl(I18n.t("form.label.category"), categoryBox));
        addField(detailsGrid, 0, 1, brandField);
        addField(detailsGrid, 1, 1, modelField);
        addField(detailsGrid, 0, 2, serialField);
        addField(detailsGrid, 1, 2, storeField);

        GridPane warrantyGrid = createFormGrid();
        addField(warrantyGrid, 0, 0, labeledControl(I18n.t("form.label.purchaseDate"), purchaseDatePicker, true));
        addField(warrantyGrid, 1, 0, labeledControl(I18n.t("form.label.warrantyMonths"), warrantySpinner, true));
        addField(warrantyGrid, 0, 1, labeledControl(I18n.t("form.label.warrantyEnd"), warrantyEndLabel));
        addField(warrantyGrid, 1, 1, priceField);
        addField(warrantyGrid, 0, 2, currencyField);
        VBox notesField = labeledControl(I18n.t("form.label.notes"), notesArea);
        warrantyGrid.add(notesField, 0, 3, 2, 1);
        GridPane.setHgrow(notesField, Priority.ALWAYS);

        HBox receiptBox = new HBox(12, selectReceiptBtn, receiptLabel);
        receiptBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(receiptLabel, Priority.ALWAYS);

        HBox imageBox = new HBox(12, selectImageBtn, imageLabel);
        imageBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(imageLabel, Priority.ALWAYS);

        GridPane filesGrid = createFormGrid();
        addField(filesGrid, 0, 0, labeledControl(I18n.t("form.label.receipt"), receiptBox));
        addField(filesGrid, 1, 0, labeledControl(I18n.t("form.label.image"), imageBox));

        Button saveBtn = new Button(I18n.t("form.save"));
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> save());

        Button cancelBtn = new Button(I18n.t("common.cancel"));
        cancelBtn.getStyleClass().add("secondary-button");
        cancelBtn.setOnAction(e -> {
            if (editingProduct != null) {
                onSaved.accept(editingProduct);
            } else {
                onNavigate.accept(Sidebar.NavItem.PRODUCTS);
            }
        });

        HBox actions = new HBox(12, saveBtn, cancelBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        VBox formContent = new VBox(16,
                sectionCard(I18n.t("form.section.details"), detailsGrid),
                sectionCard(I18n.t("form.section.warranty"), warrantyGrid),
                sectionCard(I18n.t("form.section.files"), filesGrid),
                actions);

        ScrollPane scroll = new ScrollPane(formContent);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-pane");

        root.getChildren().addAll(titleLabel, scroll);
        updateWarrantyEnd();
    }

    public VBox getRoot() {
        return root;
    }

    public void setProduct(Product product) {
        this.editingProduct = product;
        this.receiptSource = null;
        this.imageSource = null;

        if (product == null) {
            titleLabel.setText(I18n.t("form.add.title"));
            clearForm();
            return;
        }

        titleLabel.setText(I18n.t("form.edit.title"));
        nameField.setText(product.getName());
        brandField.setText(product.getBrand());
        modelField.setText(product.getModel());
        serialField.setText(product.getSerialNumber());
        categoryBox.setValue(product.getCategory());
        storeField.setText(product.getStore());
        purchaseDatePicker.setValue(product.getPurchaseDate());
        warrantySpinner.getValueFactory().setValue(product.getWarrantyMonths());
        priceField.setText(product.getPrice() != null ? product.getPrice().toPlainString() : "");
        currencyField.setText(product.getCurrency());
        notesArea.setText(product.getNotes());
        receiptLabel.setText(product.getReceiptPath() != null
                ? Path.of(product.getReceiptPath()).getFileName().toString() : I18n.t("form.receipt.none"));
        imageLabel.setText(product.getImagePath() != null
                ? Path.of(product.getImagePath()).getFileName().toString() : I18n.t("form.image.none"));
        updateWarrantyEnd();
    }

    private void clearForm() {
        nameField.setText("");
        brandField.setText("");
        modelField.setText("");
        serialField.setText("");
        categoryBox.setValue(ProductCategory.OTHER);
        storeField.setText("");
        purchaseDatePicker.setValue(LocalDate.now());
        warrantySpinner.getValueFactory().setValue(12);
        priceField.setText("");
        currencyField.setText(appContext.getSettings().getDefaultCurrency());
        notesArea.setText("");
        receiptLabel.setText(I18n.t("form.receipt.none"));
        imageLabel.setText(I18n.t("form.image.none"));
        updateWarrantyEnd();
    }

    private GridPane createFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(14);
        grid.setPadding(new Insets(4, 0, 0, 0));

        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(50);
        left.setHgrow(Priority.ALWAYS);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(50);
        right.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(left, right);
        return grid;
    }

    private void addField(GridPane grid, int column, int row, Node control) {
        grid.add(control, column, row);
        GridPane.setHgrow(control, Priority.ALWAYS);
    }

    private VBox labeledControl(String labelText, Node control) {
        return labeledControl(labelText, control, false);
    }

    private VBox labeledControl(String labelText, Node control, boolean required) {
        VBox box = new VBox(6);
        box.getStyleClass().add("form-field");
        Label lbl = new Label(required ? labelText + " *" : labelText);
        lbl.getStyleClass().add("form-label");
        box.getChildren().addAll(lbl, control);
        return box;
    }

    private VBox sectionCard(String title, Node content) {
        VBox card = new VBox(14);
        card.getStyleClass().add("section-card");
        card.setPadding(new Insets(18));
        Label label = new Label(title);
        label.getStyleClass().add("section-title");
        card.getChildren().addAll(label, content);
        return card;
    }

    private void updateWarrantyEnd() {
        LocalDate purchase = purchaseDatePicker.getValue();
        Integer months = warrantySpinner.getValue();
        if (purchase != null && months != null) {
            LocalDate end = appContext.getWarrantyService().calculateEndDate(purchase, months);
            warrantyEndLabel.setText(DateUtils.formatDate(end));
        } else {
            warrantyEndLabel.setText(I18n.t("common.none"));
        }
    }

    private void selectFile(boolean receipt) {
        javafx.stage.FileChooser chooser = new javafx.stage.FileChooser();
        chooser.setTitle(receipt ? I18n.t("form.chooser.receipt") : I18n.t("form.chooser.image"));
        java.io.File file = chooser.showOpenDialog(root.getScene().getWindow());
        if (file != null) {
            if (receipt) {
                receiptSource = file.toPath();
                receiptLabel.setText(file.getName());
            } else {
                imageSource = file.toPath();
                imageLabel.setText(file.getName());
            }
        }
    }

    private void save() {
        try {
            Product product = editingProduct != null ? editingProduct : new Product();
            product.setName(nameField.getText().trim());
            product.setBrand(emptyToNull(brandField.getText()));
            product.setModel(emptyToNull(modelField.getText()));
            product.setSerialNumber(emptyToNull(serialField.getText()));
            product.setCategory(categoryBox.getValue());
            product.setStore(emptyToNull(storeField.getText()));
            product.setPurchaseDate(purchaseDatePicker.getValue());
            product.setWarrantyMonths(warrantySpinner.getValue());
            product.setCurrency(currencyField.getText().trim().toUpperCase(Locale.ROOT));
            product.setNotes(emptyToNull(notesArea.getText()));

            String priceText = priceField.getText().trim();
            if (!priceText.isEmpty()) {
                try {
                    product.setPrice(new BigDecimal(priceText.replace(',', '.')));
                } catch (NumberFormatException e) {
                    throw new ProductValidationException(I18n.t("form.validation.price"));
                }
            } else {
                product.setPrice(null);
            }

            Product saved;
            if (editingProduct == null) {
                saved = appContext.getProductService().create(
                        product, receiptSource, imageSource, appContext.getSettings());
            } else {
                saved = appContext.getProductService().update(
                        product, receiptSource, imageSource, appContext.getSettings());
            }
            MainWindow.showInfo(I18n.t("form.success.title"), I18n.t("form.success.message"));
            onSaved.accept(saved);
        } catch (ProductValidationException e) {
            MainWindow.showError(I18n.t("form.validation.title"), String.join("\n", e.getErrors()));
        } catch (Exception e) {
            MainWindow.showError(I18n.t("form.error.title"), I18n.t("form.error.save", e.getMessage()));
        }
    }

    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
