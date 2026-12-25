package com.subalert.business;

import java.util.List;

/**
 * Background task that periodically checks active subscriptions for upcoming
 * or overdue payments and triggers configured notification channels.
 */
public class AlertCheckTask implements Runnable {

    private final SubscriptionManager manager;
    private final long checkIntervalMillis;
    private volatile boolean running;

    /**
     * Constructs an alert check task with the given polling interval.
     *
     * @param manager             The subscription manager coordinating alert checks.
     * @param checkIntervalMillis Interval between consecutive checks in milliseconds (must be &gt; 0).
     * @throws IllegalArgumentException if {@code manager} is null or {@code checkIntervalMillis} is not positive.
     */
    public AlertCheckTask(SubscriptionManager manager, long checkIntervalMillis) {
        if (manager == null) {
            throw new IllegalArgumentException("SubscriptionManager must not be null.");
        }
        if (checkIntervalMillis <= 0L) {
            throw new IllegalArgumentException("Check interval must be greater than zero.");
        }
        this.manager = manager;
        this.checkIntervalMillis = checkIntervalMillis;
        this.running = true;
    }

    /**
     * Periodically triggers automatic due-payment checks until stopped or interrupted.
     */
    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(checkIntervalMillis);
                if (!running) {
                    break;
                }
                List<String> sentAlerts = manager.checkAndNotifyDueSubscriptions(true);
                if (!sentAlerts.isEmpty()) {
                    System.out.println("[AlertCheckTask] " + sentAlerts.size() + " uyarı gönderildi.");
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Signals the background loop to terminate cleanly.
     */
    public void stop() {
        this.running = false;
    }

    /**
     * Indicates whether this task is currently active.
     *
     * @return {@code true} if still running; {@code false} otherwise.
     */
    public boolean isRunning() {
        return running;
    }
}

