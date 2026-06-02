package com.ohmmycode.warrantytracker.service;

import com.ohmmycode.warrantytracker.exception.ExportException;
import com.ohmmycode.warrantytracker.model.AppSettings;
import com.ohmmycode.warrantytracker.model.Product;
import com.ohmmycode.warrantytracker.util.DateUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.opencsv.CSVWriter;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportService {

    private static final Logger log = LoggerFactory.getLogger(ExportService.class);
    private static final DateTimeFormatter FILE_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final FileStorageService fileStorageService;
    private final WarrantyService warrantyService;
    private final ActivityLogService activityLogService;

    public ExportService(FileStorageService fileStorageService,
                         WarrantyService warrantyService,
                         ActivityLogService activityLogService) {
        this.fileStorageService = fileStorageService;
        this.warrantyService = warrantyService;
        this.activityLogService = activityLogService;
    }

    public Path exportCsv(List<Product> products, AppSettings settings) throws ExportException {
        Path exportsDir = fileStorageService.getExportsDir();
        String fileName = "products_" + LocalDateTime.now().format(FILE_TIMESTAMP) + ".csv";
        Path output = exportsDir.resolve(fileName);

        try {
            Files.createDirectories(exportsDir);
            try (Writer writer = Files.newBufferedWriter(output);
                 CSVWriter csvWriter = new CSVWriter(writer)) {
                csvWriter.writeNext(new String[]{
                        "Name", "Brand", "Model", "Category", "Store",
                        "Purchase Date", "Warranty End Date", "Status", "Price", "Notes"
                });
                for (Product product : products) {
                    csvWriter.writeNext(new String[]{
                            safe(product.getName()),
                            safe(product.getBrand()),
                            safe(product.getModel()),
                            product.getCategory().getDisplayName(),
                            safe(product.getStore()),
                            DateUtils.formatIso(product.getPurchaseDate()),
                            DateUtils.formatIso(product.getWarrantyEndDate()),
                            warrantyService.getStatus(product, settings.getExpiringThresholdDays())
                                    .getDisplayName(),
                            product.getPrice() != null ? product.getPrice().toPlainString() : "",
                            safe(product.getNotes())
                    });
                }
            }
            activityLogService.log("EXPORT", "CSV export: " + output.getFileName());
            log.info("CSV export completed: {}", output);
            return output;
        } catch (IOException e) {
            throw new ExportException("Failed to export CSV: " + e.getMessage(), e);
        }
    }

    public Path exportPdf(List<Product> products, AppSettings settings) throws ExportException {
        Path exportsDir = fileStorageService.getExportsDir();
        String fileName = "products_" + LocalDateTime.now().format(FILE_TIMESTAMP) + ".pdf";
        Path output = exportsDir.resolve(fileName);

        int active = 0;
        int expiring = 0;
        int expired = 0;
        for (Product product : products) {
            switch (warrantyService.getStatus(product, settings.getExpiringThresholdDays())) {
                case ACTIVE -> active++;
                case EXPIRING_SOON -> expiring++;
                case EXPIRED -> expired++;
            }
        }

        try (PDDocument document = new PDDocument()) {
            PDType1Font titleFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font bodyFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream content = new PDPageContentStream(document, page);
            float y = page.getMediaBox().getHeight() - 50;

            content.beginText();
            content.setFont(titleFont, 18);
            content.newLineAtOffset(50, y);
            content.showText("Warranty & Receipt Tracker - Product Report");
            content.endText();

            y -= 30;
            content.beginText();
            content.setFont(bodyFont, 11);
            content.newLineAtOffset(50, y);
            content.showText("Export date: " + LocalDate.now());
            content.endText();

            y -= 20;
            content.beginText();
            content.newLineAtOffset(50, y);
            content.showText(String.format("Total: %d | Active: %d | Expiring Soon: %d | Expired: %d",
                    products.size(), active, expiring, expired));
            content.endText();

            y -= 30;
            for (Product product : products) {
                if (y < 60) {
                    content.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    content = new PDPageContentStream(document, page);
                    y = page.getMediaBox().getHeight() - 50;
                }
                writeProductLine(content, bodyFont, product, settings, 50, y);
                y -= 16;
            }
            content.close();

            document.save(output.toFile());
            activityLogService.log("EXPORT", "PDF export: " + output.getFileName());
            log.info("PDF export completed: {}", output);
            return output;
        } catch (IOException e) {
            throw new ExportException("Failed to export PDF: " + e.getMessage(), e);
        }
    }

    private void writeProductLine(PDPageContentStream content, PDType1Font font,
                                  Product product, AppSettings settings,
                                  float x, float y) throws IOException {
        String line = String.format("%s | %s | %s | %s | %s | %s",
                truncate(safe(product.getName()), 20),
                truncate(safe(product.getBrand()), 12),
                truncate(safe(product.getModel()), 12),
                product.getCategory().getDisplayName(),
                DateUtils.formatIso(product.getWarrantyEndDate()),
                warrantyService.getStatus(product, settings.getExpiringThresholdDays()).getDisplayName());
        content.beginText();
        content.setFont(font, 9);
        content.newLineAtOffset(x, y);
        content.showText(line);
        content.endText();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String truncate(String value, int max) {
        if (value.length() <= max) {
            return value;
        }
        return value.substring(0, max - 3) + "...";
    }
}
