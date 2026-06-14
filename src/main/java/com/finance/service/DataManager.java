package com.finance.service;

import com.finance.model.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class DataManager {
    private static DataManager instance;
    private List<Expense> transactions = new ArrayList<>();
    private List<Budget> budgets = new ArrayList<>();
    private List<Investment> investments = new ArrayList<>();
    private List<FinancialGoal> goals = new ArrayList<>();
    private double monthlyIncome = 75000.0;

    private DataManager() {
        loadSampleData();
    }

    public static DataManager getInstance() {
        if (instance == null) instance = new DataManager();
        return instance;
    }

    private void loadSampleData() {
        LocalDate now = LocalDate.now();

        // Sample transactions
        transactions.add(new Expense("Monthly Salary", 75000, "Income", now.withDayOfMonth(1), "income"));
        transactions.add(new Expense("Rent", 15000, "Housing", now.minusDays(2), "expense"));
        transactions.add(new Expense("Grocery Shopping", 4500, "Food", now.minusDays(3), "expense"));
        transactions.add(new Expense("Electricity Bill", 1800, "Utilities", now.minusDays(5), "expense"));
        transactions.add(new Expense("Netflix & Hotstar", 999, "Entertainment", now.minusDays(6), "expense"));
        transactions.add(new Expense("Petrol", 2200, "Transport", now.minusDays(7), "expense"));
        transactions.add(new Expense("Restaurant Dinner", 1600, "Food", now.minusDays(8), "expense"));
        transactions.add(new Expense("Mobile Recharge", 599, "Utilities", now.minusDays(10), "expense"));
        transactions.add(new Expense("Gym Membership", 1500, "Health", now.minusDays(12), "expense"));
        transactions.add(new Expense("Online Shopping", 3200, "Shopping", now.minusDays(14), "expense"));
        transactions.add(new Expense("Doctor Visit", 800, "Health", now.minusDays(15), "expense"));
        transactions.add(new Expense("Freelance Project", 12000, "Income", now.minusDays(16), "income"));
        transactions.add(new Expense("Books & Courses", 1200, "Education", now.minusDays(18), "expense"));
        transactions.add(new Expense("Auto Rickshaw", 450, "Transport", now.minusDays(20), "expense"));
        transactions.add(new Expense("Swiggy/Zomato", 1100, "Food", now.minusDays(21), "expense"));
        transactions.add(new Expense("Internet Bill", 999, "Utilities", now.minusDays(22), "expense"));
        transactions.add(new Expense("Movie Tickets", 700, "Entertainment", now.minusDays(25), "expense"));
        transactions.add(new Expense("Dividend Income", 3500, "Income", now.minusDays(26), "income"));
        transactions.add(new Expense("Clothing Purchase", 2800, "Shopping", now.minusDays(27), "expense"));
        transactions.add(new Expense("Medicine", 650, "Health", now.minusDays(28), "expense"));

        // Budgets
        budgets.add(new Budget("Food", 8000));
        budgets.add(new Budget("Housing", 16000));
        budgets.add(new Budget("Transport", 4000));
        budgets.add(new Budget("Entertainment", 3000));
        budgets.add(new Budget("Shopping", 5000));
        budgets.add(new Budget("Health", 3000));
        budgets.add(new Budget("Utilities", 4000));
        budgets.add(new Budget("Education", 2000));
        recalculateBudgetSpending();

        // Investments
        investments.add(new Investment("Reliance Industries", "Stocks", 50000, 62000, now.minusMonths(8), "High"));
        investments.add(new Investment("SBI Bluechip Fund", "Mutual Funds", 36000, 41200, now.minusMonths(12), "Medium"));
        investments.add(new Investment("SBI Fixed Deposit", "Fixed Deposit", 100000, 106500, now.minusMonths(6), "Low"));
        investments.add(new Investment("Digital Gold", "Gold", 20000, 23400, now.minusMonths(10), "Low"));
        investments.add(new Investment("Bitcoin (0.01 BTC)", "Crypto", 25000, 31000, now.minusMonths(4), "High"));
        investments.add(new Investment("HDFC Mid-Cap Fund", "Mutual Funds", 24000, 28800, now.minusMonths(9), "Medium"));
        investments.add(new Investment("Infosys Ltd", "Stocks", 30000, 27500, now.minusMonths(5), "High"));
        investments.add(new Investment("PPF Account", "Fixed Deposit", 60000, 64200, now.minusMonths(18), "Low"));

        // Goals
        goals.add(new FinancialGoal("Emergency Fund (6 months)", 450000, 180000, now.plusMonths(12), "High"));
        goals.add(new FinancialGoal("New Car - Honda City", 1200000, 250000, now.plusYears(3), "Medium"));
        goals.add(new FinancialGoal("Europe Vacation", 200000, 45000, now.plusMonths(18), "Low"));
        goals.add(new FinancialGoal("Home Down Payment", 2000000, 320000, now.plusYears(5), "High"));
        goals.add(new FinancialGoal("Child Education Fund", 1500000, 80000, now.plusYears(10), "High"));
    }

    public void recalculateBudgetSpending() {
        LocalDate now = LocalDate.now();
        for (Budget b : budgets) {
            double spent = transactions.stream()
                    .filter(t -> t.getType().equals("expense")
                            && t.getCategory().equals(b.getCategory())
                            && t.getDate().getMonth() == now.getMonth()
                            && t.getDate().getYear() == now.getYear())
                    .mapToDouble(Expense::getAmount).sum();
            b.setSpent(spent);
        }
    }

    // Transaction methods
    public List<Expense> getTransactions() { return new ArrayList<>(transactions); }
    public void addTransaction(Expense e) { transactions.add(e); recalculateBudgetSpending(); }
    public void removeTransaction(String id) {
        transactions.removeIf(t -> t.getId().equals(id));
        recalculateBudgetSpending();
    }

    // Budget methods
    public List<Budget> getBudgets() { return new ArrayList<>(budgets); }
    public void addBudget(Budget b) { budgets.add(b); }
    public void updateBudget(String category, double limit) {
        budgets.stream().filter(b -> b.getCategory().equals(category)).findFirst()
                .ifPresent(b -> b.setLimit(limit));
    }

    // Investment methods
    public List<Investment> getInvestments() { return new ArrayList<>(investments); }
    public void addInvestment(Investment inv) { investments.add(inv); }
    public void removeInvestment(String name) { investments.removeIf(i -> i.getName().equals(name)); }

    // Goal methods
    public List<FinancialGoal> getGoals() { return new ArrayList<>(goals); }
    public void addGoal(FinancialGoal g) { goals.add(g); }

    // Analytics
    public double getTotalIncome() {
        return transactions.stream().filter(t -> t.getType().equals("income")).mapToDouble(Expense::getAmount).sum();
    }

    public double getTotalExpenses() {
        return transactions.stream().filter(t -> t.getType().equals("expense")).mapToDouble(Expense::getAmount).sum();
    }

    public double getNetSavings() { return getTotalIncome() - getTotalExpenses(); }

    public double getMonthlyIncome() { return monthlyIncome; }
    public void setMonthlyIncome(double income) { this.monthlyIncome = income; }

    public Map<String, Double> getExpensesByCategory() {
        return transactions.stream()
                .filter(t -> t.getType().equals("expense"))
                .collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));
    }

    public double getTotalPortfolioValue() {
        return investments.stream().mapToDouble(Investment::getCurrentValue).sum();
    }

    public double getTotalInvested() {
        return investments.stream().mapToDouble(Investment::getInvested).sum();
    }

    public double getTotalGainLoss() {
        return getTotalPortfolioValue() - getTotalInvested();
    }

    public List<String> getCategories() {
        return Arrays.asList("Food", "Housing", "Transport", "Entertainment", "Shopping", "Health", "Utilities", "Education", "Other");
    }
}
