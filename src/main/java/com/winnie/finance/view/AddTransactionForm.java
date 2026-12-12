package com.winnie.finance.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import com.winnie.finance.model.Transaction;
import com.winnie.finance.service.TransactionService;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AddTransactionForm extends JFrame {

    private final Color PURPLE = new Color(124, 92, 255);
    private final Color BACKGROUND = new Color(246, 247, 252);

    private JComboBox<String> typeBox;
    private JTextField amountField;
    private JTextField categoryField;
    private JTextField descriptionField;
    private JTextField dateField;
    private final TransactionService transactionService =
        new TransactionService();

    public AddTransactionForm() {

        setTitle("FinanceFlow - Add Transaction");
        setSize(500, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(30, 35, 30, 35));

        JLabel heading = new JLabel("Add Transaction");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel subtitle = new JLabel("Record your income or expenses");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        typeBox = new JComboBox<>(
                new String[]{"INCOME", "EXPENSE"}
        );

        amountField = new JTextField();
        categoryField = new JTextField();
        descriptionField = new JTextField();
        dateField = new JTextField("2026-11-16");

        mainPanel.add(heading);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(subtitle);
        mainPanel.add(Box.createVerticalStrut(25));

        addField(mainPanel, "Transaction Type", typeBox);
        addField(mainPanel, "Amount (KSh)", amountField);
        addField(mainPanel, "Category", categoryField);
        addField(mainPanel, "Description", descriptionField);
       addField(mainPanel, "Date (YYYY-MM-DD)", dateField);

// SAVE BUTTON
JButton saveButton = new JButton("Save Transaction");
saveButton.addActionListener(e -> saveTransaction());
saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
saveButton.setForeground(Color.WHITE);
saveButton.setBackground(PURPLE);
saveButton.setFocusPainted(false);
saveButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

mainPanel.add(Box.createVerticalStrut(10));
mainPanel.add(saveButton);

add(mainPanel);
    }

    private void addField(
            JPanel panel, String labelText, JComponent field) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panel.add(label);
        panel.add(Box.createVerticalStrut(7));
        panel.add(field);
        panel.add(Box.createVerticalStrut(17));
    }
        private void saveTransaction() {

    try {

        String type = typeBox.getSelectedItem().toString();

        BigDecimal amount = new BigDecimal(
                amountField.getText().trim()
        );

        String category = categoryField.getText().trim();
        String description = descriptionField.getText().trim();

        LocalDate date = LocalDate.parse(
                dateField.getText().trim()
        );

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Amount must be greater than zero."
            );
            return;
        }

        if (category.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a category."
            );
            return;
        }

        Transaction transaction = new Transaction(
                0,
                type,
                amount,
                category,
                description,
                date
        );

        boolean success =
                transactionService.addTransaction(transaction);

        if (success) {
            JOptionPane.showMessageDialog(
                    this,
                    "Transaction saved successfully!"
            );

            dispose();

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not save transaction."
            );
        }

    } catch (NumberFormatException ex) {

        JOptionPane.showMessageDialog(
                this,
                "Please enter a valid amount."
        );

    } catch (Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                "Error: " + ex.getMessage()
        );
    }
}
        public static void main(String[] args) {

    SwingUtilities.invokeLater(() -> {
        new AddTransactionForm().setVisible(true);
    });

}
    }
