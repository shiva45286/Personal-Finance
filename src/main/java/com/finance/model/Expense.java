package com.finance.model;

import java.time.LocalDate;
import java.util.UUID;

public class Expense {
    private String id;
    private String description;
    private double amount;
    private String category;
    private LocalDate date;
    private String type; // "expense" or "income"

    public Expense(String description, double amount, String category, LocalDate date, String type) {
        this.id = UUID.randomUUID().toString();
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.type = type;
    }

    // Getters & Setters
    public String getId() { return id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String toString() {
        return description + " | ₹" + String.format("%.2f", amount) + " | " + category + " | " + date;
    }
}
