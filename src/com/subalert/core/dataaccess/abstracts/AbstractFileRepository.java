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

/**
 * Repository implementation class stores entities as escaped,
 * delimiter-separated lines in a UTF-8 plain-text file.
 *
 * @param <T> The entity type managed by this repository.
 *
 */

public abstract class AbstractFileRepository<T extends Identifiable> implements Repository<T> {

    // Column seperator's char.
    private static final char DELIMITER = '|';

    // Escaping char.
    private static final char ESCAPE_CHAR = '\\';

    // Path of the file.
    private final Path filePath;

    /**
     * Initializes the repository with the target backing file path.
     *
     * @param filePath Path to the data file.
     * @throws IllegalArgumentException if {@code filePath} is {@code null} or blank.
     */

    protected AbstractFileRepository(String filePath) {

        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be null or blank.");
        }
        this.filePath = Path.of(filePath);

    }

    /**
     * Returns the path of the backing data file.
     *
     * @return The configured file {@link Path}.
     */

    protected Path getFilePath() {
        return filePath;
    }

    /**
     * Creates missing parent directories and the backing file if it does not exist.
     *
     * @throws UncheckedIOException if directory or file creation fails.
     */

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

    /**
     * Reads all non-blank lines from the backing file.
     * Ensures the file exists before reading.
     *
     * @return A list containing all non-blank lines.
     * @throws UncheckedIOException if reading the file fails.
     */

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

    /**
     * Overwrites the backing file with the given lines.
     * Ensures the file exists before writing.
     *
     * @param lines The lines to write to the file.
     * @throws IllegalArgumentException if {@code lines} is {@code null}.
     * @throws UncheckedIOException     if writing the file fails.
     */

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
                    // Truncate old content so shorter updates leave no trailing data.
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write file: " + filePath, e);
        }
    }

    /**
     * Escapes backslashes, delimiters, and line breaks in a single pass.
     * Treats {@code null} values as empty strings.
     *
     * @param value The raw field value to escape.
     * @return The escaped single-line field string.
     */

    private String escapeField(String value) {
        String safeValue = (value == null) ? "" : value;

        StringBuilder escaped = new StringBuilder(safeValue.length());

        // Single pass prevents double-escaping backslashes added for other characters.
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

    /**
     * Escapes each field and joins them into a single delimiter-separated line.
     *
     * @param fields The field values to escape and join.
     * @return The formatted single-line record.
     * @throws IllegalArgumentException if {@code fields} is {@code null}.
     */

    protected String joinFields(String... fields) {
        if (fields == null) {
            throw new IllegalArgumentException("Fields must not be null.");
        }
        StringBuilder line = new StringBuilder();

        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                line.append(DELIMITER);
            }
            line.append(escapeField(fields[i]));
        }
        return line.toString();
    }

    /**
     * Splits a delimiter-separated line into fields while unescaping special sequences.
     *
     * @param line The raw line read from the backing file.
     * @return A list of unescaped field values.
     * @throws IllegalArgumentException if {@code line} is {@code null}, contains an invalid
     *                                  escape sequence, or ends with an incomplete escape sequence.
     */

    protected List<String> splitLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Line cannot be null.");
        }

        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean escaping = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (escaping) {
                if (c == ESCAPE_CHAR) {
                    currentField.append(ESCAPE_CHAR);
                } else if (c == DELIMITER) {
                    currentField.append(DELIMITER);
                } else if (c == 'n') {
                    currentField.append('\n');
                } else if (c == 'r') {
                    currentField.append('\r');
                } else {
                    throw new IllegalArgumentException("Invalid escape sequence: " + ESCAPE_CHAR + c);
                }
                escaping = false;
            } else {
                if (c == ESCAPE_CHAR) {
                    escaping = true;
                } else if (c == DELIMITER) {
                    fields.add(currentField.toString());
                    currentField.setLength(0);
                } else {
                    currentField.append(c);
                }
            }
        }

        if (escaping) {
            throw new IllegalArgumentException("Line ends with an incomplete escape sequence.");
        }
        // Lines do not end with a delimiter, so flush the final field after the loop.
        fields.add(currentField.toString());
        return fields;
    }
}

