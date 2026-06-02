package com.ohmmycode.warrantytracker.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.regex.Pattern;

public final class SafeFileNameGenerator {

    private static final Pattern UNSAFE = Pattern.compile("[^a-zA-Z0-9._-]");
    private static final Pattern MULTIPLE_DASHES = Pattern.compile("-+");

    private SafeFileNameGenerator() {
    }

    public static String sanitize(String originalName) {
        if (originalName == null || originalName.isBlank()) {
            return "file";
        }
        String normalized = Normalizer.normalize(originalName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String base = UNSAFE.matcher(normalized).replaceAll("-");
        base = MULTIPLE_DASHES.matcher(base).replaceAll("-");
        base = base.replaceAll("^-+|-+$", "");
        if (base.isBlank()) {
            return "file";
        }
        return base.length() > 200 ? base.substring(0, 200) : base;
    }

    public static Path resolveUniquePath(Path directory, String originalFileName) {
        String extension = FileUtils.getExtension(originalFileName);
        String baseName = sanitize(stripExtension(originalFileName));
        Path candidate = directory.resolve(baseName + extension);
        if (!Files.exists(candidate)) {
            return candidate;
        }
        int counter = 1;
        while (true) {
            Path numbered = directory.resolve(baseName + "-" + counter + extension);
            if (!Files.exists(numbered)) {
                return numbered;
            }
            counter++;
        }
    }

    private static String stripExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0) {
            return fileName;
        }
        return fileName.substring(0, dot);
    }
}
