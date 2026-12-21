package com.subalert.core.exceptions;

/**
 * Exception based class representing an exception handling.
 * Exception is thrown when the attempted budget limit exceeded the budget limit.
 * */


public class BudgetLimitExceededException extends RuntimeException {

    // Value of the budget limit.
    private final double budgetLimit;

    // Value of the attempted budget limit.
    private final double attemptedTotal;

    /**
     * Constructs a new exception with message, budget limit and attempted total
     *
     * @param message        The detail message about the budget exceeding.
     * @param budgetLimit    The budget limit of the all subscriptions.
     * @param attemptedTotal The attempted total spending.
     * @param cause          The underlying cause of this exception.
     *
     * */

    public BudgetLimitExceededException(String message, double budgetLimit, double attemptedTotal, Throwable cause) {
        super(message, cause);
        this.budgetLimit = budgetLimit;
        this.attemptedTotal = attemptedTotal;
    }

    /**
     * Constructs a new exception with message, budget limit and attempted total.
     *
     * @param message The detail message about the budget exceeding.
     * @param budgetLimit The budget limit of the all subscriptions.
     * @param attemptedTotal The attempted budget limit.
     *
     * */

    public BudgetLimitExceededException(String message, double budgetLimit, double attemptedTotal) {
        this(message, budgetLimit, attemptedTotal, null);
    }


    public double getBudgetLimit() {
        return budgetLimit;
    }


    public double getAttemptedTotal() {
        return attemptedTotal;
    }

    /**
     * @return Value of how much exceeded the budget.
     * */

    public double getExceededAmount(){
        return attemptedTotal - budgetLimit;
    }

}
