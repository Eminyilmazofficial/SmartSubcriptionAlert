package com.subalert.entities.concretes;

import com.subalert.entities.abstracts.Subscription;

import com.subalert.core.exceptions.InvalidSubscriptionDataException;

import java.time.LocalDate;

/**
 * Represents a digital subscription service (e.g., streaming, cloud storage, software)
 * that may include a platform name and an optional percentage discount.
 */

public class DigitalSubscription extends Subscription {

    private String platform;

    private float discountRate;

    /**
     * Constructs a DigitalSubscription without a discount (defaults to 0.0).
     *
     * @param name              the name of the subscription
     * @param category          the category this subscription belongs to
     * @param price             the recurring price per billing period
     * @param startDate         the start date of the subscription
     * @param billingPeriodDays the billing cycle length in days
     * @param platform          the platform or service provider name
     */

    public DigitalSubscription(String name, Category category, double price, LocalDate startDate, short billingPeriodDays, String platform) {
        super(name, category, price, startDate, billingPeriodDays);
        setPlatform(platform);
        this.discountRate = 0.0f;
    }

    /**
     * Constructs a DigitalSubscription with a specified discount rate.
     *
     * @param name              the name of the subscription
     * @param category          the category this subscription belongs to
     * @param price             the recurring price per billing period
     * @param startDate         the start date of the subscription
     * @param billingPeriodDays the billing cycle length in days
     * @param platform          the platform or service provider name
     * @param discountRate      the discount rate between 0.0 and 1.0
     */

    public DigitalSubscription(String name, Category category, double price, LocalDate startDate, short billingPeriodDays, String platform, float discountRate) {
        this(name, category, price, startDate, billingPeriodDays, platform);
        setDiscountRate(discountRate);
    }

    /**
     * Reconstructs a DigitalSubscription with an existing id.
     *
     * @param id                the existing unique subscription id
     * @param name              the name of the subscription
     * @param category          the category this subscription belongs to
     * @param price             the recurring price per billing period
     * @param startDate         the start date of the subscription
     * @param billingPeriodDays the billing cycle length in days
     * @param platform          the platform or service provider name
     * @param discountRate      the discount rate between 0.0 and 1.0
     */
    public DigitalSubscription(int id, String name, Category category, double price,
                               LocalDate startDate, short billingPeriodDays,
                               String platform, float discountRate) {
        super(id, name, category, price, startDate, billingPeriodDays);
        setPlatform(platform);
        setDiscountRate(discountRate);
    }

    /**
     * Calculates the total annual cost after applying the discount rate.
     *
     * @return the discounted annual cost
     */

    @Override
    public double calculateAnnualCost() {
        return calculateBaseAnnualCost() * (1 - discountRate);
    }

    /**
     * Calculates the net monthly cost after applying the discount rate.
     *
     * @return the discounted monthly cost
     */

    public double calculateNetMonthlyCost() {
        return calculateBaseMonthlyCost() * (1 - discountRate);
    }


    public void setPlatform(String platform) {
        //Checking the platform is empty
        if (platform != null && !platform.trim().isEmpty()) {
            this.platform = platform.trim();
        } else {
            throw new InvalidSubscriptionDataException("Platform must not be null or empty");
        }
    }

    public String getPlatform() {
        return platform;
    }

    public float getDiscountRate() {
        return discountRate;
    }

    /**
     * Retrieves the formatted summary of the subscription, including platform,
     * discount percentage, and net monthly/annual costs.
     *
     * @return a formatted string containing subscription details
     */

    @Override
    public String getSubscriptionDetails() {
        return String.format("%s (%s)  Discount: %.0f%%  Monthly: %.2f %s  Yearly: %.2f %s",
                getName(), platform, discountRate * 100,
                calculateNetMonthlyCost(), getCurrencySymbol(),
                calculateAnnualCost(), getCurrencySymbol());
    }

    public void setDiscountRate(float discountRate) {
        if (discountRate >= 0.0f && discountRate <= 1.0f) {
            this.discountRate = discountRate;
        } else {
            throw new InvalidSubscriptionDataException("Discount rate must be between 0.0 and 1.0.");
        }
    }

    @Override
    public String toString() {
        return "DigitalSubscription{" +
                "platform='" + platform + '\'' +
                ", discountRate=" + discountRate +
                '}'
                + " " + super.toString();
    }
}
