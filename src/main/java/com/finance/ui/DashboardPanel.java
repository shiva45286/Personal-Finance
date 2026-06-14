package com.finance.ui;

import com.finance.model.Budget;
import com.finance.service.DataManager;
import com.finance.util.RoundedPanel;
import com.finance.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private DataManager dm = DataManager.getInstance();

    public DashboardPanel() {
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
    }

    private void buildUI() {
        // Header
        JLabel title = new JLabel("Financial Dashboard");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        add(title, BorderLayout.NORTH);

        // Center content
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        // KPI cards row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        double income = dm.getTotalIncome();
        double expenses = dm.getTotalExpenses();
        double savings = dm.getNetSavings();
        double portfolio = dm.getTotalPortfolioValue();

        kpiRow.add(createKPICard("Total Income", "₹" + fmt(income), Theme.ACCENT_GREEN, "↑"));
        kpiRow.add(createKPICard("Total Expenses", "₹" + fmt(expenses), Theme.ACCENT_RED, "↓"));
        kpiRow.add(createKPICard("Net Savings", "₹" + fmt(savings), savings >= 0 ? Theme.ACCENT_BLUE : Theme.ACCENT_RED, savings >= 0 ? "✓" : "!"));
        kpiRow.add(createKPICard("Portfolio Value", "₹" + fmt(portfolio), Theme.ACCENT_PURPLE, "📈"));

        center.add(kpiRow);
        center.add(Box.createVerticalStrut(16));

        // Second row: Pie chart + Budget bars
        JPanel midRow = new JPanel(new GridLayout(1, 2, 12, 0));
        midRow.setOpaque(false);

        midRow.add(createExpensePieCard());
        midRow.add(createBudgetCard());

        center.add(midRow);
        center.add(Box.createVerticalStrut(16));

        // Third row: Savings rate + quick stats
        JPanel bottomRow = new JPanel(new GridLayout(1, 3, 12, 0));
        bottomRow.setOpaque(false);

        double savingsRate = income > 0 ? (savings / income) * 100 : 0;
        bottomRow.add(createStatCard("Savings Rate", String.format("%.1f%%", savingsRate),
                savingsRate >= 20 ? Theme.ACCENT_GREEN : Theme.ACCENT_ORANGE));
        bottomRow.add(createStatCard("Portfolio Gain", "₹" + fmt(dm.getTotalGainLoss()),
                dm.getTotalGainLoss() >= 0 ? Theme.ACCENT_GREEN : Theme.ACCENT_RED));
        bottomRow.add(createStatCard("Transactions", String.valueOf(dm.getTransactions().size()), Theme.ACCENT_BLUE));

        center.add(bottomRow);

        JScrollPane scroll = new JScrollPane(center);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel createKPICard(String label, String value, Color accent, String icon) {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_CARD);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        iconLabel.setForeground(accent);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(Theme.TEXT_PRIMARY);

        JLabel nameLabel = new JLabel(label);
        nameLabel.setFont(Theme.FONT_SMALL);
        nameLabel.setForeground(Theme.TEXT_SECONDARY);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(nameLabel, BorderLayout.WEST);
        top.add(iconLabel, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        // Color bar at bottom
        JPanel bar = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 6));
        card.add(bar, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createExpensePieCard() {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_CARD);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("Expense Breakdown");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        Map<String, Double> cats = dm.getExpensesByCategory();
        double total = cats.values().stream().mapToDouble(d -> d).sum();

        Color[] colors = {Theme.ACCENT_BLUE, Theme.ACCENT_GREEN, Theme.ACCENT_ORANGE, Theme.ACCENT_PURPLE,
                Theme.ACCENT_RED, Theme.ACCENT_YELLOW, new Color(20, 184, 166), new Color(236, 72, 153)};

        JPanel chartPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = 80, cy = getHeight() / 2, r = 60;
                double angle = -90;
                int i = 0;
                for (Map.Entry<String, Double> e : cats.entrySet()) {
                    double sweep = (e.getValue() / total) * 360;
                    g2.setColor(colors[i % colors.length]);
                    g2.fillArc(cx - r, cy - r, r * 2, r * 2, (int) angle, (int) sweep);
                    angle += sweep;
                    i++;
                }
                // Center hole
                g2.setColor(Theme.BG_CARD);
                g2.fillOval(cx - 35, cy - 35, 70, 70);

                // Legend
                int lx = cx + r + 18, ly = cy - cats.size() * 10;
                i = 0;
                for (Map.Entry<String, Double> e : cats.entrySet()) {
                    g2.setColor(colors[i % colors.length]);
                    g2.fillRoundRect(lx, ly + i * 20, 10, 10, 4, 4);
                    g2.setColor(Theme.TEXT_SECONDARY);
                    g2.setFont(Theme.FONT_SMALL);
                    g2.drawString(e.getKey() + ": " + pct(e.getValue(), total), lx + 14, ly + i * 20 + 9);
                    i++;
                }
            }
        };
        chartPanel.setOpaque(false);
        chartPanel.setPreferredSize(new Dimension(0, 200));
        card.add(chartPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createBudgetCard() {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_CARD);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("Budget Status");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel budgetList = new JPanel();
        budgetList.setLayout(new BoxLayout(budgetList, BoxLayout.Y_AXIS));
        budgetList.setOpaque(false);

        for (Budget b : dm.getBudgets()) {
            JPanel row = new JPanel(new BorderLayout(8, 2));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));

            JPanel topRow = new JPanel(new BorderLayout());
            topRow.setOpaque(false);

            JLabel catLabel = new JLabel(b.getCategory());
            catLabel.setFont(Theme.FONT_SMALL);
            catLabel.setForeground(Theme.TEXT_SECONDARY);

            JLabel amtLabel = new JLabel(String.format("₹%.0f / ₹%.0f", b.getSpent(), b.getLimit()));
            amtLabel.setFont(Theme.FONT_SMALL);
            amtLabel.setForeground(b.isOverBudget() ? Theme.ACCENT_RED : Theme.TEXT_SECONDARY);

            topRow.add(catLabel, BorderLayout.WEST);
            topRow.add(amtLabel, BorderLayout.EAST);

            double pct = Math.min(b.getPercentUsed() / 100, 1.0);
            Color barColor = b.isOverBudget() ? Theme.ACCENT_RED : pct > 0.8 ? Theme.ACCENT_ORANGE : Theme.ACCENT_GREEN;

            JPanel progressBg = new JPanel() {
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.BG_INPUT);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                    g2.setColor(barColor);
                    g2.fillRoundRect(0, 0, (int) (getWidth() * pct), getHeight(), 6, 6);
                }
            };
            progressBg.setOpaque(false);
            progressBg.setPreferredSize(new Dimension(0, 8));

            row.add(topRow, BorderLayout.NORTH);
            row.add(progressBg, BorderLayout.SOUTH);
            budgetList.add(row);
        }

        JScrollPane scroll = new JScrollPane(budgetList);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStatCard(String label, String value, Color accent) {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_CARD);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valLabel.setForeground(accent);
        valLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(label);
        nameLabel.setFont(Theme.FONT_SMALL);
        nameLabel.setForeground(Theme.TEXT_SECONDARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(nameLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(valLabel);
        card.add(content);
        return card;
    }

    private String fmt(double v) {
        if (Math.abs(v) >= 100000) return String.format("%.1fL", v / 100000);
        if (Math.abs(v) >= 1000) return String.format("%.1fK", v / 1000);
        return String.format("%.0f", v);
    }

    private String pct(double val, double total) {
        return String.format("%.0f%%", total > 0 ? (val / total) * 100 : 0);
    }
}
