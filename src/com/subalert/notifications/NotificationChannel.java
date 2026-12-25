package com.subalert.notifications;

/**
 * Abstract base class representing a notification channel in the subscription alert system.
 * Provides common state management and validation logic for concrete notification implementations.
 */
public abstract class NotificationChannel {

    private String channelName;
    private boolean enabled;

    /**
     * Constructs a new enabled NotificationChannel with the specified name.
     *
     * @param channelName The display name of the notification channel.
     * @throws IllegalArgumentException if {@code channelName} is null or blank.
     */
    public NotificationChannel(String channelName) {
        this(channelName, true);
    }

    /**
     * Constructs a new NotificationChannel with the specified name and initial status.
     *
     * @param channelName The display name of the notification channel.
     * @param enabled     {@code true} to enable the channel upon creation; {@code false} otherwise.
     * @throws IllegalArgumentException if {@code channelName} is null or blank.
     */
    public NotificationChannel(String channelName, boolean enabled) {
        setChannelName(channelName);
        this.enabled = enabled;
    }

    /**
     * Sends an alert message through this specific notification channel.
     *
     * @param message The alert message content to be delivered.
     * @return {@code true} if the message is sent successfully; {@code false} otherwise.
     */
    public abstract boolean sendMessage(String message);

    /**
     * Validates whether the channel is currently enabled and the message is non-empty before dispatching.
     *
     * @param message The alert message to validate.
     * @return {@code true} if the channel is enabled and the message is valid; {@code false} otherwise.
     */
    protected boolean canDispatch(String message) {
        return this.enabled && message != null && !message.isBlank();
    }

    /**
     * Returns the display name of this notification channel.
     *
     * @return The channel name.
     */
    public String getChannelName() {
        return this.channelName;
    }

    /**
     * Sets the display name of this notification channel after trimming leading and trailing whitespace.
     *
     * @param channelName The new name for the notification channel.
     * @throws IllegalArgumentException if {@code channelName} is null or blank.
     */
    public void setChannelName(String channelName) {
        if (channelName == null || channelName.isBlank()) {
            throw new IllegalArgumentException("Channel name cannot be null or empty.");
        }
        this.channelName = channelName.trim();
    }

    /**
     * Checks whether this notification channel is currently enabled.
     *
     * @return {@code true} if the channel is enabled; {@code false} otherwise.
     */
    public boolean isEnabled() {
        return this.enabled;
    }

    /**
     * Updates the active status of this notification channel.
     *
     * @param newChannelStatus {@code true} to enable the channel; {@code false} to disable it.
     */
    public void setEnabled(boolean newChannelStatus) {
        this.enabled = newChannelStatus;
    }

    /**
     * Returns a string representation of this notification channel, including its name and status.
     *
     * @return A formatted string containing channel details.
     */
    @Override
    public String toString() {
        return "Channel Name: " + this.channelName + ", Channel Status: " + this.enabled;
    }
}

