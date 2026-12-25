package com.subalert.ui;

import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * Utility class providing common Swing dialog helpers and form input validation methods.
 */
public final class UiHelper {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private UiHelper() {
    }

    /**
     * Displays an error message dialog attached to the given parent component.
     *
     * @param parent  The parent component for dialog positioning.
     * @param message The error message to display.
     */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Hata", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Displays an informational message dialog attached to the given parent component.
     *
     * @param parent  The parent component for dialog positioning.
     * @param message The informational message to display.
     */
    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Bilgi", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Displays a Yes/No confirmation dialog.
     *
     * @param parent  The parent component for dialog positioning.
     * @param message The confirmation question to display.
     * @return {@code true} if the user selects Yes; {@code false} otherwise.
     */
    public static boolean confirmAction(Component parent, String message) {
        int result = JOptionPane.showConfirmDialog(
                parent,
                message,
                "Onay",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return result == JOptionPane.YES_OPTION;
    }

    /**
     * Parses a text input into a strictly positive finite double value.
     *
     * @param text      The raw text input.
     * @param fieldName The label of the field used in error messages.
     * @return The parsed positive double value.
     * @throws IllegalArgumentException if the text is blank, non-numeric, or not greater than zero.
     */
    public static double parsePositiveDouble(String text, String fieldName) {
        double value = parseFiniteDouble(text, fieldName);
        if (value <= 0.0) {
            throw new IllegalArgumentException(fieldName + " sıfırdan büyük olmalıdır.");
        }
        return value;
    }

    /**
     * Parses a text input into a non-negative finite double value (allows 0).
     *
     * @param text      The raw text input.
     * @param fieldName The label of the field used in error messages.
     * @return The parsed non-negative double value.
     * @throws IllegalArgumentException if the text is blank, non-numeric, or negative.
     */
    public static double parseNonNegativeDouble(String text, String fieldName) {
        double value = parseFiniteDouble(text, fieldName);
        if (value < 0.0) {
            throw new IllegalArgumentException(fieldName + " negatif olamaz.");
        }
        return value;
    }

    /**
     * Parses a percentage string (0-100) into a normalized discount rate (0.0f-1.0f).
     * Returns {@code 0.0f} if the input is null or blank.
     *
     * @param text The raw discount percentage text.
     * @return The discount rate between {@code 0.0f} and {@code 1.0f}.
     * @throws IllegalArgumentException if the text is not a valid number in the 0-100 range.
     */
    public static float parseDiscountRate(String text) {
        if (text == null || text.isBlank()) {
            return 0.0f;
        }
        double value = parseFiniteDouble(text, "İndirim oranı");
        if (value < 0.0 || value > 100.0) {
            throw new IllegalArgumentException("İndirim oranı 0 ile 100 arasında olmalıdır.");
        }
        return (float) (value / 100.0);
    }

    /**
     * Parses a text input into an integer greater than or equal to 1.
     *
     * @param text      The raw text input.
     * @param fieldName The label of the field used in error messages.
     * @return The parsed positive integer.
     * @throws IllegalArgumentException if the text is blank, non-numeric, or less than 1.
     */
    public static int parsePositiveInt(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(fieldName + " boş olamaz.");
        }
        try {
            int value = Integer.parseInt(text.trim());
            if (value < 1) {
                throw new IllegalArgumentException(fieldName + " en az 1 olmalıdır.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " geçerli bir tam sayı olmalıdır.");
        }
    }

    /**
     * Parses a text input into a strictly positive short value.
     *
     * @param text      The raw text input.
     * @param fieldName The label of the field used in error messages.
     * @return The parsed positive short value.
     * @throws IllegalArgumentException if the text is blank, non-numeric, or not greater than zero.
     */
    public static short parsePositiveShort(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(fieldName + " boş olamaz.");
        }
        try {
            short value = Short.parseShort(text.trim());
            if (value <= 0) {
                throw new IllegalArgumentException(fieldName + " sıfırdan büyük olmalıdır.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " geçerli bir gün sayısı olmalıdır.");
        }
    }

    /**
     * Parses a text input into a non-negative byte value.
     *
     * @param text      The raw text input.
     * @param fieldName The label of the field used in error messages.
     * @return The parsed non-negative byte value.
     * @throws IllegalArgumentException if the text is blank, non-numeric, or out of valid range (0-127).
     */
    public static byte parseNonNegativeByte(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(fieldName + " boş olamaz.");
        }
        try {
            byte value = Byte.parseByte(text.trim());
            if (value < 0) {
                throw new IllegalArgumentException(fieldName + " negatif olamaz.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " 0 ile 127 arasında bir tam sayı olmalıdır.");
        }
    }

    private static double parseFiniteDouble(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(fieldName + " boş olamaz.");
        }
        String normalized = text.trim().replace(',', '.');
        try {
            double value = Double.parseDouble(normalized);
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(fieldName + " geçerli bir sayı olmalıdır.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " geçerli bir sayı olmalıdır.");
        }
    }
}

