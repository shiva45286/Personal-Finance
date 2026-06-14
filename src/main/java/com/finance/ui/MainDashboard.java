package com.finance.ui;

import com.finance.util.Theme;
import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JPanel activeNav = null;

    public MainDashboard() {
        setTitle("Personal Finance & Investment Advisor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DARK);
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.BG_CARD);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        logoPanel.setOpaque(false);
        logoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        JLabel logo = new JLabel("💰 FinAdvisor");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Theme.ACCENT_GREEN);
        logoPanel.add(logo);
        sidebar.add(logoPanel);
        sidebar.add(Box.createVerticalStrut(24));

        // Nav items
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BG_DARK);

        String[][] navItems = {
            {"📊", "Dashboard", "dashboard"},
            {"💸", "Expenses", "expenses"},
            {"📋", "Budget", "budget"},
            {"📈", "Investments", "investments"},
            {"📉", "Analytics", "analytics"},
            {"🤖", "AI Advisor", "ai"}
        };

        contentPanel.add(new DashboardPanel(), "dashboard");
        contentPanel.add(new ExpensePanel(), "expenses");
        contentPanel.add(new BudgetPanel(), "budget");
        contentPanel.add(new InvestmentPanel(), "investments");
        contentPanel.add(new AnalyticsPanel(), "analytics");
        contentPanel.add(new AIAdvisorPanel(), "ai");

        for (String[] item : navItems) {
            JPanel navBtn = createNavButton(item[0], item[1], item[2]);
            sidebar.add(navBtn);
            sidebar.add(Box.createVerticalStrut(4));
            if (item[2].equals("dashboard")) {
                setActiveNav(navBtn);
            }
        }

        sidebar.add(Box.createVerticalGlue());

        // Footer
        JLabel footer = new JLabel("  v1.0 • India Edition");
        footer.setFont(Theme.FONT_SMALL);
        footer.setForeground(Theme.TEXT_SECONDARY);
        sidebar.add(footer);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createNavButton(String icon, String label, String card) {
        JPanel btn = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        btn.setOpaque(true);
        btn.setBackground(Theme.BG_CARD);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));

        JLabel textLabel = new JLabel(label);
        textLabel.setFont(Theme.FONT_BODY);
        textLabel.setForeground(Theme.TEXT_SECONDARY);

        btn.add(iconLabel);
        btn.add(textLabel);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                setActiveNav(btn);
                cardLayout.show(contentPanel, card);
                textLabel.setForeground(Theme.TEXT_PRIMARY);
            }
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (activeNav != btn) btn.setBackground(new Color(40, 55, 75));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (activeNav != btn) btn.setBackground(Theme.BG_CARD);
            }
        });

        // Store text label reference
        btn.putClientProperty("textLabel", textLabel);
        return btn;
    }

    private void setActiveNav(JPanel nav) {
        if (activeNav != null) {
            activeNav.setBackground(Theme.BG_CARD);
            JLabel lbl = (JLabel) activeNav.getClientProperty("textLabel");
            if (lbl != null) lbl.setForeground(Theme.TEXT_SECONDARY);
        }
        activeNav = nav;
        nav.setBackground(new Color(30, 60, 100));
        JLabel lbl = (JLabel) nav.getClientProperty("textLabel");
        if (lbl != null) lbl.setForeground(Theme.TEXT_PRIMARY);
    }
}
