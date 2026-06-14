package com.finance.service;

import com.finance.model.*;
import java.util.*;
import java.util.stream.Collectors;

public class AIAdvisorService {
    private DataManager dm = DataManager.getInstance();

    public String getPersonalizedAdvice(String userQuestion) {
        userQuestion = userQuestion.toLowerCase();
        StringBuilder response = new StringBuilder();

        // Financial snapshot
        double income = dm.getTotalIncome();
        double expenses = dm.getTotalExpenses();
        double savings = dm.getNetSavings();
        double savingsRate = income > 0 ? (savings / income) * 100 : 0;
        Map<String, Double> catMap = dm.getExpensesByCategory();

        if (userQuestion.contains("hello") || userQuestion.contains("hi") || userQuestion.contains("hey")) {
            return "👋 Hello! I'm your AI Financial Advisor.\n\n" +
                    "I can help you with:\n" +
                    "• Budget analysis and planning\n" +
                    "• Investment recommendations\n" +
                    "• Savings strategies\n" +
                    "• Expense reduction tips\n" +
                    "• Financial goal planning\n\n" +
                    "Ask me anything about your finances!";
        }

        if (userQuestion.contains("savings rate") || userQuestion.contains("how much saving") || userQuestion.contains("am i saving")) {
            response.append("📊 Your Savings Analysis\n\n");
            response.append(String.format("Savings Rate: %.1f%%\n\n", savingsRate));
            if (savingsRate >= 30) {
                response.append("🌟 Excellent! You're saving over 30% of income — top-tier financial health.\n");
                response.append("Suggestion: Consider increasing equity exposure in your portfolio.");
            } else if (savingsRate >= 20) {
                response.append("✅ Good savings rate (20-30%). You're on a healthy track.\n");
                response.append("Suggestion: Try pushing to 30% by trimming discretionary spending.");
            } else if (savingsRate >= 10) {
                response.append("⚠️ Moderate savings (10-20%). There's room to improve.\n");
                response.append("Suggestion: Automate savings via SIP before spending.");
            } else {
                response.append("🔴 Low savings rate! This needs immediate attention.\n");
                response.append("Suggestion: Track every expense and cut non-essentials immediately.");
            }
            return response.toString();
        }

        if (userQuestion.contains("budget") || userQuestion.contains("overspend") || userQuestion.contains("spending")) {
            response.append("💰 Budget & Spending Analysis\n\n");
            List<Budget> overBudgets = dm.getBudgets().stream().filter(Budget::isOverBudget).collect(Collectors.toList());
            if (overBudgets.isEmpty()) {
                response.append("✅ Great! You are within budget for all categories this month.\n\n");
            } else {
                response.append("⚠️ Over-budget categories this month:\n");
                for (Budget b : overBudgets) {
                    response.append(String.format("• %s: ₹%.0f over (spent ₹%.0f / limit ₹%.0f)\n",
                            b.getCategory(), b.getSpent() - b.getLimit(), b.getSpent(), b.getLimit()));
                }
                response.append("\n🔧 Suggestions:\n");
                response.append("• Use UPI payment apps for strict category tracking\n");
                response.append("• Set weekly micro-budgets instead of monthly\n");
                response.append("• Delay non-urgent purchases by 48 hours (impulse control)");
            }
            return response.toString();
        }

        if (userQuestion.contains("invest") || userQuestion.contains("portfolio") || userQuestion.contains("stocks") || userQuestion.contains("mutual fund")) {
            response.append("📈 Investment Recommendations\n\n");
            response.append(String.format("Portfolio Value: ₹%.0f\n", dm.getTotalPortfolioValue()));
            response.append(String.format("Total Return: ₹%.0f (%.1f%%)\n\n",
                    dm.getTotalGainLoss(),
                    dm.getTotalInvested() > 0 ? (dm.getTotalGainLoss() / dm.getTotalInvested()) * 100 : 0));

            if (savingsRate < 20) {
                response.append("⚠️ Priority: Build emergency fund before heavy investing.\n\n");
            }
            response.append("Recommended Allocation (based on your profile):\n");
            response.append("• 40% — Large-cap Mutual Funds (stable growth)\n");
            response.append("• 20% — Mid-cap/Small-cap Funds (higher returns)\n");
            response.append("• 20% — Fixed Deposits / Debt Funds (safety net)\n");
            response.append("• 10% — Gold / Digital Gold (inflation hedge)\n");
            response.append("• 10% — Direct Stocks or ETFs (your choice)\n\n");
            response.append("💡 Top Strategy: Start ₹5,000/month SIP in index funds (Nifty 50) for long-term wealth.");
            return response.toString();
        }

        if (userQuestion.contains("emergency fund") || userQuestion.contains("emergency")) {
            double monthlyExpense = expenses;
            double recommended = monthlyExpense * 6;
            response.append("🛡️ Emergency Fund Analysis\n\n");
            response.append(String.format("Monthly Expenses: ₹%.0f\n", monthlyExpense));
            response.append(String.format("Recommended Fund (6 months): ₹%.0f\n\n", recommended));
            response.append("✅ Keep emergency funds in:\n");
            response.append("• High-interest savings account (SBI/HDFC)\n");
            response.append("• Liquid Mutual Funds (quick withdrawal)\n");
            response.append("• Short-term FDs (if not needed urgently)\n\n");
            response.append("📌 Rule: Never touch this fund for non-emergencies!");
            return response.toString();
        }

        if (userQuestion.contains("tax") || userQuestion.contains("save tax") || userQuestion.contains("80c")) {
            response.append("📋 Tax Saving Tips (India)\n\n");
            response.append("Under Section 80C (₹1.5 Lakh limit):\n");
            response.append("• ELSS Mutual Funds — 3-year lock-in, market-linked returns\n");
            response.append("• PPF — 15-year, tax-free returns (safe choice)\n");
            response.append("• NPS — Additional ₹50,000 deduction under 80CCD(1B)\n");
            response.append("• Life Insurance Premium\n");
            response.append("• Home Loan Principal Repayment\n\n");
            response.append("Other Deductions:\n");
            response.append("• 80D — Health Insurance Premium (₹25,000)\n");
            response.append("• HRA — House Rent Allowance\n");
            response.append("• 24(b) — Home Loan Interest (₹2 Lakh)\n\n");
            response.append("💡 File ITR before July 31st to avoid penalties.");
            return response.toString();
        }

        if (userQuestion.contains("debt") || userQuestion.contains("loan") || userQuestion.contains("emi")) {
            response.append("💳 Debt Management Strategy\n\n");
            response.append("Debt Payoff Strategies:\n\n");
            response.append("1️⃣ Avalanche Method (Recommended):\n");
            response.append("   Pay off highest-interest debt first (Credit cards > Personal loans > Car loans)\n\n");
            response.append("2️⃣ Snowball Method:\n");
            response.append("   Pay smallest debt first for psychological wins\n\n");
            response.append("📌 Key Rules:\n");
            response.append("• EMIs should not exceed 40% of monthly income\n");
            response.append("• Credit card balance → Pay in FULL every month\n");
            response.append("• Avoid personal loans for wants (vacation, gadgets)\n");
            response.append("• Prepay home loan if no tax benefits remain");
            return response.toString();
        }

        if (userQuestion.contains("goal") || userQuestion.contains("target") || userQuestion.contains("plan")) {
            response.append("🎯 Goal-Based Financial Planning\n\n");
            List<FinancialGoal> goalList = dm.getGoals();
            for (FinancialGoal g : goalList) {
                response.append(String.format("• %s: %.0f%% complete (₹%.0f / ₹%.0f)\n",
                        g.getName(), g.getProgressPercent(), g.getSavedAmount(), g.getTargetAmount()));
            }
            response.append("\n💡 Advice:\n");
            response.append("• Assign a dedicated SIP per goal\n");
            response.append("• Review goals every 6 months\n");
            response.append("• Increase SIP by 10% annually (Step-up SIP)");
            return response.toString();
        }

        if (userQuestion.contains("sip") || userQuestion.contains("how much sip")) {
            response.append("📅 SIP Recommendation\n\n");
            double recommendedSip = savings * 0.5;
            response.append(String.format("Based on your savings of ₹%.0f/month:\n\n", savings));
            response.append(String.format("• Suggested SIP Amount: ₹%.0f/month\n\n", recommendedSip));
            response.append("SIP Allocation Suggestion:\n");
            response.append(String.format("• Nifty 50 Index Fund: ₹%.0f\n", recommendedSip * 0.4));
            response.append(String.format("• Mid-cap Fund: ₹%.0f\n", recommendedSip * 0.3));
            response.append(String.format("• Debt Fund: ₹%.0f\n", recommendedSip * 0.2));
            response.append(String.format("• International Fund: ₹%.0f\n\n", recommendedSip * 0.1));
            response.append("💡 Start SIP on salary credit date for best discipline!");
            return response.toString();
        }

        if (userQuestion.contains("food") || userQuestion.contains("groceries") || userQuestion.contains("eating")) {
            double foodSpend = catMap.getOrDefault("Food", 0.0);
            response.append("🍽️ Food Expense Analysis\n\n");
            response.append(String.format("Current Food Spending: ₹%.0f\n", foodSpend));
            response.append("Recommended: ₹6,000-8,000/month\n\n");
            response.append("Tips to reduce food costs:\n");
            response.append("• Cook at home 5 days/week (saves 60-70%)\n");
            response.append("• Use Blinkit/Zepto for grocery deals\n");
            response.append("• Meal prep on weekends\n");
            response.append("• Limit restaurant/delivery to 4x/month\n");
            response.append("• Buy seasonal vegetables from local markets");
            return response.toString();
        }

        if (userQuestion.contains("summary") || userQuestion.contains("overview") || userQuestion.contains("status")) {
            response.append("📊 Your Financial Summary\n\n");
            response.append(String.format("💵 Total Income: ₹%.0f\n", income));
            response.append(String.format("💸 Total Expenses: ₹%.0f\n", expenses));
            response.append(String.format("💰 Net Savings: ₹%.0f (%.1f%%)\n\n", savings, savingsRate));
            response.append(String.format("📈 Portfolio Value: ₹%.0f\n", dm.getTotalPortfolioValue()));
            response.append(String.format("📉 P&L: ₹%.0f\n\n", dm.getTotalGainLoss()));

            String topCategory = catMap.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey).orElse("N/A");
            double topAmount = catMap.getOrDefault(topCategory, 0.0);
            response.append(String.format("🔝 Biggest Expense: %s (₹%.0f)\n\n", topCategory, topAmount));

            if (savingsRate >= 20) {
                response.append("✅ Overall Status: Financially Healthy");
            } else {
                response.append("⚠️ Overall Status: Needs Improvement — focus on savings!");
            }
            return response.toString();
        }

        // Default response with suggestions
        response.append("🤖 AI Financial Advisor\n\n");
        response.append("I can answer questions like:\n\n");
        response.append("• \"What is my savings rate?\"\n");
        response.append("• \"Am I over budget?\"\n");
        response.append("• \"Where should I invest?\"\n");
        response.append("• \"How to build emergency fund?\"\n");
        response.append("• \"How to save tax in India?\"\n");
        response.append("• \"How to manage debt/EMI?\"\n");
        response.append("• \"What SIP should I start?\"\n");
        response.append("• \"Give me a financial summary\"\n");
        response.append("• \"How to reduce food expenses?\"\n\n");
        response.append("Type any question to get started! 💡");
        return response.toString();
    }
}
