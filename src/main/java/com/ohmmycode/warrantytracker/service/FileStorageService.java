package com.ohmmycode.warrantytracker.service;

import com.ohmmycode.warrantytracker.exception.FileStorageException;
import com.ohmmycode.warrantytracker.util.FileUtils;
import com.ohmmycode.warrantytracker.util.SafeFileNameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    private final Path attachmentsDir;
    private final Path imagesDir;
    private final Path exportsDir;

    public FileStorageService(Path attachmentsDir, Path imagesDir, Path exportsDir) {
        this.attachmentsDir = attachmentsDir;
        this.imagesDir = imagesDir;
        this.exportsDir = exportsDir;
    }

    public void initialize() throws FileStorageException {
        try {
            FileUtils.ensureDirectoryExists(attachmentsDir);
            FileUtils.ensureDirectoryExists(imagesDir);
            FileUtils.ensureDirectoryExists(exportsDir);
            log.info("File storage initialized: attachments={}, images={}, exports={}",
                    attachmentsDir, imagesDir, exportsDir);
        } catch (IOException e) {
            throw new FileStorageException("Failed to initialize storage directories", e);
        }
    }

    public String copyReceipt(Path source) throws FileStorageException {
        return copyFile(source, attachmentsDir, "receipt");
    }

    public String copyImage(Path source) throws FileStorageException {
        return copyFile(source, imagesDir, "image");
    }

    private String copyFile(Path source, Path targetDir, String type) throws FileStorageException {
        if (source == null) {
            return null;
        }
        if (!Files.exists(source)) {
            throw new FileStorageException("Source " + type + " file does not exist: " + source);
        }
        try {
            FileUtils.ensureDirectoryExists(targetDir);
            String originalName = FileUtils.fileName(source);
            Path destination = SafeFileNameGenerator.resolveUniquePath(targetDir, originalName);
            Files.copy(source, destination);
            log.info("Copied {} file from {} to {}", type, source.getFileName(), destination);
            return destination.toString();
        } catch (IOException e) {
            throw new FileStorageException("Failed to copy " + type + " file: " + e.getMessage(), e);
        }
    }

    public boolean fileExists(String path) {
        if (path == null || path.isBlank()) {
            return false;
        }
        return Files.exists(Path.of(path));
    }

    public void openFile(String path) throws FileStorageException {
        if (!fileExists(path)) {
            throw new FileStorageException("File not found: " + path);
        }
        try {
            if (!Desktop.isDesktopSupported()) {
                throw new FileStorageException("Desktop operations are not supported on this platform.");
            }
            Desktop.getDesktop().open(Path.of(path).toFile());
            log.info("Opened file: {}", path);
        } catch (IOException e) {
            throw new FileStorageException("Unable to open file: " + e.getMessage(), e);
        }
    }

    public void openFileLocation(String path) throws FileStorageException {
        if (!fileExists(path)) {
            throw new FileStorageException("File not found: " + path);
        }
        try {
            if (!Desktop.isDesktopSupported()) {
                throw new FileStorageException("Desktop operations are not supported on this platform.");
            }
            Path parent = Path.of(path).getParent();
            if (parent != null) {
                Desktop.getDesktop().open(parent.toFile());
                log.info("Opened file location: {}", parent);
            }
        } catch (IOException e) {
            throw new FileStorageException("Unable to open file location: " + e.getMessage(), e);
        }
    }

    public Path getExportsDir() {
        return exportsDir;
    }

    public Path getAttachmentsDir() {
        return attachmentsDir;
    }

    public Path getImagesDir() {
        return imagesDir;
    }
}
