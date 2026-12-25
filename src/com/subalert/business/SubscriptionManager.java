package com.subalert.business;

import com.subalert.core.exceptions.BudgetLimitExceededException;
import com.subalert.core.exceptions.InvalidSubscriptionDataException;
import com.subalert.core.exceptions.SubscriptionNotFoundException;
import com.subalert.entities.abstracts.Subscription;
import com.subalert.entities.concretes.Category;
import com.subalert.notifications.FileLogNotification;
import com.subalert.notifications.NotificationChannel;
import com.subalert.notifications.PopupNotification;
import com.subalert.utils.FormatHelper;

import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Centralized Singleton business manager responsible for coordinating
 * subscriptions, categories, budget enforcement, spending calculations,
 * and thread-safe alert dispatching across notification channels.
 */
public class SubscriptionManager {

    public static final String FILTER_ALL = "Tümü";

    private static SubscriptionManager instance;

    private final List<Category> categories;
    private final List<Subscription> subscriptions;
    private final List<NotificationChannel> notificationChannels;
    private final PopupNotification popupNotification;
    private final FileLogNotification fileLogNotification;
    private final Map<Integer, LocalDate> lastNotifiedDateById;

    private SubscriptionManager() {
        this.categories = createDefaultCategories();
        this.subscriptions = new ArrayList<>();
        this.popupNotification = new PopupNotification();
        this.fileLogNotification = new FileLogNotification();
        this.notificationChannels = new ArrayList<>();
        this.notificationChannels.add(this.popupNotification);
        this.notificationChannels.add(this.fileLogNotification);
        this.lastNotifiedDateById = new HashMap<>();
    }

    /**
     * Returns the single shared {@code SubscriptionManager} instance.
     *
     * @return The singleton manager instance.
     */
    public static synchronized SubscriptionManager getInstance() {
        if (instance == null) {
            instance = new SubscriptionManager();
        }
        return instance;
    }

    private List<Category> createDefaultCategories() {
        List<Category> defaults = new ArrayList<>();
        defaults.add(new Category(1, "Eğlence", "Dizi, film ve müzik platformları", 500.0));
        defaults.add(new Category(2, "Dijital", "Yazılım, bulut depolama ve üretkenlik", 400.0));
        defaults.add(new Category(3, "Hizmet", "Spor salonu, internet ve fatura hizmetleri", 1000.0));
        defaults.add(new Category(4, "Diğer", "Diğer abonelikler", 0.0));
        return defaults;
    }

    /**
     * Returns an unmodifiable snapshot of available categories.
     *
     * @return List of categories.
     */
    public synchronized List<Category> getCategories() {
        return Collections.unmodifiableList(new ArrayList<>(categories));
    }

    /**
     * Validates and adds a new subscription while enforcing its category monthly budget limit.
     *
     * @param subscription The subscription to add.
     * @throws InvalidSubscriptionDataException if the subscription is null or has a duplicate ID.
     * @throws BudgetLimitExceededException     if adding an active subscription exceeds its category budget limit.
     */
    public synchronized void addSubscription(Subscription subscription) {
        if (subscription == null) {
            throw new InvalidSubscriptionDataException("Abonelik nesnesi boş olamaz.");
        }
        for (Subscription existing : subscriptions) {
            if (existing.getId() == subscription.getId()) {
                throw new InvalidSubscriptionDataException(
                        "Bu ID zaten kayıtlı: " + subscription.getId()
                );
            }
        }

        if (subscription.isActive()) {
            Category category = subscription.getCategory();
            double currentSpend = calculateCategoryMonthlySpend(category);
            double attemptedTotal = currentSpend + (subscription.calculateAnnualCost() / 12.0);
            if (category.isBudgetExceeded(attemptedTotal)) {
                throw new BudgetLimitExceededException(
                        "'" + category.getName() + "' kategorisinin aylık bütçe limiti aşıldı.",
                        category.getMonthlyBudgetLimit(),
                        attemptedTotal
                );
            }
        }

        subscriptions.add(subscription);
    }

