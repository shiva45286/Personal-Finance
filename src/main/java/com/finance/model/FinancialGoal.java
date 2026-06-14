package com.finance.model;

import java.time.LocalDate;

public class FinancialGoal {
    private String name;
    private double targetAmount;
    private double savedAmount;
    private LocalDate targetDate;
    private String priority; // High, Medium, Low

    public FinancialGoal(String name, double targetAmount, double savedAmount, LocalDate targetDate, String priority) {
        this.name = name;
        this.targetAmount = targetAmount;
        this.savedAmount = savedAmount;
        this.targetDate = targetDate;
        this.priority = priority;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(double targetAmount) { this.targetAmount = targetAmount; }
    public double getSavedAmount() { return savedAmount; }
    public void setSavedAmount(double savedAmount) { this.savedAmount = savedAmount; }
    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public double getProgressPercent() { return targetAmount > 0 ? (savedAmount / targetAmount) * 100 : 0; }
    public double getRemaining() { return targetAmount - savedAmount; }
}
