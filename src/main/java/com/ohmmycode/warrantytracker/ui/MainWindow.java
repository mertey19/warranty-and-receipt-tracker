package com.ohmmycode.warrantytracker.ui;

import com.ohmmycode.warrantytracker.app.Main;
import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.ui.components.Sidebar;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class MainWindow {

    private static final Logger log = LoggerFactory.getLogger(MainWindow.class);

    private final Main.AppContext appContext;
    private final BorderPane root;
    private final StackPane contentArea;
    private final Sidebar sidebar;

    private DashboardView dashboardView;
    private ProductListView productListView;
    private ProductFormView addProductView;
    private ProductFormView editProductView;
    private ProductDetailView productDetailView;
    private ExpiringSoonView expiringSoonView;
    private ReportsView reportsView;
    private SettingsView settingsView;

    public MainWindow(Main.AppContext appContext) {
        this.appContext = appContext;
        root = new BorderPane();
        root.getStyleClass().add("main-window");

        contentArea = new StackPane();
        contentArea.setPadding(new Insets(24));

        sidebar = new Sidebar(this::navigate);
        root.setLeft(sidebar);
        root.setCenter(contentArea);

        initViews();
        navigate(Sidebar.NavItem.DASHBOARD);
    }

    private void initViews() {
        dashboardView = new DashboardView(appContext, this::openProductDetail, this::navigate);
        productListView = new ProductListView(appContext, this::openProductDetail, this::navigate);
        addProductView = new ProductFormView(appContext, null, this::onProductSaved, this::navigate);
        editProductView = new ProductFormView(appContext, null, this::onProductSaved, this::navigate);
        productDetailView = new ProductDetailView(appContext, this::navigate, this::openEditProduct);
        expiringSoonView = new ExpiringSoonView(appContext, this::openProductDetail);
        reportsView = new ReportsView(appContext);
        settingsView = new SettingsView(appContext, this::onSettingsSaved);
    }

    public BorderPane getRoot() {
        return root;
    }

    public void navigate(Sidebar.NavItem item) {
        sidebar.setActive(item);
        switch (item) {
            case DASHBOARD -> {
                dashboardView.refresh();
                showView(dashboardView.getRoot());
            }
            case PRODUCTS -> {
                productListView.refresh();
                showView(productListView.getRoot());
            }
            case ADD_PRODUCT -> {
                addProductView.setProduct(null);
                showView(addProductView.getRoot());
            }
            case EXPIRING -> {
                expiringSoonView.refresh();
                showView(expiringSoonView.getRoot());
            }
            case REPORTS -> {
                reportsView.refresh();
                showView(reportsView.getRoot());
            }
            case SETTINGS -> {
                settingsView.refresh();
                showView(settingsView.getRoot());
            }
        }
    }

    private void showView(javafx.scene.Node view) {
        contentArea.getChildren().setAll(view);
    }

    public void openProductDetail(Product product) {
        productDetailView.setProduct(product);
        showView(productDetailView.getRoot());
    }

    public void openEditProduct(Product product) {
        editProductView.setProduct(product);
        showView(editProductView.getRoot());
    }

    private void onProductSaved(Product product) {
        openProductDetail(product);
    }

    private boolean onSettingsSaved() {
        try {
            String previousLanguage = I18n.getLanguage();
            appContext.saveSettings();
            Scene scene = root.getScene();
            if (scene != null) {
                Main.applyTheme(scene, appContext.getSettings().getTheme());
            }

            String newLanguage = appContext.getSettings().getLanguage();
            if (scene != null && newLanguage != null && !newLanguage.equals(previousLanguage)) {
                // Language changed: re-apply the locale and rebuild the whole UI so every
                // view/component picks up the new translations.
                I18n.setLanguage(newLanguage);
                MainWindow rebuilt = new MainWindow(appContext);
                scene.setRoot(rebuilt.getRoot());
                Main.applyTheme(scene, appContext.getSettings().getTheme());
            }
            return true;
        } catch (Exception e) {
            showError(I18n.t("main.settings.error.title"), I18n.t("main.settings.error", e.getMessage()));
            return false;
        }
    }

    public void showStartupReminders() {
        try {
            List<Product> products = appContext.getProductService().findAll();
            List<Product> reminders = appContext.getWarrantyService().getStartupReminders(
                    products, appContext.getSettings().getExpiringThresholdDays());
            if (reminders.isEmpty()) {
                return;
            }
            StringBuilder message = new StringBuilder(I18n.t("main.reminders.intro")).append("\n\n");
            for (Product product : reminders) {
                long days = appContext.getWarrantyService().daysRemaining(product);
                message.append("• ")
                        .append(I18n.t("main.reminders.line", product.getName(), String.valueOf(days)))
                        .append("\n");
            }
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle(I18n.t("main.reminders.title"));
            alert.setHeaderText(I18n.t("main.reminders.header"));
            alert.setContentText(message.toString());
            alert.showAndWait();
        } catch (Exception e) {
            log.error("Failed to show startup reminders", e);
        }
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