    /**
     * Finds a subscription by its unique identifier.
     *
     * @param id The subscription ID.
     * @return The matching subscription.
     * @throws SubscriptionNotFoundException if no subscription exists with the given ID.
     */
    public synchronized Subscription findById(int id) {
        for (Subscription sub : subscriptions) {
            if (sub.getId() == id) {
                return sub;
            }
        }
        throw new SubscriptionNotFoundException("ID'si " + id + " olan abonelik bulunamadı.");
    }

    /**
     * Removes the subscription with the given ID.
     *
     * @param id The subscription ID to remove.
     * @throws SubscriptionNotFoundException if no subscription exists with the given ID.
     */
    public synchronized void removeSubscription(int id) {
        Subscription target = findById(id);
        subscriptions.remove(target);
        lastNotifiedDateById.remove(id);
    }

    /**
     * Advances the next payment date of the specified subscription by one billing cycle.
     *
     * @param id The subscription ID to renew.
     * @throws SubscriptionNotFoundException if no subscription exists with the given ID.
     */
    public synchronized void renewSubscription(int id) {
        Subscription target = findById(id);
        target.renewSubscription();
        lastNotifiedDateById.remove(id);
    }

    /**
     * Updates the active state of the specified subscription, checking budget limits on reactivation.
     *
     * @param id     The subscription ID.
     * @param active {@code true} to activate; {@code false} to pause/deactivate.
     * @throws SubscriptionNotFoundException if no subscription exists with the given ID.
     * @throws BudgetLimitExceededException  if reactivation exceeds the category monthly budget limit.
     */
    public synchronized void setSubscriptionActive(int id, boolean active) {
        Subscription target = findById(id);
        if (target.isActive() == active) {
            return;
        }
        if (active) {
            Category category = target.getCategory();
            double attemptedTotal = calculateCategoryMonthlySpend(category)
                    + (target.calculateAnnualCost() / 12.0);
            if (category.isBudgetExceeded(attemptedTotal)) {
                throw new BudgetLimitExceededException(
                        "'" + category.getName() + "' kategorisinin aylık bütçe limiti aşıldı.",
                        category.getMonthlyBudgetLimit(),
                        attemptedTotal
                );
            }
        } else {
            lastNotifiedDateById.remove(id);
        }
        target.setActive(active);
    }

    /**
     * Returns a defensive copy of all stored subscriptions.
     *
     * @return List of all subscriptions.
     */
    public synchronized List<Subscription> getAllSubscriptions() {
        return new ArrayList<>(subscriptions);
    }

    /**
     * Returns subscriptions matching the specified category name, or all subscriptions
     * when the filter is null, blank, or {@link #FILTER_ALL}.
     *
     * @param categoryName The category name filter.
     * @return Filtered list of subscriptions.
     */
    public synchronized List<Subscription> getSubscriptionsByCategory(String categoryName) {
        boolean showAll = categoryName == null || categoryName.isBlank() || FILTER_ALL.equals(categoryName);
        if (showAll) {
            return new ArrayList<>(subscriptions);
        }

        List<Subscription> filtered = new ArrayList<>();
        for (Subscription sub : subscriptions) {
            if (sub.getCategory().getName().equals(categoryName)) {
                filtered.add(sub);
            }
        }
        return filtered;
    }

    /**
     * Calculates the total monthly cost of active subscriptions in the given category.
     *
     * @param category The category to calculate spending for.
     * @return Monthly spending total in the category.
     */
    public synchronized double calculateCategoryMonthlySpend(Category category) {
        if (category == null) {
            return 0.0;
        }
        double total = 0.0;
        for (Subscription sub : subscriptions) {
            if (sub.isActive() && category.equals(sub.getCategory())) {
                total += sub.calculateAnnualCost() / 12.0;
            }
        }
        return total;
    }

    /**
     * Calculates the total annual cost of active subscriptions matching the category filter.
     *
     * @param categoryName The category filter name, or {@link #FILTER_ALL} for all categories.
     * @return Total yearly cost of matching active subscriptions.
     */
    public synchronized double calculateTotalYearlyCost(String categoryName) {
        double totalYearly = 0.0;
        for (Subscription sub : getSubscriptionsByCategory(categoryName)) {
            if (sub.isActive()) {
                totalYearly += sub.calculateAnnualCost();
            }
        }
        return totalYearly;
    }

