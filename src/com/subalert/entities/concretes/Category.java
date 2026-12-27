package com.subalert.entities.concretes;

import com.subalert.core.exceptions.InvalidSubscriptionDataException;
import com.subalert.core.interfaces.Identifiable;

import java.util.Objects;

import java.util.Locale;

/**
 * Represents a subscription category with a monthly spending limit.
 */

public class Category implements Identifiable {


    // Unique identifier to each categories.
    private final int id;

    // Name of the category
    private String name;

    // Description of the category.
    private String description;

    //The monthly budget limit of the category.
    private double monthlyBudgetLimit;

    /**
     * Constructs a Category
     *
     * @param id                 the unique category id
     * @param name               the name of the category
     * @param description        the description of the category
     * @param monthlyBudgetLimit the monthly budget limit for this category
     *
     */
    public Category(int id, String name, String description, double monthlyBudgetLimit) {

        if (id > 0) {
            this.id = id;
        } else {
            throw new InvalidSubscriptionDataException("Id must be greater than 0");
        }

        setName(name);
        setDescription(description);
        setMonthlyBudgetLimit(monthlyBudgetLimit);
    }

    /**
     * Constructs a Category
     *
     * @param id                 the unique category id
     * @param name               the name of the category
     * @param monthlyBudgetLimit the monthly budget limit for this category
     *
     */
    public Category(int id, String name, double monthlyBudgetLimit) {
        this(id, name, "No description provided", monthlyBudgetLimit);
    }

    @Override
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidSubscriptionDataException("Category name must not be empty or null");
        } else {
            this.name = name.trim();
        }
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getMonthlyBudgetLimit() {
        return monthlyBudgetLimit;
    }

    public void setMonthlyBudgetLimit(double monthlyBudgetLimit) {

        if (monthlyBudgetLimit >= 0.0) {
            this.monthlyBudgetLimit = monthlyBudgetLimit;

        } else {
            throw new InvalidSubscriptionDataException("Monthly budget limit must be zero or bigger than zero.");
        }
    }

    /**
     * Checks whether the given monthly spending exceeds this category's budget limit.
     *
     * @param totalMonthlySpend the total monthly cost of subscriptions in this category
     * @return true if a positive budget limit is set and exceeded, false otherwise
     */
    public boolean isBudgetExceeded(double totalMonthlySpend) {
        return monthlyBudgetLimit > 0 && totalMonthlySpend > monthlyBudgetLimit;
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", monthlyBudgetLimit=" + monthlyBudgetLimit +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        return name != null && category.name != null
                && name.toLowerCase(Locale.ROOT).equals(category.name.toLowerCase(Locale.ROOT));
    }
    // Locale.ROOT keeps equals and hashCode consistent across locales.

    @Override
    public int hashCode() {
        return Objects.hash(name == null ? null : name.toLowerCase(Locale.ROOT));
    }

}
