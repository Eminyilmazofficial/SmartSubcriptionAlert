package com.subalert.notifications;

import javax.swing.JOptionPane;

/**
 * Concrete notification channel that displays alert messages using a Swing pop-up dialog.
 * Extends {@link NotificationChannel} to provide visual notifications via {@link JOptionPane}.
 */
public class PopupNotification extends NotificationChannel {

    private String dialogTitle;
    private int messageType;

    /**
     * Constructs a new PopupNotification with the default title ("Smart Subscription Alert")
     * and {@link JOptionPane#WARNING_MESSAGE} icon type.
     */
    public PopupNotification() {
        this("Smart Subscription Alert", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Constructs a new PopupNotification with a custom dialog title and message type.
     *
     * @param dialogTitle The title displayed in the pop-up window header.
     * @param messageType The {@link JOptionPane} message type constant determining the dialog icon.
     * @throws IllegalArgumentException if {@code dialogTitle} is null/blank or {@code messageType} is invalid.
     */
    public PopupNotification(String dialogTitle, int messageType) {
        super("Popup Notification");
        setDialogTitle(dialogTitle);
        setMessageType(messageType);
    }

    /**
     * Displays the alert message in a pop-up dialog if the channel is enabled and the message is valid.
     *
     * @param message The alert message to display to the user.
     * @return {@code true} if the dialog was triggered; {@code false} if the channel cannot dispatch the message.
     */
    @Override
    public boolean sendMessage(String message) {
        if (!canDispatch(message)) {
            return false;
        }

        JOptionPane.showMessageDialog(null, message, this.dialogTitle, this.messageType);
        return true;
    }

    /**
     * Returns the title used for pop-up notification dialogs.
     *
     * @return The current dialog title.
     */
    public String getDialogTitle() {
        return this.dialogTitle;
    }

    /**
     * Updates the dialog title after trimming whitespace and validating that it is not empty.
     *
     * @param dialogTitle The new title for the pop-up dialog.
     * @throws IllegalArgumentException if {@code dialogTitle} is null or blank.
     */
    public void setDialogTitle(String dialogTitle) {
        if (dialogTitle == null || dialogTitle.isBlank()) {
            throw new IllegalArgumentException("Dialog title cannot be empty.");
        }

        this.dialogTitle = dialogTitle.trim();
    }

    /**
     * Returns the {@link JOptionPane} message type constant configured for this channel.
     *
     * @return The current message type constant.
     */
    public int getMessageType() {
        return this.messageType;
    }

    /**
     * Updates the {@link JOptionPane} message type after validating against supported constants.
     *
     * @param messageType One of {@link JOptionPane#ERROR_MESSAGE}, {@link JOptionPane#INFORMATION_MESSAGE},
     *                    {@link JOptionPane#WARNING_MESSAGE}, {@link JOptionPane#QUESTION_MESSAGE},
     *                    or {@link JOptionPane#PLAIN_MESSAGE}.
     * @throws IllegalArgumentException if {@code messageType} is not a valid {@link JOptionPane} message constant.
     */
    public void setMessageType(int messageType) {
        if (messageType != JOptionPane.ERROR_MESSAGE &&
                messageType != JOptionPane.INFORMATION_MESSAGE &&
                messageType != JOptionPane.WARNING_MESSAGE &&
                messageType != JOptionPane.QUESTION_MESSAGE &&
                messageType != JOptionPane.PLAIN_MESSAGE) {
            throw new IllegalArgumentException("Invalid JOptionPane message type.");
        }
        this.messageType = messageType;
    }

    /**
     * Returns a string representation of this notification channel, including its dialog title.
     *
     * @return A formatted string containing channel details and the dialog title.
     */
    @Override
    public String toString() {
        return super.toString() + ", Dialog Title: " + this.dialogTitle;
    }
}

