package com.subalert.core.dataaccess.abstracts;

import com.subalert.core.interfaces.Identifiable;
import com.subalert.core.interfaces.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractFileRepository<T extends Identifiable> implements Repository<T> {

    private static final char DELIMITER = '|';

    private static final char ESCAPE_CHAR = '\\';

    private final Path filePath;


    protected AbstractFileRepository(String filePath) {

        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be null or blank.");
        }
        this.filePath = Path.of(filePath);

    }

    protected Path getFilePath() {
        return filePath;
    }

    protected void ensureFileExists() {

        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            if (!Files.exists(filePath)) {
                Files.createFile(filePath);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to initialize file: " + filePath, e);
        }

    }

    protected List<String> readLines() {
        ensureFileExists();
        try {
            List<String> allLines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            List<String> allLinesCleaned = new ArrayList<>();
            for (String line : allLines) {
                if (!line.isBlank()) {
                    allLinesCleaned.add(line);
                }
            }
            return allLinesCleaned;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read file: " + filePath, e);
        }
    }

    protected void writeLines(List<String> lines) {
        if (lines == null) {
            throw new IllegalArgumentException("Lines cannot be null.");
        }
        ensureFileExists();
        try {
            Files.write(
                    filePath,
                    lines,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write file: " + filePath, e);
        }
    }

    private String escapeField(String value) {
        String safeValue = (value == null) ? "" : value;
        StringBuilder escaped = new StringBuilder(safeValue.length());
        for (int i = 0; i < safeValue.length(); i++) {
            char c = safeValue.charAt(i);

            if (c == ESCAPE_CHAR) {
                escaped.append(ESCAPE_CHAR).append(ESCAPE_CHAR);
            } else if (c == DELIMITER) {
                escaped.append(ESCAPE_CHAR).append(DELIMITER);
            } else if (c == '\n') {
                escaped.append(ESCAPE_CHAR).append('n');
            } else if (c == '\r') {
                escaped.append(ESCAPE_CHAR).append('r');
            } else {
                escaped.append(c);
            }

        }
        return escaped.toString();
    }
}

