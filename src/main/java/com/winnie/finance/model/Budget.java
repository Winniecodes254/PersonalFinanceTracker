package com.winnie.finance.model;

import java.math.BigDecimal;

public class Budget {

    private int budgetId;
    private String category;
    private BigDecimal budgetAmount;
    private int month;
    private int year;

    public Budget(int budgetId, String category,
                  BigDecimal budgetAmount, int month, int year) {

        this.budgetId = budgetId;
        this.category = category;
        this.budgetAmount = budgetAmount;
        this.month = month;
        this.year = year;
    }

    public Budget(String category, BigDecimal budgetAmount,
                  int month, int year) {

        this.category = category;
        this.budgetAmount = budgetAmount;
        this.month = month;
        this.year = year;
    }

    public int getBudgetId() {
        return budgetId;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }
}