package com.subalert.entities.concretes;

import com.subalert.core.exceptions.InvalidSubscriptionDataException;

import java.time.LocalDate;

/**
 * Represents Entertainment subscription service (e.g Netflix ,Spotify ,Youtube Premium...)
 * <p>
 * that may include user count and optional extra user fee.
 *
 */
public class EntertainmentSubscription extends DigitalSubscription {

    // Number of the user count.
    private int userCount;

    // Number of the extra user fee.
    private double extraUserFee;

    /**
     * Constructs an Entertainment Subscription with discountRate's and extraUserFee's default value;
     *
     * @param name              the name of the subscription
     * @param category          the category this subscription belongs to
     * @param price             the recurring price per billing period
     * @param startDate         the start date of the subscription
     * @param billingPeriodDays the billing cycle length in days
     * @param platform          the platform or service provider name
     * @param userCount         the user number of the subscription
     *
     */
    public EntertainmentSubscription(String name, Category category, double price, LocalDate startDate,
                                     short billingPeriodDays, String platform, int userCount) {
        this(name, category, price, startDate, billingPeriodDays, platform, 0.0f, userCount, 0.0);
    }

    /**
     * Constructs an Entertainment Subscription with discountRate's and extraUserFee's set value;
     *
     * @param name              the name of the subscription
     * @param category          the category this subscription belongs to
     * @param price             the recurring price per billing period
     * @param startDate         the start date of the subscription
     * @param billingPeriodDays the billing cycle length in days
     * @param platform          the platform or service provider name
     * @param discountRate      the discount rate between 0.0 and 1.0
     * @param userCount         the user number of the subscription
     * @param extraUserFee      the extra user's fee
     *
     */

    public EntertainmentSubscription(String name, Category category, double price, LocalDate startDate,
                                     short billingPeriodDays, String platform, float discountRate,
                                     int userCount, double extraUserFee) {
        super(name, category, price, startDate, billingPeriodDays, platform, discountRate);
        setUserCount(userCount);
        setExtraUserFee(extraUserFee);
    }

    /**
     * Reconstructs an EntertainmentSubscription with an existing id.
     *
     * @param id                the existing unique subscription id
     * @param name              the name of the subscription
     * @param category          the category this subscription belongs to
     * @param price             the recurring price per billing period
     * @param startDate         the start date of the subscription
     * @param billingPeriodDays the billing cycle length in days
     * @param platform          the platform or service provider name
     * @param discountRate      the discount rate between 0.0 and 1.0
     * @param userCount         the user number of the subscription
     * @param extraUserFee      the extra user's fee
     */
    public EntertainmentSubscription(int id, String name, Category category, double price,
                                     LocalDate startDate, short billingPeriodDays,
                                     String platform, float discountRate,
                                     int userCount, double extraUserFee) {
        super(id, name, category, price, startDate, billingPeriodDays, platform, discountRate);
        setUserCount(userCount);
        setExtraUserFee(extraUserFee);
    }

    public int getUserCount() {
        return userCount;
    }

    /**
     * Sets the userCount by the if statement
     *
     */
    public void setUserCount(int userCount) {
        if (userCount >= 1) {
            this.userCount = userCount;
        } else {
            throw new InvalidSubscriptionDataException("User count must be at least 1.");
        }


    }

    public double getExtraUserFee() {
        return extraUserFee;
    }

    /**
     * Sets the extraUserFee by the if statement
     *
     */

    public void setExtraUserFee(double extraUserFee) {
        if (extraUserFee >= 0.0) {
            this.extraUserFee = extraUserFee;

        } else {
            throw new InvalidSubscriptionDataException("Extra user fee must not be negative.");
        }
    }

    /**
     * Calculates the annual cost added extra user fee
     *
     * @return calculated annual cost added extra user fee
     *
     */

    @Override
    public double calculateAnnualCost() {
        return super.calculateAnnualCost() + (extraUserFee * 12);
    }

    /**
     * Calculates the per user cost
     *
     * @return calculated annual cost per user
     *
     */

    public double calculateCostPerUser() {
        return calculateAnnualCost() / (double) userCount;
    }

    /**
     * Retrieves a formatted summary of the entertainment subscription, including
     * the platform, user count, discount rate, total annual cost, and annual cost per user.
     *
     * @return a formatted string containing the entertainment subscription details
     */

    @Override
    public String getSubscriptionDetails() {
        return String.format("%s (%s)  Users: %d  Discount: %.0f%%  Yearly: %.2f %s  Annual/User: %.2f %s",
                getName(), getPlatform(), userCount, getDiscountRate() * 100,
                calculateAnnualCost(), getCurrencySymbol(),
                calculateCostPerUser(), getCurrencySymbol());
    }

    @Override
    public String toString() {
        return "EntertainmentSubscription{" +
                "userCount=" + userCount +
                ", extraUserFee=" + extraUserFee +
                '}' + " " +
                super.toString();
    }

}