    /**
     * Calculates the total monthly equivalent cost of active subscriptions matching the category filter.
     *
     * @param categoryName The category filter name, or {@link #FILTER_ALL} for all categories.
     * @return Total monthly cost of matching active subscriptions.
     */
    public synchronized double calculateTotalMonthlyCost(String categoryName) {
        return calculateTotalYearlyCost(categoryName) / 12.0;
    }

    public synchronized void setPopupEnabled(boolean enabled) {
        popupNotification.setEnabled(enabled);
    }

    public synchronized void setFileLogEnabled(boolean enabled) {
        fileLogNotification.setEnabled(enabled);
    }

    public synchronized boolean isPopupEnabled() {
        return popupNotification.isEnabled();
    }

    public synchronized boolean isFileLogEnabled() {
        return fileLogNotification.isEnabled();
    }

    public synchronized boolean hasEnabledNotificationChannel() {
        for (NotificationChannel channel : notificationChannels) {
            if (channel.isEnabled()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks all active subscriptions for due or overdue payments and dispatches alert
     * messages through enabled notification channels.
     *
     * @param skipAlreadyNotifiedToday {@code true} to skip subscriptions already notified today
     *                                 (recommended for periodic background checks); {@code false}
     *                                 to notify all currently due subscriptions (manual check).
     * @return List of alert messages dispatched during this check.
     */
    public List<String> checkAndNotifyDueSubscriptions(boolean skipAlreadyNotifiedToday) {
        List<String> dueMessages = new ArrayList<>();
        boolean sendPopup;
        boolean sendFileLog;

        synchronized (this) {
            sendPopup = popupNotification.isEnabled();
            sendFileLog = fileLogNotification.isEnabled();
            if (!sendPopup && !sendFileLog) {
                return Collections.emptyList();
            }

            LocalDate today = LocalDate.now();
            for (Subscription sub : subscriptions) {
                if (!sub.isAlertDue()) {
                    continue;
                }
                if (skipAlreadyNotifiedToday && today.equals(lastNotifiedDateById.get(sub.getId()))) {
                    continue;
                }
                dueMessages.add(buildAlertMessage(sub, today));
                lastNotifiedDateById.put(sub.getId(), today);
            }
        }

        if (dueMessages.isEmpty()) {
            return Collections.emptyList();
        }

        dispatchNotifications(dueMessages, sendPopup, sendFileLog);
        return dueMessages;
    }

    private void dispatchNotifications(List<String> dueMessages, boolean sendPopup, boolean sendFileLog) {
        String combinedMessage = String.join("\n", dueMessages);

        for (NotificationChannel channel : notificationChannels) {
            if (channel instanceof PopupNotification) {
                if (sendPopup) {
                    if (SwingUtilities.isEventDispatchThread()) {
                        channel.sendMessage(combinedMessage);
                    } else {
                        SwingUtilities.invokeLater(() -> channel.sendMessage(combinedMessage));
                    }
                }
            } else if (channel instanceof FileLogNotification && sendFileLog) {
                synchronized (channel) {
                    for (String message : dueMessages) {
                        channel.sendMessage(message);
                    }
                }
            }
        }
    }

    private String buildAlertMessage(Subscription sub, LocalDate today) {
        long daysLeft = ChronoUnit.DAYS.between(today, sub.getNextPaymentDate());
        String formattedDate = FormatHelper.formatDate(sub.getNextPaymentDate());

        if (daysLeft < 0) {
            return "Gecikmiş ödeme: " + sub.getName()
                    + " (" + Math.abs(daysLeft) + " gün geçti - " + formattedDate + ")";
        } else if (daysLeft == 0) {
            return "Bugün ödeme günü: " + sub.getName() + " (" + formattedDate + ")";
        } else {
            return "Yaklaşan ödeme: " + sub.getName()
                    + " ödemesine " + daysLeft + " gün kaldı (" + formattedDate + ")";
        }
    }
}

