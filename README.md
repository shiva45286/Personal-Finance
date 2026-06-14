# 💰 Personal Finance & Investment Advisor
### Java Swing Desktop Application — India Edition

---

## Features

| Module | Description |
|---|---|
| 📊 Dashboard | KPI cards, expense pie chart, budget status overview |
| 💸 Expense Tracker | Add/delete/filter income & expense transactions |
| 📋 Budget Planner | Category budgets with visual progress bars |
| 📈 Investments | Portfolio tracking with gain/loss, risk levels |
| 📉 Analytics | Bar charts, goal progress, cash flow, allocation |
| 🤖 AI Advisor | Chat-based financial advisor with Indian finance tips |

---

## Requirements

- Java 8 or higher (JDK)
- No external libraries needed — pure Java Swing

---

## Build & Run

### Linux / macOS
```bash
chmod +x build.sh
./build.sh
java -jar FinanceAdvisor.jar
```

### Windows
```
Double-click build.bat
java -jar FinanceAdvisor.jar
```

### Manual (any OS)
```bash
mkdir out
find src -name "*.java" | xargs javac -d out
echo "Main-Class: com.finance.Main" > manifest.txt
jar cfm FinanceAdvisor.jar manifest.txt -C out .
java -jar FinanceAdvisor.jar
```

---

## Project Structure

```
finance-advisor/
├── src/main/java/com/finance/
│   ├── Main.java                  # Entry point
│   ├── model/
│   │   ├── Expense.java           # Transaction model
│   │   ├── Budget.java            # Budget model
│   │   ├── Investment.java        # Investment model
│   │   └── FinancialGoal.java     # Goal model
│   ├── service/
│   │   ├── DataManager.java       # In-memory data + sample data
│   │   └── AIAdvisorService.java  # AI financial advice engine
│   ├── ui/
│   │   ├── MainDashboard.java     # Main window + sidebar nav
│   │   ├── DashboardPanel.java    # Overview dashboard
│   │   ├── ExpensePanel.java      # Expense tracker
│   │   ├── BudgetPanel.java       # Budget planner
│   │   ├── InvestmentPanel.java   # Investment portfolio
│   │   ├── AnalyticsPanel.java    # Charts & analytics
│   │   └── AIAdvisorPanel.java    # AI chat interface
│   └── util/
│       ├── Theme.java             # Dark theme colors/fonts
│       └── RoundedPanel.java      # Custom rounded UI component
├── build.sh    # Linux/macOS build
├── build.bat   # Windows build
└── README.md
```

---

## AI Advisor — Sample Questions

- "What is my savings rate?"
- "Am I over budget this month?"
- "Where should I invest my money?"
- "How to build an emergency fund?"
- "How to save tax in India?"
- "How much SIP should I start?"
- "Give me a financial summary"
- "How to manage debt and EMI?"

---

## Sample Data

The app loads realistic sample data for an Indian salaried professional:
- Monthly salary ₹75,000 + freelance income
- 20 transactions across all categories
- 8 budget categories
- 8 investment holdings (Stocks, MF, FD, Gold, Crypto)
- 5 financial goals

---

*Built with Java Swing — No external dependencies*
