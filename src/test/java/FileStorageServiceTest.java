package com.ohmmycode.warrantytracker;

import com.ohmmycode.warrantytracker.service.FileStorageService;
import com.ohmmycode.warrantytracker.util.SafeFileNameGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    private FileStorageService fileStorageService;
    private Path attachmentsDir;

    @BeforeEach
    void setUp() throws Exception {
        attachmentsDir = tempDir.resolve("attachments");
        Path images = tempDir.resolve("images");
        Path exports = tempDir.resolve("exports");
        fileStorageService = new FileStorageService(attachmentsDir, images, exports);
        fileStorageService.initialize();
    }

    @Test
    void copyReceipt_copiesFileWithoutMovingOriginal() throws Exception {
        Path source = tempDir.resolve("receipt.pdf");
        Files.writeString(source, "test receipt content");

        String storedPath = fileStorageService.copyReceipt(source);

        assertTrue(Files.exists(Path.of(storedPath)));
        assertTrue(Files.exists(source), "Original file should not be moved");
        assertNotEquals(source.toString(), storedPath);
    }

    @Test
    void safeFileName_sanitizesUnsafeCharacters() {
        String sanitized = SafeFileNameGenerator.sanitize("my receipt (copy) #1.pdf");
        assertTrue(sanitized.matches("[a-zA-Z0-9._-]+"));
    }

    @Test
    void resolveUniquePath_renamesDuplicates() throws Exception {
        Path dir = tempDir.resolve("dup-test");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("file.txt"), "first");

        Path unique = SafeFileNameGenerator.resolveUniquePath(dir, "file.txt");
        Files.writeString(unique, "second");

        assertTrue(Files.exists(dir.resolve("file.txt")));
        assertTrue(Files.exists(unique));
        assertEquals("file-1.txt", unique.getFileName().toString());
    }
}
