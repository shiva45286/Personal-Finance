package com.finance.ui;

import com.finance.service.AIAdvisorService;
import com.finance.util.RoundedPanel;
import com.finance.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class AIAdvisorPanel extends JPanel {
    private AIAdvisorService advisor = new AIAdvisorService();
    private JPanel chatArea;
    private JScrollPane chatScroll;
    private JTextField inputField;

    public AIAdvisorPanel() {
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();

        // Welcome message
        SwingUtilities.invokeLater(() -> addMessage("ai",
                "👋 Hi! I'm your AI Financial Advisor.\n\n" +
                "I can analyze your finances and give personalized advice on:\n" +
                "• Budget & spending patterns\n" +
                "• Investment strategies\n" +
                "• Savings rate optimization\n" +
                "• Tax saving tips (India)\n" +
                "• Debt management\n" +
                "• Financial goals\n\n" +
                "Try: \"What is my savings rate?\" or \"Give me a financial summary\""));
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        // AI avatar
        JPanel avatar = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.ACCENT_PURPLE);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("🤖", (getWidth() - fm.stringWidth("🤖")) / 2, (getHeight() + fm.getAscent()) / 2 - 2);
            }
        };
        avatar.setPreferredSize(new Dimension(42, 42));
        avatar.setOpaque(false);

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        JLabel title = new JLabel("AI Financial Advisor");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Powered by intelligent financial analysis");
        subtitle.setFont(Theme.FONT_SMALL);
        subtitle.setForeground(Theme.TEXT_SECONDARY);

        titleGroup.add(title);
        titleGroup.add(subtitle);

        // Online indicator
        JPanel indicator = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        indicator.setOpaque(false);
        JPanel dot = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.ACCENT_GREEN);
                g2.fillOval(0, 0, 10, 10);
            }
        };
        dot.setPreferredSize(new Dimension(10, 10));
        dot.setOpaque(false);
        JLabel onlineLabel = new JLabel("Online");
        onlineLabel.setFont(Theme.FONT_SMALL);
        onlineLabel.setForeground(Theme.ACCENT_GREEN);
        indicator.add(dot);
        indicator.add(onlineLabel);

        header.add(avatar, BorderLayout.WEST);
        header.add(titleGroup, BorderLayout.CENTER);
        header.add(indicator, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Chat area
        chatArea = new JPanel();
        chatArea.setLayout(new BoxLayout(chatArea, BoxLayout.Y_AXIS));
        chatArea.setBackground(Theme.BG_DARK);
        chatArea.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        chatScroll = new JScrollPane(chatArea);
        chatScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        chatScroll.setBackground(Theme.BG_DARK);
        chatScroll.getViewport().setBackground(Theme.BG_DARK);
        chatScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(chatScroll, BorderLayout.CENTER);

        // Suggestion chips
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        chips.setOpaque(false);
        chips.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        String[] suggestions = {"Financial summary", "Savings rate", "Investment advice", "Tax saving tips", "Budget analysis", "SIP recommendation"};
        for (String s : suggestions) {
            JButton chip = new JButton(s);
            chip.setBackground(Theme.BG_CARD);
            chip.setForeground(Theme.ACCENT_BLUE);
            chip.setFont(Theme.FONT_SMALL);
            chip.setFocusPainted(false);
            chip.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.ACCENT_BLUE, 1),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)));
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            chip.addActionListener(e -> sendMessage(s));
            chips.add(chip);
        }

        // Input row
        JPanel inputRow = new JPanel(new BorderLayout(10, 0));
        inputRow.setOpaque(false);
        inputRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        inputField = new JTextField();
        inputField.setBackground(Theme.BG_CARD);
        inputField.setForeground(Theme.TEXT_PRIMARY);
        inputField.setCaretColor(Theme.TEXT_PRIMARY);
        inputField.setFont(Theme.FONT_BODY);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        inputField.setToolTipText("Ask me anything about your finances...");
        inputField.addActionListener(e -> sendMessage(inputField.getText()));

        JButton sendBtn = new JButton("Send →");
        sendBtn.setBackground(Theme.ACCENT_PURPLE);
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setFont(Theme.FONT_BODY);
        sendBtn.setFocusPainted(false);
        sendBtn.setBorderPainted(false);
        sendBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        sendBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sendBtn.addActionListener(e -> sendMessage(inputField.getText()));

        inputRow.add(inputField, BorderLayout.CENTER);
        inputRow.add(sendBtn, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout(0, 0));
        bottom.setOpaque(false);
        bottom.add(chips, BorderLayout.NORTH);
        bottom.add(inputRow, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
    }

    private void sendMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        inputField.setText("");
        addMessage("user", text);

        // Simulate typing delay
        Timer timer = new Timer(500, e -> {
            String response = advisor.getPersonalizedAdvice(text);
            addMessage("ai", response);
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void addMessage(String sender, String text) {
        JPanel bubble = new JPanel(new BorderLayout(0, 6));
        bubble.setOpaque(false);
        bubble.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        bubble.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        boolean isUser = sender.equals("user");

        RoundedPanel msgBubble = new RoundedPanel(16, isUser ? Theme.ACCENT_PURPLE : Theme.BG_CARD);
        msgBubble.setLayout(new BorderLayout(0, 4));
        msgBubble.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JTextArea textArea = new JTextArea(text);
        textArea.setFont(Theme.FONT_BODY);
        textArea.setForeground(isUser ? Color.WHITE : Theme.TEXT_PRIMARY);
        textArea.setBackground(new Color(0, 0, 0, 0));
        textArea.setOpaque(false);
        textArea.setWrapStyleWord(true);
        textArea.setLineWrap(true);
        textArea.setEditable(false);
        textArea.setBorder(null);

        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        timeLabel.setForeground(isUser ? new Color(220, 200, 255) : Theme.TEXT_SECONDARY);

        msgBubble.add(textArea, BorderLayout.CENTER);
        msgBubble.add(timeLabel, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new FlowLayout(isUser ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Limit bubble width
        msgBubble.setPreferredSize(new Dimension(Math.min(600, chatArea.getWidth() - 60), msgBubble.getPreferredSize().height));

        if (!isUser) {
            JLabel icon = new JLabel("🤖 ");
            icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            wrapper.add(icon);
        }
        wrapper.add(msgBubble);
        if (isUser) {
            JLabel icon = new JLabel(" 👤");
            icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            wrapper.add(icon);
        }

        chatArea.add(wrapper);
        chatArea.add(Box.createVerticalStrut(4));
        chatArea.revalidate();

        // Auto scroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollBar vBar = chatScroll.getVerticalScrollBar();
            vBar.setValue(vBar.getMaximum());
        });
    }
}
