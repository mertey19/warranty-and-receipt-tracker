package com.ohmmycode.warrantytracker.ui;

import com.ohmmycode.warrantytracker.app.Main;
import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.ui.components.ProductTable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

public class ExpiringSoonView {

    private final Main.AppContext appContext;
    private final Consumer<Product> onProductClick;
    private final VBox root;
    private final ProductTable expiringTable;
    private final ProductTable expiredTable;
    private final Label summaryLabel;

    public ExpiringSoonView(Main.AppContext appContext, Consumer<Product> onProductClick) {
        this.appContext = appContext;
        this.onProductClick = onProductClick;

        root = new VBox(16);
        root.getStyleClass().add("expiring-view");

        Label title = new Label(I18n.t("expiring.title"));
        title.getStyleClass().add("view-title");

        summaryLabel = new Label();
        summaryLabel.getStyleClass().add("warning-banner");

        expiringTable = new ProductTable(appContext.getWarrantyService(), appContext.getSettings(),
                I18n.t("expiring.empty.expiring"));
        expiringTable.setOnRowDoubleClick(onProductClick);

        expiredTable = new ProductTable(appContext.getWarrantyService(), appContext.getSettings(),
                I18n.t("expiring.empty.expired"));
        expiredTable.setOnRowDoubleClick(onProductClick);

        Tab expiringTab = new Tab(I18n.t("expiring.tab.expiring"), wrapTable(expiringTable));
        Tab expiredTab = new Tab(I18n.t("expiring.tab.expired"), wrapTable(expiredTable));
        expiringTab.setClosable(false);
        expiredTab.setClosable(false);

        TabPane tabPane = new TabPane(expiringTab, expiredTab);
        tabPane.getStyleClass().add("tab-pane");
        VBox.setVgrow(tabPane, javafx.scene.layout.Priority.ALWAYS);

        root.getChildren().addAll(title, summaryLabel, tabPane);
    }

    private VBox wrapTable(ProductTable table) {
        VBox box = new VBox(table);
        box.setPadding(new Insets(8));
        VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);
        return box;
    }

    public VBox getRoot() {
        return root;
    }

    public void refresh() {
        try {
            List<Product> all = appContext.getProductService().findAll();
            int threshold = appContext.getSettings().getExpiringThresholdDays();

            List<Product> expiring = appContext.getWarrantyService().getExpiringSoon(all, threshold);
            List<Product> expired = appContext.getWarrantyService().getExpired(all);

            expiringTable.setProducts(expiring);
            expiredTable.setProducts(expired);

            long within7 = expiring.stream()
                    .filter(p -> appContext.getWarrantyService().daysRemaining(p) <= 7)
                    .count();

            summaryLabel.setText(I18n.t("expiring.summary",
                    String.valueOf(expiring.size()), String.valueOf(threshold),
                    String.valueOf(within7), String.valueOf(expired.size())));
            summaryLabel.setVisible(!expiring.isEmpty() || !expired.isEmpty());
            summaryLabel.setManaged(summaryLabel.isVisible());
        } catch (Exception e) {
            MainWindow.showError(I18n.t("expiring.error.title"), I18n.t("expiring.error.load", e.getMessage()));
        }
    }
}
