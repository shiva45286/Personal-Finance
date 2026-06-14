package com.finance.model;

import java.time.LocalDate;

public class Investment {
    private String name;
    private String type; // Stocks, Mutual Funds, FD, Gold, Crypto, Real Estate
    private double invested;
    private double currentValue;
    private LocalDate purchaseDate;
    private String riskLevel; // Low, Medium, High

    public Investment(String name, String type, double invested, double currentValue, LocalDate purchaseDate, String riskLevel) {
        this.name = name;
        this.type = type;
        this.invested = invested;
        this.currentValue = currentValue;
        this.purchaseDate = purchaseDate;
        this.riskLevel = riskLevel;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getInvested() { return invested; }
    public void setInvested(double invested) { this.invested = invested; }
    public double getCurrentValue() { return currentValue; }
    public void setCurrentValue(double currentValue) { this.currentValue = currentValue; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public double getGainLoss() { return currentValue - invested; }
    public double getReturnPercent() { return invested > 0 ? ((currentValue - invested) / invested) * 100 : 0; }
}
