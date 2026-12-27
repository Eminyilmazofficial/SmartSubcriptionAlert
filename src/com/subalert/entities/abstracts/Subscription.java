package com.subalert.entities.abstracts;


import com.subalert.core.exceptions.InvalidSubscriptionDataException;
import com.subalert.core.interfaces.Alertable;
import com.subalert.core.interfaces.Identifiable;
import com.subalert.entities.concretes.Category;
import java.time.temporal.ChronoUnit;

import java.time.LocalDate;

/**
 * Abstract base class representing a recurring subscription.
 * Holds common properties such as pricing, billing cycle, and alert settings.
 */
public abstract class Subscription implements Identifiable, Alertable {
    // Unique identifier assigned automatically to each subscription.
    private final int id;

    // Static counter used to generate unique IDs for new subscriptions.
    private static int counter = 0;

    // Name of the subscription.
    private String name;

    // Category of the subscription.
    private Category category;

    // Value of the subscription's price.
    private double price;

    // Start date of the subscription.
    private LocalDate startDate;

    // Next payment date to trigger timely deadline alerts.
    private LocalDate nextPaymentDate;

    // Number of days before the due date when the alert becomes active.
    // Stored as a byte because it holds a small number , making it more memory-efficient.
    private byte alertDaysBefore;

    // Number of days in a single billing cycle before the subscription renews.
    private short billingPeriodDays;

    //Symbol of the bill price.
    private char currencySymbol;

    // The subscription's active status.
    private boolean isActive;

    /**
     * Calculates the total annual cost of the subscription.
     *
     * @return the yearly cost
     */
    public abstract double calculateAnnualCost();

    /**
     * Returns details specific to the subscription type.
     *
     * @return a string about the details.
     *
     */
    public abstract String getSubscriptionDetails();

    /**
     * Constructs a new Subscription with default alert and currency settings.
     *
     * @param name              the name of the subscription
     * @param category          the category of the subscription
     * @param price             the price per billing cycle
     * @param startDate         the start date of the subscription
     * @param billingPeriodDays the renewal interval in days
     */
    protected Subscription(String name, Category category, double price, LocalDate startDate, short billingPeriodDays) {
        setName(name);
        setCategory(category);
        setPrice(price);
        setStartDate(startDate);
        setBillingPeriodDays(billingPeriodDays);
        setNextPaymentDate(this.startDate.plusDays(this.billingPeriodDays));
        setAlertDaysBefore((byte) 3);
        setCurrencySymbol('₺');
        this.isActive = true;
        this.id = ++counter;
    }
    /**
     * Reconstructs a Subscription with an existing id loaded from storage.
     * Updates the static counter if needed to prevent duplicate ids.
     *
     * @param id                the existing unique subscription id
     * @param name              the name of the subscription
     * @param category          the category of the subscription
     * @param price             the price per billing cycle
     * @param startDate         the start date of the subscription
     * @param billingPeriodDays the renewal interval in days
     */
    protected Subscription(int id, String name, Category category, double price,
                           LocalDate startDate, short billingPeriodDays) {
        if (id <= 0) {
            throw new InvalidSubscriptionDataException("Id must be greater than 0.");
        }
        setName(name);
        setCategory(category);
        setPrice(price);
        setStartDate(startDate);
        setBillingPeriodDays(billingPeriodDays);
        setNextPaymentDate(this.startDate.plusDays(this.billingPeriodDays));
        setAlertDaysBefore((byte) 3);
        setCurrencySymbol('₺');
        this.isActive = true;
        this.id = id;
        if (id > counter) {
            counter = id;
        }
    }
    /**
     * Renewing the Subscription date.
     *
     */
    public void renewSubscription() {
        this.nextPaymentDate = this.nextPaymentDate.plusDays(billingPeriodDays);
    }

    /**
     * Checks whether an alert should be triggered today.
     *
     * @return true if an alert should be triggered today, false otherwise
     *
     */
    @Override
    public boolean isAlertDue() {
        if (!isActive) {
            return false;
        }
        LocalDate today = LocalDate.now();
        LocalDate alertDate = nextPaymentDate.minusDays(alertDaysBefore);

        return today.isEqual(alertDate) || today.isAfter(alertDate);
    }

    /**
     * Calculates the base annual cost.
     *
     * @return the yearly base cost.
     */
    protected double calculateBaseAnnualCost() {
        return (365.0 / billingPeriodDays) * price;
    }

    /**
     * Calculates the base monthly cost.
     *
     * @return the monthly base cost.
     *
     */
    protected double calculateBaseMonthlyCost() {
        return (30.0 / billingPeriodDays) * price;
    }

    @Override
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        } else {
            throw new InvalidSubscriptionDataException("Subscription name must not be null or empty.");
        }
    }

    public Category getCategory() {
        return category;
    }

    public final void setCategory(Category category) {
        if (category != null) {
            this.category = category;
        } else {
            throw new InvalidSubscriptionDataException("Category must not be null.");
        }
    }

    public double getPrice() {
        return price;
    }

    public final void setPrice(double price) {
        if (price >= 0.0) {
            this.price = price;
        } else {
            throw new InvalidSubscriptionDataException("Price must be 0 or greater than 0.");
        }
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public final void setStartDate(LocalDate startDate) {
        if (startDate != null) {
            this.startDate = startDate;
        } else {
            throw new InvalidSubscriptionDataException("Start date must not be null.");
        }
    }

    public LocalDate getNextPaymentDate() {
        return nextPaymentDate;
    }

    public final void setNextPaymentDate(LocalDate nextPaymentDate) {
        if (nextPaymentDate != null && this.startDate != null && !nextPaymentDate.isBefore(this.startDate)) {
            this.nextPaymentDate = nextPaymentDate;
        } else {
            throw new InvalidSubscriptionDataException("Next payment date must not be null or before start date.");
        }
    }

    public byte getAlertDaysBefore() {
        return alertDaysBefore;
    }

    public final void setAlertDaysBefore(byte alertDaysBefore) {
        if (alertDaysBefore >= 0) {
            this.alertDaysBefore = alertDaysBefore;
        } else {
            throw new InvalidSubscriptionDataException("Alert days before must not be negative.");
        }

    }

    public short getBillingPeriodDays() {
        return billingPeriodDays;
    }

    public final void setBillingPeriodDays(short billingPeriodDays) {
        if (billingPeriodDays > 0) {
            this.billingPeriodDays = billingPeriodDays;
        } else {
            throw new InvalidSubscriptionDataException("Billing period days must be greater than 0.");
        }
    }

    public char getCurrencySymbol() {
        return currencySymbol;
    }

    public final void setCurrencySymbol(char currencySymbol) {
        if (!Character.isWhitespace(currencySymbol) && currencySymbol != '\0') {
            this.currencySymbol = currencySymbol;
        } else {
            throw new InvalidSubscriptionDataException("Currency symbol must not be empty.");
        }
    }

    public boolean isActive() {
        return isActive;
    }

    public final void setActive(boolean active) {
        isActive = active;
    }

    @Override
    public long getDaysRemaining(){
        return ChronoUnit.DAYS.between(LocalDate.now(),nextPaymentDate);
    }

    @Override
    public String toString() {
        return "Subscription{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category=" + category +
                ", price=" + price +
                ", startDate=" + startDate +
                ", nextPaymentDate=" + nextPaymentDate +
                ", alertDaysBefore=" + alertDaysBefore +
                ", billingPeriodDays=" + billingPeriodDays +
                ", currencySymbol=" + currencySymbol +
                ", isActive=" + isActive +
                '}';
    }
}