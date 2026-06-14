package com.finance.ui;

import com.finance.model.Investment;
import com.finance.service.DataManager;
import com.finance.util.RoundedPanel;
import com.finance.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class InvestmentPanel extends JPanel {
    private DataManager dm = DataManager.getInstance();

    public InvestmentPanel() {
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
    }

    private void buildUI() {
        // Header with portfolio summary
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);

        JLabel title = new JLabel("Investment Portfolio");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        header.add(title, BorderLayout.NORTH);
        header.add(buildSummaryBar(), BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Investment grid
        JPanel grid = new JPanel(new GridLayout(0, 2, 14, 14));
        grid.setOpaque(false);
        for (Investment inv : dm.getInvestments()) {
            grid.add(createInvestmentCard(inv));
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        // Add form
        add(buildAddForm(), BorderLayout.SOUTH);
    }

    private JPanel buildSummaryBar() {
        JPanel bar = new JPanel(new GridLayout(1, 4, 12, 0));
        bar.setOpaque(false);

        double totalVal = dm.getTotalPortfolioValue();
        double totalInv = dm.getTotalInvested();
        double gainLoss = dm.getTotalGainLoss();
        double returnPct = totalInv > 0 ? (gainLoss / totalInv) * 100 : 0;

        bar.add(miniStat("Portfolio Value", "₹" + fmtLarge(totalVal), Theme.ACCENT_BLUE));
        bar.add(miniStat("Total Invested", "₹" + fmtLarge(totalInv), Theme.TEXT_SECONDARY));
        bar.add(miniStat("Total Gain/Loss", (gainLoss >= 0 ? "+" : "") + "₹" + fmtLarge(gainLoss),
                gainLoss >= 0 ? Theme.ACCENT_GREEN : Theme.ACCENT_RED));
        bar.add(miniStat("Total Return", String.format("%.1f%%", returnPct),
                returnPct >= 0 ? Theme.ACCENT_GREEN : Theme.ACCENT_RED));
        return bar;
    }

    private JPanel miniStat(String label, String value, Color color) {
        RoundedPanel p = new RoundedPanel(10, Theme.BG_CARD);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setForeground(Theme.TEXT_SECONDARY);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 16));
        val.setForeground(color);

        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        p.add(val);
        return p;
    }

    private JPanel createInvestmentCard(Investment inv) {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_CARD);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // Title row
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JLabel nameLabel = new JLabel(inv.getName());
        nameLabel.setFont(Theme.FONT_HEADING);
        nameLabel.setForeground(Theme.TEXT_PRIMARY);

        Color typeColor = getTypeColor(inv.getType());
        JLabel typeLabel = new JLabel(inv.getType());
        typeLabel.setFont(Theme.FONT_SMALL);
        typeLabel.setForeground(typeColor);
        typeLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(typeColor, 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));

        titleRow.add(nameLabel, BorderLayout.WEST);
        titleRow.add(typeLabel, BorderLayout.EAST);

        // Values
        JPanel vals = new JPanel(new GridLayout(2, 2, 8, 4));
        vals.setOpaque(false);

        vals.add(statItem("Invested", "₹" + fmtLarge(inv.getInvested()), Theme.TEXT_SECONDARY));
        vals.add(statItem("Current Value", "₹" + fmtLarge(inv.getCurrentValue()), Theme.ACCENT_BLUE));
        double gl = inv.getGainLoss();
        vals.add(statItem("Gain / Loss", (gl >= 0 ? "+" : "") + "₹" + fmtLarge(gl),
                gl >= 0 ? Theme.ACCENT_GREEN : Theme.ACCENT_RED));
        vals.add(statItem("Return", String.format("%.1f%%", inv.getReturnPercent()),
                inv.getReturnPercent() >= 0 ? Theme.ACCENT_GREEN : Theme.ACCENT_RED));

        // Risk badge
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel riskLabel = new JLabel("Risk: " + inv.getRiskLevel());
        riskLabel.setFont(Theme.FONT_SMALL);
        riskLabel.setForeground(getRiskColor(inv.getRiskLevel()));

        JLabel dateLabel = new JLabel("Since " + inv.getPurchaseDate().toString());
        dateLabel.setFont(Theme.FONT_SMALL);
        dateLabel.setForeground(Theme.TEXT_SECONDARY);

        footer.add(riskLabel, BorderLayout.WEST);
        footer.add(dateLabel, BorderLayout.EAST);

        card.add(titleRow, BorderLayout.NORTH);
        card.add(vals, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel statItem(String label, String value, Color color) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setForeground(Theme.TEXT_SECONDARY);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 14));
        val.setForeground(color);

        p.add(lbl);
        p.add(val);
        return p;
    }

    private JPanel buildAddForm() {
        RoundedPanel form = new RoundedPanel(14, Theme.BG_CARD);
        form.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

        JTextField nameF = field("Investment Name", 14);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Stocks", "Mutual Funds", "Fixed Deposit", "Gold", "Crypto", "Real Estate"});
        styleCombo(typeBox);
        JTextField investedF = field("Invested ₹", 8);
        JTextField currentF = field("Current Value ₹", 8);
        JComboBox<String> riskBox = new JComboBox<>(new String[]{"Low", "Medium", "High"});
        styleCombo(riskBox);

        JButton addBtn = btn("+ Add Investment", Theme.ACCENT_PURPLE);
        addBtn.addActionListener(e -> {
            try {
                String name = nameF.getText().trim();
                if (name.isEmpty()) throw new Exception("Name required");
                double inv = Double.parseDouble(investedF.getText().trim());
                double cur = Double.parseDouble(currentF.getText().trim());
                dm.addInvestment(new Investment(name, typeBox.getSelectedItem().toString(),
                        inv, cur, LocalDate.now(), riskBox.getSelectedItem().toString()));
                nameF.setText(""); investedF.setText(""); currentF.setText("");
                refreshUI();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid numbers!", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        form.add(new JLabel("Add:") {{ setForeground(Theme.TEXT_SECONDARY); setFont(Theme.FONT_BODY); }});
        form.add(nameF); form.add(typeBox); form.add(investedF); form.add(currentF); form.add(riskBox); form.add(addBtn);
        return form;
    }

    private void refreshUI() {
        removeAll();
        buildUI();
        revalidate();
        repaint();
    }

    private JTextField field(String tip, int cols) {
        JTextField f = new JTextField(cols);
        f.setBackground(Theme.BG_INPUT); f.setForeground(Theme.TEXT_PRIMARY);
        f.setCaretColor(Theme.TEXT_PRIMARY); f.setFont(Theme.FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        f.setToolTipText(tip);
        return f;
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(Theme.BG_INPUT); cb.setForeground(Theme.TEXT_PRIMARY); cb.setFont(Theme.FONT_BODY);
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE); b.setFont(Theme.FONT_BODY);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private String fmtLarge(double v) {
        if (Math.abs(v) >= 100000) return String.format("%.1fL", v / 100000);
        if (Math.abs(v) >= 1000) return String.format("%.1fK", v / 1000);
        return String.format("%.0f", v);
    }

    private Color getTypeColor(String type) {
        switch (type) {
            case "Stocks": return Theme.ACCENT_BLUE;
            case "Mutual Funds": return Theme.ACCENT_GREEN;
            case "Fixed Deposit": return Theme.ACCENT_YELLOW;
            case "Gold": return new Color(251, 191, 36);
            case "Crypto": return Theme.ACCENT_ORANGE;
            default: return Theme.ACCENT_PURPLE;
        }
    }

    private Color getRiskColor(String risk) {
        switch (risk) {
            case "Low": return Theme.ACCENT_GREEN;
            case "Medium": return Theme.ACCENT_YELLOW;
            case "High": return Theme.ACCENT_RED;
            default: return Theme.TEXT_SECONDARY;
        }
    }
}
