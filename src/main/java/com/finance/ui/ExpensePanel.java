package com.finance.ui;

import com.finance.model.Expense;
import com.finance.service.DataManager;
import com.finance.util.RoundedPanel;
import com.finance.util.Theme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ExpensePanel extends JPanel {
    private DataManager dm = DataManager.getInstance();
    private DefaultTableModel tableModel;
    private JTable table;

    public ExpensePanel() {
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Expense Tracker");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        // Filter
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        String[] filterOpts = {"All", "Income", "Expense"};
        JComboBox<String> filterBox = new JComboBox<>(filterOpts);
        styleCombo(filterBox);
        filterBox.addActionListener(e -> filterTable(filterBox.getSelectedItem().toString()));
        filters.add(new JLabel("Filter:") {{ setForeground(Theme.TEXT_SECONDARY); setFont(Theme.FONT_BODY); }});
        filters.add(filterBox);
        header.add(filters, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Add form
        RoundedPanel form = buildAddForm();
        add(form, BorderLayout.SOUTH);

        // Table
        String[] cols = {"Date", "Description", "Category", "Type", "Amount"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        refreshTable(dm.getTransactions());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.setBackground(Theme.BG_CARD);
        scroll.getViewport().setBackground(Theme.BG_CARD);
        add(scroll, BorderLayout.CENTER);
    }

    private RoundedPanel buildAddForm() {
        RoundedPanel form = new RoundedPanel(14, Theme.BG_CARD);
        form.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 12));
        form.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JTextField descField = styledField("Description", 14);
        JTextField amtField = styledField("Amount (₹)", 8);
        JComboBox<String> catBox = new JComboBox<>(dm.getCategories().toArray(new String[0]));
        styleCombo(catBox);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"expense", "income"});
        styleCombo(typeBox);

        JButton addBtn = createButton("+ Add Transaction", Theme.ACCENT_GREEN);
        addBtn.addActionListener(e -> {
            try {
                String desc = descField.getText().trim();
                double amt = Double.parseDouble(amtField.getText().trim());
                String cat = catBox.getSelectedItem().toString();
                String type = typeBox.getSelectedItem().toString();
                if (desc.isEmpty()) throw new Exception("Description required");
                dm.addTransaction(new Expense(desc, amt, cat, LocalDate.now(), type));
                descField.setText("");
                amtField.setText("");
                refreshTable(dm.getTransactions());
                JOptionPane.showMessageDialog(this, "Transaction added!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton delBtn = createButton("🗑 Delete Selected", Theme.ACCENT_RED);
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a row to delete."); return; }
            List<Expense> all = dm.getTransactions();
            if (row < all.size()) {
                dm.removeTransaction(all.get(all.size() - 1 - row).getId());
                refreshTable(dm.getTransactions());
            }
        });

        form.add(new JLabel("Add:") {{ setForeground(Theme.TEXT_SECONDARY); setFont(Theme.FONT_BODY); }});
        form.add(descField);
        form.add(amtField);
        form.add(catBox);
        form.add(typeBox);
        form.add(addBtn);
        form.add(delBtn);
        return form;
    }

    private void refreshTable(List<Expense> list) {
        tableModel.setRowCount(0);
        for (int i = list.size() - 1; i >= 0; i--) {
            Expense e = list.get(i);
            tableModel.addRow(new Object[]{
                    e.getDate().toString(), e.getDescription(), e.getCategory(),
                    e.getType().toUpperCase(), String.format("₹%.2f", e.getAmount())
            });
        }
    }

    private void filterTable(String filter) {
        List<Expense> all = dm.getTransactions();
        if (filter.equals("All")) { refreshTable(all); return; }
        tableModel.setRowCount(0);
        for (int i = all.size() - 1; i >= 0; i--) {
            Expense e = all.get(i);
            if (e.getType().equalsIgnoreCase(filter)) {
                tableModel.addRow(new Object[]{
                        e.getDate().toString(), e.getDescription(), e.getCategory(),
                        e.getType().toUpperCase(), String.format("₹%.2f", e.getAmount())
                });
            }
        }
    }

    private void styleTable(JTable t) {
        t.setBackground(Theme.BG_CARD);
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setFont(Theme.FONT_BODY);
        t.setRowHeight(32);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(Theme.BG_INPUT);
        t.setSelectionForeground(Theme.TEXT_PRIMARY);
        t.getTableHeader().setBackground(Theme.BG_INPUT);
        t.getTableHeader().setForeground(Theme.TEXT_SECONDARY);
        t.getTableHeader().setFont(Theme.FONT_SMALL);
        t.getTableHeader().setBorder(BorderFactory.createEmptyBorder());

        DefaultTableCellRenderer center = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBackground(r % 2 == 0 ? Theme.BG_CARD : new Color(35, 47, 63));
                setForeground(c == 3 ? (v.toString().equals("EXPENSE") ? Theme.ACCENT_RED : Theme.ACCENT_GREEN) : Theme.TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        };
        for (int i = 0; i < t.getColumnCount(); i++) t.getColumnModel().getColumn(i).setCellRenderer(center);
    }

    private JTextField styledField(String placeholder, int cols) {
        JTextField f = new JTextField(cols);
        f.setBackground(Theme.BG_INPUT);
        f.setForeground(Theme.TEXT_PRIMARY);
        f.setCaretColor(Theme.TEXT_PRIMARY);
        f.setFont(Theme.FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        f.setToolTipText(placeholder);
        return f;
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(Theme.BG_INPUT);
        cb.setForeground(Theme.TEXT_PRIMARY);
        cb.setFont(Theme.FONT_BODY);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(Theme.FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }
}
