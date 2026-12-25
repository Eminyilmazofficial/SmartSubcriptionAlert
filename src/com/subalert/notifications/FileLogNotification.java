package com.subalert.notifications;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;


/**
 * Concrete notification channel that appends alert messages with timestamps to a log file.
 * Extends {@link NotificationChannel} to provide persistent file-based notification logging.
 */
public class FileLogNotification extends NotificationChannel {

    private String logFilePath = "alerts.txt";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    /**
     * Constructs a new FileLogNotification using the default log file path ("alerts.txt").
     */
    public FileLogNotification() {
        this("alerts.txt");
    }

    /**
     * Constructs a new FileLogNotification with a custom log file path.
     *
     * @param logFilePath The path or name of the file where alert logs will be written.
     * @throws IllegalArgumentException if the provided log file path is null or blank.
     */
    public FileLogNotification(String logFilePath) {
        super("File Log Notification");
        setLogFilePath(logFilePath);
    }

    /**
     * Writes a timestamped alert message to the configured log file in append mode.
     *
     * @param message The alert message to be logged.
     * @return {@code true} if the message is successfully written to the file;
     *         {@code false} if the channel cannot dispatch the message or an I/O error occurs.
     */
    @Override
    public boolean sendMessage(String message) {
        if (!canDispatch(message)) {
            return false;
        }

        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String logEntry = "[" + timestamp + "] ALERT: " + message;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(this.logFilePath, true))) {
            writer.write(logEntry);
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Failed to write alert log: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns the path of the log file used by this notification channel.
     *
     * @return The current log file path.
     */
    public String getLogFilePath() {
        return this.logFilePath;
    }

    /**
     * Updates the log file path after validating that it is not null or blank.
     *
     * @param logFilePath The new path or name for the log file.
     * @throws IllegalArgumentException if {@code logFilePath} is null or blank.
     */
    public void setLogFilePath(String logFilePath) {
        if (logFilePath == null || logFilePath.isBlank()) {
            throw new IllegalArgumentException("Log file name cannot be empty");
        }

        this.logFilePath = logFilePath;
    }

    /**
     * Returns a string representation of this notification channel, including its log file path.
     *
     * @return A formatted string containing channel details and the log file name.
     */
    @Override
    public String toString() {
        return super.toString() + ", Log File Name: " + this.logFilePath;
    }
}


