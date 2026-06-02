package com.ohmmycode.warrantytracker.ui;

import com.ohmmycode.warrantytracker.app.Main;
import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.model.AppSettings;
import com.ohmmycode.warrantytracker.ui.components.FormField;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.util.StringConverter;

import java.io.File;
import java.util.Locale;
import java.util.function.Supplier;

public class SettingsView {

    private final Main.AppContext appContext;
    private final Supplier<Boolean> onSaved;
    private final VBox root;

    private final FormField currencyField;
    private final Spinner<Integer> thresholdSpinner;
    private final FormField attachmentFolderField;
    private final ComboBox<String> themeBox;
    private final ComboBox<String> languageBox;
    private final CheckBox autoOpenExport;
    private final CheckBox showStartupReminder;

    public SettingsView(Main.AppContext appContext, Supplier<Boolean> onSaved) {
        this.appContext = appContext;
        this.onSaved = onSaved;

        root = new VBox(16);
        root.getStyleClass().add("settings-view");

        Label title = new Label(I18n.t("settings.title"));
        title.getStyleClass().add("view-title");

        currencyField = new FormField(I18n.t("settings.defaultCurrency"));
        thresholdSpinner = new Spinner<>(1, 365, AppSettings.DEFAULT_EXPIRING_THRESHOLD_DAYS);
        thresholdSpinner.setEditable(true);
        thresholdSpinner.getStyleClass().add("form-input");
        thresholdSpinner.setMaxWidth(Double.MAX_VALUE);
        attachmentFolderField = new FormField(I18n.t("settings.attachmentFolder.field"));
        attachmentFolderField.setPrompt(I18n.t("settings.attachmentFolder.prompt"));

        themeBox = new ComboBox<>();
        themeBox.getItems().addAll("dark", "light");
        themeBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(String value) {
                return "light".equals(value) ? I18n.t("theme.light") : I18n.t("theme.dark");
            }

            @Override
            public String fromString(String string) {
                return string;
            }
        });
        themeBox.getStyleClass().add("form-input");
        themeBox.setMaxWidth(Double.MAX_VALUE);

        languageBox = new ComboBox<>();
        languageBox.getItems().addAll("en", "tr");
        languageBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(String code) {
                return "tr".equals(code) ? I18n.t("language.tr") : I18n.t("language.en");
            }

            @Override
            public String fromString(String string) {
                return string;
            }
        });
        languageBox.getStyleClass().add("form-input");
        languageBox.setMaxWidth(Double.MAX_VALUE);

        autoOpenExport = new CheckBox(I18n.t("settings.autoOpenExport"));
        showStartupReminder = new CheckBox(I18n.t("settings.showStartupReminder"));

        Button chooseFolderBtn = new Button(I18n.t("settings.chooseFolder"));
        chooseFolderBtn.getStyleClass().add("secondary-button");
        chooseFolderBtn.setOnAction(e -> chooseAttachmentFolder());

        Button clearFolderBtn = new Button(I18n.t("settings.clearFolder"));
        clearFolderBtn.getStyleClass().add("secondary-button");
        clearFolderBtn.setOnAction(e -> attachmentFolderField.setText(""));

        HBox folderRow = new HBox(10, attachmentFolderField, chooseFolderBtn, clearFolderBtn);
        folderRow.setAlignment(Pos.BOTTOM_LEFT);
        HBox.setHgrow(attachmentFolderField, Priority.ALWAYS);

        GridPane grid = createSettingsGrid();
        addControl(grid, 0, 0, currencyField);
        addControl(grid, 1, 0, labeledControl(I18n.t("settings.threshold"), thresholdSpinner));
        grid.add(folderRow, 0, 1, 2, 1);
        GridPane.setHgrow(folderRow, Priority.ALWAYS);
        addControl(grid, 0, 2, labeledControl(I18n.t("settings.theme"), themeBox));
        addControl(grid, 1, 2, labeledControl(I18n.t("settings.language"), languageBox));
        grid.add(autoOpenExport, 0, 3, 2, 1);
        grid.add(showStartupReminder, 0, 4, 2, 1);

        Button saveBtn = new Button(I18n.t("settings.save"));
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> save());

        VBox card = new VBox(16, grid, saveBtn);
        card.getStyleClass().add("section-card");
        card.setPadding(new Insets(24));

        root.getChildren().addAll(title, card);
        refresh();
    }

    public VBox getRoot() {
        return root;
    }

    public void refresh() {
        AppSettings settings = appContext.getSettings();
        currencyField.setText(settings.getDefaultCurrency());
        thresholdSpinner.getValueFactory().setValue(settings.getExpiringThresholdDays());
        attachmentFolderField.setText(settings.getAttachmentFolder() != null
                ? settings.getAttachmentFolder() : "");
        themeBox.setValue(settings.getTheme());
        languageBox.setValue(settings.getLanguage());
        autoOpenExport.setSelected(settings.isAutoOpenExport());
        showStartupReminder.setSelected(settings.isShowStartupReminder());
    }

    private GridPane createSettingsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);
        grid.setPadding(new Insets(8, 0, 8, 0));

        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(50);
        left.setHgrow(Priority.ALWAYS);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(50);
        right.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(left, right);
        return grid;
    }

    private void addControl(GridPane grid, int column, int row, Node control) {
        grid.add(control, column, row);
        GridPane.setHgrow(control, Priority.ALWAYS);
    }

    private VBox labeledControl(String labelText, Node control) {
        VBox box = new VBox(6);
        box.getStyleClass().add("form-field");
        Label label = new Label(labelText);
        label.getStyleClass().add("form-label");
        box.getChildren().addAll(label, control);
        return box;
    }

    private void chooseAttachmentFolder() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle(I18n.t("settings.attachmentFolder.label"));
        String current = attachmentFolderField.getText();
        if (current != null && !current.isBlank()) {
            File initial = new File(current);
            if (initial.exists() && initial.isDirectory()) {
                chooser.setInitialDirectory(initial);
            }
        }
        File selected = chooser.showDialog(root.getScene().getWindow());
        if (selected != null) {
            attachmentFolderField.setText(selected.toPath().toString());
        }
    }

    private void save() {
        AppSettings settings = appContext.getSettings();
        String currency = currencyField.getText().trim().toUpperCase(Locale.ROOT);
        settings.setDefaultCurrency(currency.isBlank() ? AppSettings.DEFAULT_CURRENCY : currency);
        settings.setExpiringThresholdDays(thresholdSpinner.getValue());
        String folder = attachmentFolderField.getText().trim();
        settings.setAttachmentFolder(folder.isEmpty() ? null : folder);
        settings.setTheme(themeBox.getValue());
        settings.setLanguage(languageBox.getValue());
        settings.setAutoOpenExport(autoOpenExport.isSelected());
        settings.setShowStartupReminder(showStartupReminder.isSelected());
        if (onSaved.get()) {
            MainWindow.showInfo(I18n.t("settings.saved.title"), I18n.t("settings.saved.message"));
        }
    }
}
