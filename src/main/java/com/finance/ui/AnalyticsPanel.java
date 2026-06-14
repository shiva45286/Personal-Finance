package com.finance.ui;

import com.finance.model.FinancialGoal;
import com.finance.service.DataManager;
import com.finance.util.RoundedPanel;
import com.finance.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class AnalyticsPanel extends JPanel {
    private DataManager dm = DataManager.getInstance();

    public AnalyticsPanel() {
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("Financial Analytics");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setOpaque(false);

        grid.add(buildBarChart());
        grid.add(buildGoalProgressCard());
        grid.add(buildCashflowCard());
        grid.add(buildInvestmentAllocationCard());

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildBarChart() {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_CARD);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Spending by Category");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        Map<String, Double> cats = dm.getExpensesByCategory();
        double max = cats.values().stream().mapToDouble(d -> d).max().orElse(1);

        Color[] colors = {Theme.ACCENT_BLUE, Theme.ACCENT_GREEN, Theme.ACCENT_ORANGE,
                Theme.ACCENT_PURPLE, Theme.ACCENT_RED, Theme.ACCENT_YELLOW,
                new Color(20, 184, 166), new Color(236, 72, 153)};

        JPanel chart = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int padding = 50, barWidth = 30, gap = 10;
                int chartH = getHeight() - padding - 20;
                int x = padding;
                int i = 0;

                for (Map.Entry<String, Double> entry : cats.entrySet()) {
                    double val = entry.getValue();
                    int barH = (int) ((val / max) * chartH);
                    int y = getHeight() - padding - barH;

                    // Bar
                    g2.setColor(colors[i % colors.length]);
                    g2.fillRoundRect(x, y, barWidth, barH, 6, 6);

                    // Value label above bar
                    g2.setFont(Theme.FONT_SMALL);
                    g2.setColor(Theme.TEXT_SECONDARY);
                    String valStr = val >= 1000 ? String.format("%.0fK", val / 1000) : String.format("%.0f", val);
                    g2.drawString(valStr, x + (barWidth / 2) - (g2.getFontMetrics().stringWidth(valStr) / 2), y - 4);

                    // Category label below bar
                    String cat = entry.getKey().length() > 5 ? entry.getKey().substring(0, 5) : entry.getKey();
                    g2.drawString(cat, x + (barWidth / 2) - (g2.getFontMetrics().stringWidth(cat) / 2), getHeight() - 5);

                    x += barWidth + gap;
                    i++;
                }

                // Y-axis line
                g2.setColor(Theme.BORDER);
                g2.drawLine(padding - 5, 10, padding - 5, getHeight() - padding);
                g2.drawLine(padding - 5, getHeight() - padding, getWidth() - 10, getHeight() - padding);
            }
        };
        chart.setOpaque(false);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildGoalProgressCard() {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_CARD);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Financial Goals");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel goalList = new JPanel();
        goalList.setLayout(new BoxLayout(goalList, BoxLayout.Y_AXIS));
        goalList.setOpaque(false);

        Color[] priorityColors = {Theme.ACCENT_RED, Theme.ACCENT_ORANGE, Theme.ACCENT_GREEN};

        for (FinancialGoal g : dm.getGoals()) {
            JPanel row = new JPanel(new BorderLayout(0, 4));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

            JPanel topRow = new JPanel(new BorderLayout());
            topRow.setOpaque(false);

            JLabel nameLabel = new JLabel(g.getName());
            nameLabel.setFont(Theme.FONT_SMALL);
            nameLabel.setForeground(Theme.TEXT_PRIMARY);

            JLabel pctLabel = new JLabel(String.format("%.0f%%", g.getProgressPercent()));
            pctLabel.setFont(Theme.FONT_SMALL);
            Color c = g.getPriority().equals("High") ? priorityColors[0] : g.getPriority().equals("Medium") ? priorityColors[1] : priorityColors[2];
            pctLabel.setForeground(c);

            topRow.add(nameLabel, BorderLayout.WEST);
            topRow.add(pctLabel, BorderLayout.EAST);

            double pct = Math.min(g.getProgressPercent() / 100.0, 1.0);
            JPanel bar = new JPanel() {
                protected void paintComponent(Graphics g2d) {
                    Graphics2D g2 = (Graphics2D) g2d;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.BG_INPUT);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(c);
                    g2.fillRoundRect(0, 0, (int)(getWidth() * pct), getHeight(), 8, 8);
                }
            };
            bar.setOpaque(false);
            bar.setPreferredSize(new Dimension(0, 8));

            JLabel subLabel = new JLabel(String.format("₹%.0f / ₹%.0f — Target: %s", g.getSavedAmount(), g.getTargetAmount(), g.getTargetDate()));
            subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            subLabel.setForeground(Theme.TEXT_SECONDARY);

            row.add(topRow, BorderLayout.NORTH);
            row.add(bar, BorderLayout.CENTER);
            row.add(subLabel, BorderLayout.SOUTH);
            goalList.add(row);
        }

        JScrollPane scroll = new JScrollPane(goalList);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        card.add(scroll, BorderLayout.CENTER);

        // Add goal form
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        form.setOpaque(false);
        JTextField nameF = miniField("Goal name");
        JTextField targetF = miniField("Target ₹");
        JTextField savedF = miniField("Saved ₹");
        JComboBox<String> prioBox = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        prioBox.setBackground(Theme.BG_INPUT); prioBox.setForeground(Theme.TEXT_PRIMARY);
        prioBox.setFont(Theme.FONT_SMALL);

        JButton addBtn = new JButton("+ Add Goal");
        addBtn.setBackground(Theme.ACCENT_GREEN); addBtn.setForeground(Color.WHITE);
        addBtn.setFont(Theme.FONT_SMALL); addBtn.setFocusPainted(false); addBtn.setBorderPainted(false);
        addBtn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addBtn.addActionListener(e -> {
            try {
                dm.addGoal(new FinancialGoal(nameF.getText().trim(),
                        Double.parseDouble(targetF.getText().trim()),
                        Double.parseDouble(savedF.getText().trim()),
                        java.time.LocalDate.now().plusYears(2),
                        prioBox.getSelectedItem().toString()));
                refreshUI();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        form.add(nameF); form.add(targetF); form.add(savedF); form.add(prioBox); form.add(addBtn);
        card.add(form, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildCashflowCard() {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_CARD);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Cash Flow Overview");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        double income = dm.getTotalIncome();
        double expenses = dm.getTotalExpenses();
        double savings = dm.getNetSavings();
        double savingsRate = income > 0 ? (savings / income) * 100 : 0;

        JPanel chart = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth() - 60, cx = 30, barH = 28, gap = 16;
                int top = 30;

                // Income bar
                g2.setColor(Theme.ACCENT_GREEN);
                g2.fillRoundRect(cx, top, w, barH, 8, 8);
                g2.setColor(Theme.TEXT_PRIMARY);
                g2.setFont(Theme.FONT_SMALL);
                g2.drawString("Income: ₹" + fmt(income), cx + 8, top + 18);

                // Expense bar
                double expPct = income > 0 ? expenses / income : 0;
                g2.setColor(Theme.ACCENT_RED);
                g2.fillRoundRect(cx, top + barH + gap, (int)(w * Math.min(expPct, 1)), barH, 8, 8);
                g2.setColor(Theme.TEXT_PRIMARY);
                g2.drawString("Expenses: ₹" + fmt(expenses), cx + 8, top + barH + gap + 18);

                // Savings bar
                double savPct = income > 0 ? Math.max(savings / income, 0) : 0;
                g2.setColor(Theme.ACCENT_BLUE);
                g2.fillRoundRect(cx, top + (barH + gap) * 2, (int)(w * Math.min(savPct, 1)), barH, 8, 8);
                g2.setColor(Theme.TEXT_PRIMARY);
                g2.drawString("Savings: ₹" + fmt(savings), cx + 8, top + (barH + gap) * 2 + 18);

                // Savings rate ring
                int rr = 55, rx = getWidth() - rr - 20, ry = top + 50;
                g2.setColor(Theme.BG_INPUT);
                g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval(rx - rr, ry - rr, rr * 2, rr * 2);
                g2.setColor(savingsRate >= 20 ? Theme.ACCENT_GREEN : Theme.ACCENT_ORANGE);
                g2.drawArc(rx - rr, ry - rr, rr * 2, rr * 2, 90, (int)(-savingsRate * 3.6));
                g2.setStroke(new BasicStroke(1));

                g2.setColor(Theme.TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                String rateStr = String.format("%.0f%%", savingsRate);
                g2.drawString(rateStr, rx - g2.getFontMetrics().stringWidth(rateStr) / 2, ry + 6);
                g2.setFont(Theme.FONT_SMALL);
                g2.setColor(Theme.TEXT_SECONDARY);
                String rateLabel = "savings";
                g2.drawString(rateLabel, rx - g2.getFontMetrics().stringWidth(rateLabel) / 2, ry + 20);
            }
        };
        chart.setOpaque(false);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildInvestmentAllocationCard() {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_CARD);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Portfolio Allocation");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        // Aggregate by type
        Map<String, Double> alloc = new LinkedHashMap<>();
        for (var inv : dm.getInvestments()) {
            alloc.merge(inv.getType(), inv.getCurrentValue(), Double::sum);
        }
        double total = alloc.values().stream().mapToDouble(d -> d).sum();

        Color[] colors = {Theme.ACCENT_BLUE, Theme.ACCENT_GREEN, Theme.ACCENT_YELLOW, new Color(251, 191, 36), Theme.ACCENT_ORANGE, Theme.ACCENT_PURPLE};

        JPanel chart = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int cx = getWidth() / 2 - 30, cy = getHeight() / 2, r = Math.min(cx, cy) - 20;
                double angle = -90;
                int i = 0;
                for (Map.Entry<String, Double> e : alloc.entrySet()) {
                    double sweep = (e.getValue() / total) * 360;
                    g2.setColor(colors[i % colors.length]);
                    g2.fillArc(cx - r, cy - r, r * 2, r * 2, (int)angle, (int)sweep);
                    angle += sweep;
                    i++;
                }
                g2.setColor(Theme.BG_CARD);
                g2.fillOval(cx - r / 2, cy - r / 2, r, r);

                // Legend
                int lx = cx + r + 20, ly = cy - alloc.size() * 12;
                i = 0;
                for (Map.Entry<String, Double> e : alloc.entrySet()) {
                    g2.setColor(colors[i % colors.length]);
                    g2.fillRoundRect(lx, ly + i * 24, 12, 12, 4, 4);
                    g2.setColor(Theme.TEXT_SECONDARY);
                    g2.setFont(Theme.FONT_SMALL);
                    String pctStr = String.format("%.0f%%", (e.getValue() / total) * 100);
                    g2.drawString(e.getKey() + " " + pctStr, lx + 16, ly + i * 24 + 10);
                    i++;
                }
            }
        };
        chart.setOpaque(false);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private void refreshUI() {
        removeAll();
        buildUI();
        revalidate();
        repaint();
    }

    private JTextField miniField(String tip) {
        JTextField f = new JTextField(9);
        f.setBackground(Theme.BG_INPUT); f.setForeground(Theme.TEXT_PRIMARY);
        f.setCaretColor(Theme.TEXT_PRIMARY); f.setFont(Theme.FONT_SMALL);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER), BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        f.setToolTipText(tip);
        return f;
    }

    private String fmt(double v) {
        if (Math.abs(v) >= 100000) return String.format("%.1fL", v / 100000);
        if (Math.abs(v) >= 1000) return String.format("%.1fK", v / 1000);
        return String.format("%.0f", v);
    }
}
