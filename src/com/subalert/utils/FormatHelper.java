package com.subalert.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Utility class providing static helper methods for formatting and parsing
 * dates, formatting currency amounts and percentages, and truncating display text.
 */
public final class FormatHelper {

    // Expected date pattern used for both display formatting and string parsing.
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    // Default currency label appended to formatted amounts.
    private static final String CURRENCY_SYMBOL = "TL";

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private FormatHelper() {
    }

    /**
     * Formats a {@link LocalDate} using the {@code dd.MM.yyyy} pattern.
     *
     * @param date The date to format.
     * @return The formatted date string, or {@code "-"} if {@code date} is {@code null}.
     */
    public static String formatDate(LocalDate date) {
        if (date == null) {
            return "-";
        }
        return date.format(DATE_FORMATTER);
    }

    /**
     * Parses a date string formatted as {@code dd.MM.yyyy} into a {@link LocalDate}.
     * Leading and trailing whitespace is trimmed before parsing.
     *
     * @param dateText The date string to parse.
     * @return The parsed {@link LocalDate}.
     * @throws IllegalArgumentException if {@code dateText} is {@code null}, blank,
     *                                  or does not match the {@code dd.MM.yyyy} format.
     */
    public static LocalDate parseDate(String dateText) {
        if (dateText == null || dateText.isBlank()) {
            throw new IllegalArgumentException("Invalid date format. Expected dd.MM.yyyy");
        }

        try {
            return LocalDate.parse(dateText.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Expected dd.MM.yyyy");
        }
    }

    /**
     * Formats a monetary amount with two decimal places using {@link Locale#US}
     * (dot decimal separator) followed by {@value #CURRENCY_SYMBOL} (e.g., {@code "125.50 TL"}).
     *
     * @param amount The monetary value to format.
     * @return The formatted currency string.
     */
    public static String formatCurrency(double amount) {
        return String.format(Locale.US, "%.2f %s", amount, CURRENCY_SYMBOL);
    }

    /**
     * Truncates text to fit within {@code maxLength} characters by appending {@code "..."}
     * when it exceeds the limit.
     *
     * @param text      The input string to truncate.
     * @param maxLength The maximum allowed length (must be at least 4 to accommodate {@code "..."}).
     * @return An empty string if {@code text} is {@code null} or blank, the original text
     *         if its length is within {@code maxLength}, or the truncated string with {@code "..."}.
     * @throws IllegalArgumentException if {@code maxLength} is less than 4.
     */
    public static String truncateText(String text, int maxLength) {
        if (text == null || text.isBlank()) {
            return "";
        }
        if (maxLength < 4) {
            throw new IllegalArgumentException("Maximum length must be at least 4 characters.");
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    /**
     * Formats a normalized rate (e.g., {@code 0.25}) as a whole-number percentage
     * prefixed with {@code %} using {@link Locale#US} (e.g., {@code "%25"}).
     *
     * @param rate The rate value to convert (typically between {@code 0.0} and {@code 1.0}).
     * @return The formatted percentage string.
     */
    public static String formatPercentage(double rate) {
        return String.format(Locale.US, "%%%.0f", rate * 100);
    }
}

