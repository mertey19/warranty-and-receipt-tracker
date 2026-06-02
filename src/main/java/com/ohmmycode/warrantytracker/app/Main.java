package com.ohmmycode.warrantytracker.app;

import com.ohmmycode.warrantytracker.model.AppSettings;
import com.ohmmycode.warrantytracker.repository.ActivityLogRepository;
import com.ohmmycode.warrantytracker.repository.DatabaseManager;
import com.ohmmycode.warrantytracker.repository.ProductRepository;
import com.ohmmycode.warrantytracker.repository.SettingsRepository;
import com.ohmmycode.warrantytracker.service.ActivityLogService;
import com.ohmmycode.warrantytracker.service.DashboardService;
import com.ohmmycode.warrantytracker.service.ExportService;
import com.ohmmycode.warrantytracker.service.FileStorageService;
import com.ohmmycode.warrantytracker.service.ProductService;
import com.ohmmycode.warrantytracker.service.WarrantyService;
import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.ui.MainWindow;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class Main extends Application {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    private AppContext appContext;

    @Override
    public void init() throws Exception {
        log.info("Starting Warranty & Receipt Tracker");
        appContext = AppContext.initialize();
        I18n.setLanguage(appContext.getSettings().getLanguage());
    }

    @Override
    public void start(Stage primaryStage) {
        MainWindow mainWindow = new MainWindow(appContext);
        Scene scene = new Scene(mainWindow.getRoot(), 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
        applyTheme(scene, appContext.getSettings().getTheme());

        primaryStage.setTitle(I18n.t("app.window.title"));
        primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/icons/app-icon.png")));
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(700);
        primaryStage.show();

        if (appContext.getSettings().isShowStartupReminder()) {
            mainWindow.showStartupReminders();
        }
    }

    public static void applyTheme(Scene scene, String theme) {
        scene.getRoot().getStyleClass().removeAll("theme-dark", "theme-light");
        if ("light".equalsIgnoreCase(theme)) {
            scene.getRoot().getStyleClass().add("theme-light");
        } else {
            scene.getRoot().getStyleClass().add("theme-dark");
        }
    }

    @Override
    public void stop() throws Exception {
        log.info("Shutting down application");
        appContext.close();
    }

    public static void main(String[] args) {
        launch(args);
    }

    public static class AppContext {

        private final DatabaseManager databaseManager;
        private final ProductRepository productRepository;
        private final ActivityLogRepository activityLogRepository;
        private final SettingsRepository settingsRepository;
        private final WarrantyService warrantyService;
        private FileStorageService fileStorageService;
        private final ActivityLogService activityLogService;
        private ProductService productService;
        private final DashboardService dashboardService;
        private ExportService exportService;
        private AppSettings settings;

        private AppContext(DatabaseManager databaseManager,
                           ProductRepository productRepository,
                           ActivityLogRepository activityLogRepository,
                           SettingsRepository settingsRepository,
                           WarrantyService warrantyService,
                           FileStorageService fileStorageService,
                           ActivityLogService activityLogService,
                           ProductService productService,
                           DashboardService dashboardService,
                           ExportService exportService,
                           AppSettings settings) {
            this.databaseManager = databaseManager;
            this.productRepository = productRepository;
            this.activityLogRepository = activityLogRepository;
            this.settingsRepository = settingsRepository;
            this.warrantyService = warrantyService;
            this.fileStorageService = fileStorageService;
            this.activityLogService = activityLogService;
            this.productService = productService;
            this.dashboardService = dashboardService;
            this.exportService = exportService;
            this.settings = settings;
        }

        public static AppContext initialize() throws Exception {
            DatabaseManager db = DatabaseManager.getInstance();
            db.getConnection();

            ProductRepository productRepository = new ProductRepository(db);
            ActivityLogRepository activityLogRepository = new ActivityLogRepository(db);
            SettingsRepository settingsRepository = new SettingsRepository(db);
            AppSettings settings = settingsRepository.load();

            Path attachments = resolveAttachmentsDir(settings);
            Path images = Path.of("data", "images");
            Path exports = Path.of("data", "exports");

            WarrantyService warrantyService = new WarrantyService();
            FileStorageService fileStorageService = new FileStorageService(attachments, images, exports);
            fileStorageService.initialize();
            ActivityLogService activityLogService = new ActivityLogService(activityLogRepository);
            ProductService productService = new ProductService(
                    productRepository, warrantyService, fileStorageService, activityLogService);
            DashboardService dashboardService = new DashboardService(productRepository, warrantyService);
            ExportService exportService = new ExportService(
                    fileStorageService, warrantyService, activityLogService);

            return new AppContext(db, productRepository, activityLogRepository, settingsRepository,
                    warrantyService, fileStorageService, activityLogService, productService,
                    dashboardService, exportService, settings);
        }

        private static Path resolveAttachmentsDir(AppSettings settings) {
            return settings.getAttachmentFolder() != null && !settings.getAttachmentFolder().isBlank()
                    ? Path.of(settings.getAttachmentFolder())
                    : Path.of("data", "attachments");
        }

        public void reloadSettings() throws Exception {
            this.settings = settingsRepository.load();
        }

        public void saveSettings() throws Exception {
            settingsRepository.save(settings);
            rebuildStorageBackedServices();
        }

        private void rebuildStorageBackedServices() throws Exception {
            Path attachments = resolveAttachmentsDir(settings);
            Path images = Path.of("data", "images");
            Path exports = Path.of("data", "exports");

            FileStorageService nextFileStorageService = new FileStorageService(attachments, images, exports);
            nextFileStorageService.initialize();

            this.fileStorageService = nextFileStorageService;
            this.productService = new ProductService(
                    productRepository, warrantyService, fileStorageService, activityLogService);
            this.exportService = new ExportService(
                    fileStorageService, warrantyService, activityLogService);
        }

        public void close() throws Exception {
            databaseManager.close();
        }

        public DatabaseManager getDatabaseManager() {
            return databaseManager;
        }

        public ProductRepository getProductRepository() {
            return productRepository;
        }

        public SettingsRepository getSettingsRepository() {
            return settingsRepository;
        }

        public WarrantyService getWarrantyService() {
            return warrantyService;
        }

        public FileStorageService getFileStorageService() {
            return fileStorageService;
        }

        public ActivityLogService getActivityLogService() {
            return activityLogService;
        }

        public ProductService getProductService() {
            return productService;
        }

        public DashboardService getDashboardService() {
            return dashboardService;
        }

        public ExportService getExportService() {
            return exportService;
        }

        public AppSettings getSettings() {
            return settings;
        }
    }
}
