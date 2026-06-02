package com.ohmmycode.warrantytracker.ui;

import com.ohmmycode.warrantytracker.app.Main;
import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.model.ActivityLog;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.util.DateUtils;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.awt.Desktop;
import java.nio.file.Path;
import java.util.List;

public class ReportsView {

    private final Main.AppContext appContext;
    private final VBox root;
    private final ProgressIndicator progress;
    private final Label statusLabel;
    private final ListView<String> activityList;

    public ReportsView(Main.AppContext appContext) {
        this.appContext = appContext;

        root = new VBox(20);
        root.getStyleClass().add("reports-view");
        root.setPadding(new Insets(0));

        Label title = new Label(I18n.t("reports.title"));
        title.getStyleClass().add("view-title");

        Label desc = new Label(I18n.t("reports.desc"));
        desc.getStyleClass().add("view-subtitle");
        desc.setWrapText(true);

        Button csvBtn = new Button(I18n.t("reports.exportCsv"));
        csvBtn.getStyleClass().add("primary-button");
        csvBtn.setOnAction(e -> exportCsv());

        Button pdfBtn = new Button(I18n.t("reports.exportPdf"));
        pdfBtn.getStyleClass().add("primary-button");
        pdfBtn.setOnAction(e -> exportPdf());

        progress = new ProgressIndicator();
        progress.setVisible(false);
        progress.setManaged(false);
        progress.setMaxSize(24, 24);

        statusLabel = new Label();
        statusLabel.getStyleClass().add("list-meta");

        HBox buttons = new HBox(12, csvBtn, pdfBtn, progress);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(16, desc, buttons, statusLabel);
        card.getStyleClass().add("section-card");
        card.setPadding(new Insets(24));

        Label activityTitle = new Label(I18n.t("reports.recentActivity"));
        activityTitle.getStyleClass().add("section-title");

        activityList = new ListView<>();
        activityList.getStyleClass().add("activity-list");
        Label activityEmpty = new Label(I18n.t("reports.activity.empty"));
        activityEmpty.getStyleClass().add("empty-state");
        activityList.setPlaceholder(activityEmpty);
        activityList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
                getStyleClass().setAll("activity-list-item");
            }
        });
        VBox.setVgrow(activityList, Priority.ALWAYS);
        activityList.setPrefHeight(220);

        VBox activityCard = new VBox(12, activityTitle, activityList);
        activityCard.getStyleClass().add("section-card");
        activityCard.setPadding(new Insets(24));
        VBox.setVgrow(activityCard, Priority.ALWAYS);

        root.getChildren().addAll(title, card, activityCard);
        refresh();
    }

    public VBox getRoot() {
        return root;
    }

    public void refresh() {
        try {
            List<ActivityLog> logs = appContext.getActivityLogService().getRecent(50);
            List<String> lines = logs.stream()
                    .map(log -> DateUtils.formatDateTime(log.getCreatedAt())
                            + "  [" + log.getAction() + "]  " + log.getDetails())
                    .toList();
            activityList.setItems(FXCollections.observableArrayList(lines));
        } catch (Exception e) {
            activityList.setItems(FXCollections.observableArrayList());
            statusLabel.setText(I18n.t("reports.activity.error"));
        }
    }

    private void exportCsv() {
        runExport(true);
    }

    private void exportPdf() {
        runExport(false);
    }

    private void runExport(boolean csv) {
        progress.setVisible(true);
        progress.setManaged(true);
        statusLabel.setText(I18n.t("reports.exporting"));

        new Thread(() -> {
            try {
                List<Product> products = appContext.getProductService().findAll();
                Path output = csv
                        ? appContext.getExportService().exportCsv(products, appContext.getSettings())
                        : appContext.getExportService().exportPdf(products, appContext.getSettings());

                javafx.application.Platform.runLater(() -> {
                    progress.setVisible(false);
                    progress.setManaged(false);
                    statusLabel.setText(I18n.t("reports.exported", String.valueOf(output.getFileName())));
                    refresh();
                    MainWindow.showInfo(I18n.t("reports.complete.title"),
                            I18n.t("reports.complete.message", output.toAbsolutePath().toString()));

                    if (appContext.getSettings().isAutoOpenExport()) {
                        try {
                            Desktop.getDesktop().open(output.toFile());
                        } catch (Exception ex) {
                            MainWindow.showError(I18n.t("reports.open.error.title"),
                                    I18n.t("reports.open.error", ex.getMessage()));
                        }
                    }
                });
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    progress.setVisible(false);
                    progress.setManaged(false);
                    statusLabel.setText("");
                    MainWindow.showError(I18n.t("reports.failed.title"), e.getMessage());
                });
            }
        }, "export-thread").start();
    }
}
