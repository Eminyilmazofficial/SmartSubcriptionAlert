package com.subalert.entities.concretes;

import java.util.Objects;


/**
 * Represents a subscription category with a monthly spending limit.
 */

public class Category {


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
     * @param id                  the unique category id
     * @param name                the name of the category
     * @param description         the description of the category
     * @param monthlyBudgetLimit  the monthly budget limit for this category
     * */
    public Category(int id, String name, String description, double monthlyBudgetLimit) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.monthlyBudgetLimit = monthlyBudgetLimit;
    }

    /**
     * Constructs a Category
     *
     * @param id                  the unique category id
     * @param name                the name of the category
     * @param monthlyBudgetLimit  the monthly budget limit for this category
     * */
    public Category(int id, String name, double monthlyBudgetLimit) {
        this(id, name, "No description provided", monthlyBudgetLimit);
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
        this.monthlyBudgetLimit = monthlyBudgetLimit;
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
        return name != null && name.equalsIgnoreCase(category.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name == null ? null : name.toLowerCase());
    }

}
