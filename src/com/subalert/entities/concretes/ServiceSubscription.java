package com.subalert.entities.concretes;

import com.subalert.core.exceptions.InvalidSubscriptionDataException;
import com.subalert.entities.abstracts.Subscription;

import java.time.LocalDate;

/**
 * Represents a Service Subscription service (e.g, GYM, Internet)
 *
 */
public class ServiceSubscription extends Subscription {

    // Name of the provider.
    private String providerName;

    // Number of the setup fee.
    private double setupFee;

    /**
     * Constructs a new Subscription with default setup fee.
     *
     * @param name              the name of the subscription
     * @param category          the category of the subscription
     * @param price             the price per billing cycle
     * @param startDate         the start date of the subscription
     * @param billingPeriodDays the renewal interval in days
     * @param providerName      the name of provider
     */

    public ServiceSubscription(String name, Category category, double price, LocalDate startDate,
                               short billingPeriodDays, String providerName) {
        super(name, category, price, startDate, billingPeriodDays);
        setProviderName(providerName);
        setupFee = 0.0;
    }

    /**
     * Constructs a new Subscription with a specified setup fee
     *
     * @param name              the name of the subscription
     * @param category          the category of the subscription
     * @param price             the price per billing cycle
     * @param startDate         the start date of the subscription
     * @param billingPeriodDays the renewal interval in days
     * @param providerName      the name of provider
     * @param setupFee          the setup fee of the subscription
     */

    public ServiceSubscription(String name, Category category, double price, LocalDate startDate,
                               short billingPeriodDays, String providerName, double setupFee) {
        this(name, category, price, startDate, billingPeriodDays, providerName);
        setSetupFee(setupFee);
    }

    /**
     * Reconstructs a ServiceSubscription with an existing id.
     *
     * @param id                the existing unique subscription id
     * @param name              the name of the subscription
     * @param category          the category of the subscription
     * @param price             the price per billing cycle
     * @param startDate         the start date of the subscription
     * @param billingPeriodDays the renewal interval in days
     * @param providerName      the name of provider
     * @param setupFee          the setup fee of the subscription
     */
    public ServiceSubscription(int id, String name, Category category, double price,
                               LocalDate startDate, short billingPeriodDays,
                               String providerName, double setupFee) {
        super(id, name, category, price, startDate, billingPeriodDays);
        setProviderName(providerName);
        setSetupFee(setupFee);
    }

    public String getProviderName() {
        return providerName;
    }

    /**
     * Sets the provider's name
     * <p>
     * the if statement checks providerName is empty or null
     */

    public void setProviderName(String providerName) {
        if (providerName != null && !providerName.trim().isEmpty()) {
            this.providerName = providerName.trim();
        } else {
            throw new InvalidSubscriptionDataException("Provider name must not be empty or null.");
        }

    }

    public double getSetupFee() {
        return setupFee;

    }

    /**
     * Sets the setup fee
     * <p>
     * the if statement checks setup fee bigger or equals zero
     *
     */

    public void setSetupFee(double setupFee) {
        if (setupFee >= 0.0) {
            this.setupFee = setupFee;
        } else {
            throw new InvalidSubscriptionDataException("Setup fee cannot be negative (must be >= 0).");
        }
    }

    /**
     * Calculates annual cost
     *
     * @return annual cost added setup fee
     *
     */
    @Override
    public double calculateAnnualCost() {
        return calculateBaseAnnualCost() + setupFee;
    }

    /**
     * Retrieves a formatted summary of the service subscription, including
     * the provider name, total annual cost and setup fee.
     *
     * @return a formatted string containing the service subscription details
     */

    @Override
    public String getSubscriptionDetails() {
        return String.format("%s (%s)  Setup Fee: %.2f %s  Monthly: %.2f %s  Yearly: %.2f %s",
                getName(), providerName,
                setupFee, getCurrencySymbol(),
                calculateBaseMonthlyCost(), getCurrencySymbol(),
                calculateAnnualCost(), getCurrencySymbol());
    }


    @Override
    public String toString() {
        return "ServiceSubscription{" +
                "providerName='" + providerName + '\'' +
                ", setupFee=" + setupFee +
                '}' + " " + super.toString();
    }

}
