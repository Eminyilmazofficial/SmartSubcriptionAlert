package com.subalert.entities.abstracts;

import com.subalert.entities.concretes.Category;

import java.time.LocalDate;
/**
 * Abstract base class representing a recurring subscription.
 * Holds common properties such as pricing, billing cycle, and alert settings.
 */
public abstract class Subscription
{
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
     * */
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
    protected Subscription(String name, Category category, double price,LocalDate startDate,short billingPeriodDays){
        this.name = name;
        this.category = category;
        this.price = price;
        this.startDate = startDate;
        this.billingPeriodDays = billingPeriodDays;
        this.nextPaymentDate = startDate.plusDays(billingPeriodDays);
        this.id = ++counter;
        this.alertDaysBefore = 3;
        this.currencySymbol = '₺';
        this.isActive = true;
    }
    /**
    * Renewing the Subscription date.
    * */
    public void renewSubscription()
    {
        this.nextPaymentDate  = this.nextPaymentDate.plusDays(billingPeriodDays);
    }
    /**
    * Checks whether an alert should be triggered today.
    *
    * @return true if an alert should be triggered today, false otherwise
    * */
    public boolean isAlertDue()
    {
        if(!isActive){
            return false;
        }
        LocalDate today = LocalDate.now();
        LocalDate alertDate = nextPaymentDate.minusDays(alertDaysBefore);

        return today.isEqual(alertDate)||today.isAfter(alertDate);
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
     * */
    protected double calculateBaseMonthlyCost(){
        return (30.0 / billingPeriodDays) * price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getNextPaymentDate() {
        return nextPaymentDate;
    }

    public void setNextPaymentDate(LocalDate nextPaymentDate) {
        this.nextPaymentDate = nextPaymentDate;
    }

    public byte getAlertDaysBefore() {
        return alertDaysBefore;
    }

    public void setAlertDaysBefore(byte alertDaysBefore) {
        this.alertDaysBefore = alertDaysBefore;
    }

    public short getBillingPeriodDays() {
        return billingPeriodDays;
    }

    public void setBillingPeriodDays(short billingPeriodDays) {
        this.billingPeriodDays = billingPeriodDays;
    }

    public char getCurrencySymbol() {
        return currencySymbol;
    }

    public void setCurrencySymbol(char currencySymbol) {
        this.currencySymbol = currencySymbol;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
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

