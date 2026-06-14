package com.finance.ui;

import com.finance.model.Budget;
import com.finance.service.DataManager;
import com.finance.util.RoundedPanel;
import com.finance.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BudgetPanel extends JPanel {
    private DataManager dm = DataManager.getInstance();

    public BudgetPanel() {
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("Budget Planner");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
        grid.setOpaque(false);

        List<Budget> budgets = dm.getBudgets();
        for (Budget b : budgets) {
            grid.add(createBudgetCard(b));
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        // Add / Edit budget form
        add(buildBudgetForm(), BorderLayout.SOUTH);
    }

    private JPanel createBudgetCard(Budget b) {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_CARD);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // Title row
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel catLabel = new JLabel(getCategoryEmoji(b.getCategory()) + " " + b.getCategory());
        catLabel.setFont(Theme.FONT_HEADING);
        catLabel.setForeground(Theme.TEXT_PRIMARY);

        String statusText = b.isOverBudget() ? "OVER BUDGET" : String.format("%.0f%% used", b.getPercentUsed());
        Color statusColor = b.isOverBudget() ? Theme.ACCENT_RED : b.getPercentUsed() > 80 ? Theme.ACCENT_ORANGE : Theme.ACCENT_GREEN;
        JLabel statusLabel = new JLabel(statusText);
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(statusColor);

        titleRow.add(catLabel, BorderLayout.WEST);
        titleRow.add(statusLabel, BorderLayout.EAST);

        // Amounts
        JPanel amtRow = new JPanel(new BorderLayout());
        amtRow.setOpaque(false);

        JLabel spentLabel = new JLabel(String.format("₹%.0f spent", b.getSpent()));
        spentLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        spentLabel.setForeground(Theme.TEXT_PRIMARY);

        JLabel limitLabel = new JLabel(String.format("of ₹%.0f budget", b.getLimit()));
        limitLabel.setFont(Theme.FONT_SMALL);
        limitLabel.setForeground(Theme.TEXT_SECONDARY);

        amtRow.add(spentLabel, BorderLayout.WEST);
        amtRow.add(limitLabel, BorderLayout.EAST);

        // Progress bar
        double pct = Math.min(b.getPercentUsed() / 100.0, 1.0);
        Color barColor = b.isOverBudget() ? Theme.ACCENT_RED : b.getPercentUsed() > 80 ? Theme.ACCENT_ORANGE : Theme.ACCENT_GREEN;

        JPanel progressBg = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_INPUT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(barColor);
                g2.fillRoundRect(0, 0, (int)(getWidth() * pct), getHeight(), 10, 10);
            }
        };
        progressBg.setOpaque(false);
        progressBg.setPreferredSize(new Dimension(0, 12));

        // Remaining
        JLabel remLabel = new JLabel(b.isOverBudget()
                ? String.format("⚠ ₹%.0f over limit!", b.getSpent() - b.getLimit())
                : String.format("₹%.0f remaining", b.getRemaining()));
        remLabel.setFont(Theme.FONT_SMALL);
        remLabel.setForeground(b.isOverBudget() ? Theme.ACCENT_RED : Theme.TEXT_SECONDARY);

        card.add(titleRow, BorderLayout.NORTH);

        JPanel mid = new JPanel();
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.setOpaque(false);
        mid.add(amtRow);
        mid.add(Box.createVerticalStrut(8));
        mid.add(progressBg);
        mid.add(Box.createVerticalStrut(6));
        mid.add(remLabel);
        card.add(mid, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildBudgetForm() {
        RoundedPanel form = new RoundedPanel(14, Theme.BG_CARD);
        form.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 12));
        form.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

        JLabel formTitle = new JLabel("Set Budget:");
        formTitle.setFont(Theme.FONT_BODY);
        formTitle.setForeground(Theme.TEXT_SECONDARY);

        JComboBox<String> catBox = new JComboBox<>(dm.getCategories().toArray(new String[0]));
        catBox.setBackground(Theme.BG_INPUT);
        catBox.setForeground(Theme.TEXT_PRIMARY);
        catBox.setFont(Theme.FONT_BODY);

        JTextField limitField = new JTextField(10);
        limitField.setBackground(Theme.BG_INPUT);
        limitField.setForeground(Theme.TEXT_PRIMARY);
        limitField.setCaretColor(Theme.TEXT_PRIMARY);
        limitField.setFont(Theme.FONT_BODY);
        limitField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        limitField.setToolTipText("Budget Limit (₹)");

        JButton setBtn = new JButton("Update Budget");
        setBtn.setBackground(Theme.ACCENT_BLUE);
        setBtn.setForeground(Color.WHITE);
        setBtn.setFont(Theme.FONT_BODY);
        setBtn.setFocusPainted(false);
        setBtn.setBorderPainted(false);
        setBtn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        setBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBtn.addActionListener(e -> {
            try {
                String cat = catBox.getSelectedItem().toString();
                double limit = Double.parseDouble(limitField.getText().trim());
                dm.updateBudget(cat, limit);
                limitField.setText("");
                refreshUI();
                JOptionPane.showMessageDialog(this, "Budget updated for " + cat + "!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid amount.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        form.add(formTitle);
        form.add(catBox);
        form.add(limitField);
        form.add(setBtn);
        return form;
    }

    private void refreshUI() {
        removeAll();
        buildUI();
        revalidate();
        repaint();
    }

    private String getCategoryEmoji(String cat) {
        switch (cat) {
            case "Food": return "🍽";
            case "Housing": return "🏠";
            case "Transport": return "🚗";
            case "Entertainment": return "🎬";
            case "Shopping": return "🛍";
            case "Health": return "💊";
            case "Utilities": return "⚡";
            case "Education": return "📚";
            default: return "💰";
        }
    }
}
